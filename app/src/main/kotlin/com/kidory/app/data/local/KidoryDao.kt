package com.kidory.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface KidoryDao {
    @Query("SELECT * FROM story_progress ORDER BY updatedAtMs DESC")
    fun observeAllProgress(): Flow<List<StoryProgressEntity>>

    @Query("SELECT * FROM story_progress WHERE storyId = :storyId LIMIT 1")
    suspend fun getProgress(storyId: String): StoryProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entity: StoryProgressEntity)

    @Insert
    suspend fun insertChoice(entity: ChoiceHistoryEntity)

    @Query("SELECT * FROM bookmarks ORDER BY savedAtMs DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(entity: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE storyId = :storyId AND chapterId = :chapterId")
    suspend fun deleteBookmark(storyId: String, chapterId: String)

    @Query("SELECT * FROM saved_quotes ORDER BY createdAtMs DESC")
    fun observeQuotes(): Flow<List<SavedQuoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuote(entity: SavedQuoteEntity)

    @Query("DELETE FROM saved_quotes WHERE id = :id")
    suspend fun deleteQuote(id: String)

    @Query("SELECT * FROM reading_activity ORDER BY dateIso ASC")
    fun observeActivity(): Flow<List<ReadingActivityEntity>>

    @Query("SELECT * FROM reading_activity WHERE dateIso = :dateIso LIMIT 1")
    suspend fun getActivity(dateIso: String): ReadingActivityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertActivity(entity: ReadingActivityEntity)

    @Query("DELETE FROM story_progress")
    suspend fun clearProgress()

    @Query("DELETE FROM choice_history")
    suspend fun clearChoices()

    @Query("DELETE FROM bookmarks")
    suspend fun clearBookmarks()

    @Query("DELETE FROM saved_quotes")
    suspend fun clearQuotes()

    @Query("DELETE FROM reading_activity")
    suspend fun clearActivity()
}