package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.Advertisement
import com.example.data.model.GameIdProduct
import com.example.data.model.OrderRequest
import com.example.data.model.PromoBanner
import com.example.data.model.SupportConfig
import com.example.data.model.SupportMessage
import com.example.data.model.UserProfile
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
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

class MarketplaceRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        Firebase.auth
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun handleStreamError(error: Throwable, op: OperationType, path: String, expectedUid: String? = null): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && (expectedUid == null || auth.currentUser?.uid == expectedUid)) {
            handleFirestoreError(exceptionToLog, op, path, auth)
        }
        throw error
    }

    // --- Admin Verification ---

    suspend fun isCurrentUserAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (user.email.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified) {
            return true
        }
        val path = "$COL_ADMINS/${user.uid}"
        return try {
            db.collection(COL_ADMINS).document(user.uid).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Permission denied means user is not an admin document owner
            false
        }
    }

    // --- User Profile ---

    suspend fun ensureUserProfileExists(
        displayName: String,
        email: String,
        photoUrl: String
    ): Result<UserProfile> = runCatching {
        val uid = requireUserId()
        val docRef = db.collection(COL_USERS).document(uid)
        val snapshot = docRef.get().await()
        if (snapshot.exists()) {
            snapshot.toObject(UserProfile::class.java, ServerTimestampBehavior.ESTIMATE)
                ?: UserProfile(id = uid, userId = uid, displayName = displayName, email = email, photoUrl = photoUrl)
        } else {
            val safeName = displayName.ifBlank { email.substringBefore('@').ifBlank { "Player" } }.take(80)
            val safeEmail = email.ifBlank { "user@example.com" }.take(120)
            val payload = mapOf(
                "userId" to uid,
                "displayName" to safeName,
                "email" to safeEmail,
                "phone" to "",
                "bgmiIgn" to "",
                "photoUrl" to photoUrl.take(500),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            docRef.get().await().toObject(UserProfile::class.java, ServerTimestampBehavior.ESTIMATE)
                ?: UserProfile(id = uid, userId = uid, displayName = safeName, email = safeEmail, photoUrl = photoUrl)
        }
    }.onFailure { e ->
        if (e !is CancellationException) {
            handleFirestoreError(e, OperationType.WRITE, "$COL_USERS/${auth.currentUser?.uid}", auth)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "$COL_USERS/$userId"
        emitAll(
            db.collection(COL_USERS).document(userId)
                .snapshots()
                .map { it.toObject(UserProfile::class.java, ServerTimestampBehavior.ESTIMATE) }
                .catch { handleStreamError(it, OperationType.GET, path, userId) }
        )
    }

    suspend fun updateUserProfile(
        displayName: String,
        phone: String,
        bgmiIgn: String
    ): Result<Unit> = runCatching {
        val uid = requireUserId()
        val docRef = db.collection(COL_USERS).document(uid)
        val updates = mapOf(
            "displayName" to displayName.trim().take(80),
            "phone" to phone.trim().take(20),
            "bgmiIgn" to bgmiIgn.trim().take(40),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        docRef.update(updates).await()
        Unit
    }.onFailure { e ->
        if (e !is CancellationException) {
            handleFirestoreError(e, OperationType.UPDATE, "$COL_USERS/${auth.currentUser?.uid}", auth)
        }
    }

    // --- Game IDs Catalog ---

    fun observeGameIds(): Flow<List<GameIdProduct>> = flow {
        emitAll(
            db.collection(COL_GAME_IDS)
                .snapshots()
                .map { snap ->
                    snap.toObjects(GameIdProduct::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { handleStreamError(it, OperationType.LIST, COL_GAME_IDS) }
        )
    }

    suspend fun getGameIdById(productId: String): Result<GameIdProduct?> = runCatching {
        val doc = db.collection(COL_GAME_IDS).document(productId).get().await()
        doc.toObject(GameIdProduct::class.java, ServerTimestampBehavior.ESTIMATE)
    }.onFailure { e ->
        if (e !is CancellationException) {
            handleFirestoreError(e, OperationType.GET, "$COL_GAME_IDS/$productId", auth)
        }
    }

    suspend fun saveGameIdProduct(
        existingId: String?,
        name: String,
        priceInr: Long,
        description: String,
        tierInfo: String,
        status: String,
        featured: Boolean,
        imageBase64: String,
        imageUrl: String
    ): Result<String> = runCatching {
        val uid = requireUserId()
        if (existingId.isNullOrBlank()) {
            val docRef = db.collection(COL_GAME_IDS).document()
            val payload = mapOf(
                "name" to name.trim().take(100),
                "priceInr" to priceInr,
                "description" to description.trim().take(1500),
                "tierInfo" to tierInfo.trim().take(120),
                "status" to status,
                "featured" to featured,
                "imageBase64" to imageBase64,
                "imageUrl" to imageUrl.trim().take(500),
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            docRef.id
        } else {
            val docRef = db.collection(COL_GAME_IDS).document(existingId)
            val updates = mapOf(
                "name" to name.trim().take(100),
                "priceInr" to priceInr,
                "description" to description.trim().take(1500),
                "tierInfo" to tierInfo.trim().take(120),
                "status" to status,
                "featured" to featured,
                "imageBase64" to imageBase64,
                "imageUrl" to imageUrl.trim().take(500),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(updates).await()
            existingId
        }
    }.onFailure { e ->
        if (e !is CancellationException) {
            handleFirestoreError(e, OperationType.WRITE, COL_GAME_IDS, auth)
        }
    }

    suspend fun updateProductStatus(productId: String, status: String): Result<Unit> = runCatching {
        requireUserId()
        db.collection(COL_GAME_IDS).document(productId)
            .update(mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp()))
            .await()
        Unit
    }.onFailure { e ->
        if (e !is CancellationException) {
            handleFirestoreError(e, OperationType.UPDATE, "$COL_GAME_IDS/$productId", auth)
        }
    }

    suspend fun deleteGameIdProduct(productId: String): Result<Unit> = runCatching {
        requireUserId()
        db.collection(COL_GAME_IDS).document(productId).delete().await()
        Unit
    }.onFailure { e ->
        if (e !is CancellationException) {
            handleFirestoreError(e, OperationType.DELETE, "$COL_GAME_IDS/$productId", auth)
        }
    }

    // --- Orders ---

    fun observeMyOrders(userId: String): Flow<List<OrderRequest>> = flow {
        emitAll(
            db.collection(COL_ORDERS)
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(OrderRequest::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { handleStreamError(it, OperationType.LIST, COL_ORDERS, userId) }
        )
    }

    fun observeAllOrdersForAdmin(): Flow<List<OrderRequest>> = flow {
        emitAll(
            db.collection(COL_ORDERS)
                .snapshots()
                .map { snap ->
                    snap.toObjects(OrderRequest::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { handleStreamError(it, OperationType.LIST, COL_ORDERS) }
        )
    }

    suspend fun submitOrderRequest(
        product: GameIdProduct,
        customerName: String,
        customerPhone: String,
        customerEmail: String,
        screenshotBase64: String,
        notes: String
    ): Result<String> = runCatching {
        val uid = requireUserId()
        require(product.id.isNotBlank()) { "Invalid Game ID selection" }
        require(product.isAvailable) { "This Game ID has already been sold." }
        require(screenshotBase64.isNotBlank()) { "Please upload a screenshot of the selected Game ID." }

        // Prevent duplicate pending orders by the same customer for the same product
        val existingPending = db.collection(COL_ORDERS)
            .whereEqualTo("userId", uid)
            .whereEqualTo("productId", product.id)
            .get()
            .await()
            .toObjects(OrderRequest::class.java)
            .any { it.status == OrderRequest.STATUS_PENDING }

        if (existingPending) {
            error("You already have a pending order for this Game ID. Check My Orders for updates.")
        }

        val docRef = db.collection(COL_ORDERS).document()
        val payload = mapOf(
            "userId" to uid,
            "productId" to product.id,
            "productName" to product.name.take(100),
            "productPriceInr" to product.priceInr,
            "productImageBase64" to product.imageBase64,
            "customerName" to customerName.trim().take(80),
            "customerPhone" to customerPhone.trim().take(20),
            "customerEmail" to customerEmail.trim().take(120),
            "screenshotBase64" to screenshotBase64,
            "notes" to notes.trim().take(500),
            "status" to OrderRequest.STATUS_PENDING,
            "adminNote" to "",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        docRef.set(payload).await()
        docRef.id
    }.onFailure { e ->
        if (e !is CancellationException) {
            handleFirestoreError(e, OperationType.CREATE, COL_ORDERS, auth)
        }
    }

    suspend fun updateOrderStatus(
        orderId: String,
        productId: String,
        newStatus: String,
        adminNote: String,
        markProductSoldOnAccept: Boolean = true
    ): Result<Unit> = runCatching {
        requireUserId()
        db.collection(COL_ORDERS).document(orderId)
            .update(
                mapOf(
                    "status" to newStatus,
                    "adminNote" to adminNote.trim().take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            .await()

        if (newStatus == OrderRequest.STATUS_ACCEPTED && markProductSoldOnAccept && productId.isNotBlank()) {
            db.collection(COL_GAME_IDS).document(productId)
                .update(
                    mapOf(
                        "status" to GameIdProduct.STATUS_SOLD,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
        }
        Unit
    }.onFailure { e ->
        if (e !is CancellationException) {
            handleFirestoreError(e, OperationType.UPDATE, "$COL_ORDERS/$orderId", auth)
        }
    }

    // --- Banners ---

    fun observeBanners(): Flow<List<PromoBanner>> = flow {
        emitAll(
            db.collection(COL_BANNERS)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PromoBanner::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .catch { handleStreamError(it, OperationType.LIST, COL_BANNERS) }
        )
    }

    suspend fun saveBanner(
        existingId: String?,
        title: String,
        subtitle: String,
        ctaText: String,
        imageBase64: String,
        active: Boolean,
        sortOrder: Long
    ): Result<String> = runCatching {
        requireUserId()
        if (existingId.isNullOrBlank()) {
            val docRef = db.collection(COL_BANNERS).document()
            docRef.set(
                mapOf(
                    "title" to title.trim().take(100),
                    "subtitle" to subtitle.trim().take(200),
                    "ctaText" to ctaText.trim().take(40),
                    "imageBase64" to imageBase64,
                    "active" to active,
                    "sortOrder" to sortOrder,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            docRef.id
        } else {
            db.collection(COL_BANNERS).document(existingId)
                .update(
                    mapOf(
                        "title" to title.trim().take(100),
                        "subtitle" to subtitle.trim().take(200),
                        "ctaText" to ctaText.trim().take(40),
                        "imageBase64" to imageBase64,
                        "active" to active,
                        "sortOrder" to sortOrder,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            existingId
        }
    }.onFailure { e ->
        if (e !is CancellationException) {
            handleFirestoreError(e, OperationType.WRITE, COL_BANNERS, auth)
        }
    }

    suspend fun deleteBanner(bannerId: String): Result<Unit> = runCatching {
        requireUserId()
        db.collection(COL_BANNERS).document(bannerId).delete().await()
        Unit
    }.onFailure { e ->
        if (e !is CancellationException) {
            handleFirestoreError(e, OperationType.DELETE, "$COL_BANNERS/$bannerId", auth)
        }
    }

    // --- Advertisements ---

    fun observeAdvertisements(): Flow<List<Advertisement>> = flow {
        emitAll(
            db.collection(COL_ADVERTISEMENTS)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Advertisement::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { handleStreamError(it, OperationType.LIST, COL_ADVERTISEMENTS) }
        )
    }

    suspend fun saveAdvertisement(
        existingId: String?,
        title: String,
        description: String,
        badgeText: String,
        targetUrl: String,
        imageBase64: String,
        active: Boolean
    ): Result<String> = runCatching {
        requireUserId()
        if (existingId.isNullOrBlank()) {
            val docRef = db.collection(COL_ADVERTISEMENTS).document()
            docRef.set(
                mapOf(
                    "title" to title.trim().take(100),
                    "description" to description.trim().take(300),
                    "badgeText" to badgeText.trim().take(40),
                    "targetUrl" to targetUrl.trim().take(300),
                    "imageBase64" to imageBase64,
                    "active" to active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            docRef.id
        } else {
            db.collection(COL_ADVERTISEMENTS).document(existingId)
                .update(
                    mapOf(
                        "title" to title.trim().take(100),
                        "description" to description.trim().take(300),
                        "badgeText" to badgeText.trim().take(40),
                        "targetUrl" to targetUrl.trim().take(300),
                        "imageBase64" to imageBase64,
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            existingId
        }
    }.onFailure { e ->
        if (e !is CancellationException) {
            handleFirestoreError(e, OperationType.WRITE, COL_ADVERTISEMENTS, auth)
        }
    }

    suspend fun deleteAdvertisement(adId: String): Result<Unit> = runCatching {
        requireUserId()
        db.collection(COL_ADVERTISEMENTS).document(adId).delete().await()
        Unit
    }.onFailure { e ->
        if (e !is CancellationException) {
            handleFirestoreError(e, OperationType.DELETE, "$COL_ADVERTISEMENTS/$adId", auth)
        }
    }

    // --- Support Config & Messages ---

    fun observeSupportConfig(): Flow<SupportConfig> = flow {
        val path = "$COL_APP_CONFIG/$DOC_SUPPORT"
        emitAll(
            db.collection(COL_APP_CONFIG).document(DOC_SUPPORT)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(SupportConfig::class.java, ServerTimestampBehavior.ESTIMATE)
                            ?: SupportConfig()
                    } else {
                        SupportConfig()
                    }
                }
                .catch { handleStreamError(it, OperationType.GET, path) }
        )
    }

    suspend fun saveSupportConfig(
        supportPhone: String,
        telegramId: String,
        whatsappNumber: String,
        supportHours: String,
        announcement: String
    ): Result<Unit> = runCatching {
        requireUserId()
        db.collection(COL_APP_CONFIG).document(DOC_SUPPORT)
            .set(
                mapOf(
                    "supportPhone" to supportPhone.trim().take(20),
                    "telegramId" to telegramId.trim().take(60),
                    "whatsappNumber" to whatsappNumber.trim().take(20),
                    "supportHours" to supportHours.trim().take(100),
                    "announcement" to announcement.trim().take(200),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            .await()
        Unit
    }.onFailure { e ->
        if (e !is CancellationException) {
            handleFirestoreError(e, OperationType.WRITE, "$COL_APP_CONFIG/$DOC_SUPPORT", auth)
        }
    }

    fun observeMySupportMessages(userId: String): Flow<List<SupportMessage>> = flow {
        emitAll(
            db.collection(COL_SUPPORT_MESSAGES)
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportMessage::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { handleStreamError(it, OperationType.LIST, COL_SUPPORT_MESSAGES, userId) }
        )
    }

    fun observeAllSupportMessagesForAdmin(): Flow<List<SupportMessage>> = flow {
        emitAll(
            db.collection(COL_SUPPORT_MESSAGES)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportMessage::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { handleStreamError(it, OperationType.LIST, COL_SUPPORT_MESSAGES) }
        )
    }

    suspend fun sendSupportMessage(
        customerName: String,
        customerPhone: String,
        subject: String,
        message: String
    ): Result<String> = runCatching {
        val uid = requireUserId()
        val docRef = db.collection(COL_SUPPORT_MESSAGES).document()
        docRef.set(
            mapOf(
                "userId" to uid,
                "customerName" to customerName.trim().take(80),
                "customerPhone" to customerPhone.trim().take(20),
                "subject" to subject.trim().take(120),
                "message" to message.trim().take(1000),
                "status" to SupportMessage.STATUS_OPEN,
                "adminReply" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        docRef.id
    }.onFailure { e ->
        if (e !is CancellationException) {
            handleFirestoreError(e, OperationType.CREATE, COL_SUPPORT_MESSAGES, auth)
        }
    }

    suspend fun resolveSupportMessage(
        messageId: String,
        adminReply: String
    ): Result<Unit> = runCatching {
        requireUserId()
        db.collection(COL_SUPPORT_MESSAGES).document(messageId)
            .update(
                mapOf(
                    "status" to SupportMessage.STATUS_RESOLVED,
                    "adminReply" to adminReply.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            .await()
        Unit
    }.onFailure { e ->
        if (e !is CancellationException) {
            handleFirestoreError(e, OperationType.UPDATE, "$COL_SUPPORT_MESSAGES/$messageId", auth)
        }
    }

    companion object {
        const val COL_USERS = "users"
        const val COL_ADMINS = "admins"
        const val COL_GAME_IDS = "game_ids"
        const val COL_ORDERS = "orders"
        const val COL_BANNERS = "banners"
        const val COL_ADVERTISEMENTS = "advertisements"
        const val COL_APP_CONFIG = "app_config"
        const val COL_SUPPORT_MESSAGES = "support_messages"
        const val DOC_SUPPORT = "support"
        const val BOOTSTRAP_ADMIN_EMAIL = "sgwhsgshsb@gmail.com"
    }
}
