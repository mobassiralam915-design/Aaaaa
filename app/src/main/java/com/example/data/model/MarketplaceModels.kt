package com.example.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val bgmiIgn: String = "",
    val photoUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class GameIdProduct(
    @DocumentId val id: String = "",
    val name: String = "",
    val priceInr: Long = 0L,
    val description: String = "",
    val tierInfo: String = "",
    val status: String = STATUS_AVAILABLE,
    val featured: Boolean = false,
    val imageBase64: String = "",
    val imageUrl: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val isAvailable: Boolean get() = status == STATUS_AVAILABLE

    companion object {
        const val STATUS_AVAILABLE = "available"
        const val STATUS_SOLD = "sold"
    }
}

@IgnoreExtraProperties
data class OrderRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productId: String = "",
    val productName: String = "",
    val productPriceInr: Long = 0L,
    val productImageBase64: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val customerEmail: String = "",
    val screenshotBase64: String = "",
    val notes: String = "",
    val status: String = STATUS_PENDING,
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        const val STATUS_PENDING = "pending"
        const val STATUS_ACCEPTED = "accepted"
        const val STATUS_REJECTED = "rejected"
    }
}

@IgnoreExtraProperties
data class PromoBanner(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val ctaText: String = "Explore IDs",
    val imageBase64: String = "",
    val active: Boolean = true,
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class Advertisement(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val badgeText: String = "FEATURED",
    val targetUrl: String = "",
    val imageBase64: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class SupportConfig(
    @DocumentId val id: String = "",
    val supportPhone: String = DEFAULT_SUPPORT_PHONE,
    val telegramId: String = DEFAULT_TELEGRAM_ID,
    val whatsappNumber: String = DEFAULT_SUPPORT_PHONE,
    val supportHours: String = "10:00 AM - 11:00 PM IST",
    val announcement: String = "Verified BGMI IDs • Instant Escrow Transfer",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        const val DEFAULT_SUPPORT_PHONE = "9547277994"
        const val DEFAULT_TELEGRAM_ID = "BLACK HAT"
    }
}

@IgnoreExtraProperties
data class SupportMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val subject: String = "",
    val message: String = "",
    val status: String = STATUS_OPEN,
    val adminReply: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        const val STATUS_OPEN = "open"
        const val STATUS_RESOLVED = "resolved"
    }
}
