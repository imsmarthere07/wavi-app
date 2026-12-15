package com.wavi.app

import com.wavi.app.core.security.PasswordHasher
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {
    @Test
    fun `hash produces unique salted output and verifies matching secret`() {
        val hash1 = PasswordHasher.hash("WaviStrongPass#2027")
        val hash2 = PasswordHasher.hash("WaviStrongPass#2027")

        assertNotEquals(hash1, hash2)
        assertTrue(PasswordHasher.verify("WaviStrongPass#2027", hash1))
        assertTrue(PasswordHasher.verify("WaviStrongPass#2027", hash2))
        assertFalse(PasswordHasher.verify("WrongPassword", hash1))
    }

    @Test
    fun `verify rejects malformed hash strings safely`() {
        assertFalse(PasswordHasher.verify("anything", "not-a-valid-hash"))
        assertFalse(PasswordHasher.verify("anything", "invalid:base64:extra"))
    }
}
