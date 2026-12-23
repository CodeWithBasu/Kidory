package com.kidory.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Room
import androidx.room.RoomDatabase

// ponytail: field-level KeyStore AES-256-GCM encryption keeps APK well under 8MB
// without SQLCipher's ~4MB/ABI native lib; swap in SupportFactory if full-page DB encryption is required.

@Entity(tableName = "story_progress")
data class StoryProgressEntity(
    @PrimaryKey val storyId: String,
    val currentChapterId: String,
    val currentBeatIndex: Int,
    /** AES-256-GCM encrypted JSON containing visited nodes, flags, stats, and unlocked endings. */
    val encryptedMatrixPayload: String,
    val updatedAtMs: Long,
)

@Entity(tableName = "choice_history")
data class ChoiceHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val storyId: String,
    val fromChapterId: String,
    val choiceId: String,
    val toChapterId: String,
    val chosenAtMs: Long,
)

@Entity(tableName = "bookmarks", primaryKeys = ["storyId", "chapterId"])
data class BookmarkEntity(
    val storyId: String,
    val chapterId: String,
    val beatIndex: Int,
    val encryptedExcerpt: String,
    val savedAtMs: Long,
)

@Entity(tableName = "saved_quotes")
data class SavedQuoteEntity(
    @PrimaryKey val id: String,
    val storyId: String,
    val language: String,
    val tintHex: String,
    val encryptedQuote: String,
    val createdAtMs: Long,
)

@Entity(tableName = "reading_activity")
data class ReadingActivityEntity(
    @PrimaryKey val dateIso: String,
    val chaptersRead: Int,
)

@Database(
    entities = [
        StoryProgressEntity::class,
        ChoiceHistoryEntity::class,
        BookmarkEntity::class,
        SavedQuoteEntity::class,
        ReadingActivityEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class KidoryDatabase : RoomDatabase() {
    abstract fun dao(): KidoryDao

    companion object {
        @Volatile private var instance: KidoryDatabase? = null

        fun getInstance(context: Context): KidoryDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    KidoryDatabase::class.java,
                    "kidory.db",
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build().also { instance = it }
            }
    }
}