package io.github.fakecircle

import org.jsoup.Jsoup
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URI
import java.util.concurrent.TimeUnit

/** Public HTML metadata only; never logs cookies, follows login flows or bypasses verification. */
object ArticleParser {
    private val client = OkHttpClient.Builder().connectTimeout(12, TimeUnit.SECONDS).readTimeout(18, TimeUnit.SECONDS).callTimeout(25, TimeUnit.SECONDS).build()
    fun normalizeUrl(input: String): String {
        val found = Regex("https?://[^\\s<>\"“”]+", RegexOption.IGNORE_CASE).find(input)?.value?.trimEnd('。', '，', '）', ')', '】', '！', '；') ?: throw IllegalArgumentException("请粘贴完整的 http 或 https 链接")
        val uri = URI(found)
        require(uri.scheme.lowercase() in listOf("http", "https") && !uri.host.isNullOrBlank() && uri.userInfo == null) { "链接格式不正确" }
        return if (uri.scheme.equals("http", true)) "https" + found.substring(4) else found
    }
    fun load(input: String): Article {
        val url = normalizeUrl(input)
        val request = Request.Builder().url(url).header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/131.0.0.0 Mobile Safari/537.36").build()
        return client.newCall(request).execute().use { response ->
            require(response.isSuccessful) { "网页返回 ${response.code}，请手动填写标题与封面" }
            val body = response.body ?: error("网页没有返回内容")
            val bytes = body.byteStream().use { input ->
                val output = java.io.ByteArrayOutputStream(); val buffer = ByteArray(8192); var total = 0
                // Metadata appears near the beginning; a bounded prefix also handles very long WeChat articles.
                while (total < 2 * 1024 * 1024) { val n = input.read(buffer, 0, minOf(buffer.size, 2 * 1024 * 1024 - total)); if (n < 0) break; output.write(buffer, 0, n); total += n }
                output.toByteArray()
            }
            val html = String(bytes, body.contentType()?.charset(Charsets.UTF_8) ?: Charsets.UTF_8)
            parse(html, response.request.url.toString())
        }
    }
    fun parse(html: String, url: String): Article {
        val doc = Jsoup.parse(html, url)
        fun meta(vararg keys: String) = keys.firstNotNullOfOrNull { key -> doc.selectFirst("meta[property='$key'], meta[name='$key']")?.attr("content")?.trim()?.takeIf(String::isNotEmpty) }.orEmpty()
        fun js(vararg keys: String): String = keys.firstNotNullOfOrNull { key ->
            Regex("(?:var\\s+)?" + Regex.escape(key) + "\\s*[:=]\\s*(['\"])(.*?)\\1", setOf(RegexOption.DOT_MATCHES_ALL)).find(html)?.groupValues?.get(2)?.let {
                Jsoup.parseBodyFragment(it.replace("\\x26", "&").replace("\\u0026", "&").replace("\\/", "/").replace("\\\"", "\"").replace("\\'", "'")).text()
            }?.takeIf(String::isNotEmpty)
        }.orEmpty()
        val title = meta("og:title", "twitter:title").ifBlank { doc.selectFirst("#activity-name")?.text().orEmpty() }.ifBlank { js("msg_title") }.ifBlank { doc.title() }.trim()
        require(title.isNotBlank() && title !in listOf("环境异常", "验证", "安全验证", "微信公众平台", "Weixin Official Accounts Platform") && !title.contains("访问过于频繁")) { "页面可能需要微信验证，请手动填写标题与封面" }
        val rawCover = meta("og:image", "twitter:image").ifBlank { js("msg_cdn_url", "cdn_url", "cover") }.ifBlank {
            doc.selectFirst("#js_content img[data-src]")?.attr("data-src").orEmpty()
        }
        val cover = runCatching { URI(url).resolve(rawCover).toString().takeIf { rawCover.isNotBlank() && URI(it).scheme in listOf("https", "http") }.orEmpty() }.getOrDefault("").let { if (it.startsWith("http:")) "https:" + it.substring(5) else it }
        val source = doc.selectFirst("#js_name, #profileBt .profile_nickname")?.text().orEmpty().ifBlank { js("nickname") }.ifBlank { meta("og:site_name") }.ifBlank { URI(url).host.orEmpty() }
        return Article(url, title, cover, source)
    }
}
