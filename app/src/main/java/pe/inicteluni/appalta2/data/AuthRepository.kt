package pe.inicteluni.appalta2.data

import android.content.Context
import android.net.NetworkCapabilities
import android.os.Build
import retrofit2.HttpException

import okio.IOException
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import pe.inicteluni.appalta2.data.db.DatabaseManager
import pe.inicteluni.appalta2.data.db.SharedPrefManager
import pe.inicteluni.appalta2.network.ApiService
import pe.inicteluni.appalta2.network.LoginRequest
import pe.inicteluni.appalta2.network.RefreshRequest
import pe.inicteluni.appalta2.network.RegisterRequest
import pe.inicteluni.appalta2.network.ResendVerificationRequest
import pe.inicteluni.appalta2.utils.hashPassword
import retrofit2.Response

/**
 * Mensaje de error de FastAPI: {"detail": "texto"} (400) o
 * {"detail": [{"msg": "Value error, El número de DNI debe tener…"}]} (422, validación).
 */
internal fun apiErrorMessage(errorBody: String?): String? {
    if (errorBody.isNullOrBlank()) return null
    return try {
        when (val detail = JSONObject(errorBody).opt("detail")) {
            is String -> detail
            is JSONArray -> detail.optJSONObject(0)?.optString("msg")?.removePrefix("Value error, ")
            else -> null
        }?.takeIf { it.isNotBlank() }
    } catch (e: JSONException) {
        null
    }
}

// funciona como un enum pero mas dinamico y usa herencia
sealed class SessionResult {
    object Authenticated : SessionResult()
    object Unauthenticated : SessionResult()
}

class AuthRepository(
    private val api: ApiService,
    private val prefs: SharedPrefManager,
    private val dbManager: DatabaseManager,
    private val context: Context
){
    private fun hasNetwork(): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M){
            val network = connectivityManager.activeNetwork ?: return false
            val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
            return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        } else{
            // Para versiones antiguas
            val networkInfo = connectivityManager.activeNetworkInfo
            return networkInfo != null && networkInfo.isConnected
        }
    }

    // Registro -> siempre online
    suspend fun registerUser(email: String, password: String, firstName: String, fatherLast: String = "", motherLast: String = "", doi: String = "", cellphone: String = ""): Result<Unit> {
        return try {
            val req = RegisterRequest(email, password, firstName, fatherLast, motherLast, doi, cellphone)
            val resp = api.register(req)
            if (resp.isSuccessful){
                prefs.saveActiveUser(email)
                val hashedLocal = hashPassword(password)
                dbManager.insertUser(
                    email = email,
                    password_hash = hashedLocal,
                    fisrtname = firstName,
                    father_lastname = fatherLast,
                    mother_lastname = motherLast)
                Result.success(Unit)
            }else{
                // El backend explica el motivo ("El número de DNI ya está registrado", "Email ya registrado"…)
                val reason = apiErrorMessage(resp.errorBody()?.string())
                Result.failure(Exception(reason ?: "Error Registro: ${resp.code()}"))
            }

        }catch (e: Exception){
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<LoginResponseLocal> {
        val passwordHash = hashPassword(password)
        val activeEmail = prefs.getActiveUser()

        return if (hasNetwork()) {
            try {
                val resp = api.login(LoginRequest(email, password))
                if (resp.isSuccessful && resp.body()!= null){
                    val body = resp.body()!!
                    // guardamos tokens
                    prefs.saveTokens(body.access_token, body.refresh_token)
                    prefs.saveActiveUser(email)

                    val user = dbManager.getUser(email)
                    if (user == null){

                        dbManager.insertUser(
                            fisrtname = body.user_info.firstname,
                            father_lastname = body.user_info.father_lastname,
                            mother_lastname = body.user_info.mother_lastname,
                            email = email,
                            password_hash = passwordHash
                        )
                    }else {
                        dbManager.updateUserData(
                            email = email,
                            firstname = body.user_info.firstname,
                            fatherLastname = body.user_info.father_lastname,
                            motherLastname = body.user_info.mother_lastname,
                        )

                        if (user.password_hash != passwordHash){
                            dbManager.updateUserPassword(email, passwordHash)
                        }
                    }

                    val name = body.user_info.firstname

                    return Result.success(LoginResponseLocal.Remote(email, name))

                } else {
                    val errorBody = resp.errorBody()?.string()
                    when (resp.code()) {
                        403 -> {
                            if (errorBody?.contains("Correo no verificado") == true) {
                                return Result.failure(Exception("UNVERIFIED"))
                            }
                        }
                        401 -> {
                            return Result.failure(Exception("INVALID_CREDENTIALS"))
                        }

                        422 -> {
                            return Result.failure(Exception("Correo No Valido"))
                        }
                    }
                    return Result.failure(Exception("Error del servidor: ${resp.code()}"))
                }
            } catch (e: HttpException){
                // error de red: intentar login local (pero solo si email coincide con active_user_email)
                val errorBody = e.response()?.errorBody()?.string()

                if (e.code() == 403 && errorBody?.contains("Correo no verificado") == true) {
                    return Result.failure(Exception("UNVERIFIED"))
                } else {
                    return  Result.failure(e)
                }

                /*if (activeEmail != null && activeEmail == email) {
                    val local = dbManager.getUserByEmailAndPassword(email, passwordHash)
                    if (local != null) return Result.success(LoginResponseLocal.Local(local.email, local.first_name))
                    return Result.failure(Exception("Sin conexión y credenciales locales inválidas"))
                } else {
                    return Result.failure(Exception("Sin conexión y no hay usuario activo guardado"))
                }*/

            } catch (e: Exception) {
                return Result.failure(e)
            }
        } else {
            // NO HAY RED: validar localmente SOLO si coincide con active_user_email
            //if (activeEmail != null && activeEmail == email) {
                val local = dbManager.getUserByEmailAndPassword(email, passwordHash)
                if (local != null) return Result.success(LoginResponseLocal.Local(local.email, local.firstname))
                return Result.failure(Exception("Credenciales locales inválidas"))
            //} else {
                //return Result.failure(Exception("No hay internet y este no es el usuario activo"))
            //}
        }
    }

    // Restaurar sesión en Splash: si hay tokens e internet, intentar refresh -> Authenticated; si no -> Unauthenticated
    suspend fun restoreSession(): SessionResult {
        val refresh = prefs.getRefreshToken()
        if (refresh.isNullOrBlank()) return SessionResult.Unauthenticated
        if (!hasNetwork()) return SessionResult.Unauthenticated

        return try {
            val resp = api.refresh(refresh)
            if (resp.isSuccessful && resp.body() != null) {
                val body = resp.body()!!
                prefs.saveTokens(body.access_token, body.refresh_token)
                SessionResult.Authenticated
            } else {
                prefs.clearTokens()
                SessionResult.Unauthenticated
            }
        } catch (e : Exception) {
            SessionResult.Unauthenticated
        }
    }

    fun logout() {
        prefs.clearTokens()
        prefs.clearActiveUser()
    }

    suspend fun resendVerification(email: String): Response<Unit> {
        return api.resendVerification(ResendVerificationRequest(email))
    }

    suspend fun forgotPassword(email: String): Response<Unit> {
        return api.forgotPassword(mapOf("email" to email))
    }
}

sealed class LoginResponseLocal{
    data class Remote(val email: String, val name: String): LoginResponseLocal()
    data class Local(val email: String, val name: String): LoginResponseLocal()
}