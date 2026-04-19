package com.radiosport.hamlog.data.db.dao

import androidx.room.*
import com.radiosport.hamlog.data.db.entity.QsoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QsoDao {

    @Query("SELECT * FROM qsos WHERE owner = :owner ORDER BY date DESC, time DESC")
    fun getQsosForUser(owner: String): Flow<List<QsoEntity>>

    @Query("SELECT * FROM qsos WHERE owner = :owner ORDER BY logged_at DESC LIMIT :limit")
    fun getRecentQsos(owner: String, limit: Int = 20): Flow<List<QsoEntity>>

    @Query("""
        SELECT * FROM qsos WHERE owner = :owner
        AND (call LIKE '%' || :q || '%'
          OR name LIKE '%' || :q || '%'
          OR qth  LIKE '%' || :q || '%'
          OR dxcc LIKE '%' || :q || '%'
          OR mode LIKE '%' || :q || '%'
          OR band LIKE '%' || :q || '%'
          OR notes LIKE '%' || :q || '%')
        ORDER BY date DESC, time DESC
    """)
    fun searchQsos(owner: String, q: String): Flow<List<QsoEntity>>

    @Query("SELECT COUNT(*) FROM qsos WHERE owner = :owner")
    fun getCount(owner: String): Flow<Int>

    @Query("SELECT COUNT(DISTINCT dxcc) FROM qsos WHERE owner = :owner AND dxcc != ''")
    fun getDxccCount(owner: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM qsos WHERE owner = :owner AND lotw_sent = 1")
    fun getLotwSentCount(owner: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM qsos WHERE owner = :owner AND lotw_confirmed = 1")
    fun getLotwConfirmedCount(owner: String): Flow<Int>

    @Query("SELECT band, COUNT(*) as cnt FROM qsos WHERE owner = :owner GROUP BY band ORDER BY cnt DESC")
    suspend fun getBandBreakdown(owner: String): List<BandCount>

    @Query("SELECT mode, COUNT(*) as cnt FROM qsos WHERE owner = :owner GROUP BY mode ORDER BY cnt DESC")
    suspend fun getModeBreakdown(owner: String): List<ModeCount>

    @Query("SELECT dxcc, COUNT(*) as cnt FROM qsos WHERE owner = :owner AND dxcc != '' GROUP BY dxcc ORDER BY cnt DESC LIMIT 20")
    suspend fun getTopDxcc(owner: String): List<DxccCount>

    @Query("SELECT cont, COUNT(*) as cnt FROM qsos WHERE owner = :owner AND cont != '' GROUP BY cont ORDER BY cnt DESC")
    suspend fun getContinentBreakdown(owner: String): List<ContCount>

    @Query("SELECT * FROM qsos WHERE owner = :owner AND lotw_sent = 0")
    suspend fun getUnsentLotwQsos(owner: String): List<QsoEntity>

    @Query("SELECT * FROM qsos WHERE owner = :owner AND qsl_sent_status != 'confirmed'")
    suspend fun getPendingQslQsos(owner: String): List<QsoEntity>

    @Query("SELECT * FROM qsos WHERE owner = :owner AND synced = 0")
    suspend fun getUnsyncedQsos(owner: String): List<QsoEntity>

    @Query("UPDATE qsos SET lotw_sent = 1 WHERE owner = :owner")
    suspend fun markAllLotwSent(owner: String)

    @Query("UPDATE qsos SET lotw_sent = 0, lotw_confirmed = 0 WHERE owner = :owner")
    suspend fun resetLotwStatus(owner: String)

    @Query("UPDATE qsos SET synced = 1 WHERE owner = :owner")
    suspend fun markAllSynced(owner: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(qso: QsoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(qsos: List<QsoEntity>)

    @Update
    suspend fun update(qso: QsoEntity)

    @Delete
    suspend fun delete(qso: QsoEntity)

    @Query("DELETE FROM qsos WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM qsos WHERE owner = :owner")
    suspend fun deleteAllForUser(owner: String)

    @Query("SELECT * FROM qsos WHERE owner = :owner ORDER BY date DESC, time DESC")
    suspend fun getAllQsosSync(owner: String): List<QsoEntity>
}

data class BandCount(val band: String, val cnt: Int)
data class ModeCount(val mode: String, val cnt: Int)
data class DxccCount(val dxcc: String, val cnt: Int)
data class ContCount(val cont: String, val cnt: Int)
