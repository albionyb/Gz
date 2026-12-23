package com.gzbrowser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchEnginesTest {
    @Test
    fun idsAreUniqueAndDefaultExists() {
        assertEquals(SearchEngines.all.size, SearchEngines.all.map { it.id }.toSet().size)
        assertEquals(SearchEngines.DEFAULT_ID, SearchEngines.byId(null).id)
        assertEquals(SearchEngines.DEFAULT_ID, SearchEngines.byId("nope").id)
    }

    @Test
    fun everyTemplateIsHttpsWithOnePlaceholder() {
        for (e in SearchEngines.all) {
            assertTrue(e.id, e.template.startsWith("https://"))
            assertEquals(e.id, 1, e.template.split("%s").size - 1)
        }
    }

    @Test
    fun queryIsEncoded() {
        val url = SearchEngines.searchUrl("baidu", "granblue raid")
        assertTrue(url.startsWith("https://www.baidu.com/s?wd="))
        assertTrue(url.contains("granblue+raid"))
    }
}
