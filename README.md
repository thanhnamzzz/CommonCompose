[![](https://jitpack.io/v/thanhnamzzz/CommonCompose.svg)](https://jitpack.io/#thanhnamzzz/CommonCompose)

# Download
#### Gradle:

```gradle
repositories {
  mavenCentral()
  maven { url 'https://jitpack.io' }
}

dependencies {
  implementation 'com.github.thanhnamzzz:CommonCompose:last-version'
}
```
#### Similar [`Commons`](https://github.com/thanhnamzzz/Commons.git)


### Version 3.3
- Tích hợp thư viện [`Commons`](https://github.com/thanhnamzzz/Commons.git) và gỡ bỏ các hàm tiện ích/extension bị trùng lặp giữa hai thư viện (`Helper`, `TimeHelper`, `VersionHelper`, `ClipboardFunction`, `ContextFunction`, `CoroutineFunction`, `PermissionSetting`, `Sort`, một phần `Window`)


### Version 3.4
- Gỡ bỏ các component `LiquidGlass` tích hợp sẵn (`LiquidContainer`, `LiquidBottomTabs`, `LiquidButton`, `LiquidSlider`, `LiquidToggle`, ...) và dependency `backdrop` / `capsule` khỏi thư viện — từ phiên bản này khuyến nghị sử dụng trực tiếp thư viện chính chủ [`AndroidLiquidGlass`](https://github.com/Kyant0/AndroidLiquidGlass) của `Kyant0`


### Version 3.5
- Thêm bộ component `TopBanner` (`common.libs.compose.topBanner`) hiển thị thông báo dạng banner `fillMaxWidth` trượt từ đỉnh màn hình, không chặn thao tác UI bên dưới, hỗ trợ vuốt lên để đóng và giữ xuyên suốt nhiều màn hình qua `GlobalTopBannerProvider` / `LocalGlobalTopBannerController` (xem hướng dẫn tại [`Guide.md`](libs_compose/src/main/java/common/libs/compose/topBanner/Guide.md))
- Nâng `minSdk` của thư viện từ `23` lên `24`


### Version 3.6
- Thêm `BaseComponentActivity` hỗ trợ quản lý hướng màn hình (orientation) tự động theo kích thước thiết bị (áp dụng `phoneOrientation` trên điện thoại và cho phép xoay tự do trên màn hình lớn / tablet từ `600dp` trở lên, hỗ trợ `isLargeScreen` và tuỳ chỉnh `largeScreenMinDp`)
- Sửa lỗi tương thích Kotlin `2.5.0` trong `ShimmerEffect`

