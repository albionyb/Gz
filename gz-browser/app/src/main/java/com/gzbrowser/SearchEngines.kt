package com.gzbrowser

/**
 * Built-in search engines for address-bar queries. Engine names are proper
 * nouns and stay as-is in every UI language; Chinese engines keep their
 * hanzi name beside the romanized one. Templates carry one %s placeholder
 * for the URL-encoded query.
 */
object SearchEngines {
    data class Engine(val id: String, val name: String, val group: String, val template: String)

    const val DEFAULT_ID = "duckduckgo"

    val all: List<Engine> = listOf(
        // Global
        Engine("google", "Google", "Global", "https://www.google.com/search?q=%s"),
        Engine("bing", "Bing", "Global", "https://www.bing.com/search?q=%s"),
        Engine("duckduckgo", "DuckDuckGo", "Global", "https://duckduckgo.com/?q=%s"),
        Engine("brave", "Brave", "Global", "https://search.brave.com/search?q=%s"),
        Engine("yahoo", "Yahoo", "Global", "https://search.yahoo.com/search?p=%s"),
        Engine("yandex", "Yandex", "Global", "https://yandex.com/search/?text=%s"),
        Engine("ecosia", "Ecosia", "Global", "https://www.ecosia.org/search?q=%s"),
        Engine("startpage", "Startpage", "Global", "https://www.startpage.com/sp/search?query=%s"),
        Engine("mojeek", "Mojeek", "Global", "https://www.mojeek.com/search?q=%s"),
        // China
        Engine("baidu", "Baidu 百度", "China", "https://www.baidu.com/s?wd=%s"),
        Engine("sogou", "Sogou 搜狗", "China", "https://www.sogou.com/web?query=%s"),
        Engine("so360", "360搜索", "China", "https://www.so.com/s?q=%s"),
        Engine("shenma", "Shenma 神马搜索", "China", "https://m.sm.cn/s?q=%s"),
        Engine("bingcn", "Bing China 必应", "China", "https://cn.bing.com/search?q=%s"),
        // Japan and Korea
        Engine("yahoojp", "Yahoo! Japan", "Japan & Korea", "https://search.yahoo.co.jp/search?p=%s"),
        Engine("naver", "Naver", "Japan & Korea", "https://search.naver.com/search.naver?query=%s"),
    )

    fun byId(id: String?): Engine = all.firstOrNull { it.id == id } ?: all.first { it.id == DEFAULT_ID }

    fun searchUrl(id: String?, query: String): String =
        byId(id).template.replace("%s", java.net.URLEncoder.encode(query, "UTF-8"))
}
