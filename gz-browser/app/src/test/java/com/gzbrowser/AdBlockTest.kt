package com.gzbrowser

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdBlockTest {
    @Test fun gameHostsAreAlwaysAllowed() {
        assertTrue(AdBlock.isAllowed("game.granbluefantasy.jp"))
        assertTrue(AdBlock.isAllowed("granbluefantasy.jp"))
        assertTrue(AdBlock.isAllowed("static.cygames.jp"))
        assertFalse(AdBlock.isAllowed("granbluefantasy.jp.evil.example"))
        assertFalse(AdBlock.isAllowed("evilgranbluefantasy.jp"))
        assertFalse(AdBlock.isAllowed(null))
        assertFalse(AdBlock.isAllowed(""))
    }

    @Test fun gameHostsAreNeverBlocked() {
        assertFalse(AdBlock.isBlocked("game.granbluefantasy.jp", "example.com"))
        assertFalse(AdBlock.isBlocked("connect.mobage.jp", "example.com"))
    }

    @Test fun firstPartyIsNeverBlocked() {
        assertFalse(AdBlock.isBlocked("cdn.example.com", "example.com"))
        assertFalse(AdBlock.isBlocked("example.com", "example.com"))
        assertFalse(AdBlock.isBlocked(null, "example.com"))
        assertFalse(AdBlock.isBlocked("", "example.com"))
    }
}
