package io.github.fakecircle

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import android.util.AtomicFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class CircleViewModel(app: Application) : AndroidViewModel(app) {
    var data by mutableStateOf<AppData?>(null); private set
    var loadError by mutableStateOf(""); private set
    private val saveLock = Mutex()
    private val disk = AtomicFile(File(app.filesDir, "circle.json"))
    init { viewModelScope.launch {
        val result = withContext(Dispatchers.IO) { runCatching { if (disk.baseFile.exists()) DataCodec.decode(disk.readFully().toString(Charsets.UTF_8)) else seed() } }
        result.onSuccess { data = it }.onFailure { loadError = "本地数据读取失败。原文件已保留，请备份后检查：${it.message}" }
    } }
    private fun seed(): AppData {
        val names = getApplication<Application>().assets.open("names.txt").bufferedReader().readLines().filter(String::isNotBlank)
        val people = names.mapIndexed { i, name -> Person("friend_$i", name, "file:///android_asset/avatars/${(i % 200).toString().padStart(3, '0')}.jpg", signature = listOf("记录一些日常。", "生活明朗，万物可爱。", "慢慢来，也很好。", "心有山海，自在随行。")[i % 4]) }
        val me = Person("me", "小满", "file:///android_asset/avatars/000.jpg")
        val now = System.currentTimeMillis()
        val posts = listOf(
            Post(author = people[7].id, text = "冬日散步计划 ☀️\n天气好的时候，就出门走走。", images = listOf("file:///android_asset/photo_0.jpg", "file:///android_asset/photo_1.jpg", "file:///android_asset/photo_2.jpg"), timestamp = now - 18 * 60000, likes = Simulation.likes(people, 12), comments = Simulation.comments(people, 2)),
            Post(text = "收集生活里的小美好。", images = listOf("file:///android_asset/photo_3.jpg"), timestamp = now - 42 * 60000, likes = Simulation.likes(people, 36), comments = Simulation.comments(people, 3)),
            Post(author = people[18].id, text = "今日份的松弛感。", images = (4..9).map { "file:///android_asset/photo_$it.jpg" }, timestamp = now - 110 * 60000, likes = Simulation.likes(people, 18)),
            Post(text = "风景会记得每一次出发。", images = (0..8).map { "file:///android_asset/photo_$it.jpg" }, timestamp = now - 4 * 86400000L, likes = Simulation.likes(people, 21), pinned = true),
            Post(author = people[32].id, text = "今天也要好好吃饭，好好生活。", timestamp = now - 86400000L, likes = Simulation.likes(people, 10))
        )
        return AppData(me, people, posts)
    }
    fun update(block: (AppData) -> AppData) {
        data = data?.let(block)
        val snapshot = data ?: return
        // Serialize disk writes; AtomicFile protects interrupted writes.
        viewModelScope.launch { saveLock.withLock { withContext(Dispatchers.IO) { save(snapshot) } } }
    }
    @Synchronized private fun save(snapshot: AppData) {
        // Skip stale snapshots if a newer edit arrived before this writer acquired the lock.
        if (snapshot != data) return
        var stream: java.io.FileOutputStream? = null
        try { stream = disk.startWrite(); stream.write(DataCodec.encode(snapshot).toByteArray()); disk.finishWrite(stream) }
        catch (e: Exception) { stream?.let(disk::failWrite); viewModelScope.launch(Dispatchers.Main) { loadError = "保存失败：${e.message}，请检查存储空间" } }
    }
    fun changePost(id: String, change: (Post) -> Post) = update { it.copy(posts = it.posts.map { p -> if (p.id == id) change(p) else p }) }
    fun delete(id: String) = update { it.copy(posts = it.posts.filterNot { p -> p.id == id }) }
    fun person(id: String) = data!!.let { if (id == "me") it.me else it.people.firstOrNull { p -> p.id == id } ?: Person(id, "朋友", "") }
    suspend fun importImage(uri: Uri): String = withContext(Dispatchers.IO) {
        val app = getApplication<Application>(); val dir = File(app.filesDir, "images").apply { mkdirs() }
        val target = File(dir, "${UUID.randomUUID()}.img")
        try {
            app.contentResolver.openInputStream(uri)?.use { input -> target.outputStream().use { output ->
                val buffer = ByteArray(8192); var total = 0L
                while (true) { val n = input.read(buffer); if (n < 0) break; total += n; require(total <= 25 * 1024 * 1024) { "请选择小于 25 MB 的图片" }; output.write(buffer, 0, n) }
            } } ?: error("无法读取图片")
            Uri.fromFile(target).toString()
        } catch (e: Exception) { target.delete(); throw e }
    }
}
