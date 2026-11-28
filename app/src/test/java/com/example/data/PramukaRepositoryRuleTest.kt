package com.example.data

import com.example.base.FirestoreEmulatorTestBase
import com.example.model.UserLevel
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PramukaRepositoryRuleTest : FirestoreEmulatorTestBase() {

    @Test
    fun registerUserProfile_validData_savesIsRegisteredAndSeedsContent() = runBlocking {
        val uid = signInTestUser(PEMBINA_EMAIL)
        val repository = PramukaRepository(firestore, auth)

        withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.registerUserProfile(
                fullName = "Budi Santoso",
                school = "SMA Negeri 1 Garuda",
                gudep = "01.023",
                userLevel = UserLevel.PEMBINA.label,
                phoneNumber = "08123456789",
                photoBase64 = null
            )
        }

        val profile = withTimeout(DEFAULT_TIMEOUT_MS) { repository.getUserProfile(uid) }
        assertNotNull(profile)
        assertEquals(true, profile?.isRegistered)
        assertEquals(false, profile?.adminAccess)
        assertEquals(UserLevel.PEMBINA.label, profile?.userLevel)

        val materials = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeMaterials(uid).first { it.isNotEmpty() }
        }
        assertTrue(materials.isNotEmpty())
    }

    @Test
    fun setAdminAccess_unlocksAdminAndRemovesAds() = runBlocking {
        val uid = signInTestUser(PENEGAK_EMAIL)
        val repository = PramukaRepository(firestore, auth)

        val futureExpire = System.currentTimeMillis() + 7L * 24L * 60L * 60L * 1000L
        withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.registerUserProfile(
                fullName = "Siti Aminah",
                school = "SMA Garuda 2",
                gudep = "02.011",
                userLevel = UserLevel.PENEGAK.label,
                phoneNumber = null,
                photoBase64 = null
            )
            repository.setAdminAccess(granted = true, removeAds = null, expireAtMillis = futureExpire)
        }

        val rewardedProfile = withTimeout(DEFAULT_TIMEOUT_MS) { repository.getUserProfile(uid) }
        assertEquals(true, rewardedProfile?.adminAccess)
        assertEquals(true, rewardedProfile?.isAdminAccessCurrentlyActive())
        assertEquals(false, rewardedProfile?.isAdminAccessExpired())
        assertNotNull(rewardedProfile?.adminAccessExpireDate)

        // Simulasikan waktu melewati batas 7 hari -> harus expired & dinonaktifkan
        val pastExpire = System.currentTimeMillis() - 60_000L
        withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.setAdminAccess(granted = true, removeAds = null, expireAtMillis = pastExpire)
        }
        val expiredProfile = withTimeout(DEFAULT_TIMEOUT_MS) { repository.getUserProfile(uid) }
        assertEquals(true, expiredProfile?.isAdminAccessExpired())
        assertEquals(false, expiredProfile?.isAdminAccessCurrentlyActive())

        withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.expireAdminAccess()
            repository.setAdminAccess(granted = true, removeAds = true, expireAtMillis = null)
            repository.updateWebsiteUrl("https://pramukagaruda.web.app")
        }

        val profile = withTimeout(DEFAULT_TIMEOUT_MS) { repository.getUserProfile(uid) }
        assertEquals(true, profile?.adminAccess)
        assertEquals(true, profile?.adsRemoved)
        assertEquals(true, profile?.isRegistered)
        assertEquals("https://pramukagaruda.web.app", profile?.effectiveWebsiteUrl)
    }

    @Test
    fun saveManagedAccount_andCrossUserIsolation_enforcesRules() = runBlocking {
        val pembinaUid = signInTestUser(PEMBINA_EMAIL)
        val pembinaRepo = PramukaRepository(firestore, auth)
        withTimeout(DEFAULT_TIMEOUT_MS) {
            pembinaRepo.registerUserProfile(
                fullName = "Kakak Pembina",
                school = "SMP 1",
                gudep = "01.001",
                userLevel = UserLevel.PEMBINA.label,
                phoneNumber = null,
                photoBase64 = null
            )
            pembinaRepo.saveManagedAccount(
                fullName = "Pembina Pendamping Baru",
                school = "SMP 1",
                gudep = "01.001",
                userLevel = UserLevel.PEMBINA_PENDAMPING.label,
                email = "pendamping@pramuka.id"
            )
        }

        // Cross-user access must fail with PERMISSION_DENIED
        signInTestUser(OTHER_EMAIL)
        val otherRepo = PramukaRepository(firestore, auth)
        var denied = false
        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                otherRepo.observeManagedAccounts(pembinaUid).first()
            }
        } catch (e: Exception) {
            val firestoreEx = e.unwrapFirestoreException()
            if (firestoreEx?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                denied = true
            }
        }
        assertTrue("Cross-user access should fail with PERMISSION_DENIED", denied)
    }

    @Test
    fun observeMaterials_unauthenticated_failsWithPermissionDenied() = runBlocking {
        auth.signOut()
        val repository = PramukaRepository(firestore, auth)
        var denied = false
        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                repository.observeMaterials("alice_123").first()
            }
        } catch (e: Exception) {
            val firestoreEx = e.unwrapFirestoreException()
            if (firestoreEx?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                denied = true
            }
        }
        assertTrue("Unauthenticated read should fail with PERMISSION_DENIED", denied)
    }

    private companion object {
        const val PEMBINA_EMAIL = "pembina@pramuka.test"
        const val PENEGAK_EMAIL = "penegak@pramuka.test"
        const val OTHER_EMAIL = "other@pramuka.test"
        const val DEFAULT_TIMEOUT_MS = 5000L
        const val FLOW_TIMEOUT_MS = 3000L
    }
}
