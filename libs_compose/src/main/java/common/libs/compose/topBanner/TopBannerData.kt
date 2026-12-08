package common.libs.compose.topBanner

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Dữ liệu hiển thị cho TopBanner.
 *
 * @property title Tiêu đề hiển thị trên banner.
 * @property message Nội dung mô tả hiển thị trên banner.
 * @property containerColor Màu nền của layout mặc định.
 * @property contentColor Màu chữ và icon của layout mặc định.
 * @property icon Icon dạng [ImageVector] (ưu tiên dùng nếu khác null).
 * @property iconRes Icon dạng drawable resource (dùng nếu [icon] là null).
 * @property closeIcon Icon đóng dạng [ImageVector] (ưu tiên dùng nếu khác null).
 * @property closeIconRes Icon đóng dạng drawable resource (nếu cả [closeIcon] và [closeIconRes] đều null sẽ dùng icon đóng mặc định).
 * @property showCloseIcon Có hiển thị nút đóng ở bên phải hay không (mặc định là `true`).
 * @property swipeToDismissEnabled Có cho phép vuốt lên để đóng banner hay không (mặc định là `true`).
 * @property actionLabel Nhãn nút hành động tùy chọn (null sẽ ẩn nút).
 * @property onActionClick Callback khi nhấn nút hành động.
 * @property durationMillis Thời gian tự ẩn (ms). Nếu null, banner sẽ hiển thị tới khi chủ động gọi dismiss().
 * @property id Định danh duy nhất cho mỗi lần hiển thị để reset timer/animation khi show liên tiếp.
 */
@Immutable
data class TopBannerData(
	val title: String = "",
	val message: String = "",
	val containerColor: Color = Color(0xFF6D28D9),
	val contentColor: Color = Color.White,
	val icon: ImageVector? = null,
	@param:DrawableRes val iconRes: Int? = null,
	val closeIcon: ImageVector? = null,
	@param:DrawableRes val closeIconRes: Int? = null,
	val showCloseIcon: Boolean = true,
	val swipeToDismissEnabled: Boolean = true,
	val actionLabel: String? = null,
	val onActionClick: (() -> Unit)? = null,
	val durationMillis: Long? = null,
	val id: Long = System.nanoTime()
)
