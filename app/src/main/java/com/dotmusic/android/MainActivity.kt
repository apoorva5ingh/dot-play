package com.dotmusic.android
import android.os.Bundle
import android.webkit.*
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.animation.core.*
import coil.compose.AsyncImage
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject
@AndroidEntryPoint class MainActivity:ComponentActivity(){
 private val vm:MusicViewModel by viewModels()
 private var web:WebView?=null
 private var playing by mutableStateOf(false)
 private var position by mutableFloatStateOf(0f)
 private var duration by mutableFloatStateOf(0f)
 private var playerError by mutableStateOf("")
 private var foreground=false
 private var ready by mutableStateOf(false)
 private fun js(code:String){web?.evaluateJavascript(code,null)}
 override fun onResume(){super.onResume();foreground=true}
 override fun onPause(){foreground=false;js("pause()");super.onPause()}
 override fun onDestroy(){web?.removeJavascriptInterface("Android");web?.destroy();web=null;super.onDestroy()}
 inner class Bridge {
 @JavascriptInterface fun ready(){runOnUiThread{ready=true;vm.current.value?.let{js("load("+JSONObject.quote(it.id)+")")}}}
 @JavascriptInterface fun progress(p:Double,d:Double){runOnUiThread{position=p.toFloat().coerceAtLeast(0f);duration=d.toFloat().coerceAtLeast(0f)}}
 @JavascriptInterface fun state(s:Int){runOnUiThread{playing=s==1;if(playing&&!foreground)js("pause()");if(s==0&&foreground){if(vm.repeat.value){js("seek(0);play()")}else vm.next()}}}
 @JavascriptInterface fun error(code:Int){runOnUiThread{playerError="YouTube playback error "+code+". This video may not allow embedding."}}
 }
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);enableEdgeToEdge();setContent {val prefs=remember{getSharedPreferences("settings",MODE_PRIVATE)};var light by remember{mutableStateOf(prefs.getBoolean("light",false))};MaterialTheme(colorScheme=if(light)lightColorScheme()else darkColorScheme(primary=Color(0xFFBCECA5),surface=Color(0xFF171717),background=Color(0xFF101010))) { Surface(Modifier.fillMaxSize()){ Screen(light){light=!light;prefs.edit().putBoolean("light",light).apply()} } } }}
 @Composable private fun Screen(light:Boolean,toggleTheme:()->Unit){
 val library by vm.library.collectAsState();val results by vm.results.collectAsState();val current by vm.current.collectAsState();val lyrics by vm.lyrics.collectAsState();val error by vm.error.collectAsState();val queue by vm.queue.collectAsState();val repeat by vm.repeat.collectAsState();val shuffle by vm.shuffle.collectAsState();val busy by vm.busy.collectAsState()
 val prefs=remember{getSharedPreferences("settings",MODE_PRIVATE)}
 var key by remember{mutableStateOf(prefs.getString("key",BuildConfig.YT_KEY).orEmpty())}
 var query by remember{mutableStateOf("")};var style by remember{mutableStateOf(prefs.getString("style","Apple")?:"Apple")};var tab by remember{mutableStateOf("Search")};var showLyrics by remember{mutableStateOf(false)};var timer by remember{mutableIntStateOf(0)}
 LaunchedEffect(timer){if(timer>0){kotlinx.coroutines.delay(timer*60000L);js("pause()");timer=0}}
 Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal=16.dp)){
 Row(verticalAlignment=Alignment.CenterVertically){Text("dot(.)music",fontSize=28.sp,modifier=Modifier.weight(1f));TextButton(onClick=toggleTheme){Text(if(light)"Dark" else "Light")}}
 current?.let { track ->
 AndroidView(factory={context-> WebView(context).apply {web=this;settings.javaScriptEnabled=true;settings.domStorageEnabled=true;settings.allowFileAccess=false;settings.allowContentAccess=false;settings.mediaPlaybackRequiresUserGesture=true;addJavascriptInterface(Bridge(),"Android");webViewClient=object:WebViewClient(){override fun shouldOverrideUrlLoading(view:WebView,request:WebResourceRequest):Boolean{return request.isForMainFrame}};loadDataWithBaseURL("https://com.dotmusic.android/",context.assets.open("player.html").bufferedReader().use{it.readText()},"text/html","UTF-8",null)}},modifier=Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(12.dp)))
 LaunchedEffect(track.id,ready){playerError="";position=0f;duration=0f;if(ready)js("load("+JSONObject.quote(track.id)+")")}
 Text("YouTube • Official embedded player",style=MaterialTheme.typography.labelSmall)
 if(playerError.isNotEmpty())Text(playerError,color=MaterialTheme.colorScheme.error)
 Row(verticalAlignment=Alignment.CenterVertically){Artwork(track,style);Column(Modifier.weight(1f).padding(12.dp)){Text(track.title,maxLines=2);Text(track.artist,maxLines=1);if(style=="Cassette")Text("TAPE %03d".format(position.toInt()))}}
 Slider(value=position.coerceIn(0f,duration.coerceAtLeast(1f)),onValueChange={js("seek("+it+")")},valueRange=0f..duration.coerceAtLeast(1f))
 Row(horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth()){TextButton(onClick={js(if(playing)"pause()" else "play()")}){Text(if(playing)"Pause" else "Play")};TextButton(onClick={vm.next()}){Text("Next")};TextButton(onClick={vm.favorite(track)}){Text(if(library.any{it.id==track.id&&it.favorite})"Liked" else "Like")};TextButton(onClick={showLyrics=!showLyrics}){Text("Lyrics")}}
 }
 Row(Modifier.horizontalScroll(rememberScrollState())){listOf("Apple","Nothing","Vinyl","Cassette").forEach{FilterChip(selected=style==it,onClick={style=it;prefs.edit().putString("style",it).apply()},label={Text(it)},modifier=Modifier.padding(end=4.dp))}}
 Row(Modifier.horizontalScroll(rememberScrollState())){listOf("Search","Library","Favorites","Queue","Settings").forEach{TextButton(onClick={tab=it;showLyrics=false}){Text(it,color=if(tab==it)MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)}}}
 if(showLyrics){val lines=remember(lyrics){parse(lyrics?.syncedLyrics.orEmpty())};val active=lines.indexOfLast{it.first<=position};val state=androidx.compose.foundation.lazy.rememberLazyListState();LaunchedEffect(active){if(active>=0)state.animateScrollToItem(active)};LazyColumn(Modifier.weight(1f),state=state){if(lines.isEmpty())item{Text(lyrics?.plainLyrics?:"Lyrics unavailable")};items(lines.size){i->Text(lines[i].second,fontSize=if(i==active)24.sp else 16.sp,color=if(i==active)MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,modifier=Modifier.padding(8.dp))}}}
 else if(tab=="Settings"){Column(Modifier.weight(1f).verticalScroll(rememberScrollState())){Text("Settings",style=MaterialTheme.typography.headlineSmall);OutlinedTextField(key,{key=it},label={Text("Your YouTube Data API key")},visualTransformation=PasswordVisualTransformation(),singleLine=true,modifier=Modifier.fillMaxWidth());TextButton(onClick={prefs.edit().putString("key",key.trim()).apply()}){Text("Save key on device")};Text("Unofficial app. Not affiliated with YouTube or Google.");Text("Video must remain visible during playback.");TextButton(onClick={timer=if(timer==0)30 else 0}){Text(if(timer==0)"Sleep in 30 minutes" else "Cancel sleep timer")};TextButton(onClick={vm.repeat.value=!repeat}){Text("Repeat: "+repeat)};TextButton(onClick={vm.shuffle.value=!shuffle}){Text("Shuffle: "+shuffle)}}}
 else {if(tab=="Search"){OutlinedTextField(query,{query=it},label={Text("Search or paste video ID/link")},modifier=Modifier.fillMaxWidth(),singleLine=true);Row{Button(onClick={vm.search(query,key)},enabled=!busy){Text(if(busy)"Searching…" else "Search")};TextButton(onClick={val id=extract(query);if(id!=null)vm.select(Track(id,"YouTube video"))else vm.error.value="Invalid video ID or URL"}){Text("Open video")}};if(error.isNotEmpty())Text(error,color=MaterialTheme.colorScheme.error)}
 val list=when(tab){"Library"->library;"Favorites"->library.filter{it.favorite};"Queue"->queue;else->results};LazyColumn(Modifier.weight(1f)){if(list.isEmpty())item{Text(if(tab=="Search")"Find something to play." else "Nothing here yet.",modifier=Modifier.padding(16.dp))};items(list){t->Row(Modifier.fillMaxWidth().clickable{vm.select(t)}.padding(vertical=8.dp),verticalAlignment=Alignment.CenterVertically){AsyncImage("https://i.ytimg.com/vi/"+t.id+"/mqdefault.jpg",null,Modifier.size(60.dp).clip(RoundedCornerShape(8.dp)));Column(Modifier.weight(1f).padding(8.dp)){Text(t.title,maxLines=2);Text(t.artist,maxLines=1)};TextButton(onClick={vm.enqueue(t)}){Text("+")}}}}}
 }
 }
 @Composable private fun Artwork(t:Track,style:String){val spin=remember{Animatable(0f)};LaunchedEffect(playing,style){if(style=="Vinyl"){if(playing){while(true){spin.animateTo(spin.value+360f,tween(3500,easing=LinearEasing))}}else spin.animateTo(spin.value+30f,tween(600,easing=LinearOutSlowInEasing))}};Box(Modifier.size(64.dp).clip(if(style=="Vinyl")CircleShape else RoundedCornerShape(10.dp)).background(Brush.linearGradient(listOf(Color.DarkGray,Color.Black))),contentAlignment=Alignment.Center){AsyncImage("https://i.ytimg.com/vi/"+t.id+"/mqdefault.jpg",null,Modifier.fillMaxSize().rotate(if(style=="Vinyl")spin.value else 0f).clip(if(style=="Vinyl")CircleShape else RoundedCornerShape(8.dp)));if(style=="Nothing")Text("···",color=Color.White)}}
 private fun extract(raw:String):String?{val s=raw.trim();if(s.matches(Regex("[A-Za-z0-9_-]{11}")))return s;val u=android.net.Uri.parse(s);val host=u.host?.lowercase();val parts=u.pathSegments;val id=when{host=="youtu.be"->parts.firstOrNull();host in setOf("youtube.com","www.youtube.com","m.youtube.com","music.youtube.com")->u.getQueryParameter("v")?:parts.takeIf{it.firstOrNull() in setOf("shorts","embed")}?.getOrNull(1);else->null};return id?.takeIf{it.matches(Regex("[A-Za-z0-9_-]{11}"))}}
 private fun parse(s:String):List<Pair<Float,String>>{val re=Regex("""\[(\d+):(\d+(?:\.\d+)?)\](.*)""");return s.lineSequence().mapNotNull{re.matchEntire(it)?.let{m->(m.groupValues[1].toFloat()*60+m.groupValues[2].toFloat()) to m.groupValues[3]}}.sortedBy{it.first}.toList()}
}
