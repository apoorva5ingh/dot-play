package com.dotmusic.android
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
@HiltViewModel class MusicViewModel @Inject constructor(private val dao:Tracks,private val api:YoutubeApi,private val lyricsApi:LyricsApi):ViewModel(){
 val library=dao.all().stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
 val results=MutableStateFlow<List<Track>>(emptyList())
 val current=MutableStateFlow<Track?>(null)
 val lyrics=MutableStateFlow<Lyrics?>(null)
 val error=MutableStateFlow("")
 val queue=MutableStateFlow<List<Track>>(emptyList())
 val repeat=MutableStateFlow(false)
 val shuffle=MutableStateFlow(false)
 val busy=MutableStateFlow(false)
 private var lyricJob:Job?=null
 private var searchJob:Job?=null
 fun search(q:String,key:String=BuildConfig.YT_KEY){if(q.isBlank())return;searchJob?.cancel();searchJob=viewModelScope.launch { try {
 error.value="";busy.value=true
 if(key.isBlank()){error.value="Add your YouTube API key in Settings, or open a video link directly.";return@launch}
 results.value=api.search(query=q.trim(),key=key.trim()).getAsJsonArray("items").mapNotNull { item ->
 val obj=item.asJsonObject; val id=obj.getAsJsonObject("id").get("videoId")?.asString ?: return@mapNotNull null
 val s=obj.getAsJsonObject("snippet");Track(id,s.get("title").asString,s.get("channelTitle").asString)
 }
 if(results.value.isEmpty())error.value="No results found."
 } catch(e:CancellationException){throw e}catch(e:Exception){error.value="Search failed. Check your API key, quota and network."}finally{busy.value=false} }}
 fun select(t:Track){current.value=t; lyrics.value=null; lyricJob?.cancel(); viewModelScope.launch{dao.save(t.copy(favorite=dao.find(t.id)?.favorite ?: t.favorite,played=System.currentTimeMillis()))};lyricJob=viewModelScope.launch{try{lyrics.value=lyricsApi.get(t.title,t.artist)}catch(e:CancellationException){throw e}catch(_:Exception){}}}
 fun favorite(t:Track){viewModelScope.launch{val old=dao.find(t.id)?:t;dao.save(old.copy(favorite=!old.favorite))}}
 fun enqueue(t:Track){queue.value=queue.value+t}
 fun next(){val list=queue.value;if(list.isNotEmpty()){val t=if(shuffle.value) list.random() else list.first();queue.value=list.toMutableList().apply{remove(t)};select(t)}}
}
