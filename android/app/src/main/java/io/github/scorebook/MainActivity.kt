@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class)

package io.github.scorebook

import android.app.Activity
import android.graphics.Bitmap
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberDatePickerState
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.FloatingActionButton as MiuixFloatingActionButton
import top.yukonga.miuix.kmp.basic.NavigationBar as MiuixNavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem as MiuixNavigationBarItem
import top.yukonga.miuix.kmp.basic.NumberPicker as MiuixNumberPicker
import top.yukonga.miuix.kmp.basic.TextField as MiuixTextField
import top.yukonga.miuix.kmp.overlay.OverlayDialog as MiuixOverlayDialog
import top.yukonga.miuix.kmp.theme.LocalContentColor as MiuixLocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.TimeZone

internal data class AccentSpec(val lp: Long, val lc: Long, val loc: Long, val dp: Long, val dc: Long, val doc: Long)

internal val ACCENT_SPECS: Map<String, AccentSpec> = mapOf(
    "purple" to AccentSpec(0xFF6750A4, 0xFFEADDFF, 0xFF21005D, 0xFFD0BCFF, 0xFF4F378B, 0xFFEADDFF),
    "blue" to AccentSpec(0xFF415F91, 0xFFD3E3FD, 0xFF001B3F, 0xFFA9C7FF, 0xFF284777, 0xFFD3E3FD),
    "green" to AccentSpec(0xFF3F6B4F, 0xFFB0F1C2, 0xFF00210E, 0xFF95D5A8, 0xFF274F35, 0xFFB0F1C2),
    "orange" to AccentSpec(0xFF8B5000, 0xFFFFDCC2, 0xFF2D1600, 0xFFFFB870, 0xFF6F3A00, 0xFFFFDCC2),
    "pink" to AccentSpec(0xFF9C4A6B, 0xFFFFD9E2, 0xFF3E001D, 0xFFFFB1C9, 0xFF7D2A4B, 0xFFFFD9E2)
)

private fun accentPreview(a: String): Long = ACCENT_SPECS[a]?.lp ?: 0xFF6750A4

internal fun schemeFor(accent: String, dark: Boolean) = run {
    val s = ACCENT_SPECS[accent] ?: ACCENT_SPECS["purple"]!!
    if (dark) darkColorScheme(
        primary = Color(s.dp), onPrimary = Color(0xFF381E72), primaryContainer = Color(s.dc), onPrimaryContainer = Color(s.doc),
        secondaryContainer = Color(0xFF4A4458), onSecondaryContainer = Color(0xFFE8DEF8),
        background = Color(0xFF141218), onBackground = Color(0xFFE6E0E9), surface = Color(0xFF141218), onSurface = Color(0xFFE6E0E9),
        surfaceVariant = Color(0xFF49454F), onSurfaceVariant = Color(0xFFCAC4D0), outline = Color(0xFF938F99), outlineVariant = Color(0xFF49454F),
        surfaceContainerLow = Color(0xFF1D1B20), surfaceContainer = Color(0xFF211F26), surfaceContainerHigh = Color(0xFF2B2930), surfaceContainerHighest = Color(0xFF36343B),
        error = Color(0xFFFFB4AB), onError = Color(0xFF690005)
    ) else lightColorScheme(
        primary = Color(s.lp), onPrimary = Color.White, primaryContainer = Color(s.lc), onPrimaryContainer = Color(s.loc),
        secondaryContainer = Color(0xFFE8DEF8), onSecondaryContainer = Color(0xFF1D192B),
        background = Color(0xFFFEF7FF), onBackground = Color(0xFF1D1B20), surface = Color(0xFFFEF7FF), onSurface = Color(0xFF1D1B20),
        surfaceVariant = Color(0xFFE7E0EC), onSurfaceVariant = Color(0xFF49454F), outline = Color(0xFF79747E), outlineVariant = Color(0xFFCAC4D0),
        surfaceContainerLow = Color(0xFFF7F2FA), surfaceContainer = Color(0xFFF3EDF7), surfaceContainerHigh = Color(0xFFECE6F0), surfaceContainerHighest = Color(0xFFE6E0E9),
        error = Color(0xFFB3261E), onError = Color.White
    )
}

@Composable
fun ScorebookTheme(repo: Repo, content: @Composable () -> Unit) {
    val dark = when (repo.theme) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme()
    }
    val view = LocalView.current
    SideEffect {
        var c: Context? = view.context
        var act: Activity? = null
        while (c != null) {
            if (c is Activity) { act = c; break }
            c = (c as? ContextWrapper)?.baseContext
        }
        if (act != null) {
            val controller = WindowCompat.getInsetsController(act.window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
            act.window.statusBarColor = android.graphics.Color.TRANSPARENT
            act.window.navigationBarColor = android.graphics.Color.TRANSPARENT
            if (android.os.Build.VERSION.SDK_INT >= 29) act.window.isNavigationBarContrastEnforced = false
        }
    }
    val style = uiStyleOf(repo.uiStyle)
    val scheme = sbColorScheme(repo.accent, dark, style)
    val miuixColors = remember(repo.accent, dark, style) {
        if (style == UiStyle.Miuix) miuixColorsFrom(repo.accent, dark) else null
    }
    CompositionLocalProvider(LocalUiStyle provides style) {
        MaterialTheme(
            colorScheme = scheme,
            shapes = Shapes(small = RoundedCornerShape(12.dp), medium = RoundedCornerShape(18.dp), large = RoundedCornerShape(28.dp))
        ) {
            if (miuixColors != null) {
                MiuixTheme(colors = miuixColors) {
                    CompositionLocalProvider(
                        androidx.compose.material3.LocalContentColor provides scheme.onBackground,
                        MiuixLocalContentColor provides miuixColors.onBackground
                    ) { content() }
                }
            } else {
                CompositionLocalProvider(
                    androidx.compose.material3.LocalContentColor provides scheme.onBackground,
                    MiuixLocalContentColor provides scheme.onBackground
                ) { content() }
            }
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        )
        if (android.os.Build.VERSION.SDK_INT >= 29) window.isNavigationBarContrastEnforced = false
        setContent {
            val repo = remember { Repo(applicationContext) }
            ScorebookTheme(repo) { ScorebookApp(repo) }
        }
    }
}

fun typeLabel(repo: Repo, type: String): String = if (repo.lang != "en") type else when (type) {
    "模考" -> "Mock"
    "月考" -> "Monthly"
    "期中" -> "Midterm"
    "期末" -> "Final"
    "周测" -> "Weekly"
    "小测" -> "Quiz"
    "其他" -> "Other"
    else -> type
}

fun openUrl(ctx: Context, url: String) {
    if (url.isBlank()) return
    try {
        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
    }
}

fun subjectColor(hex: String): Color = try { Color(android.graphics.Color.parseColor(hex)) } catch (e: Exception) { Color(0xFF4F7CFF) }

@Composable
fun ScorebookApp(repo: Repo) {
    if (LocalUiStyle.current == UiStyle.Miuix) {
        CompositionLocalProvider(LocalEntryAnim provides false) { MiuixApp(repo) }
        return
    }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    var importDialog by remember { mutableStateOf(false) }
    var trendMode by remember { mutableIntStateOf(0) }
    var trendSubjectIndex by remember { mutableIntStateOf(0) }
    var rankSubjectId by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            try {
                ctx.contentResolver.openOutputStream(uri)?.use { it.write(repo.state.toJson().toByteArray(Charsets.UTF_8)) }
                repo.toast(repo.t("已导出备份", "Backup exported"))
            } catch (e: Exception) {
                repo.toast(repo.t("导出失败", "Export failed"))
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                val text = ctx.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                if (repo.importText(text ?: "")) repo.toast(repo.t("已导入备份", "Backup imported"))
                else repo.toast(repo.t("不是有效的备份文件", "Invalid backup file"))
            } catch (e: Exception) {
                repo.toast(repo.t("导入失败", "Import failed"))
            }
        }
    }

    LaunchedEffect(Unit) {
        if (repo.sync.autoPull && repo.sync.repo.isNotBlank() && repo.sync.token.isNotBlank()) {
            delay(700)
            repo.doPull(silent = true)
        }
    }
    LaunchedEffect(repo.autoCheck) {
        if (repo.autoCheck && !repo.updateCheckedOnce) {
            delay(1200)
            repo.checkUpdate(silent = true)
        }
    }
    BackHandler(enabled = repo.sub != null) {
        if (repo.sub == "entry" && repo.entryFromDetail) {
            repo.entryFromDetail = false
            repo.sub = "detail"
        } else {
            repo.sub = null
        }
    }

    val showBar = repo.sub == null
    val route = repo.sub ?: repo.tab
    RootScaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            AnimatedVisibility(
                visible = showBar,
                enter = slideInVertically(spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow)) { it } + fadeIn(tween(220)),
                exit = slideOutVertically(tween(220, easing = FastOutSlowInEasing)) { it } + fadeOut(tween(140))
            ) { BottomBar(repo) }
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = showBar,
                enter = scaleIn(spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMedium), initialScale = 0.4f) + fadeIn(tween(200)),
                exit = scaleOut(tween(180, easing = FastOutSlowInEasing), targetScale = 0.4f) + fadeOut(tween(120))
            ) {
                if (LocalUiStyle.current == UiStyle.Miuix) {
                    MiuixFloatingActionButton(
                        onClick = { repo.editingId = null; repo.entryFromDetail = false; repo.sub = "entry" },
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        CompositionLocalProvider(MiuixLocalContentColor provides MaterialTheme.colorScheme.onPrimaryContainer) {
                            Icon(Icons.Rounded.Add, contentDescription = repo.t("记一次考试", "Add exam"))
                        }
                    }
                } else {
                    FloatingActionButton(
                        onClick = { repo.editingId = null; repo.entryFromDetail = false; repo.sub = "entry" },
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        shape = RoundedCornerShape(18.dp)
                    ) { Icon(Icons.Rounded.Add, contentDescription = repo.t("记一次考试", "Add exam")) }
                }
            }
        }
    ) { pad ->
        Box(Modifier.fillMaxSize().padding(pad)) {
            AnimatedContent(
                targetState = route,
                transitionSpec = {
                    val subRoutes = setOf("settings", "about", "credits", "sync", "entry", "ranks", "detail")
                    val fromSub = initialState in subRoutes
                    val toSub = targetState in subRoutes
                    val backSub = (initialState to targetState) in setOf(
                        "about" to "settings",
                        "credits" to "about",
                        "entry" to "detail"
                    )
                    val incoming = slideInHorizontally(tween(360, easing = FastOutSlowInEasing)) { it / 3 } + fadeIn(tween(240))
                    val incomingFromLeft = slideInHorizontally(tween(320, easing = FastOutSlowInEasing)) { -it / 10 } + fadeIn(tween(240))
                    val incomingFade = fadeIn(tween(220, easing = FastOutSlowInEasing))
                    val outgoingLeft = slideOutHorizontally(tween(280, easing = FastOutSlowInEasing)) { -it / 10 } + fadeOut(tween(180))
                    val outgoingRight = slideOutHorizontally(tween(300, easing = FastOutSlowInEasing)) { it / 3 } + fadeOut(tween(180))
                    when {
                        // Opening a sub-page from a tab: slide in from the right, old page drifts left and fades.
                        toSub && !fromSub -> incoming togetherWith outgoingLeft
                        // Leaving sub-pages straight back to a tab: sub-page slides out to the right, tab only fades in.
                        fromSub && !toSub -> incomingFade togetherWith outgoingRight
                        // Going back to the parent sub-page: current page slides out right, parent eases back from the left.
                        fromSub && toSub && backSub -> incomingFromLeft togetherWith outgoingRight
                        // Opening another sub-page from a sub-page.
                        fromSub && toSub -> incoming togetherWith outgoingLeft
                        // Tab-to-tab switch keeps the vertical fade/slide transition.
                        else -> (fadeIn(tween(320, easing = FastOutSlowInEasing)) + slideInVertically(tween(380, easing = FastOutSlowInEasing)) { it / 16 } + scaleIn(tween(380, easing = FastOutSlowInEasing), initialScale = 0.97f)) togetherWith
                            (fadeOut(tween(150)) + slideOutVertically(tween(240, easing = FastOutSlowInEasing)) { -it / 24 } + scaleOut(tween(240, easing = FastOutSlowInEasing), targetScale = 0.985f))
                    }
                },
                label = "page"
            ) { r ->
                val isSubPage = r in setOf("settings", "about", "credits", "sync", "entry", "ranks", "detail")
                CompositionLocalProvider(LocalEntryAnim provides !isSubPage) {
                when (r) {
                    "home" -> HomeScreen(repo, onNew = { repo.editingId = null; repo.entryFromDetail = false; repo.sub = "entry" }, onDetail = { id -> repo.detailId = id; repo.sub = "detail" })
                    "records" -> RecordsScreen(repo) { id -> repo.detailId = id; repo.sub = "detail" }
                    "detail" -> DetailScreen(repo) { id -> repo.editingId = id; repo.entryFromDetail = true; repo.sub = "entry" }
                    "trend" -> TrendScreen(repo, trendMode, { trendMode = it }, trendSubjectIndex, { trendSubjectIndex = it }) { sid ->
                        rankSubjectId = sid
                        repo.sub = "ranks"
                    }
                    "stats" -> StatsScreen(repo)
                    "me" -> MineScreen(
                        repo,
                        onExport = { exportLauncher.launch("scorebook-backup-" + today() + ".json") },
                        onImport = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                        onPasteImport = { importDialog = true },
                        onCopy = {
                            clipboard.setText(AnnotatedString(repo.state.toJson()))
                            repo.toast(repo.t("已复制备份文本", "Backup text copied"))
                        },
                        onPaste = {
                            val t = clipboard.getText()?.text ?: ""
                            if (repo.importText(t)) repo.toast(repo.t("已导入备份", "Backup imported"))
                            else repo.toast(repo.t("剪贴板里没有有效的备份文本", "No valid backup text in clipboard"))
                        }
                    )
                    "settings" -> SettingsScreen(repo)
                    "about" -> AboutScreen(repo)
                    "credits" -> CreditsScreen(repo)
                    "sync" -> SyncScreen(repo)
                    "entry" -> EntryScreen(repo)
                    "ranks" -> RankScreen(repo, rankSubjectId)
                }
                }
            }
        }
        if (importDialog) PasteImportDialog(repo) { importDialog = false }
        ConflictDialog(repo)
    }
}

// ---------- shared components ----------

// Sub-pages slide in from the right; they must not stack a second bottom-up entrance on top.
val LocalEntryAnim = staticCompositionLocalOf { true }

@Composable
fun AppearIn(index: Int = 0, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    if (!LocalEntryAnim.current) {
        Box(modifier) { content() }
        return
    }
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (index > 0) delay((index.coerceAtMost(10) * 45).toLong())
        shown = true
    }
    val a by animateFloatAsState(if (shown) 1f else 0f, tween(360, easing = FastOutSlowInEasing), label = "appearA")
    val dy by animateFloatAsState(if (shown) 0f else 28f, spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow), label = "appearY")
    Box(modifier.graphicsLayer { alpha = a; translationY = dy * density }) { content() }
}

@Composable
fun BottomBar(repo: Repo) {
    val tabs = listOf(
        Triple("home", repo.t("首页", "Home"), Icons.Rounded.Home),
        Triple("records", repo.t("记录", "Records"), Icons.Rounded.FormatListBulleted),
        Triple("trend", repo.t("趋势", "Trends"), Icons.Rounded.ShowChart),
        Triple("stats", repo.t("统计", "Stats"), Icons.Rounded.BarChart),
        Triple("me", repo.t("我的", "Me"), Icons.Rounded.Person)
    )
    val count = tabs.size
    val selectedIdx = tabs.indexOfFirst { it.first == repo.tab }.let { if (it < 0) 0 else it }
    if (LocalUiStyle.current == UiStyle.Miuix) {
        Box(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).navigationBarsPadding()) {
            MiuixNavigationBar(color = MaterialTheme.colorScheme.surface, showDivider = true, defaultWindowInsetsPadding = false) {
                tabs.forEach { (id, label, icon) ->
                    MiuixNavigationBarItem(
                        selected = repo.tab == id,
                        onClick = { repo.tab = id; repo.sub = null; repo.entryFromDetail = false },
                        icon = icon,
                        label = label
                    )
                }
            }
        }
        return
    }
    BoxWithConstraints(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer).navigationBarsPadding()
    ) {
        val itemW = maxWidth / count
        val targetX = itemW * selectedIdx + (itemW - 64.dp) / 2
        val indicatorX by animateDpAsState(
            targetValue = targetX,
            animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow),
            label = "navIndicatorX"
        )
        val indicatorW by animateDpAsState(
            targetValue = 64.dp,
            animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow),
            label = "navIndicatorW"
        )
        Box(
            Modifier.offset(x = indicatorX, y = 12.dp).size(indicatorW, 32.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
        )
        NavigationBar(containerColor = Color.Transparent, windowInsets = WindowInsets(0, 0, 0, 0)) {
            tabs.forEach { (id, label, icon) ->
                val selected = repo.tab == id
                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.14f else 1f,
                    animationSpec = spring(dampingRatio = 0.38f, stiffness = Spring.StiffnessMedium),
                    label = "navIconScale"
                )
                NavigationBarItem(
                    selected = selected,
                    onClick = { repo.tab = id; repo.sub = null; repo.entryFromDetail = false },
                    icon = { Icon(icon, contentDescription = label, modifier = Modifier.graphicsLayer { scaleX = iconScale; scaleY = iconScale }) },
                    label = { Text(label, maxLines = 1, softWrap = false, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal) },
                    alwaysShowLabel = true,
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent,
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.onSurface,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}

@Composable
fun PageHead(title: String, subtitle: String? = null, trailing: (@Composable () -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        trailing?.invoke()
    }
}

@Composable
fun SubHead(title: String, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = null) }
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun SBCard(modifier: Modifier = Modifier, animate: Boolean = true, content: @Composable () -> Unit) {
    val entryAnim = animate && LocalEntryAnim.current
    var shown by remember { mutableStateOf(!entryAnim) }
    LaunchedEffect(entryAnim) { if (entryAnim) shown = true }
    val a by animateFloatAsState(if (shown) 1f else 0f, tween(380, easing = FastOutSlowInEasing), label = "cardA")
    val dy by animateFloatAsState(if (shown) 0f else 24f, spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow), label = "cardY")
    val cardMod = modifier.fillMaxWidth().graphicsLayer { alpha = a; translationY = dy * density }
    if (LocalUiStyle.current == UiStyle.Miuix) {
        MiuixCard(modifier = cardMod) {
            Column(Modifier.padding(16.dp)) { content() }
        }
    } else {
        Card(
            modifier = cardMod,
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            Column(Modifier.padding(16.dp)) { content() }
        }
    }
}

@Composable
fun SBButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
    enabled: Boolean = true,
    danger: Boolean = false,
    icon: ImageVector? = null
) {
    if (LocalUiStyle.current == UiStyle.Miuix) {
        val cs = MiuixTheme.colorScheme
        MiuixButton(
            onClick = onClick,
            modifier = modifier.height(48.dp),
            enabled = enabled,
            cornerRadius = 16.dp,
            colors = if (primary) MiuixButtonDefaults.buttonColorsPrimary()
            else MiuixButtonDefaults.buttonColors(
                color = if (danger) cs.errorContainer else cs.secondaryVariant,
                contentColor = if (danger) cs.error else cs.primary
            ),
            insideMargin = PaddingValues(horizontal = 16.dp, vertical = 0.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(text, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
        }
        return
    }
    if (primary) {
        Button(onClick = onClick, modifier = modifier.height(48.dp), enabled = enabled, shape = RoundedCornerShape(24.dp)) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(text, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    } else {
        OutlinedButton(
            onClick = onClick, modifier = modifier.height(48.dp), enabled = enabled, shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(text, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun SBField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    numeric: Boolean = false,
    password: Boolean = false,
    singleLine: Boolean = true,
    maxLines: Int = 1,
    trailing: (@Composable () -> Unit)? = null
) {
    var hide by remember { mutableStateOf(true) }
    if (LocalUiStyle.current == UiStyle.Miuix) {
        MiuixTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            label = label,
            useLabelAsPlaceholder = true,
            singleLine = singleLine,
            maxLines = maxLines,
            keyboardOptions = if (numeric) KeyboardOptions(keyboardType = KeyboardType.Decimal) else KeyboardOptions.Default,
            visualTransformation = if (password && hide) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = when {
                password -> {
                    {
                        IconButton(onClick = { hide = !hide }) {
                            Icon(if (hide) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff, contentDescription = null)
                        }
                    }
                }
                trailing != null -> trailing
                else -> null
            }
        )
        return
    }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = placeholder?.let { p -> { Text(p) } },
        modifier = modifier,
        singleLine = singleLine,
        maxLines = maxLines,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = if (numeric) KeyboardOptions(keyboardType = KeyboardType.Decimal) else KeyboardOptions.Default,
        visualTransformation = if (password && hide) PasswordVisualTransformation() else VisualTransformation.None,
        trailingIcon = when {
            password -> {
                {
                    IconButton(onClick = { hide = !hide }) {
                        Icon(if (hide) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff, contentDescription = null)
                    }
                }
            }
            trailing != null -> trailing
            else -> null
        }
    )
}

@Composable
fun Chip(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val bg by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        tween(260, easing = FastOutSlowInEasing), label = "chipBg"
    )
    val fg by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        tween(260, easing = FastOutSlowInEasing), label = "chipFg"
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.96f,
        animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium),
        label = "chipScale"
    )
    Box(
        modifier.graphicsLayer { scaleX = scale; scaleY = scale }.clip(RoundedCornerShape(12.dp)).background(bg).clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = fg, maxLines = 1)
    }
}

@Composable
fun PillSeg(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    if (options.isEmpty()) return
    BoxWithConstraints(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(4.dp)
    ) {
        val itemW = maxWidth / options.size
        val pos by animateFloatAsState(
            targetValue = selected.toFloat(),
            animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow),
            label = "segPos"
        )
        Box(
            Modifier.offset(x = itemW * pos).width(itemW).height(38.dp)
                .clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.primaryContainer)
        )
        Row(Modifier.fillMaxWidth()) {
            options.forEachIndexed { i, s ->
                val sel = i == selected
                val fg by animateColorAsState(
                    if (sel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    tween(240, easing = FastOutSlowInEasing), label = "segFg"
                )
                val scale by animateFloatAsState(
                    targetValue = if (sel) 1f else 0.94f,
                    animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
                    label = "segScale"
                )
                Box(
                    Modifier.weight(1f).height(38.dp).clip(RoundedCornerShape(50)).clickable { onSelect(i) }
                        .graphicsLayer { scaleX = scale; scaleY = scale },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        s, style = MaterialTheme.typography.labelLarge, color = fg,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun ScorePill(name: String, value: String, colorHex: String) {
    Row(
        Modifier.clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(subjectColor(colorHex)))
        Spacer(Modifier.width(6.dp))
        Text(if (name.isBlank()) value else name + " " + value, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun EmptyHint(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(72.dp)) {
            Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.School, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(34.dp)) }
        }
        Spacer(Modifier.height(14.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    dismissText: String,
    danger: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmText, color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(dismissText) } }
    )
}

@Composable
fun ConflictDialog(repo: Repo) {
    val c = repo.conflict ?: return
    AlertDialog(
        onDismissRequest = { repo.resolveConflict(null) },
        title = { Text(repo.t("发现冲突", "Conflict")) },
        text = {
            Column {
                Text(repo.t("本地和云端都有改动，无法自动合并：", "Local and cloud both changed; cannot merge automatically:"), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Text(c.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = { TextButton(onClick = { repo.resolveConflict("cloud") }) { Text(repo.t("采用云端", "Use cloud")) } },
        dismissButton = {
            Row {
                TextButton(onClick = { repo.resolveConflict("local") }) { Text(repo.t("保留本地", "Keep local")) }
                TextButton(onClick = { repo.resolveConflict(null) }) { Text(repo.t("取消", "Cancel")) }
            }
        }
    )
}

// ---------- home ----------

@Composable
fun HomeScreen(repo: Repo, onNew: () -> Unit, onDetail: (String) -> Unit) {
    val state = repo.state
    val exams = state.exams.sortedWith(compareByDescending<Exam> { it.date }.thenByDescending { it.createdAt })
    val fullExams = exams.filter { !it.partial && it.scores.isNotEmpty() }
    val latest = fullExams.firstOrNull() ?: exams.firstOrNull()
    val latestPartial = latest?.partial == true
    var stackOpen by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 100.dp)) {
        PageHead(
            repo.t("成绩本", "Scorebook"), repo.t("记录每一次进步", "Track every step"),
            trailing = {
                IconButton(onClick = { repo.sub = "settings" }) {
                    Icon(Icons.Rounded.Settings, contentDescription = repo.t("设置", "Settings"))
                }
            }
        )
        if (latest == null) {
            Column(Modifier.padding(horizontal = 16.dp)) {
                SBCard {
                    EmptyHint(repo.t("还没有成绩记录", "No exam records yet"), repo.t("点击右下角加号，记下第一次考试", "Tap the + button to add your first exam"))
                    SBButton(repo.t("记一次考试", "Add an exam"), onNew, Modifier.fillMaxWidth(), icon = Icons.Rounded.Add)
                }
            }
        } else {
            Column(Modifier.padding(horizontal = 16.dp)) {
                if (!latestPartial && fullExams.size >= 2) {
                    AnimatedContent(
                        targetState = stackOpen,
                        transitionSpec = {
                            (fadeIn(tween(280, easing = FastOutSlowInEasing)) + slideInVertically(tween(340, easing = FastOutSlowInEasing)) { it / 14 }) togetherWith
                                fadeOut(tween(150))
                        },
                        label = "stack"
                    ) { open ->
                        if (!open) {
                            Column {
                                ExamHeroCard(repo, latest, fullExams.getOrNull(1), Modifier.clip(RoundedCornerShape(24.dp)).clickable { onDetail(latest.id) })
                                StackPeek(repo, Modifier.padding(top = 4.dp).padding(horizontal = 14.dp)) { stackOpen = true }
                                StackPeek(repo, Modifier.padding(top = 4.dp).padding(horizontal = 30.dp), high = true) { stackOpen = true }
                                Row(
                                    Modifier.fillMaxWidth().padding(top = 2.dp).clip(RoundedCornerShape(14.dp)).clickable { stackOpen = true }.padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.ExpandMore, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(repo.t("共 ", "View all ") + fullExams.size + repo.t(" 次全科考试 · 点击展开", " full exams · tap to expand"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { stackOpen = false }.padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.ExpandLess, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(repo.t("共 ", "View all ") + fullExams.size + repo.t(" 次全科考试 · 点击收起", " full exams · tap to collapse"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                fullExams.forEachIndexed { i, e ->
                                    AppearIn(i) {
                                        ExamHeroCard(repo, e, fullExams.getOrNull(i + 1), Modifier.clip(RoundedCornerShape(24.dp)).clickable { onDetail(e.id) })
                                    }
                                }
                            }
                        }
                    }
                } else {
                    ExamHeroCard(repo, latest, fullExams.getOrNull(1), Modifier.clip(RoundedCornerShape(24.dp)).clickable { onDetail(latest.id) })
                }
                Spacer(Modifier.height(12.dp))
                SBCard {
                    Text(repo.t("最近考试", "Recent exams"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    exams.take(3).forEachIndexed { idx, e ->
                        AppearIn(idx + 1) {
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { onDetail(e.id) }.padding(vertical = 8.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(e.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(e.date + " · " + typeLabel(repo, e.type), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(examHeadline(repo, e), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StackPeek(repo: Repo, modifier: Modifier = Modifier, high: Boolean = false, onClick: () -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (high) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainer
    ) {}
}

@Composable
fun ExamHeroCard(repo: Repo, exam: Exam, prev: Exam?, modifier: Modifier = Modifier) {
    val state = repo.state
    val partial = exam.partial
    val total = if (partial) 0.0 else exam.scores.values.sum()
    val delta = if (!partial && prev != null) total - prev.scores.values.sum() else null
    val animatedTotal by animateFloatAsState(
        targetValue = total.toFloat(),
        animationSpec = spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessVeryLow),
        label = "homeTotal"
    )
    SBCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(exam.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text(exam.date + " · " + typeLabel(repo, exam.type) + (if (partial) " · " + repo.t("单科", "Single") else ""), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                Text(typeLabel(repo, exam.type), Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
        Spacer(Modifier.height(14.dp))
        if (!partial) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(fmtNum(Math.round(animatedTotal * 10) / 10.0), style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text(repo.t(" 分", " pts"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 6.dp))
                Spacer(Modifier.weight(1f))
                if (delta != null) {
                    val up = delta >= 0
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (up) Icons.Rounded.TrendingUp else Icons.Rounded.TrendingDown, contentDescription = null, tint = if (up) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        Text((if (up) "+" else "") + fmtNum(delta), color = if (up) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        } else {
            Text(repo.t("单科记录不计入总分", "Single-subject records are not counted as totals"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        val target = state.settings.targetTotal
        if (!partial && target != null && target > 0) {
            Spacer(Modifier.height(10.dp))
            val prog by animateFloatAsState(
                targetValue = (total / target).toFloat().coerceIn(0f, 1f),
                animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
                label = "targetProgress"
            )
            LinearProgressIndicator(
                progress = { prog }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Text(repo.t("目标 ", "Target ") + fmtNum(target) + repo.t(" 分 · 完成 ", " pts · ") + (prog * 100).toInt() + "%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (exam.scores.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.subjects.forEach { s ->
                    exam.scores[s.id]?.let { v -> ScorePill(s.name, fmtNum(v) + "/" + fmtNum(s.full), s.color) }
                }
            }
        }
        if (exam.note.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(exam.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}


// ---------- records ----------

@Composable
fun RecordsScreen(repo: Repo, onDetail: (String) -> Unit) {
    val state = repo.state
    var filter by remember { mutableStateOf("__all") }
    val exams = state.exams.sortedWith(compareByDescending<Exam> { it.date }.thenByDescending { it.createdAt }).filter { filter == "__all" || it.type == filter }
    Column(Modifier.fillMaxSize()) {
        PageHead(repo.t("记录", "Records"), repo.t("共 ", "") + state.exams.size + repo.t(" 次考试", " exams"))
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Chip(repo.t("全部", "All"), filter == "__all") { filter = "__all" }
            TYPES.forEach { t -> Chip(typeLabel(repo, t), filter == t) { filter = t } }
        }
        Spacer(Modifier.height(8.dp))
        if (exams.isEmpty()) {
            EmptyHint(repo.t("还没有记录", "No records yet"), repo.t("换一个筛选类型，或点击加号记一次考试", "Try another filter, or tap + to add an exam"))
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(exams, key = { _, it -> it.id }) { idx, e ->
                    AppearIn(idx, Modifier.animateItem()) { ExamCard(repo, e) { onDetail(e.id) } }
                }
            }
        }
    }
}

fun examHeadline(repo: Repo, e: Exam): String =
    if (!e.partial) fmtNum(e.scores.values.sum())
    else if (e.scores.size == 1) fmtNum(e.scores.values.first())
    else repo.t("单科", "Single")

@Composable
fun ExamCard(repo: Repo, e: Exam, onClick: () -> Unit) {
    SBCard(Modifier.clip(RoundedCornerShape(24.dp)).clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(e.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(e.date + " · " + typeLabel(repo, e.type) + (if (e.partial) " · " + repo.t("单科", "Single") else ""), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(examHeadline(repo, e), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
        if (e.scores.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                repo.state.subjects.forEach { s ->
                    e.scores[s.id]?.let { v -> ScorePill(s.name, fmtNum(v), s.color) }
                }
            }
        }
        if (e.ranks.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                e.ranks["class"]?.let { Text(repo.t("班排 ", "Class #") + it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                e.ranks["grade"]?.let { Text(repo.t("年排 ", "Grade #") + it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        }
        if (e.note.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(e.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
        }
    }
}

fun previousOf(state: AppState, exam: Exam): Exam? {
    val sorted = state.exams.sortedWith(compareByDescending<Exam> { it.date }.thenByDescending { it.createdAt })
    val idx = sorted.indexOfFirst { it.id == exam.id }
    if (idx < 0) return null
    return sorted.drop(idx + 1).firstOrNull { cand ->
        if (exam.partial) cand.partial && cand.scores.keys.any { it in exam.scores.keys }
        else !cand.partial && cand.scores.isNotEmpty()
    }
}

@Composable
fun DetailScreen(repo: Repo, onEdit: (String) -> Unit) {
    val state = repo.state
    val exam = repo.detailId?.let { id -> state.exams.firstOrNull { it.id == id } }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
        SubHead(repo.t("考试详情", "Exam details")) { repo.sub = null }
        if (exam == null) {
            EmptyHint(repo.t("考试不存在", "Exam not found"), repo.t("它可能已被删除或同步覆盖", "It may have been deleted or overwritten by sync"))
        } else {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val partial = exam.partial
                val total = if (partial) 0.0 else exam.scores.values.sum()
                val prev = previousOf(state, exam)
                val delta = if (!partial && prev != null) total - prev.scores.values.sum() else null
                val animatedTotal by animateFloatAsState(
                    targetValue = total.toFloat(),
                    animationSpec = spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessVeryLow),
                    label = "detailTotal"
                )
                SBCard(animate = false) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(exam.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                            Text(exam.date + " · " + typeLabel(repo, exam.type) + (if (partial) " · " + repo.t("单科", "Single") else ""), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                            Text(typeLabel(repo, exam.type), Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    if (!partial) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(fmtNum(Math.round(animatedTotal * 10) / 10.0), style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(repo.t(" 分", " pts"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 6.dp))
                            Spacer(Modifier.weight(1f))
                            if (delta != null) {
                                val up = delta >= 0
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(if (up) Icons.Rounded.TrendingUp else Icons.Rounded.TrendingDown, contentDescription = null, tint = if (up) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    Text((if (up) "+" else "") + fmtNum(delta), color = if (up) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    } else {
                        Text(repo.t("单科记录不计入总分", "Single-subject records are not counted as totals"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    val target = state.settings.targetTotal
                    if (!partial && target != null && target > 0) {
                        Spacer(Modifier.height(10.dp))
                        val prog by animateFloatAsState(
                            targetValue = (total / target).toFloat().coerceIn(0f, 1f),
                            animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
                            label = "detailProgress"
                        )
                        LinearProgressIndicator(
                            progress = { prog }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(repo.t("目标 ", "Target ") + fmtNum(target) + repo.t(" 分 · 完成 ", " pts · ") + (prog * 100).toInt() + "%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (exam.scores.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.subjects.forEach { s ->
                                exam.scores[s.id]?.let { v -> ScorePill(s.name, fmtNum(v) + "/" + fmtNum(s.full), s.color) }
                            }
                        }
                    }
                    if (exam.note.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(repo.t("备注", "Note"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(2.dp))
                        Text(exam.note, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                val hasRanks = (!partial && exam.ranks.isNotEmpty()) || exam.subjectRanks.isNotEmpty()
                if (hasRanks) {
                    SBCard(animate = false) {
                        Text(repo.t("排名", "Ranks"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        if (!partial && exam.ranks.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                exam.ranks["class"]?.let { Text(repo.t("总分班排 ", "Total class #") + it, style = MaterialTheme.typography.bodyMedium) }
                                exam.ranks["grade"]?.let { Text(repo.t("总分年排 ", "Total grade #") + it, style = MaterialTheme.typography.bodyMedium) }
                            }
                        }
                        state.subjects.forEach { s ->
                            val r = exam.subjectRanks[s.id] ?: return@forEach
                            if (r["class"] != null || r["grade"] != null) {
                                Spacer(Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(8.dp).clip(CircleShape).background(subjectColor(s.color)))
                                    Spacer(Modifier.width(8.dp))
                                    Text(s.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                    r["class"]?.let { Text(repo.t("班排 ", "Class #") + it + "   ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                    r["grade"]?.let { Text(repo.t("年排 ", "Grade #") + it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                }
                            }
                        }
                    }
                }
                SBButton(repo.t("编辑", "Edit"), { onEdit(exam.id) }, Modifier.fillMaxWidth(), primary = true, icon = Icons.Rounded.Edit)
            }
        }
        Spacer(Modifier.navigationBarsPadding())
    }
}

// ---------- trend ----------

@Composable
fun TrendScreen(
    repo: Repo,
    mode: Int,
    onMode: (Int) -> Unit,
    subjectIndex: Int,
    onSubject: (Int) -> Unit,
    onOpenRanks: (String?) -> Unit
) {
    val state = repo.state
    val exams = state.exams.filter { it.scores.isNotEmpty() }.sortedWith(compareBy<Exam> { it.date }.thenBy { it.createdAt })
    val fullExams = exams.filter { !it.partial }
    val si = subjectIndex.coerceIn(0, maxOf(0, state.subjects.size - 1))
    val subject = state.subjects.getOrNull(si)
    val points: List<ChartPoint> = when (mode) {
        0 -> fullExams.map { ChartPoint(it.date, it.name, it.scores.values.sum()) }
        else -> if (subject == null) emptyList() else exams.mapNotNull { e -> e.scores[subject.id]?.let { s -> ChartPoint(e.date, e.name, s) } }
    }
    val lineColor = if (mode == 1 && subject != null) subjectColor(subject.color) else MaterialTheme.colorScheme.primary
    val title = if (mode == 1 && subject != null) subject.name else repo.t("总分", "Total")
    val unit = repo.t(" 分", " pts")
    val targetScore: Double? = if (mode == 0) state.settings.targetTotal else subject?.let { state.settings.targets[it.id] }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 100.dp)) {
        PageHead(repo.t("趋势", "Trends"), repo.t("看见变化", "See the curve"))
        Column(Modifier.padding(horizontal = 16.dp)) {
            PillSeg(listOf(repo.t("总分", "Total"), repo.t("单科", "Subject")), mode.coerceIn(0, 1)) { onMode(it) }
            if (mode == 1) {
                Spacer(Modifier.height(10.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.subjects.forEachIndexed { i, s -> Chip(s.name, si == i) { onSubject(i) } }
                }
            }
            Spacer(Modifier.height(14.dp))
            ChartCard(
                repo = repo,
                title = title,
                points = points,
                color = lineColor,
                invert = false,
                unit = unit,
                modifier = Modifier.fillMaxWidth(),
                targetScore = targetScore
            )
            if (points.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                SBCard {
                    Text(repo.t("各次成绩", "Data points"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    AnimatedContent(
                        targetState = points,
                        transitionSpec = {
                            (fadeIn(tween(260, delayMillis = 60)) + slideInVertically(tween(300, easing = FastOutSlowInEasing)) { it / 12 }) togetherWith
                                fadeOut(tween(120))
                        },
                        label = "trendPoints"
                    ) { pts ->
                        Column {
                            pts.reversed().forEach { p ->
                                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("" + p.date + " · " + p.name, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Spacer(Modifier.width(8.dp))
                                    Text(fmtNum(p.value ?: 0.0) + unit, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                SBCard(Modifier.clickable { onOpenRanks(if (mode == 1) subject?.id else null) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(repo.t("排名变化", "Rank trends"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(repo.t("查看班排与年排折线图", "Class and grade rank charts"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Rounded.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun RankScreen(repo: Repo, subjectId: String?) {
    val state = repo.state
    val exams = state.exams.filter { it.scores.isNotEmpty() }.sortedWith(compareBy<Exam> { it.date }.thenBy { it.createdAt })
    val subject = subjectId?.let { id -> state.subjects.firstOrNull { it.id == id } }
    val scoped = if (subject == null) exams.filter { !it.partial } else exams.filter { it.scores.containsKey(subject.id) }
    val classPoints = scoped.map { e ->
        ChartPoint(e.date, e.name, (if (subject == null) e.ranks["class"] else e.subjectRanks[subject.id]?.get("class"))?.toDouble())
    }
    val gradePoints = scoped.map { e ->
        ChartPoint(e.date, e.name, (if (subject == null) e.ranks["grade"] else e.subjectRanks[subject.id]?.get("grade"))?.toDouble())
    }
    val scopeName = if (subject == null) repo.t("总分", "Total") else subject.name
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 100.dp)) {
        SubHead(scopeName + repo.t(" · 排名", " · Ranks")) { repo.sub = null }
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ChartCard(repo = repo, title = repo.t("班排", "Class rank"), points = classPoints, color = MaterialTheme.colorScheme.primary, invert = true, unit = repo.t(" 名", ""), modifier = Modifier.fillMaxWidth())
            ChartCard(repo = repo, title = repo.t("年排", "Grade rank"), points = gradePoints, color = MaterialTheme.colorScheme.tertiary, invert = true, unit = repo.t(" 名", ""), modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    if (LocalUiStyle.current == UiStyle.Miuix) {
        MiuixCard(modifier = modifier) {
            Column(Modifier.padding(14.dp)) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(6.dp))
                Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }
        return
    }
    Card(modifier = modifier, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun StatsScreen(repo: Repo) {
    val state = repo.state
    val exams = state.exams.filter { it.scores.isNotEmpty() }
    val fullSorted = exams.filter { !it.partial }.sortedWith(compareBy<Exam> { it.date }.thenBy { it.createdAt })
    val totals = fullSorted.map { it.scores.values.sum() }
    val avg = if (totals.isEmpty()) 0.0 else totals.average()
    val best = totals.maxOrNull() ?: 0.0
    val latest = totals.lastOrNull()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 100.dp)) {
        PageHead(repo.t("统计", "Statistics"), repo.t("整体表现", "Overall performance"))
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AppearIn(0, Modifier.weight(1f)) { StatTile(repo.t("考试次数", "Exams"), exams.size.toString(), Modifier.fillMaxWidth()) }
                AppearIn(1, Modifier.weight(1f)) { StatTile(repo.t("平均总分", "Avg total"), fmtNum(Math.round(avg * 10) / 10.0), Modifier.fillMaxWidth()) }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AppearIn(2, Modifier.weight(1f)) { StatTile(repo.t("最高总分", "Best total"), fmtNum(best), Modifier.fillMaxWidth()) }
                AppearIn(3, Modifier.weight(1f)) { StatTile(repo.t("最近总分", "Latest"), if (latest == null) "—" else fmtNum(latest), Modifier.fillMaxWidth()) }
            }
            Spacer(Modifier.height(14.dp))
            SBCard {
                Text(repo.t("各科表现", "By subject"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                state.subjects.forEach { s ->
                    val vs = exams.mapNotNull { it.scores[s.id] }
                    if (vs.isNotEmpty()) {
                        val a = vs.average()
                        val m = vs.maxOrNull() ?: 0.0
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(subjectColor(s.color)))
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(s.name, style = MaterialTheme.typography.bodyLarge)
                                Text(repo.t("均分 ", "Avg ") + fmtNum(Math.round(a * 10) / 10.0) + " · " + repo.t("最高 ", "Best ") + fmtNum(m) + " · " + vs.size + repo.t(" 次", " times"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(fmtNum(Math.round(a * 10) / 10.0), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = subjectColor(s.color))
                        }
                    }
                }
            }
            val classRanks = exams.mapNotNull { it.ranks["class"] }
            val gradeRanks = exams.mapNotNull { it.ranks["grade"] }
            if (classRanks.isNotEmpty() || gradeRanks.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                SBCard {
                    Text(repo.t("排名表现", "Ranks"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    if (classRanks.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Text(repo.t("班排：最好 ", "Class rank: best ") + classRanks.min() + repo.t("，平均 ", ", avg ") + fmtNum(Math.round(classRanks.average() * 10) / 10.0), style = MaterialTheme.typography.bodyMedium)
                    }
                    if (gradeRanks.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Text(repo.t("年排：最好 ", "Grade rank: best ") + gradeRanks.min() + repo.t("，平均 ", ", avg ") + fmtNum(Math.round(gradeRanks.average() * 10) / 10.0), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

// ---------- me ----------

@Composable
fun MineScreen(
    repo: Repo,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onPasteImport: () -> Unit,
    onCopy: () -> Unit,
    onPaste: () -> Unit
) {
    val state = repo.state
    var subjectDialog by remember { mutableStateOf<Subject?>(null) }
    var addSubject by remember { mutableStateOf(false) }
    var deleteSubject by remember { mutableStateOf<Subject?>(null) }
    var targetDialog by remember { mutableStateOf(false) }
    var clearDialog by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 100.dp)) {
        PageHead(repo.t("我的", "Me"), repo.t("目标与数据", "Goals and data"))
        Column(Modifier.padding(horizontal = 16.dp)) {
            SBCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(repo.t("目标分数", "Targets"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        val tt = state.settings.targetTotal
                        Text(
                            if (tt != null) repo.t("总分目标 ", "Target total ") + fmtNum(tt) + repo.t(" 分", " pts") else repo.t("未设置目标总分", "No total target set"),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = { targetDialog = true }) { Text(repo.t("编辑", "Edit")) }
                }
                if (state.settings.targets.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    state.subjects.forEach { s ->
                        state.settings.targets[s.id]?.let { t ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(subjectColor(s.color)))
                                Spacer(Modifier.width(8.dp))
                                Text(s.name, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                Text(fmtNum(t) + repo.t(" 分", " pts"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            SBCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(repo.t("科目管理", "Subjects"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    TextButton(onClick = { addSubject = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(repo.t("添加", "Add"))
                    }
                }
                state.subjects.forEach { s ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(10.dp).clip(CircleShape).background(subjectColor(s.color)))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.name + (if (s.scaled) " · " + repo.t("赋分", "Scaled") else ""), style = MaterialTheme.typography.bodyLarge)
                            Text(repo.t("满分 ", "Full ") + fmtNum(s.full), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { subjectDialog = s }) { Icon(Icons.Rounded.Edit, contentDescription = repo.t("编辑", "Edit")) }
                        IconButton(onClick = { deleteSubject = s }) { Icon(Icons.Rounded.Delete, contentDescription = repo.t("删除", "Delete")) }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            SBCard {
                Text(repo.t("数据备份", "Backup"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(repo.t("默认保存在本机；填写 GitHub 同步后可备份到私有仓库。旧版备份文本也可直接导入。", "Stored on this device by default; configure GitHub sync to back up to a private repo. Legacy backup text can be imported too."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SBButton(repo.t("导出 JSON", "Export JSON"), onExport, Modifier.weight(1f), primary = false, icon = Icons.Rounded.FileDownload)
                    SBButton(repo.t("导入 JSON", "Import JSON"), onImport, Modifier.weight(1f), primary = false, icon = Icons.Rounded.FileUpload)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SBButton(repo.t("复制备份文本", "Copy backup"), onCopy, Modifier.weight(1f), primary = false, icon = Icons.Rounded.ContentCopy)
                    SBButton(repo.t("粘贴导入文本", "Paste & import"), onPasteImport, Modifier.weight(1f), primary = false)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SBButton(repo.t("GitHub 同步", "GitHub sync"), { repo.sub = "sync" }, Modifier.weight(1f), primary = true, icon = Icons.Rounded.Sync)
                    SBButton(repo.t("清空数据", "Clear data"), { clearDialog = true }, Modifier.weight(1f), primary = false, danger = true, icon = Icons.Rounded.Delete)
                }
                Spacer(Modifier.height(4.dp))
                Text(repo.t("剪贴板导入：先复制备份文本，再点“粘贴导入文本”。", "Clipboard import: copy backup text first, then tap Paste & import."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(12.dp))
        }
    }
    if (addSubject) SubjectDialog(repo, null) { addSubject = false }
    subjectDialog?.let { s -> SubjectDialog(repo, s) { subjectDialog = null } }
    deleteSubject?.let { s ->
        ConfirmDialog(
            title = repo.t("删除科目", "Delete subject"),
            message = repo.t("删除科目「", "Delete subject \"") + s.name + repo.t("」会从所有考试中移除该科的成绩与排名，并同步到云端；此操作不可恢复，确定删除？", "\": this removes its scores and ranks from all exams and syncs the removal to the cloud. This cannot be undone. Delete?"),
            confirmText = repo.t("删除", "Delete"), dismissText = repo.t("取消", "Cancel"), danger = true,
            onDismiss = { deleteSubject = null },
            onConfirm = { repo.deleteSubject(s.id); deleteSubject = null; repo.toast(repo.t("已删除科目", "Subject deleted")) }
        )
    }
    if (targetDialog) TargetDialog(repo) { targetDialog = false }
    if (clearDialog) {
        ConfirmDialog(
            title = repo.t("清空所有数据", "Clear all data"),
            message = repo.t("所有考试记录、科目与目标都会被清空，且会通过同步删除云端对应记录（保留 tombstones）。", "All exams, subjects and targets will be cleared, and removals will propagate through sync via tombstones."),
            confirmText = repo.t("清空", "Clear"), dismissText = repo.t("取消", "Cancel"), danger = true,
            onDismiss = { clearDialog = false },
            onConfirm = { repo.clearAll(); clearDialog = false; repo.toast(repo.t("已清空", "Cleared")) }
        )
    }
}

@Composable
fun SubjectDialog(repo: Repo, existing: Subject?, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var full by remember { mutableStateOf(existing?.full?.let { fmtNum(it) } ?: "100") }
    var color by remember { mutableStateOf(existing?.color ?: COLORS[0]) }
    var scaled by remember { mutableStateOf(existing?.scaled ?: false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) repo.t("添加科目", "Add subject") else repo.t("编辑科目", "Edit subject")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                SBField(name, { name = it }, repo.t("科目名称", "Subject name"), Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                SBField(full, { full = it }, repo.t("满分", "Full score"), Modifier.fillMaxWidth(), numeric = true)
                Spacer(Modifier.height(10.dp))
                Text(repo.t("颜色", "Color"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    COLORS.forEach { c ->
                        Box(
                            Modifier.size(34.dp).clip(CircleShape).background(subjectColor(c))
                                .border(3.dp, if (color == c) MaterialTheme.colorScheme.onSurface else Color.Transparent, CircleShape)
                                .clickable { color = c }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(repo.t("赋分科目", "Scaled subject"), style = MaterialTheme.typography.bodyLarge)
                        Text(repo.t("成绩为赋分后的分数", "Scores are already scaled"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = scaled, onCheckedChange = { scaled = it })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val fv = full.trim().toDoubleOrNull()
                if (name.isBlank() || fv == null || fv <= 0.0) {
                    repo.toast(repo.t("请填写科目名称和有效的满分", "Enter a name and a valid full score"))
                } else {
                    if (existing == null) repo.addSubject(Subject(uid("s"), name.trim(), fv, color, scaled))
                    else repo.updateSubject(existing.copy(name = name.trim(), full = fv, color = color, scaled = scaled))
                    repo.toast(repo.t("已保存科目", "Subject saved"))
                    onDismiss()
                }
            }) { Text(repo.t("保存", "Save")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(repo.t("取消", "Cancel")) } }
    )
}

@Composable
fun TargetDialog(repo: Repo, onDismiss: () -> Unit) {
    val state = repo.state
    var total by remember { mutableStateOf(state.settings.targetTotal?.let { fmtNum(it) } ?: "") }
    val targets = remember {
        mutableStateMapOf<String, String>().apply {
            state.subjects.forEach { s -> state.settings.targets[s.id]?.let { this[s.id] = fmtNum(it) } }
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(repo.t("目标分数", "Targets")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                SBField(total, { total = it }, repo.t("目标总分", "Total target"), Modifier.fillMaxWidth(), numeric = true)
                Spacer(Modifier.height(10.dp))
                Text(repo.t("各科目标", "Per-subject targets"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                state.subjects.forEach { s ->
                    Spacer(Modifier.height(6.dp))
                    SBField(targets[s.id] ?: "", { v -> targets[s.id] = v }, s.name, Modifier.fillMaxWidth(), numeric = true)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val t = total.trim().toDoubleOrNull()?.takeIf { v -> v > 0.0 }
                val map = mutableMapOf<String, Double>()
                state.subjects.forEach { s ->
                    val v = targets[s.id]?.trim()?.toDoubleOrNull()
                    if (v != null && v > 0.0) map[s.id] = v
                }
                val now = System.currentTimeMillis()
                repo.replaceState(repo.state.copy(settings = repo.state.settings.copy(targetTotal = t, targets = map, updatedAt = now), updatedAt = now))
                onDismiss()
            }) { Text(repo.t("保存", "Save")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(repo.t("取消", "Cancel")) } }
    )
}

@Composable
fun PasteImportDialog(repo: Repo, onDismiss: () -> Unit) {
    val clipboard = LocalClipboardManager.current
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(repo.t("粘贴导入", "Paste import")) },
        text = {
            Column {
                Text(repo.t("粘贴旧版或新版导出的备份 JSON 文本：", "Paste a backup JSON text exported by the old or new version:"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                SBField(text, { text = it }, repo.t("备份文本", "Backup text"), Modifier.fillMaxWidth(), singleLine = false, maxLines = 8)
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { text = clipboard.getText()?.text ?: "" }) { Text(repo.t("从剪贴板粘贴", "Paste from clipboard")) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (repo.importText(text)) {
                    repo.toast(repo.t("已导入备份", "Backup imported"))
                    onDismiss()
                } else {
                    repo.toast(repo.t("不是有效的备份文本", "Not valid backup text"))
                }
            }) { Text(repo.t("导入", "Import")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(repo.t("取消", "Cancel")) } }
    )
}

// ---------- settings / about / sync ----------

@Composable
fun UpdateBlock(repo: Repo) {
    val scope = rememberCoroutineScope()
    val u = repo.update
    val info = u?.info
    val buildCommit = BuildConfig.GIT_COMMIT.take(7).ifEmpty { repo.t("本地构建", "local build") }
    var notesExpanded by remember(info) { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().animateContentSize(spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow))) {
    Text(repo.t("当前版本 v", "Current version v") + APP_VERSION + " · " + repo.t("构建 ", "build ") + buildCommit, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(8.dp))
    when {
        u?.checking == true -> Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(8.dp))
            Text(repo.t("正在检查更新…", "Checking for updates..."), style = MaterialTheme.typography.bodyMedium)
        }
        u?.error != null -> Text(repo.t("检查失败：", "Check failed: ") + u.error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        info != null && info.available -> Column {
            val label = if (info.kind == "release") repo.t("发现新版本 v", "New version available: v") + info.version else repo.t("发现新提交 ", "New commit ") + info.shortCommit
            Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            if (info.title.isNotBlank()) Text(info.title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (info.notes.isNotBlank()) {
                val longNotes = info.notes.lines().size > 6 || info.notes.length > 260
                Spacer(Modifier.height(6.dp))
                Text(
                    info.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = if (notesExpanded) Int.MAX_VALUE else 6,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                )
                if (longNotes) {
                    TextButton(onClick = { notesExpanded = !notesExpanded }) {
                        Text(if (notesExpanded) repo.t("收起", "Show less") else repo.t("展开全部", "Show all"))
                    }
                }
            }
            TextButton(onClick = { openUrl(repo.ctx, info.url) }) { Text(repo.t("查看更新", "View update")) }
        }
        info != null -> Text(repo.t("已是最新版本", "You are on the latest version"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        else -> Text(repo.t("检查 GitHub Release，若没有 Release 则比较 main 最新提交", "Checks GitHub Releases, falling back to the latest main commit"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Spacer(Modifier.height(8.dp))
    SBButton(repo.t("检查更新", "Check for updates"), { scope.launch { repo.checkUpdate(silent = false) } }, primary = false, enabled = u?.checking != true, icon = Icons.Rounded.Refresh)
    Spacer(Modifier.height(10.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(repo.t("自动检查更新", "Auto-check updates"), style = MaterialTheme.typography.bodyLarge)
            Text(repo.t("启动应用时自动检查新版本", "Check for new versions at launch"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = repo.autoCheck, onCheckedChange = { repo.applyAutoCheck(it) })
    }
    }
}

@Composable
fun SettingsScreen(repo: Repo) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 40.dp)) {
        SubHead(repo.t("设置", "Settings")) { repo.sub = null }
        Column(Modifier.padding(horizontal = 16.dp)) {
            SBCard {
                Text(repo.t("外观", "Appearance"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                Text(repo.t("主题", "Theme"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                PillSeg(
                    listOf(repo.t("跟随系统", "System"), repo.t("浅色", "Light"), repo.t("深色", "Dark")),
                    when (repo.theme) { "light" -> 1; "dark" -> 2; else -> 0 }
                ) { idx -> repo.applyTheme(listOf("auto", "light", "dark")[idx]) }
                Spacer(Modifier.height(14.dp))
                Text(repo.t("强调色", "Accent color"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ACCENTS.forEach { a ->
                        val sel = repo.accent == a
                        val sc by animateFloatAsState(
                            targetValue = if (sel) 1.08f else 1f,
                            animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium),
                            label = "accentScale"
                        )
                        Box(
                            Modifier.size(40.dp).graphicsLayer { scaleX = sc; scaleY = sc }.clip(CircleShape).background(Color(accentPreview(a)))
                                .border(3.dp, if (sel) MaterialTheme.colorScheme.onSurface else Color.Transparent, CircleShape)
                                .clickable { repo.applyAccent(a) },
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.animation.AnimatedVisibility(
                                visible = sel,
                                enter = scaleIn(spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMedium), initialScale = 0.3f) + fadeIn(tween(160)),
                                exit = scaleOut(tween(140)) + fadeOut(tween(100))
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(repo.t("界面风格", "Interface style"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                PillSeg(
                    listOf(repo.t("Material 3", "Material 3"), repo.t("MiuiX", "MiuiX")),
                    if (repo.uiStyle == "miuix") 1 else 0
                ) { idx -> repo.applyUiStyle(if (idx == 1) "miuix" else "material") }
            }
            Spacer(Modifier.height(12.dp))
            SBCard {
                Text(repo.t("语言", "Language"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                PillSeg(listOf("简体中文", "English"), if (repo.lang == "en") 1 else 0) { idx -> repo.applyLang(if (idx == 1) "en" else "zh") }
            }
            Spacer(Modifier.height(12.dp))
            SBCard {
                Text(repo.t("更新", "Updates"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                UpdateBlock(repo)
            }
            Spacer(Modifier.height(12.dp))
            SBCard(Modifier.clip(RoundedCornerShape(24.dp)).clickable { repo.sub = "about" }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Text(repo.t("关于", "About"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Icon(Icons.Rounded.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun AboutScreen(repo: Repo) {
    val cs = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val logoBitmap: ImageBitmap? = remember {
        runCatching {
            val d = ctx.getDrawable(R.mipmap.ic_launcher) ?: return@runCatching null
            val size = 256
            val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val c = android.graphics.Canvas(bmp)
            d.setBounds(0, 0, size, size)
            d.draw(c)
            bmp.asImageBitmap()
        }.getOrNull()
    }
    val pulse = rememberInfiniteTransition(label = "aboutPulse")
    val logoScale by pulse.animateFloat(
        initialValue = 0.96f, targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(2100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "logoScale"
    )
    val glow by pulse.animateFloat(
        initialValue = 0.5f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "logoGlow"
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 48.dp)) {
        SubHead(repo.t("关于", "About")) { repo.sub = "settings" }
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Box(
                Modifier.fillMaxWidth().height(230.dp).clip(RoundedCornerShape(32.dp)).background(
                    Brush.verticalGradient(listOf(cs.primaryContainer.copy(alpha = 0.9f), cs.surfaceContainerLow.copy(alpha = 0.15f)))
                )
            )
            Column(Modifier.fillMaxWidth().padding(vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        Modifier.size(112.dp).graphicsLayer { alpha = glow; scaleX = logoScale; scaleY = logoScale }
                            .clip(CircleShape).background(cs.primary.copy(alpha = 0.18f))
                    )
                    if (logoBitmap != null) {
                        Image(
                            bitmap = logoBitmap,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(78.dp).graphicsLayer { scaleX = logoScale; scaleY = logoScale }.clip(RoundedCornerShape(20.dp))
                        )
                    } else {
                        Icon(
                            Icons.Rounded.School,
                            contentDescription = null,
                            tint = cs.onPrimaryContainer,
                            modifier = Modifier.size(54.dp).graphicsLayer { scaleX = logoScale; scaleY = logoScale }
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(repo.t("成绩本", "Scorebook"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(shape = RoundedCornerShape(50), color = cs.surfaceContainerHigh) {
                        Text("v" + APP_VERSION, Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                    }
                    Surface(shape = RoundedCornerShape(50), color = cs.surfaceContainerHigh) {
                        Text(
                            BuildConfig.GIT_COMMIT.take(7).ifEmpty { repo.t("本地构建", "local build") },
                            Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(repo.t("记录每一次进步", "Track every step"), style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(16.dp))
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AppearIn(0) {
                SBCard {
                    Text(repo.t("简介", "Overview"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        repo.t("原生 Android 成绩记录应用，使用 Kotlin 与 Jetpack Compose 构建。成绩与设置保存在本机，离线可用；也可以连接你自己的 GitHub 私有仓库同步。", "Native Android grade tracker built with Kotlin and Jetpack Compose. Grades and settings stay on this device and work offline; you can also sync with your own private GitHub repository."),
                        style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant
                    )
                }
            }
            AppearIn(1) {
                SBCard {
                    Text(repo.t("特性", "Features"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    val features = listOf(
                        Triple(Icons.Rounded.Home, repo.t("离线优先", "Offline first"), repo.t("不联网也能完整使用，数据保存在本机", "Fully usable without network; data stays on this device")),
                        Triple(Icons.Rounded.ShowChart, repo.t("成绩趋势", "Score trends"), repo.t("总分、单科与排名折线图，平滑揭示动画", "Smooth animated charts for totals, subjects and ranks")),
                        Triple(Icons.Rounded.Sync, repo.t("GitHub 同步", "GitHub sync"), repo.t("私有仓库按考试合并，冲突可手动选择", "Private repo merge by exam, manual conflict choice")),
                        Triple(Icons.Rounded.FileDownload, repo.t("备份迁移", "Backup"), repo.t("JSON 文件导入导出，也可复制粘贴文本", "Export and import JSON files, or copy and paste text")),
                        Triple(Icons.Rounded.Settings, repo.t("外观与语言", "Appearance"), repo.t("浅色、深色与跟随系统，五种强调色，中英双语", "Light, dark or system, five accents, Chinese and English"))
                    )
                    features.forEachIndexed { i, f ->
                        if (i > 0) Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = RoundedCornerShape(12.dp), color = cs.primaryContainer, modifier = Modifier.size(36.dp)) {
                                Box(contentAlignment = Alignment.Center) { Icon(f.first, contentDescription = null, tint = cs.onPrimaryContainer, modifier = Modifier.size(20.dp)) }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(f.second, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                Text(f.third, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            AppearIn(2) {
                SBCard {
                    Text(repo.t("检查更新", "Check for updates"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    UpdateBlock(repo)
                }
            }
            AppearIn(3) {
                SBCard(Modifier.clip(RoundedCornerShape(24.dp)).clickable { openUrl(repo.ctx, "https://github.com/" + UPDATE_REPO) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = CircleShape, color = cs.primaryContainer, modifier = Modifier.size(40.dp)) {
                            Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Star, contentDescription = null, tint = cs.onPrimaryContainer, modifier = Modifier.size(20.dp)) }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(repo.t("GitHub 仓库", "GitHub repository"), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                            Text("github.com/" + UPDATE_REPO, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                        }
                        Icon(Icons.Rounded.ArrowForward, contentDescription = null, tint = cs.onSurfaceVariant)
                    }
                }
            }
            AppearIn(4) {
                SBCard {
                    Text(repo.t("贡献者", "Contributors"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { openUrl(repo.ctx, "https://github.com/katiusu") }.padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(R.drawable.avatar_katiusu),
                            contentDescription = repo.t("贡献者头像", "Contributor avatar"),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(44.dp).clip(CircleShape)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(repo.t("远方缘分的天空", "远方缘分的天空"), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                            Text("@katiusu", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                        }
                        Icon(Icons.Rounded.ArrowForward, contentDescription = null, tint = cs.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { openUrl(repo.ctx, "https://github.com/Epsilune") }.padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(R.drawable.avatar_epsilune),
                            contentDescription = repo.t("贡献者头像", "Contributor avatar"),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(44.dp).clip(CircleShape)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Epsilune", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                            Text("@Epsilune", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                        }
                        Icon(Icons.Rounded.ArrowForward, contentDescription = null, tint = cs.onSurfaceVariant)
                    }
                }
            }
            AppearIn(5) {
                SBCard(Modifier.clip(RoundedCornerShape(24.dp)).clickable { repo.sub = "credits" }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Code, contentDescription = null, tint = cs.primary)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(repo.t("开源致谢", "Credits"), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                            Text(repo.t("名称与地址", "Names and addresses"), style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                        }
                        Icon(Icons.Rounded.ArrowForward, contentDescription = null, tint = cs.onSurfaceVariant)
                    }
                }
            }
            AppearIn(6) {
                SBCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = cs.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(repo.t("许可证与隐私", "License and privacy"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(repo.t("本项目以 Apache-2.0 许可证开源。成绩数据仅保存在本机；只有你配置 GitHub 同步后才会向你指定的仓库发送数据，Token 仅保存在本机，不写入备份与云端文件。", "This project is open source under Apache-2.0. Grades stay on this device; data is sent to your chosen repository only after you configure GitHub sync. The token is stored on this device and never written to backups or cloud files."), style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(repo.t("成绩本 · 用 Kotlin 原生构建", "Scorebook · built natively with Kotlin"), Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun CreditsScreen(repo: Repo) {
    val cs = MaterialTheme.colorScheme
    val items = listOf(
        Triple("Jetpack Compose · Material 3", "Apache-2.0", "https://developer.android.com/jetpack/compose"),
        Triple("m3e-canvas", "MIT", "https://github.com/lnkiai/m3e-canvas"),
        Triple("ui-moments", "MIT", "https://github.com/guanmo-ai/ui-moments")
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 40.dp)) {
        SubHead(repo.t("开源致谢", "Credits")) { repo.sub = "about" }
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items.forEachIndexed { i, c ->
                AppearIn(i) {
                    SBCard(Modifier.clip(RoundedCornerShape(24.dp)).clickable { openUrl(repo.ctx, c.third) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(c.first, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                    Spacer(Modifier.width(8.dp))
                                    Surface(shape = RoundedCornerShape(50), color = cs.surfaceContainerHigh) {
                                        Text(c.second, Modifier.padding(horizontal = 8.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(c.third, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                            }
                            Icon(Icons.Rounded.ArrowForward, contentDescription = null, tint = cs.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SyncScreen(repo: Repo) {
    val scope = rememberCoroutineScope()
    val s = repo.sync
    var repoText by remember { mutableStateOf(s.repo) }
    var branchText by remember { mutableStateOf(s.branch) }
    var pathText by remember { mutableStateOf(s.path) }
    var tokenText by remember { mutableStateOf(s.token) }
    var autoPull by remember { mutableStateOf(s.autoPull) }
    fun buildCfg(): SyncCfg = s.copy(repo = repoText.trim(), branch = branchText.trim().ifEmpty { "main" }, path = pathText.trim().ifEmpty { "data/scorebook.json" }, token = tokenText.trim(), autoPull = autoPull)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 40.dp)) {
        SubHead(repo.t("GitHub 同步", "GitHub sync")) { repo.sub = null }
        Column(Modifier.padding(horizontal = 16.dp)) {
            SBCard {
                val configured = parseRepo(s.repo) != null && s.token.isNotBlank()
                Text(if (configured) repo.t("已配置同步", "Sync configured") else repo.t("未配置同步", "Sync not configured"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(repo.t("状态：", "Status: ") + if (repo.busy) repo.t("同步中…", "syncing...") else if (s.lastSyncAt > 0) java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(java.util.Date(s.lastSyncAt)) else repo.t("尚未同步", "not synced yet"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (s.lastError.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(s.lastError, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
            Spacer(Modifier.height(12.dp))
            SBCard {
                Text(repo.t("配置", "Configuration"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                SBField(repoText, { repoText = it }, repo.t("仓库（owner/repo）", "Repository (owner/repo)"), Modifier.fillMaxWidth(), placeholder = "katiusu/scorebook-data")
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SBField(branchText, { branchText = it }, repo.t("分支", "Branch"), Modifier.weight(1f))
                    SBField(pathText, { pathText = it }, repo.t("文件路径", "File path"), Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                SBField(tokenText, { tokenText = it }, repo.t("Token（Fine-grained PAT）", "Token (fine-grained PAT)"), Modifier.fillMaxWidth(), password = true)
                Spacer(Modifier.height(6.dp))
                Text(repo.t("Token 只需要该私有仓库的 Contents 读写权限；只保存在本机，不写入备份与云端文件。", "The token needs Contents read/write on that private repository only. It is stored on this device and never written to backups or the cloud file."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(repo.t("启动时自动拉取", "Auto pull at launch"), style = MaterialTheme.typography.bodyLarge)
                        Text(repo.t("启动后在后台拉取并合并云端改动", "Pull and merge cloud changes in background at launch"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = autoPull, onCheckedChange = { autoPull = it })
                }
                Spacer(Modifier.height(10.dp))
                SBButton(repo.t("保存配置", "Save configuration"), {
                    repo.saveSync(buildCfg())
                    repo.toast(repo.t("已保存同步配置", "Sync configuration saved"))
                }, Modifier.fillMaxWidth(), primary = false)
            }
            Spacer(Modifier.height(12.dp))
            SBCard {
                Text(repo.t("同步操作", "Actions"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                SBButton(repo.t("一键同步", "Sync now"), {
                    repo.saveSync(buildCfg())
                    scope.launch { repo.doSync() }
                }, Modifier.fillMaxWidth(), enabled = !repo.busy, icon = Icons.Rounded.Sync)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SBButton(repo.t("拉取云端", "Pull from cloud"), {
                        repo.saveSync(buildCfg())
                        scope.launch { repo.doPull() }
                    }, Modifier.weight(1f), primary = false, enabled = !repo.busy, icon = Icons.Rounded.FileDownload)
                    SBButton(repo.t("推送到云端", "Push to cloud"), {
                        repo.saveSync(buildCfg())
                        scope.launch { repo.doPush() }
                    }, Modifier.weight(1f), primary = false, enabled = !repo.busy, icon = Icons.Rounded.FileUpload)
                }
                Spacer(Modifier.height(8.dp))
                Text(repo.t("合并规则：按考试 id 比较更新时间，新的覆盖旧的；删除会记录 tombstone 并传播；同一条记录两边更新时间相同但内容不同会弹窗让你选择云端或本地。", "Merge rules: exams are matched by id and the newer updatedAt wins; deletions are recorded as tombstones and propagate; if both sides changed the same item with the same timestamp, you choose cloud or local."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ---------- entry ----------

@Composable
fun EntryScreen(repo: Repo) {
    val existing = repo.editingId?.let { id -> repo.state.exams.firstOrNull { it.id == id } }
    val idKey = existing?.id
    val subjects = repo.state.subjects
    var aiOpen by remember { mutableStateOf(false) }
    var name by remember(idKey) { mutableStateOf(existing?.name ?: "") }
    var date by remember(idKey) { mutableStateOf(normalizeDate(existing?.date ?: today())) }
    var showPicker by remember { mutableStateOf(false) }
    var type by remember(idKey) { mutableStateOf(existing?.type ?: "模考") }
    var single by remember(idKey) { mutableStateOf(existing?.partial == true) }
    var classRank by remember(idKey) { mutableStateOf(existing?.ranks?.get("class")?.toString() ?: "") }
    var gradeRank by remember(idKey) { mutableStateOf(existing?.ranks?.get("grade")?.toString() ?: "") }
    var note by remember(idKey) { mutableStateOf(existing?.note ?: "") }
    var confirmDelete by remember { mutableStateOf(false) }
    var pendingMode by remember { mutableStateOf<Boolean?>(null) }
    var pendingSubject by remember { mutableStateOf<String?>(null) }
    val scoreText = remember(idKey) {
        mutableStateMapOf<String, String>().apply {
            subjects.forEach { s -> existing?.scores?.get(s.id)?.let { this[s.id] = fmtNum(it) } }
        }
    }
    val picked = remember(idKey) {
        mutableStateMapOf<String, Boolean>().apply {
            subjects.forEach { s -> this[s.id] = existing == null || existing.scores.containsKey(s.id) }
        }
    }
    val subjectRankText = remember(idKey) {
        mutableStateMapOf<String, String>().apply {
            subjects.forEach { s ->
                existing?.subjectRanks?.get(s.id)?.let { r ->
                    r["class"]?.let { this[s.id + ":c"] = it.toString() }
                    r["grade"]?.let { this[s.id + ":g"] = it.toString() }
                }
            }
        }
    }
    val shownSubjects = if (single) subjects.filter { picked[it.id] == true } else subjects
    val total = shownSubjects.mapNotNull { scoreText[it.id]?.trim()?.toDoubleOrNull() }.sum()
    val shownTotal by animateFloatAsState(
        targetValue = total.toFloat(),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "entryTotal"
    )

    fun hasEntered(): Boolean =
        name.isNotBlank() || note.isNotBlank() ||
            scoreText.values.any { it.isNotBlank() } ||
            classRank.isNotBlank() || gradeRank.isNotBlank() ||
            subjectRankText.values.any { it.isNotBlank() }

    fun switchMode(toSingle: Boolean) {
        single = toSingle
        if (toSingle) {
            // 单科不保存总分排名，也不保留科目选择。
            classRank = ""
            gradeRank = ""
            subjects.forEach { s -> picked[s.id] = false }
        } else {
            subjects.forEach { s -> picked[s.id] = true }
        }
    }

    fun switchSubject(newId: String) {
        subjects.forEach { s ->
            picked[s.id] = (s.id == newId)
            if (s.id != newId) {
                scoreText.remove(s.id)
                subjectRankText.remove(s.id + ":c")
                subjectRankText.remove(s.id + ":g")
            }
        }
    }

    fun applyDraft(draft: ExamDraft) {
        if (draft.name.isNotBlank()) name = draft.name
        date = draft.date
        if (draft.type in TYPES) type = draft.type
        note = draft.note
        val asSingle = draft.mode == "single"
        single = asSingle
        subjects.forEach { s -> picked[s.id] = if (asSingle) draft.scores.containsKey(s.id) else true }
        scoreText.clear()
        draft.scores.forEach { (k, v) -> scoreText[k] = fmtNum(v) }
        subjectRankText.clear()
        draft.subjectRanks.forEach { (k, m) ->
            m["class"]?.let { subjectRankText[k + ":c"] = it.toString() }
            m["grade"]?.let { subjectRankText[k + ":g"] = it.toString() }
        }
        classRank = draft.ranks["class"]?.toString() ?: ""
        gradeRank = draft.ranks["grade"]?.toString() ?: ""
    }

    Box(Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(bottom = 40.dp)) {
        SubHead(if (existing == null) repo.t("记一次考试", "Add exam") else repo.t("编辑考试", "Edit exam")) {
            if (repo.entryFromDetail) {
                repo.entryFromDetail = false
                repo.sub = "detail"
            } else {
                repo.sub = null
            }
        }
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SBButton(repo.t("用 AI 生成 JSON 填写", "Generate JSON with AI"), { aiOpen = true }, Modifier.fillMaxWidth(), primary = true, icon = Icons.Rounded.AutoAwesome)
            SBField(name, { name = it }, repo.t("考试名称", "Exam name"), Modifier.fillMaxWidth(), placeholder = repo.t("如：高三第一次月考", "e.g. Senior 3 first monthly exam"))
            SBField(
                date,
                { date = it.filter { c -> c.isDigit() }.take(8) },
                repo.t("日期（yyyymmdd）", "Date (yyyymmdd)"),
                Modifier.fillMaxWidth(),
                placeholder = today(),
                numeric = true,
                trailing = {
                    IconButton(onClick = { showPicker = true }) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = repo.t("选择日期", "Pick date"))
                    }
                }
            )
            Column {
                Text(repo.t("类型", "Type"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TYPES.forEach { t -> Chip(typeLabel(repo, t), type == t) { type = t } }
                }
            }
            Column {
                Text(repo.t("模式", "Mode"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                PillSeg(listOf(repo.t("全科", "All subjects"), repo.t("单科", "Single subject")), if (single) 1 else 0) { sel ->
                    val toSingle = sel == 1
                    if (toSingle != single) {
                        if (hasEntered()) pendingMode = toSingle else switchMode(toSingle)
                    }
                }
            }
            androidx.compose.animation.AnimatedVisibility(
                visible = single,
                enter = expandVertically(tween(300, easing = FastOutSlowInEasing)) + fadeIn(tween(240)),
                exit = shrinkVertically(tween(240, easing = FastOutSlowInEasing)) + fadeOut(tween(160))
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    subjects.forEach { s ->
                        Chip(s.name, picked[s.id] == true) {
                            if (picked[s.id] != true) {
                                if (hasEntered()) pendingSubject = s.id else switchSubject(s.id)
                            }
                        }
                    }
                }
            }
            SBCard {
                Text(repo.t("分数", "Scores"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                if (shownSubjects.isEmpty()) Text(repo.t("请选择一个科目", "Select one subject"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                shownSubjects.forEachIndexed { idx, s ->
                    AppearIn(idx) {
                        Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(subjectColor(s.color)))
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(s.name, style = MaterialTheme.typography.bodyLarge)
                                    Text(repo.t("满分 ", "Full ") + fmtNum(s.full), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(Modifier.width(12.dp))
                                SBField(scoreText[s.id] ?: "", { v -> scoreText[s.id] = v }, repo.t("分数", "Score"), Modifier.width(130.dp), numeric = true)
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().padding(start = 16.dp)) {
                                SBField(subjectRankText[s.id + ":c"] ?: "", { v -> subjectRankText[s.id + ":c"] = v.filter { c -> c.isDigit() } }, repo.t("班排（选填）", "Class rank (opt.)"), Modifier.weight(1f), numeric = true)
                                SBField(subjectRankText[s.id + ":g"] ?: "", { v -> subjectRankText[s.id + ":g"] = v.filter { c -> c.isDigit() } }, repo.t("年排（选填）", "Grade rank (opt.)"), Modifier.weight(1f), numeric = true)
                            }
                        }
                    }
                }
            }
            AnimatedVisibility(
                visible = !single,
                enter = expandVertically(tween(300, easing = FastOutSlowInEasing)) + fadeIn(tween(240)),
                exit = shrinkVertically(tween(240, easing = FastOutSlowInEasing)) + fadeOut(tween(160))
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SBField(classRank, { classRank = it.filter { c -> c.isDigit() } }, repo.t("总分班排", "Total class rank"), Modifier.weight(1f), numeric = true)
                    SBField(gradeRank, { gradeRank = it.filter { c -> c.isDigit() } }, repo.t("总分年排", "Total grade rank"), Modifier.weight(1f), numeric = true)
                }
            }
            SBField(note, { note = it }, repo.t("备注", "Note"), Modifier.fillMaxWidth(), singleLine = false, maxLines = 3)
            SBCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (single) repo.t("分数合计（不计入总分）", "Subtotal (not a total)") else repo.t("总分预览", "Total preview"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                    Text(fmtNum(Math.round(shownTotal * 10) / 10.0), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SBButton(repo.t("保存", "Save"), {
                    val map = mutableMapOf<String, Double>()
                    shownSubjects.forEach { s ->
                        val v = scoreText[s.id]?.trim()?.toDoubleOrNull()
                        if (v != null && v >= 0.0) map[s.id] = v
                    }
                    val saveDate = normalizeDate(date.trim().ifEmpty { today() })
                    when {
                        name.isBlank() -> repo.toast(repo.t("请填写考试名称", "Enter an exam name"))
                        !Regex("^\\d{8}$").matches(saveDate) -> repo.toast(repo.t("请填写正确的日期（yyyymmdd）", "Enter a valid date (yyyymmdd)"))
                        single && shownSubjects.isEmpty() -> repo.toast(repo.t("请选择一个科目", "Select one subject"))
                        map.isEmpty() -> repo.toast(repo.t("请至少填写一科分数", "Enter at least one score"))
                        else -> {
                            val ranks = mutableMapOf<String, Int>()
                            if (!single) {
                                classRank.trim().toIntOrNull()?.takeIf { it > 0 }?.let { ranks["class"] = it }
                                gradeRank.trim().toIntOrNull()?.takeIf { it > 0 }?.let { ranks["grade"] = it }
                            }
                            val subjectRanks = mutableMapOf<String, Map<String, Int>>()
                            shownSubjects.forEach { s ->
                                val sr = mutableMapOf<String, Int>()
                                subjectRankText[s.id + ":c"]?.trim()?.toIntOrNull()?.takeIf { it > 0 }?.let { sr["class"] = it }
                                subjectRankText[s.id + ":g"]?.trim()?.toIntOrNull()?.takeIf { it > 0 }?.let { sr["grade"] = it }
                                if (sr.isNotEmpty()) subjectRanks[s.id] = sr
                            }
                            val now = System.currentTimeMillis()
                            val exam = Exam(
                                id = existing?.id ?: uid("e"),
                                date = saveDate,
                                name = name.trim(),
                                type = type,
                                mode = if (single) "single" else "full",
                                partial = single,
                                scores = map,
                                ranks = ranks,
                                subjectRanks = subjectRanks,
                                note = note.trim(),
                                createdAt = existing?.createdAt ?: now,
                                updatedAt = now
                            )
                            val cameFromDetail = existing != null && repo.entryFromDetail
                            repo.saveExam(exam)
                            repo.editingId = null
                            repo.entryFromDetail = false
                            if (cameFromDetail) repo.sub = "detail" else repo.sub = null
                            repo.toast(repo.t("已保存", "Saved"))
                        }
                    }
                }, Modifier.weight(1f), icon = Icons.Rounded.Check)
                if (existing != null) {
                    SBButton(repo.t("删除", "Delete"), { confirmDelete = true }, Modifier.weight(1f), primary = false, danger = true, icon = Icons.Rounded.Delete)
                }
            }
        }
    }
    AnimatedVisibility(
        visible = aiOpen,
        enter = slideInHorizontally(tween(360, easing = FastOutSlowInEasing)) { it / 4 } + fadeIn(tween(240)),
        exit = slideOutHorizontally(tween(280, easing = FastOutSlowInEasing)) { it / 4 } + fadeOut(tween(160))
    ) {
        AiFillPage(repo, subjects, { aiOpen = false }) { draft ->
            applyDraft(draft)
            aiOpen = false
            repo.toast(repo.t("已导入，请检查后保存", "Imported; review and save"))
        }
    }
    }
    if (showPicker) {
        ExamDatePicker(repo, date) { picked ->
            date = picked
            showPicker = false
        }
    }
    pendingMode?.let { toSingle ->
        ConfirmDialog(
            title = repo.t("切换模式", "Switch mode"),
            message = if (toSingle) repo.t("切换为单科会清空已填写的总分排名和科目选择，确定切换？", "Switching to single subject will clear the total ranks and subject selection. Switch?")
            else repo.t("切换为全科会恢复显示所有科目，确定切换？", "Switching to all subjects will show every subject. Switch?"),
            confirmText = repo.t("切换", "Switch"), dismissText = repo.t("取消", "Cancel"),
            onDismiss = { pendingMode = null },
            onConfirm = {
                switchMode(toSingle)
                pendingMode = null
            }
        )
    }
    pendingSubject?.let { sid ->
        val targetName = subjects.firstOrNull { it.id == sid }?.name ?: ""
        ConfirmDialog(
            title = repo.t("切换科目", "Switch subject"),
            message = repo.t("切换科目会清空当前已选科目的分数与排名，确定切换到「", "Switching clears the current subject's scores and ranks. Switch to \"") + targetName + repo.t("」？", "\"?"),
            confirmText = repo.t("切换", "Switch"), dismissText = repo.t("取消", "Cancel"),
            onDismiss = { pendingSubject = null },
            onConfirm = {
                switchSubject(sid)
                pendingSubject = null
            }
        )
    }
    if (confirmDelete && existing != null) {
        ConfirmDialog(
            title = repo.t("删除考试", "Delete exam"),
            message = repo.t("确定删除「", "Delete \"") + existing.name + repo.t("」？此操作会同步到云端。", "\"? This deletion syncs to the cloud."),
            confirmText = repo.t("删除", "Delete"), dismissText = repo.t("取消", "Cancel"), danger = true,
            onDismiss = { confirmDelete = false },
            onConfirm = {
                repo.deleteExam(existing.id)
                confirmDelete = false
                repo.editingId = null
                repo.entryFromDetail = false
                repo.sub = null
                repo.toast(repo.t("已删除", "Deleted"))
            }
        )
    }
}

@Composable
fun AiFillPage(
    repo: Repo,
    subjects: List<Subject>,
    onClose: () -> Unit,
    onImport: (ExamDraft) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val prompt = remember(subjects) { buildAiPrompt(subjects) }
    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }
    BackHandler { onClose() }
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 40.dp)) {
            SubHead(repo.t("用 AI 生成 JSON 填写", "Generate JSON with AI")) { onClose() }
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AppearIn(0) {
                    SBCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                repo.t("三步填好成绩", "Fill scores in three steps"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            repo.t(
                                "1. 点下面的「复制提示词」，复制到任意 AI 聊天 App。\n2. 粘贴提示词，用语音说出这次考试的成绩；信息不够时 AI 会先追问，回答完它再输出 JSON。\n3. 复制 AI 返回的 JSON，回到这里点「从剪贴板导入 JSON」，自动回填到录入页。",
                                "1. Tap \"Copy prompt\" below and paste it into any AI chat app.\n2. Paste the prompt and dictate this exam by voice; the AI asks first if anything is missing, then outputs JSON.\n3. Copy the JSON the AI returns, come back and tap \"Import JSON from clipboard\" to fill the form."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                AppearIn(1) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SBButton(
                            if (copied) repo.t("已复制提示词", "Prompt copied") else repo.t("复制提示词", "Copy prompt"),
                            {
                                clipboard.setText(AnnotatedString(prompt))
                                copied = true
                                repo.toast(repo.t("提示词已复制，去 AI App 粘贴吧", "Prompt copied; paste it in an AI app"))
                            },
                            Modifier.fillMaxWidth().animateContentSize(),
                            primary = true,
                            icon = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy
                        )
                        SBButton(
                            repo.t("从剪贴板导入 JSON", "Import JSON from clipboard"),
                            {
                                val (draft, err) = parseExamDraft(clipboard.getText()?.text ?: "", subjects)
                                if (draft == null) {
                                    repo.toast(err ?: repo.t("JSON 格式不正确", "Invalid JSON"))
                                } else {
                                    onImport(draft)
                                }
                            },
                            Modifier.fillMaxWidth(),
                            primary = false,
                            icon = Icons.Rounded.ContentPaste
                        )
                    }
                }
                AnimatedVisibility(
                    visible = copied,
                    enter = fadeIn(tween(220)) + expandVertically(tween(260)),
                    exit = fadeOut(tween(160)) + shrinkVertically(tween(200))
                ) {
                    Text(
                        repo.t("已复制。接下来：粘贴到 AI App → 语音说出成绩 → 把返回的 JSON 复制回来导入。", "Copied. Next: paste into an AI app, dictate scores, then copy the returned JSON back here."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                AppearIn(2) {
                    Text(
                        repo.t("小提示：只需复制 AI 返回的 JSON 对象（{...}）；单科只写该科的单科排名（subjectRanks），不写总分排名（ranks）。", "Tip: copy only the JSON object ({...}). Single-subject records put its rank in subjectRanks only, never in ranks."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                AppearIn(3) {
                    SBCard {
                        Text(
                            repo.t("提示词（已自动带入当前科目）", "Prompt (current subjects included)"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            prompt,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

internal fun buildAiPrompt(subjects: List<Subject>): String {
    val names = if (subjects.isEmpty()) "语文、数学、英语" else subjects.joinToString("、") { it.name }
    return """你是一个成绩整理助手，负责把学生口语描述的考试成绩整理成「成绩本」App 的标准 JSON。

【单科与全科】
- 全科（"mode":"full"）：涉及两个及以上科目时必须用全科。ranks 放总分排名，scores 放各科分数，subjectRanks 放各科的单科排名。
- 单科（"mode":"single"）：只记录一个科目时才能用单科。scores 和 subjectRanks 都只能包含这一个科目；只填该科目的单科排名 subjectRanks.<科目>（class 班排 / grade 年排），不要输出总分排名 ranks（省略或留空 {}）。
- 口语说的是单科，但信息里有多个科目时，必须自己改用 "full"，并在 JSON 之后另起一行简短通知用户「已按全科处理」。

【格式要求】
1. 信息不完整时先一次性追问缺少的内容，等用户回答齐全后再输出。
2. 正常情况下只输出一个 JSON 对象：不要解释，不要 Markdown 代码块，不要输出 total 等多余字段。只有「单科改全科」时，才在 JSON 后加一行通知。
3. 必须核对以下信息是否齐全：
   - 考试名称 name
   - 日期 date，必须是 8 位数字 yyyymmdd（如 2027 年 1 月 5 日 → 20270105）
   - 类型 type，只能是：模考、月考、期中、期末、周测、小测、其他
   - 模式 mode："full"（全科）或 "single"（单科）
   - 各科分数 scores
   - 总分排名 ranks（班级 class / 年级 grade，仅全科，没提到就不填）
   - 单科排名 subjectRanks（每科班级 class / 年级 grade；单科只填该科，没提到就不填）
4. 排名规则（非常重要）：
   - 总分排名只能放在 ranks（仅全科）；单科排名只能放在对应科目的 subjectRanks.科目名，禁止混放。
   - 单科时口语提到的排名就是该科的 subjectRanks，绝对不要写进 ranks。
   - 口语只说「排名」而没有说明是班级还是年级、是总分还是单科时，必须追问，不能猜。
   - 提到过的排名一个都不能漏，也不许编造没提到的排名。
5. 可用科目只有：【可用科目】。scores 与 subjectRanks 的键必须是这些科目名之一，不得编造科目。
6. 口语同义：班排/班名次/班级排名 → class；年排/年级名次/校排名 → grade；总分排名 → ranks（仅全科）；某科排名 → subjectRanks.该科。中文数字要换成阿拉伯数字（一百二十 → 120，第五名 → 5）。
7. 字段：name（考试名称）、date（yyyymmdd）、type（考试类型）、mode（"full" 或 "single"）、note（备注，可空）、ranks（总分排名，仅全科）、scores（各科分数）、subjectRanks（各科单科排名）。

【示例】
全科：
{"name":"第一次月考","date":20270105,"type":"月考","mode":"full","note":"","ranks":{"class":8,"grade":60},"scores":{"语文":110,"数学":125,"英语":98},"subjectRanks":{"语文":{"class":12,"grade":90},"数学":{"class":4,"grade":30}}}
单科（不写 ranks）：
{"name":"数学周测","date":20270108,"type":"周测","mode":"single","note":"","scores":{"数学":128},"subjectRanks":{"数学":{"class":3,"grade":18}}}

现在，把下面这段口语翻译成刚才的 JSON 格式（如果信息不够，先追问）：
口语内容：""".replace("【可用科目】", names)
}

private fun parseDateMillis(ymd: String): Long? {
    val norm = normalizeDate(ymd)
    if (!Regex("^\\d{8}$").matches(norm)) return null
    return try {
        val fmt = java.text.SimpleDateFormat("yyyyMMdd", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
        fmt.parse(norm)?.time
    } catch (e: Exception) {
        null
    }
}

private fun formatDateMillis(millis: Long): String {
    val fmt = java.text.SimpleDateFormat("yyyyMMdd", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
    return fmt.format(java.util.Date(millis))
}

@Composable
fun ExamDatePicker(repo: Repo, initialYmd: String, onPick: (String) -> Unit) {
    if (LocalUiStyle.current == UiStyle.Miuix) {
        val parsed = initialYmd.trim()
        val y0 = parsed.take(4).toIntOrNull() ?: 2025
        val m0 = parsed.drop(4).take(2).toIntOrNull()?.coerceIn(1, 12) ?: 1
        val d0 = parsed.drop(6).take(2).toIntOrNull() ?: 1
        var year by remember { mutableIntStateOf(y0) }
        var month by remember { mutableIntStateOf(m0) }
        var day by remember { mutableIntStateOf(d0.coerceAtLeast(1)) }
        val maxDay = remember(year, month) { java.time.YearMonth.of(year, month).lengthOfMonth() }
        val shownDay = day.coerceAtMost(maxDay)
        MiuixOverlayDialog(
            show = true,
            title = repo.t("选择考试日期", "Pick exam date"),
            onDismissRequest = { onPick(initialYmd) }
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    MiuixNumberPicker(
                        value = year,
                        onValueChange = { year = it },
                        modifier = Modifier.weight(1f),
                        range = 1990..2100,
                        label = { it.toString() },
                        visibleItemCount = 3
                    )
                    MiuixNumberPicker(
                        value = month,
                        onValueChange = { month = it },
                        modifier = Modifier.weight(1f),
                        range = 1..12,
                        label = { it.toString() },
                        visibleItemCount = 3
                    )
                    MiuixNumberPicker(
                        value = shownDay,
                        onValueChange = { day = it },
                        modifier = Modifier.weight(1f),
                        range = 1..maxDay,
                        label = { it.toString() },
                        visibleItemCount = 3
                    )
                }
                Row(
                    Modifier.fillMaxWidth().padding(top = 12.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { onPick(initialYmd) }) { Text(repo.t("取消", "Cancel")) }
                    TextButton(onClick = {
                        onPick(String.format(Locale.US, "%04d%02d%02d", year, month, shownDay))
                    }) { Text(repo.t("确定", "OK")) }
                }
            }
        }
        return
    }
    val state = rememberDatePickerState(initialSelectedDateMillis = parseDateMillis(initialYmd))
    DatePickerDialog(
        onDismissRequest = { onPick(initialYmd) },
        confirmButton = {
            TextButton(onClick = {
                val sel = state.selectedDateMillis
                if (sel != null) onPick(formatDateMillis(sel)) else onPick(initialYmd)
            }) { Text(repo.t("确定", "OK")) }
        },
        dismissButton = { TextButton(onClick = { onPick(initialYmd) }) { Text(repo.t("取消", "Cancel")) } }
    ) {
        DatePicker(
            state = state,
            title = {
                Text(
                    repo.t("选择考试日期", "Pick exam date"),
                    Modifier.padding(start = 24.dp, top = 16.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            showModeToggle = false
        )
    }
}
