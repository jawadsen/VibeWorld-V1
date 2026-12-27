package com.vibeworld.app.data.repository

import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.vibeworld.app.data.model.UserModel
import kotlinx.coroutines.tasks.await

object UserRepository {
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    private val usersCol get() = db.collection("users")

    suspend fun getOrCreateUser(firebaseUser: FirebaseUser): Result<UserModel> {
        return try {
            val docRef = usersCol.document(firebaseUser.uid)
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                val existing = snapshot.toObject(UserModel::class.java)
                    ?: UserModel(uid = firebaseUser.uid)
                Result.success(existing)
            } else {
                val newUser = UserModel(
                    uid = firebaseUser.uid,
                    name = firebaseUser.displayName.orEmpty(),
                    email = firebaseUser.email.orEmpty(),
                    photoUrl = firebaseUser.photoUrl?.toString().orEmpty(),
                    role = "member",
                    coinsBalance = 0L,
                    freeTrialUsed = false,
                    onboardingCompleted = false,
                    profileCompleted = false,
                    createdAt = System.currentTimeMillis()
                )
                docRef.set(newUser).await()
                Result.success(newUser)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUser(uid: String): Result<UserModel?> {
        return try {
            val doc = usersCol.document(uid).get().await()
            Result.success(doc.toObject(UserModel::class.java))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun completeOnboarding(
        uid: String,
        gender: String,
        age: Int,
        photoUrl: String?
    ): Result<Unit> {
        return try {
            val updates = mutableMapOf<String, Any>(
                "gender" to gender,
                "age" to age,
                "onboardingCompleted" to true
            )
            if (!photoUrl.isNullOrBlank()) {
                updates["photoUrl"] = photoUrl
            }
            usersCol.document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
