package pe.inicteluni.appalta2.data.db

import android.content.Context
import android.content.ContentValues
import android.provider.ContactsContract.CommonDataKinds.Email
import androidx.core.database.getStringOrNull
import com.google.android.play.core.assetpacks.cu
import pe.inicteluni.appalta2.data.models.DiagnoseClass
import pe.inicteluni.appalta2.data.models.Diagnostico
import pe.inicteluni.appalta2.data.models.User

data class SintomaUI(
    val clase: DiagnoseClass,
    val probabilidad: Float // Ejemplo: 0.94f
)

class DatabaseManager(context: Context){
    private val dbHelper = AppDatabase(context)

    fun insertImage(file_path: String, creation_date: Long): Long{
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("ruta_archivo", file_path)
            put("fecha_creacion", creation_date)
        }
        val result = db.insert("imagen", null, values)
        db.close()
        return result
    }

    fun deleteImages(ids: List<Long>): Int {
        if(ids.isEmpty()) return 0
        val db = dbHelper.writableDatabase
        val placeholder = ids.joinToString(",") { "?" }
        val result = db.delete(
            "imagen",
            "id_imagen IN ($placeholder)",
            ids.map { it.toString() }.toTypedArray()
        )
        db.close()
        return result
    }

    fun deleteDiagnosis(id_diagnose: Long): Int{
        val db = dbHelper.writableDatabase
        val result = db.delete(
            "diagnostico",
            "id_diagnostico = ?",
                arrayOf(id_diagnose.toString())
        )
        db.close()
        return result
    }

    fun deleteDiagnoses(ids: List<Long>): Int {
        if(ids.isEmpty()) return 0
        val db = dbHelper.writableDatabase
        val placeholder = ids.joinToString(",") { "?" }
        val result = db.delete(
            "diagnostico",
            "id_diagnostico IN ($placeholder)",
            ids.map { it.toString() }.toTypedArray()
        )
        db.close()
        return result
    }

    fun insertDiagnosis(creation_date: Long,
                        id_image: Long,
                        id_user: Long
    ): Long{
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("fecha_creacion", creation_date)
            put("id_imagen", id_image)
            put("id_user", id_user)
        }

        val result = db.insert("diagnostico", null, values)
        db.close()
        return result
    }

    // 2. Guarda cada plaga encontrada asociada a ese evento
    fun insertSintomaDetectado(
        id_diagnostico: Long,
        id_clase: Long,
        probabilidad: Float
    ): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("id_diagnostico", id_diagnostico)
            put("id_clase", id_clase)
            put("probabilidad", probabilidad)
        }

        val result = db.insert("sintoma_detectado", null, values)
        db.close()
        return result
    }

    fun getDiagnoses(): List<Diagnostico> {
        val list_diagnose = mutableListOf<Diagnostico>()
        val db = dbHelper.readableDatabase
        val query = """
            SELECT d.id_diagnostico, 
                   d.fecha_creacion, 
                   d.probabilidad,
                   c.nombre AS clase,
                   c.descripcion as descripcion,
                   i.ruta_archivo AS ruta_imagen,
                   c.id_clase_modelo AS id_clase_modelo
            FROM diagnostico d
            INNER JOIN clase_diagnostico c ON d.id_clase = c.id_clase
            INNER JOIN imagen i ON d.id_imagen = i.id_imagen
            ORDER BY d.fecha_creacion DESC
        """.trimIndent()

        val cursor = db.rawQuery(query, null)

        if (cursor.moveToFirst()){
            do {
                val diagnostico = Diagnostico(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow("id_diagnostico")),
                    creation_date = cursor.getLong(cursor.getColumnIndexOrThrow("fecha_creacion")),
                    title = cursor.getString(cursor.getColumnIndexOrThrow("clase")),
                    image_path = cursor.getString(cursor.getColumnIndexOrThrow("ruta_imagen")),
                    id_model_class = cursor.getInt(cursor.getColumnIndexOrThrow("id_clase_modelo")),
                    description = cursor.getString(cursor.getColumnIndexOrThrow("descripcion"))
                )
                list_diagnose.add(diagnostico)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list_diagnose
    }

    fun getDiagnosesByUser(user_id: Long): List<Diagnostico> {
        val list_diagnose = mutableListOf<Diagnostico>()
        val db = dbHelper.readableDatabase
        val query = """
            SELECT d.id_diagnostico, 
                   d.fecha_creacion, 
                   s.probabilidad,
                   c.nombre AS clase,
                   c.descripcion AS descripcion,
                   i.ruta_archivo AS ruta_imagen,
                   c.id_clase_modelo AS id_clase_modelo
            FROM diagnostico d
            INNER JOIN sintoma_detectado s ON d.id_diagnostico = s.id_diagnostico
            INNER JOIN clase_diagnostico c ON s.id_clase = c.id_clase
            INNER JOIN imagen i ON d.id_imagen = i.id_imagen
            WHERE d.id_user = ?
            ORDER BY d.fecha_creacion DESC, s.probabilidad DESC
        """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(user_id.toString()))

        if (cursor.moveToFirst()){
            do {
                val diagnostico = Diagnostico(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow("id_diagnostico")),
                    creation_date = cursor.getLong(cursor.getColumnIndexOrThrow("fecha_creacion")),
                    title = cursor.getString(cursor.getColumnIndexOrThrow("clase")),
                    image_path = cursor.getString(cursor.getColumnIndexOrThrow("ruta_imagen")),
                    id_model_class = cursor.getInt(cursor.getColumnIndexOrThrow("id_clase_modelo")),
                    description = cursor.getString(cursor.getColumnIndexOrThrow("descripcion"))
                )
                list_diagnose.add(diagnostico)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list_diagnose
    }

    fun getAllDiagnoseClass(): List<DiagnoseClass> {
        val db = dbHelper.readableDatabase
        val list = mutableListOf<DiagnoseClass>()
        val cursor = db.rawQuery("SELECT * FROM clase_diagnostico", null)
        if (cursor.moveToFirst()){
            do {
                val diagnoseClass = DiagnoseClass(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow("id_clase")),
                    idModelClass = cursor.getInt(cursor.getColumnIndexOrThrow("id_clase_modelo")),
                    name = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                    description = cursor.getString(cursor.getColumnIndexOrThrow("descripcion")),
                    pest_taxonomy = cursor.getStringOrNull(cursor.getColumnIndexOrThrow("pest_taxonomy")),
                    titulo_recomendacion_1 = cursor.getStringOrNull(cursor.getColumnIndexOrThrow("titulo_recomendacion_1")),
                    recomendacion_1 = cursor.getStringOrNull(cursor.getColumnIndexOrThrow("recomendacion_1")),
                    titulo_recomendacion_2 = cursor.getStringOrNull(cursor.getColumnIndexOrThrow("titulo_recomendacion_2")),
                    recomendacion_2 = cursor.getStringOrNull(cursor.getColumnIndexOrThrow("recomendacion_2")),
                    titulo_recomendacion_3 = cursor.getStringOrNull(cursor.getColumnIndexOrThrow("titulo_recomendacion_3")),
                    recomendacion_3 = cursor.getStringOrNull(cursor.getColumnIndexOrThrow("recomendacion_3"))
                )
                list.add(diagnoseClass)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    fun insertUser(email: String, password_hash : String, fisrtname: String? = null, father_lastname: String? = null, mother_lastname: String? = null): Boolean{
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("email", email)
            put("password_hash", password_hash)
            put("firstname", fisrtname)
            put("father_lastname", father_lastname)
            put("mother_lastname", mother_lastname)
        }

        return db.insert("users", null, values) != -1L
    }

    fun updateUserData(
        email: String,                 // se usa solo para identificar al usuario
        firstname: String? = null,
        fatherLastname: String? = null,
        motherLastname: String? = null
    ): Boolean {

        val db = dbHelper.writableDatabase
        val values = ContentValues()

        firstname?.let { values.put("firstname", it) }
        fatherLastname?.let { values.put("father_lastname", it) }
        motherLastname?.let { values.put("mother_lastname", it) }

        // si no hay nada que actualizar
        if (values.size() == 0) return false

        val rows = db.update(
            "users",
            values,
            "email = ?",
            arrayOf(email)
        )

        return rows > 0
    }

    fun updateUserPassword(
        email: String,
        newPasswordHash: String
    ): Boolean {

        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("password_hash", newPasswordHash)
        }

        val rows = db.update(
            "users",
            values,
            "email = ?",
            arrayOf(email)
        )

        return rows > 0
    }

    fun getUser(email: String): User? {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM users WHERE email=?", arrayOf(email))
        return if (cursor.moveToFirst()) {
            val user = User(
                id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                email = cursor.getString(cursor.getColumnIndexOrThrow("email")),
                password_hash = cursor.getString(cursor.getColumnIndexOrThrow("password_hash")),
                firstname = cursor.getString(cursor.getColumnIndexOrThrow("firstname")),
                father_lastname = cursor.getString(cursor.getColumnIndexOrThrow("father_lastname")),
                mother_lastname = cursor.getString(cursor.getColumnIndexOrThrow("mother_lastname"))
            )
            cursor.close()
            user
        } else null
    }

    fun getUserByEmailAndPassword(email: String, passwordHash: String): User? {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM users WHERE email=? AND password_hash=?", arrayOf(email, passwordHash))
        return if (cursor.moveToFirst()) {
            val user = User(
                id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                email = cursor.getString(cursor.getColumnIndexOrThrow("email")),
                password_hash = cursor.getString(cursor.getColumnIndexOrThrow("password_hash")),
                firstname = cursor.getString(cursor.getColumnIndexOrThrow("firstname")),
                father_lastname = cursor.getString(cursor.getColumnIndexOrThrow("father_lastname")),
                mother_lastname = cursor.getString(cursor.getColumnIndexOrThrow("mother_lastname"))
            )
            cursor.close()
            user
        } else null
    }

    fun getSintomasPorDiagnostico(id_diagnostico: Long): List<SintomaUI> {
        val list = mutableListOf<SintomaUI>()
        val db = dbHelper.readableDatabase

        // Unimos sintoma_detectado con clase_diagnostico basándonos en el id_clase
        val query = """
        SELECT c.*, s.probabilidad 
        FROM sintoma_detectado s
        INNER JOIN clase_diagnostico c ON s.id_clase = c.id_clase
        WHERE s.id_diagnostico = ?
        ORDER BY s.probabilidad DESC
    """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(id_diagnostico.toString()))

        if (cursor.moveToFirst()) {
            do {
                // Leer todos los campos (ajusta los índices según tu tabla real)
                val clase = DiagnoseClass(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow("id_clase")),
                    idModelClass = cursor.getInt(cursor.getColumnIndexOrThrow("id_clase_modelo")),
                    name = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                    pest_taxonomy = cursor.getString(cursor.getColumnIndexOrThrow("pest_taxonomy")),
                    description = cursor.getString(cursor.getColumnIndexOrThrow("descripcion")),
                    titulo_recomendacion_1 = cursor.getString(cursor.getColumnIndexOrThrow("titulo_recomendacion_1")),
                    recomendacion_1 = cursor.getString(cursor.getColumnIndexOrThrow("recomendacion_1")),
                    titulo_recomendacion_2 = cursor.getString(cursor.getColumnIndexOrThrow("titulo_recomendacion_2")),
                    recomendacion_2 = cursor.getString(cursor.getColumnIndexOrThrow("recomendacion_2")),
                    titulo_recomendacion_3 = cursor.getString(cursor.getColumnIndexOrThrow("titulo_recomendacion_3")),
                    recomendacion_3 = cursor.getString(cursor.getColumnIndexOrThrow("recomendacion_3"))
                )

                val probabilidad = cursor.getFloat(cursor.getColumnIndexOrThrow("probabilidad"))

                list.add(SintomaUI(clase, probabilidad))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }
}