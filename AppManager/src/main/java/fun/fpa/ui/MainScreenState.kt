package fun.fpa.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap

/**
 * 主界面单个已处理应用的展示数据，由 Java 侧在后台线程构造好后投递到 Compose。
 */
data class MainAppItem(
    val packageName: String,
    val name: String,
    val versionName: String,
    val versionCode: Long,
    val patchedVersionCode: Long,
    val hookCore: String,
    val apkPath: String,
    val splitPaths: List<String>,
    val icon: ImageBitmap?
)

/**
 * 主界面的可观察状态容器，Java 侧只通过它驱动 UI，不再直接操作 View。
 */
class MainScreenState {
    val apps = mutableStateListOf<MainAppItem>()

    /** Shizuku 状态文案，例如“已连接 / 未授权 / 未安装”。 */
    var shizukuStatus by mutableStateOf("")
    var shizukuConnected by mutableStateOf(false)
    var userManageVisible by mutableStateOf(false)

    fun replaceApps(newApps: List<MainAppItem>) {
        apps.clear()
        apps.addAll(newApps)
    }
}

/**
 * 主界面交互回调，具体实现留在 MainActivity 的 Java 逻辑中。
 */
interface MainScreenCallbacks {
    fun onShizukuClick()
    fun onAddClick()
    fun onRepoClick()
    fun onSignClick()
    fun onUserManageClick()
    fun onAppClick(item: MainAppItem)
    fun onAppLongClick(item: MainAppItem)
}
