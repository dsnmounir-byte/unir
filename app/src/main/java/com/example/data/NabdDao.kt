package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface NabdDao {
  @Transaction
  @Query("SELECT * FROM posts ORDER BY createdAtMillis DESC")
  fun observeAllPosts(): Flow<List<PostWithComments>>

  @Transaction
  @Query("SELECT * FROM posts WHERE isBookmarked = 1 ORDER BY createdAtMillis DESC")
  fun observeBookmarkedPosts(): Flow<List<PostWithComments>>

  @Query("SELECT * FROM notifications ORDER BY createdAtMillis DESC")
  fun observeNotifications(): Flow<List<NotificationEntity>>

  @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
  fun observeUserProfile(): Flow<UserProfileEntity?>

  @Query("SELECT COUNT(*) FROM posts")
  suspend fun getPostsCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPost(post: PostEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertComment(comment: CommentEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertNotification(notification: NotificationEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProfile(profile: UserProfileEntity)

  @Query(
    """
    UPDATE posts 
    SET isLiked = :isLiked, likesCount = :likesCount 
    WHERE id = :postId
    """
  )
  suspend fun updateLike(postId: Long, isLiked: Boolean, likesCount: Int)

  @Query(
    """
    UPDATE posts 
    SET isReposted = :isReposted, repostsCount = :repostsCount 
    WHERE id = :postId
    """
  )
  suspend fun updateRepost(postId: Long, isReposted: Boolean, repostsCount: Int)

  @Query("UPDATE posts SET isBookmarked = :isBookmarked WHERE id = :postId")
  suspend fun updateBookmark(postId: Long, isBookmarked: Boolean)

  @Query("DELETE FROM posts WHERE id = :postId")
  suspend fun deletePost(postId: Long)

  @Query("UPDATE notifications SET isRead = 1")
  suspend fun markAllNotificationsRead()
}
