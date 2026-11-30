package fpa.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.FloatingActionButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

/** 把应用图标转成 Compose 可用的位图，供 Java 侧在后台线程调用。 */
fun Drawable.toImageBitmapSafe(): ImageBitmap? = try {
    if (this is BitmapDrawable && bitmap != null) {
        bitmap.asImageBitmap()
    } else {
        val w = intrinsicWidth.takeIf { it > 0 } ?: 96
        val h = intrinsicHeight.takeIf { it > 0 } ?: 96
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        setBounds(0, 0, w, h)
        draw(canvas)
        bmp.asImageBitmap()
    }
} catch (t: Throwable) {
    null
}

/**
 * Miuix 主界面：单一顶栏 + 单一纵向滚动列表 + Scaffold 悬浮操作区。
 */
@Composable
fun MainScreen(
    state: MainScreenState,
    callbacks: MainScreenCallbacks
) {
    val scrollBehavior = MiuixScrollBehavior()

    MiuixTheme(controller = remember { ThemeController(ColorSchemeMode.System) }) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = "FPA",
                    largeTitle = "FPA",
                    subtitle = "免 root Xposed 框架",
                    scrollBehavior = scrollBehavior
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = callbacks::onAddClick,
                    modifier = Modifier.semantics { contentDescription = "添加应用" }
                ) {
                    Text(
                        text = "＋",
                        style = MiuixTheme.textStyles.title2,
                        color = MiuixTheme.colorScheme.onPrimary
                    )
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding() + 16.dp
                )
            ) {
                item(key = "env-title") {
                    SmallTitle(text = "运行环境")
                }
                item(key = "env-card") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 12.dp),
                        onClick = callbacks::onShizukuClick
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Shizuku",
                                    style = MiuixTheme.textStyles.body1
                                )
                                Spacer(Modifier.width(2.dp))
                                Text(
                                    text = state.shizukuStatus.ifEmpty { "状态未知" },
                                    style = MiuixTheme.textStyles.footnote1,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                )
                            }
                            Text(
                                text = if (state.shizukuConnected) "已连接" else "未连接",
                                style = MiuixTheme.textStyles.subtitle,
                                color = if (state.shizukuConnected) {
                                    MiuixTheme.colorScheme.primary
                                } else {
                                    MiuixTheme.colorScheme.onSurfaceVariantSummary
                                }
                            )
                        }
                    }
                }

                item(key = "entry-title") {
                    SmallTitle(text = "常用入口")
                }
                item(key = "entry-card") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 12.dp)
                    ) {
                        ArrowPreference(
                            title = "模块仓库",
                            summary = "浏览并下载 Xposed 模块",
                            onClick = callbacks::onRepoClick
                        )
                        ArrowPreference(
                            title = "签名管理",
                            summary = "导入或选择重打包使用的签名",
                            onClick = callbacks::onSignClick
                        )
                        if (state.userManageVisible) {
                            ArrowPreference(
                                title = "用户管理",
                                summary = "管理多用户与工作资料作用域",
                                onClick = callbacks::onUserManageClick
                            )
                        }
                    }
                }

                item(key = "apps-title") {
                    SmallTitle(
                        text = if (state.apps.isEmpty()) "已处理应用" else "已处理应用 · ${state.apps.size}"
                    )
                }

                if (state.apps.isEmpty()) {
                    item(key = "apps-empty") {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .padding(bottom = 12.dp)
                        ) {
                            Text(
                                text = "还没有处理过的应用，点右下角「＋」开始。",
                                style = MiuixTheme.textStyles.footnote1,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
                            )
                        }
                    }
                }

                items(state.apps, key = { it.packageName }) { item ->
                    AppRow(item, callbacks)
                }
            }
        }
    }
}

@Composable
private fun AppRow(item: MainAppItem, callbacks: MainScreenCallbacks) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(bottom = 12.dp),
        onClick = { callbacks.onAppClick(item) },
        onLongPress = { callbacks.onAppLongClick(item) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (item.icon != null) {
                Image(
                    bitmap = item.icon,
                    contentDescription = null,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            } else {
                Spacer(Modifier.size(40.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = item.name,
                    style = MiuixTheme.textStyles.body1,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.versionName}  ·  ${item.packageName}",
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = item.hookCore,
                style = MiuixTheme.textStyles.footnote1,
                color = MiuixTheme.colorScheme.primary
            )
        }
    }
}

/** Java 侧创建 Compose 视图的入口，Activity 只持有一个 View。 */
fun createMainScreenView(
    context: android.content.Context,
    state: MainScreenState,
    callbacks: MainScreenCallbacks
): android.view.View {
    val composeView = androidx.compose.ui.platform.ComposeView(context)
    composeView.setViewCompositionStrategy(
        androidx.compose.ui.platform.ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
    )
    composeView.setContent { MainScreen(state, callbacks) }
    return composeView
}
