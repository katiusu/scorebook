# 更新检查、应用内安装与沉浸式/预测性返回（1.4.0-rc.2）

> 落盘时间：2027-01-03。基线：main 20ec771（代码为 b0f9df6 的 1.4.0-rc.1，versionCode 26）。本次 versionCode 29，versionName 1.4.0-rc.2。
> 本地无 Android SDK/Gradle（用户禁止安装构建链），未本地编译、未真机验证；静态审查 + CI 验证。

## 1. 更新检查（只读 GitHub Release Atom 源）

- 需求来源：用户要求参考本地 MiuixExample 的 UpdateChecker/UpdateDialog 实现，并明确「还用网址不用 api」「维护一个 changelog」「其他听建议」（m03963）。
- `Model.kt:590 checkForUpdate(currentVersion)`：GET `https://github.com/katiusu/scorebook/releases.atom`（Accept: application/atom+xml），非 200 抛 `SyncException("HTTP_" + code)`；取第一个 `<entry>` 的 link/title/content，tag 取 `/releases/tag/` 之后、去掉 `?` 查询串；版本为 tag 去掉前缀 `v`；`available = semverCompare(v, currentVersion) > 0`；`notes = htmlToText(atomContent(entry))`。不再请求 `commits/main.atom`，不再请求 `api.github.com`，不再有 commit 型更新。
- `UpdateInfo(available, version, tag, url, title, notes)`（`Model.kt:445`）：旧的 `kind`、`shortCommit` 字段已删除（原来用于区分 Release/commit）。
- `Model.kt:515 semverCompare` 保留：core 数字段逐段比较，pre-release 段逐段按数字/字符串比较，正式版大于任何 pre-release（因此 `1.4.0-rc.2 < 1.4.0`）。
- 自动检查：`Repo.autoCheck`（默认 true，可持久化开关）与 `updateCheckedOnce`；`MainActivity.kt` 启动 LaunchedEffect 延迟 1200ms 调 `repo.checkUpdate(silent = true)`。静默检查发现更新时直接置 `updateDialog = true` 弹窗（不再只弹 toast）；静默检查失败只记录 `update.error` 不提示。
- 手动检查：设置页「检查更新」调用 `repo.checkUpdate(silent = false)`；无更新 toast「已是最新版本」/「You are on the latest version」；失败 toast「检查失败」/「Update check failed」，同时 `update = UpdateUi(error = errText(e))` 供设置页显示错误行。
- 并发保护：`update?.checking == true` 时直接 return；`checking` 状态保留旧的 `info`（`UpdateUi(checking = true, info = update?.info)`）避免检查期间已发现的新版本信息消失。
- `Repo.updateDialog`（`Model.kt:718`）：是否显示更新弹窗；手动在设置页点「立即更新」也置 true。

## 2. 应用内下载与安装（UpdateDialog.kt）

- `UpdateDialog.kt:42 UpdateDialog(repo, onDismiss)`：Material3 `AlertDialog`。标题「发现新版本 vX」；正文显示当前版本 → 最新版本、Release title、notes、下载进度（`LinearProgressIndicator`，已知百分比时显示确定进度并显示「正在下载… N%」，未知时为不确定进度）、错误行（红色）、下载完成提示；按钮「立即更新 / 下载中… / 安装」「稍后」；下载中禁止 onDismiss（稍后按钮禁用、onDismissRequest 忽略）。
- 下载逻辑 `Model.kt:626 downloadUpdateApk(ctx, info, onProgress)`（suspend，`withContext(Dispatchers.IO)`）：
  - 缓存目录 `cacheDir/updates`（不存在则 mkdirs）。
  - 候选 URL 顺序：`https://github.com/katiusu/scorebook/releases/download/<tag>/<name>`，`name` 依次为 `scorebook-<tag>.apk`、`app-release.apk`（兼容 v1.3.0 等旧 Release 资产名）；tag/name 用 `enc()` 进行 URL 编码。
  - 校验：HTTP 200（404 等则尝试下一个候选）、`contentLengthLong` 已知时校验收到的字节数完全相同且 > 0、`PackageManager.getPackageArchiveInfo(tmp, 0)` 可解析、包名等于 `ctx.packageName`、`versionName` 非空且 `semverCompare(apkVersion, APP_VERSION) > 0`。
  - 失败删除临时文件（`finally { if (!ok) tmp.delete() }`）；`CancellationException` 直接重抛不吞。
  - 成功：强制名为 `scorebook-<tag>.apk`（已存在先删；renameTo 失败则用临时文件），回调 `onProgress(100)`，返回 `File`。
  - `onProgress` 在 IO 线程回调，UpdateDialog 用 `Handler(Looper.getMainLooper()).post` 切回主线程更新 Compose 状态。
- 安装（UpdateDialog.kt 内 `installApk` / `requestInstall`）：
  - `FileProvider.getUriForFile(ctx, ctx.packageName + ".updates", file)`；`Intent(ACTION_VIEW)`，MIME `application/vnd.android.package-archive`，`FLAG_GRANT_READ_URI_PERMISSION or FLAG_ACTIVITY_NEW_TASK`，`startActivity` 调起系统安装器（包管理器安装确认由系统负责，App 不静默安装）。
  - 若 `!ctx.packageManager.canRequestPackageInstalls()`：先记住 `pendingInstall = file`，通过 `rememberLauncherForActivityResult(StartActivityForResult)` 打开 `Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES` + `Uri.parse("package:" + ctx.packageName)`；返回后再次检查 `canRequestPackageInstalls()`，满足则 `installApk(pendingInstall)`，否则 `errMsg = "未授予安装未知应用权限"`。
- 清单与资源：
  - `AndroidManifest.xml` 新增 `<uses-permission android:name="android.permission.REQUEST_INSTALL_PACKAGES" />`（唯一影响是新权限；未知来源仍由系统设置控制）。
  - provider：`androidx.core.content.FileProvider`，`authorities="${applicationId}.updates"`，`exported="false"`，`grantUriPermissions="true"`，meta-data `android.support.FILE_PROVIDER_PATHS` 指向 `@xml/update_file_paths`。
  - `res/xml/update_file_paths.xml`：`<cache-path name="updates" path="updates/" />`（与下载目录一致）。
- 设置页 `UpdateBlock`（`MainActivity.kt:1630`）：当前版本与构建 sha、checking 行、error 行、发现新版本块（「立即更新」设 updateDialog=true、「查看更新」openUrl(info.url)）、已是最新版本文本、初始提示「检查 GitHub Release 是否有新版本」、「检查更新」按钮、自动检查开关（副标题「启动应用时自动检查新版本，有更新时弹出提示」），以及「查看当前版本更新日志」按钮：读取 assets 内 `changelog.md`（见第 3 节），用 `changelogSection(md, APP_VERSION)` 取当前版本节，AlertDialog 内 `heightIn(max = 420.dp).verticalScroll` 展示；节为空则回退全文，读取失败显示提示。

## 3. changelog.md 与 Release 资产

- 仓库根 `changelog.md`：`# 更新日志`，每个版本一个二级标题（如 `## 1.4.0-rc.2`），按版本倒序；`Model.kt:605 changelogSection()` 用正则 `^##\s+\[?v?([^\]\s]+)\]?.*$` 定位匹配节，返回到下一个二级标题前的正文（不含标题行）。
- 打包：`android/app/build.gradle.kts` 顶部 `val changelogAssetsDir = layout.buildDirectory.dir("generated/changelogAssets")`；`sourceSets` 的 main assets 追加该目录；`tasks.registering(Copy::class) { from(rootProject.file("../changelog.md")); into(changelogAssetsDir) }` 由 `preBuild` 依赖，构建时把仓库根 changelog.md 复制进 APK assets 的根（assets/changelog.md）。
- 发布：CI `.github/workflows/build.yml` 的 Create GitHub Release 步骤仅在 `refs/tags/v*` 时运行：把 `android/app/build/outputs/apk/release/*.apk` 复制为 `scorebook-${{ github.ref_name }}.apk`；从 `changelog.md` 提取与 tag 去 `v` 后同名的节写入 `$RUNNER_TEMP/release-notes.md`（找不到则写「版本 <ver>」）；`gh release create "${{ github.ref_name }}" "$APK_NAME" --title "成绩本 ${{ github.ref_name }}" --notes-file "$RUNNER_TEMP/release-notes.md"`。
- 资产名约定：新 Release 资产为 scorebook-<tag>.apk；App 下载先尝试该名，404 回退 app-release.apk（兼容旧 Release）。v1.3.0 现有资产为 app-release.apk（11,022,078 字节）。
- 注意：本仓库 CI 只在 push main、push v* tag、PR、workflow_dispatch 触发；分支验证需 `gh workflow run build.yml --ref <branch>`。

## 4. 沉浸式导航栏（子页内容延伸至透明手势条下方）

- 用户明确含义（m03963）：主页导航栏（底栏）仍然沉底保持原样；只有子页内容延伸到底部透明手势指示条下方，文字可以透过手势指示线看到。不做悬浮胶囊底栏。
- 实现：`ScorebookApp` 的 `Scaffold` 加 `contentWindowInsets = WindowInsets.statusBars`（`MainActivity.kt:436`），即只给顶部状态栏留白；子页（无 bottomBar）时 innerPadding 底部为 0，页面内容直接绘制到底部手势条下方，系统导航栏背景透明（`enableEdgeToEdge` + ScorebookTheme 的透明 navigationBarColor）。
- 主页（标签页）仍通过 Scaffold 的 bottomBar 槽位获得底栏高度，底栏自身 `BoxWithConstraints(...navigationBarsPadding())`（BottomBar 内）不受影响；FAB 位置同理。
- 子页底部安全滚动余量：DetailScreen 的 `Spacer(Modifier.navigationBarsPadding())` 已删除，Column 底部 padding 24→48dp；Settings/Credits/Sync/Entry/AiFillPage 的底部 padding 40→48dp；About 48dp、Rank 100dp、标签页 100dp 保持。EntryScreen 仍保留 `imePadding()`，键盘弹出时内容不会被输入法遮挡。
- 预测性返回手势提示条是系统手势导航条（透明背景下的横条），内容绘制到它的下方后会透出手势条下沿；无手势导航的设备（三键）底栏仍用 navigationBarsPadding 避开系统导航区。

## 5. 预测性返回手势（PredictiveBackHandler + 目标页预览）

- 开关：`AndroidManifest.xml:11` application 增加 `android:enableOnBackInvokedCallback="true"`（Android 13+ 系统预测返回回调生效；API 26-32 忽略该属性，走传统返回）。
- `MainActivity.kt:361`：`PredictiveBackHandler(enabled = repo.sub != null)` 收集 `Flow<BackEventCompat>`；`hadProgress` 在首个进度事件时设置 `backTarget = backTargetFor(repo.sub)`；每个事件 `backProgress.snapTo(ev.progress.coerceIn(0f, 1f))`。
- 目标页 `backTargetFor(r)`（MainActivity.kt:344）：about→settings、credits→about、entry 且 entryFromDetail→detail、否则 repo.tab。即与返回按钮逻辑一致。
- 手势确认（松手返回）：collect 正常结束（框架 `handleOnBackPressed()` 关闭 channel）→ `backTarget = null; skipNextTransition = true; backProgress.snapTo(0f); commitBack()`；`commitBack()`：entry 且 entryFromDetail 时 `entryFromDetail = false; sub = "detail"`，否则 `sub = null`。
- 普通返回键（无手势进度）：框架以非预测方式创建实例并立即关闭 channel，collect 无事件结束 → `hadProgress = false` → 直接 `commitBack()`，不设 skipNextTransition（保留原有转场动画）。
- 手势取消：框架取消 channel/job 并以 `CancellationException("onBack cancelled")` 终止 collect → catch 中用页面级 scope 启动 `backProgress.animateTo(0f, spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow))` 回弹，`backTarget = null`，然后重抛 CancellationException（不破坏取消语义）。
- 预览渲染（MainActivity.kt:460 起）：`preview = backTarget`；`preview != null && preview != route` 时，底层 Box 渲染 `renderRoute(preview)`（目标页完整内容），其上叠加 `Color.Black.copy(alpha = 0.14f * backProgress.value)` 的 scrim；当前页 Box 应用 `graphicsLayer { scaleX/scaleY = 1f - 0.06f * p; translationX = 28.dp.toPx() * p; alpha = 1f - 0.12f * p }` 并绘制不透明背景（避免透视底层），AnimatedContent 叠在其上随 p 缩放/右移/淡出，露出目标页预览。
- 确认后的页面交换：`skipNextTransition` 为 true 时 `AnimatedContent.transitionSpec` 返回 `EnterTransition.None togetherWith ExitTransition.None`，避免在预览已表示目标页时再播放一次滑入/淡入；`LaunchedEffect(route, skipNextTransition)` 在 80ms 后复位 `skipNextTransition = false`（MainActivity.kt:427）。其余所有转场分支（子页右滑入/出、返回父级左滑入、标签页纵向 fade+slide+scale）与 rc.1 相同、逐字保留。
- `renderRoute`（@Composable (String) -> Unit）：把原 when(route) 的 12 个页面分支整体搬进局部函数，外层 `CompositionLocalProvider(LocalEntryAnim provides false)` 保持「卡片不上移」；预览与当前页都走同一个渲染函数。
- 根页（repo.sub == null，即 5 个标签页）不注册 PredictiveBackHandler，返回手势完全交给系统（退出 App/回到桌面，系统动画由平台决定）。
- AI 填写页（EntryScreen 内 `AnimatedVisibility(repo.aiOpen)` + `BackHandler { onClose() }`）不是路由页，未接入 PredictiveBackHandler；返回键关闭 AI 浮层，按框架规则普通返回键会先交给最上层启用回调，预测手势在非预测回调上退化为传统返回。后续可把 AI 浮层也接入预测返回，但会改动 EntryScreen 结构，本次未做。
- 已知取舍：预览时目标页渲染在无底栏的 Scaffold 内容区（`showBar = repo.sub == null` 在子页打开期间为 false）；从标签页进入的子页手势预览的是标签页内容但此时底栏仍隐藏，确认返回后底栏才以 fadeIn 出现。这是 Scaffold 单槽位 bottomBar 的结构限制，未在预览里再造一个底栏。

## 6. 版本与验证

- 版本：`Model.kt:23 APP_VERSION = "1.4.0-rc.2"`、`android/app/build.gradle.kts versionCode = 29`（用户 m03967 指定 29）、`versionName = "1.4.0-rc.2"`；README 版本行同步。
- 依赖未变：Compose BOM 2024.12.01、activity-compose 1.9.3（已含 `PredictiveBackHandler` 与 `BackEventCompat`）、core-ktx 1.15.0（`FileProvider` 在其传递依赖 androidx.core:core 内）。minSdk 26 / compileSdk 35 / targetSdk 35。
- 验证：本地无 Android SDK/Gradle 未编译；已通过 cat 源码静态检查 import/残留引用，并按 activity-compose 1.9.3 源码核对 PredictiveBackHandler 取消/确认/普通返回三种路径；最终以 GitHub Actions CI 结果为准（push main 触发，产物 artifact scorebook-release-apk）。
- 未 tag、未发 Release（最新 Release 仍 v1.3.0）；本次只推 main。