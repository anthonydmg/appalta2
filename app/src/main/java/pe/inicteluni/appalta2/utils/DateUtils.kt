package pe.inicteluni.appalta2.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {
    fun timestampToString(timestamp: Long, pattern : String = "yyyy-MM-dd HH:mm:ss"): String {
        val sdf = SimpleDateFormat(pattern,Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}
