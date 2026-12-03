package com.noorlearn.ui.screens

import com.noorlearn.data.repository.toDomainUser
import io.github.jan.supabase.auth.user.UserInfo
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import org.junit.Assert.assertEquals
import org.junit.Test

class AuthNonceAndUserMappingTest {

    @Test
    fun `sha256HexNonce computes deterministic 64-char SHA-256 hex digest`() {
        // Known NIST SHA-256 vector for "abc"
        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            sha256HexNonce("abc")
        )
    }

    @Test
    fun `toDomainUser extracts Google full_name or falls back cleanly`() {
        val googleUser = UserInfo(
            id = "u-1",
            aud = "authenticated",
            email = "muzammil@example.com",
            userMetadata = buildJsonObject {
                put("full_name", JsonPrimitive("Muzammil Khan"))
                put("name", JsonNull)
            }
        )
        assertEquals("Muzammil Khan", googleUser.toDomainUser().name)

        val fallbackUser = UserInfo(
            id = "u-2",
            aud = "authenticated",
            email = "learner99@example.com",
            userMetadata = buildJsonObject { }
        )
        assertEquals("learner99", fallbackUser.toDomainUser().name)
    }
}
