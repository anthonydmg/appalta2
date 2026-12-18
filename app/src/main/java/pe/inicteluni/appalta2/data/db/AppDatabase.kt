package pe.inicteluni.appalta2.data.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AppDatabase(context: Context):
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    override fun onCreate(db: SQLiteDatabase){
        // Habilitar claves foráneas
        db.setForeignKeyConstraintsEnabled(true)

        // ==========================================
        // CREACIÓN DE TABLAS
        // ==========================================

        // Tabla de condiciones de las hojas
        db.execSQL(
            """
            CREATE TABLE leaf_conditions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                id_class_model INTEGER NOT NULL,
                name TEXT NOT NULL,
                side_leaf TEXT NOT NULL
                    CHECK (side_leaf IN ('haz', 'enves')),
                pest_taxonomy TEXT,
                description TEXT
            )
            """.trimIndent()
        )

        // Tabla de recomendaciones generales
        db.execSQL(
            """
            CREATE TABLE general_recomendations (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                id_condition INTEGER NOT NULL,
                title_recommendation TEXT,
                recommendation TEXT,
                FOREIGN KEY (id_condition) REFERENCES leaf_conditions(id)
            )
            """.trimIndent()
        )


        // ==========================================
        // 1. HOJA SALUDABLE (HAZ) - MODELO 0
        // ==========================================

        db.execSQL(
            """
            INSERT INTO leaf_conditions (
                id_class_model, name, side_leaf, pest_taxonomy, description
            ) VALUES (
                0,
                'Hoja Saludable',
                'haz',
                NULL,
                'El haz de la hoja de palta se encuentra en buen estado, libre de plagas y daños foliares.'
            )
            """.trimIndent()
        )

        val idHealthyHaz = db.rawQuery(
            "SELECT last_insert_rowid()", null
        ).use { cursor ->
            cursor.moveToFirst()
            cursor.getLong(0)
        }


        // ==========================================
        // 2. ARAÑITA ROJA - MODELO 1
        // ==========================================

        db.execSQL(
            """
            INSERT INTO leaf_conditions (
                id_class_model, name, side_leaf, pest_taxonomy, description
            ) VALUES (
                1,
                'Hoja con Bronceado Foliar por Arañita Roja',
                'haz',
                'Oligonychus punicae',
                'El haz de la hoja de palta presenta signos de bronceado foliar lo cual es causado por plaga de Arañita Roja.'
            )
            """.trimIndent()
        )

        val idRedMite = db.rawQuery(
            "SELECT last_insert_rowid()", null
        ).use { cursor ->
            cursor.moveToFirst()
            cursor.getLong(0)
        }

        // Recomendaciones de Arañita Roja

        db.execSQL(
            """
            INSERT INTO general_recomendations (
                id_condition, title_recommendation, recommendation
            ) VALUES (
                $idRedMite,
                'Controla el polvo',
                'Riega los caminos y lava el follaje, ya que el polvo acumulado favorece la multiplicación de esta plaga.'
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            INSERT INTO general_recomendations (
                id_condition, title_recommendation, recommendation
            ) VALUES (
                $idRedMite,
                'Evita el estrés',
                'Mantén un riego adecuado y una fertilización balanceada en tus plantas.'
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            INSERT INTO general_recomendations (
                id_condition, title_recommendation, recommendation
            ) VALUES (
                $idRedMite,
                'Monitoreo',
                'Revisa constantemente el haz de las hojas maduras, prestando especial atención durante periodos secos y cálidos.'
            )
            """.trimIndent()
        )


        // ==========================================
        // 3. MOSCA BLANCA - MODELO 2
        // ==========================================

        db.execSQL(
            """
            INSERT INTO leaf_conditions (
                id_class_model, name, side_leaf, pest_taxonomy, description
            ) VALUES (
                2,
                'Hoja con Punteado Clorótico por Mosca Blanca',
                'haz',
                'Aleuropleurocelus sp.',
                'El haz de la hoja presenta punteado clorótico ocasionado por la succión de savia por parte de la mosca blanca. Este daño se manifiesta como pequeñas manchas amarillentas distribuidas sobre la superficie foliar y puede afectar la capacidad fotosintética de la planta.'
            )
            """.trimIndent()
        )

        val idWhitefly = db.rawQuery(
            "SELECT last_insert_rowid()", null
        ).use { cursor ->
            cursor.moveToFirst()
            cursor.getLong(0)
        }

        // Recomendaciones de Mosca Blanca

        db.execSQL(
            """
            INSERT INTO general_recomendations (
                id_condition, title_recommendation, recommendation
            ) VALUES (
                $idWhitefly,
                'Mejora la ventilación',
                'Realiza podas para airear la copa del árbol y elimina las malezas que sirven como refugio.'
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            INSERT INTO general_recomendations (
                id_condition, title_recommendation, recommendation
            ) VALUES (
                $idWhitefly,
                'Lavados a presión',
                'Utiliza lavados mecánicos para limpiar la mielecilla y reducir la fumagina.'
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            INSERT INTO general_recomendations (
                id_condition, title_recommendation, recommendation
            ) VALUES (
                $idWhitefly,
                'Monitoreo',
                'Inspecciona regularmente los brotes, flores y hojas tiernas para detectar los focos iniciales de infestación.'
            )
            """.trimIndent()
        )


        // ==========================================
        // 4. QUERESAS (HAZ) - MODELO 3
        // ==========================================

        db.execSQL(
            """
            INSERT INTO leaf_conditions (
                id_class_model, name, side_leaf, pest_taxonomy, description
            ) VALUES (
                3,
                'Hoja con Plaga de Queresas',
                'haz',
                'Fiorinia fioriniae',
                'El haz de la hoja presenta una infestación de queresas (Fiorinia fioriniae), insectos que se alimentan de la savia y provocan debilitamiento de los tejidos foliares.'
            )
            """.trimIndent()
        )

        val idScaleInsectsHaz = db.rawQuery(
            "SELECT last_insert_rowid()", null
        ).use { cursor ->
            cursor.moveToFirst()
            cursor.getLong(0)
        }

        // Recomendaciones de Queresas (haz)

        db.execSQL(
            """
            INSERT INTO general_recomendations (
                id_condition, title_recommendation, recommendation
            ) VALUES (
                $idScaleInsectsHaz,
                'Podas sanitarias',
                'Elimina las ramas muy infestadas para mejorar la ventilación, ya que las queresas prefieren zonas internas y protegidas de la copa.'
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            INSERT INTO general_recomendations (
                id_condition, title_recommendation, recommendation
            ) VALUES (
                $idScaleInsectsHaz,
                'Manejo preventivo',
                'Controla la presencia de hormigas, reduce el polvo y considera el uso preventivo de aceites agrícolas con buena cobertura.'
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            INSERT INTO general_recomendations (
                id_condition, title_recommendation, recommendation
            ) VALUES (
                $idScaleInsectsHaz,
                'Monitoreo',
                'Revisa frutos, hojas y ramillas internas, buscando especialmente las ninfas móviles para aplicar un control oportuno.'
            )
            """.trimIndent()
        )


        // ==========================================
        // 5. NINFAS DE MOSCA BLANCA (ENVÉS) - MODELO 4
        // ==========================================

        db.execSQL(
            """
            INSERT INTO leaf_conditions (
                id_class_model, name, side_leaf, pest_taxonomy, description
            ) VALUES (
                4,
                'Hoja con Plaga de Ninfas de Mosca Blanca',
                'enves',
                'Aleuropleurocelus sp.',
                'El envés de la hoja presenta una infestación de ninfas de mosca blanca (Aleuropleurocelus sp.), insectos que se alimentan de la savia y provocan manchas amarillentas distribuidas sobre la superficie foliar.'
            )
            """.trimIndent()
        )

        val idWhiteflyNymphs = db.rawQuery(
            "SELECT last_insert_rowid()", null
        ).use { cursor ->
            cursor.moveToFirst()
            cursor.getLong(0)
        }

        // Recomendaciones de Ninfas de Mosca Blanca

        db.execSQL(
            """
            INSERT INTO general_recomendations (
                id_condition, title_recommendation, recommendation
            ) VALUES (
                $idWhiteflyNymphs,
                'Podas sanitarias',
                'Elimina las ramas muy infestadas para mejorar la ventilación, ya que las queresas prefieren zonas internas y protegidas de la copa.'
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            INSERT INTO general_recomendations (
                id_condition, title_recommendation, recommendation
            ) VALUES (
                $idWhiteflyNymphs,
                'Mejora la ventilación',
                'Realiza podas para airear la copa del árbol y elimina las malezas que sirven como refugio.'
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            INSERT INTO general_recomendations (
                id_condition, title_recommendation, recommendation
            ) VALUES (
                $idWhiteflyNymphs,
                'Lavados a presión',
                'Utiliza lavados mecánicos para limpiar la mielecilla y reducir la fumagina.'
            )
            """.trimIndent()
        )


        // ==========================================
        // 6. HOJA SALUDABLE (ENVÉS) - MODELO 5
        // ==========================================

        db.execSQL(
            """
            INSERT INTO leaf_conditions (
                id_class_model, name, side_leaf, pest_taxonomy, description
            ) VALUES (
                5,
                'Hoja Saludable',
                'enves',
                NULL,
                'El envés de la hoja de palta se encuentra en buen estado, libre de plagas y enfermedades.'
            )
            """.trimIndent()
        )

        val idHealthyUnderside = db.rawQuery(
            "SELECT last_insert_rowid()", null
        ).use { cursor ->
            cursor.moveToFirst()
            cursor.getLong(0)
        }


        // ==========================================
        // 7. QUERESAS (ENVÉS) - MODELO 7
        // ==========================================

        db.execSQL(
            """
            INSERT INTO leaf_conditions (
                id_class_model, name, side_leaf, pest_taxonomy, description
            ) VALUES (
                7,
                'Hoja con plaga de Queresas',
                'enves',
                'Fiorinia fioriniae',
                'El envés de la hoja de palta presenta una infestación de queresas (Fiorinia fioriniae), insectos que se alimentan de la savia y provocan debilitamiento de los tejidos foliares.'
            )
            """.trimIndent()
        )

        val idScaleInsectsUnderside = db.rawQuery(
            "SELECT last_insert_rowid()", null
        ).use { cursor ->
            cursor.moveToFirst()
            cursor.getLong(0)
        }

        // Recomendaciones de Queresas (envés)

        db.execSQL(
            """
            INSERT INTO general_recomendations (
                id_condition, title_recommendation, recommendation
            ) VALUES (
                $idScaleInsectsUnderside,
                'Podas sanitarias',
                'Elimina las ramas muy infestadas para mejorar la ventilación, ya que las queresas prefieren zonas internas y protegidas de la copa.'
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            INSERT INTO general_recomendations (
                id_condition, title_recommendation, recommendation
            ) VALUES (
                $idScaleInsectsUnderside,
                'Manejo preventivo',
                'Controla la presencia de hormigas, reduce el polvo y considera el uso preventivo de aceites agrícolas con buena cobertura.'
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            INSERT INTO general_recomendations (
                id_condition, title_recommendation, recommendation
            ) VALUES (
                $idScaleInsectsUnderside,
                'Monitoreo',
                'Revisa frutos, hojas y ramillas internas, buscando especialmente las ninfas móviles para aplicar un control oportuno.'
            )
            """.trimIndent()
        )
        // Tabla Imagen
        db.execSQL(
            """
                     CREATE TABLE IF NOT EXISTS images_metadata (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                
                        -- Identificador global de la imagen
                        client_uuid TEXT,
                
                        -- Rutas de las imágenes almacenadas localmente
                        file_path TEXT NOT NULL,
                        optimized_file_path TEXT,
                
                        -- Fecha de captura
                        captured_at INTEGER NOT NULL,
                
                        -- Ubicación opcional
                        latitude REAL,
                        longitude REAL,
                        location_accuracy REAL,
                        location_source TEXT
                            CHECK (
                                location_source IN (
                                    'device_gps',
                                    'image_exif'
                                )
                            ),
                                        
                        -- Estado de sincronización de imagen optimizada
                        optimized_sync_status TEXT NOT NULL DEFAULT 'PENDING'
                            CHECK (optimized_sync_status IN ('PENDING', 'UPLOADED', 'ERROR')),
                
                        -- Estado de respaldo de imagen original
                        original_sync_status TEXT NOT NULL DEFAULT 'PENDING'
                            CHECK (original_sync_status IN ('PENDING', 'UPLOADED', 'ERROR')),
                
                        -- Identificador de imagen en PostgreSQL
                        server_image_id INTEGER,
                        
                        image_type TEXT NOT NULL DEFAULT 'LEAF'
                            CHECK (image_type IN ('LEAF', 'TREE_REFERENCE'))
                    )
                """.trimIndent()
        )
        // Tabla Usuario local
        db.execSQL(
            """
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    email TEXT UNIQUE,
                    password_hash TEXT,
                    firstname TEXT,
                    father_lastname TEXT,
                    mother_lastname TEXT,
                    device_id TEXT,
                    is_verified BOOLEAN DEFAULT 0
                )
            """.trimIndent()
        )
        // Tabla Diagnostico
        db.execSQL(
            """
                     CREATE TABLE IF NOT EXISTS diagnoses (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                
                        -- Identificador global generado en Android
                        client_uuid TEXT,
                
                        -- Identificador del diagnóstico en PostgreSQL
                        server_id INTEGER,
                
                        -- Información del diagnóstico
                        created_date INTEGER NOT NULL,
                        
                         -- Cara de la hoja analizada
                        side_leaf TEXT 
                             CHECK (side_leaf IN ('haz', 'enves')),
    
                        -- Relaciones
                        id_image INTEGER NOT NULL,
                        id_user INTEGER NOT NULL,
                        id_tree INTEGER,
                        -- Estado de sincronización
                        sync_status TEXT DEFAULT 'LOCAL'
                            CHECK (sync_status IN ('LOCAL', "DATA_SYNCED", 'SYNCED', 'ERROR')),
                
                        -- Procedencia del diagnóstico
                        source TEXT DEFAULT 'LOCAL'
                            CHECK (source IN ('LOCAL', 'SERVER')),
                
                        FOREIGN KEY (id_user)
                            REFERENCES users(id),
                
                        FOREIGN KEY (id_image)
                            REFERENCES images_metadata(id)
                            ON DELETE CASCADE
                    )
                """.trimIndent()
        )

        // Tabla de Resultados Multi-etiqueta
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS detected_leaf_conditions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                id_diagnosis INTEGER NOT NULL,
                id_condition INTEGER NOT NULL,
                probability REAL NOT NULL,
                FOREIGN KEY(id_diagnosis) REFERENCES diagnoses(id) ON DELETE CASCADE,
                FOREIGN KEY(id_condition) REFERENCES leaf_conditions(id)
            )
        """.trimIndent()
        )

        db.execSQL(
            """
        CREATE TABLE IF NOT EXISTS app_settings (
            setting_key  TEXT PRIMARY KEY,
            setting_value TEXT NOT NULL
        )
        """.trimIndent()
        )


        // ==========================================
// TABLA DE ÁRBOLES
// ==========================================
        db.execSQL(
            """
    CREATE TABLE IF NOT EXISTS trees (
        id INTEGER PRIMARY KEY AUTOINCREMENT,

        client_uuid TEXT NOT NULL UNIQUE,
        code TEXT NOT NULL,

        crop_field_id INTEGER NOT NULL,
        local_number INTEGER NOT NULL,
        server_id INTEGER,
        description TEXT,

        latitude REAL,
        longitude REAL,
        location_accuracy REAL,

        reference_image_id INTEGER,
        created_by_user_id INTEGER NOT NULL,

        created_at INTEGER NOT NULL,
        updated_at INTEGER NOT NULL,

        sync_status TEXT NOT NULL DEFAULT 'LOCAL'
            CHECK (
                sync_status IN (
                    'LOCAL',
                    'DATA_SYNCED',
                    'SYNCED',
                    'ERROR'
                )
            ),

        FOREIGN KEY (reference_image_id)
            REFERENCES images_metadata(id)
            ON DELETE SET NULL,

        FOREIGN KEY (created_by_user_id)
            REFERENCES users(id)
    )
    """.trimIndent()
        )

        db.execSQL(
            """
    CREATE TABLE IF NOT EXISTS crop_fields (
        id INTEGER PRIMARY KEY,

        field_code TEXT NOT NULL UNIQUE,
        name TEXT NOT NULL,

        department TEXT NOT NULL,
        province TEXT NOT NULL,
        district TEXT NOT NULL,

        crop_common_name TEXT NOT NULL DEFAULT 'Palto',
        crop_scientific_name TEXT NOT NULL DEFAULT 'Persea americana',
        crop_variety TEXT NOT NULL DEFAULT 'Hass',

        created_at TEXT NOT NULL,
        updated_at TEXT NOT NULL,

        synced_at INTEGER NOT NULL
    )
    """.trimIndent()
        )
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        // Eliminar primero las tablas dependientes
        db.execSQL("DROP TABLE IF EXISTS detected_leaf_conditions")
        db.execSQL("DROP TABLE IF EXISTS general_recomendations")

        // Eliminar tablas principales
        db.execSQL("DROP TABLE IF EXISTS diagnoses")
        db.execSQL("DROP TABLE IF EXISTS trees")
        db.execSQL("DROP TABLE IF EXISTS crop_fields")
        db.execSQL("DROP TABLE IF EXISTS leaf_conditions")
        db.execSQL("DROP TABLE IF EXISTS images_metadata")
        db.execSQL("DROP TABLE IF EXISTS users")
        db.execSQL("DROP TABLE IF EXISTS app_settings")

        // Tablas antiguas
        db.execSQL("DROP TABLE IF EXISTS sintoma_detectado")
        db.execSQL("DROP TABLE IF EXISTS diagnostico")
        db.execSQL("DROP TABLE IF EXISTS imagen")
        db.execSQL("DROP TABLE IF EXISTS images")

        // Crear nuevamente toda la estructura
        onCreate(db)
    }


    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    companion object {
        const val DATABASE_NAME = "app_database.db"
        const val DATABASE_VERSION = 50

    }
}