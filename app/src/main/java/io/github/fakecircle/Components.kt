package io.github.fakecircle

import androidx.compose.foundation.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import java.text.SimpleDateFormat
import java.util.*

val Green = Color(0xFF07C160)
@Composable fun Pic(uri: String, modifier: Modifier, description: String? = null) {
    Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
        Icon(WeIcons.Album, null, Modifier.size(22.dp), tint=MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha=.4f))
        AsyncImage(model = uri, contentDescription = description, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    }
}
@Composable fun Avatar(person: Person, size: Dp = 40.dp, onClick: (() -> Unit)? = null) {
    Pic(person.avatar, Modifier.size(size).clip(RoundedCornerShape(4.dp)).then(if (onClick != null) Modifier.clickable(onClick=onClick) else Modifier), "${person.name}的头像")
}
@Composable fun Glyph(icon: ImageVector, label: String, onClick: () -> Unit, tint: Color = MaterialTheme.colorScheme.onSurface) {
    IconButton(onClick = onClick) { Icon(icon, label, Modifier.size(25.dp), tint=tint) }
}
@Composable fun Bar(title: String, back: (() -> Unit)? = null, actions: @Composable RowScope.() -> Unit = {}) {
    Box(Modifier.fillMaxWidth().height(56.dp).background(MaterialTheme.colorScheme.background)) {
        Text(title, Modifier.align(Alignment.Center), fontSize=18.sp, fontWeight=FontWeight.Medium)
        if (back != null) Glyph(WeIcons.Back, "返回", back)
        Row(Modifier.align(Alignment.CenterEnd), verticalAlignment=Alignment.CenterVertically, content=actions)
    }
}
@Composable fun Cell(title: String, icon: ImageVector? = null, color: Color = MaterialTheme.colorScheme.onSurface, subtitle: String? = null, onClick: () -> Unit) {
    Column {
    Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).clickable(onClick=onClick).heightIn(min=57.dp).padding(horizontal=19.dp, vertical=16.dp), verticalAlignment=Alignment.CenterVertically) {
        if (icon != null) { if(title=="朋友圈") MomentsIcon() else Icon(icon, null, Modifier.size(25.dp), tint=color); Spacer(Modifier.width(14.dp)) }
        Text(title, Modifier.weight(1f), fontSize=17.sp)
        if (subtitle != null) Text(subtitle, color=MaterialTheme.colorScheme.onSurfaceVariant, fontSize=14.sp)
        Spacer(Modifier.width(7.dp)); Icon(WeIcons.Arrow, null, Modifier.size(22.dp), tint=MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if(title=="扫一扫" || title=="看一看") HorizontalDivider(Modifier.padding(start=58.dp),thickness=.5.dp,color=MaterialTheme.colorScheme.onSurface.copy(alpha=.07f))
    }
}
@Composable fun SectionLabel(text: String) { Text(text, Modifier.padding(start=20.dp, top=23.dp, bottom=10.dp), fontSize=13.sp, color=MaterialTheme.colorScheme.onSurfaceVariant) }
@Composable fun EditField(label: String, value: String, onChange: (String) -> Unit, lines: Int = 1, modifier: Modifier = Modifier, keyboardType: KeyboardType = KeyboardType.Text) {
    OutlinedTextField(value, onChange, modifier.fillMaxWidth(), label={ Text(label) }, minLines=lines, singleLine=lines==1, keyboardOptions=KeyboardOptions(keyboardType=keyboardType), shape=RoundedCornerShape(7.dp))
}
@Composable fun ArticleCard(article: Article, compact: Boolean = false, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(if (compact) 0.dp else 5.dp)).background(MaterialTheme.colorScheme.surfaceVariant).clickable(onClick=onClick).padding(6.dp), verticalAlignment=Alignment.CenterVertically) {
        Pic(article.cover, Modifier.size(50.dp), "文章封面")
        Text(article.title.ifBlank { "链接" }, Modifier.padding(start=11.dp, end=4.dp).weight(1f), fontSize=15.sp, lineHeight=21.sp, maxLines=2, overflow=TextOverflow.Ellipsis)
    }
}
@Composable fun PhotoGrid(images: List<String>, onImage: (Int) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val side = ((maxWidth - 8.dp) / 3).coerceAtMost(112.dp)
        if (images.size == 1) Pic(images[0], Modifier.width(190.dp).height(225.dp).clickable { onImage(0) }, "动态图片，点击查看")
        else Column(verticalArrangement=Arrangement.spacedBy(4.dp)) {
            val columns = if (images.size == 4) 2 else 3
            images.chunked(columns).forEachIndexed { row, list -> Row(horizontalArrangement=Arrangement.spacedBy(4.dp)) { list.forEachIndexed { col, uri ->
                Pic(uri, Modifier.size(side).clickable { onImage(row * columns + col) }, "动态图片，点击查看")
            } } }
        }
    }
}
fun relativeTime(time: Long, detail: Boolean = false): String {
    val now = System.currentTimeMillis(); val delta = (now-time).coerceAtLeast(0)
    val sameDay = SimpleDateFormat("yyyyMMdd", Locale.CHINA).format(Date(now)) == SimpleDateFormat("yyyyMMdd", Locale.CHINA).format(Date(time))
    return if (detail && sameDay) SimpleDateFormat("HH:mm", Locale.CHINA).format(Date(time)) else when {
        delta < 60000 -> "刚刚"; delta < 3600000 -> "${delta/60000}分钟前"; sameDay -> "${delta/3600000}小时前"
        delta < 86400000 * 2L -> "昨天 ${SimpleDateFormat("HH:mm", Locale.CHINA).format(Date(time))}"
        else -> SimpleDateFormat("M月d日 HH:mm", Locale.CHINA).format(Date(time))
    }
}

@Composable fun CoverBar(title: String, scrolled: Boolean, back: () -> Unit, actions: @Composable RowScope.(Color) -> Unit) {
    val tint=if(scrolled)MaterialTheme.colorScheme.onSurface else Color.White
    Box(Modifier.fillMaxWidth().background(if(scrolled)MaterialTheme.colorScheme.background else Color.Transparent).statusBarsPadding().height(56.dp)) {
        if(scrolled)Text(title,Modifier.align(Alignment.Center),fontSize=18.sp,fontWeight=FontWeight.Medium)
        Glyph(WeIcons.Back,"返回",back,tint)
        Row(Modifier.align(Alignment.CenterEnd),verticalAlignment=Alignment.CenterVertically){actions(tint)}
    }
}
