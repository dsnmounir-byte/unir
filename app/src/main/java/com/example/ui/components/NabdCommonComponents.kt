package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AvatarColors
import com.example.ui.theme.NabdSkyPrimary
import com.example.ui.theme.NabdSurfaceVariant
import com.example.ui.theme.NabdTextPrimary
import com.example.ui.theme.NabdTextSecondary
import kotlin.math.abs

@Composable
fun NabdAvatar(
  name: String,
  seed: Int,
  size: Dp = 44.dp,
  modifier: Modifier = Modifier,
) {
  val baseColor = AvatarColors[abs(seed) % AvatarColors.size]
  val initial = name.trim().firstOrNull()?.toString() ?: "U"
  Box(
    modifier =
      modifier
        .size(size)
        .clip(CircleShape)
        .background(
          Brush.linearGradient(
            colors = listOf(baseColor.copy(alpha = 0.9f), baseColor.copy(alpha = 0.45f))
          )
        )
        .border(1.5.dp, baseColor.copy(alpha = 0.55f), CircleShape),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = initial,
      color = Color.White,
      style = MaterialTheme.typography.titleMedium.copy(
        fontWeight = FontWeight.Bold,
        fontSize = (size.value * 0.42f).sp,
      ),
    )
  }
}

@Composable
fun HashtagRichText(
  text: String,
  onHashtagClick: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val regex = Regex("#[\\p{L}\\p{N}_]+")
  val annotated =
    buildAnnotatedString {
      var lastIndex = 0
      regex.findAll(text).forEach { match ->
        if (match.range.first > lastIndex) {
          append(text.substring(lastIndex, match.range.first))
        }
        val tag = match.value
        withLink(
          LinkAnnotation.Clickable(
            tag = tag,
            styles =
              TextLinkStyles(
                style = SpanStyle(color = NabdSkyPrimary, fontWeight = FontWeight.SemiBold)
              ),
            linkInteractionListener = { onHashtagClick(tag) },
          )
        ) {
          append(tag)
        }
        lastIndex = match.range.last + 1
      }
      if (lastIndex < text.length) {
        append(text.substring(lastIndex))
      }
    }

  Text(
    text = annotated,
    style = MaterialTheme.typography.bodyLarge,
    color = NabdTextPrimary,
    modifier = modifier,
  )
}

@Composable
fun NabdEmptyState(
  icon: ImageVector,
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 48.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(
      modifier =
        Modifier.size(72.dp).clip(CircleShape).background(NabdSurfaceVariant),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = NabdSkyPrimary,
        modifier = Modifier.size(34.dp),
      )
    }
    Spacer(modifier = Modifier.height(16.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      color = NabdTextPrimary,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodyMedium,
      color = NabdTextSecondary,
      textAlign = TextAlign.Center,
    )
  }
}

fun formatRelativeArabicTime(createdAtMillis: Long): String {
  val diff = (System.currentTimeMillis() - createdAtMillis).coerceAtLeast(0L)
  val minutes = diff / 60_000L
  val hours = diff / 3_600_000L
  val days = diff / 86_400_000L
  return when {
    minutes < 1 -> "الآن"
    minutes < 60 -> "منذ $minutes د"
    hours < 24 -> "منذ $hours س"
    days < 7 -> "منذ $days ي"
    else -> "منذ ${days / 7} أسبوع"
  }
}
