package com.example.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "posts")
data class PostEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val authorName: String,
  val authorHandle: String,
  val authorAvatarSeed: Int,
  val isVerified: Boolean = false,
  val content: String,
  val hashtag: String = "",
  val imageUrl: String? = null,
  val bundledImageKey: String? = null,
  val createdAtMillis: Long,
  val likesCount: Int = 0,
  val isLiked: Boolean = false,
  val repostsCount: Int = 0,
  val isReposted: Boolean = false,
  val isBookmarked: Boolean = false,
  val isUserPost: Boolean = false,
)

@Entity(
  tableName = "comments",
  foreignKeys =
    [
      ForeignKey(
        entity = PostEntity::class,
        parentColumns = ["id"],
        childColumns = ["postId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index(value = ["postId"])],
)
data class CommentEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val postId: Long,
  val authorName: String,
  val authorHandle: String,
  val authorAvatarSeed: Int,
  val content: String,
  val createdAtMillis: Long,
)

data class PostWithComments(
  @Embedded val post: PostEntity,
  @Relation(parentColumn = "id", entityColumn = "postId") val comments: List<CommentEntity>,
)

@Entity(tableName = "notifications")
data class NotificationEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val type: String, // LIKE, COMMENT, REPOST, FOLLOW
  val actorName: String,
  val actorHandle: String,
  val actorAvatarSeed: Int,
  val message: String,
  val postSnippet: String? = null,
  val postId: Long? = null,
  val isRead: Boolean = false,
  val createdAtMillis: Long,
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
  @PrimaryKey val id: Int = 1,
  val displayName: String,
  val handle: String,
  val bio: String,
  val location: String,
  val followersCount: Int,
  val followingCount: Int,
)
