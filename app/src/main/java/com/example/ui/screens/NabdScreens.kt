package com.example.ui.screens

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.NotificationEntity
import com.example.data.PostEntity
import com.example.data.UserProfileEntity
import com.example.ui.NabdUiState
import com.example.ui.TrendingTopic
import com.example.ui.components.NabdAvatar
import com.example.ui.components.NabdEmptyState
import com.example.ui.components.PostCard
import com.example.ui.components.PostComposerCard
import com.example.ui.components.formatRelativeArabicTime
import com.example.ui.theme.NabdBackground
import com.example.ui.theme.NabdIndigoSecondary
import com.example.ui.theme.NabdLikeRose
import com.example.ui.theme.NabdOutline
import com.example.ui.theme.NabdOutlineSubtle
import com.example.ui.theme.NabdRepostEmerald
import com.example.ui.theme.NabdSkyContainer
import com.example.ui.theme.NabdSkyPrimary
import com.example.ui.theme.NabdSurface
import com.example.ui.theme.NabdSurfaceVariant
import com.example.ui.theme.NabdTextMuted
import com.example.ui.theme.NabdTextPrimary
import com.example.ui.theme.NabdTextSecondary
import com.unir.notes.R
import java.io.File
import java.io.FileOutputStream

private const val PREFS_NAME = "unir_profile_prefs"
private const val KEY_NOTIFICATIONS_ENABLED = "notifications_enabled"
private const val KEY_COMPACT_FEED = "compact_feed"

private fun customMediaFile(context: Context, fileName: String): File =
  File(context.filesDir, fileName)

private fun saveUriToInternalFile(context: Context, uri: Uri, fileName: String): Boolean =
  runCatching {
    val input = context.contentResolver.openInputStream(uri) ?: return false
    val outFile = customMediaFile(context, fileName)
    input.use { inStream ->
      FileOutputStream(outFile).use { outStream -> inStream.copyTo(outStream) }
    }
    true
  }.getOrDefault(false)

private fun loadBitmapFromFile(file: File): ImageBitmap? {
  if (!file.exists()) return null
  return runCatching { BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() }.getOrNull()
}

@Composable
fun HomeFeedScreen(
  uiState: NabdUiState,
  showInlineTrendingStrip: Boolean,
  onPublishPost: (content: String, hashtag: String, imageUrl: String?) -> Unit,
  onLikeClick: (PostEntity) -> Unit,
  onRepostClick: (PostEntity) -> Unit,
  onBookmarkClick: (PostEntity) -> Unit,
  onShareClick: (PostEntity) -> Unit,
  onToggleComments: (Long) -> Unit,
  onAddComment: (Long, String) -> Unit,
  onHashtagClick: (String) -> Unit,
  onDeletePost: (Long) -> Unit,
  onOpenSearch: () -> Unit,
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(bottom = 24.dp),
  ) {
    item(key = "home_header") {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier =
              Modifier.size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(NabdSkyPrimary, NabdIndigoSecondary))),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              tint = Color(0xFF061624),
              modifier = Modifier.size(20.dp),
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.headlineSmall,
              color = NabdTextPrimary,
            )
            Text(
              text = "دفتر ملاحظات داكن • حفظ محلي ومزامنة سحابية",
              style = MaterialTheme.typography.labelSmall,
              color = NabdTextSecondary,
            )
          }
        }

        IconButton(
          onClick = onOpenSearch,
          modifier = Modifier.testTag("home_search_shortcut"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = "البحث في الملاحظات",
            tint = NabdSkyPrimary,
          )
        }
      }
    }

    item(key = "composer") {
      PostComposerCard(
        userProfile = uiState.userProfile,
        onPublish = onPublishPost,
      )
    }

    if (showInlineTrendingStrip && uiState.trendingTopics.isNotEmpty()) {
      item(key = "trending_strip") {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.LocalFireDepartment,
              contentDescription = null,
              tint = NabdSkyPrimary,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.trending_title),
              style = MaterialTheme.typography.titleSmall,
              color = NabdTextPrimary,
            )
          }
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            uiState.trendingTopics.forEach { topic ->
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NabdSurfaceVariant)
                    .border(1.dp, NabdOutlineSubtle, RoundedCornerShape(14.dp))
                    .clickable { onHashtagClick(topic.tag) }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = topic.tag,
                    style = MaterialTheme.typography.labelLarge,
                    color = NabdSkyPrimary,
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "${topic.postCount}",
                    style = MaterialTheme.typography.labelSmall,
                    color = NabdTextMuted,
                  )
                }
              }
            }
          }
        }
      }
    }

    items(items = uiState.posts, key = { it.post.id }) { item ->
      PostCard(
        item = item,
        isCommentsExpanded = uiState.expandedCommentPostIds.contains(item.post.id),
        onLikeClick = { onLikeClick(item.post) },
        onRepostClick = { onRepostClick(item.post) },
        onBookmarkClick = { onBookmarkClick(item.post) },
        onShareClick = { onShareClick(item.post) },
        onToggleComments = { onToggleComments(item.post.id) },
        onAddComment = { commentText -> onAddComment(item.post.id, commentText) },
        onHashtagClick = onHashtagClick,
        onDeleteClick = if (item.post.isUserPost) ({ onDeletePost(item.post.id) }) else null,
      )
    }
  }
}

@Composable
fun ExploreScreen(
  uiState: NabdUiState,
  onSearchQueryChange: (String) -> Unit,
  onSelectHashtag: (String?) -> Unit,
  onLikeClick: (PostEntity) -> Unit,
  onRepostClick: (PostEntity) -> Unit,
  onBookmarkClick: (PostEntity) -> Unit,
  onShareClick: (PostEntity) -> Unit,
  onToggleComments: (Long) -> Unit,
  onAddComment: (Long, String) -> Unit,
  onDeletePost: (Long) -> Unit,
  onBackToHome: () -> Unit,
) {
  BackHandler {
    if (uiState.selectedHashtag != null || uiState.searchQuery.isNotBlank()) {
      onSelectHashtag(null)
      onSearchQueryChange("")
    } else {
      onBackToHome()
    }
  }

  val query = uiState.searchQuery.trim()
  val activeTag = uiState.selectedHashtag
  val filteredPosts =
    uiState.posts.filter { item ->
      val p = item.post
      val matchesTag =
        activeTag == null ||
          p.hashtag.equals(activeTag, ignoreCase = true) ||
          p.content.contains(activeTag, ignoreCase = true)
      val matchesQuery =
        query.isEmpty() ||
          p.content.contains(query, ignoreCase = true) ||
          p.authorName.contains(query, ignoreCase = true) ||
          p.authorHandle.contains(query, ignoreCase = true) ||
          p.hashtag.contains(query, ignoreCase = true)
      matchesTag && matchesQuery
    }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(bottom = 24.dp),
  ) {
    item(key = "explore_search_header") {
      Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(
          text = "استكشف والترند",
          style = MaterialTheme.typography.headlineSmall,
          color = NabdTextPrimary,
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
          value = uiState.searchQuery,
          onValueChange = onSearchQueryChange,
          placeholder = {
            Text(
              text = stringResource(R.string.search_hint),
              style = MaterialTheme.typography.bodyMedium,
              color = NabdTextMuted,
            )
          },
          leadingIcon = {
            Icon(
              imageVector = Icons.Outlined.Search,
              contentDescription = null,
              tint = NabdSkyPrimary,
            )
          },
          trailingIcon = {
            if (uiState.searchQuery.isNotEmpty()) {
              IconButton(onClick = { onSearchQueryChange("") }) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = "مسح البحث",
                  tint = NabdTextSecondary,
                )
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(24.dp),
          modifier = Modifier.fillMaxWidth().testTag("explore_search_input"),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NabdSkyPrimary,
              unfocusedBorderColor = NabdOutline,
              focusedContainerColor = NabdSurface,
              unfocusedContainerColor = NabdSurface,
              focusedTextColor = NabdTextPrimary,
              unfocusedTextColor = NabdTextPrimary,
            ),
        )
      }
    }

    if (activeTag != null) {
      item(key = "active_hashtag_banner") {
        Surface(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
          shape = RoundedCornerShape(14.dp),
          color = NabdSkyContainer,
          border = BorderStroke(1.dp, NabdSkyPrimary.copy(alpha = 0.45f)),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.Tag,
                contentDescription = null,
                tint = NabdSkyPrimary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "تصفية حسب: $activeTag",
                style = MaterialTheme.typography.titleSmall,
                color = NabdSkyPrimary,
              )
            }
            IconButton(onClick = { onSelectHashtag(null) }) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "إلغاء التصفية",
                tint = NabdSkyPrimary,
              )
            }
          }
        }
      }
    }

    item(key = "trending_card") {
      TrendingTopicsCard(
        topics = uiState.trendingTopics,
        selectedTag = activeTag,
        onTopicClick = { tag -> onSelectHashtag(if (activeTag == tag) null else tag) },
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
      )
    }

    item(key = "results_label") {
      Text(
        text =
          if (activeTag != null || query.isNotEmpty()) "نتائج البحث (${filteredPosts.size})"
          else "أحدث الملاحظات الرائجة",
        style = MaterialTheme.typography.titleSmall,
        color = NabdTextSecondary,
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
      )
    }

    if (filteredPosts.isEmpty()) {
      item(key = "empty_search") {
        NabdEmptyState(
          icon = Icons.Outlined.Search,
          title = stringResource(R.string.empty_search_title),
          subtitle = stringResource(R.string.empty_search_subtitle),
        )
      }
    } else {
      items(items = filteredPosts, key = { it.post.id }) { item ->
        PostCard(
          item = item,
          isCommentsExpanded = uiState.expandedCommentPostIds.contains(item.post.id),
          onLikeClick = { onLikeClick(item.post) },
          onRepostClick = { onRepostClick(item.post) },
          onBookmarkClick = { onBookmarkClick(item.post) },
          onShareClick = { onShareClick(item.post) },
          onToggleComments = { onToggleComments(item.post.id) },
          onAddComment = { commentText -> onAddComment(item.post.id, commentText) },
          onHashtagClick = { tag -> onSelectHashtag(tag) },
          onDeleteClick = if (item.post.isUserPost) ({ onDeletePost(item.post.id) }) else null,
        )
      }
    }
  }
}

@Composable
fun TrendingTopicsCard(
  topics: List<TrendingTopic>,
  selectedTag: String?,
  onTopicClick: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = NabdSurface,
    border = BorderStroke(1.dp, NabdOutlineSubtle),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.LocalFireDepartment,
          contentDescription = null,
          tint = NabdSkyPrimary,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.trending_title),
          style = MaterialTheme.typography.titleMedium,
          color = NabdTextPrimary,
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      topics.take(5).forEachIndexed { index, topic ->
        val isSelected = selectedTag == topic.tag
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(12.dp))
              .background(if (isSelected) NabdSkyContainer else Color.Transparent)
              .clickable { onTopicClick(topic.tag) }
              .padding(horizontal = 10.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "${index + 1} • ${topic.categoryLabel}",
              style = MaterialTheme.typography.labelSmall,
              color = NabdTextMuted,
            )
            Text(
              text = topic.tag,
              style = MaterialTheme.typography.titleSmall,
              color = if (isSelected) NabdSkyPrimary else NabdTextPrimary,
              fontWeight = FontWeight.Bold,
            )
          }
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = NabdSurfaceVariant,
          ) {
            Text(
              text = "${topic.postCount} ملاحظات",
              style = MaterialTheme.typography.labelSmall,
              color = NabdTextSecondary,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
        if (index < topics.take(5).lastIndex) {
          HorizontalDivider(color = NabdOutlineSubtle, thickness = 0.5.dp)
        }
      }
    }
  }
}

@Composable
fun NotificationsScreen(
  notifications: List<NotificationEntity>,
  onBackToHome: () -> Unit,
) {
  BackHandler(onBack = onBackToHome)

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(bottom = 24.dp),
  ) {
    item(key = "notif_header") {
      Text(
        text = stringResource(R.string.nav_notifications),
        style = MaterialTheme.typography.headlineSmall,
        color = NabdTextPrimary,
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
      )
    }

    if (notifications.isEmpty()) {
      item(key = "notif_empty") {
        NabdEmptyState(
          icon = Icons.Outlined.NotificationsNone,
          title = "لا توجد إشعارات جديدة",
          subtitle = "ستظهر هنا التفاعلات والتنبيهات الخاصة بملاحظاتك.",
        )
      }
    } else {
      items(items = notifications, key = { it.id }) { notif ->
        val (badgeIcon, badgeColor) =
          when (notif.type) {
            "LIKE" -> Icons.Rounded.Favorite to NabdLikeRose
            "REPOST" -> Icons.Rounded.Repeat to NabdRepostEmerald
            "FOLLOW" -> Icons.Rounded.PersonAdd to NabdIndigoSecondary
            else -> Icons.Outlined.ChatBubbleOutline to NabdSkyPrimary
          }

        Surface(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
          shape = RoundedCornerShape(18.dp),
          color = NabdSurface,
          border = BorderStroke(1.dp, NabdOutlineSubtle),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Box(
              modifier =
                Modifier.size(36.dp)
                  .clip(CircleShape)
                  .background(badgeColor.copy(alpha = 0.16f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = badgeIcon,
                contentDescription = null,
                tint = badgeColor,
                modifier = Modifier.size(18.dp),
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                NabdAvatar(name = notif.actorName, seed = notif.actorAvatarSeed, size = 30.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = notif.actorName,
                  style = MaterialTheme.typography.titleSmall,
                  color = NabdTextPrimary,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = formatRelativeArabicTime(notif.createdAtMillis),
                  style = MaterialTheme.typography.labelSmall,
                  color = NabdTextMuted,
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = notif.message,
                style = MaterialTheme.typography.bodyMedium,
                color = NabdTextPrimary,
              )
              if (!notif.postSnippet.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = notif.postSnippet,
                  style = MaterialTheme.typography.bodySmall,
                  color = NabdTextSecondary,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun BookmarksScreen(
  uiState: NabdUiState,
  onLikeClick: (PostEntity) -> Unit,
  onRepostClick: (PostEntity) -> Unit,
  onBookmarkClick: (PostEntity) -> Unit,
  onShareClick: (PostEntity) -> Unit,
  onToggleComments: (Long) -> Unit,
  onAddComment: (Long, String) -> Unit,
  onHashtagClick: (String) -> Unit,
  onDeletePost: (Long) -> Unit,
  onBackToHome: () -> Unit,
) {
  BackHandler(onBack = onBackToHome)

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(bottom = 24.dp),
  ) {
    item(key = "bookmarks_header") {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.nav_bookmarks),
          style = MaterialTheme.typography.headlineSmall,
          color = NabdTextPrimary,
        )
        Text(
          text = "${uiState.bookmarkedPosts.size} محفوظ",
          style = MaterialTheme.typography.labelLarge,
          color = NabdSkyPrimary,
        )
      }
    }

    if (uiState.bookmarkedPosts.isEmpty()) {
      item(key = "bookmarks_empty") {
        NabdEmptyState(
          icon = Icons.Outlined.BookmarkBorder,
          title = stringResource(R.string.empty_bookmarks_title),
          subtitle = stringResource(R.string.empty_bookmarks_subtitle),
        )
      }
    } else {
      items(items = uiState.bookmarkedPosts, key = { it.post.id }) { item ->
        PostCard(
          item = item,
          isCommentsExpanded = uiState.expandedCommentPostIds.contains(item.post.id),
          onLikeClick = { onLikeClick(item.post) },
          onRepostClick = { onRepostClick(item.post) },
          onBookmarkClick = { onBookmarkClick(item.post) },
          onShareClick = { onShareClick(item.post) },
          onToggleComments = { onToggleComments(item.post.id) },
          onAddComment = { commentText -> onAddComment(item.post.id, commentText) },
          onHashtagClick = onHashtagClick,
          onDeleteClick = if (item.post.isUserPost) ({ onDeletePost(item.post.id) }) else null,
        )
      }
    }
  }
}

@Composable
fun ProfileScreen(
  uiState: NabdUiState,
  onUpdateProfile: (displayName: String, bio: String, location: String) -> Unit,
  onLikeClick: (PostEntity) -> Unit,
  onRepostClick: (PostEntity) -> Unit,
  onBookmarkClick: (PostEntity) -> Unit,
  onShareClick: (PostEntity) -> Unit,
  onToggleComments: (Long) -> Unit,
  onAddComment: (Long, String) -> Unit,
  onHashtagClick: (String) -> Unit,
  onDeletePost: (Long) -> Unit,
  onBackToHome: () -> Unit,
) {
  BackHandler(onBack = onBackToHome)

  val context = LocalContext.current
  val profile = uiState.userProfile
  var selectedSubTab by rememberSaveable { mutableIntStateOf(0) }
  var showEditDialog by rememberSaveable { mutableStateOf(false) }
  var showSettingsDialog by rememberSaveable { mutableStateOf(false) }
  var mediaVersion by rememberSaveable { mutableIntStateOf(0) }

  val coverBitmap =
    remember(mediaVersion) { loadBitmapFromFile(customMediaFile(context, "cover_custom.jpg")) }
  val avatarBitmap =
    remember(mediaVersion) { loadBitmapFromFile(customMediaFile(context, "avatar_custom.jpg")) }

  val coverPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null && saveUriToInternalFile(context, uri, "cover_custom.jpg")) {
        mediaVersion += 1
      }
    }

  val avatarPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null && saveUriToInternalFile(context, uri, "avatar_custom.jpg")) {
        mediaVersion += 1
      }
    }

  val displayedPosts =
    when (selectedSubTab) {
      0 -> uiState.posts.filter { it.post.isUserPost || it.post.isReposted }
      1 -> uiState.posts.filter { it.post.isLiked }
      else -> uiState.bookmarkedPosts
    }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(bottom = 24.dp),
  ) {
    item(key = "profile_header") {
      Column(modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth().height(156.dp)) {
          if (coverBitmap != null) {
            Image(
              bitmap = coverBitmap,
              contentDescription = "غلاف الملف الشخصي",
              modifier = Modifier.fillMaxSize(),
              contentScale = ContentScale.Crop,
            )
          } else {
            Image(
              painter = painterResource(id = R.drawable.img_profile_banner_1797564141732),
              contentDescription = "غلاف الملف الشخصي",
              modifier = Modifier.fillMaxSize(),
              contentScale = ContentScale.Crop,
            )
          }
          Box(
            modifier =
              Modifier.fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    listOf(Color.Transparent, NabdBackground.copy(alpha = 0.85f))
                  )
                )
          )
          Surface(
            onClick = {
              coverPicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
              )
            },
            shape = CircleShape,
            color = NabdSurface.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, NabdOutlineSubtle),
            modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Outlined.CameraAlt,
                contentDescription = "تغيير الغلاف",
                tint = NabdSkyPrimary,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text("الغلاف", style = MaterialTheme.typography.labelSmall, color = NabdTextPrimary)
            }
          }
        }

        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
          ) {
            Box(
              modifier = Modifier.offset(y = (-34).dp),
              contentAlignment = Alignment.BottomEnd,
            ) {
              Box(
                modifier =
                  Modifier.clip(CircleShape)
                    .background(NabdBackground)
                    .padding(4.dp)
                    .clickable {
                      avatarPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                      )
                    }
              ) {
                if (avatarBitmap != null) {
                  Image(
                    bitmap = avatarBitmap,
                    contentDescription = "الصورة الشخصية",
                    modifier = Modifier.size(76.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop,
                  )
                } else {
                  NabdAvatar(name = profile.displayName, seed = 6, size = 76.dp)
                }
              }
              Surface(
                onClick = {
                  avatarPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                  )
                },
                shape = CircleShape,
                color = NabdSkyPrimary,
                modifier = Modifier.size(28.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Outlined.CameraAlt,
                    contentDescription = "تغيير الصورة الشخصية",
                    tint = Color(0xFF061624),
                    modifier = Modifier.size(15.dp),
                  )
                }
              }
            }

            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(bottom = 8.dp),
            ) {
              OutlinedButton(
                onClick = { showEditDialog = true },
                shape = CircleShape,
                border = BorderStroke(1.dp, NabdOutline),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = NabdTextPrimary),
                modifier = Modifier.testTag("edit_profile_button"),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Edit,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("تعديل الملف", style = MaterialTheme.typography.labelLarge)
              }

              OutlinedButton(
                onClick = { showSettingsDialog = true },
                shape = CircleShape,
                border = BorderStroke(1.dp, NabdOutline),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = NabdSkyPrimary),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                modifier = Modifier.testTag("profile_settings_button"),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Settings,
                  contentDescription = "الإعدادات",
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.offset(y = (-18).dp),
          ) {
            Text(
              text = profile.displayName,
              style = MaterialTheme.typography.headlineSmall,
              color = NabdTextPrimary,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
              imageVector = Icons.Rounded.Verified,
              contentDescription = "حساب موثق",
              tint = NabdSkyPrimary,
              modifier = Modifier.size(18.dp),
            )
          }
          Text(
            text = profile.handle,
            style = MaterialTheme.typography.bodyMedium,
            color = NabdTextMuted,
            modifier = Modifier.offset(y = (-16).dp),
          )

          Text(
            text = profile.bio,
            style = MaterialTheme.typography.bodyLarge,
            color = NabdTextPrimary,
            modifier = Modifier.offset(y = (-6).dp),
          )

          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.LocationOn,
              contentDescription = null,
              tint = NabdTextSecondary,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = profile.location,
              style = MaterialTheme.typography.bodySmall,
              color = NabdTextSecondary,
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
              text = "${profile.followingCount} متابَعاً",
              style = MaterialTheme.typography.labelLarge,
              color = NabdTextPrimary,
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
              text = "${profile.followersCount} متابِعاً",
              style = MaterialTheme.typography.labelLarge,
              color = NabdTextPrimary,
            )
          }
        }

        TabRow(
          selectedTabIndex = selectedSubTab,
          containerColor = NabdBackground,
          contentColor = NabdSkyPrimary,
          indicator = { tabPositions ->
            TabRowDefaults.SecondaryIndicator(
              modifier = Modifier.tabIndicatorOffset(tabPositions[selectedSubTab]),
              color = NabdSkyPrimary,
            )
          },
          divider = { HorizontalDivider(color = NabdOutlineSubtle) },
        ) {
          listOf("ملاحظاتي", "الإعجابات", "المحفوظات").forEachIndexed { index, title ->
            Tab(
              selected = selectedSubTab == index,
              onClick = { selectedSubTab = index },
              text = {
                Text(
                  text = title,
                  style = MaterialTheme.typography.titleSmall,
                  color = if (selectedSubTab == index) NabdSkyPrimary else NabdTextSecondary,
                )
              },
            )
          }
        }
      }
    }

    if (displayedPosts.isEmpty()) {
      item(key = "profile_empty") {
        NabdEmptyState(
          icon = Icons.Rounded.AutoAwesome,
          title = "لا توجد ملاحظات في هذا القسم بعد",
          subtitle = "ابدأ بإضافة ملاحظة جديدة أو تفاعل مع العناصر لتظهر هنا.",
        )
      }
    } else {
      items(items = displayedPosts, key = { it.post.id }) { item ->
        PostCard(
          item = item,
          isCommentsExpanded = uiState.expandedCommentPostIds.contains(item.post.id),
          onLikeClick = { onLikeClick(item.post) },
          onRepostClick = { onRepostClick(item.post) },
          onBookmarkClick = { onBookmarkClick(item.post) },
          onShareClick = { onShareClick(item.post) },
          onToggleComments = { onToggleComments(item.post.id) },
          onAddComment = { commentText -> onAddComment(item.post.id, commentText) },
          onHashtagClick = onHashtagClick,
          onDeleteClick = if (item.post.isUserPost) ({ onDeletePost(item.post.id) }) else null,
        )
      }
    }
  }

  if (showEditDialog) {
    EditProfileDialog(
      profile = profile,
      onDismiss = { showEditDialog = false },
      onSave = { name, bio, loc ->
        onUpdateProfile(name, bio, loc)
        showEditDialog = false
      },
    )
  }

  if (showSettingsDialog) {
    ProfileSettingsDialog(
      context = context,
      onDismiss = { showSettingsDialog = false },
      onResetMedia = {
        customMediaFile(context, "avatar_custom.jpg").delete()
        customMediaFile(context, "cover_custom.jpg").delete()
        mediaVersion += 1
      },
    )
  }
}

@Composable
private fun ProfileSettingsDialog(
  context: Context,
  onDismiss: () -> Unit,
  onResetMedia: () -> Unit,
) {
  val prefs = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }
  var notificationsEnabled by rememberSaveable {
    mutableStateOf(prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, true))
  }
  var compactFeed by rememberSaveable {
    mutableStateOf(prefs.getBoolean(KEY_COMPACT_FEED, false))
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = NabdSurface,
    titleContentColor = NabdTextPrimary,
    textContentColor = NabdTextPrimary,
    title = { Text("الإعدادات", style = MaterialTheme.typography.titleLarge) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("تفعيل الإشعارات", style = MaterialTheme.typography.bodyMedium)
          Switch(
            checked = notificationsEnabled,
            onCheckedChange = {
              notificationsEnabled = it
              prefs.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, it).apply()
            },
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("عرض مضغوط", style = MaterialTheme.typography.bodyMedium)
          Switch(
            checked = compactFeed,
            onCheckedChange = {
              compactFeed = it
              prefs.edit().putBoolean(KEY_COMPACT_FEED, it).apply()
            },
          )
        }
        HorizontalDivider(color = NabdOutlineSubtle)
        OutlinedButton(
          onClick = {
            onResetMedia()
            onDismiss()
          },
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("إرجاع الصورة والغلاف الافتراضيين", color = NabdLikeRose)
        }
      }
    },
    confirmButton = {
      Button(onClick = onDismiss) { Text("تم") }
    },
  )
}

@Composable
private fun EditProfileDialog(
  profile: UserProfileEntity,
  onDismiss: () -> Unit,
  onSave: (String, String, String) -> Unit,
) {
  var name by rememberSaveable { mutableStateOf(profile.displayName) }
  var bio by rememberSaveable { mutableStateOf(profile.bio) }
  var location by rememberSaveable { mutableStateOf(profile.location) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = NabdSurface,
    titleContentColor = NabdTextPrimary,
    textContentColor = NabdTextPrimary,
    title = { Text("تعديل الملف الشخصي", style = MaterialTheme.typography.titleLarge) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("الاسم") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
        )
        OutlinedTextField(
          value = bio,
          onValueChange = { bio = it },
          label = { Text("النبذة التعريفية") },
          minLines = 2,
          maxLines = 4,
          modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
        )
        OutlinedTextField(
          value = location,
          onValueChange = { location = it },
          label = { Text("المدينة") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
        )
      }
    },
    confirmButton = {
      Button(onClick = { onSave(name, bio, location) }) { Text("حفظ") }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("إلغاء") }
    },
  )
}
