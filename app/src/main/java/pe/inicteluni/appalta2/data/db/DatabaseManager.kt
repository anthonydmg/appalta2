package pe.inicteluni.appalta2.data.db

import android.content.Context
import android.content.ContentValues
import android.util.Log
import androidx.core.database.getDoubleOrNull
import androidx.core.database.getLongOrNull
import androidx.core.database.getStringOrNull
import pe.inicteluni.appalta2.data.models.DetectedLeafConditionSyncItem
import pe.inicteluni.appalta2.data.models.DiagnoseClass
import pe.inicteluni.appalta2.data.models.Diagnostico
import pe.inicteluni.appalta2.data.models.LocalDiagnosisSync
import pe.inicteluni.appalta2.data.models.User
import java.util.UUID

data class LeafConditionUI(
    val clase: DiagnoseClass,
    val probabilidad: Float // Ejemplo: 0.94f
)

class DatabaseManager(context: Context){
    private val dbHelper = AppDatabase(context)

    fun insertImage(
        filePath: String,
        optimizedFilePath: String,
        capturedAt: Long,
        clientUuid: String = UUID.randomUUID().toString(),
        latitude: Double? = null,
        longitude: Double? = null,
        locationAccuracy: Float? = null,
        locationSource: String? = null
    ): Long {

        val db = dbHelper.writableDatabase

        return try {
            val values = ContentValues().apply {

                // Ruta y fecha de iamgen
                put("file_path", filePath)
                put("optimized_file_path", optimizedFilePath)
                put("captured_at", capturedAt)

                // Id local asociado a la imagen
                put("client_uuid", clientUuid)

                // Coordenadas
                if (latitude != null) put("latitude", latitude)
                else putNull("latitude")

                if (longitude != null) put("longitude", longitude)
                else putNull("longitude")

                // Información de precisión y origen
                if (locationAccuracy != null) {
                    put("location_accuracy", locationAccuracy.toDouble())
                } else {
                    putNull("location_accuracy")
                }

                if (locationSource != null) {
                    put("location_source", locationSource)
                } else {
                    putNull("location_source")
                }

                // Informacion de sincronizacion de imagen
                put("optimized_sync_status", "PENDING")
                put("original_sync_status", "PENDING")
                putNull("server_image_id")
            }

            val result = db.insertOrThrow("images_metadata", null, values)

            Log.d("DB_IMAGE", "Imagen insertada. ID: $result")

            result

        } catch (e: Exception) {
            Log.e("DB_IMAGE", "Error insertando imagen", e)
            -1L
        }
    }


    fun deleteDiagnoses(ids: List<Long>): Int {

        if (ids.isEmpty()) return 0

        val db = dbHelper.writableDatabase

        try {
            db.beginTransaction()

            val placeholders = ids.joinToString(",") { "?" }
            val args = ids.map { it.toString() }.toTypedArray()

            // 1. Obtener los IDs de las imágenes asociadas
            val imageIds = mutableListOf<Long>()

            db.rawQuery(
                """
            SELECT id_image
            FROM diagnoses
            WHERE id IN ($placeholders)
            """.trimIndent(),
                args
            ).use { cursor ->

                while (cursor.moveToNext()) {
                    imageIds.add(cursor.getLong(0))
                }
            }

            // 2. Eliminar diagnósticos.
            // Los síntomas se eliminan automáticamente
            // si tienen ON DELETE CASCADE.
            val deleted = db.delete(
                "diagnoses",
                "id IN ($placeholders)",
                args
            )

            // 3. Eliminar imágenes asociadas
            if (imageIds.isNotEmpty()) {
                val imagePlaceholders =
                    imageIds.joinToString(",") { "?" }

                db.delete(
                    "images_metadata",
                    "id IN ($imagePlaceholders)",
                    imageIds.map { it.toString() }.toTypedArray()
                )
            }

            db.setTransactionSuccessful()

            Log.d(
                "DB_DIAGNOSES",
                "Diagnósticos eliminados: $deleted"
            )

            return deleted

        } catch (e: Exception) {
            Log.e("DB_DIAGNOSIS", "Error eliminando diagnósticos", e)
            return 0

        } finally {
            db.endTransaction()
        }
    }

//    fun deleteDiagnoses(ids: List<Long>): Int {
//        if(ids.isEmpty()) return 0
//        val db = dbHelper.writableDatabase
//        val placeholder = ids.joinToString(",") { "?" }
//        val result = db.delete(
//            "diagnostico",
//            "id_diagnostico IN ($placeholder)",
//            ids.map { it.toString() }.toTypedArray()
//        )
//        db.close()
//        return result
//    }

    fun insertDiagnosis(
        creationDate: Long,
        idImage: Long,
        idUser: Long,
        side_leaf: String,
        clientUuid: String = UUID.randomUUID().toString()
    ): Long {

        val db = dbHelper.writableDatabase

        return try {
            val values = ContentValues().apply {
                put("client_uuid", clientUuid)
                putNull("server_id")

                put("created_date", creationDate)

                put("side_leaf", side_leaf)
                put("id_image", idImage)
                put("id_user", idUser)

                put("sync_status", "LOCAL")


                put("source", "LOCAL")
            }

            val result = db.insertOrThrow(
                "diagnoses",
                null,
                values
            )

            Log.d(
                "DB_DIAGNOSIS",
                "Diagnóstico insertado. ID: $result, UUID: $clientUuid"
            )

            result

        } catch (e: Exception) {
            Log.e("DB_DIAGNOSIS", "Error insertando diagnóstico", e)
            -1L
        }
    }

    // 2. Guarda cada plaga encontrada asociada a ese evento
    fun insertDetectedLeafCondition(
        id_diagnosis: Long,
        id_condition: Long,
        probability: Float
    ): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("id_diagnosis", id_diagnosis)
            put("id_condition", id_condition)
            put("probability", probability)
        }

        val result = db.insert("detected_leaf_conditions", null, values)
        db.close()
        return result
    }

    fun getDiagnosesByUser(user_id: Long): List<Diagnostico> {
        val list_diagnose = mutableListOf<Diagnostico>()
        val db = dbHelper.readableDatabase

        val query = """
        SELECT 
            d.id as id_diagnoses,
            d.created_date,
            det.probability,
            c.name AS class,
            c.description AS description,
            i.file_path AS file_path,
            c.id_class_model AS id_class_model
        FROM diagnoses d
        INNER JOIN detected_leaf_conditions det 
            ON d.id = det.id_diagnosis
        INNER JOIN leaf_conditions c 
            ON det.id_condition = c.id
        INNER JOIN images_metadata i 
            ON d.id_image = i.id
        WHERE d.id_user = ?
        ORDER BY d.created_date DESC, det.probability  DESC
    """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(user_id.toString()))

        if (cursor.moveToFirst()) {
            do {
                val diagnostico = Diagnostico(
                    id = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id_diagnoses")
                    ),
                    creation_date = cursor.getLong(
                        cursor.getColumnIndexOrThrow("created_date")
                    ),
                    title = cursor.getString(
                        cursor.getColumnIndexOrThrow("class")
                    ),
                    image_path = cursor.getString(
                        cursor.getColumnIndexOrThrow("file_path")
                    ),
                    id_model_class = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id_class_model")
                    ),
                    description = cursor.getString(
                        cursor.getColumnIndexOrThrow("description")
                    )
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

        val cursor = db.rawQuery(
            "SELECT * FROM leaf_conditions ORDER BY id",
            null
        )

        cursor.use {

            if (it.moveToFirst()) {
                do {

                    val idCondition = it.getLong(
                        it.getColumnIndexOrThrow("id")
                    )

                    // Obtener las recomendaciones asociadas
                    val recommendations = mutableListOf<Pair<String?, String?>>()

                    val recCursor = db.rawQuery(
                        """
                    SELECT title_recommendation, recommendation
                    FROM general_recomendations
                    WHERE id_condition = ?
                    ORDER BY id
                    """.trimIndent(),
                        arrayOf(idCondition.toString())
                    )

                    recCursor.use { rec ->
                        if (rec.moveToFirst()) {
                            do {
                                recommendations.add(
                                    Pair(
                                        rec.getString(0),
                                        rec.getString(1)
                                    )
                                )
                            } while (rec.moveToNext())
                        }
                    }

                    // Crear objeto DiagnoseClass
                    val diagnoseClass = DiagnoseClass(
                        id = idCondition,
                        idModelClass = it.getInt(
                            it.getColumnIndexOrThrow("id_class_model")
                        ),
                        name = it.getString(
                            it.getColumnIndexOrThrow("name")
                        ),
                        description = it.getString(
                            it.getColumnIndexOrThrow("description")
                        ),
                        pest_taxonomy = it.getStringOrNull(
                            it.getColumnIndexOrThrow("pest_taxonomy")
                        ),

                        titulo_recomendacion_1 = recommendations.getOrNull(0)?.first,
                        recomendacion_1 = recommendations.getOrNull(0)?.second,

                        titulo_recomendacion_2 = recommendations.getOrNull(1)?.first,
                        recomendacion_2 = recommendations.getOrNull(1)?.second,

                        titulo_recomendacion_3 = recommendations.getOrNull(2)?.first,
                        recomendacion_3 = recommendations.getOrNull(2)?.second
                    )

                    list.add(diagnoseClass)

                } while (it.moveToNext())
            }
        }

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
            "email = ? COLLATE NOCASE",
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
            "email = ? COLLATE NOCASE",
            arrayOf(email)
        )

        return rows > 0
    }

    // La contraseña no se compara en SQL: el hash bcrypt lleva sal, se verifica con PasswordHasher
    fun getUser(email: String): User? {
        val db = dbHelper.readableDatabase
        db.rawQuery("SELECT * FROM users WHERE email = ? COLLATE NOCASE", arrayOf(email.trim())).use { cursor ->
            if (!cursor.moveToFirst()) return null
            return User(
                id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                email = cursor.getString(cursor.getColumnIndexOrThrow("email")),
                password_hash = cursor.getString(cursor.getColumnIndexOrThrow("password_hash")) ?: "",
                firstname = cursor.getString(cursor.getColumnIndexOrThrow("firstname")) ?: "",
                father_lastname = cursor.getString(cursor.getColumnIndexOrThrow("father_lastname")) ?: "",
                mother_lastname = cursor.getString(cursor.getColumnIndexOrThrow("mother_lastname")) ?: ""
            )
        }
    }

    fun getConditionsByDiagnosis(id_diagnosis: Long): List<LeafConditionUI> {

        val list = mutableListOf<LeafConditionUI>()
        val db = dbHelper.readableDatabase

        // Obtener condiciones detectadas y sus probabilidades
        val query = """
        SELECT 
            c.id,
            c.id_class_model,
            c.name,
            c.pest_taxonomy,
            c.description,
            d.probability
        FROM detected_leaf_conditions d
        INNER JOIN leaf_conditions c ON d.id_condition = c.id
        WHERE d.id_diagnosis = ?
        ORDER BY d.probability DESC
    """.trimIndent()

        val cursor = db.rawQuery(
            query,
            arrayOf(id_diagnosis.toString())
        )

        cursor.use {

            if (it.moveToFirst()) {
                do {

                    val idCondition = it.getLong(
                        it.getColumnIndexOrThrow("id")
                    )

                    // Obtener recomendaciones de la condición
                    val recommendations = mutableListOf<Pair<String?, String?>>()

                    val recCursor = db.rawQuery(
                        """
                    SELECT title_recommendation, recommendation
                    FROM general_recomendations
                    WHERE id_condition = ?
                    ORDER BY id
                    """.trimIndent(),
                        arrayOf(idCondition.toString())
                    )

                    recCursor.use { rec ->
                        if (rec.moveToFirst()) {
                            do {
                                recommendations.add(
                                    Pair(
                                        rec.getString(0),
                                        rec.getString(1)
                                    )
                                )
                            } while (rec.moveToNext())
                        }
                    }

                    // Construir objeto DiagnoseClass
                    val clase = DiagnoseClass(
                        id = idCondition,

                        idModelClass = it.getInt(
                            it.getColumnIndexOrThrow("id_class_model")
                        ),

                        name = it.getString(
                            it.getColumnIndexOrThrow("name")
                        ),

                        pest_taxonomy = it.getStringOrNull(
                            it.getColumnIndexOrThrow("pest_taxonomy")
                        ),

                        description = it.getString(
                            it.getColumnIndexOrThrow("description")
                        ),

                        titulo_recomendacion_1 = recommendations.getOrNull(0)?.first,
                        recomendacion_1 = recommendations.getOrNull(0)?.second,

                        titulo_recomendacion_2 = recommendations.getOrNull(1)?.first,
                        recomendacion_2 = recommendations.getOrNull(1)?.second,

                        titulo_recomendacion_3 = recommendations.getOrNull(2)?.first,
                        recomendacion_3 = recommendations.getOrNull(2)?.second
                    )

                    // Obtener probabilidad
                    val probabilidad = it.getFloat(
                        it.getColumnIndexOrThrow("probability")
                    )

                    list.add(
                        LeafConditionUI(clase, probabilidad)
                    )

                } while (it.moveToNext())
            }
        }

        return list
    }

    fun getPendingDiagnosesForSync(userId: Long): List<LocalDiagnosisSync> {

        val db = dbHelper.readableDatabase
        val result = mutableListOf<LocalDiagnosisSync>()

        val query = """
        SELECT
            d.id AS diagnosis_id,
            d.client_uuid AS diagnosis_uuid,
            d.created_date,
            d.server_id,
            d.sync_status,
            d.side_leaf,

            i.client_uuid AS image_uuid,
            i.captured_at,
            i.optimized_file_path,
            i.latitude,
            i.longitude,
            i.server_image_id,
            i.optimized_sync_status

        FROM diagnoses d

        INNER JOIN images_metadata i
            ON d.id_image = i.id

        WHERE d.id_user = ?
          AND (
                d.sync_status IN ('LOCAL', 'ERROR')
                OR i.optimized_sync_status IN ('PENDING', 'ERROR')
          )

        ORDER BY d.created_date ASC
    """.trimIndent()

        db.rawQuery(
            query,
            arrayOf(userId.toString())
        ).use { cursor ->

            while (cursor.moveToNext()) {

                val diagnosisId = cursor.getLong(
                    cursor.getColumnIndexOrThrow("diagnosis_id")
                )

                // Obtener condiciones detectadas del diagnóstico
                val detectedLeafConditions = mutableListOf<DetectedLeafConditionSyncItem>()

                val symptomsQuery = """
                SELECT
                    lc.id_class_model,
                    dlc.probability

                FROM detected_leaf_conditions dlc

                INNER JOIN leaf_conditions lc
                    ON dlc.id_condition = lc.id

                WHERE dlc.id_diagnosis = ?

                ORDER BY dlc.probability DESC
            """.trimIndent()

                db.rawQuery(
                    symptomsQuery,
                    arrayOf(diagnosisId.toString())
                ).use { symptomCursor ->

                    while (symptomCursor.moveToNext()) {

                        detectedLeafConditions.add(
                            DetectedLeafConditionSyncItem(
                                id_class_model = symptomCursor.getInt(
                                    symptomCursor.getColumnIndexOrThrow("id_class_model")
                                ),
                                probability = symptomCursor.getDouble(
                                    symptomCursor.getColumnIndexOrThrow("probability")
                                )
                            )
                        )
                    }
                }

                // Construir objeto LocalDiagnosisSync
                result.add(
                    LocalDiagnosisSync(

                        diagnosisId = diagnosisId,

                        diagnosisUuid = cursor.getString(
                            cursor.getColumnIndexOrThrow("diagnosis_uuid")
                        ),

                        imageUuid = cursor.getString(
                            cursor.getColumnIndexOrThrow("image_uuid")
                        ),

                        createdDate = cursor.getLong(
                            cursor.getColumnIndexOrThrow("created_date")
                        ),

                        capturedAt = cursor.getLong(
                            cursor.getColumnIndexOrThrow("captured_at")
                        ),

                        optimizedImagePath = cursor.getString(
                            cursor.getColumnIndexOrThrow("optimized_file_path")
                        ),

                        latitude = cursor.getDoubleOrNull(
                            cursor.getColumnIndexOrThrow("latitude")
                        ),

                        longitude = cursor.getDoubleOrNull(
                            cursor.getColumnIndexOrThrow("longitude")
                        ),

                        serverDiagnosisId = cursor.getLongOrNull(
                            cursor.getColumnIndexOrThrow("server_id")
                        ),

                        serverImageId = cursor.getLongOrNull(
                            cursor.getColumnIndexOrThrow("server_image_id")
                        ),

                        imageSyncStatus = cursor.getString(
                            cursor.getColumnIndexOrThrow("optimized_sync_status")
                        ),

                        diagnosisSyncStatus = cursor.getString(
                            cursor.getColumnIndexOrThrow("sync_status")
                        ),

                        sideLeaf = cursor.getString(
                            cursor.getColumnIndexOrThrow("side_leaf")
                        ),

                        detectedLeafConditions = detectedLeafConditions
                    )
                )
            }
        }

        return result
    }

    fun updateDiagnosisSyncStatus(
        diagnosisId: Long,
        status: String
    ) {
        val db = dbHelper.writableDatabase

        val values = ContentValues().apply {
            put("sync_status", status)
        }

        db.update(
            "diagnoses",
            values,
            "id = ?",
            arrayOf(diagnosisId.toString())
        )

        db.close()
    }

    fun updateImageSyncStatus(
        imageUuid: String,
        status: String,
        serverImageId: Long? = null
    ) {
        val values = ContentValues().apply {
            put("optimized_sync_status", status)

            serverImageId?.let {
                put("server_image_id", it)
            }
        }

        dbHelper.writableDatabase.update(
            "images_metadata",
            values,
            "client_uuid = ?",
            arrayOf(imageUuid)
        )
    }

    fun updateDiagnosisServerId(
        diagnosisId: Long,
        serverId: Long
    ) {
        val values = ContentValues().apply {
            put("server_id", serverId)
            put("sync_status", "LOCAL")
        }

        dbHelper.writableDatabase.update(
            "diagnoses",
            values,
            "id = ?",
            arrayOf(diagnosisId.toString())
        )
    }

    fun getDiagnosisSyncStatus(id: Long): String? {
        val db = dbHelper.readableDatabase

        db.rawQuery(
            "SELECT sync_status FROM diagnoses WHERE id = ?",
            arrayOf(id.toString())
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }

    fun getImageSyncStatus(uuid: String): String? {
        val db = dbHelper.readableDatabase

        db.rawQuery(
            "SELECT optimized_sync_status FROM images_metadata WHERE client_uuid = ?",
            arrayOf(uuid)
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }

    fun getServerDiagnosisId(diagnosisId: Long): Long? {
        val db = dbHelper.readableDatabase

        val cursor = db.rawQuery(
            """
        SELECT server_id
        FROM diagnoses
        WHERE id = ?
        """.trimIndent(),
            arrayOf(diagnosisId.toString())
        )

        return cursor.use {
            if (it.moveToFirst() && !it.isNull(0)) {
                it.getLong(0)
            } else {
                null
            }
        }
    }
}