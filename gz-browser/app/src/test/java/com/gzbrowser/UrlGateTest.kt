package com.gzbrowser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File
import java.nio.file.Files

class UrlGateTest {
    private val games: File = Files.createTempDirectory("gz-games").toFile()

    @Test fun httpsPasses() {
        assertEquals("https://game.granbluefantasy.jp/", UrlGate.sanitize("https://game.granbluefantasy.jp/", games))
    }

    @Test fun httpIsUpgraded() {
        assertEquals("https://example.com/x", UrlGate.sanitize("http://example.com/x", games))
    }

    @Test fun bareHostGetsHttps() {
        assertEquals("https://gbf.wiki/", UrlGate.sanitize("gbf.wiki/", games))
        assertEquals("https://example.com:8080/x", UrlGate.sanitize("example.com:8080/x", games))
    }

    @Test fun dangerousSchemesAreBlocked() {
        for (u in listOf(
            "javascript:alert(1)",
            "JaVaScRiPt:alert(1)",
            "data:text/html,<script>alert(1)</script>",
            "intent://example.com#Intent;scheme=https;end",
            "content://com.example.provider/secret",
            "market://details?id=com.example",
            "tool:settings",
            "java\tscript:alert(1)",
            " https://example.com\" onclick=\"x",
            "",
            "not a url",
        )) assertNull(u, UrlGate.sanitize(u, games))
    }

    @Test fun fileOutsideGamesIsBlocked() {
        assertNull(UrlGate.sanitize("file:///data/data/com.gzbrowser/shared_prefs/gbf.xml", games))
        assertNull(UrlGate.sanitize("file:///sdcard/Download/evil.html", games))
        assertNull(UrlGate.sanitize("file://${games.path}/../secret.html", games))
        assertNull(UrlGate.sanitize("file://evil.example${games.path}/x.html", games))
    }

    @Test fun fileInsideGamesPasses() {
        val f = File(games, "game.html")
        assertEquals("file://${f.path}", UrlGate.sanitize("file://${f.path}", games))
    }

    @Test fun underscoreHostPassesAndBackslashIsBlocked() {
        assertEquals("https://my_host.example/x", UrlGate.sanitize("https://my_host.example/x", games))
        assertEquals("https://EXAMPLE.com/x", UrlGate.sanitize("HTTPS://EXAMPLE.com/x", games))
        assertNull(UrlGate.sanitize("https://example.com\\@evil.example/", games))
        assertNull(UrlGate.sanitize("javascript:alert(1)", games))
    }

    @Test fun homeMarkerAndBlankPass() {
        assertEquals("gbf:home", UrlGate.sanitize("gbf:home", games))
        assertEquals("about:blank", UrlGate.sanitize("about:blank", games))
        assertNull(UrlGate.sanitize("about:config", games))
    }
}
