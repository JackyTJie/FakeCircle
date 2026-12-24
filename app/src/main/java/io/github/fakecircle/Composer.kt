package io.github.fakecircle

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlin.math.roundToInt
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

@Composable fun Composer(vm: CircleViewModel, editId: String, back: () -> Unit, published: () -> Unit) {
    val existing=vm.data!!.posts.firstOrNull {it.id==editId};val context=LocalContext.current;val scope=rememberCoroutineScope();val clipboard=LocalClipboardManager.current
    var text by rememberSaveable(editId){mutableStateOf(existing?.text.orEmpty())}
    var mode by rememberSaveable(editId){mutableStateOf(if(existing?.article!=null) "链接" else if(!existing?.images.isNullOrEmpty()) "图片" else "文字")}
    var url by rememberSaveable(editId){mutableStateOf(existing?.article?.url.orEmpty())}
    var title by rememberSaveable(editId){mutableStateOf(existing?.article?.title.orEmpty())}
    var cover by rememberSaveable(editId){mutableStateOf(existing?.article?.cover.orEmpty())}
    var source by rememberSaveable(editId){mutableStateOf(existing?.article?.source.orEmpty())}
    var parsedUrl by rememberSaveable(editId){mutableStateOf(existing?.article?.url.orEmpty())}
    var images by rememberSaveable(editId){mutableStateOf(existing?.images.orEmpty())}
    var author by rememberSaveable(editId){mutableStateOf(existing?.author ?: "me")}
    var timestamp by rememberSaveable(editId){mutableLongStateOf(existing?.timestamp ?: System.currentTimeMillis())}
    var likes by rememberSaveable(editId){mutableFloatStateOf((existing?.likes?.size ?: vm.data!!.defaultLikes).coerceIn(10,200).toFloat())}
    var commentCount by rememberSaveable(editId){mutableFloatStateOf((existing?.comments?.size ?: 0).toFloat())}
    var retry by remember{mutableIntStateOf(0)}
    var busy by remember{mutableStateOf(false)};var importing by remember{mutableStateOf(false)};var error by rememberSaveable{mutableStateOf("")}
    var choose by remember{mutableStateOf(false)};var discard by remember{mutableStateOf(false)};var regenerate by rememberSaveable{mutableStateOf(existing==null)}
    var pickCover by remember{mutableStateOf(false)}
    val imagePicker=rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        if(uris.isNotEmpty())scope.launch {
            importing=true
            try { if(pickCover)cover=vm.importImage(uris.first()) else images=(images+uris.take(9-images.size).map {vm.importImage(it)}).take(9) }
            catch(e:Exception){error=e.message ?: "导入图片失败"}
            importing=false
        }
    }
    LaunchedEffect(url, mode, retry) {
        if(mode != "链接" || url.isBlank() || url == parsedUrl) return@LaunchedEffect
        val input = url
        delay(650)
        busy = true; error = ""
        try {
            val article = withContext(Dispatchers.IO) { ArticleParser.load(input) }
            title = article.title; cover = article.cover; source = article.source; parsedUrl = input
            if(cover.isBlank()) error = "已提取标题，但未找到封面，可以选择图片。"
        } catch(e: CancellationException) { throw e }
        catch(e: Exception) { error = "${e.message ?: "解析失败"}。可以在下方手动填写。" }
        finally { busy = false }
    }
    val canPublish=!busy && !importing && when(mode){"链接"->title.isNotBlank() && url.isNotBlank();"图片"->images.isNotEmpty();else->text.isNotBlank()}
    val modified=text!=existing?.text.orEmpty() || url!=existing?.article?.url.orEmpty() || images!=existing?.images.orEmpty() || title!=existing?.article?.title.orEmpty() || author!=(existing?.author ?: "me") || existing!=null && timestamp!=existing.timestamp
    fun cancel(){if(modified)discard=true else back()}
    androidx.activity.compose.BackHandler {cancel()}
    Bar(if(existing==null)"发表朋友圈" else "编辑朋友圈",{cancel()}) {
        Button(enabled=canPublish,onClick={
            try {
                val article=if(mode=="链接")Article(ArticleParser.normalizeUrl(url),title.trim(),cover.trim(),source.trim()) else null
                val post=Post(id=existing?.id ?: UUID.randomUUID().toString(),author=author,text=text.trim(),article=article,images=if(mode=="图片")images else emptyList(),timestamp=timestamp,
                    likes=if(regenerate || existing==null)Simulation.likes(vm.data!!.people,likes.roundToInt()) else existing.likes,
                    comments=if(regenerate || existing==null)Simulation.comments(vm.data!!.people,commentCount.roundToInt()) else existing.comments,pinned=existing?.pinned ?: false)
                vm.update {it.copy(posts=it.posts.filterNot {p->p.id==post.id}+post)};published()
            }catch(e:Exception){error=e.message ?: "发布失败"}
        },modifier=Modifier.padding(end=12.dp).height(34.dp),shape=RoundedCornerShape(5.dp),colors=ButtonDefaults.buttonColors(containerColor=Green)){Text(if(existing==null)"发表" else "保存",color=androidx.compose.ui.graphics.Color.White)}
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).background(MaterialTheme.colorScheme.surface).padding(20.dp)) {
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {listOf("文字","图片","链接").forEach {m-> FilterChip(selected=mode==m,onClick={mode=m;error=""},label={Text(m)})}}
        TextField(text,{text=it},Modifier.fillMaxWidth().heightIn(min=125.dp),placeholder={Text("这一刻的想法……")},colors=TextFieldDefaults.colors(focusedContainerColor=MaterialTheme.colorScheme.surface,unfocusedContainerColor=MaterialTheme.colorScheme.surface,focusedIndicatorColor=androidx.compose.ui.graphics.Color.Transparent,unfocusedIndicatorColor=androidx.compose.ui.graphics.Color.Transparent))
        if(mode=="链接") {
            EditField("粘贴文章链接",url,{url=it;parsedUrl=""},keyboardType=androidx.compose.ui.text.input.KeyboardType.Uri)
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                TextButton(onClick={clipboard.getText()?.text?.let {url=it;parsedUrl=""}}){Text("从剪贴板粘贴")}
                TextButton(enabled=url.isNotBlank() && !busy,onClick={ parsedUrl=""; retry++
                }){if(busy)CircularProgressIndicator(Modifier.size(15.dp),strokeWidth=2.dp) else Text("提取标题和封面")}
            }
            EditField("文章标题",title,{title=it},2)
            Spacer(Modifier.height(9.dp));EditField("公众号 / 来源",source,{source=it})
            Spacer(Modifier.height(9.dp));EditField("封面图片链接（也可从相册选择）",cover,{cover=it},keyboardType=androidx.compose.ui.text.input.KeyboardType.Uri)
            TextButton(enabled=!importing,onClick={pickCover=true;imagePicker.launch("image/*")}){Icon(WeIcons.Album,null);Text(" 选择封面图片")}
            if(title.isNotBlank()) {SectionLabel("卡片预览");ArticleCard(Article(url,title,cover,source)){} }
            if(parsedUrl.isBlank() && title.isBlank())Text("粘贴链接后自动提取；遇到验证页时可手动补全。",fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if(mode=="图片") {
            images.chunked(3).forEachIndexed { row, group -> Row(horizontalArrangement=Arrangement.spacedBy(6.dp),modifier=Modifier.padding(bottom=6.dp)) {group.forEachIndexed { col, image ->
                Box(Modifier.size(90.dp)) {Pic(image,Modifier.fillMaxSize());IconButton(onClick={images=images.filterIndexed {i,_->i!=row*3+col}},modifier=Modifier.align(Alignment.TopEnd).size(28.dp).background(MaterialTheme.colorScheme.surface.copy(alpha=.8f))) {Icon(WeIcons.Close,"移除图片",Modifier.size(18.dp))}}
            }}}
            if(images.size<9)OutlinedButton(enabled=!importing,onClick={pickCover=false;imagePicker.launch("image/*")}){Icon(Icons.Outlined.Add,null);Text(" 添加图片 ${images.size}/9")}
            if(importing)LinearProgressIndicator(Modifier.fillMaxWidth())
        }
        if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error,fontSize=13.sp,modifier=Modifier.padding(vertical=10.dp))
        Spacer(Modifier.height(24.dp));HorizontalDivider();Spacer(Modifier.height(9.dp))
        Cell("发布者",subtitle=vm.person(author).name,onClick={choose=true})
        Cell("发布时间",subtitle=SimpleDateFormat("MM-dd HH:mm",Locale.CHINA).format(Date(timestamp)),onClick={
            val cal=Calendar.getInstance().apply{timeInMillis=timestamp}
            DatePickerDialog(context,{_,y,m,d->
                cal.set(y,m,d)
                TimePickerDialog(context,{_,h,min->cal.set(Calendar.HOUR_OF_DAY,h);cal.set(Calendar.MINUTE,min);cal.set(Calendar.SECOND,0);timestamp=cal.timeInMillis},cal.get(Calendar.HOUR_OF_DAY),cal.get(Calendar.MINUTE),true).show()
            },cal.get(Calendar.YEAR),cal.get(Calendar.MONTH),cal.get(Calendar.DAY_OF_MONTH)).show()
        })
        if(existing!=null)Row(verticalAlignment=Alignment.CenterVertically){Checkbox(regenerate,{regenerate=it});Text("重新生成模拟互动")}
        if(regenerate || existing==null) {
            Spacer(Modifier.height(14.dp));Text("模拟点赞：${likes.roundToInt()} 人",fontSize=15.sp)
            Slider(likes,{likes=it},valueRange=10f..200f,steps=189)
            Text("模拟评论：${commentCount.roundToInt()} 条",fontSize=15.sp);Slider(commentCount,{commentCount=it},valueRange=0f..30f,steps=29)
        }
        Spacer(Modifier.height(45.dp))
    }
    if(choose)PersonPicker(vm,{author=it;choose=false}){choose=false}
    if(discard)AlertDialog(onDismissRequest={discard=false},title={Text("放弃未保存的内容？")},confirmButton={TextButton(onClick={discard=false;back()}){Text("放弃")}},dismissButton={TextButton(onClick={discard=false}){Text("继续编辑")}})
}
