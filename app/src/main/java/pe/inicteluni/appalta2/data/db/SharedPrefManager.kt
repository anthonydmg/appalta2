package pe.inicteluni.appalta2.data.db

import android.content.Context

class SharedPrefManager(context: Context){
    private val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    fun saveActiveUser(email: String){
        prefs.edit().putString("active_user_email", email).apply()
    }

    fun getActiveUser(): String? = prefs.getString("active_user_email", null)

    fun clearActiveUser(){
        prefs.edit().remove("active_user_email").apply()
    }

    fun saveTokens(access: String, refresh: String){
        prefs.edit().putString("access_token", access).putString("refresh_token", refresh).apply()
    }

    fun getAccessToken(): String? = prefs.getString("access_token", null)

    fun getRefreshToken(): String? = prefs.getString("refresh_token", null)

    fun clearTokens() = prefs.edit().remove("access_token").remove("refresh_token").apply()
}