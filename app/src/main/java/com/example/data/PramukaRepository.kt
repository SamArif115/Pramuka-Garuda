package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AnnouncementItem
import com.example.model.ManagedAccount
import com.example.model.ScoutActivity
import com.example.model.ScoutCurriculumData
import com.example.model.ScoutMaterial
import com.example.model.UserProfile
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
import java.util.Date

class PramukaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        auth = Firebase.auth
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna harus masuk dengan Google sebelum mengakses Firestore.")
    }

    private fun userDocRef(uid: String) = db.collection("users").document(uid)

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        val docRef = userDocRef(uid)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun getUserProfile(uid: String): UserProfile? {
        val docRef = userDocRef(uid)
        return try {
            val snap = docRef.get().await()
            if (snap.exists()) {
                snap.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            } else {
                null
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            throw e
        }
    }

    suspend fun registerUserProfile(
        fullName: String,
        school: String,
        gudep: String,
        userLevel: String,
        phoneNumber: String?,
        photoBase64: String?
    ) {
        val uid = requireUserId()
        val docRef = userDocRef(uid)
        val existingSnap = try {
            docRef.get().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            throw e
        }

        val payload = buildMap<String, Any> {
            put("userId", uid)
            put("fullName", fullName.trim())
            put("school", school.trim())
            put("gudep", gudep.trim())
            put("userLevel", userLevel.trim())
            if (!phoneNumber.isNullOrBlank()) {
                put("phoneNumber", phoneNumber.trim())
            }
            if (!photoBase64.isNullOrBlank()) {
                put("photoBase64", photoBase64)
            }
            put("isRegistered", true)
            put("adminAccess", existingSnap.getBoolean("adminAccess") ?: false)
            put("adsRemoved", existingSnap.getBoolean("adsRemoved") ?: false)
            put("updatedAt", FieldValue.serverTimestamp())
            if (!existingSnap.exists()) {
                put("createdAt", FieldValue.serverTimestamp())
            }
        }

        try {
            if (existingSnap.exists()) {
                docRef.update(payload).await()
            } else {
                docRef.set(payload).await()
            }
            seedDefaultContentIfEmpty(uid)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (existingSnap.exists()) OperationType.UPDATE else OperationType.CREATE,
                docRef.path
            )
            throw e
        }
    }

    suspend fun updateProfileDetails(
        fullName: String,
        school: String,
        gudep: String,
        userLevel: String,
        phoneNumber: String?,
        photoBase64: String?
    ) {
        registerUserProfile(fullName, school, gudep, userLevel, phoneNumber, photoBase64)
    }

    suspend fun setAdminAccess(
        granted: Boolean,
        removeAds: Boolean? = null,
        expireAtMillis: Long? = null
    ) {
        val uid = requireUserId()
        val docRef = userDocRef(uid)
        val updates = buildMap<String, Any?> {
            put("adminAccess", granted)
            if (removeAds != null) {
                put("adsRemoved", removeAds)
            }
            if (!granted || removeAds == true) {
                put("adminAccessExpireDate", null)
            } else if (expireAtMillis != null) {
                put("adminAccessExpireDate", Timestamp(Date(expireAtMillis)))
            }
            put("updatedAt", FieldValue.serverTimestamp())
        }
        try {
            docRef.update(updates).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            throw e
        }
    }

    suspend fun expireAdminAccess() {
        val uid = requireUserId()
        val docRef = userDocRef(uid)
        try {
            docRef.update(
                mapOf(
                    "adminAccess" to false,
                    "adminAccessExpireDate" to null,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            throw e
        }
    }

    suspend fun updateWebsiteUrl(websiteUrl: String) {
        val uid = requireUserId()
        val docRef = userDocRef(uid)
        val cleanUrl = websiteUrl.trim()
        try {
            docRef.update(
                mapOf(
                    "websiteUrl" to cleanUrl,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            throw e
        }
    }

    suspend fun seedDefaultContentIfEmpty(uid: String) {
        val userDoc = userDocRef(uid)
        try {
            val annSnap = userDoc.collection("announcements").limit(1).get().await()
            if (annSnap.isEmpty) {
                ScoutCurriculumData.defaultAnnouncements.forEachIndexed { index, (title, subtitle, badge) ->
                    val doc = userDoc.collection("announcements").document("ann_0${index + 1}")
                    doc.set(
                        mapOf(
                            "userId" to uid,
                            "title" to title,
                            "subtitle" to subtitle,
                            "badge" to badge,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            val matSnap = userDoc.collection("materials").limit(1).get().await()
            if (matSnap.isEmpty) {
                ScoutCurriculumData.defaultMaterials.forEach { mat ->
                    val doc = userDoc.collection("materials").document(mat.id)
                    doc.set(
                        mapOf(
                            "userId" to uid,
                            "title" to mat.title,
                            "category" to mat.category,
                            "targetLevel" to mat.targetLevel,
                            "content" to mat.content,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            val actSnap = userDoc.collection("activities").limit(1).get().await()
            if (actSnap.isEmpty) {
                ScoutCurriculumData.defaultActivities.forEach { act ->
                    val doc = userDoc.collection("activities").document(act.id)
                    doc.set(
                        mapOf(
                            "userId" to uid,
                            "title" to act.title,
                            "dateLabel" to act.dateLabel,
                            "location" to act.location,
                            "targetLevel" to act.targetLevel,
                            "description" to act.description,
                            "joined" to act.joined,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userDoc.path)
        }
    }

    // --- Real-time Streams ---

    fun observeAnnouncements(uid: String): Flow<List<AnnouncementItem>> =
        observeSubcollection(uid, "announcements", AnnouncementItem::class.java)

    fun observeMaterials(uid: String): Flow<List<ScoutMaterial>> =
        observeSubcollection(uid, "materials", ScoutMaterial::class.java)

    fun observeActivities(uid: String): Flow<List<ScoutActivity>> =
        observeSubcollection(uid, "activities", ScoutActivity::class.java)

    fun observeManagedAccounts(uid: String): Flow<List<ManagedAccount>> =
        observeSubcollection(uid, "managed_accounts", ManagedAccount::class.java)

    private fun <T> observeSubcollection(
        uid: String,
        collectionName: String,
        clazz: Class<T>
    ): Flow<List<T>> = flow {
        val colRef = userDocRef(uid).collection(collectionName)
        emitAll(
            colRef.snapshots()
                .map { snap ->
                    snap.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, colRef.path)
                    }
                    throw error
                }
        )
    }

    // --- Managed Accounts CRUD ---

    suspend fun saveManagedAccount(
        accountId: String? = null,
        fullName: String,
        school: String,
        gudep: String,
        userLevel: String,
        phoneNumber: String? = null,
        email: String? = null
    ): String {
        val uid = requireUserId()
        val colRef = userDocRef(uid).collection("managed_accounts")
        val docRef = if (accountId.isNullOrBlank()) colRef.document() else colRef.document(accountId)
        val isCreate = accountId.isNullOrBlank()
        val payload = buildMap<String, Any> {
            put("userId", uid)
            put("fullName", fullName.trim())
            put("school", school.trim())
            put("gudep", gudep.trim())
            put("userLevel", userLevel.trim())
            if (!phoneNumber.isNullOrBlank()) put("phoneNumber", phoneNumber.trim())
            if (!email.isNullOrBlank()) put("email", email.trim())
            put("updatedAt", FieldValue.serverTimestamp())
            if (isCreate) put("createdAt", FieldValue.serverTimestamp())
        }
        try {
            if (isCreate) {
                docRef.set(payload).await()
            } else {
                docRef.update(payload).await()
            }
            return docRef.id
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            throw e
        }
    }

    suspend fun deleteManagedAccount(accountId: String) {
        val uid = requireUserId()
        val docRef = userDocRef(uid).collection("managed_accounts").document(accountId)
        try {
            docRef.delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            throw e
        }
    }

    // --- Announcements CRUD ---

    suspend fun saveAnnouncement(
        announcementId: String? = null,
        title: String,
        subtitle: String,
        badge: String
    ): String {
        val uid = requireUserId()
        val colRef = userDocRef(uid).collection("announcements")
        val docRef = if (announcementId.isNullOrBlank()) colRef.document() else colRef.document(announcementId)
        val isCreate = announcementId.isNullOrBlank()
        val payload = buildMap<String, Any> {
            put("userId", uid)
            put("title", title.trim())
            put("subtitle", subtitle.trim())
            put("badge", badge.trim().ifBlank { "Info" })
            put("updatedAt", FieldValue.serverTimestamp())
            if (isCreate) put("createdAt", FieldValue.serverTimestamp())
        }
        try {
            if (isCreate) docRef.set(payload).await() else docRef.update(payload).await()
            return docRef.id
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            throw e
        }
    }

    suspend fun deleteAnnouncement(announcementId: String) {
        val uid = requireUserId()
        val docRef = userDocRef(uid).collection("announcements").document(announcementId)
        try {
            docRef.delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            throw e
        }
    }

    // --- Materials CRUD ---

    suspend fun saveMaterial(
        materialId: String? = null,
        title: String,
        category: String,
        targetLevel: String,
        content: String
    ): String {
        val uid = requireUserId()
        val colRef = userDocRef(uid).collection("materials")
        val docRef = if (materialId.isNullOrBlank()) colRef.document() else colRef.document(materialId)
        val isCreate = materialId.isNullOrBlank()
        val payload = buildMap<String, Any> {
            put("userId", uid)
            put("title", title.trim())
            put("category", category.trim())
            put("targetLevel", targetLevel.trim())
            put("content", content.trim())
            put("updatedAt", FieldValue.serverTimestamp())
            if (isCreate) put("createdAt", FieldValue.serverTimestamp())
        }
        try {
            if (isCreate) docRef.set(payload).await() else docRef.update(payload).await()
            return docRef.id
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            throw e
        }
    }

    suspend fun deleteMaterial(materialId: String) {
        val uid = requireUserId()
        val docRef = userDocRef(uid).collection("materials").document(materialId)
        try {
            docRef.delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            throw e
        }
    }

    // --- Activities CRUD ---

    suspend fun saveActivity(
        activityId: String? = null,
        title: String,
        dateLabel: String,
        location: String,
        targetLevel: String,
        description: String,
        joined: Boolean = false
    ): String {
        val uid = requireUserId()
        val colRef = userDocRef(uid).collection("activities")
        val docRef = if (activityId.isNullOrBlank()) colRef.document() else colRef.document(activityId)
        val isCreate = activityId.isNullOrBlank()
        val payload = buildMap<String, Any> {
            put("userId", uid)
            put("title", title.trim())
            put("dateLabel", dateLabel.trim())
            put("location", location.trim())
            put("targetLevel", targetLevel.trim())
            put("description", description.trim())
            put("joined", joined)
            put("updatedAt", FieldValue.serverTimestamp())
            if (isCreate) put("createdAt", FieldValue.serverTimestamp())
        }
        try {
            if (isCreate) docRef.set(payload).await() else docRef.update(payload).await()
            return docRef.id
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            throw e
        }
    }

    suspend fun toggleActivityJoined(activity: ScoutActivity) {
        val uid = requireUserId()
        val docRef = userDocRef(uid).collection("activities").document(activity.id)
        try {
            docRef.update(
                mapOf(
                    "joined" to !activity.joined,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            throw e
        }
    }

    suspend fun deleteActivity(activityId: String) {
        val uid = requireUserId()
        val docRef = userDocRef(uid).collection("activities").document(activityId)
        try {
            docRef.delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            throw e
        }
    }
}
