package com.vibeworld.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.vibeworld.app.data.model.HostModel
import kotlinx.coroutines.tasks.await

object HostRepository {
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    private val hostsCol get() = db.collection("hosts")

    suspend fun getApprovedHosts(country: String? = null): Result<List<HostModel>> {
        return try {
            var query = hostsCol.whereEqualTo("status", "approved")
            if (!country.isNullOrBlank()) {
                query = query.whereEqualTo("country", country)
            }
            val snapshot = query.get().await()
            val list = snapshot.documents.mapNotNull { doc ->
                doc.toObject(HostModel::class.java)?.copy(id = doc.id)
            }
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getHostById(hostId: String): Result<HostModel?> {
        return try {
            val doc = hostsCol.document(hostId).get().await()
            val host = doc.toObject(HostModel::class.java)?.copy(id = doc.id)
            Result.success(host)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun submitHostRequest(host: HostModel): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            val payload = host.copy(
                id = host.uid,
                status = "pending",
                isVerified = false,
                isBanned = false,
                isBusy = false,
                createdAt = now,
                updatedAt = now
            )
            hostsCol.document(host.uid).set(payload).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
