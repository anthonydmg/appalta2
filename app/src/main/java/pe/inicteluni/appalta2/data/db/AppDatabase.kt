package pe.inicteluni.appalta2.data.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AppDatabase(context: Context):
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    override fun onCreate(db: SQLiteDatabase){
        // Tabla Clase
        db.execSQL(
            """
                    CREATE TABLE clase_diagnostico (
                        id_clase INTEGER PRIMARY KEY AUTOINCREMENT,
                        id_clase_modelo INTEGER NOT NULL,
                        nombre TEXT NOT NULL,
                        pest_taxonomy TEXT,
                        descripcion TEXT,
                        titulo_recomendacion_1 TEXT,
                        recomendacion_1 TEXT,
                        titulo_recomendacion_2 TEXT,
                        recomendacion_2 TEXT,
                        titulo_recomendacion_3 TEXT,
                        recomendacion_3 TEXT
                    )
                """.trimIndent()
        )

        // Insertar registros por defecto en la tabla Clase
        db.execSQL("INSERT INTO clase_diagnostico (id_clase_modelo, nombre, pest_taxonomy, descripcion, titulo_recomendacion_1, recomendacion_1, titulo_recomendacion_2, recomendacion_2, titulo_recomendacion_3, recomendacion_3) VALUES (0,'Hoja Saludable',NULL, 'El haz de la hoja de palta se encuentra en buen estado, libre de plagas y daños foliares.', NULL, NULL, NULL, NULL, NULL, NULL)")
        db.execSQL("INSERT INTO clase_diagnostico (id_clase_modelo, nombre, pest_taxonomy, descripcion, titulo_recomendacion_1, recomendacion_1, titulo_recomendacion_2, recomendacion_2, titulo_recomendacion_3, recomendacion_3) VALUES (1,'Hoja con Bronciado Foliar por Arañita Roja','Oligonychus punicae', 'El haz de la hoja de palta presenta signos de bronceado foliar lo cual es causado por plaga de Arañita Roja', 'Controla el polvo', 'Riega los caminos y lava el follaje, ya que el polvo acumulado favorece la multiplicación de esta plaga.', 'Evita el estrés', 'Mantén un riego adecuado y una fertilización balanceada en tus plantas.', 'Monitoreo', 'Revisa constantemente el haz de las hojas maduras, prestando especial atención durante periodos secos y cálidos.')")
        db.execSQL("INSERT INTO clase_diagnostico (id_clase_modelo, nombre, pest_taxonomy, descripcion, titulo_recomendacion_1, recomendacion_1, titulo_recomendacion_2, recomendacion_2, titulo_recomendacion_3, recomendacion_3) VALUES (2,'Hoja con Punteado Cloritico por Mosca Blanca','Aleuropleurocelus sp.', 'El haz de la hoja presenta punteado clorótico ocasionado por la succión de savia por parte de la mosca blanca. Este daño se manifiesta como pequeñas manchas amarillentas distribuidas sobre la superficie foliar y puede afectar la capacidad fotosintética de la planta.','Mejora la ventilación', 'Realiza podas para airear la copa del árbol y elimina las malezas que sirven como refugio.', 'Lavados a presión', 'Utiliza lavados mecánicos para limpiar la mielecilla y reducir la fumagina.', 'Monitoreo', 'Inspecciona regularmente los brotes, flores y hojas tiernas para detectar los focos iniciales de infestación.')")
        db.execSQL("INSERT INTO clase_diagnostico (id_clase_modelo, nombre, pest_taxonomy, descripcion, titulo_recomendacion_1, recomendacion_1, titulo_recomendacion_2, recomendacion_2, titulo_recomendacion_3, recomendacion_3) VALUES (3,'Hoja con Plaga de Queresas','Fiorinia sp.', 'El haz de la hoja presenta una infestación de queresas (Fiorinia sp.), insectos que se alimentan de la savia y provocan debilitamiento de los tejidos foliares.', 'Podas sanitarias', 'Elimina las ramas muy infestadas para mejorar la ventilación, ya que las queresas prefieren zonas internas y protegidas de la copa.', 'Manejo preventivo', 'Controla la presencia de hormigas, reduce el polvo y considera el uso preventivo de aceites agrícolas con buena cobertura.', 'Monitoreo', 'Revisa frutos, hojas y ramillas internas, buscando especialmente las \"ninfas móviles\" para aplicar un control oportuno.')")
        db.execSQL("INSERT INTO clase_diagnostico (id_clase_modelo, nombre, pest_taxonomy, descripcion, titulo_recomendacion_1, recomendacion_1, titulo_recomendacion_2, recomendacion_2, titulo_recomendacion_3, recomendacion_3) VALUES (4,'Hoja con Plaga de Ninfas de Mosca Blanca','Aleuropleurocelus sp.', 'El enves de la hoja presenta una infestación de ninfas de mosca blanca (Aleuropleurocelus sp.), insectos que se alimentan de la savia y provocan manchas amarillentas distribuidas sobre la superficie foliar.', 'Podas sanitarias', 'Elimina las ramas muy infestadas para mejorar la ventilación, ya que las queresas prefieren zonas internas y protegidas de la copa.', 'Mejora la ventilación', 'Realiza podas para airear la copa del árbol y elimina las malezas que sirven como refugio.', 'Lavados a presión', 'Utiliza lavados mecánicos para limpiar la mielecilla y reducir la fumagina.')")
        db.execSQL("INSERT INTO clase_diagnostico (id_clase_modelo, nombre, pest_taxonomy, descripcion, titulo_recomendacion_1, recomendacion_1, titulo_recomendacion_2, recomendacion_2, titulo_recomendacion_3, recomendacion_3) VALUES (5,'Hoja Saludable',NULL, 'El enves de la hoja de palta se encuentra en buen estado, libre de plagas y enfermedades.', NULL, NULL, NULL, NULL, NULL, NULL)")
        db.execSQL("INSERT INTO clase_diagnostico (id_clase_modelo, nombre, pest_taxonomy, descripcion, titulo_recomendacion_1, recomendacion_1, titulo_recomendacion_2, recomendacion_2, titulo_recomendacion_3, recomendacion_3) VALUES (7,'Hoja con plaga de Queresas', 'Fiorinia sp.', 'El enves de la hoja de palta presenta de queresas (Fiorinia sp.), insectos que se alimentan de la savia y provocan debilitamiento de los tejidos foliares.', 'Podas sanitarias', 'Elimina las ramas muy infestadas para mejorar la ventilación, ya que las queresas prefieren zonas internas y protegidas de la copa.', 'Manejo preventivo', 'Controla la presencia de hormigas, reduce el polvo y considera el uso preventivo de aceites agrícolas con buena cobertura.', 'Monitoreo', 'Revisa frutos, hojas y ramillas internas, buscando especialmente las \"ninfas móviles\" para aplicar un control oportuno.')")

        // Tabla Imagen
        db.execSQL(
            """
                     CREATE TABLE IF NOT EXISTS imagen (
                        id_imagen INTEGER PRIMARY KEY AUTOINCREMENT,
                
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
                
                        -- Estado de sincronización de imagen optimizada
                        optimized_sync_status TEXT NOT NULL DEFAULT 'PENDING'
                            CHECK (optimized_sync_status IN ('PENDING', 'UPLOADED', 'ERROR')),
                
                        -- Estado de respaldo de imagen original
                        original_sync_status TEXT NOT NULL DEFAULT 'PENDING'
                            CHECK (original_sync_status IN ('PENDING', 'UPLOADED', 'ERROR')),
                
                        -- Identificador de imagen en PostgreSQL
                        server_image_id INTEGER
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
                     CREATE TABLE IF NOT EXISTS diagnostico (
                        id_diagnostico INTEGER PRIMARY KEY AUTOINCREMENT,
                
                        -- Identificador global generado en Android
                        client_uuid TEXT,
                
                        -- Identificador del diagnóstico en PostgreSQL
                        server_id INTEGER,
                
                        -- Información del diagnóstico
                        created_date INTEGER NOT NULL,
                
                        -- Relaciones
                        id_imagen INTEGER NOT NULL,
                        id_user INTEGER NOT NULL,
                
                        -- Estado de sincronización
                        sync_status TEXT DEFAULT 'LOCAL'
                            CHECK (sync_status IN ('LOCAL', 'SYNCED', 'ERROR')),
                
                        -- Procedencia del diagnóstico
                        source TEXT DEFAULT 'LOCAL'
                            CHECK (source IN ('LOCAL', 'SERVER')),
                
                        FOREIGN KEY (id_user)
                            REFERENCES users(id),
                
                        FOREIGN KEY (id_imagen)
                            REFERENCES imagen(id_imagen)
                            ON DELETE CASCADE
                    )
                """.trimIndent()
        )

        // 2. Tabla de Resultados Multi-etiqueta (Las plagas encontradas)
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS sintoma_detectado (
                id_sintoma INTEGER PRIMARY KEY AUTOINCREMENT,
                id_diagnostico INTEGER NOT NULL,
                id_clase INTEGER NOT NULL,
                probabilidad REAL NOT NULL,
                FOREIGN KEY(id_diagnostico) REFERENCES diagnostico(id_diagnostico) ON DELETE CASCADE,
                FOREIGN KEY(id_clase) REFERENCES clase_diagnostico(id_clase)
            )
        """.trimIndent()
        )

    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion >= 29) {
            // 29 -> 30: la cuenta admin precargada tenía una contraseña fija conocida (login offline
            // en cualquier equipo). Se invalida su contraseña sin borrar el historial de diagnósticos:
            // "!" nunca coincide con un hash SHA-256; un login online válido la vuelve a guardar.
            db.execSQL("UPDATE users SET password_hash = '!' WHERE email = 'admin.palta2@inictel-uni.edu.pe'")
            return
        }
        // Versiones muy antiguas: esquema incompatible, se recrea desde cero
        db.execSQL("DROP TABLE IF EXISTS sintoma_detectado")
        db.execSQL("DROP TABLE IF EXISTS diagnostico")
        db.execSQL("DROP TABLE IF EXISTS imagen")
        db.execSQL("DROP TABLE IF EXISTS clase_diagnostico")
        db.execSQL("DROP TABLE IF EXISTS users")
        onCreate(db)
    }


    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    companion object {
        const val DATABASE_NAME = "app_database.db"
        const val DATABASE_VERSION = 32

    }
}