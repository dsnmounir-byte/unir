package com.example.data

import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class SupabaseSyncConfig(
  val baseUrl: String,
  val anonKey: String,
  val postsTable: String = "posts",
)

sealed interface SyncResult {
  data class Success(val syncedCount: Int) : SyncResult
  data class Skipped(val reason: String) : SyncResult
  data class Error(val message: String) : SyncResult
}

class SupabaseSyncManager(
  private val config: SupabaseSyncConfig,
) {
  fun isConfigured(): Boolean =
    config.baseUrl.isNotBlank() && config.anonKey.isNotBlank()

  suspend fun syncUserPosts(posts: List<PostEntity>): SyncResult =
    withContext(Dispatchers.IO) {
      if (!isConfigured()) {
        return@withContext SyncResult.Skipped("Supabase credentials are not configured")
      }
      val userPosts = posts.filter { it.isUserPost }
      if (userPosts.isEmpty()) {
        return@withContext SyncResult.Success(0)
      }

      runCatching {
        val endpoint = "${config.baseUrl.trimEnd('/')}/rest/v1/${config.postsTable}"
        val payload = buildPostsJsonArray(userPosts)
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
          requestMethod = "POST"
          connectTimeout = 10_000
          readTimeout = 10_000
          doOutput = true
          setRequestProperty("apikey", config.anonKey)
          setRequestProperty("Authorization", "Bearer ${config.anonKey}")
          setRequestProperty("Content-Type", "application/json")
          setRequestProperty("Prefer", "resolution=merge-duplicates,return=minimal")
        }

        connection.outputStream.use { out ->
          out.write(payload.toByteArray(Charsets.UTF_8))
        }

        val code = connection.responseCode
        connection.disconnect()

        if (code in 200..299) {
          SyncResult.Success(userPosts.size)
        } else {
          SyncResult.Error("HTTP $code")
        }
      }.getOrElse { ex ->
        SyncResult.Error(ex.message ?: "Unknown sync error")
      }
    }

  private fun buildPostsJsonArray(posts: List<PostEntity>): String =
    posts.joinToString(prefix = "[", postfix = "]") { post ->
      """{"local_id":${post.id},"author_handle":${escapeJson(post.authorHandle)},"content":${escapeJson(post.content)},"hashtag":${escapeJson(post.hashtag)},"image_url":${post.imageUrl?.let(::escapeJson) ?: "null"},"is_bookmarked":${post.isBookmarked},"created_at_millis":${post.createdAtMillis}}"""
    }

  private fun escapeJson(value: String): String {
    val escaped = buildString(value.length) {
      for (ch in value) {
        when (ch) {
          '\\' -> append("\\\\")
          '"' -> append("\\\"")
          '\n' -> append("\\n")
          '\r' -> append("\\r")
          '\t' -> append("\\t")
          else -> append(ch)
        }
      }
    }
    return "\"$escaped\""
  }
}
