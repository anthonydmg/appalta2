package pe.inicteluni.appalta2.data

import pe.inicteluni.appalta2.data.db.DatabaseManager
import pe.inicteluni.appalta2.data.db.SharedPrefManager
import pe.inicteluni.appalta2.data.models.User

class UserRepository(
    private val dbManager: DatabaseManager,
    private val prefs: SharedPrefManager,
){
     fun getLocalUserByEmail(email: String): User? {
        val user = dbManager.getUser(email)
        return user
    }

    fun getActiveUser():  User? {
        val active_user_email = prefs.getActiveUser()
        if (active_user_email != null){
            return dbManager.getUser(active_user_email)
        }
        return null
    }
}