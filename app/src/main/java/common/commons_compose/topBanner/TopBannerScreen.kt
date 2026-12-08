package common.commons_compose.topBanner

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import common.commons_compose.ui.theme.CommonComposeTheme
import common.libs.compose.topBanner.FullWidthBannerContent
import common.libs.compose.topBanner.GlobalTopBannerController
import common.libs.compose.topBanner.GlobalTopBannerProvider
import common.libs.compose.topBanner.LocalGlobalTopBannerController
import common.libs.compose.topBanner.TopBannerData
import common.libs.compose.topBanner.TopBannerOverlay
import common.libs.compose.topBanner.TopBannerPopup
import common.libs.compose.topBanner.TopSnackbarBannerHost
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

@Composable
fun TopBannerScreen(
	modifier: Modifier = Modifier,
	innerPadding: PaddingValues = PaddingValues(0.dp),
	onNavigateOtherScreen: (() -> Unit)? = null
) {
	val scope = rememberCoroutineScope()
	val statusBarTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
	val globalBannerController = LocalGlobalTopBannerController.current

	// State điều khiển Cách 1: Popup
	var showPopupBanner by remember { mutableStateOf(false) }
	var popupAutoDismiss by remember { mutableStateOf(false) }

	// State điều khiển Cách 2: Root Box Overlay
	var showBoxBanner by remember { mutableStateOf(false) }
	var boxAutoDismiss by remember { mutableStateOf(false) }

	// State điều khiển Cách 3: Top SnackbarHost
	val snackbarHostState = remember { SnackbarHostState() }
	var lastSnackbarEvent by remember { mutableStateOf("Chưa có sự kiện") }

	// State cho khu vực test tương tác bên dưới
	var clickCounter by remember { mutableIntStateOf(0) }
	var inputText by remember { mutableStateOf("") }
	var sliderValue by remember { mutableFloatStateOf(0.5f) }
	var testSwitch by remember { mutableStateOf(true) }
	var showTestDialog by remember { mutableStateOf(false) }

	// Tự động ẩn Cách 1 nếu bật Auto-dismiss
	LaunchedEffect(showPopupBanner, popupAutoDismiss) {
		if (showPopupBanner && popupAutoDismiss) {
			delay(3.seconds)
			showPopupBanner = false
		}
	}

	// Tự động ẩn Cách 2 nếu bật Auto-dismiss
	LaunchedEffect(showBoxBanner, boxAutoDismiss) {
		if (showBoxBanner && boxAutoDismiss) {
			delay(3.seconds)
			showBoxBanner = false
		}
	}

	Box(
		modifier = modifier
			.fillMaxSize()
			.background(MaterialTheme.colorScheme.background)
	) {
		// Nội dung chính bên dưới
		Column(
			modifier = Modifier
				.fillMaxSize()
				.verticalScroll(rememberScrollState())
				.padding(innerPadding)
				.padding(horizontal = 16.dp, vertical = 16.dp),
			verticalArrangement = Arrangement.spacedBy(16.dp)
		) {
			Text(
				text = "Top Banner (Non-blocking)",
				style = MaterialTheme.typography.headlineSmall,
				fontWeight = FontWeight.Bold
			)
			Text(
				text = "Hiển thị banner fillMaxWidth ở top screen có slide animation, kiểm soát ẩn/hiện chủ động và vẫn thao tác được với UI bên dưới.",
				style = MaterialTheme.typography.bodyMedium,
				color = MaterialTheme.colorScheme.onSurfaceVariant
			)

			// --- Card Cách 1: Popup ---
			ControlSectionCard(
				title = "Cách 1: Popup (focusable = false)",
				description = "Tạo sub-window nổi trên cùng (kể cả trên các overlay khác), không chặn touch màn hình bên dưới.",
				isVisible = showPopupBanner,
				autoDismiss = popupAutoDismiss,
				onAutoDismissChange = { popupAutoDismiss = it },
				onShow = {
					showBoxBanner = false
					snackbarHostState.currentSnackbarData?.dismiss()
					showPopupBanner = true
				},
				onHide = { showPopupBanner = false }
			)

			// --- Card Cách 2: Root Box + AnimatedVisibility ---
			ControlSectionCard(
				title = "Cách 2: Root Box + AnimatedVisibility",
				description = "Đặt tại Alignment.TopCenter của root Box. Nhẹ, mượt, không tạo thêm Window mới.",
				isVisible = showBoxBanner,
				autoDismiss = boxAutoDismiss,
				onAutoDismissChange = { boxAutoDismiss = it },
				onShow = {
					showPopupBanner = false
					snackbarHostState.currentSnackbarData?.dismiss()
					showBoxBanner = true
				},
				onHide = { showBoxBanner = false }
			)

			// --- Card Cách 3: SnackbarHostState ở Top ---
			Card(
				modifier = Modifier.fillMaxWidth(),
				shape = RoundedCornerShape(16.dp),
				colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
			) {
				Column(
					modifier = Modifier.padding(16.dp),
					verticalArrangement = Arrangement.spacedBy(10.dp)
				) {
					Text(
						text = "Cách 3: Top SnackbarHostState",
						style = MaterialTheme.typography.titleMedium,
						fontWeight = FontWeight.SemiBold
					)
					Text(
						text = "Dùng SnackbarHostState quản lý queue, action và duration nhưng custom UI dạng banner fillMaxWidth trượt từ top.",
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant
					)
					Row(
						modifier = Modifier.fillMaxWidth(),
						horizontalArrangement = Arrangement.spacedBy(8.dp)
					) {
						Button(
							modifier = Modifier.weight(1f),
							onClick = {
								showPopupBanner = false
								showBoxBanner = false
								scope.launch {
									val result = snackbarHostState.showSnackbar(
										message = "Đã đồng bộ dữ liệu thành công (tự ẩn sau 4s).",
										actionLabel = "Hoàn tác",
										duration = SnackbarDuration.Short
									)
									lastSnackbarEvent = when (result) {
										SnackbarResult.ActionPerformed -> "Đã bấm Action: Hoàn tác"
										SnackbarResult.Dismissed -> "Banner đã đóng"
									}
								}
							}
						) {
							Text("Hiện (4s)")
						}
						Button(
							modifier = Modifier.weight(1f),
							onClick = {
								showPopupBanner = false
								showBoxBanner = false
								scope.launch {
									val result = snackbarHostState.showSnackbar(
										message = "Banner giữ nguyên (Indefinite) cho tới khi bạn bấm ẩn.",
										actionLabel = "Thử lại",
										duration = SnackbarDuration.Indefinite
									)
									lastSnackbarEvent = when (result) {
										SnackbarResult.ActionPerformed -> "Đã bấm Action: Thử lại"
										SnackbarResult.Dismissed -> "Banner đã đóng chủ động"
									}
								}
							}
						) {
							Text("Hiện (Giữ)")
						}
					}
					OutlinedButton(
						modifier = Modifier.fillMaxWidth(),
						onClick = { snackbarHostState.currentSnackbarData?.dismiss() }
					) {
						Text("Ẩn Snackbar Banner")
					}
					Text(
						text = "Trạng thái: $lastSnackbarEvent",
						style = MaterialTheme.typography.labelMedium,
						color = MaterialTheme.colorScheme.primary
					)
				}
			}

			// --- Card Cách 4: Global Top Banner (Xuyên suốt nhiều màn hình, từ :libs_compose) ---
			Card(
				modifier = Modifier.fillMaxWidth(),
				shape = RoundedCornerShape(16.dp),
				colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
			) {
				Column(
					modifier = Modifier.padding(16.dp),
					verticalArrangement = Arrangement.spacedBy(10.dp)
				) {
					Text(
						text = "Cách 4: Global Top Banner (Đa màn hình)",
						style = MaterialTheme.typography.titleMedium,
						fontWeight = FontWeight.SemiBold
					)
					Text(
						text = "Host đặt ở root Activity (GlobalTopBannerProvider trong :libs_compose). Dùng layout mặc định FullWidthBannerContent và tùy biến bằng nội dung, màu sắc, icon qua TopBannerData.",
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant
					)
					Row(
						modifier = Modifier.fillMaxWidth(),
						horizontalArrangement = Arrangement.spacedBy(8.dp)
					) {
						Button(
							modifier = Modifier.weight(1f),
							enabled = !globalBannerController.isVisible,
							onClick = {
								showPopupBanner = false
								showBoxBanner = false
								snackbarHostState.currentSnackbarData?.dismiss()
								globalBannerController.show(
									TopBannerData(
										title = "Cách 4 • Global Multi-Screen Banner",
										message = "Chuyển màn khác hoặc Back về Home, banner này vẫn hiển thị tới khi bạn bấm tắt.",
										containerColor = Color(0xFF4E7E68),
										contentColor = Color.White,
										icon = Icons.Default.NotificationsActive,
										actionLabel = "Tắt",
										onActionClick = { globalBannerController.dismiss() },
//										durationMillis = 3000
									)
								)
							}
						) {
							Text("Hiện Global")
						}
						OutlinedButton(
							modifier = Modifier.weight(1f),
							enabled = globalBannerController.isVisible,
							onClick = { globalBannerController.dismiss() }
						) {
							Text("Ẩn Global")
						}
					}
					if (onNavigateOtherScreen != null) {
						OutlinedButton(
							modifier = Modifier.fillMaxWidth(),
							onClick = onNavigateOtherScreen
						) {
							Text("Mở màn hình khác (Test giữ banner)")
						}
					}
				}
			}

			HorizontalDivider()

			// --- Khu vực test tương tác bên dưới khi banner đang hiển thị ---
			Card(
				modifier = Modifier.fillMaxWidth(),
				shape = RoundedCornerShape(16.dp),
				colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f))
			) {
				Column(
					modifier = Modifier.padding(16.dp),
					verticalArrangement = Arrangement.spacedBy(12.dp)
				) {
					Text(
						text = "Khu vực test thao tác bên dưới",
						style = MaterialTheme.typography.titleMedium,
						fontWeight = FontWeight.SemiBold
					)
					Text(
						text = "Hãy bật bất kỳ banner nào ở trên rồi bấm nút, kéo slider, gõ text hoặc cuộn màn hình để kiểm chứng không bị chặn touch.",
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant
					)

					Row(
						modifier = Modifier.fillMaxWidth(),
						verticalAlignment = Alignment.CenterVertically,
						horizontalArrangement = Arrangement.SpaceBetween
					) {
						Text(
							text = "Bộ đếm click: $clickCounter",
							style = MaterialTheme.typography.titleMedium
						)
						Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
							OutlinedButton(onClick = { clickCounter-- }) { Text("-1") }
							Button(onClick = { clickCounter++ }) { Text("+1") }
						}
					}

					OutlinedTextField(
						value = inputText,
						onValueChange = { inputText = it },
						modifier = Modifier.fillMaxWidth(),
						label = { Text("Gõ thử khi banner đang mở") },
						singleLine = true
					)

					Row(
						modifier = Modifier.fillMaxWidth(),
						verticalAlignment = Alignment.CenterVertically,
						horizontalArrangement = Arrangement.SpaceBetween
					) {
						Text("Switch tương tác")
						Switch(checked = testSwitch, onCheckedChange = { testSwitch = it })
					}

					Column {
						Text("Slider: ${(sliderValue * 100).toInt()}%")
						Slider(
							value = sliderValue,
							onValueChange = { sliderValue = it }
						)
					}

					OutlinedButton(
						modifier = Modifier.fillMaxWidth(),
						onClick = { showTestDialog = true }
					) {
						Text("Mở AlertDialog (so sánh chặn window)")
					}
				}
			}

			Spacer(modifier = Modifier.height(24.dp))
		}

		// =========================================================================
		// 3 CÁCH HIỂN THỊ TOP BANNER FILL MAX WIDTH (từ :libs_compose)
		// =========================================================================

		// Cách 1: Popup (focusable = false)
		TopBannerPopup(visible = showPopupBanner) {
			FullWidthBannerContent(
				title = "Cách 1 • Popup Top Banner",
				message = "Đang dùng Popup(focusable = false). Bạn vẫn thao tác được phía dưới!",
				containerColor = Color(0xFF1E40AF),
				contentColor = Color.White,
				icon = Icons.Default.Notifications,
				topInsetPadding = statusBarTopPadding,
				actionLabel = "+1",
				onActionClick = { clickCounter++ },
				onDismiss = { showPopupBanner = false }
			)
		}

		// Cách 2: Root Box + AnimatedVisibility
		TopBannerOverlay(visible = showBoxBanner) {
			FullWidthBannerContent(
				title = "Cách 2 • Box Overlay Banner",
				message = "Đang dùng Box + AnimatedVisibility trượt từ top screen.",
				containerColor = Color(0xFF065F46),
				contentColor = Color.White,
				icon = Icons.Default.CheckCircle,
				topInsetPadding = statusBarTopPadding,
				actionLabel = "+1",
				onActionClick = { clickCounter++ },
				onDismiss = { showBoxBanner = false }
			)
		}

		// Cách 3: SnackbarHostState đặt ở Top
		TopSnackbarBannerHost(hostState = snackbarHostState) { data ->
			FullWidthBannerContent(
				title = "Cách 3 • Top Snackbar Banner",
				message = data.visuals.message,
				containerColor = Color(0xFF7C2D12),
				contentColor = Color.White,
				icon = Icons.Default.Info,
				topInsetPadding = statusBarTopPadding,
				actionLabel = data.visuals.actionLabel,
				onActionClick = { data.performAction() },
				onDismiss = { data.dismiss() }
			)
		}
	}

	if (showTestDialog) {
		AlertDialog(
			onDismissRequest = { showTestDialog = false },
			title = { Text("Dialog (Modal)") },
			text = { Text("Khác với các Top Banner trên, Dialog chặn tương tác với màn hình bên dưới.") },
			confirmButton = {
				TextButton(onClick = { showTestDialog = false }) {
					Text("Đóng")
				}
			}
		)
	}
}

@Composable
private fun ControlSectionCard(
	title: String,
	description: String,
	isVisible: Boolean,
	autoDismiss: Boolean,
	onAutoDismissChange: (Boolean) -> Unit,
	onShow: () -> Unit,
	onHide: () -> Unit
) {
	Card(
		modifier = Modifier.fillMaxWidth(),
		shape = RoundedCornerShape(16.dp),
		colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
	) {
		Column(
			modifier = Modifier.padding(16.dp),
			verticalArrangement = Arrangement.spacedBy(10.dp)
		) {
			Text(
				text = title,
				style = MaterialTheme.typography.titleMedium,
				fontWeight = FontWeight.SemiBold
			)
			Text(
				text = description,
				style = MaterialTheme.typography.bodySmall,
				color = MaterialTheme.colorScheme.onSurfaceVariant
			)
			Row(
				modifier = Modifier.fillMaxWidth(),
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.SpaceBetween
			) {
				Text(
					text = "Tự ẩn sau 3 giây",
					style = MaterialTheme.typography.bodyMedium
				)
				Switch(
					checked = autoDismiss,
					onCheckedChange = onAutoDismissChange
				)
			}
			Row(
				modifier = Modifier.fillMaxWidth(),
				horizontalArrangement = Arrangement.spacedBy(8.dp)
			) {
				Button(
					modifier = Modifier.weight(1f),
					onClick = onShow,
					enabled = !isVisible
				) {
					Text("Hiện Banner")
				}
				OutlinedButton(
					modifier = Modifier.weight(1f),
					onClick = onHide,
					enabled = isVisible
				) {
					Text("Ẩn Banner")
				}
			}
		}
	}
}

@Preview(name = "Top Banner Screen", showBackground = true)
@Composable
private fun TopBannerScreenPreview() {
	CommonComposeTheme {
		TopBannerScreen()
	}
}

@Preview(name = "Full Width Banner Variants", showBackground = true)
@Composable
private fun FullWidthBannerVariantsPreview() {
	CommonComposeTheme {
		Column(
			modifier = Modifier
				.fillMaxWidth()
				.padding(vertical = 12.dp),
			verticalArrangement = Arrangement.spacedBy(12.dp)
		) {
			FullWidthBannerContent(
				title = "Cách 1 • Popup Top Banner",
				message = "Đang dùng Popup(focusable = false). Bạn vẫn thao tác được phía dưới!",
				containerColor = Color(0xFF1E40AF),
				contentColor = Color.White,
				icon = Icons.Default.Notifications,
				topInsetPadding = 0.dp,
				actionLabel = "+1",
				onActionClick = {},
				onDismiss = {}
			)

			FullWidthBannerContent(
				title = "Cách 2 • Box Overlay Banner",
				message = "Đang dùng Box + AnimatedVisibility trượt từ top screen.",
				containerColor = Color(0xFF065F46),
				contentColor = Color.White,
				icon = Icons.Default.CheckCircle,
				topInsetPadding = 0.dp,
				actionLabel = "+1",
				onActionClick = {},
				onDismiss = {}
			)

			FullWidthBannerContent(
				title = "Cách 3 • Top Snackbar Banner",
				message = "Đã đồng bộ dữ liệu thành công (tự ẩn sau 4s).",
				containerColor = Color(0xFF7C2D12),
				contentColor = Color.White,
				icon = Icons.Default.Info,
				topInsetPadding = 0.dp,
				actionLabel = "Hoàn tác",
				onActionClick = {},
				onDismiss = {}
			)

			FullWidthBannerContent(
				title = "Cách 4 • Global Multi-Screen Banner",
				message = "Giữ nguyên xuyên suốt nhiều màn hình cho tới khi chủ động tắt.",
				containerColor = Color(0xFF6D28D9),
				contentColor = Color.White,
				icon = Icons.Default.NotificationsActive,
				topInsetPadding = 0.dp,
				actionLabel = "Tắt",
				onActionClick = {},
				onDismiss = {}
			)

			FullWidthBannerContent(
				title = "Banner không có nút Action",
				message = "Biến thể chỉ có nội dung và nút đóng kèm status bar inset.",
				containerColor = Color(0xFF374151),
				contentColor = Color.White,
				icon = Icons.Default.Info,
				topInsetPadding = 24.dp,
				onDismiss = {}
			)
		}
	}
}

@Preview(name = "Global Provider Preview", showBackground = true)
@Composable
private fun GlobalTopBannerProviderPreview() {
	CommonComposeTheme {
		val controller = remember {
			GlobalTopBannerController().apply {
				show(
					TopBannerData(
						title = "Global Multi-Screen Banner",
						message = "Tùy biến nội dung, màu sắc, icon và action qua TopBannerData.",
						containerColor = Color(0xFF0F766E),
						contentColor = Color.White,
						icon = Icons.Default.NotificationsActive,
						actionLabel = "Tắt",
						onActionClick = {}
					)
				)
			}
		}

		GlobalTopBannerProvider(controller = controller) {
			Box(
				modifier = Modifier
					.fillMaxSize()
					.background(MaterialTheme.colorScheme.background),
				contentAlignment = Alignment.Center
			) {
				Text("Nội dung ứng dụng bên dưới")
			}
		}
	}
}
