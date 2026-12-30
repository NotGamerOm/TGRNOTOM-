package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.ADMIN_EMAIL
import com.example.data.model.AppContent
import com.example.data.model.CommunityPost
import com.example.data.model.DeviceSpec
import com.example.data.model.DeviceSubmission
import com.example.data.model.Playstyle
import com.example.data.model.PostComment
import com.example.data.model.SavedProfile
import com.example.data.model.SensitivityNumbers
import com.example.data.model.SubmissionStatus
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class HubRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUser(): FirebaseUser =
        auth.currentUser ?: throw IllegalStateException("Please sign in with Google first.")

    private fun <T> safeSnapshotFlow(
        path: String,
        operation: OperationType,
        expectedUid: String,
        source: Flow<T>
    ): Flow<T> = source.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operation, path)
        }
        throw error
    }

    // --- User Profile ---
    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> = runFirestoreWrite(
        path = "users/${user.uid}",
        operation = OperationType.WRITE
    ) {
        val docRef = db.collection("users").document(user.uid)
        val snap = docRef.get().await()
        val displayName = (user.displayName?.trim().takeUnless { it.isNullOrBlank() } ?: "Player").take(60)
        if (!snap.exists()) {
            val payload = mutableMapOf<String, Any>(
                "userId" to user.uid,
                "displayName" to displayName,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            user.email?.takeIf { it.isNotBlank() }?.let { payload["email"] = it.take(120) }
            user.photoUrl?.toString()?.takeIf { it.isNotBlank() }?.let { payload["photoUrl"] = it.take(500) }
            docRef.set(payload).await()
        } else {
            val update = mutableMapOf<String, Any>(
                "displayName" to displayName,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            user.email?.takeIf { it.isNotBlank() }?.let { update["email"] = it.take(120) }
            user.photoUrl?.toString()?.takeIf { it.isNotBlank() }?.let { update["photoUrl"] = it.take(500) }
            docRef.update(update).await()
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            safeSnapshotFlow(
                path = path,
                operation = OperationType.GET,
                expectedUid = userId,
                source = db.collection("users").document(userId).snapshots()
                    .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            )
        )
    }

    suspend fun checkIsAdmin(user: FirebaseUser): Boolean {
        if (user.isEmailVerified && user.email.equals(ADMIN_EMAIL, ignoreCase = false)) {
            return true
        }
        return try {
            db.collection("admins").document(user.uid).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
    }

    suspend fun updateSelectedDevice(deviceId: String, ramGb: Int): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return runFirestoreWrite("users/$uid", OperationType.UPDATE) {
            db.collection("users").document(uid).update(
                mapOf(
                    "selectedDeviceId" to deviceId.take(128),
                    "selectedRamGb" to ramGb.toLong().coerceIn(2L, 24L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    // --- Saved Sensitivity Profiles ---
    fun observeSavedProfiles(userId: String): Flow<List<SavedProfile>> = flow {
        val path = "users/$userId/savedProfiles"
        emitAll(
            safeSnapshotFlow(
                path = path,
                operation = OperationType.LIST,
                expectedUid = userId,
                source = db.collection("users").document(userId).collection("savedProfiles")
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(SavedProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                    }
            )
        )
    }

    suspend fun saveProfile(
        label: String,
        device: DeviceSpec,
        ramGb: Int,
        playstyle: Playstyle,
        numbers: SensitivityNumbers,
        notes: String = "",
        favorite: Boolean = true
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("users").document(uid).collection("savedProfiles").document()
        return runFirestoreWrite(docRef.path, OperationType.CREATE) {
            val cleanLabel = label.trim().ifBlank { "${device.model} ${playstyle.displayName}" }.take(60)
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "label" to cleanLabel,
                "deviceId" to device.id.take(128),
                "deviceName" to device.fullName.take(80),
                "brand" to device.brand.take(40),
                "ramGb" to ramGb.toLong().coerceIn(2L, 24L),
                "refreshRateHz" to device.refreshRateHz.coerceIn(60L, 240L),
                "touchSamplingHz" to device.touchSamplingHz.coerceIn(60L, 1000L),
                "playstyle" to playstyle.name,
                "general" to numbers.general.toLong().coerceIn(0L, 200L),
                "redDot" to numbers.redDot.toLong().coerceIn(0L, 200L),
                "scope2x" to numbers.scope2x.toLong().coerceIn(0L, 200L),
                "scope4x" to numbers.scope4x.toLong().coerceIn(0L, 200L),
                "sniperScope" to numbers.sniperScope.toLong().coerceIn(0L, 200L),
                "freeLook" to numbers.freeLook.toLong().coerceIn(0L, 200L),
                "favorite" to favorite,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            notes.trim().takeIf { it.isNotEmpty() }?.let { payload["notes"] = it.take(300) }
            docRef.set(payload).await()
        }
    }

    suspend fun toggleFavoriteProfile(profileId: String, favorite: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/savedProfiles/$profileId"
        return runFirestoreWrite(path, OperationType.UPDATE) {
            db.document(path).update(
                mapOf(
                    "favorite" to favorite,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun deleteSavedProfile(profileId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/savedProfiles/$profileId"
        return runFirestoreWrite(path, OperationType.DELETE) {
            db.document(path).delete().await()
        }
    }

    // --- Shared Devices Catalog (Admin writes) ---
    fun observeCloudDevices(userId: String): Flow<List<DeviceSpec>> = flow {
        val path = "devices"
        emitAll(
            safeSnapshotFlow(
                path = path,
                operation = OperationType.LIST,
                expectedUid = userId,
                source = db.collection("devices")
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(DeviceSpec::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .map { it.copy(source = "CLOUD") }
                    }
            )
        )
    }

    suspend fun upsertDevice(device: DeviceSpec, existingId: String? = null): Result<Unit> {
        val sanitizedId = (existingId?.takeIf { it.isNotBlank() }
            ?: "${device.brand}_${device.model}"
                .lowercase()
                .replace(Regex("[^a-z0-9]+"), "_")
                .trim('_')
                .take(80)
                .ifBlank { "dev_${System.currentTimeMillis()}" })
        val docRef = db.collection("devices").document(sanitizedId)
        val isCreate = existingId.isNullOrBlank()
        return runFirestoreWrite(docRef.path, if (isCreate) OperationType.CREATE else OperationType.UPDATE) {
            if (isCreate) {
                val existingSnap = docRef.get().await()
                if (existingSnap.exists()) {
                    docRef.update(device.toFirestoreMap(isCreate = false)).await()
                } else {
                    docRef.set(device.toFirestoreMap(isCreate = true)).await()
                }
            } else {
                docRef.update(device.toFirestoreMap(isCreate = false)).await()
            }
        }
    }

    suspend fun deleteDevice(deviceId: String): Result<Unit> = runFirestoreWrite(
        path = "devices/$deviceId",
        operation = OperationType.DELETE
    ) {
        db.collection("devices").document(deviceId).delete().await()
    }

    // --- Community Posts, Likes & Comments ---
    fun observeCommunityPosts(userId: String): Flow<List<CommunityPost>> = flow {
        val path = "communityPosts"
        emitAll(
            safeSnapshotFlow(
                path = path,
                operation = OperationType.LIST,
                expectedUid = userId,
                source = db.collection("communityPosts")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .limit(100)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(CommunityPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
            )
        )
    }

    suspend fun createCommunityPost(
        title: String,
        body: String,
        deviceName: String,
        brand: String,
        ramGb: Int,
        playstyle: Playstyle,
        numbers: SensitivityNumbers
    ): Result<Unit> {
        val user = try { requireUser() } catch (e: Exception) { return Result.failure(e) }
        val docRef = db.collection("communityPosts").document()
        return runFirestoreWrite(docRef.path, OperationType.CREATE) {
            val cleanTitle = title.trim().take(80)
            val cleanBody = body.trim().take(600)
            require(cleanTitle.length >= 3) { "Title must be at least 3 characters." }
            require(cleanBody.length >= 5) { "Description must be at least 5 characters." }
            val payload = mapOf(
                "authorId" to user.uid,
                "authorName" to (user.displayName?.trim().takeUnless { it.isNullOrBlank() } ?: "Player").take(60),
                "deviceName" to deviceName.trim().ifBlank { "Custom Phone" }.take(80),
                "brand" to brand.trim().ifBlank { "Other" }.take(40),
                "ramGb" to ramGb.toLong().coerceIn(2L, 24L),
                "playstyle" to playstyle.name,
                "title" to cleanTitle,
                "body" to cleanBody,
                "general" to numbers.general.toLong().coerceIn(0L, 200L),
                "redDot" to numbers.redDot.toLong().coerceIn(0L, 200L),
                "scope2x" to numbers.scope2x.toLong().coerceIn(0L, 200L),
                "scope4x" to numbers.scope4x.toLong().coerceIn(0L, 200L),
                "sniperScope" to numbers.sniperScope.toLong().coerceIn(0L, 200L),
                "freeLook" to numbers.freeLook.toLong().coerceIn(0L, 200L),
                "likesCount" to 0L,
                "commentsCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
        }
    }

    suspend fun updatePostSensitivity(
        postId: String,
        title: String,
        body: String,
        numbers: SensitivityNumbers
    ): Result<Unit> = runFirestoreWrite("communityPosts/$postId", OperationType.UPDATE) {
        val cleanTitle = title.trim().take(80)
        val cleanBody = body.trim().take(600)
        require(cleanTitle.length >= 3) { "Title must be at least 3 characters." }
        require(cleanBody.length >= 5) { "Description must be at least 5 characters." }
        db.collection("communityPosts").document(postId).update(
            mapOf(
                "title" to cleanTitle,
                "body" to cleanBody,
                "general" to numbers.general.toLong().coerceIn(0L, 200L),
                "redDot" to numbers.redDot.toLong().coerceIn(0L, 200L),
                "scope2x" to numbers.scope2x.toLong().coerceIn(0L, 200L),
                "scope4x" to numbers.scope4x.toLong().coerceIn(0L, 200L),
                "sniperScope" to numbers.sniperScope.toLong().coerceIn(0L, 200L),
                "freeLook" to numbers.freeLook.toLong().coerceIn(0L, 200L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun deleteCommunityPost(postId: String): Result<Unit> = runFirestoreWrite(
        path = "communityPosts/$postId",
        operation = OperationType.DELETE
    ) {
        db.collection("communityPosts").document(postId).delete().await()
    }

    fun observeUserLikedPostIds(userId: String, postIds: List<String>): Flow<Set<String>> = flow {
        // Lightweight per-post like check invoked when viewing feed
        val liked = mutableSetOf<String>()
        for (postId in postIds.take(40)) {
            try {
                val doc = db.collection("communityPosts").document(postId)
                    .collection("likes").document(userId).get().await()
                if (doc.exists()) liked.add(postId)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Skip individual transient error
            }
        }
        emit(liked)
    }

    suspend fun toggleLike(postId: String, currentlyLiked: Boolean): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val postRef = db.collection("communityPosts").document(postId)
        val likeRef = postRef.collection("likes").document(uid)
        return runFirestoreWrite(postRef.path, OperationType.UPDATE) {
            val postSnap = postRef.get().await()
            val currentCount = postSnap.getLong("likesCount") ?: 0L
            val likeSnap = likeRef.get().await()
            val isActuallyLiked = likeSnap.exists()
            val batch = db.batch()
            if (isActuallyLiked) {
                if (currentCount > 0L) {
                    batch.delete(likeRef)
                    batch.update(
                        postRef,
                        mapOf(
                            "likesCount" to (currentCount - 1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    batch.delete(likeRef)
                }
                batch.commit().await()
                false
            } else {
                batch.set(
                    likeRef,
                    mapOf(
                        "userId" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    postRef,
                    mapOf(
                        "likesCount" to (currentCount + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
                true
            }
        }
    }

    fun observeComments(postId: String, userId: String): Flow<List<PostComment>> = flow {
        val path = "communityPosts/$postId/comments"
        emitAll(
            safeSnapshotFlow(
                path = path,
                operation = OperationType.LIST,
                expectedUid = userId,
                source = db.collection("communityPosts").document(postId).collection("comments")
                    .orderBy("createdAt", Query.Direction.ASCENDING)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(PostComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
            )
        )
    }

    suspend fun addComment(postId: String, body: String): Result<Unit> {
        val user = try { requireUser() } catch (e: Exception) { return Result.failure(e) }
        val postRef = db.collection("communityPosts").document(postId)
        val commentRef = postRef.collection("comments").document()
        return runFirestoreWrite(commentRef.path, OperationType.CREATE) {
            val cleanBody = body.trim().take(400)
            require(cleanBody.isNotEmpty()) { "Comment cannot be empty." }
            val currentCount = postRef.get().await().getLong("commentsCount") ?: 0L
            val batch = db.batch()
            batch.set(
                commentRef,
                mapOf(
                    "authorId" to user.uid,
                    "authorName" to (user.displayName?.trim().takeUnless { it.isNullOrBlank() } ?: "Player").take(60),
                    "body" to cleanBody,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                postRef,
                mapOf(
                    "commentsCount" to (currentCount + 1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
        }
    }

    suspend fun deleteComment(postId: String, commentId: String): Result<Unit> {
        val postRef = db.collection("communityPosts").document(postId)
        val commentRef = postRef.collection("comments").document(commentId)
        return runFirestoreWrite(commentRef.path, OperationType.DELETE) {
            val currentCount = postRef.get().await().getLong("commentsCount") ?: 0L
            val batch = db.batch()
            batch.delete(commentRef)
            if (currentCount > 0L) {
                batch.update(
                    postRef,
                    mapOf(
                        "commentsCount" to (currentCount - 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
        }
    }

    // --- Device Submissions ---
    fun observeMySubmissions(userId: String): Flow<List<DeviceSubmission>> = flow {
        val path = "deviceSubmissions"
        emitAll(
            safeSnapshotFlow(
                path = path,
                operation = OperationType.LIST,
                expectedUid = userId,
                source = db.collection("deviceSubmissions")
                    .whereEqualTo("userId", userId)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(DeviceSubmission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    }
            )
        )
    }

    fun observeAllSubmissionsAdmin(userId: String): Flow<List<DeviceSubmission>> = flow {
        val path = "deviceSubmissions"
        emitAll(
            safeSnapshotFlow(
                path = path,
                operation = OperationType.LIST,
                expectedUid = userId,
                source = db.collection("deviceSubmissions")
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(DeviceSubmission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    }
            )
        )
    }

    suspend fun submitDeviceRequest(
        brand: String,
        model: String,
        ramGb: Int,
        refreshRateHz: Int,
        touchSamplingHz: Int,
        notes: String
    ): Result<Unit> {
        val user = try { requireUser() } catch (e: Exception) { return Result.failure(e) }
        val docRef = db.collection("deviceSubmissions").document()
        return runFirestoreWrite(docRef.path, OperationType.CREATE) {
            val cleanBrand = brand.trim().take(40)
            val cleanModel = model.trim().take(80)
            require(cleanBrand.isNotEmpty()) { "Brand is required." }
            require(cleanModel.length >= 2) { "Model must be at least 2 characters." }
            val payload = mutableMapOf<String, Any>(
                "userId" to user.uid,
                "authorName" to (user.displayName?.trim().takeUnless { it.isNullOrBlank() } ?: "Player").take(60),
                "brand" to cleanBrand,
                "model" to cleanModel,
                "ramGb" to ramGb.toLong().coerceIn(2L, 24L),
                "refreshRateHz" to refreshRateHz.toLong().coerceIn(60L, 240L),
                "touchSamplingHz" to touchSamplingHz.toLong().coerceIn(60L, 1000L),
                "status" to SubmissionStatus.PENDING.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            notes.trim().takeIf { it.isNotEmpty() }?.let { payload["notes"] = it.take(300) }
            docRef.set(payload).await()
        }
    }

    suspend fun reviewSubmission(
        submission: DeviceSubmission,
        approve: Boolean
    ): Result<Unit> = runFirestoreWrite("deviceSubmissions/${submission.id}", OperationType.UPDATE) {
        val newStatus = if (approve) SubmissionStatus.APPROVED else SubmissionStatus.REJECTED
        db.collection("deviceSubmissions").document(submission.id).update(
            mapOf(
                "status" to newStatus.name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        if (approve) {
            upsertDevice(
                DeviceSpec(
                    brand = submission.brand,
                    model = submission.model,
                    ramOptionsGb = listOf(submission.ramGb.coerceIn(2L, 24L)),
                    refreshRateHz = submission.refreshRateHz.coerceIn(60L, 240L),
                    touchSamplingHz = submission.touchSamplingHz.coerceIn(60L, 1000L),
                    screenInches = 6.67,
                    chipset = "Community Verified",
                    dpiHint = 450L,
                    baseGeneralOffset = 2L,
                    releaseYear = 2025L
                )
            )
        }
    }

    suspend fun deleteSubmission(submissionId: String): Result<Unit> = runFirestoreWrite(
        path = "deviceSubmissions/$submissionId",
        operation = OperationType.DELETE
    ) {
        db.collection("deviceSubmissions").document(submissionId).delete().await()
    }

    // --- App Content Config (hub_config) ---
    fun observeAppContent(userId: String): Flow<AppContent> = flow {
        val path = "appContent/hub_config"
        emitAll(
            safeSnapshotFlow(
                path = path,
                operation = OperationType.GET,
                expectedUid = userId,
                source = db.collection("appContent").document("hub_config")
                    .snapshots()
                    .map { snap ->
                        snap.toObject(AppContent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: AppContent()
                    }
            )
        )
    }

    suspend fun updateAppContent(
        headline: String,
        announcement: String,
        featuredTip: String,
        creatorNote: String
    ): Result<Unit> {
        val user = try { requireUser() } catch (e: Exception) { return Result.failure(e) }
        val docRef = db.collection("appContent").document("hub_config")
        return runFirestoreWrite(docRef.path, OperationType.WRITE) {
            val payload = mapOf(
                "headline" to headline.trim().ifBlank { "PRECISION TUNING HUB" }.take(120),
                "announcement" to announcement.trim().take(400),
                "featuredTip" to featuredTip.trim().take(300),
                "creatorNote" to creatorNote.trim().take(240),
                "updatedBy" to user.uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
        }
    }

    private suspend fun <T> runFirestoreWrite(
        path: String,
        operation: OperationType,
        block: suspend () -> T
    ): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, operation, path)
        Result.failure(e)
    }
}
