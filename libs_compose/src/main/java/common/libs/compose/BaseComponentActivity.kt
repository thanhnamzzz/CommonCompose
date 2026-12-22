package common.libs.compose

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Point
import android.os.Bundle
import androidx.activity.ComponentActivity
import common.libs.extensions.isR30Plus
import kotlin.math.min

abstract class BaseComponentActivity : ComponentActivity() {
	protected open val phoneOrientation: Int = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED

	protected open val largeScreenMinDp: Int = LARGE_SCREEN_MIN_DP

	protected val isLargeScreen: Boolean
		get() = displaySmallestWidthDp() >= largeScreenMinDp

	override fun onCreate(savedInstanceState: Bundle?) {
		applyOrientationPolicy()
		super.onCreate(savedInstanceState)
	}

	override fun onConfigurationChanged(newConfig: Configuration) {
		super.onConfigurationChanged(newConfig)
		applyOrientationPolicy()
	}

	private fun applyOrientationPolicy() {
		if (phoneOrientation == ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED) return
		val wanted =
			if (isLargeScreen) ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED else phoneOrientation
		if (requestedOrientation != wanted) requestedOrientation = wanted
	}

	private fun displaySmallestWidthDp(): Float {
		val widthPx: Int
		val heightPx: Int
		if (isR30Plus()) {
			val bounds = windowManager.maximumWindowMetrics.bounds
			widthPx = bounds.width()
			heightPx = bounds.height()
		} else {
			val size = Point()
			@Suppress("DEPRECATION")
			windowManager.defaultDisplay.getRealSize(size)
			widthPx = size.x
			heightPx = size.y
		}
		return min(widthPx, heightPx) / resources.displayMetrics.density
	}

	companion object {
		const val LARGE_SCREEN_MIN_DP = 600
	}
}