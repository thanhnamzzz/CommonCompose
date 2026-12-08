# TopBanner (`common.libs.compose.topBanner`)

Bộ component Jetpack Compose hiển thị thông báo dạng banner `fillMaxWidth` trượt từ đỉnh màn hình (giống Snackbar ở top screen), **không chặn thao tác với UI bên dưới**, hỗ trợ kiểm soát ẩn/hiện chủ động và giữ xuyên suốt nhiều màn hình.

## Tính năng chính

- Hiển thị dạng banner tràn chiều ngang (`fillMaxWidth`) với layout mặc định `FullWidthBannerContent`, tự động hỗ trợ `statusBars` inset cho màn hình edge-to-edge.
- Tùy biến nhanh qua `TopBannerData`: tiêu đề, nội dung, màu nền, màu chữ/icon, icon (`ImageVector` hoặc `@DrawableRes`), nút action và thời gian tự ẩn.
- Hiệu ứng trượt mượt từ trên xuống (`slideInVertically` / `slideOutVertically`), có thể tùy chỉnh `enter` / `exit`.
- **Non-blocking**: người dùng vẫn bấm, cuộn, nhập liệu bình thường ở màn hình bên dưới khi banner đang mở.
- **Vuốt lên để đóng (Swipe up to dismiss)**: hỗ trợ kéo banner lên trên để đóng trực tiếp, tự đàn hồi lại nếu chưa vượt ngưỡng (có thể tắt qua `swipeToDismissEnabled = false`).
- **Global Multi-Screen**: giữ nguyên banner khi chuyển qua lại giữa nhiều màn hình cho tới khi chủ động gọi `dismiss()`.

---

## Thành phần trong package

| File | Thành phần chính | Vai trò |
| --- | --- | --- |
| `TopBannerData.kt` | `TopBannerData` | Model cấu hình nội dung, màu sắc, icon, action và `durationMillis`. |
| `TopBannerController.kt` | `GlobalTopBannerController`, `LocalGlobalTopBannerController`, `rememberGlobalTopBannerController` | Quản lý trạng thái hiển thị (`show`, `dismiss`, `isVisible`) và cung cấp qua `CompositionLocal`. |
| `TopBannerHost.kt` | `GlobalTopBannerProvider`, `TopBannerPopup`, `TopBannerOverlay`, `TopSnackbarBannerHost` | Các host hiển thị banner ở cấp toàn app hoặc cục bộ từng màn hình. |
| `TopBannerView.kt` | `FullWidthBannerContent` | Layout mặc định dạng banner `fillMaxWidth` kèm icon, nội dung, nút action và nút đóng. |

---

## 1. Global Top Banner (Xuyên suốt nhiều màn hình)

### Bước 1: Bọc `GlobalTopBannerProvider` ở root Activity / App

Đặt `GlobalTopBannerProvider` bên ngoài `Scaffold` / `NavDisplay` để banner không bị hủy khi điều hướng giữa các màn hình.

```kotlin
setContent {
	CommonComposeTheme {
		GlobalTopBannerProvider(
			usePopup = false // true nếu muốn render qua Popup(focusable = false)
		) {
			Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
				AppNavigation(innerPadding)
			}
		}
	}
}
```

### Bước 2: Hiển thị và tùy biến nội dung, màu, icon từ bất kỳ màn hình nào

```kotlin
@Composable
fun AnyScreen() {
	val bannerController = LocalGlobalTopBannerController.current

	// Hiện banner và giữ nguyên qua các màn hình cho tới khi chủ động tắt
	Button(
		onClick = {
			bannerController.show(
				TopBannerData(
					title = "Đang đồng bộ dữ liệu",
					message = "Bạn vẫn có thể thao tác và chuyển màn hình bình thường.",
					containerColor = Color(0xFF6D28D9),
					contentColor = Color.White,
					iconRes = common.libs.compose.R.drawable.outline_info_24, // hoặc icon = Icons.Default.Info
					actionLabel = "Tắt",
					onActionClick = { bannerController.dismiss() },
					durationMillis = null // null = không tự ẩn
				)
			)
		}
	) {
		Text("Hiện Global Banner")
	}

	// Hiện banner tự ẩn sau 3 giây với màu và icon khác
	Button(
		onClick = {
			bannerController.show(
				TopBannerData(
					title = "Thành công",
					message = "Dữ liệu đã được lưu (tự ẩn sau 3 giây).",
					containerColor = Color(0xFF065F46),
					contentColor = Color.White,
					iconRes = common.libs.compose.R.drawable.baseline_check_circle_24,
					durationMillis = 3000L
				)
			)
		}
	) {
		Text("Hiện (3s)")
	}

	// Chủ động ẩn từ bất kỳ màn hình nào
	if (bannerController.isVisible) {
		OutlinedButton(onClick = { bannerController.dismiss() }) {
			Text("Ẩn Banner")
		}
	}
}
```

---

## 2. Dùng cục bộ trong từng màn hình

Nếu chỉ cần hiển thị trong phạm vi 1 màn hình cụ thể, bạn có thể dùng trực tiếp `FullWidthBannerContent` cùng 1 trong 3 host sau:

### Cách A: `TopBannerPopup` (Popup `focusable = false`)

```kotlin
var visible by remember { mutableStateOf(false) }
val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

TopBannerPopup(visible = visible) {
	FullWidthBannerContent(
		title = "Thông báo",
		message = "Hiển thị bằng Popup(focusable = false).",
		containerColor = Color(0xFF1E40AF),
		contentColor = Color.White,
		iconRes = common.libs.compose.R.drawable.outline_info_24,
		topInsetPadding = topInset,
		onDismiss = { visible = false }
	)
}
```

### Cách B: `TopBannerOverlay` (Đặt trong `Box`)

```kotlin
var visible by remember { mutableStateOf(false) }
val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

Box(modifier = Modifier.fillMaxSize()) {
	ScreenContent()

	TopBannerOverlay(visible = visible) {
		FullWidthBannerContent(
			title = "Thông báo",
			message = "Hiển thị bằng Box + AnimatedVisibility.",
			containerColor = Color(0xFF065F46),
			contentColor = Color.White,
			iconRes = common.libs.compose.R.drawable.baseline_check_circle_24,
			topInsetPadding = topInset,
			onDismiss = { visible = false }
		)
	}
}
```

### Cách C: `TopSnackbarBannerHost` (Hỗ trợ queue & action từ `SnackbarHostState`)

```kotlin
val snackbarHostState = remember { SnackbarHostState() }
val scope = rememberCoroutineScope()
val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

Box(modifier = Modifier.fillMaxSize()) {
	Button(
		onClick = {
			scope.launch {
				snackbarHostState.showSnackbar(
					message = "Đã lưu thay đổi",
					actionLabel = "Hoàn tác",
					duration = SnackbarDuration.Short // hoặc SnackbarDuration.Indefinite
				)
			}
		}
	) {
		Text("Hiện Snackbar Banner")
	}

	TopSnackbarBannerHost(hostState = snackbarHostState) { data ->
		FullWidthBannerContent(
			title = "Thông báo",
			message = data.visuals.message,
			containerColor = Color(0xFF7C2D12),
			contentColor = Color.White,
			iconRes = common.libs.compose.R.drawable.outline_info_24,
			topInsetPadding = topInset,
			actionLabel = data.visuals.actionLabel,
			onActionClick = { data.performAction() },
			onDismiss = { data.dismiss() }
		)
	}
}
```

---

## Tham khảo thuộc tính `TopBannerData`

| Thuộc tính | Kiểu | Mặc định | Mô tả |
| --- | --- | --- | --- |
| `title` | `String` | `""` | Tiêu đề banner (ẩn nếu rỗng). |
| `message` | `String` | `""` | Nội dung mô tả (ẩn nếu rỗng). |
| `containerColor` | `Color` | `Color(0xFF6D28D9)` | Màu nền banner. |
| `contentColor` | `Color` | `Color.White` | Màu chữ và icon. |
| `icon` | `ImageVector?` | `null` | Icon dạng `ImageVector` (ưu tiên nếu khác `null`). |
| `iconRes` | `@DrawableRes Int?` | `null` | Icon dạng drawable resource (dùng khi `icon == null`). |
| `closeIcon` | `ImageVector?` | `null` | Icon đóng dạng `ImageVector` (ưu tiên nếu khác `null`). |
| `closeIconRes` | `@DrawableRes Int?` | `null` | Icon đóng dạng drawable resource (mặc định `baseline_close_24` nếu cả `closeIcon` và `closeIconRes` đều `null`). |
| `showCloseIcon` | `Boolean` | `true` | Có hiển thị nút đóng hay không. |
| `swipeToDismissEnabled` | `Boolean` | `true` | Có cho phép vuốt lên để đóng banner hay không. |
| `actionLabel` | `String?` | `null` | Nhãn nút action (ẩn nếu `null` hoặc `onActionClick == null`). |
| `onActionClick` | `(() -> Unit)?` | `null` | Callback khi nhấn nút action. |
| `durationMillis` | `Long?` | `null` | Thời gian tự ẩn (ms). `null` sẽ giữ tới khi gọi `dismiss()`. |
| `id` | `Long` | `System.nanoTime()` | Key phân biệt các lần show liên tiếp để reset timer. |

---

## Lưu ý

- **Icon**: Có thể truyền `icon` (`ImageVector`) hoặc `iconRes` (`@DrawableRes`). Nếu cả hai đều `null` thì banner hiển thị gọn không có icon bên trái.
- **`usePopup = false` vs `usePopup = true`**:
  - `false` (mặc định): render bằng `TopBannerOverlay` trên root `Box`, nhẹ, không tạo thêm Window, chuyển màn mượt.
  - `true`: render bằng `TopBannerPopup` (`focusable = false`), tạo sub-window nổi phía trên các lớp UI thông thường.
- **Tùy chỉnh hiệu ứng**: truyền `enter` và `exit` vào `GlobalTopBannerProvider`, `TopBannerPopup`, `TopBannerOverlay` hoặc `TopSnackbarBannerHost` để thay thế `DefaultTopBannerEnter` / `DefaultTopBannerExit`.
