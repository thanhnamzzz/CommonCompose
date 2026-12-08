package common.libs.compose.topBanner

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import common.libs.compose.R
import kotlinx.coroutines.launch

/**
 * Modifier hỗ trợ vuốt lên để đóng TopBanner (chỉ kéo theo chiều lên trên,
 * tự đàn hồi về vị trí cũ nếu chưa vượt ngưỡng dismiss).
 */
fun Modifier.swipeUpToDismiss(
	enabled: Boolean = true,
	minDismissDistance: Dp = 36.dp,
	onDismiss: () -> Unit
): Modifier = composed {
	if (!enabled) return@composed this

	val scope = rememberCoroutineScope()
	val currentOnDismiss by rememberUpdatedState(onDismiss)
	val offsetY = remember { Animatable(0f) }
	var bannerHeightPx by remember { mutableIntStateOf(0) }
	val minDismissPx = with(LocalDensity.current) { minDismissDistance.toPx() }

	this
		.onSizeChanged { size -> bannerHeightPx = size.height }
		.graphicsLayer {
			translationY = offsetY.value
			if (bannerHeightPx > 0 && offsetY.value < 0f) {
				val progress = (-offsetY.value / bannerHeightPx).coerceIn(0f, 1f)
				alpha = (1f - progress * 0.45f).coerceIn(0.55f, 1f)
			}
		}
		.pointerInput(Unit) {
			detectVerticalDragGestures(
				onVerticalDrag = { _, dragAmount ->
					scope.launch {
						val newOffset = (offsetY.value + dragAmount).coerceAtMost(0f)
						offsetY.snapTo(newOffset)
					}
				},
				onDragEnd = {
					val threshold = maxOf(minDismissPx, bannerHeightPx * 0.25f)
					if (offsetY.value <= -threshold) {
						currentOnDismiss()
					} else {
						scope.launch {
							offsetY.animateTo(
								targetValue = 0f,
								animationSpec = spring(
									dampingRatio = Spring.DampingRatioMediumBouncy,
									stiffness = Spring.StiffnessMediumLow
								)
							)
						}
					}
				},
				onDragCancel = {
					scope.launch {
						offsetY.animateTo(
							targetValue = 0f,
							animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
						)
					}
				}
			)
		}
}

/**
 * Layout mặc định dạng banner fillMaxWidth tràn sát cạnh trên (bao gồm vùng status bar).
 */
@Composable
fun FullWidthBannerContent(
	data: TopBannerData,
	topInsetPadding: Dp,
	onDismiss: () -> Unit,
	modifier: Modifier = Modifier
) {
	FullWidthBannerContent(
		title = data.title,
		message = data.message,
		containerColor = data.containerColor,
		contentColor = data.contentColor,
		topInsetPadding = topInsetPadding,
		onDismiss = onDismiss,
		modifier = modifier,
		icon = data.icon,
		iconRes = data.iconRes,
		closeIcon = data.closeIcon,
		closeIconRes = data.closeIconRes,
		showCloseIcon = data.showCloseIcon,
		swipeToDismissEnabled = data.swipeToDismissEnabled,
		actionLabel = data.actionLabel,
		onActionClick = data.onActionClick
	)
}

/**
 * Layout mặc định dạng banner fillMaxWidth tràn sát cạnh trên (bao gồm vùng status bar).
 */
@Composable
fun FullWidthBannerContent(
	title: String,
	message: String,
	containerColor: Color,
	contentColor: Color,
	topInsetPadding: Dp,
	onDismiss: () -> Unit,
	modifier: Modifier = Modifier,
	icon: ImageVector? = null,
	@DrawableRes iconRes: Int? = null,
	closeIcon: ImageVector? = null,
	@DrawableRes closeIconRes: Int? = null,
	showCloseIcon: Boolean = true,
	swipeToDismissEnabled: Boolean = true,
	actionLabel: String? = null,
	onActionClick: (() -> Unit)? = null
) {
	Surface(
		modifier = modifier
			.fillMaxWidth()
			.swipeUpToDismiss(
				enabled = swipeToDismissEnabled,
				onDismiss = onDismiss
			),
		color = containerColor,
		contentColor = contentColor,
		shadowElevation = 6.dp
	) {
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.padding(top = topInsetPadding)
				.padding(horizontal = 16.dp, vertical = 12.dp),
			verticalAlignment = Alignment.CenterVertically
		) {
			when {
				icon != null -> {
					Icon(
						imageVector = icon,
						contentDescription = null,
						modifier = Modifier.size(24.dp),
						tint = contentColor
					)
					Spacer(modifier = Modifier.width(12.dp))
				}

				iconRes != null -> {
					Icon(
						painter = painterResource(id = iconRes),
						contentDescription = null,
						modifier = Modifier.size(24.dp),
						tint = contentColor
					)
					Spacer(modifier = Modifier.width(12.dp))
				}
			}

			Column(modifier = Modifier.weight(1f)) {
				if (title.isNotEmpty()) {
					Text(
						text = title,
						style = MaterialTheme.typography.titleSmall,
						fontWeight = FontWeight.SemiBold,
						color = contentColor
					)
				}
				if (message.isNotEmpty()) {
					Text(
						text = message,
						style = MaterialTheme.typography.bodySmall,
						color = contentColor.copy(alpha = 0.9f)
					)
				}
			}

			if (actionLabel != null && onActionClick != null) {
				TextButton(onClick = onActionClick) {
					Text(
						text = actionLabel,
						color = contentColor,
						fontWeight = FontWeight.Bold
					)
				}
			}

			if (showCloseIcon) {
				IconButton(onClick = onDismiss) {
					if (closeIcon != null) {
						Icon(
							imageVector = closeIcon,
							contentDescription = "Dismiss banner",
							tint = contentColor
						)
					} else {
						Icon(
							painter = painterResource(id = closeIconRes ?: R.drawable.baseline_close_24),
							contentDescription = "Dismiss banner",
							tint = contentColor
						)
					}
				}
			}
		}
	}
}
