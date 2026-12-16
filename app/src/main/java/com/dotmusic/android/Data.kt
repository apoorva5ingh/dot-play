package com.dotmusic.android
import android.app.Application
import android.content.Context
import androidx.room.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query as HttpQuery
import com.google.gson.JsonObject
@HiltAndroidApp class DotApp : Application()
@Entity data class Track(@PrimaryKey val id:String, val title:String, val artist:String="", val favorite:Boolean=false, val played:Long=0)
@Dao interface Tracks {
 @Query("SELECT * FROM Track ORDER BY played DESC") fun all():Flow<List<Track>>
 @Query("SELECT * FROM Track WHERE id = :id") suspend fun find(id:String):Track?
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun save(track:Track)
 @Query("DELETE FROM Track WHERE id = :id") suspend fun remove(id:String)
}
@Database(entities=[Track::class],version=1,exportSchema=false) abstract class MusicDb:RoomDatabase(){abstract fun tracks():Tracks}
data class Lyrics(val syncedLyrics:String?,val plainLyrics:String?)
interface LyricsApi { @GET("api/get") suspend fun get(@HttpQuery("track_name") title:String,@HttpQuery("artist_name") artist:String):Lyrics }
interface YoutubeApi { @GET("youtube/v3/search") suspend fun search(@HttpQuery("part") part:String="snippet", @HttpQuery("type") type:String="video", @HttpQuery("maxResults") count:Int=20,@HttpQuery("q") query:String,@HttpQuery("key") key:String,@HttpQuery("videoEmbeddable") embeddable:String="true"):JsonObject }
@Module @InstallIn(SingletonComponent::class) object Dependencies {
 @Provides @Singleton fun db(@ApplicationContext context:Context)=Room.databaseBuilder(context,MusicDb::class.java,"music.db").build()
 @Provides fun tracks(db:MusicDb)=db.tracks()
 @Provides fun lyrics():LyricsApi=Retrofit.Builder().baseUrl("https://lrclib.net/").addConverterFactory(GsonConverterFactory.create()).build().create(LyricsApi::class.java)
 @Provides fun youtube():YoutubeApi=Retrofit.Builder().baseUrl("https://www.googleapis.com/").addConverterFactory(GsonConverterFactory.create()).build().create(YoutubeApi::class.java)
}
