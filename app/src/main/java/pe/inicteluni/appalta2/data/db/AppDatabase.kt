package pe.inicteluni.appalta2.data.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import pe.inicteluni.appalta2.utils.hashPassword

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
                        descripcion TEXT
                    )
                """.trimIndent()
        )

        // Insertar registros por defecto en la tabla Clase
        db.execSQL("INSERT INTO clase_diagnostico (id_clase_modelo, nombre, descripcion) VALUES (0,'Hoja con plaga de Arañita Roja', 'El haz de la hoja de palta presenta signos de daño por plaga de Arañita Roja')")
        db.execSQL("INSERT INTO clase_diagnostico (id_clase_modelo, nombre, descripcion) VALUES (1,'Hoja con plaga de Mosca Blanca', 'El haz de la hoja de palta presenta rastros de daño por plaga de Mosca Blanca')")
        db.execSQL("INSERT INTO clase_diagnostico (id_clase_modelo, nombre, descripcion) VALUES (2,'Hoja con plaga de Mosca Blanca', 'El envés de la hoja de palta presenta rastros de daño por plaga de Mosca Blanca')")
        db.execSQL("INSERT INTO clase_diagnostico (id_clase_modelo, nombre, descripcion) VALUES (3,'Hoja con plaga de Queresas', 'El envés de la hoja de palta presenta plagas de Queresas')")
        db.execSQL("INSERT INTO clase_diagnostico (id_clase_modelo, nombre, descripcion) VALUES (4,'Hoja Saludable', 'El envés de la hoja de palta se encuentra en buen estado, libre de plagas y enfermedades.')")
        db.execSQL("INSERT INTO clase_diagnostico (id_clase_modelo, nombre, descripcion) VALUES (5,'Hoja Saludable', 'El haz de la hoja de palta se encuentra en buen estado, libre de plagas y enfermedades.')")

        // Tabla Imagen
        db.execSQL(
            """
                    CREATE TABLE imagen (
                        id_imagen INTEGER PRIMARY KEY AUTOINCREMENT,
                        ruta_archivo TEXT NOT NULL,
                        fecha_creacion INTEGER NOT NULL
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
        val passwordAdmin = hashPassword("Inictel123.")

        db.execSQL(
            """
        INSERT INTO users (
            email,
            password_hash,
            firstname,
            father_lastname,
            mother_lastname,
            device_id,
            is_verified
        ) VALUES (?, ?, ?, ?, ?, ?, ?)
        """.trimIndent(),
                arrayOf<Any?>(
                    "admin.palta2@inictel-uni.edu.pe",
                    passwordAdmin,
                    "admin",
                    "palta2",
                    "didt",
                    null,
                    1
                )
            )

        // Tabla Diagnostico
        db.execSQL(
            """
                    CREATE TABLE diagnostico (
                        id_diagnostico INTEGER PRIMARY KEY AUTOINCREMENT,
                        fecha_creacion INTEGER NOT NULL,
                        descripcion TEXT,
                        id_clase INTEGER NOT NULL,
                        probabilidad REAL NOT NULL,
                        id_imagen INTEGER NOT NULL,
                        id_user INTEGER NOT NULL,
                        FOREIGN KEY (id_user) REFERENCES users(id),
                        FOREIGN KEY(id_clase) REFERENCES clase_diagnostico(id_clase),
                        FOREIGN KEY(id_imagen) REFERENCES imagen(id_imagen) ON DELETE CASCADE
                    )
                """.trimIndent()
        )

    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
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
        const val DATABASE_VERSION = 15

    }
}