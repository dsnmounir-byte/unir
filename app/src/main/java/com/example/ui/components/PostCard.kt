package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.CommentEntity
import com.example.data.PostEntity
import com.example.data.PostWithComments
import com.example.ui.theme.NabdBookmarkAmber
import com.example.ui.theme.NabdLikeRose
import com.example.ui.theme.NabdOutline
import com.example.ui.theme.NabdOutlineSubtle
import com.example.ui.theme.NabdRepostEmerald
import com.example.ui.theme.NabdSkyPrimary
import com.example.ui.theme.NabdSurface
import com.example.ui.theme.NabdSurfaceVariant
import com.example.ui.theme.NabdTextMuted
import com.example.ui.theme.NabdTextPrimary
import com.example.ui.theme.NabdTextSecondary
import com.unir.notes.R
import kotlinx.coroutines.delay

@Composable
fun PostCard(
  item: PostWithComments,
  isCommentsExpanded: Boolean,
  onLikeClick: () -> Unit,
  onRepostClick: () -> Unit,
  onBookmarkClick: () -> Unit,
  onShareClick: () -> Unit,
  onToggleComments: () -> Unit,
  onAddComment: (String) -> Unit,
  onHashtagClick: (String) -> Unit,
  onDeleteClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val post: PostEntity = item.post
  val comments: List<CommentEntity> = item.comments

  // Heart bounce animation state
  var heartBurst by remember { mutableStateOf(false) }
  LaunchedEffect(post.isLiked) {
    if (post.isLiked) {
      heartBurst = true
      delay(180)
      heartBurst = false
    }
  }
  val heartScale by
    animateFloatAsState(
      targetValue = if (heartBurst) 1.38f else 1f,
      animationSpec =
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
      label = "heartScale",
    )

  val likeColor by
    animateColorAsState(
      targetValue = if (post.isLiked) NabdLikeRose else NabdTextSecondary,
      label = "likeColor",
    )
  val repostColor by
    animateColorAsState(
      targetValue = if (post.isReposted) NabdRepostEmerald else NabdTextSecondary,
      label = "repostColor",
    )
  val bookmarkColor by
    animateColorAsState(
      targetValue = if (post.isBookmarked) NabdBookmarkAmber else NabdTextSecondary,
      label = "bookmarkColor",
    )

  Surface(
    modifier =
      modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).testTag("post_card_${post.id}"),
    shape = RoundedCornerShape(20.dp),
    color = NabdSurface,
    tonalElevation = 1.dp,
    border = BorderStroke(1.dp, NabdOutlineSubtle),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      // Author Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        NabdAvatar(name = post.authorName, seed = post.authorAvatarSeed, size = 44.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = post.authorName,
              style = MaterialTheme.typography.titleSmall,
              color = NabdTextPrimary,
              fontWeight = FontWeight.Bold,
            )
            if (post.isVerified) {
              Spacer(modifier = Modifier.width(4.dp))
              Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = "حساب موثق",
                tint = NabdSkyPrimary,
                modifier = Modifier.size(16.dp),
              )
            }
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = post.authorHandle,
              style = MaterialTheme.typography.bodySmall,
              color = NabdTextMuted,
            )
            Text(
              text = " • ${formatRelativeArabicTime(post.createdAtMillis)}",
              style = MaterialTheme.typography.bodySmall,
              color = NabdTextMuted,
            )
          }
        }

        if (post.isUserPost && onDeleteClick != null) {
          IconButton(
            onClick = onDeleteClick,
            modifier = Modifier.testTag("delete_post_${post.id}"),
          ) {
            Icon(
              imageVector = Icons.Outlined.DeleteOutline,
              contentDescription = "حذف المنشور",
              tint = NabdTextMuted,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Post Body with Clickable Hashtags
      HashtagRichText(
        text = post.content,
        onHashtagClick = onHashtagClick,
        modifier = Modifier.fillMaxWidth(),
      )

      // Bundled or URL Image Media
      val bundledDrawableId =
        when (post.bundledImageKey) {
          "tech" -> R.drawable.img_post_tech_1797564141991
          "coffee" -> R.drawable.img_post_coffee_1797564141372
          else -> null
        }

      if (bundledDrawableId != null) {
        Spacer(modifier = Modifier.height(12.dp))
        Image(
          painter = painterResource(id = bundledDrawableId),
          contentDescription = "صورة مرفقة بالمنشور",
          modifier =
            Modifier.fillMaxWidth()
              .height(195.dp)
              .clip(RoundedCornerShape(16.dp))
              .border(1.dp, NabdOutline, RoundedCornerShape(16.dp)),
          contentScale = ContentScale.Crop,
        )
      } else if (!post.imageUrl.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(12.dp))
        AsyncImage(
          model = post.imageUrl,
          contentDescription = "صورة مرفقة بالمنشور",
          modifier =
            Modifier.fillMaxWidth()
              .height(195.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(NabdSurfaceVariant)
              .border(1.dp, NabdOutline, RoundedCornerShape(16.dp)),
          contentScale = ContentScale.Crop,
        )
      }

      Spacer(modifier = Modifier.height(12.dp))
      HorizontalDivider(color = NabdOutlineSubtle, thickness = 1.dp)

      // Action Row (All >= 48.dp touch targets)
      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        PostActionPill(
          icon = Icons.Outlined.ChatBubbleOutline,
          count = comments.size,
          tint = if (isCommentsExpanded) NabdSkyPrimary else NabdTextSecondary,
          contentDescription = "التعليقات والردود",
          onClick = onToggleComments,
          testTag = "comment_btn_${post.id}",
        )

        PostActionPill(
          icon = Icons.Rounded.Repeat,
          count = post.repostsCount,
          tint = repostColor,
          contentDescription = "إعادة النشر",
          onClick = onRepostClick,
          testTag = "repost_btn_${post.id}",
        )

        PostActionPill(
          icon = if (post.isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
          count = post.likesCount,
          tint = likeColor,
          iconScale = heartScale,
          contentDescription = "إعجاب",
          onClick = onLikeClick,
          testTag = "like_btn_${post.id}",
        )

        IconButton(
          onClick = onBookmarkClick,
          modifier = Modifier.testTag("bookmark_btn_${post.id}"),
        ) {
          Icon(
            imageVector =
              if (post.isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription = "حفظ في المفضلة",
            tint = bookmarkColor,
            modifier = Modifier.size(21.dp),
          )
        }

        IconButton(
          onClick = onShareClick,
          modifier = Modifier.testTag("share_btn_${post.id}"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Share,
            contentDescription = "مشاركة ونسخ الرابط",
            tint = NabdTextSecondary,
            modifier = Modifier.size(20.dp),
          )
        }
      }

      // Integrated Comments & Reply Section
      AnimatedVisibility(
        visible = isCommentsExpanded,
        enter = expandVertically(),
        exit = shrinkVertically(),
      ) {
        PostCommentsSection(
          postId = post.id,
          comments = comments,
          onAddComment = onAddComment,
        )
      }
    }
  }
}

@Composable
private fun PostActionPill(
  icon: ImageVector,
  count: Int,
  tint: Color,
  contentDescription: String,
  onClick: () -> Unit,
  testTag: String,
  iconScale: Float = 1f,
) {
  Row(
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(20.dp))
        .clickable(onClick = onClick)
        .padding(horizontal = 10.dp, vertical = 8.dp)
        .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = tint,
      modifier = Modifier.size(20.dp).scale(iconScale),
    )
    if (count > 0) {
      Spacer(modifier = Modifier.width(5.dp))
      Text(
        text = count.toString(),
        style = MaterialTheme.typography.labelMedium,
        color = tint,
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}

@Composable
private fun PostCommentsSection(
  postId: Long,
  comments: List<CommentEntity>,
  onAddComment: (String) -> Unit,
) {
  var replyText by rememberSaveable(postId) { mutableStateOf("") }

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .padding(top = 8.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(NabdSurfaceVariant)
        .border(1.dp, NabdOutlineSubtle, RoundedCornerShape(14.dp))
        .padding(12.dp)
  ) {
    Text(
      text = "${stringResource(R.string.comments_title)} (${comments.size})",
      style = MaterialTheme.typography.labelLarge,
      color = NabdTextSecondary,
    )

    if (comments.isEmpty()) {
      Text(
        text = "لا توجد ردود بعد. كن أول من يشارك رأيه!",
        style = MaterialTheme.typography.bodySmall,
        color = NabdTextMuted,
        modifier = Modifier.padding(vertical = 8.dp),
      )
    } else {
      Spacer(modifier = Modifier.height(8.dp))
      comments.forEach { comment ->
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
          verticalAlignment = Alignment.Top,
        ) {
          NabdAvatar(name = comment.authorName, seed = comment.authorAvatarSeed, size = 30.dp)
          Spacer(modifier = Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = comment.authorName,
                style = MaterialTheme.typography.labelLarge,
                color = NabdTextPrimary,
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = formatRelativeArabicTime(comment.createdAtMillis),
                style = MaterialTheme.typography.labelSmall,
                color = NabdTextMuted,
              )
            }
            Text(
              text = comment.content,
              style = MaterialTheme.typography.bodyMedium,
              color = NabdTextPrimary,
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      OutlinedTextField(
        value = replyText,
        onValueChange = { replyText = it },
        placeholder = {
          Text(
            text = stringResource(R.string.add_comment_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = NabdTextMuted,
          )
        },
        singleLine = true,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.weight(1f).testTag("comment_input_$postId"),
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
      Spacer(modifier = Modifier.width(6.dp))
      IconButton(
        onClick = {
          if (replyText.trim().isNotEmpty()) {
            onAddComment(replyText)
            replyText = ""
          }
        },
        enabled = replyText.trim().isNotEmpty(),
        modifier =
          Modifier.clip(CircleShape)
            .background(
              if (replyText.trim().isNotEmpty()) NabdSkyPrimary else NabdOutlineSubtle
            )
            .testTag("send_comment_btn_$postId"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Send,
          contentDescription = stringResource(R.string.send_reply),
          tint = if (replyText.trim().isNotEmpty()) Color(0xFF061624) else NabdTextMuted,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}
