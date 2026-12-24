package io.github.fakecircle

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlin.math.roundToInt
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.platform.LocalClipboardManager
import kotlinx.coroutines.launch

@Composable fun Settings(vm: CircleViewModel, data: AppData, editProfile: () -> Unit, album: () -> Unit, contacts: () -> Unit, about: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).clickable(onClick=editProfile).padding(horizontal=25.dp,vertical=27.dp),verticalAlignment=Alignment.CenterVertically) {
            Avatar(data.me,61.dp);Column(Modifier.weight(1f).padding(start=18.dp)) {Text(data.me.name,fontSize=22.sp,fontWeight=FontWeight.Medium);Text("修改头像、昵称与朋友圈背景",fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,modifier=Modifier.padding(top=8.dp))};Icon(WeIcons.Arrow,null)
        }
        Spacer(Modifier.height(9.dp));Cell("朋友圈",WeIcons.PhotoWall,onClick=album)
        Spacer(Modifier.height(9.dp));Cell("个人资料与背景",WeIcons.Person,onClick=editProfile)
        Cell("模拟联系人",WeIcons.Contacts,subtitle="${data.people.size} 人",onClick=contacts)
        SectionLabel("外观")
        Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(15.dp),horizontalArrangement=Arrangement.spacedBy(7.dp)) {
            listOf("system" to "跟随系统","light" to "浅色","dark" to "深色").forEach {(value,label)->FilterChip(data.theme==value,{vm.update{it.copy(theme=value)}},label={Text(label)})}
        }
        SectionLabel("发布默认值")
        Column(Modifier.background(MaterialTheme.colorScheme.surface).padding(19.dp)) {
            Text("默认点赞人数：${data.defaultLikes}")
            Slider(data.defaultLikes.toFloat(),{value->vm.update{it.copy(defaultLikes=value.roundToInt())}},valueRange=10f..200f,steps=189)
        }
        SectionLabel("项目")
        Cell("关于 FakeCircle",WeIcons.Info,onClick=about)
        Text("离线模拟 · 数据保存在本机 · MIT 开源",Modifier.fillMaxWidth().padding(24.dp),fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,textAlign=androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable fun ProfileEditor(vm: CircleViewModel, back: () -> Unit) {
    val me=vm.data!!.me;val context=LocalContext.current;val scope=rememberCoroutineScope()
    var name by rememberSaveable{mutableStateOf(me.name)};var signature by rememberSaveable{mutableStateOf(me.signature)}
    var avatar by rememberSaveable{mutableStateOf(me.avatar)};var cover by rememberSaveable{mutableStateOf(me.cover)}
    var target by remember{mutableStateOf("avatar")};var busy by remember{mutableStateOf(false)};var gallery by remember{mutableStateOf(false)}
    val picker=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {uri->if(uri!=null)scope.launch {
        busy=true
        try {val path=vm.importImage(uri);if(target=="avatar")avatar=path else cover=path}catch(e:Exception){Toast.makeText(context,e.message,Toast.LENGTH_LONG).show()}
        busy=false
    }}
    Bar("个人资料",back) {TextButton(enabled=name.isNotBlank() && name.codePointCount(0,name.length)<=30 && !busy,onClick={vm.update{it.copy(me=me.copy(name=name.trim(),signature=signature.trim(),avatar=avatar,cover=cover))};back()}){Text("保存")}}
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            Avatar(me.copy(avatar=avatar),72.dp);Spacer(Modifier.width(12.dp))
            Column {TextButton(enabled=!busy,onClick={target="avatar";picker.launch("image/*")}){Text("从相册选择头像")};TextButton(onClick={gallery=true}){Text("使用内置头像")}}
        }
        Spacer(Modifier.height(20.dp));EditField("昵称",name,{name=it.replace('\n',' ').replace('\r',' ')})
        Spacer(Modifier.height(12.dp));EditField("个性签名",signature,{signature=it.take(100)},2)
        SectionLabel("朋友圈背景")
        Pic(cover,Modifier.fillMaxWidth().height(210.dp).clickable(enabled=!busy){target="cover";picker.launch("image/*")},"点击更换朋友圈背景")
        TextButton(enabled=!busy,onClick={target="cover";picker.launch("image/*")}){Text("从相册选择背景")}
        if(busy)LinearProgressIndicator(Modifier.fillMaxWidth())
    }
    if(gallery)AlertDialog(onDismissRequest={gallery=false},title={Text("选择内置头像")},text={LazyColumn(Modifier.heightIn(max=350.dp)) {
        items(vm.data!!.people.chunked(5)) {group->Row(horizontalArrangement=Arrangement.spacedBy(9.dp),modifier=Modifier.padding(bottom=9.dp)){group.forEach{p->Avatar(p,40.dp){avatar=p.avatar;gallery=false}}}}
    }},confirmButton={TextButton(onClick={gallery=false}){Text("取消")}})
}

@Composable fun ContactList(vm: CircleViewModel, people: List<Person>, editable: Boolean = false, onPerson: (String) -> Unit) {
    var query by rememberSaveable {mutableStateOf("")}
    Column {TextField(query,{query=it},Modifier.fillMaxWidth().padding(10.dp),placeholder={Text("搜索联系人")},singleLine=true,leadingIcon={Icon(WeIcons.Search,null)})
        LazyColumn(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
            items(people.filter{it.name.contains(query,true)},key={it.id}) {p->Row(Modifier.fillMaxWidth().clickable{onPerson(p.id)}.padding(horizontal=18.dp,vertical=9.dp),verticalAlignment=Alignment.CenterVertically) {
                Avatar(p);Text(p.name,Modifier.padding(start=13.dp).weight(1f),fontSize=16.sp,maxLines=1,overflow=androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                if(editable) Icon(WeIcons.Pencil,"编辑${p.name}",Modifier.size(17.dp),tint=MaterialTheme.colorScheme.onSurfaceVariant)
            }}
        }
    }
}
@Composable fun PersonPicker(vm: CircleViewModel, select: (String) -> Unit, close: () -> Unit) {
    var query by rememberSaveable{mutableStateOf("")}
    AlertDialog(onDismissRequest=close,title={Text("选择联系人")},text={Column {
        EditField("搜索昵称",query,{query=it})
        LazyColumn(Modifier.heightIn(max=350.dp)) {items((listOf(vm.data!!.me)+vm.data!!.people).filter{it.name.contains(query,true)},key={it.id}) {p->Row(Modifier.fillMaxWidth().clickable{select(p.id)}.padding(vertical=8.dp),verticalAlignment=Alignment.CenterVertically){Avatar(p,32.dp);Text(p.name,Modifier.padding(start=10.dp))}}}
    }},confirmButton={TextButton(onClick=close){Text("取消")}})
}
@Composable fun ContactManager(vm: CircleViewModel) {
    var id by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var avatar by rememberSaveable { mutableStateOf("") }
    var signature by rememberSaveable { mutableStateOf("") }
    var cover by rememberSaveable { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var batch by rememberSaveable { mutableStateOf(false) }
    val scope=rememberCoroutineScope(); val context=LocalContext.current
    var imageTarget by remember { mutableStateOf("avatar") }
    val picker=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if(uri!=null) scope.launch {
            busy=true
            try { val image=vm.importImage(uri); if(imageTarget=="cover") cover=image else avatar=image }
            catch(e:Exception) { Toast.makeText(context,e.message,Toast.LENGTH_LONG).show() }
            finally { busy=false }
        }
    }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(start=18.dp,end=9.dp,top=8.dp),verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("昵称可以自己改",fontWeight=FontWeight.Medium)
                Text("点按编辑，点赞和评论会同步显示新名字",fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick={batch=true}) { Text("批量改名") }
        }
        Box(Modifier.weight(1f)) {
            ContactList(vm,vm.data!!.people,editable=true) { pid ->
                val p=vm.person(pid);id=pid;name=p.name;avatar=p.avatar;signature=p.signature;cover=p.cover
            }
        }
    }
    if(id.isNotBlank()) AlertDialog(onDismissRequest={if(!busy)id=""},title={Text("编辑联系人")},text={Column(Modifier.verticalScroll(rememberScrollState())) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            Avatar(Person(id,name,avatar),48.dp)
            TextButton(enabled=!busy,onClick={imageTarget="avatar";picker.launch("image/*")}) {Text("更换头像")}
        }
        EditField("昵称",name,{name=it.replace('\n',' ').replace('\r',' ')})
        Text("中英文、数字、空格和 emoji 都可以",fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,modifier=Modifier.padding(top=5.dp,bottom=10.dp))
        EditField("签名",signature,{signature=it},2)
        TextButton(enabled=!busy,onClick={imageTarget="cover";picker.launch("image/*")}) {Text("更换相册背景")}
    }},confirmButton={TextButton(enabled=name.isNotBlank() && name.codePointCount(0,name.length)<=30 && !busy,onClick={
        vm.update { data -> data.copy(people=data.people.map { p ->
            if(p.id==id) p.copy(name=name.trim(),avatar=avatar,signature=signature,cover=cover,
                nameEdited=p.nameEdited || name.trim()!=p.name) else p
        }) };id=""
    }) {Text("保存")}},dismissButton={TextButton(enabled=!busy,onClick={id=""}) {Text("取消")}})
    if(batch) BatchNicknames(vm) {batch=false}
}

@Composable private fun BatchNicknames(vm: CircleViewModel, close: () -> Unit) {
    val people=vm.data!!.people
    var text by rememberSaveable {mutableStateOf(people.joinToString("\n") {it.name})}
    val clipboard=LocalClipboardManager.current
    val error=Nicknames.validate(text,people.size)
    Dialog(onDismissRequest=close,properties=DialogProperties(usePlatformDefaultWidth=false)) {
        Surface(Modifier.fillMaxWidth().padding(18.dp),shape=androidx.compose.foundation.shape.RoundedCornerShape(12.dp)) {
            Column(Modifier.padding(20.dp)) {
                Text("批量修改昵称",fontSize=19.sp,fontWeight=FontWeight.Medium)
                Text("一行一个，共 ${people.size} 行。只改名字，头像、动态和互动关系会保留。",fontSize=13.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,modifier=Modifier.padding(top=8.dp,bottom=8.dp))
                OutlinedTextField(text,{text=it},Modifier.fillMaxWidth().height(310.dp),maxLines=12,label={Text("联系人昵称")})
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                    Text("${Nicknames.parse(text).size} / ${people.size}",Modifier.weight(1f),fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
                    TextButton(onClick={clipboard.getText()?.text?.let {text=it}}) {Text("粘贴名单")}
                }
                if(error!=null) Text(error,color=MaterialTheme.colorScheme.error,fontSize=12.sp)
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.End) {
                    TextButton(onClick=close) {Text("取消")}
                    TextButton(enabled=error==null,onClick={
                        val names=Nicknames.parse(text)
                        vm.update {it.copy(people=Nicknames.rename(it.people,names))};close()
                    }) {Text("保存全部")}
                }
            }
        }
    }
}

@Composable fun AboutScreen() {
    val context=LocalContext.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(25.dp)) {
        Text("FakeCircle",fontSize=30.sp,fontWeight=FontWeight.Bold);Text("0.0.1-beta2 · MIT License",Modifier.padding(top=8.dp),color=MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(24.dp));Text("一个可自定义的朋友圈界面模拟器。支持文章卡片、九宫格图片、个人相册与本地模拟互动。")
        Spacer(Modifier.height(16.dp));Text("这是独立开源项目，与微信及腾讯无关联。所有联系人和互动均为本地模拟，不会向真实朋友圈发布，也不会产生真实点赞。")
        Spacer(Modifier.height(16.dp));Text("隐私：没有账户、统计或后台服务。只在你主动提取链接和加载远程封面时访问对应网站；导入图片复制到应用私有目录。卸载应用会清除本地数据。")
        Spacer(Modifier.height(16.dp));Text("照片：Picsum / Unsplash，图片及作者来源记录在 asset_sources.json。昵称按公开昵称风格独立整理，不代表真实用户或流行度排名。")
        TextButton(onClick={val text=context.assets.open("asset_sources.json").bufferedReader().readText();(context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager).setPrimaryClip(android.content.ClipData.newPlainText("图片来源",text));Toast.makeText(context,"图片来源已复制",Toast.LENGTH_SHORT).show()}){Text("复制图片来源清单")}
    }
}
