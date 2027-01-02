@file:OptIn(ExperimentalLayoutApi::class)

package io.github.scorebook

import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.scorebook.miuix.AppDialog
import io.github.scorebook.miuix.AppDialogButton
import io.github.scorebook.miuix.AppDialogButtonRow
import io.github.scorebook.miuix.AppLazyPage
import io.github.scorebook.miuix.AppPageScaffold
import io.github.scorebook.miuix.AppSectionCard
import io.github.scorebook.miuix.AppTopAppBarIconAction
import io.github.scorebook.miuix.LocalSubPageScrollBehavior
import io.github.scorebook.miuix.PageBackdrop
import io.github.scorebook.miuix.SubPageScaffold
import io.github.scorebook.miuix.appPageListPadding
import io.github.scorebook.miuix.pageScrollModifiers
import io.github.scorebook.miuix.rememberBlurBackdrop
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButton
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationBarDefaults
import top.yukonga.miuix.kmp.glass.GlassNavigationItem

// ---------------------------------------------------------------------------
// MiuiX 界面入口：所有页面全部使用 miuixguiexample 模板的组件与脚手架。
// Material 3 路径保留在 MainActivity.kt 中，此文件只负责 MiuiX 风格。
// ---------------------------------------------------------------------------

private fun miuixNavigateBack(repo: Repo) {
    when {
        repo.sub == "entry" && repo.entryFromDetail -> {
            repo.entryFromDetail = false
            repo.sub = "detail"
        }
        repo.sub == "about" -> repo.sub = "settings"
        repo.sub == "credits" -> repo.sub = "about"
        else -> repo.sub = null
    }
}

@Composable
fun MiuixApp(repo: Repo) {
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

    val backdrop = rememberBlurBackdrop()
    val barBackdrop = rememberBlurBackdrop()
    val backProgress = remember { Animatable(0f) }
    val showBar = repo.sub == null
    val tabs = listOf(
        Triple("home", repo.t("首页", "Home"), Icons.Rounded.Home),
        Triple("records", repo.t("记录", "Records"), Icons.Rounded.FormatListBulleted),
        Triple("trend", repo.t("趋势", "Trends"), Icons.Rounded.ShowChart),
        Triple("stats", repo.t("统计", "Stats"), Icons.Rounded.BarChart),
        Triple("me", repo.t("我的", "Me"), Icons.Rounded.Person)
    )
    val selectedIdx = tabs.indexOfFirst { it.first == repo.tab }.let { if (it < 0) 0 else it }
    val glassItems = tabs.map { GlassNavigationItem(icon = it.third, label = it.second) }
    val cs = MaterialTheme.colorScheme

    // 预测性返回：跟手进度驱动根内容的缩放与位移，手势取消时弹簧回弹。
    PredictiveBackHandler(enabled = repo.sub != null) { flow ->
        try {
            flow.collect { event -> backProgress.snapTo(event.progress.coerceIn(0f, 1f)) }
            miuixNavigateBack(repo)
            backProgress.snapTo(0f)
        } catch (e: CancellationException) {
            backProgress.animateTo(0f, spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow))
            throw e
        }
    }

    // 外层「只负责弹层」的 Scaffold：所有 AppDialog / GlassDialog 都注册到这里，
    // 绘制顺序天然盖在底栏、FAB 上面。
    MiuixScaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0)
    ) {
        PageBackdrop(backdrop = backdrop, modifier = Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize()) {
                Box(
                    Modifier.fillMaxSize()
                        .then(if (barBackdrop != null) Modifier.layerBackdrop(barBackdrop) else Modifier)
                        .background(cs.background)
                        .graphicsLayer {
                            val p = backProgress.value
                            scaleX = 1f - 0.05f * p
                            scaleY = 1f - 0.05f * p
                            alpha = 1f - 0.08f * p
                            translationX = 24.dp.toPx() * p
                        }
                ) {
                    when (val r = repo.sub ?: repo.tab) {
                        "home" -> MiuixHomeScreen(
                            repo,
                            onNew = { repo.editingId = null; repo.entryFromDetail = false; repo.sub = "entry" },
                            onDetail = { id -> repo.detailId = id; repo.sub = "detail" }
                        )
                        "records" -> MiuixRecordsScreen(repo) { id -> repo.detailId = id; repo.sub = "detail" }
                        "detail" -> MiuixDetailScreen(repo) { id -> repo.editingId = id; repo.entryFromDetail = true; repo.sub = "entry" }
                        "trend" -> MiuixTrendScreen(repo, trendMode, { trendMode = it }, trendSubjectIndex, { trendSubjectIndex = it }) { sid ->
                            rankSubjectId = sid
                            repo.sub = "ranks"
                        }
                        "stats" -> MiuixStatsScreen(repo)
                        "me" -> MiuixMineScreen(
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
                        "settings" -> MiuixSettingsScreen(repo)
                        "about" -> MiuixAboutScreen(repo)
                        "credits" -> MiuixCreditsScreen(repo)
                        "sync" -> MiuixSyncScreen(repo)
                        "entry" -> MiuixEntryScreen(repo)
                        "ranks" -> MiuixRankScreen(repo, rankSubjectId)
                    }
                }
                if (showBar) {
                    Box(
                        Modifier.fillMaxWidth().align(Alignment.BottomCenter)
                            .pointerInput(Unit) { detectTapGestures { } },
                        contentAlignment = Alignment.Center
                    ) {
                        GlassNavigationBar(
                            items = glassItems,
                            selectedIndex = selectedIdx,
                            onSelect = { idx ->
                                val id = tabs[idx].first
                                repo.tab = id
                                repo.sub = null
                                repo.entryFromDetail = false
                            },
                            backdrop = barBackdrop,
                            modifier = Modifier.padding(horizontal = 24.dp).widthIn(max = GlassNavigationBarDefaults.maxWidth(glassItems.size)),
                            capsuleMaxWidth = GlassNavigationBarDefaults.maxWidth(glassItems.size)
                        )
                    }
                    Box(
                        Modifier.align(Alignment.BottomEnd)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(end = 20.dp, bottom = 92.dp)
                    ) {
                        GlassFloatingActionButton(
                            onClick = { repo.editingId = null; repo.entryFromDetail = false; repo.sub = "entry" },
                            backdrop = barBackdrop
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = repo.t("记一次考试", "Add exam"))
                        }
                    }
                }
                if (importDialog) MiuixPasteImportDialog(repo) { importDialog = false }
                MiuixConflictDialog(repo)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 共用：Hero 卡片主体、考试行主体、统计块
// ---------------------------------------------------------------------------

@Composable
private fun MiuixHeroBody(repo: Repo, exam: Exam, prev: Exam?) {
    val state = repo.state
    val partial = exam.partial
    val total = if (partial) 0.0 else exam.scores.values.sum()
    val delta = if (!partial && prev != null) total - prev.scores.values.sum() else null
    val cs = MaterialTheme.colorScheme
    val typo = MaterialTheme.typography
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(exam.name, style = typo.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(
                exam.date + " · " + typeLabel(repo, exam.type) + (if (partial) " · " + repo.t("单科", "Single") else ""),
                style = typo.bodySmall, color = cs.onSurfaceVariant
            )
        }
        Surface(shape = RoundedCornerShape(10.dp), color = cs.primaryContainer) {
            Text(
                typeLabel(repo, exam.type),
                Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                style = typo.labelMedium, color = cs.onPrimaryContainer
            )
        }
    }
    Spacer(Modifier.height(14.dp))
    if (!partial) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(fmtNum(total), style = typo.displaySmall, fontWeight = FontWeight.Bold, color = cs.primary)
            Text(repo.t(" 分", " pts"), style = typo.bodyMedium, color = cs.onSurfaceVariant, modifier = Modifier.padding(bottom = 6.dp))
            Spacer(Modifier.weight(1f))
            if (delta != null) {
                val up = delta >= 0
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (up) Icons.Rounded.TrendingUp else Icons.Rounded.TrendingDown,
                        contentDescription = null,
                        tint = if (up) Color(0xFF2E7D32) else cs.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        (if (up) "+" else "") + fmtNum(delta),
                        color = if (up) Color(0xFF2E7D32) else cs.error,
                        style = typo.labelLarge
                    )
                }
            }
        }
    } else {
        Text(repo.t("单科记录不计入总分", "Single-subject records are not counted as totals"), style = typo.bodyMedium, color = cs.onSurfaceVariant)
    }
    val target = state.settings.targetTotal
    if (!partial && target != null && target > 0) {
        Spacer(Modifier.height(10.dp))
        val prog = (total / target).toFloat().coerceIn(0f, 1f)
        LinearProgressIndicator(
            progress = { prog },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = cs.primary, trackColor = cs.surfaceVariant
        )
        Spacer(Modifier.height(6.dp))
        Text(
            repo.t("目标 ", "Target ") + fmtNum(target) + repo.t(" 分 · 完成 ", " pts · ") + (prog * 100).toInt() + "%",
            style = typo.bodySmall, color = cs.onSurfaceVariant
        )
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
        Text(exam.note, style = typo.bodySmall, color = cs.onSurfaceVariant)
    }
}

@Composable
private fun MiuixExamBody(repo: Repo, e: Exam) {
    val cs = MaterialTheme.colorScheme
    val typo = MaterialTheme.typography
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(e.name, style = typo.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                e.date + " · " + typeLabel(repo, e.type) + (if (e.partial) " · " + repo.t("单科", "Single") else ""),
                style = typo.bodySmall, color = cs.onSurfaceVariant
            )
        }
        Text(examHeadline(repo, e), style = typo.titleLarge, fontWeight = FontWeight.Bold, color = cs.primary)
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
            e.ranks["class"]?.let { Text(repo.t("班排 ", "Class #") + it, style = typo.labelMedium, color = cs.onSurfaceVariant) }
            e.ranks["grade"]?.let { Text(repo.t("年排 ", "Grade #") + it, style = typo.labelMedium, color = cs.onSurfaceVariant) }
        }
    }
    if (e.note.isNotBlank()) {
        Spacer(Modifier.height(10.dp))
        Text(e.note, style = typo.bodySmall, color = cs.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun MiuixStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    AppSectionCard(modifier = modifier, topSpace = 12.dp) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(6.dp))
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = cs.primary)
    }
}

// ---------------------------------------------------------------------------
// 首页
// ---------------------------------------------------------------------------

@Composable
private fun MiuixHomeScreen(repo: Repo, onNew: () -> Unit, onDetail: (String) -> Unit) {
    val state = repo.state
    val exams = state.exams.sortedWith(compareByDescending<Exam> { it.date }.thenByDescending { it.createdAt })
    val fullExams = exams.filter { !it.partial && it.scores.isNotEmpty() }
    val latest = fullExams.firstOrNull() ?: exams.firstOrNull()
    val latestPartial = latest?.partial == true
    var stackOpen by remember { mutableStateOf(false) }
    val cs = MaterialTheme.colorScheme
    val typo = MaterialTheme.typography

    AppLazyPage(
        title = repo.t("成绩本", "Scorebook"),
        isBlurEnabled = true,
        extraBottomPadding = 104.dp,
        topBarActions = {
            AppTopAppBarIconAction(onClick = { repo.sub = "settings" }) {
                Icon(Icons.Rounded.Settings, contentDescription = repo.t("设置", "Settings"))
            }
        }
    ) {
        item(key = "home-content") {
            Column(Modifier.fillMaxWidth()) {
                if (latest == null) {
                    AppSectionCard(topSpace = 12.dp) {
                        EmptyHint(
                            repo.t("还没有成绩记录", "No exam records yet"),
                            repo.t("点击右下角加号，记下第一次考试", "Tap the + button to add your first exam")
                        )
                        SBButton(repo.t("记一次考试", "Add an exam"), onNew, Modifier.fillMaxWidth(), icon = Icons.Rounded.Add)
                    }
                } else {
                    if (!latestPartial && fullExams.size >= 2) {
                        if (!stackOpen) {
                            AppSectionCard(topSpace = 12.dp) {
                                Column(Modifier.fillMaxWidth().clickable { onDetail(latest.id) }) {
                                    MiuixHeroBody(repo, latest, fullExams.getOrNull(1))
                                }
                            }
                            StackPeek(repo, Modifier.padding(top = 4.dp).padding(horizontal = 14.dp)) { stackOpen = true }
                            StackPeek(repo, Modifier.padding(top = 4.dp).padding(horizontal = 30.dp), high = true) { stackOpen = true }
                            Row(
                                Modifier.fillMaxWidth().padding(top = 2.dp).clip(RoundedCornerShape(14.dp))
                                    .clickable { stackOpen = true }.padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.ExpandMore, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    repo.t("共 ", "View all ") + fullExams.size + repo.t(" 次全科考试 · 点击展开", " full exams · tap to expand"),
                                    style = typo.labelMedium, color = cs.onSurfaceVariant
                                )
                            }
                        } else {
                            Row(
                                Modifier.fillMaxWidth().padding(top = 8.dp).clip(RoundedCornerShape(14.dp))
                                    .clickable { stackOpen = false }.padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.ExpandLess, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    repo.t("共 ", "View all ") + fullExams.size + repo.t(" 次全科考试 · 点击收起", " full exams · tap to collapse"),
                                    style = typo.labelMedium, color = cs.onSurfaceVariant
                                )
                            }
                            fullExams.forEachIndexed { i, e ->
                                AppSectionCard(topSpace = 12.dp) {
                                    Column(Modifier.fillMaxWidth().clickable { onDetail(e.id) }) {
                                        MiuixHeroBody(repo, e, fullExams.getOrNull(i + 1))
                                    }
                                }
                            }
                        }
                    } else {
                        AppSectionCard(topSpace = 12.dp) {
                            Column(Modifier.fillMaxWidth().clickable { onDetail(latest.id) }) {
                                MiuixHeroBody(repo, latest, fullExams.getOrNull(1))
                            }
                        }
                    }
                    AppSectionCard(title = repo.t("最近考试", "Recent exams"), topSpace = 12.dp) {
                        exams.take(3).forEach { e ->
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                    .clickable { onDetail(e.id) }.padding(vertical = 8.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(e.name, style = typo.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(e.date + " · " + typeLabel(repo, e.type), style = typo.bodySmall, color = cs.onSurfaceVariant)
                                }
                                Text(examHeadline(repo, e), style = typo.titleMedium, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 记录
// ---------------------------------------------------------------------------

@Composable
private fun MiuixRecordsScreen(repo: Repo, onDetail: (String) -> Unit) {
    val state = repo.state
    var filter by remember { mutableStateOf("__all") }
    val exams = state.exams
        .sortedWith(compareByDescending<Exam> { it.date }.thenByDescending { it.createdAt })
        .filter { filter == "__all" || it.type == filter }
    AppLazyPage(
        title = repo.t("记录", "Records"),
        isBlurEnabled = true,
        extraBottomPadding = 104.dp
    ) {
        item(key = "records-chips") {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Chip(repo.t("全部", "All"), filter == "__all") { filter = "__all" }
                TYPES.forEach { t -> Chip(typeLabel(repo, t), filter == t) { filter = t } }
            }
        }
        if (exams.isEmpty()) {
            item(key = "records-empty") {
                AppSectionCard(topSpace = 12.dp) {
                    EmptyHint(
                        repo.t("还没有记录", "No records yet"),
                        repo.t("换一个筛选类型，或点击加号记一次考试", "Try another filter, or tap + to add an exam")
                    )
                }
            }
        } else {
            items(exams, key = { it.id }) { e ->
                AppSectionCard(topSpace = 12.dp) {
                    Column(Modifier.fillMaxWidth().clickable { onDetail(e.id) }) {
                        MiuixExamBody(repo, e)
                    }
                }
            }
        }
        item(key = "records-tail") { Spacer(Modifier.height(16.dp)) }
    }
}

// ---------------------------------------------------------------------------
// 详情
// ---------------------------------------------------------------------------

@Composable
private fun MiuixDetailScreen(repo: Repo, onEdit: (String) -> Unit) {
    val state = repo.state
    val exam = repo.detailId?.let { id -> state.exams.firstOrNull { it.id == id } }
    val cs = MaterialTheme.colorScheme
    val typo = MaterialTheme.typography
    SubPageScaffold(
        title = repo.t("考试详情", "Exam details"),
        isBlurEnabled = true,
        onBack = { repo.sub = null }
    ) { padding ->
        val behavior = LocalSubPageScrollBehavior.current
        val listState = rememberLazyListState()
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().then(
                if (behavior != null) Modifier.pageScrollModifiers(true, behavior, listState) else Modifier
            ),
            contentPadding = padding
        ) {
            if (exam == null) {
                item {
                    AppSectionCard(topSpace = 12.dp) {
                        EmptyHint(
                            repo.t("考试不存在", "Exam not found"),
                            repo.t("它可能已被删除或同步覆盖", "It may have been deleted or overwritten by sync")
                        )
                    }
                }
            } else {
                item {
                    AppSectionCard(topSpace = 12.dp) {
                        MiuixHeroBody(repo, exam, previousOf(state, exam))
                    }
                }
                val partial = exam.partial
                val hasRanks = (!partial && exam.ranks.isNotEmpty()) || exam.subjectRanks.isNotEmpty()
                if (hasRanks) {
                    item {
                        AppSectionCard(title = repo.t("排名", "Ranks"), topSpace = 12.dp) {
                            if (!partial && exam.ranks.isNotEmpty()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    exam.ranks["class"]?.let { Text(repo.t("总分班排 ", "Total class #") + it, style = typo.bodyMedium) }
                                    exam.ranks["grade"]?.let { Text(repo.t("总分年排 ", "Total grade #") + it, style = typo.bodyMedium) }
                                }
                            }
                            state.subjects.forEach { s ->
                                val r = exam.subjectRanks[s.id] ?: return@forEach
                                if (r["class"] != null || r["grade"] != null) {
                                    Spacer(Modifier.height(8.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(8.dp).clip(CircleShape).background(subjectColor(s.color)))
                                        Spacer(Modifier.width(8.dp))
                                        Text(s.name, style = typo.bodyMedium, modifier = Modifier.weight(1f))
                                        r["class"]?.let { Text(repo.t("班排 ", "Class #") + it + "   ", style = typo.bodySmall, color = cs.onSurfaceVariant) }
                                        r["grade"]?.let { Text(repo.t("年排 ", "Grade #") + it, style = typo.bodySmall, color = cs.onSurfaceVariant) }
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    Box(Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                        SBButton(
                            repo.t("编辑", "Edit"),
                            { onEdit(exam.id) },
                            Modifier.fillMaxWidth(),
                            primary = true,
                            icon = Icons.Rounded.Edit
                        )
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

// ---------------------------------------------------------------------------
// 趋势
// ---------------------------------------------------------------------------

@Composable
private fun MiuixTrendScreen(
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
    val cs = MaterialTheme.colorScheme
    val typo = MaterialTheme.typography

    AppLazyPage(
        title = repo.t("趋势", "Trends"),
        isBlurEnabled = true,
        extraBottomPadding = 104.dp
    ) {
        item(key = "trend-content") {
            Column(Modifier.fillMaxWidth()) {
                Box(Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                    Column(Modifier.fillMaxWidth()) {
                        PillSeg(listOf(repo.t("总分", "Total"), repo.t("单科", "Subject")), mode.coerceIn(0, 1)) { onMode(it) }
                        if (mode == 1) {
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                state.subjects.forEachIndexed { i, s -> Chip(s.name, si == i) { onSubject(i) } }
                            }
                        }
                    }
                }
                Box(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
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
                }
                if (points.isNotEmpty()) {
                    AppSectionCard(title = repo.t("各次成绩", "Data points"), topSpace = 4.dp) {
                        points.reversed().forEach { p ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    p.date + " · " + p.name,
                                    Modifier.weight(1f),
                                    style = typo.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(fmtNum(p.value ?: 0.0) + unit, style = typo.titleSmall, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    AppSectionCard(topSpace = 0.dp) {
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenRanks(if (mode == 1) subject?.id else null) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(repo.t("排名变化", "Rank trends"), style = typo.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text(repo.t("查看班排与年排折线图", "Class and grade rank charts"), style = typo.bodySmall, color = cs.onSurfaceVariant)
                            }
                            Icon(Icons.Rounded.ArrowForward, contentDescription = null, tint = cs.onSurfaceVariant)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 排名
// ---------------------------------------------------------------------------

@Composable
private fun MiuixRankScreen(repo: Repo, subjectId: String?) {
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
    SubPageScaffold(
        title = scopeName + repo.t(" · 排名", " · Ranks"),
        isBlurEnabled = true,
        onBack = { repo.sub = null }
    ) { padding ->
        val behavior = LocalSubPageScrollBehavior.current
        val listState = rememberLazyListState()
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().then(
                if (behavior != null) Modifier.pageScrollModifiers(true, behavior, listState) else Modifier
            ),
            contentPadding = padding,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Box(Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                    ChartCard(
                        repo = repo,
                        title = repo.t("班排", "Class rank"),
                        points = classPoints,
                        color = MaterialTheme.colorScheme.primary,
                        invert = true,
                        unit = repo.t(" 名", ""),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            item {
                Box(Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                    ChartCard(
                        repo = repo,
                        title = repo.t("年排", "Grade rank"),
                        points = gradePoints,
                        color = MaterialTheme.colorScheme.tertiary,
                        invert = true,
                        unit = repo.t(" 名", ""),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

// ---------------------------------------------------------------------------
// 统计
// ---------------------------------------------------------------------------

@Composable
private fun MiuixStatsScreen(repo: Repo) {
    val state = repo.state
    val exams = state.exams.filter { it.scores.isNotEmpty() }
    val fullSorted = exams.filter { !it.partial }.sortedWith(compareBy<Exam> { it.date }.thenBy { it.createdAt })
    val totals = fullSorted.map { it.scores.values.sum() }
    val avg = if (totals.isEmpty()) 0.0 else totals.average()
    val best = totals.maxOrNull() ?: 0.0
    val latest = totals.lastOrNull()
    val cs = MaterialTheme.colorScheme
    val typo = MaterialTheme.typography

    AppLazyPage(
        title = repo.t("统计", "Statistics"),
        isBlurEnabled = true,
        extraBottomPadding = 104.dp
    ) {
        item(key = "stats-content") {
            Column(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                    MiuixStatTile(repo.t("考试次数", "Exams"), exams.size.toString(), Modifier.weight(1f))
                    MiuixStatTile(repo.t("平均总分", "Avg total"), fmtNum(Math.round(avg * 10) / 10.0), Modifier.weight(1f))
                }
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                    MiuixStatTile(repo.t("最高总分", "Best total"), fmtNum(best), Modifier.weight(1f))
                    MiuixStatTile(repo.t("最近总分", "Latest"), if (latest == null) "—" else fmtNum(latest), Modifier.weight(1f))
                }
                AppSectionCard(title = repo.t("各科表现", "By subject"), topSpace = 0.dp) {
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
                                    Text(s.name, style = typo.bodyLarge)
                                    Text(
                                        repo.t("均分 ", "Avg ") + fmtNum(Math.round(a * 10) / 10.0) + " · " + repo.t("最高 ", "Best ") + fmtNum(m) + " · " + vs.size + repo.t(" 次", " times"),
                                        style = typo.bodySmall, color = cs.onSurfaceVariant
                                    )
                                }
                                Text(
                                    fmtNum(Math.round(a * 10) / 10.0),
                                    style = typo.titleMedium, fontWeight = FontWeight.SemiBold, color = subjectColor(s.color)
                                )
                            }
                        }
                    }
                }
                val classRanks = exams.mapNotNull { it.ranks["class"] }
                val gradeRanks = exams.mapNotNull { it.ranks["grade"] }
                if (classRanks.isNotEmpty() || gradeRanks.isNotEmpty()) {
                    AppSectionCard(title = repo.t("排名表现", "Ranks"), topSpace = 0.dp) {
                        if (classRanks.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                repo.t("班排：最好 ", "Class rank: best ") + classRanks.min() + repo.t("，平均 ", ", avg ") + fmtNum(Math.round(classRanks.average() * 10) / 10.0),
                                style = typo.bodyMedium
                            )
                        }
                        if (gradeRanks.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                repo.t("年排：最好 ", "Grade rank: best ") + gradeRanks.min() + repo.t("，平均 ", ", avg ") + fmtNum(Math.round(gradeRanks.average() * 10) / 10.0),
                                style = typo.bodyMedium
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 我的
// ---------------------------------------------------------------------------

@Composable
private fun MiuixMineScreen(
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
    val cs = MaterialTheme.colorScheme
    val typo = MaterialTheme.typography

    AppLazyPage(
        title = repo.t("我的", "Me"),
        isBlurEnabled = true,
        extraBottomPadding = 104.dp
    ) {
        item(key = "mine-content") {
            Column(Modifier.fillMaxWidth()) {
                AppSectionCard(topSpace = 12.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(repo.t("目标分数", "Targets"), style = typo.titleMedium, fontWeight = FontWeight.SemiBold)
                            val tt = state.settings.targetTotal
                            Text(
                                if (tt != null) repo.t("总分目标 ", "Target total ") + fmtNum(tt) + repo.t(" 分", " pts") else repo.t("未设置目标总分", "No total target set"),
                                style = typo.bodySmall, color = cs.onSurfaceVariant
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
                                    Text(s.name, Modifier.weight(1f), style = typo.bodyMedium)
                                    Text(fmtNum(t) + repo.t(" 分", " pts"), style = typo.bodyMedium, color = cs.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
                AppSectionCard(title = repo.t("科目管理", "Subjects"), topSpace = 0.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Spacer(Modifier.weight(1f))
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
                                Text(s.name + (if (s.scaled) " · " + repo.t("赋分", "Scaled") else ""), style = typo.bodyLarge)
                                Text(repo.t("满分 ", "Full ") + fmtNum(s.full), style = typo.bodySmall, color = cs.onSurfaceVariant)
                            }
                            IconButton(onClick = { subjectDialog = s }) {
                                Icon(Icons.Rounded.Edit, contentDescription = repo.t("编辑", "Edit"))
                            }
                            IconButton(onClick = { deleteSubject = s }) {
                                Icon(Icons.Rounded.Delete, contentDescription = repo.t("删除", "Delete"))
                            }
                        }
                    }
                }
                AppSectionCard(title = repo.t("数据备份", "Backup"), topSpace = 0.dp) {
                    Text(
                        repo.t(
                            "默认保存在本机；填写 GitHub 同步后可备份到私有仓库。旧版备份文本也可直接导入。",
                            "Stored on this device by default; configure GitHub sync to back up to a private repo. Legacy backup text can be imported too."
                        ),
                        style = typo.bodySmall, color = cs.onSurfaceVariant
                    )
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
                    Text(
                        repo.t("剪贴板导入：先复制备份文本，再点“粘贴导入文本”。", "Clipboard import: copy backup text first, then tap Paste & import."),
                        style = typo.bodySmall, color = cs.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    if (addSubject) MiuixSubjectDialog(repo, null) { addSubject = false }
    subjectDialog?.let { s -> MiuixSubjectDialog(repo, s) { subjectDialog = null } }
    deleteSubject?.let { s ->
        MiuixConfirmDialog(
            title = repo.t("删除科目", "Delete subject"),
            message = repo.t("删除科目「", "Delete subject \"") + s.name + repo.t("」会从所有考试中移除该科的成绩与排名，并同步到云端；此操作不可恢复，确定删除？", "\": this removes its scores and ranks from all exams and syncs the removal to the cloud. This cannot be undone. Delete?"),
            confirmText = repo.t("删除", "Delete"),
            dismissText = repo.t("取消", "Cancel"),
            danger = true,
            onDismiss = { deleteSubject = null },
            onConfirm = {
                repo.deleteSubject(s.id)
                deleteSubject = null
                repo.toast(repo.t("已删除科目", "Subject deleted"))
            }
        )
    }
    if (targetDialog) MiuixTargetDialog(repo) { targetDialog = false }
    if (clearDialog) {
        MiuixConfirmDialog(
            title = repo.t("清空所有数据", "Clear all data"),
            message = repo.t("所有考试记录、科目与目标都会被清空，且会通过同步删除云端对应记录（保留 tombstones）。", "All exams, subjects and targets will be cleared, and removals will propagate through sync via tombstones."),
            confirmText = repo.t("清空", "Clear"),
            dismissText = repo.t("取消", "Cancel"),
            danger = true,
            onDismiss = { clearDialog = false },
            onConfirm = {
                repo.clearAll()
                clearDialog = false
                repo.toast(repo.t("已清空", "Cleared"))
            }
        )
    }
}

// ---------------------------------------------------------------------------
// 设置
// ---------------------------------------------------------------------------

@Composable
private fun MiuixSettingsScreen(repo: Repo) {
    val cs = MaterialTheme.colorScheme
    val typo = MaterialTheme.typography
    SubPageScaffold(
        title = repo.t("设置", "Settings"),
        isBlurEnabled = true,
        onBack = { repo.sub = null }
    ) { padding ->
        val behavior = LocalSubPageScrollBehavior.current
        val listState = rememberLazyListState()
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().then(
                if (behavior != null) Modifier.pageScrollModifiers(true, behavior, listState) else Modifier
            ),
            contentPadding = padding
        ) {
            item(key = "settings-appearance") {
                AppSectionCard(title = repo.t("外观", "Appearance"), topSpace = 12.dp) {
                    Text(repo.t("主题", "Theme"), style = typo.labelMedium, color = cs.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    PillSeg(
                        listOf(repo.t("跟随系统", "System"), repo.t("浅色", "Light"), repo.t("深色", "Dark")),
                        when (repo.theme) { "light" -> 1; "dark" -> 2; else -> 0 }
                    ) { idx -> repo.applyTheme(listOf("auto", "light", "dark")[idx]) }
                    Spacer(Modifier.height(14.dp))
                    Text(repo.t("强调色", "Accent color"), style = typo.labelMedium, color = cs.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ACCENTS.forEach { a ->
                            val sel = repo.accent == a
                            Box(
                                Modifier.size(40.dp).clip(CircleShape)
                                    .background(Color(ACCENT_SPECS[a]?.lp ?: 0xFF6750A4))
                                    .border(3.dp, if (sel) cs.onSurface else Color.Transparent, CircleShape)
                                    .clickable { repo.applyAccent(a) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (sel) Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(repo.t("界面风格", "Interface style"), style = typo.labelMedium, color = cs.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    PillSeg(
                        listOf(repo.t("Material 3", "Material 3"), repo.t("MiuiX", "MiuiX")),
                        if (repo.uiStyle == "miuix") 1 else 0
                    ) { idx -> repo.applyUiStyle(if (idx == 1) "miuix" else "material") }
                }
            }
            item(key = "settings-language") {
                AppSectionCard(title = repo.t("语言", "Language"), topSpace = 0.dp) {
                    PillSeg(listOf("简体中文", "English"), if (repo.lang == "en") 1 else 0) { idx ->
                        repo.applyLang(if (idx == 1) "en" else "zh")
                    }
                }
            }
            item(key = "settings-update") {
                AppSectionCard(title = repo.t("更新", "Updates"), topSpace = 0.dp) {
                    UpdateBlock(repo)
                }
            }
            item(key = "settings-about") {
                AppSectionCard(topSpace = 0.dp) {
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { repo.sub = "about" }.padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = cs.primary)
                        Spacer(Modifier.width(10.dp))
                        Text(repo.t("关于", "About"), style = typo.bodyLarge, modifier = Modifier.weight(1f))
                        Icon(Icons.Rounded.ArrowForward, contentDescription = null, tint = cs.onSurfaceVariant)
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

// ---------------------------------------------------------------------------
// 关于
// ---------------------------------------------------------------------------

@Composable
private fun MiuixAboutScreen(repo: Repo) {
    val cs = MaterialTheme.colorScheme
    val typo = MaterialTheme.typography
    val version = BuildConfig.GIT_COMMIT.take(7).ifEmpty { repo.t("本地构建", "local build") }
    val features = listOf(
        Triple(Icons.Rounded.Home, repo.t("离线优先", "Offline first"), repo.t("不联网也能完整使用，数据保存在本机", "Fully usable without network; data stays on this device")),
        Triple(Icons.Rounded.ShowChart, repo.t("成绩趋势", "Score trends"), repo.t("总分、单科与排名折线图，平滑揭示动画", "Smooth animated charts for totals, subjects and ranks")),
        Triple(Icons.Rounded.Sync, repo.t("GitHub 同步", "GitHub sync"), repo.t("私有仓库按考试合并，冲突可手动选择", "Private repo merge by exam, manual conflict choice")),
        Triple(Icons.Rounded.FileDownload, repo.t("备份迁移", "Backup"), repo.t("JSON 文件导入导出，也可复制粘贴文本", "Export and import JSON files, or copy and paste text")),
        Triple(Icons.Rounded.Settings, repo.t("外观与语言", "Appearance"), repo.t("浅色、深色与跟随系统，五种强调色，中英双语", "Light, dark or system, five accents, Chinese and English"))
    )
    SubPageScaffold(
        title = repo.t("关于", "About"),
        isBlurEnabled = true,
        onBack = { repo.sub = "settings" }
    ) { padding ->
        val behavior = LocalSubPageScrollBehavior.current
        val listState = rememberLazyListState()
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().then(
                if (behavior != null) Modifier.pageScrollModifiers(true, behavior, listState) else Modifier
            ),
            contentPadding = padding
        ) {
            item(key = "about-hero") {
                AppSectionCard(topSpace = 12.dp) {
                    Box(
                        Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(20.dp)).background(
                            Brush.verticalGradient(listOf(cs.primaryContainer.copy(alpha = 0.9f), cs.surfaceContainerLow.copy(alpha = 0.15f)))
                        )
                    )
                    Column(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(R.mipmap.ic_launcher),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(78.dp).clip(RoundedCornerShape(20.dp))
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(repo.t("成绩本", "Scorebook"), style = typo.headlineSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(shape = RoundedCornerShape(50), color = cs.surfaceContainerHigh) {
                                Text("v" + APP_VERSION, Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = typo.labelMedium, color = cs.onSurfaceVariant)
                            }
                            Surface(shape = RoundedCornerShape(50), color = cs.surfaceContainerHigh) {
                                Text(version, Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = typo.labelMedium, color = cs.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(repo.t("记录每一次进步", "Track every step"), style = typo.bodyMedium, color = cs.onSurfaceVariant)
                    }
                }
            }
            item(key = "about-overview") {
                AppSectionCard(title = repo.t("简介", "Overview"), topSpace = 0.dp) {
                    Text(
                        repo.t(
                            "原生 Android 成绩记录应用，使用 Kotlin 与 Jetpack Compose 构建。成绩与设置保存在本机，离线可用；也可以连接你自己的 GitHub 私有仓库同步。",
                            "Native Android grade tracker built with Kotlin and Jetpack Compose. Grades and settings stay on this device and work offline; you can also sync with your own private GitHub repository."
                        ),
                        style = typo.bodySmall, color = cs.onSurfaceVariant
                    )
                }
            }
            item(key = "about-features") {
                AppSectionCard(title = repo.t("特性", "Features"), topSpace = 0.dp) {
                    features.forEachIndexed { i, f ->
                        if (i > 0) Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = RoundedCornerShape(12.dp), color = cs.primaryContainer, modifier = Modifier.size(36.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(f.first, contentDescription = null, tint = cs.onPrimaryContainer, modifier = Modifier.size(20.dp))
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(f.second, style = typo.bodyLarge, fontWeight = FontWeight.Medium)
                                Text(f.third, style = typo.bodySmall, color = cs.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            item(key = "about-update") {
                AppSectionCard(title = repo.t("检查更新", "Check for updates"), topSpace = 0.dp) {
                    UpdateBlock(repo)
                }
            }
            item(key = "about-repo") {
                AppSectionCard(topSpace = 0.dp) {
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .clickable { openUrl(repo.ctx, "https://github.com/" + UPDATE_REPO) }.padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = CircleShape, color = cs.primaryContainer, modifier = Modifier.size(40.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = cs.onPrimaryContainer, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(repo.t("GitHub 仓库", "GitHub repository"), style = typo.bodyLarge, fontWeight = FontWeight.Medium)
                            Text("github.com/" + UPDATE_REPO, style = typo.bodySmall, color = cs.onSurfaceVariant)
                        }
                        Icon(Icons.Rounded.ArrowForward, contentDescription = null, tint = cs.onSurfaceVariant)
                    }
                }
            }
            item(key = "about-contributors") {
                AppSectionCard(title = repo.t("贡献者", "Contributors"), topSpace = 0.dp) {
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .clickable { openUrl(repo.ctx, "https://github.com/katiusu") }.padding(vertical = 6.dp),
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
                            Text(repo.t("远方缘分的天空", "远方缘分的天空"), style = typo.bodyLarge, fontWeight = FontWeight.Medium)
                            Text("@katiusu", style = typo.bodySmall, color = cs.onSurfaceVariant)
                        }
                        Icon(Icons.Rounded.ArrowForward, contentDescription = null, tint = cs.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .clickable { openUrl(repo.ctx, "https://github.com/Epsilune") }.padding(vertical = 6.dp),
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
                            Text("Epsilune", style = typo.bodyLarge, fontWeight = FontWeight.Medium)
                            Text("@Epsilune", style = typo.bodySmall, color = cs.onSurfaceVariant)
                        }
                        Icon(Icons.Rounded.ArrowForward, contentDescription = null, tint = cs.onSurfaceVariant)
                    }
                }
            }
            item(key = "about-credits") {
                AppSectionCard(topSpace = 0.dp) {
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { repo.sub = "credits" }.padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Code, contentDescription = null, tint = cs.primary)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(repo.t("开源致谢", "Credits"), style = typo.bodyLarge, fontWeight = FontWeight.Medium)
                            Text(repo.t("名称与地址", "Names and addresses"), style = typo.bodySmall, color = cs.onSurfaceVariant)
                        }
                        Icon(Icons.Rounded.ArrowForward, contentDescription = null, tint = cs.onSurfaceVariant)
                    }
                }
            }
            item(key = "about-license") {
                AppSectionCard(title = repo.t("许可证与隐私", "License and privacy"), topSpace = 0.dp) {
                    Text(
                        repo.t(
                            "本项目以 Apache-2.0 许可证开源。成绩数据仅保存在本机；只有你配置 GitHub 同步后才会向你指定的仓库发送数据，Token 仅保存在本机，不写入备份与云端文件。",
                            "This project is open source under Apache-2.0. Grades stay on this device; data is sent to your chosen repository only after you configure GitHub sync. The token is stored on this device and never written to backups or cloud files."
                        ),
                        style = typo.bodySmall, color = cs.onSurfaceVariant
                    )
                }
            }
            item(key = "about-footer") {
                Text(
                    repo.t("成绩本 · 用 Kotlin 原生构建", "Scorebook · built natively with Kotlin"),
                    Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 28.dp),
                    style = typo.bodySmall, color = cs.onSurfaceVariant, textAlign = TextAlign.Center
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 开源致谢
// ---------------------------------------------------------------------------

@Composable
private fun MiuixCreditsScreen(repo: Repo) {
    val cs = MaterialTheme.colorScheme
    val typo = MaterialTheme.typography
    val items = listOf(
        Triple("Jetpack Compose · Material 3", "Apache-2.0", "https://developer.android.com/jetpack/compose"),
        Triple("m3e-canvas", "MIT", "https://github.com/lnkiai/m3e-canvas"),
        Triple("ui-moments", "MIT", "https://github.com/guanmo-ai/ui-moments")
    )
    SubPageScaffold(
        title = repo.t("开源致谢", "Credits"),
        isBlurEnabled = true,
        onBack = { repo.sub = "about" }
    ) { padding ->
        val behavior = LocalSubPageScrollBehavior.current
        val listState = rememberLazyListState()
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().then(
                if (behavior != null) Modifier.pageScrollModifiers(true, behavior, listState) else Modifier
            ),
            contentPadding = padding
        ) {
            items(items, key = { it.first }) { c ->
                AppSectionCard(topSpace = 12.dp) {
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .clickable { openUrl(repo.ctx, c.third) }.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(c.first, style = typo.bodyLarge, fontWeight = FontWeight.Medium)
                                Spacer(Modifier.width(8.dp))
                                Surface(shape = RoundedCornerShape(50), color = cs.surfaceContainerHigh) {
                                    Text(c.second, Modifier.padding(horizontal = 8.dp, vertical = 2.dp), style = typo.labelSmall, color = cs.onSurfaceVariant)
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(c.third, style = typo.bodySmall, color = cs.onSurfaceVariant)
                        }
                        Icon(Icons.Rounded.ArrowForward, contentDescription = null, tint = cs.onSurfaceVariant)
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

// ---------------------------------------------------------------------------
// GitHub 同步
// ---------------------------------------------------------------------------

@Composable
private fun MiuixSyncScreen(repo: Repo) {
    val scope = rememberCoroutineScope()
    val s = repo.sync
    var repoText by remember { mutableStateOf(s.repo) }
    var branchText by remember { mutableStateOf(s.branch) }
    var pathText by remember { mutableStateOf(s.path) }
    var tokenText by remember { mutableStateOf(s.token) }
    var autoPull by remember { mutableStateOf(s.autoPull) }
    fun buildCfg(): SyncCfg = s.copy(
        repo = repoText.trim(),
        branch = branchText.trim().ifEmpty { "main" },
        path = pathText.trim().ifEmpty { "data/scorebook.json" },
        token = tokenText.trim(),
        autoPull = autoPull
    )
    val cs = MaterialTheme.colorScheme
    val typo = MaterialTheme.typography
    SubPageScaffold(
        title = repo.t("GitHub 同步", "GitHub sync"),
        isBlurEnabled = true,
        onBack = { repo.sub = null }
    ) { padding ->
        val behavior = LocalSubPageScrollBehavior.current
        val listState = rememberLazyListState()
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().then(
                if (behavior != null) Modifier.pageScrollModifiers(true, behavior, listState) else Modifier
            ),
            contentPadding = padding
        ) {
            item(key = "sync-status") {
                AppSectionCard(topSpace = 12.dp) {
                    val configured = parseRepo(s.repo) != null && s.token.isNotBlank()
                    Text(
                        if (configured) repo.t("已配置同步", "Sync configured") else repo.t("未配置同步", "Sync not configured"),
                        style = typo.titleMedium, fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        repo.t("状态：", "Status: ") + if (repo.busy) repo.t("同步中…", "syncing...") else if (s.lastSyncAt > 0) java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date(s.lastSyncAt)) else repo.t("尚未同步", "not synced yet"),
                        style = typo.bodySmall, color = cs.onSurfaceVariant
                    )
                    if (s.lastError.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(s.lastError, style = typo.bodySmall, color = cs.error)
                    }
                }
            }
            item(key = "sync-config") {
                AppSectionCard(title = repo.t("配置", "Configuration"), topSpace = 0.dp) {
                    SBField(repoText, { repoText = it }, repo.t("仓库（owner/repo）", "Repository (owner/repo)"), Modifier.fillMaxWidth(), placeholder = "katiusu/scorebook-data")
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SBField(branchText, { branchText = it }, repo.t("分支", "Branch"), Modifier.weight(1f))
                        SBField(pathText, { pathText = it }, repo.t("文件路径", "File path"), Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    SBField(tokenText, { tokenText = it }, repo.t("Token（Fine-grained PAT）", "Token (fine-grained PAT)"), Modifier.fillMaxWidth(), password = true)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        repo.t("Token 只需要该私有仓库的 Contents 读写权限；只保存在本机，不写入备份与云端文件。", "The token needs Contents read/write on that private repository only. It is stored on this device and never written to backups or the cloud file."),
                        style = typo.bodySmall, color = cs.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(repo.t("启动时自动拉取", "Auto pull at launch"), style = typo.bodyLarge)
                            Text(repo.t("启动后在后台拉取并合并云端改动", "Pull and merge cloud changes in background at launch"), style = typo.bodySmall, color = cs.onSurfaceVariant)
                        }
                        Switch(checked = autoPull, onCheckedChange = { autoPull = it })
                    }
                    Spacer(Modifier.height(10.dp))
                    SBButton(repo.t("保存配置", "Save configuration"), {
                        repo.saveSync(buildCfg())
                        repo.toast(repo.t("已保存同步配置", "Sync configuration saved"))
                    }, Modifier.fillMaxWidth(), primary = false)
                }
            }
            item(key = "sync-actions") {
                AppSectionCard(title = repo.t("同步操作", "Actions"), topSpace = 0.dp) {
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
                    Text(
                        repo.t("合并规则：按考试 id 比较更新时间，新的覆盖旧的；删除会记录 tombstone 并传播；同一条记录两边更新时间相同但内容不同会弹窗让你选择云端或本地。", "Merge rules: exams are matched by id and the newer updatedAt wins; deletions are recorded as tombstones and propagate; if both sides changed the same item with the same timestamp, you choose cloud or local."),
                        style = typo.bodySmall, color = cs.onSurfaceVariant
                    )
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

// ---------------------------------------------------------------------------
// 录入 / 编辑考试
// ---------------------------------------------------------------------------

@Composable
private fun MiuixEntryScreen(repo: Repo) {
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
    val cs = MaterialTheme.colorScheme
    val typo = MaterialTheme.typography

    fun hasEntered(): Boolean =
        name.isNotBlank() || note.isNotBlank() ||
            scoreText.values.any { it.isNotBlank() } ||
            classRank.isNotBlank() || gradeRank.isNotBlank() ||
            subjectRankText.values.any { it.isNotBlank() }

    fun switchMode(toSingle: Boolean) {
        single = toSingle
        if (toSingle) {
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

    val title = if (existing == null) repo.t("记一次考试", "Add exam") else repo.t("编辑考试", "Edit exam")
    val onBack: () -> Unit = {
        if (repo.entryFromDetail) {
            repo.entryFromDetail = false
            repo.sub = "detail"
        } else {
            repo.sub = null
        }
    }

    Box(Modifier.fillMaxSize()) {
        SubPageScaffold(
            title = title,
            isBlurEnabled = true,
            onBack = onBack
        ) { padding ->
            val behavior = LocalSubPageScrollBehavior.current
            val listState = rememberLazyListState()
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().imePadding().then(
                    if (behavior != null) Modifier.pageScrollModifiers(true, behavior, listState) else Modifier
                ),
                contentPadding = padding
            ) {
                item(key = "entry-form") {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Spacer(Modifier.height(4.dp))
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
                            Text(repo.t("类型", "Type"), style = typo.labelMedium, color = cs.onSurfaceVariant)
                            Spacer(Modifier.height(6.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                TYPES.forEach { t -> Chip(typeLabel(repo, t), type == t) { type = t } }
                            }
                        }
                        Column {
                            Text(repo.t("模式", "Mode"), style = typo.labelMedium, color = cs.onSurfaceVariant)
                            Spacer(Modifier.height(6.dp))
                            PillSeg(listOf(repo.t("全科", "All subjects"), repo.t("单科", "Single subject")), if (single) 1 else 0) { sel ->
                                val toSingle = sel == 1
                                if (toSingle != single) {
                                    if (hasEntered()) pendingMode = toSingle else switchMode(toSingle)
                                }
                            }
                        }
                        if (single) {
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
                        AppSectionCard(title = repo.t("分数", "Scores"), topSpace = 0.dp) {
                            if (shownSubjects.isEmpty()) {
                                Text(repo.t("请选择一个科目", "Select one subject"), style = typo.bodySmall, color = cs.onSurfaceVariant)
                            }
                            shownSubjects.forEach { s ->
                                Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                        Box(Modifier.size(8.dp).clip(CircleShape).background(subjectColor(s.color)))
                                        Spacer(Modifier.width(8.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(s.name, style = typo.bodyLarge)
                                            Text(repo.t("满分 ", "Full ") + fmtNum(s.full), style = typo.bodySmall, color = cs.onSurfaceVariant)
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        SBField(scoreText[s.id] ?: "", { v -> scoreText[s.id] = v }, repo.t("分数", "Score"), Modifier.width(130.dp), numeric = true)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().padding(start = 16.dp)) {
                                        SBField(
                                            subjectRankText[s.id + ":c"] ?: "",
                                            { v -> subjectRankText[s.id + ":c"] = v.filter { c -> c.isDigit() } },
                                            repo.t("班排（选填）", "Class rank (opt.)"),
                                            Modifier.weight(1f), numeric = true
                                        )
                                        SBField(
                                            subjectRankText[s.id + ":g"] ?: "",
                                            { v -> subjectRankText[s.id + ":g"] = v.filter { c -> c.isDigit() } },
                                            repo.t("年排（选填）", "Grade rank (opt.)"),
                                            Modifier.weight(1f), numeric = true
                                        )
                                    }
                                }
                            }
                        }
                        if (!single) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                SBField(classRank, { classRank = it.filter { c -> c.isDigit() } }, repo.t("总分班排", "Total class rank"), Modifier.weight(1f), numeric = true)
                                SBField(gradeRank, { gradeRank = it.filter { c -> c.isDigit() } }, repo.t("总分年排", "Total grade rank"), Modifier.weight(1f), numeric = true)
                            }
                        }
                        SBField(note, { note = it }, repo.t("备注", "Note"), Modifier.fillMaxWidth(), singleLine = false, maxLines = 3)
                        AppSectionCard(topSpace = 0.dp) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    if (single) repo.t("分数合计（不计入总分）", "Subtotal (not a total)") else repo.t("总分预览", "Total preview"),
                                    style = typo.bodyMedium, color = cs.onSurfaceVariant, modifier = Modifier.weight(1f)
                                )
                                Text(fmtNum(Math.round(total * 10) / 10.0), style = typo.headlineSmall, fontWeight = FontWeight.Bold, color = cs.primary)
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
                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
        if (aiOpen) {
            MiuixAiFillPage(repo, subjects, onClose = { aiOpen = false }) { draft ->
                applyDraft(draft)
                aiOpen = false
                repo.toast(repo.t("已导入，请检查后保存", "Imported; review and save"))
            }
        }
    }

    if (showPicker) {
        ExamDatePicker(repo, date) { pickedDate ->
            date = pickedDate
            showPicker = false
        }
    }
    pendingMode?.let { toSingle ->
        MiuixConfirmDialog(
            title = repo.t("切换模式", "Switch mode"),
            message = if (toSingle) repo.t("切换为单科会清空已填写的总分排名和科目选择，确定切换？", "Switching to single subject will clear the total ranks and subject selection. Switch?")
            else repo.t("切换为全科会恢复显示所有科目，确定切换？", "Switching to all subjects will show every subject. Switch?"),
            confirmText = repo.t("切换", "Switch"),
            dismissText = repo.t("取消", "Cancel"),
            onDismiss = { pendingMode = null },
            onConfirm = {
                switchMode(toSingle)
                pendingMode = null
            }
        )
    }
    pendingSubject?.let { sid ->
        val targetName = subjects.firstOrNull { it.id == sid }?.name ?: ""
        MiuixConfirmDialog(
            title = repo.t("切换科目", "Switch subject"),
            message = repo.t("切换科目会清空当前已选科目的分数与排名，确定切换到「", "Switching clears the current subject's scores and ranks. Switch to \"") + targetName + repo.t("」？", "\"?"),
            confirmText = repo.t("切换", "Switch"),
            dismissText = repo.t("取消", "Cancel"),
            onDismiss = { pendingSubject = null },
            onConfirm = {
                switchSubject(sid)
                pendingSubject = null
            }
        )
    }
    if (confirmDelete && existing != null) {
        MiuixConfirmDialog(
            title = repo.t("删除考试", "Delete exam"),
            message = repo.t("确定删除「", "Delete \"") + existing.name + repo.t("」？此操作会同步到云端。", "\"? This deletion syncs to the cloud."),
            confirmText = repo.t("删除", "Delete"),
            dismissText = repo.t("取消", "Cancel"),
            danger = true,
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

// ---------------------------------------------------------------------------
// AI 填写页（全屏浮层）
// ---------------------------------------------------------------------------

@Composable
private fun MiuixAiFillPage(
    repo: Repo,
    subjects: List<Subject>,
    onClose: () -> Unit,
    onImport: (ExamDraft) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val prompt = remember(subjects) { buildAiPrompt(subjects) }
    var copied by remember { mutableStateOf(false) }
    val cs = MaterialTheme.colorScheme
    val typo = MaterialTheme.typography
    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }
    BackHandler { onClose() }
    SubPageScaffold(
        title = repo.t("用 AI 生成 JSON 填写", "Generate JSON with AI"),
        isBlurEnabled = true,
        onBack = onClose
    ) { padding ->
        val behavior = LocalSubPageScrollBehavior.current
        val listState = rememberLazyListState()
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().then(
                if (behavior != null) Modifier.pageScrollModifiers(true, behavior, listState) else Modifier
            ),
            contentPadding = padding
        ) {
            item {
                Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Spacer(Modifier.height(4.dp))
                    AppSectionCard(topSpace = 0.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = cs.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(repo.t("三步填好成绩", "Fill scores in three steps"), style = typo.titleMedium, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            repo.t(
                                "1. 点下面的「复制提示词」，复制到任意 AI 聊天 App。\n2. 粘贴提示词，用语音说出这次考试的成绩；信息不够时 AI 会先追问，回答完它再输出 JSON。\n3. 复制 AI 返回的 JSON，回到这里点「从剪贴板导入 JSON」，自动回填到录入页。",
                                "1. Tap \"Copy prompt\" below and paste it into any AI chat app.\n2. Paste the prompt and dictate this exam by voice; the AI asks first if anything is missing, then outputs JSON.\n3. Copy the JSON the AI returns, come back and tap \"Import JSON from clipboard\" to fill the form."
                            ),
                            style = typo.bodyMedium, color = cs.onSurfaceVariant
                        )
                    }
                    SBButton(
                        if (copied) repo.t("已复制提示词", "Prompt copied") else repo.t("复制提示词", "Copy prompt"),
                        {
                            clipboard.setText(AnnotatedString(prompt))
                            copied = true
                            repo.toast(repo.t("提示词已复制，去 AI App 粘贴吧", "Prompt copied; paste it in an AI app"))
                        },
                        Modifier.fillMaxWidth(),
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
                    if (copied) {
                        Text(
                            repo.t("已复制。接下来：粘贴到 AI App → 语音说出成绩 → 把返回的 JSON 复制回来导入。", "Copied. Next: paste into an AI app, dictate scores, then copy the returned JSON back here."),
                            style = typo.bodySmall, color = cs.primary
                        )
                    }
                    Text(
                        repo.t("小提示：只需复制 AI 返回的 JSON 对象（{...}）；单科只写该科的单科排名（subjectRanks），不写总分排名（ranks）。", "Tip: copy only the JSON object ({...}). Single-subject records put its rank in subjectRanks only, never in ranks."),
                        style = typo.bodySmall, color = cs.onSurfaceVariant
                    )
                    AppSectionCard(title = repo.t("提示词（已自动带入当前科目）", "Prompt (current subjects included)"), topSpace = 0.dp) {
                        Text(prompt, style = typo.bodySmall, color = cs.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 对话框（全部使用模板的 AppDialog / GlassDialog）
// ---------------------------------------------------------------------------

@Composable
private fun MiuixConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    dismissText: String,
    danger: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AppDialog(show = true, title = title, onDismissRequest = onDismiss) {
        Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        AppDialogButtonRow {
            AppDialogButton(dismissText, onClick = onDismiss, modifier = Modifier.weight(1f))
            AppDialogButton(
                confirmText,
                onClick = onConfirm,
                modifier = Modifier.weight(1f),
                primary = !danger,
                destructive = danger
            )
        }
    }
}

@Composable
private fun MiuixConflictDialog(repo: Repo) {
    val c = repo.conflict
    AppDialog(
        show = c != null,
        title = repo.t("发现冲突", "Conflict"),
        onDismissRequest = { repo.resolveConflict(null) }
    ) {
        if (c != null) {
            Text(repo.t("本地和云端都有改动，无法自动合并：", "Local and cloud both changed; cannot merge automatically:"), style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            Text(c.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            AppDialogButtonRow {
                AppDialogButton(repo.t("取消", "Cancel"), onClick = { repo.resolveConflict(null) }, modifier = Modifier.weight(1f))
                AppDialogButton(repo.t("保留本地", "Keep local"), onClick = { repo.resolveConflict("local") }, modifier = Modifier.weight(1f))
                AppDialogButton(repo.t("采用云端", "Use cloud"), onClick = { repo.resolveConflict("cloud") }, modifier = Modifier.weight(1f), primary = true)
            }
        }
    }
}

@Composable
private fun MiuixSubjectDialog(repo: Repo, existing: Subject?, onDismiss: () -> Unit) {
    var name by remember(existing?.id) { mutableStateOf(existing?.name ?: "") }
    var full by remember(existing?.id) { mutableStateOf(existing?.full?.let { fmtNum(it) } ?: "100") }
    var color by remember(existing?.id) { mutableStateOf(existing?.color ?: COLORS[0]) }
    var scaled by remember(existing?.id) { mutableStateOf(existing?.scaled ?: false) }
    val cs = MaterialTheme.colorScheme
    val typo = MaterialTheme.typography
    AppDialog(
        show = true,
        title = if (existing == null) repo.t("添加科目", "Add subject") else repo.t("编辑科目", "Edit subject"),
        onDismissRequest = onDismiss
    ) {
        Column(Modifier.fillMaxWidth().heightIn(max = 440.dp).verticalScroll(rememberScrollState())) {
            SBField(name, { name = it }, repo.t("科目名称", "Subject name"), Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            SBField(full, { full = it }, repo.t("满分", "Full score"), Modifier.fillMaxWidth(), numeric = true)
            Spacer(Modifier.height(10.dp))
            Text(repo.t("颜色", "Color"), style = typo.labelMedium, color = cs.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                COLORS.forEach { c ->
                    Box(
                        Modifier.size(34.dp).clip(CircleShape).background(subjectColor(c))
                            .border(3.dp, if (color == c) cs.onSurface else Color.Transparent, CircleShape)
                            .clickable { color = c }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(repo.t("赋分科目", "Scaled subject"), style = typo.bodyLarge)
                    Text(repo.t("成绩为赋分后的分数", "Scores are already scaled"), style = typo.bodySmall, color = cs.onSurfaceVariant)
                }
                Switch(checked = scaled, onCheckedChange = { scaled = it })
            }
        }
        AppDialogButtonRow {
            AppDialogButton(repo.t("取消", "Cancel"), onClick = onDismiss, modifier = Modifier.weight(1f))
            AppDialogButton(repo.t("保存", "Save"), onClick = {
                val fv = full.trim().toDoubleOrNull()
                if (name.isBlank() || fv == null || fv <= 0.0) {
                    repo.toast(repo.t("请填写科目名称和有效的满分", "Enter a name and a valid full score"))
                } else {
                    if (existing == null) repo.addSubject(Subject(uid("s"), name.trim(), fv, color, scaled))
                    else repo.updateSubject(existing.copy(name = name.trim(), full = fv, color = color, scaled = scaled))
                    repo.toast(repo.t("已保存科目", "Subject saved"))
                    onDismiss()
                }
            }, modifier = Modifier.weight(1f), primary = true)
        }
    }
}

@Composable
private fun MiuixTargetDialog(repo: Repo, onDismiss: () -> Unit) {
    val state = repo.state
    var total by remember { mutableStateOf(state.settings.targetTotal?.let { fmtNum(it) } ?: "") }
    val targets = remember {
        mutableStateMapOf<String, String>().apply {
            state.subjects.forEach { s -> state.settings.targets[s.id]?.let { this[s.id] = fmtNum(it) } }
        }
    }
    val cs = MaterialTheme.colorScheme
    AppDialog(
        show = true,
        title = repo.t("目标分数", "Targets"),
        onDismissRequest = onDismiss
    ) {
        Column(Modifier.fillMaxWidth().heightIn(max = 440.dp).verticalScroll(rememberScrollState())) {
            SBField(total, { total = it }, repo.t("目标总分", "Total target"), Modifier.fillMaxWidth(), numeric = true)
            Spacer(Modifier.height(10.dp))
            Text(repo.t("各科目标", "Per-subject targets"), style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
            state.subjects.forEach { s ->
                Spacer(Modifier.height(6.dp))
                SBField(targets[s.id] ?: "", { v -> targets[s.id] = v }, s.name, Modifier.fillMaxWidth(), numeric = true)
            }
        }
        AppDialogButtonRow {
            AppDialogButton(repo.t("取消", "Cancel"), onClick = onDismiss, modifier = Modifier.weight(1f))
            AppDialogButton(repo.t("保存", "Save"), onClick = {
                val t = total.trim().toDoubleOrNull()?.takeIf { v -> v > 0.0 }
                val map = mutableMapOf<String, Double>()
                state.subjects.forEach { s ->
                    val v = targets[s.id]?.trim()?.toDoubleOrNull()
                    if (v != null && v > 0.0) map[s.id] = v
                }
                val now = System.currentTimeMillis()
                repo.replaceState(repo.state.copy(settings = repo.state.settings.copy(targetTotal = t, targets = map, updatedAt = now), updatedAt = now))
                onDismiss()
            }, modifier = Modifier.weight(1f), primary = true)
        }
    }
}

@Composable
private fun MiuixPasteImportDialog(repo: Repo, onDismiss: () -> Unit) {
    val clipboard = LocalClipboardManager.current
    var text by remember { mutableStateOf("") }
    val cs = MaterialTheme.colorScheme
    val typo = MaterialTheme.typography
    AppDialog(
        show = true,
        title = repo.t("粘贴导入", "Paste import"),
        onDismissRequest = onDismiss
    ) {
        Column(Modifier.fillMaxWidth().heightIn(max = 440.dp).verticalScroll(rememberScrollState())) {
            Text(
                repo.t("粘贴旧版或新版导出的备份 JSON 文本：", "Paste a backup JSON text exported by the old or new version:"),
                style = typo.bodySmall, color = cs.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            SBField(text, { text = it }, repo.t("备份文本", "Backup text"), Modifier.fillMaxWidth(), singleLine = false, maxLines = 8)
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { text = clipboard.getText()?.text ?: "" }) {
                Text(repo.t("从剪贴板粘贴", "Paste from clipboard"))
            }
        }
        AppDialogButtonRow {
            AppDialogButton(repo.t("取消", "Cancel"), onClick = onDismiss, modifier = Modifier.weight(1f))
            AppDialogButton(repo.t("导入", "Import"), onClick = {
                if (repo.importText(text)) {
                    repo.toast(repo.t("已导入备份", "Backup imported"))
                    onDismiss()
                } else {
                    repo.toast(repo.t("不是有效的备份文本", "Not valid backup text"))
                }
            }, modifier = Modifier.weight(1f), primary = true)
        }
    }
}
