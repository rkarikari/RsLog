package com.radiosport.hamlog.data.repository

import com.radiosport.hamlog.data.db.dao.QsoDao
import com.radiosport.hamlog.data.db.entity.toEntity
import com.radiosport.hamlog.data.db.entity.toModel
import com.radiosport.hamlog.data.model.Qso
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QsoRepository @Inject constructor(private val qsoDao: QsoDao) {

    fun getQsos(owner: String): Flow<List<Qso>> =
        qsoDao.getQsosForUser(owner).map { list -> list.map { it.toModel() } }

    fun getRecentQsos(owner: String, limit: Int = 20): Flow<List<Qso>> =
        qsoDao.getRecentQsos(owner, limit).map { list -> list.map { it.toModel() } }

    fun searchQsos(owner: String, query: String): Flow<List<Qso>> =
        qsoDao.searchQsos(owner, query).map { list -> list.map { it.toModel() } }

    fun getQsoCount(owner: String): Flow<Int>     = qsoDao.getCount(owner)
    fun getDxccCount(owner: String): Flow<Int>    = qsoDao.getDxccCount(owner)
    fun getLotwSentCount(owner: String): Flow<Int> = qsoDao.getLotwSentCount(owner)
    fun getLotwConfCount(owner: String): Flow<Int> = qsoDao.getLotwConfirmedCount(owner)

    suspend fun getBandBreakdown(owner: String)  = qsoDao.getBandBreakdown(owner)
    suspend fun getModeBreakdown(owner: String)  = qsoDao.getModeBreakdown(owner)
    suspend fun getTopDxcc(owner: String)        = qsoDao.getTopDxcc(owner)
    suspend fun getContinentBreakdown(owner: String) = qsoDao.getContinentBreakdown(owner)

    suspend fun getUnsentLotwQsos(owner: String): List<Qso>  =
        qsoDao.getUnsentLotwQsos(owner).map { it.toModel() }

    suspend fun getPendingQslQsos(owner: String): List<Qso>  =
        qsoDao.getPendingQslQsos(owner).map { it.toModel() }

    suspend fun getAllQsos(owner: String): List<Qso> =
        qsoDao.getAllQsosSync(owner).map { it.toModel() }

    suspend fun insertQso(qso: Qso)              = qsoDao.insert(qso.toEntity())
    suspend fun updateQso(qso: Qso)              = qsoDao.update(qso.toEntity())
    suspend fun deleteQso(qso: Qso)              = qsoDao.delete(qso.toEntity())
    suspend fun deleteQsoById(id: String)        = qsoDao.deleteById(id)
    suspend fun deleteAllQsos(owner: String)     = qsoDao.deleteAllForUser(owner)
    suspend fun importQsos(qsos: List<Qso>)      = qsoDao.insertAll(qsos.map { it.toEntity() })

    suspend fun markAllLotwSent(owner: String)   = qsoDao.markAllLotwSent(owner)
    suspend fun resetLotwStatus(owner: String)   = qsoDao.resetLotwStatus(owner)
    suspend fun markAllSynced(owner: String)     = qsoDao.markAllSynced(owner)

    suspend fun getUnsyncedQsos(owner: String): List<Qso> =
        qsoDao.getUnsyncedQsos(owner).map { it.toModel() }

    // Smart merge for cloud pull — newest wins per id
    suspend fun mergeCloudeData(owner: String, cloudQsos: List<Qso>) {
        val local = getAllQsos(owner).associateBy { it.id }
        val cloud = cloudQsos.associateBy { it.id }
        val allIds = local.keys + cloud.keys
        val merged = allIds.mapNotNull { id ->
            val l = local[id]; val c = cloud[id]
            when {
                l != null && c != null ->
                    if (l.loggedAt >= c.loggedAt) l else c
                else -> l ?: c
            }
        }
        // Dedup by call+date+band
        val seen = mutableSetOf<String>()
        val deduped = merged.filter { q ->
            val key = "${q.call}|${q.date}|${q.band}"
            seen.add(key)
        }
        qsoDao.deleteAllForUser(owner)
        qsoDao.insertAll(deduped.map { it.toEntity() })
    }
}
