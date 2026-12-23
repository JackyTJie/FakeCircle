package io.github.fakecircle

import org.junit.Assert.*
import org.junit.Test

class CoreTest {
    private val people = (0..219).map { Person("p$it", "朋友$it", "avatar$it.jpg") }
    @Test fun likesCoverWholeSupportedRangeWithoutDuplicates() {
        for (count in 10..200) {
            val ids=Simulation.likes(people,count)
            assertEquals(count,ids.size);assertEquals(ids.size,ids.distinct().size)
            assertTrue(ids.all {id->people.any {it.id==id}})
        }
        assertEquals(10,Simulation.likes(people,-1).size)
        assertEquals(200,Simulation.likes(people,300).size)
    }
    @Test fun commentsStayWithinBoundsAndUseKnownPeople() {
        assertEquals(0,Simulation.comments(people,0).size)
        val result=Simulation.comments(people,50)
        assertEquals(30,result.size);assertEquals(30,result.map{it.author}.distinct().size)
        assertTrue(result.all{it.text.isNotBlank()})
    }
    @Test fun dataRoundTripPreservesAllEditableState() {
        val post=Post(author="p1",text="中文文案\n第二行😊",article=Article("https://example.com/", "标题 & 内容", "https://example.com/a.jpg", "测试公众号"),images=listOf("file:///private/image.img"),timestamp=1700000000000,likes=listOf("p2","p3"),comments=listOf(Comment(author="p3",text="好看",replyTo="p1")),pinned=true)
        val data=AppData(Person("me","测试昵称","file:///avatar.jpg",signature="新的签名"),people,listOf(post),"dark",200)
        assertEquals(data,DataCodec.decode(DataCodec.encode(data)))
    }
    @Test fun parsesOpenGraphRegardlessOfAttributeOrder() {
        val a=ArticleParser.parse("""<meta content="标题 &amp; 测试" property="og:title"><meta property="og:image" content="/cover.jpg"><meta name="og:site_name" content="示例站点">""","https://example.com/post/1")
        assertEquals("标题 & 测试",a.title);assertEquals("https://example.com/cover.jpg",a.cover);assertEquals("示例站点",a.source)
    }
    @Test fun prefersActualWechatAccountOverGenericSiteName() {
        val a=ArticleParser.parse("""<meta property="og:title" content="标题"><meta property="og:site_name" content="微信公众平台"><span id="js_name">示例学生会</span>""", "https://mp.weixin.qq.com/s/123")
        assertEquals("示例学生会", a.source)
    }
    @Test fun parsesTruncatedLongArticlePrefix() {
        val prefix="""<meta property="og:title" content="长文章"><meta property="og:image" content="https://example.com/cover.jpg"><div>""" + "x".repeat(100000)
        assertEquals("长文章", ArticleParser.parse(prefix, "https://example.com/post").title)
    }
    @Test fun parsesWechatMarkupAndLazyImage() {
        val a=ArticleParser.parse("""<h1 id="activity-name">  一篇文章 </h1><span id="js_name">测试公众号</span><div id="js_content"><img data-src="//mmbiz.qpic.cn/cover.jpg"></div>""","https://mp.weixin.qq.com/s/123")
        assertEquals("一篇文章",a.title);assertEquals("https://mmbiz.qpic.cn/cover.jpg",a.cover);assertEquals("测试公众号",a.source)
    }
    @Test fun parsesWechatJavascriptFallbacks() {
        val a=ArticleParser.parse("""<script>var msg_title = '来自新年的快递'; var msg_cdn_url = "https://example.com/a.jpg?a=1&amp;b=2"; var nickname = '示例公众号';</script>""","https://mp.weixin.qq.com/s/123")
        assertEquals("来自新年的快递",a.title);assertEquals("https://example.com/a.jpg?a=1&b=2",a.cover)
    }
    @Test fun missingImageStaysEmptyInsteadOfUsingArticleUrl() {
        assertEquals("",ArticleParser.parse("<title>文章</title>","https://example.com/post").cover)
    }
    @Test fun rejectsUnsafeCoverSchemes() {
        assertEquals("",ArticleParser.parse("""<title>文章</title><meta property="og:image" content="javascript:alert(1)">""","https://example.com").cover)
    }
    @Test fun normalizesPastedShareText() {
        assertEquals("https://mp.weixin.qq.com/s/123",ArticleParser.normalizeUrl("分享文章 https://mp.weixin.qq.com/s/123。"))
        assertEquals("https://example.com/post",ArticleParser.normalizeUrl("http://example.com/post"))
    }
    @Test(expected=IllegalArgumentException::class) fun rejectsJavascriptUrls() {ArticleParser.normalizeUrl("javascript:alert(1)")}
    @Test(expected=IllegalArgumentException::class) fun rejectsUserInfoUrls() {ArticleParser.normalizeUrl("https://name:password@example.com/")}
    @Test(expected=IllegalArgumentException::class) fun rejectsVerificationPage() {ArticleParser.parse("<title>环境异常</title>","https://mp.weixin.qq.com/s/123")}
    @Test(expected=IllegalArgumentException::class) fun rejectsEmptyMetadata() {ArticleParser.parse("<html><body>验证中</body></html>","https://example.com/")}
}
