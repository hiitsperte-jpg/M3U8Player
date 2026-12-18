package com.m3u8player.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "streams")
data class StreamEntity(
    @PrimaryKey val url: String,
    val name: String,
    val addedAt: Long,
    val builtIn: Boolean = false
)

@Dao
interface StreamDao {
    @Query("SELECT * FROM streams ORDER BY builtIn ASC, addedAt DESC")
    fun all(): Flow<List<StreamEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(stream: StreamEntity)

    @Query("DELETE FROM streams WHERE url = :url")
    suspend fun delete(url: String)

    @Query("SELECT COUNT(*) FROM streams")
    suspend fun count(): Int
}

@Database(entities = [StreamEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun streamDao(): StreamDao

    companion object {
        @Volatile private var instance: AppDatabase? = null
        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "m3u8player.db")
                .build().also { instance = it }
        }
    }
}

/**
 * Starter list: channels whose operators publish their live HLS feeds openly
 * and free. Verified live at build time. BBC and Sky are NOT here on purpose:
 * Sky's channels are subscription and DRM protected and the BBC's live
 * streams only run inside iPlayer, so there is no legitimate public m3u8 for
 * either. Anything the user has the rights to can be pasted in and played.
 */
object StarterStreams {
    val list = listOf(
        StreamEntity(
            url = "https://ntv1.akamaized.net/hls/live/2014075/NASA-NTV1-HLS/master.m3u8",
            name = "NASA TV Public",
            addedAt = 0,
            builtIn = true
        ),
        StreamEntity(
            url = "https://dwamdstream102.akamaized.net/hls/live/2015525/dwstream102/index.m3u8",
            name = "DW English",
            addedAt = 1,
            builtIn = true
        ),
        StreamEntity(
            url = "https://static.france24.com/live/F24_EN_LO_HLS/live_web.m3u8",
            name = "France 24 English",
            addedAt = 2,
            builtIn = true
        ),
        StreamEntity(
            url = "https://rbmn-live.akamaized.net/hls/live/590964/BoRB-AT/master.m3u8",
            name = "Red Bull TV",
            addedAt = 3,
            builtIn = true
        )
    )
}
