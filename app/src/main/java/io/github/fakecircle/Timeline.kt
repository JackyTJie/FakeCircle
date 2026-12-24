package io.github.fakecircle

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlin.math.roundToInt
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import java.text.SimpleDateFormat
import java.util.*

@Composable fun ProfileHeader(person: Person, onAvatar: () -> Unit, onCover: () -> Unit) {
    Column {
        Box(Modifier.fillMaxWidth().height(393.dp)) {
            Pic(person.cover, Modifier.fillMaxWidth().height(370.dp).clickable(onClick=onCover), "朋友圈背景")
            Row(Modifier.align(Alignment.BottomEnd).padding(end=16.dp), verticalAlignment=Alignment.CenterVertically) {
                Text(person.name, Modifier.padding(end=17.dp, bottom=27.dp), color=Color.White, fontSize=22.sp, fontWeight=FontWeight.Medium)
                Avatar(person, 68.dp, onAvatar)
            }
        }
        Text(person.signature, Modifier.fillMaxWidth().padding(start=35.dp, end=19.dp, top=11.dp, bottom=33.dp), color=MaterialTheme.colorScheme.onSurfaceVariant, fontSize=13.sp, textAlign=androidx.compose.ui.text.style.TextAlign.End)
    }
}

@Composable fun PostView(post: Post, vm: CircleViewModel, detail: Boolean = false, onPerson: (String) -> Unit, onDetail: () -> Unit, onImages: (List<String>, Int) -> Unit, onEdit: () -> Unit) {
    val person = vm.person(post.author); val data = vm.data!!
    var menu by remember { mutableStateOf(false) }; var comment by remember { mutableStateOf(false) }
    var simulate by remember { mutableStateOf(false) }; var delete by remember { mutableStateOf(false) }
    var reply by remember { mutableStateOf("") }
    Column(Modifier.fillMaxWidth().padding(start=if(detail) 12.dp else 20.dp, end=16.dp, top=15.dp, bottom=15.dp)) {
        Row {
            Avatar(person, 40.dp) {onPerson(person.id)}
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(person.name, Modifier.clickable {onPerson(person.id)}, color=MaterialTheme.colorScheme.secondary, fontWeight=FontWeight.SemiBold, fontSize=16.sp)
                if (post.text.isNotBlank()) Text(post.text, Modifier.padding(top=5.dp).clickable(onClick=onDetail), fontSize=17.sp, lineHeight=24.sp)
                if (post.article != null) { Spacer(Modifier.height(13.dp)); ArticleCard(post.article, onClick=onDetail) }
                if (post.images.isNotEmpty()) { Spacer(Modifier.height(12.dp)); PhotoGrid(post.images) {onImages(post.images, it)} }
                if (post.article != null && post.article.source.isNotBlank()) Text("公众号 · ${post.article.source}", Modifier.padding(top=10.dp), color=MaterialTheme.colorScheme.onSurfaceVariant, fontSize=13.sp)
                Row(Modifier.fillMaxWidth().padding(top=9.dp), verticalAlignment=Alignment.CenterVertically) {
                    Text(relativeTime(post.timestamp, detail), Modifier.clickable(onClick=onDetail), color=MaterialTheme.colorScheme.onSurfaceVariant, fontSize=12.sp)
                    if (post.author == "me") Icon(WeIcons.Delete, "删除动态", Modifier.padding(start=9.dp).size(15.dp).clickable {delete=true}, tint=MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.weight(1f))
                    Box {
                        Box(Modifier.size(33.dp, 22.dp).clip(RoundedCornerShape(4.dp)).background(MaterialTheme.colorScheme.surfaceVariant).clickable {menu=true}, contentAlignment=Alignment.Center) { Icon(DiscoveryIcons.PostMenu, "动态操作", Modifier.size(23.dp), tint=MaterialTheme.colorScheme.secondary) }
                        DropdownMenu(menu, {menu=false}) {
                            DropdownMenuItem(text={Text(if("me" in post.likes) "取消赞" else "赞")}, leadingIcon={Icon(WeIcons.Like, null)}, onClick={vm.changePost(post.id) {it.copy(likes=if("me" in it.likes) it.likes-"me" else it.likes+"me")};menu=false})
                            DropdownMenuItem(text={Text("评论")}, onClick={reply="";comment=true;menu=false})
                            DropdownMenuItem(text={Text("编辑动态")}, onClick={menu=false;onEdit()})
                            DropdownMenuItem(text={Text("模拟点赞与评论")}, onClick={simulate=true;menu=false})
                            DropdownMenuItem(text={Text(if(post.pinned) "取消置顶" else "置顶到相册")}, onClick={vm.changePost(post.id){it.copy(pinned=!it.pinned)};menu=false})
                            DropdownMenuItem(text={Text("删除")}, onClick={delete=true;menu=false})
                        }
                    }
                }
                if (!detail) Reactions(post, vm, onPerson, onReply={ reply=it;comment=true })
            }
        }
        if (detail) {
            Spacer(Modifier.height(15.dp))
            Reactions(post, vm, onPerson, onReply={reply=it;comment=true}, avatars=true)
        }
    }
    if (comment) CommentEditor(post, vm, reply) {comment=false}
    if (simulate) SimulationDialog(post, vm) {simulate=false}
    if (delete) AlertDialog(onDismissRequest={delete=false}, title={Text("删除这条动态？")}, text={Text("删除后无法恢复。")}, confirmButton={TextButton(onClick={vm.delete(post.id);delete=false}){Text("删除", color=MaterialTheme.colorScheme.error)}}, dismissButton={TextButton(onClick={delete=false}){Text("取消")}})
}

@Composable fun Reactions(post: Post, vm: CircleViewModel, onPerson: (String) -> Unit, onReply: (String) -> Unit, avatars: Boolean = false) {
    if (post.likes.isEmpty() && post.comments.isEmpty()) return
    Column(Modifier.padding(top=8.dp).fillMaxWidth().clip(RoundedCornerShape(4.dp)).background(MaterialTheme.colorScheme.surfaceVariant)) {
        if (post.likes.isNotEmpty()) Row(Modifier.padding(horizontal=9.dp, vertical=8.dp)) {
            Icon(WeIcons.Like, null, Modifier.padding(top=2.dp).size(16.dp), tint=MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.width(7.dp))
            if (avatars) BoxWithConstraints(Modifier.weight(1f)) {
                val columns = (maxWidth / 35.dp).toInt().coerceAtLeast(1)
                Column(verticalArrangement=Arrangement.spacedBy(5.dp)) {
                    post.likes.chunked(columns).forEach { ids -> Row(horizontalArrangement=Arrangement.spacedBy(5.dp)) {ids.forEach {id -> Avatar(vm.person(id), 30.dp) {onPerson(id)} }} }
                }
            } else {
                val names = buildAnnotatedString {
                    post.likes.forEachIndexed { index, id ->
                        if(index>0) append(", ")
                        pushStringAnnotation("person", id); withStyle(SpanStyle(fontWeight=FontWeight.Medium)) {append(vm.person(id).name)}; pop()
                    }
                }
                ClickableText(names, style=MaterialTheme.typography.bodyMedium.copy(color=MaterialTheme.colorScheme.secondary, lineHeight=21.sp), onClick={offset -> names.getStringAnnotations("person",offset,offset).firstOrNull()?.let {onPerson(it.item)}})
            }
        }
        if (post.likes.isNotEmpty() && post.comments.isNotEmpty()) HorizontalDivider(color=MaterialTheme.colorScheme.onSurface.copy(alpha=.06f), thickness=.5.dp)
        post.comments.forEach { c ->
            val annotated = buildAnnotatedString {
                pushStringAnnotation("person",c.author); withStyle(SpanStyle(color=MaterialTheme.colorScheme.secondary,fontWeight=FontWeight.Medium)) {append(vm.person(c.author).name)};pop()
                if(c.replyTo.isNotBlank()) { append("回复"); pushStringAnnotation("person", c.replyTo); withStyle(SpanStyle(color=MaterialTheme.colorScheme.secondary,fontWeight=FontWeight.Medium)) {append(vm.person(c.replyTo).name)};pop() }
                append(": ${c.text}")
            }
            ClickableText(annotated, Modifier.fillMaxWidth().padding(horizontal=10.dp,vertical=4.dp), style=MaterialTheme.typography.bodyMedium.copy(color=MaterialTheme.colorScheme.onSurface, lineHeight=20.sp), onClick={offset ->
                val name=annotated.getStringAnnotations("person",offset,offset).firstOrNull(); if(name!=null) onPerson(name.item) else onReply(c.author)
            })
        }
        if(post.comments.isNotEmpty()) Spacer(Modifier.height(4.dp))
    }
}

@Composable fun ColumnScope.Detail(post: Post, vm: CircleViewModel, back: () -> Unit, onPerson: (String) -> Unit, onImages: (List<String>, Int) -> Unit, onEdit: () -> Unit) {
    var comment by remember { mutableStateOf(false) }; val context=LocalContext.current
    Bar("详情", back) { Glyph(WeIcons.More, "编辑动态", onEdit) }
    LazyColumn(Modifier.weight(1f).background(MaterialTheme.colorScheme.surface)) {
        item { PostView(post, vm, true, onPerson, {}, onImages, onEdit) }
        if(post.article!=null) item {
            TextButton(onClick={ runCatching {context.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(post.article.url)))}.onFailure {Toast.makeText(context,"无法打开此链接",Toast.LENGTH_SHORT).show()} }, modifier=Modifier.padding(start=56.dp)) {Text("阅读原文", color=MaterialTheme.colorScheme.secondary)}
        }
        item {Spacer(Modifier.height(30.dp))}
    }
    var draft by rememberSaveable(post.id) {mutableStateOf("")}
    fun send() {
        if(draft.isNotBlank()) {
            vm.changePost(post.id) {it.copy(comments=it.comments+Comment(author="me",text=draft.trim()))}
            draft=""
        }
    }
    Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).padding(horizontal=16.dp,vertical=9.dp),verticalAlignment=Alignment.CenterVertically) {
        Row(Modifier.weight(1f).height(42.dp).clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.onSurface.copy(alpha=.05f)),verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.weight(1f).padding(start=12.dp,end=5.dp),contentAlignment=Alignment.CenterStart) {
                if(draft.isBlank()) Text("发表评论:",fontSize=16.sp,color=MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha=.65f))
                BasicTextField(draft,{draft=it},Modifier.fillMaxWidth(),singleLine=true,
                    textStyle=LocalTextStyle.current.copy(fontSize=16.sp,color=MaterialTheme.colorScheme.onSurface),
                    keyboardOptions=KeyboardOptions(imeAction=ImeAction.Send),keyboardActions=KeyboardActions(onSend={send()}))
            }
            Icon(WeIcons.Mike,"麦克风（外观模拟）",Modifier.padding(end=10.dp).size(19.dp),tint=MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(9.dp))
        Box(Modifier.size(32.dp).clickable {comment=true},contentAlignment=Alignment.Center) {Icon(WeIcons.Sticker,"评论者与回复",Modifier.size(29.dp))}
        Spacer(Modifier.width(8.dp))
        Box(Modifier.size(31.dp).clickable {if(post.images.isNotEmpty())onImages(post.images,0) else comment=true},contentAlignment=Alignment.Center) {Icon(WeIcons.Album,"查看动态图片",Modifier.size(29.dp))}
        Spacer(Modifier.width(8.dp))
        Button(onClick={send()},enabled=draft.isNotBlank(),modifier=Modifier.width(62.dp).height(34.dp),shape=RoundedCornerShape(7.dp),contentPadding=PaddingValues(0.dp),
            colors=ButtonDefaults.buttonColors(containerColor=MaterialTheme.colorScheme.primary,
                disabledContainerColor=MaterialTheme.colorScheme.onSurface.copy(alpha=.07f),disabledContentColor=MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha=.55f))) {Text("发送",fontSize=16.sp)}
    }
    if(comment) CommentEditor(post,vm,""){comment=false}
}

@Composable fun CommentEditor(post: Post, vm: CircleViewModel, replyTo: String, close: () -> Unit) {
    var text by remember {mutableStateOf("")}; var author by remember {mutableStateOf("me")};var choose by remember {mutableStateOf(false)}
    AlertDialog(onDismissRequest=close, title={Text(if(replyTo.isBlank())"发表评论" else "回复${vm.person(replyTo).name}")}, text={Column {
        TextButton(onClick={choose=true}) {Text("评论者：${vm.person(author).name} ▾")}
        EditField("评论内容",text,{text=it},3)
    }}, confirmButton={TextButton(enabled=text.isNotBlank(),onClick={vm.changePost(post.id){it.copy(comments=it.comments+Comment(author=author,text=text.trim(),replyTo=replyTo))};close()}){Text("发送")}}, dismissButton={TextButton(onClick=close){Text("取消")}})
    if(choose) PersonPicker(vm, {author=it;choose=false}){choose=false}
}
@Composable fun SimulationDialog(post: Post, vm: CircleViewModel, close: () -> Unit) {
    var likes by remember {mutableFloatStateOf(post.likes.size.coerceIn(10,200).toFloat())}; var comments by remember {mutableFloatStateOf(post.comments.size.toFloat())}
    AlertDialog(onDismissRequest=close, title={Text("模拟互动")}, text={Column {
        Text("点赞 ${likes.roundToInt()} 人"); Slider(likes,{likes=it},valueRange=10f..200f,steps=189)
        Text("评论 ${comments.roundToInt()} 条");Slider(comments,{comments=it},valueRange=0f..30f,steps=29)
        Text("重新生成会替换这条动态的现有点赞和评论。",fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
    }},confirmButton={TextButton(onClick={vm.changePost(post.id){it.copy(likes=Simulation.likes(vm.data!!.people,likes.roundToInt()),comments=Simulation.comments(vm.data!!.people,comments.roundToInt()))};close()}){Text("生成")}},dismissButton={TextButton(onClick=close){Text("取消")}})
}

@Composable fun Album(person: Person, posts: List<Post>, vm: CircleViewModel, back: () -> Unit, publish: () -> Unit, detail: (String) -> Unit, photos: (List<String>, Int) -> Unit, editProfile: () -> Unit) {
    val state=rememberLazyListState()
    val threshold=with(LocalDensity.current){300.dp.toPx()}
    val scrolled by remember { derivedStateOf {state.firstVisibleItemIndex>0 || state.firstVisibleItemScrollOffset>threshold} }
    Box(Modifier.fillMaxSize()) {
    LazyColumn(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface),state=state) {
        item {ProfileHeader(person, {if(person.id=="me")editProfile()}, {if(person.id=="me")editProfile()})}
        val pinned = posts.filter {it.pinned}
        if(pinned.isNotEmpty()) item {
            Row(Modifier.fillMaxWidth().clickable {detail(pinned.first().id)}.padding(horizontal=17.dp, vertical=18.dp),verticalAlignment=Alignment.CenterVertically) {
                Text("置顶",Modifier.width(68.dp),fontSize=21.sp,fontWeight=FontWeight.Medium)
                pinned.take(3).forEach { p ->
                    Box(Modifier.padding(end=5.dp).size(88.dp).clickable {detail(p.id)}) {
                        if(p.images.isNotEmpty()) PinnedMosaic(p.images) else if(p.article!=null) Pic(p.article.cover,Modifier.fillMaxSize()) else Text(p.text,Modifier.padding(5.dp),maxLines=3)
                    }
                }
                Spacer(Modifier.weight(1f))
                Icon(WeIcons.Arrow,null,tint=MaterialTheme.colorScheme.onSurfaceVariant)
            }
            HorizontalDivider(Modifier.padding(horizontal=17.dp),thickness=.5.dp,color=MaterialTheme.colorScheme.onSurface.copy(alpha=.07f))
        }
        if(person.id=="me") item {
            Row(Modifier.padding(start=17.dp,top=25.dp,bottom=10.dp)) {
                Text("今天",Modifier.width(68.dp),fontSize=22.sp,fontWeight=FontWeight.Medium)
                Column(Modifier.size(88.dp).background(MaterialTheme.colorScheme.surfaceVariant).clickable(onClick=publish),verticalArrangement=Arrangement.Center,horizontalAlignment=Alignment.CenterHorizontally) {
                    Icon(WeIcons.CameraFilled,null,tint=MaterialTheme.colorScheme.secondary); Text("发表",fontSize=13.sp,color=MaterialTheme.colorScheme.secondary)
                }
            }
        }
        items(posts.sortedByDescending {it.timestamp},key={it.id}) {p ->
            val today=SimpleDateFormat("yyyyMMdd",Locale.CHINA).format(Date())==SimpleDateFormat("yyyyMMdd",Locale.CHINA).format(Date(p.timestamp))
            Row(Modifier.fillMaxWidth().clickable {detail(p.id)}.padding(start=17.dp,end=17.dp,top=12.dp,bottom=17.dp)) {
                Column(Modifier.width(68.dp)) {
                    if(today) Text(if(person.id=="me") "" else "今天",fontSize=21.sp,fontWeight=FontWeight.Medium)
                    else Row(verticalAlignment=Alignment.Bottom) {
                        Text(SimpleDateFormat("dd",Locale.CHINA).format(Date(p.timestamp)),fontSize=28.sp,fontWeight=FontWeight.Medium)
                        Text(SimpleDateFormat("M月",Locale.CHINA).format(Date(p.timestamp)),fontSize=10.sp,modifier=Modifier.padding(bottom=5.dp))
                    }
                }
                if(p.article!=null) Column(Modifier.weight(1f).background(MaterialTheme.colorScheme.surfaceVariant).padding(9.dp)) {
                    if(p.text.isNotBlank())Text(p.text,fontSize=17.sp,maxLines=2,modifier=Modifier.padding(bottom=6.dp))
                    ArticleCard(p.article,true){detail(p.id)}
                } else if(p.images.isNotEmpty()) {
                    Box(Modifier.size(88.dp).clickable {detail(p.id)}) {
                        Pic(p.images.first(),Modifier.fillMaxSize())
                        if(p.images.size>1)Text("共${p.images.size}张",Modifier.align(Alignment.BottomEnd).background(Color.Black.copy(alpha=.5f)).padding(3.dp),color=Color.White,fontSize=10.sp)
                    }
                    Text(p.text,Modifier.weight(1f).padding(start=9.dp),fontSize=16.sp,maxLines=4,overflow=TextOverflow.Ellipsis)
                } else Text(p.text,Modifier.weight(1f).background(MaterialTheme.colorScheme.surfaceVariant).padding(11.dp),fontSize=16.sp,maxLines=5)
            }
        }
        if(posts.isEmpty())item {Text("还没有动态",Modifier.fillMaxWidth().padding(35.dp),color=MaterialTheme.colorScheme.onSurfaceVariant,textAlign=androidx.compose.ui.text.style.TextAlign.Center)}
        item {Spacer(Modifier.height(50.dp))}
    }
    CoverBar(if(person.id=="me") "我的朋友圈" else person.name,scrolled,back) { tint ->
        if(person.id=="me")Glyph(WeIcons.Camera,"发表动态",publish,tint)
    }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable fun ImageViewer(images: List<String>, index: Int, close: () -> Unit) {
    val pager=rememberPagerState(initialPage=index,pageCount={images.size})
    Dialog(onDismissRequest=close,properties=DialogProperties(usePlatformDefaultWidth=false,decorFitsSystemWindows=false)) {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            HorizontalPager(pager,Modifier.fillMaxSize()) { i ->
                var zoomed by remember {mutableStateOf(false)}
                AsyncImage(images[i], "图片 ${i+1}", Modifier.fillMaxSize().combinedClickable(onClick=close,onDoubleClick={zoomed=!zoomed}),contentScale=if(zoomed)ContentScale.Crop else ContentScale.Fit)
            }
            Text("${pager.currentPage+1} / ${images.size}",Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(25.dp),color=Color.White)
            Box(Modifier.align(Alignment.TopStart).statusBarsPadding()) {Glyph(WeIcons.Close,"关闭图片",close,Color.White)}
        }
    }
}

@Composable private fun PinnedMosaic(images: List<String>) {
    val columns=if(images.size==1)1 else if(images.size<=4)2 else 3
    Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.spacedBy(1.dp)) {
        images.take(9).chunked(columns).forEach {row->
            Row(Modifier.weight(1f),horizontalArrangement=Arrangement.spacedBy(1.dp)) {
                row.forEach {Pic(it,Modifier.weight(1f).fillMaxHeight())}
                repeat(columns-row.size) {Spacer(Modifier.weight(1f))}
            }
        }
    }
}
