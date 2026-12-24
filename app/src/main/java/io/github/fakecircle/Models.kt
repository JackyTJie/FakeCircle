package io.github.fakecircle

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import kotlin.random.Random

data class Person(val id: String, val name: String, val avatar: String, val cover: String = "file:///android_asset/cover.jpg", val signature: String = "", val nameEdited: Boolean = false)
data class Article(val url: String = "", val title: String = "", val cover: String = "", val source: String = "")
data class Comment(val id: String = UUID.randomUUID().toString(), val author: String, val text: String, val replyTo: String = "")
data class Post(val id: String = UUID.randomUUID().toString(), val author: String = "me", val text: String = "", val article: Article? = null,
                val images: List<String> = emptyList(), val timestamp: Long = System.currentTimeMillis(),
                val likes: List<String> = emptyList(), val comments: List<Comment> = emptyList(), val pinned: Boolean = false)
data class AppData(val me: Person = Person("me", "momo", "file:///android_asset/avatars/000.jpg"), val people: List<Person>, val posts: List<Post>, val theme: String = "system", val defaultLikes: Int = 36, val nicknamePresetVersion: Int = 2)

object Simulation {
    fun likes(people: List<Person>, count: Int, random: Random = Random.Default): List<String> = people.map { it.id }.distinct().shuffled(random).take(count.coerceIn(10, 200))
    fun comments(people: List<Person>, count: Int): List<Comment> {
        val texts = listOf("好喜欢这个！", "来了来了", "安排上了～", "不错呀", "一起！", "最近也想去看看", "赞一个", "这个可以有", "期待！", "有被种草到", "周末见", "哈哈哈哈", "拍得真好看", "收到啦", "好久不见～", "下次叫上我")
        return people.shuffled().take(count.coerceIn(0, 30)).map { Comment(author = it.id, text = texts.random()) }
    }
}

object DataCodec {
    private fun JSONArray.strings() = (0 until length()).map { getString(it) }
    fun encode(data: AppData): String = JSONObject().apply {
        put("version", 2); put("nicknamePresetVersion", data.nicknamePresetVersion); put("me", person(data.me)); put("people", JSONArray(data.people.map(::person)))
        put("theme", data.theme); put("defaultLikes", data.defaultLikes)
        put("posts", JSONArray(data.posts.map { p -> JSONObject().apply {
            put("id", p.id); put("author", p.author); put("text", p.text); put("timestamp", p.timestamp); put("pinned", p.pinned)
            put("images", JSONArray(p.images)); put("likes", JSONArray(p.likes))
            p.article?.let { put("article", JSONObject().put("url", it.url).put("title", it.title).put("cover", it.cover).put("source", it.source)) }
            put("comments", JSONArray(p.comments.map { JSONObject().put("id", it.id).put("author", it.author).put("text", it.text).put("replyTo", it.replyTo) }))
        } }))
    }.toString()
    private fun person(p: Person) = JSONObject().put("id", p.id).put("name", p.name).put("avatar", p.avatar).put("cover", p.cover).put("signature", p.signature).put("nameEdited", p.nameEdited)
    private fun readPerson(o: JSONObject) = Person(o.getString("id"), o.getString("name"), o.getString("avatar"), o.optString("cover", "file:///android_asset/cover.jpg"), o.optString("signature"), o.optBoolean("nameEdited"))
    fun decode(text: String): AppData {
        val root = JSONObject(text)
        val people = root.getJSONArray("people").let { a -> (0 until a.length()).map { readPerson(a.getJSONObject(it)) } }
        val posts = root.getJSONArray("posts").let { a -> (0 until a.length()).map { i ->
            val o = a.getJSONObject(i)
            Post(id = o.getString("id"), author = o.getString("author"), text = o.optString("text"),
                article = o.optJSONObject("article")?.let { Article(it.optString("url"), it.optString("title"), it.optString("cover"), it.optString("source")) },
                images = o.getJSONArray("images").strings(), timestamp = o.getLong("timestamp"), likes = o.getJSONArray("likes").strings(), pinned = o.optBoolean("pinned"),
                comments = o.getJSONArray("comments").let { c -> (0 until c.length()).map { j -> c.getJSONObject(j).let { Comment(it.getString("id"), it.getString("author"), it.getString("text"), it.optString("replyTo")) } } })
        } }
        return AppData(readPerson(root.getJSONObject("me")), people, posts, root.optString("theme", "system"), root.optInt("defaultLikes", 36).coerceIn(10, 200), root.optInt("nicknamePresetVersion", 1))
    }
}
