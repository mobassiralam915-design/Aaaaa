package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Advertisement
import com.example.data.model.GameIdProduct
import com.example.data.model.OrderRequest
import com.example.data.model.PromoBanner
import com.example.data.model.SupportConfig
import com.example.data.model.SupportMessage
import com.example.data.model.UserProfile
import com.example.data.repository.MarketplaceRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface ActionFeedback {
    data object Idle : ActionFeedback
    data object InProgress : ActionFeedback
    data class Success(val message: String, val referenceId: String? = null) : ActionFeedback
    data class Error(val message: String) : ActionFeedback
}

@OptIn(ExperimentalCoroutinesApi::class)
class MarketplaceViewModel(
    private val repository: MarketplaceRepository,
    val currentUserId: String,
    private val userDisplayName: String,
    private val userEmail: String,
    private val userPhotoUrl: String
) : ViewModel() {

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _adminSessionUnlocked = MutableStateFlow(false)
    val adminSessionUnlocked: StateFlow<Boolean> = _adminSessionUnlocked.asStateFlow()

    private val _actionFeedback = MutableStateFlow<ActionFeedback>(ActionFeedback.Idle)
    val actionFeedback: StateFlow<ActionFeedback> = _actionFeedback.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfileExists(
                displayName = userDisplayName,
                email = userEmail,
                photoUrl = userPhotoUrl
            )
            _isAdmin.value = repository.isCurrentUserAdmin()
        }
    }

    val userProfile: StateFlow<UserProfile?> = repository.observeUserProfile(currentUserId)
        .catch { error ->
            unwrapAndLogError("userProfile", error)
            emit(null)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = null
        )

    val gameIdsState: StateFlow<UiState<List<GameIdProduct>>> = repository.observeGameIds()
        .asUiState("gameIds")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val bannersState: StateFlow<UiState<List<PromoBanner>>> = repository.observeBanners()
        .asUiState("banners")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val adsState: StateFlow<UiState<List<Advertisement>>> = repository.observeAdvertisements()
        .asUiState("advertisements")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val supportConfig: StateFlow<SupportConfig> = repository.observeSupportConfig()
        .catch { error ->
            unwrapAndLogError("supportConfig", error)
            emit(SupportConfig())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = SupportConfig()
        )

    val myOrdersState: StateFlow<UiState<List<OrderRequest>>> = repository.observeMyOrders(currentUserId)
        .asUiState("myOrders")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val mySupportMessagesState: StateFlow<UiState<List<SupportMessage>>> =
        repository.observeMySupportMessages(currentUserId)
            .asUiState("mySupportMessages")
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val adminOrdersState: StateFlow<UiState<List<OrderRequest>>> = _isAdmin
        .flatMapLatest { admin ->
            if (admin) repository.observeAllOrdersForAdmin().asUiState("adminOrders")
            else flowOf(UiState.Success(emptyList()))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val adminSupportMessagesState: StateFlow<UiState<List<SupportMessage>>> = _isAdmin
        .flatMapLatest { admin ->
            if (admin) repository.observeAllSupportMessagesForAdmin().asUiState("adminSupportMessages")
            else flowOf(UiState.Success(emptyList()))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    fun refreshAdminStatus() {
        viewModelScope.launch {
            _isAdmin.value = repository.isCurrentUserAdmin()
        }
    }

    fun unlockAdminDashboard() {
        if (_isAdmin.value) {
            _adminSessionUnlocked.value = true
        }
    }

    fun lockAdminDashboard() {
        _adminSessionUnlocked.value = false
    }

    fun clearFeedback() {
        _actionFeedback.value = ActionFeedback.Idle
    }

    // --- Customer Actions ---

    fun updateProfile(displayName: String, phone: String, bgmiIgn: String) {
        viewModelScope.launch {
            _actionFeedback.value = ActionFeedback.InProgress
            val res = repository.updateUserProfile(displayName, phone, bgmiIgn)
            _actionFeedback.value = res.fold(
                onSuccess = { ActionFeedback.Success("Profile updated successfully") },
                onFailure = { ActionFeedback.Error(friendlyError(it, "Failed to update profile")) }
            )
        }
    }

    fun submitOrder(
        product: GameIdProduct,
        customerName: String,
        customerPhone: String,
        screenshotBase64: String,
        notes: String
    ) {
        viewModelScope.launch {
            _actionFeedback.value = ActionFeedback.InProgress
            val res = repository.submitOrderRequest(
                product = product,
                customerName = customerName,
                customerPhone = customerPhone,
                customerEmail = userEmail,
                screenshotBase64 = screenshotBase64,
                notes = notes
            )
            _actionFeedback.value = res.fold(
                onSuccess = { orderId ->
                    ActionFeedback.Success("Order submitted to Admin!", referenceId = orderId)
                },
                onFailure = { ActionFeedback.Error(friendlyError(it, "Failed to submit order")) }
            )
        }
    }

    fun sendSupportMessage(
        customerName: String,
        customerPhone: String,
        subject: String,
        message: String
    ) {
        viewModelScope.launch {
            _actionFeedback.value = ActionFeedback.InProgress
            val res = repository.sendSupportMessage(customerName, customerPhone, subject, message)
            _actionFeedback.value = res.fold(
                onSuccess = { ActionFeedback.Success("Support message sent to Admin!") },
                onFailure = { ActionFeedback.Error(friendlyError(it, "Failed to send support message")) }
            )
        }
    }

    // --- Admin Actions ---

    fun saveGameId(
        existingId: String?,
        name: String,
        priceInr: Long,
        description: String,
        tierInfo: String,
        status: String,
        featured: Boolean,
        imageBase64: String,
        imageUrl: String
    ) {
        if (!_isAdmin.value) {
            _actionFeedback.value = ActionFeedback.Error("Unauthorized: Admin access required")
            return
        }
        viewModelScope.launch {
            _actionFeedback.value = ActionFeedback.InProgress
            val res = repository.saveGameIdProduct(
                existingId = existingId,
                name = name,
                priceInr = priceInr,
                description = description,
                tierInfo = tierInfo,
                status = status,
                featured = featured,
                imageBase64 = imageBase64,
                imageUrl = imageUrl
            )
            _actionFeedback.value = res.fold(
                onSuccess = {
                    val label = if (existingId.isNullOrBlank()) "Game ID added!" else "Game ID updated!"
                    ActionFeedback.Success(label)
                },
                onFailure = { ActionFeedback.Error(friendlyError(it, "Failed to save Game ID")) }
            )
        }
    }

    fun toggleProductStatus(product: GameIdProduct) {
        if (!_isAdmin.value) return
        val nextStatus = if (product.isAvailable) GameIdProduct.STATUS_SOLD else GameIdProduct.STATUS_AVAILABLE
        viewModelScope.launch {
            _actionFeedback.value = ActionFeedback.InProgress
            val res = repository.updateProductStatus(product.id, nextStatus)
            _actionFeedback.value = res.fold(
                onSuccess = { ActionFeedback.Success("Marked as ${nextStatus.uppercase()}") },
                onFailure = { ActionFeedback.Error(friendlyError(it, "Failed to update status")) }
            )
        }
    }

    fun deleteGameId(productId: String) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            _actionFeedback.value = ActionFeedback.InProgress
            val res = repository.deleteGameIdProduct(productId)
            _actionFeedback.value = res.fold(
                onSuccess = { ActionFeedback.Success("Game ID deleted") },
                onFailure = { ActionFeedback.Error(friendlyError(it, "Failed to delete Game ID")) }
            )
        }
    }

    fun updateOrderStatus(order: OrderRequest, newStatus: String, adminNote: String, markSold: Boolean) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            _actionFeedback.value = ActionFeedback.InProgress
            val res = repository.updateOrderStatus(order.id, order.productId, newStatus, adminNote, markSold)
            _actionFeedback.value = res.fold(
                onSuccess = { ActionFeedback.Success("Order ${newStatus.uppercase()}") },
                onFailure = { ActionFeedback.Error(friendlyError(it, "Failed to update order")) }
            )
        }
    }

    fun saveBanner(
        existingId: String?,
        title: String,
        subtitle: String,
        ctaText: String,
        imageBase64: String,
        active: Boolean,
        sortOrder: Long
    ) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            _actionFeedback.value = ActionFeedback.InProgress
            val res = repository.saveBanner(existingId, title, subtitle, ctaText, imageBase64, active, sortOrder)
            _actionFeedback.value = res.fold(
                onSuccess = { ActionFeedback.Success("Banner saved!") },
                onFailure = { ActionFeedback.Error(friendlyError(it, "Failed to save banner")) }
            )
        }
    }

    fun deleteBanner(bannerId: String) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            _actionFeedback.value = ActionFeedback.InProgress
            val res = repository.deleteBanner(bannerId)
            _actionFeedback.value = res.fold(
                onSuccess = { ActionFeedback.Success("Banner deleted") },
                onFailure = { ActionFeedback.Error(friendlyError(it, "Failed to delete banner")) }
            )
        }
    }

    fun saveAdvertisement(
        existingId: String?,
        title: String,
        description: String,
        badgeText: String,
        targetUrl: String,
        imageBase64: String,
        active: Boolean
    ) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            _actionFeedback.value = ActionFeedback.InProgress
            val res = repository.saveAdvertisement(existingId, title, description, badgeText, targetUrl, imageBase64, active)
            _actionFeedback.value = res.fold(
                onSuccess = { ActionFeedback.Success("Advertisement saved!") },
                onFailure = { ActionFeedback.Error(friendlyError(it, "Failed to save advertisement")) }
            )
        }
    }

    fun deleteAdvertisement(adId: String) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            _actionFeedback.value = ActionFeedback.InProgress
            val res = repository.deleteAdvertisement(adId)
            _actionFeedback.value = res.fold(
                onSuccess = { ActionFeedback.Success("Advertisement deleted") },
                onFailure = { ActionFeedback.Error(friendlyError(it, "Failed to delete advertisement")) }
            )
        }
    }

    fun saveSupportConfig(
        supportPhone: String,
        telegramId: String,
        whatsappNumber: String,
        supportHours: String,
        announcement: String
    ) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            _actionFeedback.value = ActionFeedback.InProgress
            val res = repository.saveSupportConfig(supportPhone, telegramId, whatsappNumber, supportHours, announcement)
            _actionFeedback.value = res.fold(
                onSuccess = { ActionFeedback.Success("Support info updated!") },
                onFailure = { ActionFeedback.Error(friendlyError(it, "Failed to update support info")) }
            )
        }
    }

    fun resolveSupportMessage(messageId: String, adminReply: String) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            _actionFeedback.value = ActionFeedback.InProgress
            val res = repository.resolveSupportMessage(messageId, adminReply)
            _actionFeedback.value = res.fold(
                onSuccess = { ActionFeedback.Success("Ticket resolved") },
                onFailure = { ActionFeedback.Error(friendlyError(it, "Failed to resolve ticket")) }
            )
        }
    }

    private fun <T> Flow<List<T>>.asUiState(tag: String): Flow<UiState<List<T>>> =
        this.map<List<T>, UiState<List<T>>> { UiState.Success(it) }
            .catch { error ->
                val rootError = unwrapAndLogError(tag, error)
                emit(UiState.Error(rootError.message ?: "Failed to load $tag"))
            }

    private fun unwrapAndLogError(tag: String, error: Throwable): Throwable {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing $tag", rootError)
        return rootError
    }

    private fun friendlyError(error: Throwable, fallback: String): String {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        return firestoreError?.localizedMessage ?: error.localizedMessage ?: fallback
    }

    private companion object {
        const val TAG = "MarketplaceVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
