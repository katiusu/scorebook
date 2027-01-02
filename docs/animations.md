# 动画架构与「从下向上」根因存档（main 1.4.0-rc.1）

> 落盘时间：2027-01-02。基线：main 原 dev.18（58846c0）基础上搬回 dev.15（ae3d9b2）的动画更改。
> 本地无 Android SDK/Gradle，未本地编译、未真机验证。

## 1. 页面转场（唯一入口动画）

- 根节点：`MainActivity.kt:368` 的 `AnimatedContent(targetState = route, label = "page")`（约 :368-398 的 transitionSpec）。
- 单层路由：`route = repo.sub ?: repo.tab`（dev.18 已无页面栈；`Model.kt` 的 `Repo` 只有 `var sub: String?`、`detailId`、`editingId`、`entryFromDetail`）。
- 子页路由集合：`settings, about, credits, sync, entry, ranks, detail`。
- transitionSpec 分支：
  - `toSub && !fromSub`（标签页 → 子页）：新页 `slideInHorizontally(tween(360, FastOutSlowInEasing)){ it/3 } + fadeIn(240)`，旧页 `slideOutHorizontally(280){ -it/10 } + fadeOut(180)`。
  - `fromSub && !toSub`（子页 → 标签页）：标签页 `fadeIn(tween(220))`，子页 `slideOutHorizontally(300){ it/3 } + fadeOut(180)`。
  - `fromSub && toSub && backSub`（返回父级子页：about→settings、credits→about、entry→detail）：父级 `slideInHorizontally(320){ -it/10 } + fadeIn(240)`，当前页右滑出。
  - `fromSub && toSub`（子页 → 另一子页）：新页右滑入，旧页左移淡出。
  - else（标签页之间切换）：`fadeIn(320)+slideInVertically(380){ it/16 }+scaleIn(0.97)` togetherWith `fadeOut(150)+slideOutVertically(240){ -it/24 }+scaleOut(0.985)`。
- 切页时旧页面内容被 AnimatedContent 销毁、新页面内容重建；系统返回由 `BackHandler(enabled = repo.sub != null)`（MainActivity.kt:332 附近）处理，没有预测性返回跟手动画（dev.18 状态）。

## 2. 卡片/列表入场（搬回 dev.15 后全局关闭）

- `LocalEntryAnim = staticCompositionLocalOf { true }`（MainActivity.kt:444）。
- `AppearIn(index, modifier, content)`（:447）：`if (!LocalEntryAnim.current) { Box(modifier){ content() }; return }`。开启时 alpha tween(360)、translationY 28→0 spring(0.6, MediumLow)，按 `index.coerceAtMost(10) * 45ms` 错峰延迟。
- `SBCard(modifier, animate=true, content)`（:543）：`entryAnim = animate && LocalEntryAnim.current`；开启时 24→0、alpha tween(380)。
- **本次改动**：AnimatedContent 的 content lambda 内 `CompositionLocalProvider(LocalEntryAnim provides false)`（:400），全应用所有 AppearIn / SBCard 不再上移淡入，页面转场是唯一的进入动画。
- 底部栏（:346-350）与 FAB（:353-358）的 AnimatedVisibility：**enter 改为纯 fadeIn**（底栏 `tween(220, FastOutSlowInEasing)`、FAB `tween(200, FastOutSlowInEasing)`）；exit 保持原样（底栏 `slideOutVertically(220){ it } + fadeOut(140)`，FAB `scaleOut(180, targetScale=0.4f) + fadeOut(120)`）。
- 未搬 dev.16：子页的 AnimatedContent 转场仍是横向滑入/滑出（不是 None）；AI 填写页仍是横向 slide 浮层；排名页图表载入擦除未关。

## 3. 仍然保留的内容级动画（不是页面入场）

- 图表载入：`Charts.kt` 的 `SChartCanvas`（约 :207）用 `tween(860)` 进度做横向擦除；`ChartCard` 默认 animated。
- 趋势页「各次成绩」数据切换：`MainActivity.kt:1177` 的 AnimatedContent（`slideInVertically{ it/12 }`+fadeIn）。
- 首页堆叠展开：`MainActivity.kt:794` 的 AnimatedContent（`slideInVertically{ it/14 }`+fadeIn）。
- 图表下方中位数/平均数摘要：`Charts.kt:482` AnimatedContent（`slideInVertically{ it/8 }`）。
- 录入页单科/全科切换的 `AnimatedVisibility(expandVertically)`（:2128/:2169）、AI 填写页横向 slide 浮层（:2242）、AI 复制提示展开（:2376）、设置强调色勾选 `scaleIn`（:1637）、关于页 logo 呼吸等。
- 其余：数字滚动、折线 morph、选中点弹簧、底栏指示器、按钮/芯片/滑块弹簧等保留。

## 4. 根因：为什么 main（dev.18）又出现「从下向上」

- 用户观感：页面打开/关闭时仍有从下向上的动画（m02730 起反复报告，dev.15/dev.16 修过）。
- dev.18（58846c0）以 dev.7（31c4ccd）为父、`git revert` 掉 dev.8 后只同步 dev.9–dev.14；**修动画的 dev.15（ae3d9b2）与 dev.16（e1e86e9）晚于 dev.14，不在 main 里**（`git merge-base --is-ancestor ae3d9b2 main` = NO、`e1e86e9 main` = NO，二者只在 backup-dev17 分支）。
- dev.13/dev.14 只处理子页内部与子页之间的转场（Detail 本来就 `SBCard(animate=false)`，观感小），标签页卡片 AppearIn/SBCard、底栏整条弹上、FAB 放大、标签页切换整页上滑都没动 → 重建到 dev.14 后整套「从下向上」复活。
- 设备系统动画缩放为 1.0，与 Android 17 / targetSdk 37 平台无关（dev.18 构建链是 AGP 8.7.3 / Kotlin 2.0.21 / Compose BOM 2024.12.01 / targetSdk 35）。

## 5. 排查命令备忘

- 源码定位：`grep -n "AppearIn\|SBCard\|AnimatedContent\|slideIn" MainActivity.kt`。
- 设备版本：`/root/dsh-bin/adb-shell dumpsys package io.github.scorebook | grep -E "versionCode|versionName|lastUpdateTime"`。
- CI artifact 在 `/sdcard/Download/scorebook-release-apk (N).zip`，解出 app-release.apk 后 md5sum 与设备 base.apk 比对。
- 本地不能编译（无 Android SDK/Gradle，用户禁止安装构建链），只能静态审查 + 等 CI。

## 6. 教训（必须遵守）

1. 动画问题先确认动画实际挂在哪个 Composable（标签页重建 vs 子页内部 vs 底栏），不要只改最显眼的转场分支。
2. 改页面级动画时，检查该动画是否会被页面重建重播（AnimatedContent 销毁重建内容）。
3. 回滚/重建分支时逐一核对被排除提交里是否含后续 bugfix（dev.15/16 就是这样丢的）。
4. 每次修复都要把根因、精确行号、验证方式写入本文件与记忆库。

## 7. 1.4.0-rc.2 补充：预测性返回与沉浸式（2027-01-03）

- 系统返回键/手势改由 `PredictiveBackHandler(enabled = repo.sub != null)`（MainActivity.kt:361）接管：手势过程中底层渲染返回目标页预览（`backTarget`），当前页随 `backProgress` 缩放至 0.94、右移 28dp、alpha 0.88，目标页上叠 0.14*progress 的黑色 scrim；取消时 spring 回弹。
- 手势确认后 `skipNextTransition = true`，AnimatedContent 的 transitionSpec 在该次切换返回 `EnterTransition.None togetherWith ExitTransition.None`（MainActivity.kt:480），确认瞬间交换、不再播一遍转场；`LaunchedEffect(route, skipNextTransition)` 80ms 后复位（MainActivity.kt:427）。普通返回按钮/返回键仍走原有转场分支（backSub 等），未改变既有打开/关闭转场。
- 根页（标签页）不拦截返回手势，交给系统处理。
- 沉浸式：Scaffold `contentWindowInsets = WindowInsets.statusBars`（MainActivity.kt:436），子页底部无系统导航栏 inset，内容延伸至透明手势条下方；主页底栏/FAB 及其 fadeIn/fadeOut 入场未改。详见 docs/updates-and-back.md。