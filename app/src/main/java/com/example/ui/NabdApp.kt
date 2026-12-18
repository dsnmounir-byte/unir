package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.PostEntity
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeFeedScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TrendingTopicsCard
import com.example.ui.theme.NabdBackground
import com.example.ui.theme.NabdOutlineSubtle
import com.example.ui.theme.NabdSkyContainer
import com.example.ui.theme.NabdSkyPrimary
import com.example.ui.theme.NabdSurface
import com.example.ui.theme.NabdTextSecondary

private data class NavItemSpec(
  val tab: NabdTab,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val NavItems =
  listOf(
    NavItemSpec(NabdTab.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavItemSpec(NabdTab.EXPLORE, R.string.nav_explore, Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_explore"),
    NavItemSpec(
      NabdTab.NOTIFICATIONS,
      R.string.nav_notifications,
      Icons.Rounded.Notifications,
      Icons.Outlined.Notifications,
      "nav_notifications",
    ),
    NavItemSpec(
      NabdTab.BOOKMARKS,
      R.string.nav_bookmarks,
      Icons.Rounded.Bookmark,
      Icons.Outlined.BookmarkBorder,
      "nav_bookmarks",
    ),
    NavItemSpec(NabdTab.PROFILE, R.string.nav_profile, Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile"),
  )

@Composable
fun NabdApp(viewModel: NabdViewModel = viewModel()) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val clipboardManager = LocalClipboardManager.current
  val copiedLinkMsg = stringResource(R.string.copied_link_msg)

  LaunchedEffect(Unit) {
    viewModel.events.collect { msg -> snackbarHostState.showSnackbar(msg) }
  }

  val onSharePost: (PostEntity) -> Unit = { post ->
    val shareLink = "https://nabd.app/post/${post.id} — ${post.authorName}: ${post.content.take(70)}"
    clipboardManager.setText(AnnotatedString(shareLink))
    viewModel.emitMessage(copiedLinkMsg)
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize().background(NabdBackground)) {
    val isExpandedWidth = maxWidth >= 680.dp
    val showSupportingTrendingPane = maxWidth >= 920.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = NabdBackground,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!isExpandedWidth) {
          NavigationBar(
            containerColor = NabdSurface,
            contentColor = NabdSkyPrimary,
            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
          ) {
            NavItems.forEach { item ->
              val selected = uiState.selectedTab == item.tab
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.selectTab(item.tab) },
                modifier = Modifier.testTag(item.testTag),
                icon = {
                  NavItemIcon(
                    item = item,
                    selected = selected,
                    unreadNotifications = uiState.unreadNotificationsCount,
                  )
                },
                label = {
                  Text(
                    text = stringResource(item.labelRes),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                  )
                },
                colors =
                  NavigationBarItemDefaults.colors(
                    selectedIconColor = NabdSkyPrimary,
                    selectedTextColor = NabdSkyPrimary,
                    indicatorColor = NabdSkyContainer,
                    unselectedIconColor = NabdTextSecondary,
                    unselectedTextColor = NabdTextSecondary,
                  ),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
        verticalAlignment = Alignment.Top,
      ) {
        if (isExpandedWidth) {
          NavigationRail(
            containerColor = NabdSurface,
            contentColor = NabdSkyPrimary,
            modifier = Modifier.fillMaxHeight(),
          ) {
            Spacer(modifier = Modifier.weight(0.1f))
            NavItems.forEach { item ->
              val selected = uiState.selectedTab == item.tab
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectTab(item.tab) },
                modifier = Modifier.testTag(item.testTag),
                icon = {
                  NavItemIcon(
                    item = item,
                    selected = selected,
                    unreadNotifications = uiState.unreadNotificationsCount,
                  )
                },
                label = {
                  Text(
                    text = stringResource(item.labelRes),
                    style = MaterialTheme.typography.labelSmall,
                  )
                },
                colors =
                  NavigationRailItemDefaults.colors(
                    selectedIconColor = NabdSkyPrimary,
                    selectedTextColor = NabdSkyPrimary,
                    indicatorColor = NabdSkyContainer,
                    unselectedIconColor = NabdTextSecondary,
                    unselectedTextColor = NabdTextSecondary,
                  ),
              )
            }
            Spacer(modifier = Modifier.weight(1f))
          }
          VerticalDivider(color = NabdOutlineSubtle)
        }

        Box(
          modifier = Modifier.weight(1f).fillMaxHeight(),
          contentAlignment = Alignment.TopCenter,
        ) {
          Box(modifier = Modifier.fillMaxSize().widthIn(max = 640.dp)) {
            when (uiState.selectedTab) {
              NabdTab.HOME ->
                HomeFeedScreen(
                  uiState = uiState,
                  showInlineTrendingStrip = !showSupportingTrendingPane,
                  onPublishPost = viewModel::createPost,
                  onLikeClick = viewModel::toggleLike,
                  onRepostClick = viewModel::toggleRepost,
                  onBookmarkClick = viewModel::toggleBookmark,
                  onShareClick = onSharePost,
                  onToggleComments = viewModel::toggleCommentsSection,
                  onAddComment = viewModel::addComment,
                  onHashtagClick = viewModel::openHashtagInExplore,
                  onDeletePost = viewModel::deletePost,
                  onOpenSearch = { viewModel.selectTab(NabdTab.EXPLORE) },
                )

              NabdTab.EXPLORE ->
                ExploreScreen(
                  uiState = uiState,
                  onSearchQueryChange = viewModel::updateSearchQuery,
                  onSelectHashtag = viewModel::selectHashtagFilter,
                  onLikeClick = viewModel::toggleLike,
                  onRepostClick = viewModel::toggleRepost,
                  onBookmarkClick = viewModel::toggleBookmark,
                  onShareClick = onSharePost,
                  onToggleComments = viewModel::toggleCommentsSection,
                  onAddComment = viewModel::addComment,
                  onDeletePost = viewModel::deletePost,
                  onBackToHome = { viewModel.selectTab(NabdTab.HOME) },
                )

              NabdTab.NOTIFICATIONS ->
                NotificationsScreen(
                  notifications = uiState.notifications,
                  onBackToHome = { viewModel.selectTab(NabdTab.HOME) },
                )

              NabdTab.BOOKMARKS ->
                BookmarksScreen(
                  uiState = uiState,
                  onLikeClick = viewModel::toggleLike,
                  onRepostClick = viewModel::toggleRepost,
                  onBookmarkClick = viewModel::toggleBookmark,
                  onShareClick = onSharePost,
                  onToggleComments = viewModel::toggleCommentsSection,
                  onAddComment = viewModel::addComment,
                  onHashtagClick = viewModel::openHashtagInExplore,
                  onDeletePost = viewModel::deletePost,
                  onBackToHome = { viewModel.selectTab(NabdTab.HOME) },
                )

              NabdTab.PROFILE ->
                ProfileScreen(
                  uiState = uiState,
                  onUpdateProfile = viewModel::updateProfile,
                  onLikeClick = viewModel::toggleLike,
                  onRepostClick = viewModel::toggleRepost,
                  onBookmarkClick = viewModel::toggleBookmark,
                  onShareClick = onSharePost,
                  onToggleComments = viewModel::toggleCommentsSection,
                  onAddComment = viewModel::addComment,
                  onHashtagClick = viewModel::openHashtagInExplore,
                  onDeletePost = viewModel::deletePost,
                  onBackToHome = { viewModel.selectTab(NabdTab.HOME) },
                )
            }
          }
        }

        if (showSupportingTrendingPane && uiState.selectedTab != NabdTab.EXPLORE) {
          VerticalDivider(color = NabdOutlineSubtle)
          Box(modifier = Modifier.width(300.dp).fillMaxHeight().padding(16.dp)) {
            TrendingTopicsCard(
              topics = uiState.trendingTopics,
              selectedTag = uiState.selectedHashtag,
              onTopicClick = viewModel::openHashtagInExplore,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun NavItemIcon(
  item: NavItemSpec,
  selected: Boolean,
  unreadNotifications: Int,
) {
  val iconVector = if (selected) item.selectedIcon else item.unselectedIcon
  val label = stringResource(item.labelRes)
  if (item.tab == NabdTab.NOTIFICATIONS && unreadNotifications > 0) {
    BadgedBox(badge = { Badge { Text(unreadNotifications.toString()) } }) {
      Icon(imageVector = iconVector, contentDescription = label)
    }
  } else {
    Icon(imageVector = iconVector, contentDescription = label)
  }
}
