package com.example.data

import android.content.Context
import com.example.R
import com.example.model.CloudPhone
import com.example.model.DeviceProfile
import com.example.model.PhoneSnapshot
import com.example.model.PhoneStatus
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CloudPhoneRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing cloud phones.")
    }

    fun observePhones(userId: String): Flow<List<CloudPhone>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Authenticated user mismatch" }
        val path = "users/$uid/cloud_phones"
        emitAll(
            db.collection("users").document(uid).collection("cloud_phones")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudPhone::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSnapshots(userId: String): Flow<List<PhoneSnapshot>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Authenticated user mismatch" }
        val path = "users/$uid/snapshots"
        emitAll(
            db.collection("users").document(uid).collection("snapshots")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PhoneSnapshot::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createPhoneFromProfile(
        userId: String,
        profile: DeviceProfile,
        customName: String,
        region: String,
        ramGb: Long,
        storageGb: Long,
        refreshHz: Long,
        foreverMode: Boolean
    ): Result<String> {
        var docPath = "users/$userId/cloud_phones"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing write." }
            val safeName = customName.trim().ifBlank { profile.modelName }.take(50)
            val safeRegion = region.trim().ifBlank { "Singapore" }.take(40)
            val safeRam = ramGb.coerceIn(2L, 64L)
            val safeStorage = storageGb.coerceIn(32L, 2048L)
            val safeHz = refreshHz.coerceIn(60L, 240L)

            val docRef = db.collection("users").document(uid).collection("cloud_phones").document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "name" to safeName,
                "profileId" to profile.id.take(60),
                "osFamily" to profile.osFamily.name,
                "deviceModel" to profile.modelName.take(60),
                "osVersion" to profile.osVersion.take(40),
                "region" to safeRegion,
                "ramGb" to safeRam,
                "storageGb" to safeStorage,
                "refreshHz" to safeHz,
                "status" to PhoneStatus.RUNNING.name,
                "foreverMode" to foreverMode,
                "darkAppearance" to true,
                "wallpaperIndex" to 0L,
                "installedApps" to CloudPhone.DEFAULT_CLOUD_APPS,
                "notesText" to "${profile.modelName} provisioned in $safeRegion with Forever Time enabled.",
                "uptimeMinutes" to 1L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updatePowerState(
        userId: String,
        phoneId: String,
        status: PhoneStatus,
        foreverMode: Boolean,
        uptimeMinutes: Long
    ): Result<Unit> {
        var docPath = "users/$userId/cloud_phones/$phoneId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing write." }
            require(phoneId.isNotBlank()) { "Phone ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("cloud_phones").document(phoneId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "status" to status.name,
                    "foreverMode" to foreverMode,
                    "uptimeMinutes" to uptimeMinutes.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateSpecsAndConfig(
        userId: String,
        phoneId: String,
        name: String,
        region: String,
        ramGb: Long,
        storageGb: Long,
        refreshHz: Long
    ): Result<Unit> {
        var docPath = "users/$userId/cloud_phones/$phoneId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing write." }
            require(phoneId.isNotBlank()) { "Phone ID must not be blank" }
            val safeName = name.trim().take(50)
            require(safeName.isNotEmpty()) { "Phone name must not be empty" }
            val docRef = db.collection("users").document(uid).collection("cloud_phones").document(phoneId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "name" to safeName,
                    "region" to region.trim().ifBlank { "Singapore" }.take(40),
                    "ramGb" to ramGb.coerceIn(2L, 64L),
                    "storageGb" to storageGb.coerceIn(32L, 2048L),
                    "refreshHz" to refreshHz.coerceIn(60L, 240L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateVirtualOsState(
        userId: String,
        phoneId: String,
        darkAppearance: Boolean,
        wallpaperIndex: Long,
        installedApps: List<String>,
        notesText: String
    ): Result<Unit> {
        var docPath = "users/$userId/cloud_phones/$phoneId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing write." }
            require(phoneId.isNotBlank()) { "Phone ID must not be blank" }
            val safeApps = installedApps.distinct().take(20)
            val safeNotes = notesText.take(2000)
            val docRef = db.collection("users").document(uid).collection("cloud_phones").document(phoneId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "darkAppearance" to darkAppearance,
                    "wallpaperIndex" to wallpaperIndex.coerceIn(0L, 10L),
                    "installedApps" to safeApps,
                    "notesText" to safeNotes,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePhone(userId: String, phoneId: String): Result<Unit> {
        var docPath = "users/$userId/cloud_phones/$phoneId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing delete." }
            require(phoneId.isNotBlank()) { "Phone ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("cloud_phones").document(phoneId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createSnapshot(
        userId: String,
        phone: CloudPhone,
        label: String
    ): Result<Unit> {
        var docPath = "users/$userId/snapshots"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing snapshot write." }
            require(phone.id.isNotBlank()) { "Parent phone ID must not be blank" }
            val safeLabel = label.trim().ifBlank { "${phone.name} Snapshot" }.take(60)
            val docRef = db.collection("users").document(uid).collection("snapshots").document()
            docPath = docRef.path
            val computedSizeMb = (240L + phone.installedApps.size * 38L).coerceIn(1L, 100000L)
            val payload = mapOf(
                "userId" to uid,
                "phoneId" to phone.id,
                "phoneName" to phone.name.take(50).ifBlank { phone.deviceModel.take(50) },
                "deviceModel" to phone.deviceModel.take(60),
                "osFamily" to phone.parsedOsFamily.name,
                "label" to safeLabel,
                "installedApps" to phone.installedApps.take(20),
                "notesText" to phone.notesText.take(2000),
                "sizeMb" to computedSizeMb,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun renameSnapshot(userId: String, snapshotId: String, label: String): Result<Unit> {
        var docPath = "users/$userId/snapshots/$snapshotId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing update." }
            require(snapshotId.isNotBlank()) { "Snapshot ID must not be blank" }
            val safeLabel = label.trim().take(60)
            require(safeLabel.isNotEmpty()) { "Snapshot label cannot be blank" }
            val docRef = db.collection("users").document(uid).collection("snapshots").document(snapshotId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "label" to safeLabel,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSnapshot(userId: String, snapshotId: String): Result<Unit> {
        var docPath = "users/$userId/snapshots/$snapshotId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing delete." }
            require(snapshotId.isNotBlank()) { "Snapshot ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("snapshots").document(snapshotId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
