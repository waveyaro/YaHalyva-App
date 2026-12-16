package com.example

import com.example.data.model.AccountAccessStatus
import com.example.data.model.AccountModerationHelper
import com.example.data.model.AuthProviderType
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import java.security.MessageDigest
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun defaultAdminPasswordHashMatches1550355() {
        val saltHex = "7a91c4e208b53f16d490a2c7e8513b6f"
        val expectedHash = "e499c4c8ea763ec1edc11e240fca32383729f64a642a12e4b684c009e4fbd733"
        val salt = ByteArray(saltHex.length / 2) { idx ->
            ((Character.digit(saltHex[idx * 2], 16) shl 4) + Character.digit(saltHex[idx * 2 + 1], 16)).toByte()
        }
        val spec = PBEKeySpec("1550355".toCharArray(), salt, 10_000, 256)
        val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        val computed = bytes.joinToString("") { "%02x".format(it) }
        assertTrue(MessageDigest.isEqual(computed.toByteArray(Charsets.UTF_8), expectedHash.toByteArray(Charsets.UTF_8)))
    }

    @Test
    fun moderationHelper_resolvesActiveTempBanAndPermanentBlock() {
        val now = 1_700_000_000_000L
        assertEquals(AccountAccessStatus.ACTIVE, AccountModerationHelper.resolveStatus(true, null, now))
        assertEquals(AccountAccessStatus.PERMANENTLY_BLOCKED, AccountModerationHelper.resolveStatus(false, now + 60_000L, now))
        assertEquals(AccountAccessStatus.TEMP_BANNED, AccountModerationHelper.resolveStatus(true, now + 3_600_000L, now))
        assertEquals(AccountAccessStatus.ACTIVE, AccountModerationHelper.resolveStatus(true, now - 1_000L, now))
        assertTrue(AccountModerationHelper.isTemporaryBanExpired(true, now - 1_000L, now))
        assertFalse(AccountModerationHelper.isTemporaryBanExpired(false, now - 1_000L, now))
    }

    @Test
    fun moderationHelper_encodesAndParsesErrorsAndDuration() {
        val now = 1_700_000_000_000L
        val encoded = AccountModerationHelper.encodeTempBanError(now + 90 * 60_000L, "Spam|rule")
        val parsed = AccountModerationHelper.parseTempBanError(encoded)
        assertNotNull(parsed)
        assertEquals(now + 90 * 60_000L, parsed!!.first)
        assertEquals("Spam/rule", parsed.second)

        val formatted = AccountModerationHelper.formatRemainingDuration(now + 90 * 60_000L, PortalLanguage.RU, now)
        assertEquals("1ч 30мин", formatted)

        val permEncoded = AccountModerationHelper.encodePermanentBlockError("Abuse")
        assertEquals("Abuse", AccountModerationHelper.parsePermanentBlockReason(permEncoded))
    }

    @Test
    fun authProviderType_mapsUnknownToEmailPhone() {
        assertEquals(AuthProviderType.GOOGLE, AuthProviderType.fromCode("google"))
        assertEquals(AuthProviderType.FACEBOOK, AuthProviderType.fromCode("FACEBOOK"))
        assertEquals(AuthProviderType.TELEGRAM, AuthProviderType.fromCode("TELEGRAM"))
        assertEquals(AuthProviderType.EMAIL_PHONE, AuthProviderType.fromCode("unknown"))
    }

    @Test
    fun brandLocalization_coversAllLanguages() {
        assertEquals("світ халяви", PortalText.brandWorldTagline(PortalLanguage.UK))
        assertEquals("мир халявы", PortalText.brandWorldTagline(PortalLanguage.RU))
        assertEquals("world of freebies", PortalText.brandWorldTagline(PortalLanguage.EN))
        val worldLabels = PortalLanguage.entries.map { PortalText.brandWorldTagline(it) }
        val motoLabels = PortalLanguage.entries.map { PortalText.brandMotoTagline(it) }
        assertTrue(worldLabels.all { it.isNotBlank() })
        assertTrue(motoLabels.all { it.isNotBlank() })
        assertEquals(PortalLanguage.entries.size, worldLabels.toSet().size)
        assertEquals(PortalLanguage.entries.size, motoLabels.toSet().size)
    }
}
