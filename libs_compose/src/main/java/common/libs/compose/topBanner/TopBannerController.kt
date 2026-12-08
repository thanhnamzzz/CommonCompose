package common.libs.compose.topBanner

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Bộ điều khiển trạng thái ẩn/hiện cho Global TopBanner xuyên suốt nhiều màn hình.
 */
@Stable
class GlobalTopBannerController {
	var currentBanner: TopBannerData? by mutableStateOf(null)
		private set

	val isVisible: Boolean
		get() = currentBanner != null

	fun show(data: TopBannerData = TopBannerData()) {
		currentBanner = data
	}

	fun dismiss() {
		currentBanner = null
	}
}

val LocalGlobalTopBannerController = staticCompositionLocalOf {
	GlobalTopBannerController()
}

@Composable
fun rememberGlobalTopBannerController(): GlobalTopBannerController {
	return remember { GlobalTopBannerController() }
}
