package pe.inicteluni.appalta2.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
   val email: String,
   val password: String,
   val firstname: String,
   val father_lastname: String,
   val mother_lastname: String,
   val document_of_identity: String,
   val cellphone: String
)

data class RefreshRequest(
    val refresh_token: String)

data class UserInfo(
    val firstname: String,
    val father_lastname: String,
    val mother_lastname: String,
    val email: String
)
data class TokenResponse(
    val access_token: String,
    val refresh_token: String,
    val user_info: UserInfo
)

data class ResendVerificationRequest(
    val email: String
)

interface ApiService {
    @POST("/api/register")
    suspend fun register(@Body request: RegisterRequest): Response<Unit>

    @POST("/api/login")
    suspend fun login(@Body request: LoginRequest): Response<TokenResponse>

    @POST("/api/refresh")
    suspend fun refresh(@Body request: String): Response<TokenResponse>

    @POST("/api/resend-verification")
    suspend fun resendVerification(@Body request: ResendVerificationRequest): Response<Unit>

    @POST("/api/password/forgot")
    suspend fun forgotPassword(@Body request: Map<String, String>): Response<Unit>
}