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
import com.example.R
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
              modifier = Modifier
