# MiuiX 侧界面（1.4.0-dev.20）

MiuiX 风格页面全部从本地模板 `MiuiXExample`（内层工程 `MiuixExample`）复用组件实现，Material 3 路径保持在 `android/app/src/main/java/io/github/scorebook/MainActivity.kt` 不变。

## 入口与分流

- `ScorebookApp(repo)` 第一行：`if (LocalUiStyle.current == UiStyle.Miuix) { CompositionLocalProvider(LocalEntryAnim provides false) { MiuixApp(repo) }; return }`（同时关闭 MiuiX 侧 SBCard/AppearIn 入场动画）。
- `MiuixApp.kt` 包含 MiuiX 根容器、预测性返回、玻璃底栏/FAB 与 13 个页面（Home / Records / Detail / Trend / Rank / Stats / Mine / Settings / About / Credits / Sync / Entry / AI 填写）以及全部对话框。
- 数据层、语言切换（`repo.t`）、路由（`repo.sub` 单层路由，`entryFromDetail` 记录编辑是否来自详情）与 Material 3 侧共用。

## 复用的模板组件（`android/app/src/main/java/io/github/scorebook/miuix/`）

| 文件 | 用途 |
|---|---|
| AppPageScaffold.kt | `AppPageScaffold` / `AppLazyPage`：玻璃顶栏 + 列表脚手架，`appPageListPadding` 处理底部安全区 |
| AppTopAppBar.kt | `AppTopAppBar` / `AppTopAppBarIconAction` / `BackNavigationButton`（返回文案改为硬编码「返回」，去掉模板 R.string） |
| AppSectionCard.kt | `AppSectionCard` 分组卡片与小标题 |
| AppGroupedCardItems.kt | `AppCardRow` / `appGroupedCardItems`（去掉 `@StringRes`，key 改为 String） |
| SubPageScaffold.kt | `SubPageScaffold`：子页脚手架与滚动门控 |
| AppDialog.kt | `AppDialog` / `AppDialogButtonRow` / `AppDialogButton`（玻璃对话框） |
| BlurUtils.kt | `rememberBlurBackdrop` / `rememberTopBarBackdrop` / `PageBackdrop` / `LocalPreferenceBackdrop` / `pageScrollModifiers` 等 |

## 新增依赖（android/app/build.gradle.kts）

- `top.yukonga.miuix.kmp:miuix-core / miuix-ui / miuix-blur / miuix-material / miuix-glass / miuix-icons-symbol / miuix-squircle:0.9.5-rc08`
- `androidx.graphics:graphics-shapes:1.1.0`（squircle 曲线）
- `androidx.compose.material:material-icons-core:1.7.8`
- `compileOptions` 升至 Java 21（miuix-nav 的 inline 路由 API 使用 JVM 21 字节码；本工程未使用 miuix-nav，仍与模板对齐）。
- AndroidManifest：`android:enableOnBackInvokedCallback="true"`；另加 `<uses-sdk tools:overrideLibrary="top.yukonga.miuix.kmp.blur" />`——`miuix-blur` 0.9.5-rc08 的 AAR 声明 minSdk 33，而本应用保持 minSdk 26；`rememberBlurBackdrop()` 在 `!isRuntimeShaderSupported() || SDK < 33` 时返回 null，`AppTopAppBar` 在 API < 33 不走玻璃分支，因此低版本不会触碰模糊着色器。

## 沉浸式导航栏与预测性返回

- 沿用 `MainActivity.onCreate` 中的 `enableEdgeToEdge()`（透明状态栏/导航栏，`isNavigationBarContrastEnforced=false`）；MiuiX 根内容延伸至系统栏下方，页面顶部由 `AppTopAppBar` 处理状态栏 inset。
- 根 `MiuixScaffold`（透明、`contentWindowInsets = WindowInsets(0)`）只负责承载 `AppDialog`（`renderInRootScaffold = true`），弹层绘制顺序盖在底栏与 FAB 之上。
- 内容 `Box` 挂 `Modifier.layerBackdrop(barBackdrop)` 供玻璃底栏实时采样；底栏用模板的 `GlassNavigationBar`（`GlassNavigationItem` 五标签），FAB 用 `GlassFloatingActionButton`；仅在 `repo.sub == null` 时显示。
- 预测性返回：`PredictiveBackHandler(enabled = repo.sub != null)`，手势进度 `event.progress` 驱动内容 `graphicsLayer`：`scale = 1 - 0.05p`、`alpha = 1 - 0.08p`、`translationX = 24dp * p`；手势提交后调用 `miuixNavigateBack(repo)`（entry→detail 若来自详情、about→settings、credits→about、其余 sub=null）；取消时 `animateTo(0f, spring(0.75, MediumLow))` 回弹。
- 玻璃效果依赖运行时着色器（Android 12 / API 31+）；低版本由 miuix 组件自动退化为纯色顶栏/底栏。

## 页面行为差异（相对 Material 3）

- MiuiX 侧页面切换无 `AnimatedContent` 转场，标签页/子页瞬时切换；仅预测性返回跟手变换与系统/组件内置过渡。
- MiuiX 侧不播放底栏/FAB 弹簧入场（直接显隐）；M3 保留原动效。
- AI 填写页在 MiuiX 侧以 `if (aiOpen) MiuixAiFillPage(...)` 覆盖在录入页之上，无横向滑入。
- 录入页单科切换用 `if (single)` 直接显示/隐藏，无展开折叠动画。

## 验证限制

本地不安装 Android SDK/Gradle，未在本地编译，也未真机验证；仅通过 GitHub Actions（`.github/workflows/build.yml`，分支 `dsh-ea59b7de-16ad` 上 `workflow_dispatch`）构建产物验证。

- 2027-01-02 CI run 53339177494（commit 378cc1b）成功，artifact `scorebook-release-apk` 16,116,366 字节。
- 首次 CI run 53338553617 失败并已修复：`MiuixApp.kt` 缺 `pointerInput` 导入、`AppPageScaffold.kt` 缺 `layerBackdrop` 导入、`miuix-blur` minSdk 33 与 minSdk 26 冲突。
