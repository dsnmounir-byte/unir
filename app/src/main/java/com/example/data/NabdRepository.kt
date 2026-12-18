package com.example.data

import kotlinx.coroutines.flow.Flow

class NabdRepository(private val dao: NabdDao) {
  val allPosts: Flow<List<PostWithComments>> = dao.observeAllPosts()
  val bookmarkedPosts: Flow<List<PostWithComments>> = dao.observeBookmarkedPosts()
  val notifications: Flow<List<NotificationEntity>> = dao.observeNotifications()
  val userProfile: Flow<UserProfileEntity?> = dao.observeUserProfile()

  suspend fun ensureSeeded() {
    if (dao.getPostsCount() > 0) return

    val now = System.currentTimeMillis()
    val hour = 3_600_000L
    val minute = 60_000L

    dao.upsertProfile(
      UserProfileEntity(
        id = 1,
        displayName = "معتز الشمري",
        handle = "@moataz_sh",
        bio = "مصمم ومطور تطبيقات • أكتب عن التقنية العربية وتجربة المستخدم والقهوة المختصة ☕️✨",
        location = "الرياض",
        followersCount = 1284,
        followingCount = 342,
      )
    )

    val p1 =
      dao.insertPost(
        PostEntity(
          authorName = "سارة المنصور",
          authorHandle = "@sara_tech",
          authorAvatarSeed = 0,
          isVerified = true,
          content =
            "تصميم واجهات عربية حقيقية لا يعني مجرد عكس الاتجاه إلى اليمين؛ بل يبدأ من اختيار خط واضح ومريح للعين، وتوازن المساحات البيضاء، واحترام القراءة السريعة في الوضع الليلي. #تصميم #تجربة_المستخدم",
          hashtag = "#تصميم",
          bundledImageKey = "tech",
          createdAtMillis = now - 14 * minute,
          likesCount = 148,
          isLiked = false,
          repostsCount = 37,
          isReposted = false,
          isBookmarked = true,
        )
      )

    val p2 =
      dao.insertPost(
        PostEntity(
          authorName = "طارق العتيبي",
          authorHandle = "@tariq_dev",
          authorAvatarSeed = 1,
          isVerified = true,
          content =
            "أكبر نقلة في سرعة بناء التطبيقات الحديثة هي الاعتماد على مكونات واجهة تفاعلية مع حفظ فوري لحالة المستخدم. الكود النظيف يوفر ساعات من التصحيح لاحقاً! #برمجة #تقنية",
          hashtag = "#برمجة",
          createdAtMillis = now - 48 * minute,
          likesCount = 92,
          isLiked = true,
          repostsCount = 19,
          isReposted = false,
          isBookmarked = false,
        )
      )

    val p3 =
      dao.insertPost(
        PostEntity(
          authorName = "نورة القحطاني",
          authorHandle = "@noura_brew",
          authorAvatarSeed = 2,
          isVerified = false,
          content =
            "كوب قهوة مقطرة في بداية المساء مع قائمة مهام هادئة… أحياناً الإنجاز الحقيقي يبدأ بالهدوء والتركيز على فكرة واحدة فقط. ما مشروبكم المفضل وقت العمل؟ #قهوة #إنتاجية",
          hashtag = "#قهوة",
          bundledImageKey = "coffee",
          createdAtMillis = now - 2 * hour,
          likesCount = 215,
          isLiked = false,
          repostsCount = 24,
          isReposted = false,
          isBookmarked = true,
        )
      )

    val p4 =
      dao.insertPost(
        PostEntity(
          authorName = "فيصل الدوسري",
          authorHandle = "@faisal_ai",
          authorAvatarSeed = 3,
          isVerified = true,
          content =
            "المحتوى العربي التقني يشهد نمواً رائعاً هذا العام؛ كل يوم نرى مبادرات ومشاريع مفتوحة المصدر بأيدٍ عربية تنافس عالمياً. استمروا في المشاركة والتوثيق! #تقنية #الذكاء_الاصطناعي",
          hashtag = "#تقنية",
          createdAtMillis = now - 4 * hour,
          likesCount = 310,
          isLiked = false,
          repostsCount = 84,
          isReposted = true,
          isBookmarked = false,
        )
      )

    val p5 =
      dao.insertPost(
        PostEntity(
          authorName = "عمر السالم",
          authorHandle = "@omar_reads",
          authorAvatarSeed = 4,
          isVerified = false,
          content =
            "اقتباس اليوم: «البساطة هي أن تزيل كل ما لا يضيف معنى، وتُبقي على ما يلامس القارئ من النظرة الأولى». كتابة سطرين صادقين أقوى من صفحة مزدحمة. #ثقافة #إنتاجية",
          hashtag = "#ثقافة",
          createdAtMillis = now - 7 * hour,
          likesCount = 176,
          isLiked = false,
          repostsCount = 41,
          isReposted = false,
          isBookmarked = false,
        )
      )

    val p6 =
      dao.insertPost(
        PostEntity(
          authorName = "ليلى الحربي",
          authorHandle = "@layla_design",
          authorAvatarSeed = 5,
          isVerified = true,
          content =
            "هل تفضلون استخدام الألوان الداكنة العميقة (#0B1220) أم الأسود الصافي في تطبيقات القراءة والتواصل الليلية؟ شخصياً أجد الكحلي الداكن أريح للعين في القراءة الطويلة. #تصميم #تقنية",
          hashtag = "#تصميم",
          createdAtMillis = now - 11 * hour,
          likesCount = 134,
          isLiked = false,
          repostsCount = 15,
          isReposted = false,
          isBookmarked = false,
        )
      )

    dao.insertComment(
      CommentEntity(
        postId = p1,
        authorName = "ليلى الحربي",
        authorHandle = "@layla_design",
        authorAvatarSeed = 5,
        content = "كلام دقيق جداً! الخط العربي الواضح يصنع نصف جمال الواجهة.",
        createdAtMillis = now - 9 * minute,
      )
    )
    dao.insertComment(
      CommentEntity(
        postId = p1,
        authorName = "طارق العتيبي",
        authorHandle = "@tariq_dev",
        authorAvatarSeed = 1,
        content = "أتفق تماماً، خصوصاً التباين الهادئ في الوضع الليلي.",
        createdAtMillis = now - 5 * minute,
      )
    )
    dao.insertComment(
      CommentEntity(
        postId = p3,
        authorName = "عمر السالم",
        authorHandle = "@omar_reads",
        authorAvatarSeed = 4,
        content = "V60 بالبن الإثيوبي دائماً اختيار مثالي لوقت التركيز!",
        createdAtMillis = now - 90 * minute,
      )
    )
    dao.insertComment(
      CommentEntity(
        postId = p4,
        authorName = "سارة المنصور",
        authorHandle = "@sara_tech",
        authorAvatarSeed = 0,
        content = "بالفعل، التوثيق العربي عالي الجودة يفتح الباب لمزيد من المبدعين.",
        createdAtMillis = now - 3 * hour,
      )
    )

    dao.insertNotification(
      NotificationEntity(
        type = "LIKE",
        actorName = "سارة المنصور",
        actorHandle = "@sara_tech",
        actorAvatarSeed = 0,
        message = "أعجبت بمنشورك حول واجهات الاستخدام العربية",
        postSnippet = "تصميم واجهات عربية حقيقية يبدأ من خط واضح...",
        postId = p1,
        isRead = false,
        createdAtMillis = now - 10 * minute,
      )
    )
    dao.insertNotification(
      NotificationEntity(
        type = "COMMENT",
        actorName = "طارق العتيبي",
        actorHandle = "@tariq_dev",
        actorAvatarSeed = 1,
        message = "ردّ على نقاشك في #برمجة",
        postSnippet = "أتفق تماماً، خصوصاً التباين الهادئ في الوضع الليلي.",
        postId = p1,
        isRead = false,
        createdAtMillis = now - 25 * minute,
      )
    )
    dao.insertNotification(
      NotificationEntity(
        type = "REPOST",
        actorName = "فيصل الدوسري",
        actorHandle = "@faisal_ai",
        actorAvatarSeed = 3,
        message = "أعاد نشر نبضتك لمتابعيه",
        postSnippet = "المحتوى العربي التقني يشهد نمواً رائعاً هذا العام...",
        postId = p4,
        isRead = true,
        createdAtMillis = now - 3 * hour,
      )
    )
    dao.insertNotification(
      NotificationEntity(
        type = "FOLLOW",
        actorName = "نورة القحطاني",
        actorHandle = "@noura_brew",
        actorAvatarSeed = 2,
        message = "بدأت بمتابعتك الآن",
        isRead = true,
        createdAtMillis = now - 5 * hour,
      )
    )
  }

  suspend fun createPost(
    author: UserProfileEntity,
    content: String,
    hashtag: String,
    imageUrl: String?,
  ): Long {
    val cleanTag =
      hashtag.trim().let {
        if (it.isEmpty()) "" else if (it.startsWith("#")) it else "#$it"
      }
    val finalContent =
      if (cleanTag.isNotEmpty() && !content.contains(cleanTag)) {
        "$content\n$cleanTag"
      } else {
        content
      }
    return dao.insertPost(
      PostEntity(
        authorName = author.displayName,
        authorHandle = author.handle,
        authorAvatarSeed = 6,
        isVerified = true,
        content = finalContent.trim(),
        hashtag = cleanTag,
        imageUrl = imageUrl?.trim()?.takeIf { it.isNotEmpty() },
        createdAtMillis = System.currentTimeMillis(),
        likesCount = 0,
        isLiked = false,
        repostsCount = 0,
        isReposted = false,
        isBookmarked = false,
        isUserPost = true,
      )
    )
  }

  suspend fun toggleLike(post: PostEntity) {
    val newLiked = !post.isLiked
    val newCount = (post.likesCount + if (newLiked) 1 else -1).coerceAtLeast(0)
    dao.updateLike(post.id, newLiked, newCount)
  }

  suspend fun toggleRepost(post: PostEntity) {
    val newReposted = !post.isReposted
    val newCount = (post.repostsCount + if (newReposted) 1 else -1).coerceAtLeast(0)
    dao.updateRepost(post.id, newReposted, newCount)
  }

  suspend fun toggleBookmark(post: PostEntity) {
    dao.updateBookmark(post.id, !post.isBookmarked)
  }

  suspend fun addComment(postId: Long, author: UserProfileEntity, content: String) {
    val trimmed = content.trim()
    if (trimmed.isEmpty()) return
    dao.insertComment(
      CommentEntity(
        postId = postId,
        authorName = author.displayName,
        authorHandle = author.handle,
        authorAvatarSeed = 6,
        content = trimmed,
        createdAtMillis = System.currentTimeMillis(),
      )
    )
  }

  suspend fun deletePost(postId: Long) {
    dao.deletePost(postId)
  }

  suspend fun markNotificationsRead() {
    dao.markAllNotificationsRead()
  }

  suspend fun updateProfile(displayName: String, bio: String, location: String) {
    dao.upsertProfile(
      UserProfileEntity(
        id = 1,
        displayName = displayName.trim().ifEmpty { "معتز الشمري" },
        handle = "@moataz_sh",
        bio = bio.trim(),
        location = location.trim().ifEmpty { "الرياض" },
        followersCount = 1284,
        followingCount = 342,
      )
    )
  }
}
