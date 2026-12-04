package com.example.data.repository

import com.example.base.FirestoreEmulatorTestBase
import com.example.data.model.GameIdProduct
import com.example.data.model.OrderRequest
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class MarketplaceRepositoryRuleTest : FirestoreEmulatorTestBase() {

    @Test
    fun customerProfile_createAndRead_succeedsForOwnerAndDeniesUnauthenticated() = runBlocking {
        val uid = signInTestUser("customer_${UUID.randomUUID()}@test.com")
        val repo = MarketplaceRepository(firestore, auth)

        val profileResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repo.ensureUserProfileExists(
                displayName = "BGMI Pro",
                email = "customer@test.com",
                photoUrl = ""
            )
        }
        assertTrue("Profile creation failed: ${profileResult.exceptionOrNull()}", profileResult.isSuccess)
        assertEquals(uid, profileResult.getOrThrow().userId)

        auth.signOut()
        val unauthOrdersError = runCatching {
            withTimeout(FLOW_TIMEOUT_MS) {
                repo.observeGameIds().first()
            }
        }.exceptionOrNull()
        val firestoreErr = unauthOrdersError?.unwrapFirestoreException()
        assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreErr?.code)
    }

    @Test
    fun gameIds_customerCannotWrite_returnsPermissionDenied() = runBlocking {
        signInTestUser("regular_${UUID.randomUUID()}@test.com")
        val repo = MarketplaceRepository(firestore, auth)

        val saveResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repo.saveGameIdProduct(
                existingId = null,
                name = "Unauthorized Product",
                priceInr = 1999L,
                description = "Should be blocked by security rules",
                tierInfo = "Ace",
                status = GameIdProduct.STATUS_AVAILABLE,
                featured = false,
                imageBase64 = "",
                imageUrl = ""
            )
        }
        assertTrue("Expected non-admin product creation to fail", saveResult.isFailure)
        val firestoreErr = saveResult.exceptionOrNull()?.unwrapFirestoreException()
        assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreErr?.code)
    }

    @Test
    fun orders_unauthenticatedObserver_failsWithPermissionDenied() = runBlocking {
        auth.signOut()
        val repo = MarketplaceRepository(firestore, auth)
        val err = runCatching {
            withTimeout(FLOW_TIMEOUT_MS) {
                repo.observeMyOrders("fake_uid").first()
            }
        }.exceptionOrNull()
        val firestoreErr = err?.unwrapFirestoreException()
        assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreErr?.code)
    }

    @Test
    fun supportMessages_customerCanCreateAndObserveOwnTickets() = runBlocking {
        val uid = signInTestUser("support_${UUID.randomUUID()}@test.com")
        val repo = MarketplaceRepository(firestore, auth)

        val msgResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repo.sendSupportMessage(
                customerName = "Rohan BGMI",
                customerPhone = "9876543210",
                subject = "Account verification",
                message = "Want details for M416 Glacier ID."
            )
        }
        assertTrue("Support message creation failed: ${msgResult.exceptionOrNull()}", msgResult.isSuccess)
        val messageId = msgResult.getOrThrow()

        val observed = withTimeout(FLOW_TIMEOUT_MS) {
            repo.observeMySupportMessages(uid).first { list -> list.any { it.id == messageId } }
        }
        assertTrue(observed.any { it.id == messageId && it.userId == uid })
    }

    private companion object {
        const val DEFAULT_TIMEOUT_MS = 5000L
        const val FLOW_TIMEOUT_MS = 3500L
    }
}
