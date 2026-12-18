package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.UserProfileEntity
import com.example.ui.theme.NabdBookmarkAmber
import com.example.ui.theme.NabdErrorRed
import com.example.ui.theme.NabdIndigoSecondary
import com.example.ui.theme.NabdOutline
import com.example.ui.theme.NabdOutlineSubtle
import com.example.ui.theme.NabdSkyContainer
import com.example.ui.theme.NabdSkyPrimary
import com.example.ui.theme.NabdSurface
import com.example.ui.theme.NabdSurfaceVariant
import com.example.ui.theme.NabdTextMuted
import com.example.ui.theme.NabdTextPrimary
import com.example.ui.theme.NabdTextSecondary

private val QuickHashtags =
  listOf("#تقنية", "#تصميم", "#برمجة", "#قهوة", "#ثقافة", "#إنتاجية", "#الذكاء_الاصطناعي")

private const val MAX_POST_CHARS = 280

@Composable
fun PostComposerCard(
  userProfile: UserProfileEntity,
  onPublish: (content: String, hashtag: String, imageUrl: String?) -> Unit,
  modifier: Modifier = Modifier,
) {
  var postText by rememberSaveable { mutableStateOf("") }
  var selectedHashtag by rememberSaveable { mutableStateOf("") }
  var showImageUrlInput by rememberSaveable { mutableStateOf(false) }
  var imageUrl by rememberSaveable { mutableStateOf("") }

  val remaining = MAX_POST_CHARS - postText.length
  val isOverLimit = remaining < 0
  val canPublish = postText.trim().isNotEmpty() && !isOverLimit
  val progress = (postText.length.toFloat() / MAX_POST_CHARS).coerceIn(0f, 1f)

  val counterColor =
    when {
      remaining < 0 -> NabdErrorRed
      remaining <= 35 -> NabdBookmarkAmber
      else -> NabdSkyPrimary
    }

  Surface(
    modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
    shape = RoundedCornerShape(20.dp),
    color = NabdSurface,
    tonalElevation = 2.dp,
    border = androidx.compose.foundation.BorderStroke(1.dp, NabdOutline),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
      ) {
        NabdAvatar(name = userProfile.displayName, seed = 6, size = 44.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          OutlinedTextField(
            value = postText,
            onValueChange = { postText = it },
            placeholder = {
              Text(
                text = stringResource(R.string.composer_placeholder),
                style = MaterialTheme.typography.bodyLarge,
                color = NabdTextMuted,
              )
            },
            modifier = Modifier.fillMaxWidth().testTag("composer_input"),
            minLines = 2,
            maxLines = 5,
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedTextColor = NabdTextPrimary,
                unfocusedTextColor = NabdTextPrimary,
                cursorColor = NabdSkyPrimary,
              ),
            textStyle = MaterialTheme.typography.bodyLarge,
          )
        }
      }

      AnimatedVisibility(visible = showImageUrlInput) {
        Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
          OutlinedTextField(
            value = imageUrl,
            onValueChange = { imageUrl = it },
            singleLine = true,
            label = { Text(stringResource(R.string.composer_image_url_hint)) },
            trailingIcon = {
              IconButton(
                onClick = {
                  imageUrl = ""
                  showImageUrlInput = false
                }
              ) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = "إغلاق حقل الصورة",
                  tint = NabdTextSecondary,
                )
              }
            },
            modifier = Modifier.fillMaxWidth().testTag("composer_image_url_input"),
            shape = RoundedCornerShape(14.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NabdSkyPrimary,
                unfocusedBorderColor = NabdOutline,
                focusedContainerColor = NabdSurfaceVariant,
                unfocusedContainerColor = NabdSurfaceVariant,
                focusedTextColor = NabdTextPrimary,
                unfocusedTextColor = NabdTextPrimary,
                focusedLabelColor = NabdSkyPrimary,
                unfocusedLabelColor = NabdTextSecondary,
              ),
          )
          if (imageUrl.trim().startsWith("http")) {
            Spacer(modifier = Modifier.height(10.dp))
            AsyncImage(
              model = imageUrl.trim(),
              contentDescription = "معاينة الصورة المرفقة",
              modifier =
                Modifier.fillMaxWidth()
                  .height(150.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .border(1.dp, NabdOutline, RoundedCornerShape(14.dp)),
              contentScale = ContentScale.Crop,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Quick Hashtag Picker Row
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Rounded.Tag,
          contentDescription = "اختر تصنيفاً",
          tint = NabdTextSecondary,
          modifier = Modifier.size(18.dp),
        )
        QuickHashtags.forEach { tag ->
          val isSelected = selectedHashtag == tag
          Box(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(20.dp))
                .background(if (isSelected) NabdSkyContainer else NabdSurfaceVariant)
                .border(
                  width = 1.dp,
                  color = if (isSelected) NabdSkyPrimary else NabdOutlineSubtle,
                  shape = RoundedCornerShape(20.dp),
                )
                .clickable { selectedHashtag = if (isSelected) "" else tag }
                .padding(horizontal = 12.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = tag,
              style = MaterialTheme.typography.labelMedium,
              color = if (isSelected) NabdSkyPrimary else NabdTextSecondary,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
      HorizontalDivider(color = NabdOutlineSubtle, thickness = 1.dp)
      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = { showImageUrlInput = !showImageUrlInput },
            modifier = Modifier.testTag("toggle_image_url_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Image,
              contentDescription = "إرفاق رابط صورة",
              tint = if (showImageUrlInput) NabdSkyPrimary else NabdTextSecondary,
            )
          }

          Spacer(modifier = Modifier.width(6.dp))

          // Character counter indicator
          Box(contentAlignment = Alignment.Center, modifier = Modifier.size(34.dp)) {
            CircularProgressIndicator(
              progress = { progress },
              modifier = Modifier.size(28.dp),
              color = counterColor,
              trackColor = NabdOutlineSubtle,
              strokeWidth = 2.5.dp,
            )
            if (remaining <= 60) {
              Text(
                text = remaining.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = counterColor,
                fontWeight = FontWeight.Bold,
              )
            }
          }
          if (remaining > 60) {
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "$remaining حرف",
              style = MaterialTheme.typography.labelSmall,
              color = NabdTextMuted,
            )
          }
        }

        Button(
          onClick = {
            onPublish(postText, selectedHashtag, imageUrl.takeIf { showImageUrlInput })
            postText = ""
            selectedHashtag = ""
            imageUrl = ""
            showImageUrlInput = false
          },
          enabled = canPublish,
          shape = CircleShape,
          contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = Color.Transparent,
              disabledContainerColor = NabdSurfaceVariant,
              contentColor = Color.White,
              disabledContentColor = NabdTextMuted,
            ),
          modifier =
            Modifier.background(
                brush =
                  if (canPublish) {
                    Brush.horizontalGradient(listOf(NabdSkyPrimary, NabdIndigoSecondary))
                  } else {
                    Brush.horizontalGradient(listOf(NabdSurfaceVariant, NabdSurfaceVariant))
                  },
                shape = CircleShape,
              )
              .testTag("publish_post_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Send,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.composer_publish),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}
