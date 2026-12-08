package common.libs.compose.topBanner

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

val DefaultTopBannerEnter: EnterTransition =
	slideInVertically(
		animationSpec = tween(durationMillis = 300),
		initialOffsetY = { -it }
	) + fadeIn(animationSpec = tween(durationMillis = 200))

val DefaultTopBannerExit: ExitTransition =
	slideOutVertically(
		animationSpec = tween(durationMillis = 250),
		targetOffsetY = { -it }
	) + fadeOut(animationSpec = tween(durationMillis = 200))

/**
 * Hiển thị TopBanner bằng [Popup] với `focusable = false` để không chặn thao tác bên dưới.
 * Dùng [MutableTransitionState] để giữ Popup sống cho tới khi exit animation kết thúc.
 */
@Composable
fun TopBannerPopup(
	visible: Boolean,
	enter: EnterTransition = DefaultTopBannerEnter,
	exit: ExitTransition = DefaultTopBannerExit,
	content: @Composable () -> Unit
) {
	val transitionState = remember { MutableTransitionState(initialState = false) }
	transitionState.targetState = visible

	if (transitionState.currentState || transitionState.targetState) {
		Popup(
			alignment = Alignment.TopCenter,
			properties = PopupProperties(
				focusable = false,
				dismissOnBackPress = false,
				dismissOnClickOutside = false,
				clippingEnabled = false
			)
		) {
			AnimatedVisibility(
				visibleState = transitionState,
				modifier = Modifier.fillMaxWidth(),
				enter = enter,
				exit = exit
			) {
				content()
			}
		}
	}
}

/**
 * Hiển thị TopBanner bằng [AnimatedVisibility] tại [Alignment.TopCenter] của [BoxScope].
 * Không che phủ toàn màn hình nên không chặn thao tác bên dưới.
 */
@Composable
fun BoxScope.TopBannerOverlay(
	visible: Boolean,
	modifier: Modifier = Modifier,
	enter: EnterTransition = DefaultTopBannerEnter,
	exit: ExitTransition = DefaultTopBannerExit,
	content: @Composable () -> Unit
) {
	AnimatedVisibility(
		visible = visible,
		modifier = modifier
			.align(Alignment.TopCenter)
			.fillMaxWidth(),
		enter = enter,
		exit = exit
	) {
		content()
	}
}

/**
 * Host dùng [SnackbarHostState] đặt ở top screen với animation trượt từ trên xuống.
 */
@Composable
fun BoxScope.TopSnackbarBannerHost(
	hostState: SnackbarHostState,
	modifier: Modifier = Modifier,
	enter: EnterTransition = DefaultTopBannerEnter,
	exit: ExitTransition = DefaultTopBannerExit,
	banner: @Composable (SnackbarData) -> Unit
) {
	val currentData = hostState.currentSnackbarData
	LaunchedEffect(currentData) {
		if (currentData != null) {
			val duration = when (currentData.visuals.duration) {
				SnackbarDuration.Short -> 4.seconds
				SnackbarDuration.Long -> 10.seconds
				SnackbarDuration.Indefinite -> null
			}
			if (duration != null) {
				delay(duration)
				currentData.dismiss()
			}
		}
	}

	AnimatedContent(
		targetState = currentData,
		modifier = modifier
			.align(Alignment.TopCenter)
			.fillMaxWidth(),
		transitionSpec = { enter togetherWith exit },
		label = "TopSnackbarBannerTransition"
	) { data ->
		data?.let { banner(it) }
	}
}

/**
 * Bọc ở cấp root (Activity / App) bên ngoài NavDisplay/Scaffold để TopBanner tồn tại xuyên suốt
 * khi điều hướng giữa các màn hình khác nhau cho tới khi chủ động gọi dismiss().
 *
 * Sử dụng layout mặc định [FullWidthBannerContent] và tùy biến nội dung, màu sắc, icon, action
 * thông qua [TopBannerData] khi gọi `controller.show(...)`.
 *
 * @param controller Bộ điều khiển ẩn/hiện banner.
 * @param usePopup Nếu `true` sẽ render bằng [TopBannerPopup], nếu `false` sẽ render bằng [TopBannerOverlay] ở root Box.
 * @param enter Hiệu ứng xuất hiện.
 * @param exit Hiệu ứng ẩn đi.
 * @param content Nội dung chính của ứng dụng.
 */
@Composable
fun GlobalTopBannerProvider(
	controller: GlobalTopBannerController = rememberGlobalTopBannerController(),
	usePopup: Boolean = false,
	enter: EnterTransition = DefaultTopBannerEnter,
	exit: ExitTransition = DefaultTopBannerExit,
	content: @Composable () -> Unit
) {
	val statusBarTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

	// Tự động ẩn nếu TopBannerData có khai báo durationMillis
	val activeBanner = controller.currentBanner
	LaunchedEffect(activeBanner?.id) {
		val durationMillis = activeBanner?.durationMillis
		if (durationMillis != null && durationMillis > 0L) {
			delay(durationMillis.milliseconds)
			controller.dismiss()
		}
	}

	// Lưu dữ liệu gần nhất để exit animation (slideOutVertically) không bị mất nội dung khi dismiss
	var lastBannerData by remember { mutableStateOf<TopBannerData?>(null) }
	if (activeBanner != null) {
		lastBannerData = activeBanner
	}

	CompositionLocalProvider(LocalGlobalTopBannerController provides controller) {
		Box(modifier = Modifier.fillMaxSize()) {
			content()

			val bannerView: @Composable () -> Unit = {
				lastBannerData?.let { data ->
					key(data.id) {
						FullWidthBannerContent(
							data = data,
							topInsetPadding = statusBarTopPadding,
							onDismiss = { controller.dismiss() }
						)
					}
				}
			}

			if (usePopup) {
				TopBannerPopup(
					visible = controller.isVisible,
					enter = enter,
					exit = exit
				) {
					bannerView()
				}
			} else {
				TopBannerOverlay(
					visible = controller.isVisible,
					enter = enter,
					exit = exit
				) {
					bannerView()
				}
			}
		}
	}
}
