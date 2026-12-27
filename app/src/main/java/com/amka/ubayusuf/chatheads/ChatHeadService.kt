package com.amka.ubayusuf.chatheads

import android.annotation.SuppressLint
import android.app.ForegroundServiceStartNotAllowedException
import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.util.Log
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.TypedValue
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import coil.imageLoader
import coil.request.ImageRequest
import coil.transform.CircleCropTransformation
import com.amka.ubayusuf.AmKaApplication
import com.amka.ubayusuf.MainActivity
import com.amka.ubayusuf.R
import com.amka.ubayusuf.core.i18n.LocalizedLayoutProvider
import com.amka.ubayusuf.core.i18n.createLocalizedContext
import com.amka.ubayusuf.core.i18n.resolveLocaleState
import com.amka.ubayusuf.core.preferences.UserPreferences
import com.amka.ubayusuf.notifications.InboundNotificationHelper
import com.amka.ubayusuf.ui.theme.AmKaTheme
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ChatHeadService : Service() {

  private val mainHandler = Handler(Looper.getMainLooper())
  private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

  private var windowManager: WindowManager? = null
  private val bubbleViews = LinkedHashMap<String, BubbleEntry>()
  private var dismissTargetView: View? = null
  private var isDismissTargetVisible = false
  private var isForegroundStarted = false

  private var overlayRootView: View? = null
  private var overlayParams: WindowManager.LayoutParams? = null
  private var overlayLifecycleOwner: OverlayLifecycleOwner? = null
  private var overlayCoordinator: ChatOverlayCoordinator? = null
  private val isOverlayVisible = MutableStateFlow(false)

  private data class BubbleEntry(
    val bubble: ChatHeadBubble,
    val view: View,
    val params: WindowManager.LayoutParams,
  )

  private class BackInterceptFrameLayout(
    context: android.content.Context,
    private val onBackPressed: () -> Unit,
  ) : FrameLayout(context) {
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
      if (event.keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_UP) {
        onBackPressed()
        return true
      }
      return super.dispatchKeyEvent(event)
    }
  }

  override fun onCreate() {
    super.onCreate()
    windowManager = getSystemService(WindowManager::class.java)
    InboundNotificationHelper.ensureChatHeadsNotificationChannel(this)
    val container = (application as? AmKaApplication)?.container
    val controller = container?.chatHeadController
    if (container != null && controller != null) {
      overlayCoordinator =
        ChatOverlayCoordinator(
          chatRepo = container.chatRelayRepository,
          prefsRepo = container.preferencesRepository,
          authRepo = container.authAndAccountRepository,
          databaseProvider = container.databaseProvider,
          selfUidProvider = { container.currentApprovedUid },
          selfDeviceIdProvider = { container.currentActiveDeviceId },
          overlayState = controller.activeOverlay,
          isOverlayVisible = isOverlayVisible,
          scope = serviceScope,
          onRequestActionClosed = { controller.closeOverlay(removeBubble = true) },
          onDraftSessionChanged = controller::updateSessionDraft,
        ).also { it.start() }

      serviceScope.launch {
        controller.bubbles.collectLatest { list ->
          syncBubblesOnMain(list)
        }
      }
      serviceScope.launch {
        controller.activeOverlay.collectLatest { overlay ->
          syncOverlayWindowOnMain(overlay)
        }
      }
    }
  }

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    val controller = (application as? AmKaApplication)?.container?.chatHeadController
    val currentBubbles = controller?.bubbles?.value.orEmpty()
    val currentOverlay = controller?.activeOverlay?.value
    val activeCount = currentBubbles.size + if (currentOverlay != null) 1 else 0
    // Always call startForeground first before any early stop so Android 12+ never
    // throws ForegroundServiceDidNotStartInTimeException.
    if (!startForegroundSafely(activeCount.coerceAtLeast(1))) {
      shutdownGracefully()
      return START_NOT_STICKY
    }

    if (controller == null) {
      shutdownGracefully()
      return START_NOT_STICKY
    }

    if (intent?.action == ChatHeadConstants.ACTION_DISMISS_ALL) {
      controller.clearAllAndStop()
      shutdownGracefully()
      return START_NOT_STICKY
    }

    if (!OverlayPermissionHelper.canDrawOverlays(this)) {
      controller.clearAllAndStop()
      shutdownGracefully()
      return START_NOT_STICKY
    }

    if (currentBubbles.isEmpty() && currentOverlay == null) {
      shutdownGracefully()
      return START_NOT_STICKY
    }

    syncBubblesOnMain(currentBubbles)
    syncOverlayWindowOnMain(currentOverlay)
    return START_NOT_STICKY
  }

  override fun onBind(intent: Intent?): IBinder? = null

  override fun onDestroy() {
    overlayCoordinator?.stop()
    overlayCoordinator = null
    serviceScope.cancel()
    removeAllOverlayViewsOnMain()
    if (isForegroundStarted) {
      runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
      isForegroundStarted = false
    }
    super.onDestroy()
  }

  private fun startForegroundSafely(bubbleCount: Int): Boolean {
    val controller = (application as? AmKaApplication)?.container?.chatHeadController
    val notification = buildForegroundNotification(bubbleCount)
    return try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        startForeground(
          ChatHeadConstants.NOTIFICATION_ID_CHAT_HEADS,
          notification,
          ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
        )
      } else {
        startForeground(ChatHeadConstants.NOTIFICATION_ID_CHAT_HEADS, notification)
      }
      isForegroundStarted = true
      true
    } catch (e: Exception) {
      val result =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
          e is ForegroundServiceStartNotAllowedException
        ) {
          val reason = e.message ?: "ForegroundServiceStartNotAllowedException"
          Log.w(TAG, "ChatHeadService startForeground blocked by OS: $reason")
          ChatHeadStartResult.ForegroundServiceBlocked(reason)
        } else if (e is SecurityException) {
          val reason = e.message ?: "SecurityException"
          Log.w(TAG, "ChatHeadService startForeground SecurityException: $reason")
          ChatHeadStartResult.ForegroundServiceBlocked(reason)
        } else {
          val reason = e.message ?: e::class.java.simpleName
          Log.w(TAG, "ChatHeadService startForeground failed: $reason", e)
          ChatHeadStartResult.Failed(reason)
        }
      controller?.reportServiceStartFailure(result)
      false
    }
  }

  private fun buildForegroundNotification(bubbleCount: Int): Notification {
    InboundNotificationHelper.ensureChatHeadsNotificationChannel(this)

    val openIntent =
      Intent(this, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    val openPendingIntent =
      PendingIntent.getActivity(
        this,
        ChatHeadConstants.NOTIFICATION_ID_CHAT_HEADS,
        openIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val closeIntent =
      Intent(this, ChatHeadActionReceiver::class.java).apply {
        action = ChatHeadConstants.ACTION_DISMISS_ALL
      }
    val closePendingIntent =
      PendingIntent.getBroadcast(
        this,
        ChatHeadConstants.NOTIFICATION_ID_CHAT_HEADS + 1,
        closeIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    return NotificationCompat.Builder(this, ChatHeadConstants.CHANNEL_ID_CHAT_HEADS)
      .setSmallIcon(R.drawable.ic_stat_message)
      .setContentTitle(getString(R.string.chat_heads_notif_title))
      .setContentText(getString(R.string.chat_heads_notif_body, bubbleCount))
      .setPriority(NotificationCompat.PRIORITY_LOW)
      .setOngoing(true)
      .setSilent(true)
      .setCategory(NotificationCompat.CATEGORY_SERVICE)
      .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
      .setContentIntent(openPendingIntent)
      .addAction(0, getString(R.string.chat_heads_action_close_all), closePendingIntent)
      .build()
  }

  private fun syncBubblesOnMain(bubbles: List<ChatHeadBubble>) {
    mainHandler.post {
      if (!OverlayPermissionHelper.canDrawOverlays(this)) {
        (application as? AmKaApplication)?.container?.chatHeadController?.clearAllAndStop()
        shutdownGracefully()
        return@post
      }
      val controller = (application as? AmKaApplication)?.container?.chatHeadController
      if (bubbles.isEmpty() && controller?.activeOverlay?.value == null) {
        shutdownGracefully()
        return@post
      }

      val wm = windowManager ?: return@post
      val activeIds = bubbles.mapTo(HashSet()) { it.id }

      val removedIds = bubbleViews.keys.filter { it !in activeIds }
      removedIds.forEach { id ->
        bubbleViews.remove(id)?.let { entry ->
          runCatching { wm.removeView(entry.view) }
        }
      }

      val screenWidth = resources.displayMetrics.widthPixels
      val topStartPx = dp(120)
      val stepPx = dp(74)
      val edgeMarginPx = dp(8)

      val bubbleVisibility = if (overlayRootView != null) View.GONE else View.VISIBLE
      bubbles.forEachIndexed { index, bubble ->
        val existing = bubbleViews[bubble.id]
        if (existing != null) {
          updateBubbleView(existing.view, bubble)
          existing.view.visibility = bubbleVisibility
          val updatedEntry = existing.copy(bubble = bubble)
          bubbleViews[bubble.id] = updatedEntry
        } else {
          val params = createBubbleLayoutParams()
          params.x = screenWidth - dp(68) - edgeMarginPx
          params.y = topStartPx + (index * stepPx)
          val view = createBubbleView(bubble, params).apply { visibility = bubbleVisibility }
          val added =
            runCatching {
              wm.addView(view, params)
              true
            }.getOrDefault(false)
          if (added) {
            bubbleViews[bubble.id] = BubbleEntry(bubble, view, params)
          } else {
            // Permission revoked mid-flight or invalid window token
            (application as? AmKaApplication)?.container?.chatHeadController?.clearAllAndStop()
            shutdownGracefully()
            return@post
          }
        }
      }

      val activeCount = bubbleViews.size + if (overlayRootView != null) 1 else 0
      if (isForegroundStarted && activeCount > 0) {
        startForegroundSafely(activeCount)
      }
    }
  }

  private fun createBubbleLayoutParams(): WindowManager.LayoutParams {
    val type =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
      } else {
        @Suppress("DEPRECATION")
        WindowManager.LayoutParams.TYPE_PHONE
      }
    return WindowManager.LayoutParams(
      WindowManager.LayoutParams.WRAP_CONTENT,
      WindowManager.LayoutParams.WRAP_CONTENT,
      type,
      WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
      PixelFormat.TRANSLUCENT,
    ).apply {
      gravity = Gravity.TOP or Gravity.START
    }
  }

  @SuppressLint("ClickableViewAccessibility")
  private fun createBubbleView(
    bubble: ChatHeadBubble,
    params: WindowManager.LayoutParams,
  ): View {
    val root =
      LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
      }

    val avatarSizePx = dp(56)
    val badgeSizePx = dp(20)
    val frame =
      FrameLayout(this).apply {
        layoutParams = LinearLayout.LayoutParams(avatarSizePx + dp(8), avatarSizePx + dp(8))
      }

    val avatarView =
      ImageView(this).apply {
        id = ID_AVATAR
        scaleType = ImageView.ScaleType.CENTER_CROP
        layoutParams =
          FrameLayout.LayoutParams(avatarSizePx, avatarSizePx).apply {
            gravity = Gravity.CENTER
          }
        background =
          GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(ContextCompat.getColor(this@ChatHeadService, android.R.color.holo_green_dark))
            setStroke(dp(2), Color.WHITE)
          }
        elevation = dp(6).toFloat()
        contentDescription = getString(R.string.chat_heads_bubble_desc)
      }
    frame.addView(avatarView)

    val badgeView =
      TextView(this).apply {
        id = ID_BADGE
        setTextColor(Color.WHITE)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
        gravity = Gravity.CENTER
        background =
          GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.parseColor("#D32F2F"))
            setStroke(dp(1), Color.WHITE)
          }
        layoutParams =
          FrameLayout.LayoutParams(badgeSizePx, badgeSizePx).apply {
            gravity = Gravity.TOP or Gravity.END
          }
        elevation = dp(8).toFloat()
      }
    frame.addView(badgeView)

    val labelView =
      TextView(this).apply {
        id = ID_LABEL
        setTextColor(Color.WHITE)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
        maxLines = 1
        setPadding(dp(6), dp(2), dp(6), dp(2))
        background =
          GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(8).toFloat()
            setColor(Color.parseColor("#CC1F2937"))
          }
        layoutParams =
          LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
          ).apply {
            topMargin = dp(2)
          }
      }

    root.addView(frame)
    root.addView(labelView)
    val initialEntryView = root
    updateBubbleView(initialEntryView, bubble)

    val touchSlop = ViewConfiguration.get(this).scaledTouchSlop
    var initialX = 0
    var initialY = 0
    var downRawX = 0f
    var downRawY = 0f
    var dragging = false
    var longPressTriggered = false

    val longPressRunnable = Runnable {
      if (!dragging) {
        longPressTriggered = true
        hideDismissTarget()
        (application as? AmKaApplication)?.container?.chatHeadController?.dismissBubble(bubble.id)
      }
    }

    root.setOnTouchListener { _, event ->
      val wm = windowManager ?: return@setOnTouchListener false
      when (event.actionMasked) {
        MotionEvent.ACTION_DOWN -> {
          initialX = params.x
          initialY = params.y
          downRawX = event.rawX
          downRawY = event.rawY
          dragging = false
          longPressTriggered = false
          mainHandler.postDelayed(longPressRunnable, ViewConfiguration.getLongPressTimeout().toLong())
          true
        }
        MotionEvent.ACTION_MOVE -> {
          val dx = (event.rawX - downRawX).roundToInt()
          val dy = (event.rawY - downRawY).roundToInt()
          if (!dragging && (abs(dx) > touchSlop || abs(dy) > touchSlop)) {
            dragging = true
            mainHandler.removeCallbacks(longPressRunnable)
            showDismissTarget()
          }
          if (dragging) {
            params.x = initialX + dx
            params.y = (initialY + dy).coerceAtLeast(dp(24))
            runCatching { wm.updateViewLayout(root, params) }
          }
          true
        }
        MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
          mainHandler.removeCallbacks(longPressRunnable)
          val wasDragging = dragging
          dragging = false
          hideDismissTarget()
          if (longPressTriggered) {
            return@setOnTouchListener true
          }
          if (wasDragging && isDroppedInDismissZone(event.rawX, event.rawY)) {
            (application as? AmKaApplication)?.container?.chatHeadController?.dismissBubble(bubble.id)
          } else if (wasDragging) {
            snapToNearestEdge(root, params)
          } else if (event.actionMasked == MotionEvent.ACTION_UP) {
            val currentBubble = bubbleViews[bubble.id]?.bubble ?: bubble
            openConversationFromBubble(currentBubble)
          }
          true
        }
        else -> false
      }
    }

    return root
  }

  private fun updateBubbleView(view: View, bubble: ChatHeadBubble) {
    val avatarView = view.findViewById<ImageView>(ID_AVATAR) ?: return
    val badgeView = view.findViewById<TextView>(ID_BADGE) ?: return
    val labelView = view.findViewById<TextView>(ID_LABEL) ?: return

    if (bubble.unreadCount > 1) {
      badgeView.visibility = View.VISIBLE
      badgeView.text = if (bubble.unreadCount > 9) "9+" else bubble.unreadCount.toString()
    } else {
      badgeView.visibility = View.GONE
    }

    val shouldShowLabel = bubble.showName && !bubble.isGeneric && !bubble.displayName.isNullOrBlank()
    if (shouldShowLabel) {
      labelView.visibility = View.VISIBLE
      labelView.text = bubble.displayName.take(14)
    } else {
      labelView.visibility = View.GONE
    }

    val fallbackLabel =
      if (bubble.showName && !bubble.isGeneric && !bubble.displayName.isNullOrBlank()) {
        bubble.displayName
      } else {
        null
      }
    avatarView.setImageBitmap(renderFallbackBitmap(fallbackLabel))

    val photoUrl = bubble.photoUrl
    if (!bubble.isGeneric && !photoUrl.isNullOrBlank()) {
      val request =
        ImageRequest.Builder(this)
          .data(photoUrl)
          .size(dp(56))
          .transformations(CircleCropTransformation())
          .target(
            onSuccess = { drawable ->
              if (drawable is BitmapDrawable) {
                avatarView.setImageBitmap(drawable.bitmap)
              } else {
                avatarView.setImageDrawable(drawable)
              }
            }
          )
          .build()
      imageLoader.enqueue(request)
    }
  }

  private fun renderFallbackBitmap(displayName: String?): Bitmap {
    val size = dp(56)
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val bgPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1D6F5F")
      }
    val radius = size / 2f
    canvas.drawCircle(radius, radius, radius, bgPaint)

    val text =
      displayName
        ?.trim()
        ?.split(Regex("\\s+"))
        ?.filter { it.isNotBlank() }
        ?.take(2)
        ?.joinToString("") { it.first().uppercaseChar().toString() }
        ?.ifBlank { null }
        ?: "A"

    val textPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = size * 0.4f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
      }
    val bounds = Rect()
    textPaint.getTextBounds(text, 0, text.length, bounds)
    canvas.drawText(text, radius, radius + (bounds.height() / 2f), textPaint)
    return bitmap
  }

  private fun snapToNearestEdge(view: View, params: WindowManager.LayoutParams) {
    val wm = windowManager ?: return
    val screenWidth = resources.displayMetrics.widthPixels
    val edgeMargin = dp(8)
    val viewWidth = view.width.takeIf { it > 0 } ?: dp(64)
    val centerX = params.x + (viewWidth / 2)
    params.x =
      if (centerX < screenWidth / 2) edgeMargin
      else (screenWidth - viewWidth - edgeMargin).coerceAtLeast(edgeMargin)
    runCatching { wm.updateViewLayout(view, params) }
  }

  private fun showDismissTarget() {
    if (isDismissTargetVisible) return
    val wm = windowManager ?: return
    val size = dp(60)
    val target =
      dismissTargetView
        ?: TextView(this).apply {
          text = "X"
          setTextColor(Color.WHITE)
          setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
          gravity = Gravity.CENTER
          background =
            GradientDrawable().apply {
              shape = GradientDrawable.OVAL
              setColor(Color.parseColor("#CCDC2626"))
              setStroke(dp(2), Color.WHITE)
            }
          contentDescription = getString(R.string.chat_heads_dismiss_desc)
        }.also { dismissTargetView = it }

    val type =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
      } else {
        @Suppress("DEPRECATION")
        WindowManager.LayoutParams.TYPE_PHONE
      }
    val params =
      WindowManager.LayoutParams(
        size,
        size,
        type,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
        PixelFormat.TRANSLUCENT,
      ).apply {
        gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        y = dp(48)
      }
    val added =
      runCatching {
        wm.addView(target, params)
        true
      }.getOrDefault(false)
    if (added) {
      isDismissTargetVisible = true
    }
  }

  private fun hideDismissTarget() {
    if (!isDismissTargetVisible) return
    val wm = windowManager ?: return
    dismissTargetView?.let { target ->
      runCatching { wm.removeView(target) }
    }
    isDismissTargetVisible = false
  }

  private fun isDroppedInDismissZone(rawX: Float, rawY: Float): Boolean {
    val metrics = resources.displayMetrics
    val targetCenterX = metrics.widthPixels / 2f
    val targetCenterY = metrics.heightPixels - dp(78).toFloat()
    val threshold = dp(72).toFloat()
    return abs(rawX - targetCenterX) <= threshold && abs(rawY - targetCenterY) <= threshold
  }

  private fun syncOverlayWindowOnMain(overlay: ActiveOverlayState?) {
    mainHandler.post {
      val container = (application as? AmKaApplication)?.container
      val controller = container?.chatHeadController
      if (!OverlayPermissionHelper.canDrawOverlays(this)) {
        controller?.clearAllAndStop()
        shutdownGracefully()
        return@post
      }

      if (overlay == null) {
        removeOverlayWindowOnMain()
        if (controller?.bubbles?.value.isNullOrEmpty()) {
          shutdownGracefully()
        }
        return@post
      }

      if (overlayRootView != null) {
        isOverlayVisible.value = true
        bubbleViews.values.forEach { it.view.visibility = View.GONE }
        return@post
      }

      val wm = windowManager ?: return@post
      val coordinator = overlayCoordinator ?: return@post
      if (container == null || controller == null) return@post

      val params = createOverlayWindowParams()
      val lifecycleOwner = OverlayLifecycleOwner()
      val appCtx = applicationContext
      val initialLocale = resolveLocaleState(container.userPreferencesState.value.language)
      val (localizedBaseCtx, _) =
        createLocalizedContext(appCtx, appCtx.resources.configuration, initialLocale.locale)
      val themedOverlayCtx = ContextThemeWrapper(localizedBaseCtx, R.style.Theme_AmKa)

      val root =
        BackInterceptFrameLayout(
          context = themedOverlayCtx,
          onBackPressed = {
            if (coordinator.isConversationsPanelOpen.value) {
              coordinator.setConversationsPanelOpen(false)
            } else {
              controller.minimizeOverlay()
            }
          },
        ).apply {
          layoutDirection =
            if (initialLocale.isArabic) View.LAYOUT_DIRECTION_RTL
            else View.LAYOUT_DIRECTION_LTR
        }

      val composeView =
        ComposeView(themedOverlayCtx).apply {
          setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
          layoutDirection = root.layoutDirection
          setContent {
            val prefs by container.userPreferencesState.collectAsStateWithLifecycle()
            val uiState by coordinator.uiState.collectAsStateWithLifecycle()
            val bubbles by controller.bubbles.collectAsStateWithLifecycle()
            val sessions by controller.overlaySessions.collectAsStateWithLifecycle()
            val activeOverlay by controller.activeOverlay.collectAsStateWithLifecycle()
            val recentOrder by controller.recentPeerOrder.collectAsStateWithLifecycle()
            val isPanelOpen by coordinator.isConversationsPanelOpen.collectAsStateWithLifecycle()
            val activePeerUid = uiState.peerUid.ifBlank { activeOverlay?.peerUid ?: overlay.peerUid }
            val stripBubbles =
              remember(
                activePeerUid,
                bubbles,
                sessions,
                recentOrder,
                uiState.allConversations,
              ) {
                val maxInactive = (ChatHeadConstants.MAX_VISIBLE_BUBBLES - 1).coerceAtLeast(0)
                val convByPeer = uiState.allConversations.associateBy { it.peerUid }
                val bubbleByPeer =
                  bubbles
                    .filter { !it.isGeneric && !it.peerUid.isNullOrBlank() }
                    .associateBy { it.peerUid!! }
                val candidatePeers = LinkedHashSet<String>()
                recentOrder.forEach { if (it.isNotBlank() && it != activePeerUid) candidatePeers.add(it) }
                bubbles.forEach { b ->
                  val peer = b.peerUid
                  if (!b.isGeneric && !peer.isNullOrBlank() && peer != activePeerUid) {
                    candidatePeers.add(peer)
                  }
                }
                sessions.keys.forEach { peer ->
                  if (peer.isNotBlank() && peer != activePeerUid) candidatePeers.add(peer)
                }
                candidatePeers
                  .mapNotNull { peer ->
                    val b = bubbleByPeer[peer]
                    val s = sessions[peer]
                    val c = convByPeer[peer]
                    if (b == null && s == null) return@mapNotNull null
                    OverlayStripBubble(
                      id = b?.id ?: s?.bubbleId ?: peer,
                      peerUid = peer,
                      displayName =
                        c?.displayName?.ifBlank { null }
                          ?: b?.displayName?.ifBlank { null }
                          ?: s?.peerName.orEmpty(),
                      firstName = c?.firstName,
                      photoUrl = c?.photoUrl ?: b?.photoUrl ?: s?.photoUrl,
                      unreadCount = b?.unreadCount ?: c?.conversation?.unreadCount ?: 0,
                      isOnline = c?.isOnline == true && c.isIncomingRequest.not(),
                      isActive = false,
                    )
                  }
                  .take(maxInactive)
              }
            LocalizedLayoutProvider(appLanguage = prefs.language) { localeState ->
              SideEffect {
                val targetDir =
                  if (localeState.isArabic) View.LAYOUT_DIRECTION_RTL
                  else View.LAYOUT_DIRECTION_LTR
                if (root.layoutDirection != targetDir) {
                  root.layoutDirection = targetDir
                }
                if (layoutDirection != targetDir) {
                  layoutDirection = targetDir
                }
              }
              AmKaTheme(
                themeMode = prefs.themeMode,
                isArabic = localeState.isArabic,
              ) {
                CompositionLocalProvider(LocalTextStyle provides MaterialTheme.typography.bodyLarge) {
                  key(activePeerUid) {
                    ChatOverlayContent(
                      uiState = uiState,
                      stripBubbles = stripBubbles,
                      onSelectBubble = { selected ->
                        coordinator.setConversationsPanelOpen(false)
                        controller.openOverlay(
                          ChatHeadBubble(
                            id = selected.id,
                            peerUid = selected.peerUid,
                            displayName = selected.displayName,
                            photoUrl = selected.photoUrl,
                            unreadCount = selected.unreadCount.coerceAtLeast(1),
                          )
                        )
                      },
                      conversations = uiState.allConversations,
                      totalUnreadConversations = uiState.totalUnreadConversations,
                      isConversationsPanelOpen = isPanelOpen,
                      onConversationsPanelOpenChanged = coordinator::setConversationsPanelOpen,
                      onSelectConversation = { selected ->
                        coordinator.setConversationsPanelOpen(false)
                        controller.openOverlay(
                          ChatHeadBubble(
                            id = selected.peerUid,
                            peerUid = selected.peerUid,
                            displayName = selected.displayName,
                            photoUrl = selected.photoUrl,
                            unreadCount = selected.conversation.unreadCount.coerceAtLeast(1),
                          )
                        )
                      },
                      onMinimize = {
                        coordinator.setConversationsPanelOpen(false)
                        controller.minimizeOverlay()
                      },
                      onClose = {
                        coordinator.setConversationsPanelOpen(false)
                        controller.closeOverlay(removeBubble = true)
                      },
                      onSendMessage = { text -> coordinator.sendMessage(text) },
                      onDraftChanged = { text -> coordinator.onDraftChanged(text) },
                      onAcceptRequest = { coordinator.acceptRequest() },
                      onDeclineRequest = { coordinator.declineRequest() },
                      onBlockRequest = { coordinator.blockRequest() },
                      onClearError = { coordinator.clearError() },
                      onEditMessage = { id, text -> coordinator.editMessage(id, text) },
                      onDeleteForMe = { id -> coordinator.deleteMessageForMe(id) },
                      onDeleteForBoth = { id -> coordinator.deleteMessageForBoth(id) },
                    )
                  }
                }
              }
            }
          }
        }

      root.addView(
        composeView,
        FrameLayout.LayoutParams(
          FrameLayout.LayoutParams.MATCH_PARENT,
          FrameLayout.LayoutParams.MATCH_PARENT,
        ),
      )

      lifecycleOwner.onCreate()
      root.setViewTreeLifecycleOwner(lifecycleOwner)
      root.setViewTreeSavedStateRegistryOwner(lifecycleOwner)
      root.setViewTreeViewModelStoreOwner(lifecycleOwner)
      composeView.setViewTreeLifecycleOwner(lifecycleOwner)
      composeView.setViewTreeSavedStateRegistryOwner(lifecycleOwner)
      composeView.setViewTreeViewModelStoreOwner(lifecycleOwner)

      val added =
        runCatching {
          wm.addView(root, params)
          true
        }.getOrDefault(false)
      if (added) {
        lifecycleOwner.onResume()
        overlayRootView = root
        overlayParams = params
        overlayLifecycleOwner = lifecycleOwner
        isOverlayVisible.value = true
        bubbleViews.values.forEach { it.view.visibility = View.GONE }
        val activeCount = bubbleViews.size + 1
        if (isForegroundStarted) {
          startForegroundSafely(activeCount)
        }
      } else {
        lifecycleOwner.onDestroy()
        isOverlayVisible.value = false
        controller.clearAllAndStop()
        shutdownGracefully()
      }
    }
  }

  @Suppress("DEPRECATION")
  internal fun buildOverlayWindowParams(): WindowManager.LayoutParams =
    createFullscreenOverlayWindowParams(Build.VERSION.SDK_INT)

  private fun createOverlayWindowParams(): WindowManager.LayoutParams =
    buildOverlayWindowParams()

  private fun removeOverlayWindowOnMain() {
    isOverlayVisible.value = false
    overlayCoordinator?.setConversationsPanelOpen(false)
    overlayCoordinator?.clearTypingIndicator()
    val wm = windowManager
    val root = overlayRootView
    overlayRootView = null
    overlayParams = null
    if (root != null && wm != null) {
      runCatching { wm.removeView(root) }
    }
    overlayLifecycleOwner?.onDestroy()
    overlayLifecycleOwner = null
    bubbleViews.values.forEach { it.view.visibility = View.VISIBLE }
  }

  private fun openConversationFromBubble(bubble: ChatHeadBubble) {
    val controller = (application as? AmKaApplication)?.container?.chatHeadController
    val opened = controller?.openOverlay(bubble) == true
    if (opened) {
      return
    }
    // Generic bubbles have no specific peerUid, so fall back to launching the main app list.
    if (bubble.isGeneric || bubble.peerUid.isNullOrBlank()) {
      val intent =
        Intent(this, MainActivity::class.java).apply {
          flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
      runCatching { startActivity(intent) }
      controller?.dismissBubble(bubble.id)
    }
  }

  private fun removeAllOverlayViewsOnMain() {
    removeOverlayWindowOnMain()
    val wm = windowManager ?: return
    bubbleViews.values.forEach { entry ->
      runCatching { wm.removeView(entry.view) }
    }
    bubbleViews.clear()
    hideDismissTarget()
  }

  private fun shutdownGracefully() {
    removeAllOverlayViewsOnMain()
    if (isForegroundStarted) {
      runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
      isForegroundStarted = false
    }
    stopSelf()
  }

  private fun dp(value: Int): Int =
    TypedValue.applyDimension(
      TypedValue.COMPLEX_UNIT_DIP,
      value.toFloat(),
      resources.displayMetrics,
    ).roundToInt()

  companion object {
    private const val TAG = "AmKaChatHeadService"
    private const val ID_AVATAR = 10001
    private const val ID_BADGE = 10002
    private const val ID_LABEL = 10003

    @Suppress("DEPRECATION")
    internal fun createFullscreenOverlayWindowParams(sdkInt: Int): WindowManager.LayoutParams {
      val type =
        if (sdkInt >= Build.VERSION_CODES.O) {
          WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
          WindowManager.LayoutParams.TYPE_PHONE
        }
      return WindowManager.LayoutParams(
        WindowManager.LayoutParams.MATCH_PARENT,
        WindowManager.LayoutParams.MATCH_PARENT,
        type,
        // Omit FLAG_NOT_FOCUSABLE so composer TextField and Back key receive events directly.
        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT,
      ).apply {
        gravity = Gravity.TOP or Gravity.START
        softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        if (sdkInt >= Build.VERSION_CODES.P) {
          layoutInDisplayCutoutMode =
            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT
        }
      }
    }
  }
}
