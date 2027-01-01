# 动画架构与「页面二次上滑」根因存档

> 落盘时间：2027-01-01（1.4.0-dev.15）。本文件记录动画系统的实际结构、dev.13/dev.14 两版「改了没观感变化」的根因，以及排查时用到的证据与命令，避免以后重复踩坑。

## 1. 页面转场（唯一入口动画）

- 根节点：`MainActivity.kt` 的 `AnimatedContent(targetState = route to repo.stack.size, label = "page")`（约 :389）。
- `route = repo.sub ?: repo.tab`；`repo.sub = repo.stack.lastOrNull()`（`Model.kt:707` 附近的 Repo 状态）。
- 子页路由集合：`settings, about, credits, sync, entry, ranks, detail`。
- transitionSpec 分支（约 :398-420）：
  - `depthDelta > 0 && toSub`（打开子页或更深子页）：新页 `slideInHorizontally(tween(360)){ it/3 } + fadeIn(240)`，旧页 `outgoingLeft = slideOutHorizontally(280){ -it/10 } + fadeOut(180)`。
  - `depthDelta < 0 && fromSub && !toSub`（子页回标签页）：新标签页 `incomingFade = fadeIn(220)`，子页 `outgoingRight = slideOutHorizontally(300){ it/3 } + fadeOut(180)`。
  - `depthDelta < 0 && fromSub && toSub`（子页返回上一级子页）：上一页 `incomingFromLeft = slideInHorizontally(320){ -it/10 } + fadeIn(240)`，当前页 `outgoingRight`。
  - else（标签页之间切换）：保留纵向淡入上滑 `fadeIn(320)+slideInVertically(380){ it/16 }+scaleIn(0.97)` togetherWith `fadeOut(150)+slideOutVertically(240){ -it/24 }+scaleOut(0.985)`。
- 切页时旧页面内容会被 AnimatedContent 销毁、新页面内容重建。

## 2. 卡片/列表入场（dev.15 起全局关闭）

- `LocalEntryAnim = staticCompositionLocalOf { true }`（`MainActivity.kt:482`）。
- `AppearIn(index, modifier, content)`（:485）：`if (!LocalEntryAnim.current) { Box(modifier){ content() }; return }`。开启时 alpha tween(360)、translationY 28→0 spring(0.6, MediumLow)，按 `index.coerceAtMost(10) * 45ms` 错峰延迟。
- `SBCard(modifier, animate=true, content)`（:581）：`entryAnim = animate && LocalEntryAnim.current`；开启时 24→0、alpha tween(380)。
- **dev.15 起**：AnimatedContent 的 content lambda 内 `CompositionLocalProvider(LocalEntryAnim provides false)`（:424），因此全应用所有 AppearIn / SBCard 不再上移淡入，页面转场是唯一的进入动画。
- 底部栏（:367-371）与 FAB（:374-377）的 AnimatedVisibility：**enter 改为纯 `fadeIn`**（底栏 tween(220, FastOutSlowInEasing)、FAB tween(200, FastOutSlowInEasing)）；exit 保持原样（底栏 `slideOutVertically(220){ it } + fadeOut(140)`，FAB `scaleOut(180, targetScale=0.4f) + fadeOut(120)`）。

## 3. 仍然保留的内容级动画（不是页面入场）

- 图表载入：`Charts.kt` 的 `SChartCanvas`（约 :214）用 `tween(860)` 进度做横向擦除 `clipRect(right = left + pw*prog)`；`ChartCard` 未传 `animated` 时默认 true。属于「图」。
- 趋势页数据切换：`MainActivity.kt:1215` 的 AnimatedContent（`slideInVertically{ it/12 }+fadeIn`），用户切数据时触发。
- 首页堆叠展开：`MainActivity.kt:832` 的 AnimatedContent（`slideInVertically{ it/14 }+fadeIn`），用户点击展开时触发。
- 录入页单科/全科切换的 `AnimatedVisibility(expandVertically)`（约 :2223/:2264）、AI 填写页浮层横向 slide（:2338）、设置更新检查 `animateContentSize` 等。
- 其余：数字滚动、折线 morph、选中点弹簧、底栏指示器、按钮/芯片/滑块弹簧等保留。

## 4. 根因：为什么 dev.13 / dev.14「所有页面没变化」

- 用户观感：「每次都是又向左渐入完了再向上渐入的」。
- 横向：来自上面的页面转场（子页从右滑入）。
- 向上：来自**标签页里的 AppearIn/SBCard** 与**底栏/FAB 的入场**。进入子页后标签页被销毁，返回或切标签页时重建 → 所有卡片重新从下往上错峰入场（部分 45ms×idx 延迟，300ms 后才起步），底栏从下弹上（约 700ms），于是与 300ms 的横向转场叠成「先横向后向上」。
- dev.13（31703cb）只 gate 了子页内部的 AppearIn/SBCard，而 Detail 自 dev.11 起就 `SBCard(animate=false)`，子页内部上移本就不显眼；用户感知到的上移在标签页卡片与底栏，两版都没动；dev.14 只改了转场分支（tab→sub 的 incoming 与 dev.12 的 enterSub 基本一致），所以观感无变化。
- 设备核实：已安装 dev.14（versionCode 21）；安装包 base.apk md5 `7f5f24307ae1805ba3e68ede5a7c06d2` 等于 CI artifact zip 解出的 app-release.apk；设备 animator/window/transition scale 均为 1.0，无 remove_animations → 不是装错包或系统关动画。

## 5. 排查命令备忘

- 源码定位：`grep -n "AppearIn\|SBCard\|AnimatedContent\|slideIn" MainActivity.kt`；注意 AppearIn/SBCard 的调用点在标签页（Home :865/:880、Records :1002、Stats :1296+、Settings :1846+ 等）。
- 设备版本：`/root/dsh-bin/adb-shell dumpsys package io.github.scorebook | grep -E "versionCode|versionName|lastUpdateTime"`。
- CI artifact 在 `/sdcard/Download/scorebook-release-apk (N).zip`，解出 app-release.apk 后 md5sum 与设备 base.apk 比对。
- 本地不能编译（无 Android SDK/Gradle，用户禁止安装构建链），只能静态审查 + 等 CI。

## 6. 教训（必须遵守）

1. 动画问题先确认**动画实际挂在哪个 Composable**（标签页重建 vs 子页内部 vs 底栏），不要只改最显眼的转场分支。
2. 改页面级动画时，检查该动画是否会被页面重建重播（AnimatedContent 销毁重建内容）。
3. 每次修复都要把根因、精确行号、验证方式写入本文件与记忆库，避免过几轮上下文丢失。
