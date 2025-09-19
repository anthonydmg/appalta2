package pe.inicteluni.appalta2.utils

import java.sql.Timestamp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {
    fun timestampToString(timestamp: Long, pattern : String = "yyyy-MM-dd HH:mm:ss"): String {
        val sdf = SimpleDateFormat(pattern,Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun stringToTimestamp(dataString: String, pattern: String = "yyyy-MM-dd HH:mm:ss"):Long?{
        return try {
            val sdf = SimpleDateFormat(pattern, Locale.getDefault())
            sdf.parse(dataString)?.time

        }catch (e: Exception) {
            null
        }
    }
}



