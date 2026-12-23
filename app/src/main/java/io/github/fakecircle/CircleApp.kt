package io.github.fakecircle

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable fun CircleApp(vm: CircleViewModel, data: AppData) {
    var route by rememberSaveable { mutableStateOf("home") }
    var tab by rememberSaveable { mutableStateOf("发现") }
    var selectedPerson by rememberSaveable { mutableStateOf("me") }
    var postId by rememberSaveable { mutableStateOf("") }
    var editId by rememberSaveable { mutableStateOf("") }
    var detailBack by rememberSaveable { mutableStateOf("feed") }
    var albumBack by rememberSaveable { mutableStateOf("feed") }
    var viewerImages by remember { mutableStateOf<List<String>>(emptyList()) }
    var imageIndex by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    fun toast(s: String) { Toast.makeText(context, s, Toast.LENGTH_SHORT).show() }
    fun back() { route = when(route) { "feed" -> "home"; "album" -> albumBack; "detail" -> detailBack; "compose" -> "feed"; "profile", "contacts", "about" -> "home"; else -> "home" } }
    fun openPerson(id: String) { selectedPerson = id; albumBack = if (route == "detail") "detail" else if (route == "home") "home" else "feed"; route = "album" }
    fun openPost(id: String) { postId = id; detailBack = route; route = "detail" }
    fun photos(images: List<String>, index: Int) { viewerImages = images; imageIndex = index }
    BackHandler(route != "home" || viewerImages.isNotEmpty()) { if (viewerImages.isNotEmpty()) viewerImages = emptyList() else back() }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).windowInsetsPadding(if(route=="feed" || route=="album") WindowInsets.navigationBars else WindowInsets.systemBars).imePadding()) {
        when(route) {
            "home" -> {
                Bar(if (tab == "我") "" else tab, actions = { if (tab == "发现") { Glyph(WeIcons.Search, "搜索联系人", { tab="通讯录" }); Glyph(WeIcons.Add, "发表动态", { editId=""; route="compose" }) } })
                Box(Modifier.weight(1f)) {
                    when(tab) {
                        "发现" -> Column {
                            Cell("朋友圈", Icons.Outlined.Camera, Green, onClick={route="feed"})
                            Spacer(Modifier.height(9.dp))
                            Cell("扫一扫", WeIcons.Scan, androidx.compose.ui.graphics.Color(0xFF4C92CE), onClick={toast("FakeCircle 仅实现朋友圈相关功能")})
                            Cell("听一听", Icons.Outlined.MusicNote, androidx.compose.ui.graphics.Color(0xFFE26669), onClick={toast("FakeCircle 仅实现朋友圈相关功能")})
                            Spacer(Modifier.height(9.dp))
                            Cell("看一看", WeIcons.Look, androidx.compose.ui.graphics.Color(0xFFD2AC46), onClick={toast("FakeCircle 仅实现朋友圈相关功能")})
                            Cell("搜一搜", WeIcons.Spark, androidx.compose.ui.graphics.Color(0xFFE26669), onClick={toast("FakeCircle 仅实现朋友圈相关功能")})
                            Spacer(Modifier.height(9.dp))
                            Cell("小程序", WeIcons.Mini, androidx.compose.ui.graphics.Color(0xFF9184DE), onClick={toast("FakeCircle 仅实现朋友圈相关功能")})
                        }
                        "我" -> Settings(vm, data, { route="profile" }, { openPerson("me") }, { route="contacts" }, { route="about" })
                        "通讯录" -> ContactList(vm, data.people, ::openPerson)
                        else -> Column(Modifier.fillMaxSize(), horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.Center) {
                            Icon(WeIcons.Chat, null, Modifier.size(48.dp), tint=MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(15.dp)); Text("从「发现」进入朋友圈", color=MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                HorizontalDivider(thickness=.5.dp)
                Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).height(61.dp)) {
                    listOf("微信" to WeIcons.Chat, "通讯录" to WeIcons.Contacts, "发现" to WeIcons.Discover, "我" to WeIcons.Person).forEach { (name, icon) ->
                        Column(Modifier.weight(1f).fillMaxHeight().clickable { tab=name }, horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.Center) {
                            Icon(icon, name, Modifier.size(27.dp), tint=if (tab==name) Green else MaterialTheme.colorScheme.onSurface)
                            Text(name, style=MaterialTheme.typography.labelSmall, color=if(tab==name) Green else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
            "feed" -> {
                val state=rememberLazyListState()
                val threshold=with(LocalDensity.current){300.dp.toPx()}
                val scrolled by remember { derivedStateOf {state.firstVisibleItemIndex>0 || state.firstVisibleItemScrollOffset>threshold} }
                Box(Modifier.fillMaxSize()) {
                LazyColumn(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface),state=state) {
                    item { ProfileHeader(data.me, {openPerson("me")}, {route="profile"}) }
                    items(data.posts.sortedByDescending { it.timestamp }, key={it.id}) { post ->
                        PostView(post, vm, onPerson=::openPerson, onDetail={openPost(post.id)}, onImages=::photos,
                            onEdit={editId=post.id; route="compose"})
                        HorizontalDivider(color=MaterialTheme.colorScheme.onSurface.copy(alpha=.08f), thickness=.5.dp)
                    }
                    item { Spacer(Modifier.height(50.dp)) }
                }
                CoverBar("朋友圈",scrolled,::back) { tint -> Glyph(WeIcons.Camera,"发表动态",{editId="";route="compose"},tint) }
                }
            }
            "album" -> Album(vm.person(selectedPerson), data.posts.filter { it.author==selectedPerson }, vm, ::back, {editId="";route="compose"}, ::openPost, ::photos, {route="profile"})
            "detail" -> {
                val post = data.posts.firstOrNull {it.id==postId}
                if (post == null) { Bar("详情", ::back); Text("这条动态已删除", Modifier.padding(24.dp)) }
                else Detail(post, vm, ::back, ::openPerson, ::photos, {editId=post.id; route="compose"})
            }
            "compose" -> Composer(vm, editId, ::back) { route="feed" }
            "profile" -> ProfileEditor(vm, {route="home"})
            "contacts" -> { Bar("模拟联系人", ::back); ContactManager(vm) }
            "about" -> { Bar("关于 FakeCircle", ::back); AboutScreen() }
        }
    }
    if (viewerImages.isNotEmpty()) ImageViewer(viewerImages, imageIndex) { viewerImages=emptyList() }
    if (vm.loadError.isNotBlank()) AlertDialog(onDismissRequest={}, title={Text("保存提示")}, text={Text(vm.loadError)}, confirmButton={TextButton(onClick={toast("请检查设备存储空间后重试")}) {Text("检查存储空间")}})
}
