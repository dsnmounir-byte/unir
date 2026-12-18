package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.NabdDatabase
import com.example.data.NabdRepository
import com.example.data.NotificationEntity
import com.example.data.PostEntity
import com.example.data.PostWithComments
import com.example.data.UserProfileEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class NabdTab {
  HOME,
  EXPLORE,
  NOTIFICATIONS,
  BOOKMARKS,
  PROFILE,
}

data class TrendingTopic(
  val tag: String,
  val postCount: Int,
  val engagementScore: Int,
  val categoryLabel: String,
)

data class NabdUiState(
  val selectedTab: NabdTab = NabdTab.HOME,
  val searchQuery: String = "",
  val selectedHashtag: String? = null,
  val posts: List<PostWithComments> = emptyList(),
  val bookmarkedPosts: List<PostWithComments> = emptyList(),
  val notifications: List<NotificationEntity> = emptyList(),
  val unreadNotificationsCount: Int = 0,
  val trendingTopics: List<TrendingTopic> = emptyList(),
  val userProfile: UserProfileEntity =
    UserProfileEntity(
      displayName = "معتز الشمري",
      handle = "@moataz_sh",
      bio = "مصمم ومطور تطبيقات • أكتب عن التقنية العربية وتجربة المستخدم والقهوة المختصة ☕️✨",
      location = "الرياض",
      followersCount = 1284,
      followingCount = 342,
    ),
  val expandedCommentPostIds: Set<Long> = emptySet(),
  val isLoaded: Boolean = false,
)

class NabdViewModel(application: Application) : AndroidViewModel(application) {
  private val repository: NabdRepository =
    NabdRepository(NabdDatabase.getInstance(application).nabdDao())

  private val selectedTabFlow = MutableStateFlow(NabdTab.HOME)
  private val searchQueryFlow = MutableStateFlow("")
  private val selectedHashtagFlow = MutableStateFlow<String?>(null)
  private val expandedCommentIdsFlow = MutableStateFlow<Set<Long>>(emptySet())

  private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
  val events: SharedFlow<String> = _events.asSharedFlow()

  private val hashtagRegex = Regex("#[\\p{L}\\p{N}_]+")

  init {
    viewModelScope.launch { repository.ensureSeeded() }
  }

  private val navigationFilterFlow =
    combine(selectedTabFlow, searchQueryFlow, selectedHashtagFlow, expandedCommentIdsFlow) {
      tab,
      query,
      hashtag,
      expanded ->
      NavigationFilterState(tab, query, hashtag, expanded)
    }

  val uiState: StateFlow<NabdUiState> =
    combine(
        navigationFilterFlow,
        repository.allPosts,
        repository.bookmarkedPosts,
        repository.notifications,
        repository.userProfile,
      ) { nav, posts, bookmarks, notifications, profile ->
        val trending = computeTrending(posts)
        val unreadCount = notifications.count { !it.isRead }
        NabdUiState(
          selectedTab = nav.tab,
          searchQuery = nav.query,
          selectedHashtag = nav.hashtag,
          posts = posts,
          bookmarkedPosts = bookmarks,
          notifications = notifications,
          unreadNotificationsCount = unreadCount,
          trendingTopics = trending,
          userProfile = profile ?: NabdUiState().userProfile,
          expandedCommentPostIds = nav.expandedIds,
          isLoaded = true,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NabdUiState(),
      )

  fun selectTab(tab: NabdTab) {
    selectedTabFlow.value = tab
    if (tab == NabdTab.NOTIFICATIONS) {
      viewModelScope.launch { repository.markNotificationsRead() }
    }
  }

  fun updateSearchQuery(query: String) {
    searchQueryFlow.value = query
  }

  fun selectHashtagFilter(tag: String?) {
    selectedHashtagFlow.value = tag
    if (tag != null && selectedTabFlow.value != NabdTab.HOME && selectedTabFlow.value != NabdTab.EXPLORE) {
      selectedTabFlow.value = NabdTab.EXPLORE
    }
  }

  fun openHashtagInExplore(tag: String) {
    selectedHashtagFlow.value = tag
    searchQueryFlow.value = ""
    selectedTabFlow.value = NabdTab.EXPLORE
  }

  fun toggleCommentsSection(postId: Long) {
    val current = expandedCommentIdsFlow.value
    expandedCommentIdsFlow.value =
      if (current.contains(postId)) current - postId else current + postId
  }

  fun createPost(content: String, hashtag: String, imageUrl: String?) {
    val trimmed = content.trim()
    if (trimmed.isEmpty()) return
    val currentProfile = uiState.value.userProfile
    viewModelScope.launch {
      repository.createPost(currentProfile, trimmed, hashtag, imageUrl)
      _events.tryEmit("تم نشر نبضتك بنجاح ✨")
    }
  }

  fun toggleLike(post: PostEntity) {
    viewModelScope.launch { repository.toggleLike(post) }
  }

  fun toggleRepost(post: PostEntity) {
    val willRepost = !post.isReposted
    viewModelScope.launch {
      repository.toggleRepost(post)
      if (willRepost) {
        _events.tryEmit("تمت إعادة النشر في صفحتك")
      }
    }
  }

  fun toggleBookmark(post: PostEntity) {
    val willBookmark = !post.isBookmarked
    viewModelScope.launch {
      repository.toggleBookmark(post)
      _events.tryEmit(if (willBookmark) "تم الحفظ في المحفوظات" else "تمت الإزالة من المحفوظات")
    }
  }

  fun addComment(postId: Long, content: String) {
    val trimmed = content.trim()
    if (trimmed.isEmpty()) return
    val currentProfile = uiState.value.userProfile
    viewModelScope.launch {
      repository.addComment(postId, currentProfile, trimmed)
      if (!expandedCommentIdsFlow.value.contains(postId)) {
        expandedCommentIdsFlow.value = expandedCommentIdsFlow.value + postId
      }
      _events.tryEmit("تمت إضافة ردك")
    }
  }

  fun deletePost(postId: Long) {
    viewModelScope.launch {
      repository.deletePost(postId)
      _events.tryEmit("تم حذف المنشور")
    }
  }

  fun updateProfile(displayName: String, bio: String, location: String) {
    viewModelScope.launch {
      repository.updateProfile(displayName, bio, location)
      _events.tryEmit("تم تحديث ملفك الشخصي")
    }
  }

  fun emitMessage(msg: String) {
    _events.tryEmit(msg)
  }

  private fun computeTrending(posts: List<PostWithComments>): List<TrendingTopic> {
    val tagStats = mutableMapOf<String, Pair<Int, Int>>() // tag -> (count, engagement)
    posts.forEach { item ->
      val p = item.post
      val tagsInContent = hashtagRegex.findAll(p.content).map { it.value }.toSet()
      val allTags =
        buildSet {
          addAll(tagsInContent)
          if (p.hashtag.isNotBlank()) add(p.hashtag.trim())
        }
      val engagement = p.likesCount + p.repostsCount * 2 + item.comments.size * 3 + 10
      allTags.forEach { tag ->
        val prev = tagStats[tag] ?: (0 to 0)
        tagStats[tag] = (prev.first + 1) to (prev.second + engagement)
      }
    }
    return tagStats.entries
      .sortedByDescending { it.value.second }
      .take(8)
      .map { (tag, stats) ->
        TrendingTopic(
          tag = tag,
          postCount = stats.first,
          engagementScore = stats.second,
          categoryLabel = categoryForTag(tag),
        )
      }
  }

  private fun categoryForTag(tag: String): String =
    when {
      tag.contains("تقنية") || tag.contains("برمجة") || tag.contains("الذكاء") -> "تكنولوجيا وبرمجة"
      tag.contains("تصميم") || tag.contains("تجربة") -> "تصميم وإبداع"
      tag.contains("قهوة") || tag.contains("إنتاجية") -> "نمط حياة"
      tag.contains("ثقافة") -> "فكر وثقافة"
      else -> "رائج الآن"
    }

  private data class NavigationFilterState(
    val tab: NabdTab,
    val query: String,
    val hashtag: String?,
    val expandedIds: Set<Long>,
  )
}
