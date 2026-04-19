package com.radiosport.hamlog.data.repository

import com.radiosport.hamlog.data.db.dao.UserDao
import com.radiosport.hamlog.data.db.entity.toEntity
import com.radiosport.hamlog.data.db.entity.toModel
import com.radiosport.hamlog.data.model.User
import com.radiosport.hamlog.data.model.UserRole
import com.radiosport.hamlog.data.prefs.PrefsManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val userDao: UserDao,
    private val prefs: PrefsManager
) {
    val allUsers: Flow<List<User>>     = userDao.getAllUsers().map { it.map { e -> e.toModel() } }
    val approvedUsers: Flow<List<User>> = userDao.getApprovedUsers().map { it.map { e -> e.toModel() } }
    val pendingUsers: Flow<List<User>> = userDao.getPendingUsers().map { it.map { e -> e.toModel() } }

    suspend fun getUserCount() = userDao.getUserCount()
    suspend fun isFirstRun()   = userDao.getUserCount() == 0

    suspend fun getUser(callsign: String): User? = userDao.getUser(callsign)?.toModel()

    // SHA-256 hash: same algorithm as the web app
    fun hashPassword(callsign: String, password: String): String {
        val input = "$callsign:$password"
        val md = MessageDigest.getInstance("SHA-256")
        return md.digest(input.toByteArray()).joinToString("") { "%02x".format(it) }
    }

    sealed class AuthResult {
        data class Success(val user: User) : AuthResult()
        data class Error(val message: String) : AuthResult()
        data object PendingApproval : AuthResult()
    }

    suspend fun login(callsign: String, password: String): AuthResult {
        val call = callsign.uppercase()
        val user = userDao.getUser(call)
            ?: return AuthResult.Error("Callsign not found. Register or contact admin.")

        if (user.pending)
            return AuthResult.PendingApproval

        if (!user.approved)
            return AuthResult.Error("Account not yet approved by admin.")

        if (user.passwordHash.isEmpty())
            return AuthResult.Error("This account uses Google Sign-In.")

        val hash = hashPassword(call, password)
        if (hash != user.passwordHash)
            return AuthResult.Error("Incorrect password.")

        prefs.setSession(call, user.role, user.name, false)
        return AuthResult.Success(user.toModel())
    }

    suspend fun createAdminAccount(callsign: String, name: String, password: String): AuthResult {
        val call = callsign.uppercase()
        if (userDao.getUserCount() > 0)
            return AuthResult.Error("Admin already exists.")
        val hash = hashPassword(call, password)
        val user = User(
            callsign = call, name = name.ifBlank { call },
            role = UserRole.ADMIN, passwordHash = hash,
            approved = true, pending = false
        )
        userDao.insert(user.toEntity())
        prefs.setFirstRunDone()
        return AuthResult.Success(user)
    }

    suspend fun registerOperator(
        callsign: String, name: String, qth: String, password: String
    ): AuthResult {
        val call = callsign.uppercase()
        if (userDao.getUser(call) != null)
            return AuthResult.Error("Callsign already registered.")
        val hash = hashPassword(call, password)
        val user = User(
            callsign = call, name = name.ifBlank { call }, qth = qth,
            role = UserRole.USER, passwordHash = hash,
            approved = false, pending = true
        )
        userDao.insert(user.toEntity())
        return AuthResult.Success(user)
    }

    suspend fun approveUser(callsign: String) = userDao.approveUser(callsign)

    suspend fun deleteUser(callsign: String) = userDao.deleteByCallsign(callsign)

    suspend fun changePassword(callsign: String, oldPass: String, newPass: String, isAdmin: Boolean): AuthResult {
        val user = userDao.getUser(callsign) ?: return AuthResult.Error("User not found.")
        if (!isAdmin) {
            val oldHash = hashPassword(callsign, oldPass)
            if (oldHash != user.passwordHash) return AuthResult.Error("Current password incorrect.")
        }
        val newHash = hashPassword(callsign, newPass)
        userDao.updatePassword(callsign, newHash)
        return AuthResult.Success(user.toModel())
    }

    suspend fun loginWithGoogle(sub: String, email: String, name: String, picUrl: String): AuthResult {
        var user = userDao.getUserByGoogleSub(sub)
        if (user == null) {
            // Try to find by email-derived callsign or create pending
            return AuthResult.Error("Google account not linked. Register first then link Google.")
        }
        if (user.pending)  return AuthResult.PendingApproval
        if (!user.approved) return AuthResult.Error("Account not yet approved.")
        prefs.setSession(user.callsign, user.role, user.name, false)
        return AuthResult.Success(user.toModel())
    }

    suspend fun linkGoogleAccount(callsign: String, sub: String, email: String, name: String, picUrl: String) {
        val user = userDao.getUser(callsign) ?: return
        userDao.insert(user.copy(googleSub = sub, googleEmail = email, googlePicUrl = picUrl))
    }

    suspend fun saveSession(call: String, role: String, name: String, remember: Boolean) {
        prefs.setSession(call, role, name, remember)
    }

    suspend fun clearSession() = prefs.clearSession()
}
