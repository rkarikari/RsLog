package com.radiosport.hamlog.data.db.dao

import androidx.room.*
import com.radiosport.hamlog.data.db.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Query("SELECT * FROM users ORDER BY created_at ASC")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE approved = 1 ORDER BY created_at ASC")
    fun getApprovedUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE pending = 1 ORDER BY created_at ASC")
    fun getPendingUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE callsign = :callsign LIMIT 1")
    suspend fun getUser(callsign: String): UserEntity?

    @Query("SELECT * FROM users WHERE google_sub = :sub LIMIT 1")
    suspend fun getUserByGoogleSub(sub: String): UserEntity?

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUserCount(): Int

    @Query("SELECT COUNT(*) FROM users WHERE role = 'admin'")
    suspend fun getAdminCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: UserEntity)

    @Update
    suspend fun update(user: UserEntity)

    @Delete
    suspend fun delete(user: UserEntity)

    @Query("DELETE FROM users WHERE callsign = :callsign")
    suspend fun deleteByCallsign(callsign: String)

    @Query("UPDATE users SET approved = 1, pending = 0 WHERE callsign = :callsign")
    suspend fun approveUser(callsign: String)

    @Query("UPDATE users SET password_hash = :hash WHERE callsign = :callsign")
    suspend fun updatePassword(callsign: String, hash: String)
}
