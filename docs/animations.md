# 动画架构与「页面二次上滑」根因存档

> 落盘时间：2027-01-01（1.4.0-dev.15；1.4.0-dev.16 更新：子页动画全部删除）。本文件记录动画系统的实际结构、dev.13/dev.14 两版「改了没观感变化」的根因，以及排查时用到的证据与命令，避免以后重复踩坑。

## 1. 页面转场（唯一入口动画）

- 根节点：`MainActivity.kt` 的 `AnimatedContent(targetState = route to repo.stack.size, label = "page")`（约 :389）。
- `route = repo.sub ?: repo.tab`；`repo.sub = repo.stack.lastOrNull()`（`Model.kt:707` 附近的 Repo 状态）。
- 子页路由集合：`settings, about, credits, sync, entry, ranks, detail`。
- transitionSpec 分支（dev.16 起，约 :391-401）：
  - `fromSub || toSub`（任何涉及子页的切换：标签页→子页、子页→标签页、子页↔子页）：`EnterTransition.None togetherWith ExitTransition.None`，**瞬间切换，无任何动画**。原来的右滑入/右滑出/淡入分支（dev.14 实现）已全部删除。
  - else（标签页之间切换）：保留纵向淡入上滑 `fadeIn(320)+slideInVertically(380){ it/16 }+scaleIn(0.97)` togetherWith `fadeOut(150)+slideOutVertically(240){ -it/24 }+scaleOut(0.985)`。
- 切页时旧页面内容会被 AnimatedContent 销毁、新页面内容重建。

## 2. 卡片/列表入场（dev.15 起全局关闭）

- `LocalEntryAnim = staticCompositionLocalOf { true }`（`MainActivity.kt:482`）。
- `AppearIn(index, modifier, content)`（:485）：`if (!LocalEntryAnim.current) { Box(modifier){ content() }; return }`。开启时 alpha tween(360)、translationY 28→0 spring(0.6, MediumLow)，按 `index.coerceAtMost(10) * 45ms` 错峰延迟。
- `SBCard(modifier, animate=true, content)`（:581）：`entryAnim = animate && LocalEntryAnim.current`；开启时 24→0、alpha tween(380)。
- **dev.15 起**：AnimatedContent 的 content lambda 内 `CompositionLocalProvider(LocalEntryAnim provides false)`（:424），因此全应用所有 AppearIn / SBCard 不再上移淡入，页面转场是唯一的进入动画。
- 底部栏与 FAB：dev.16 起直接 `if (showBar) BottomBar(repo)` / `if (showBar) FloatingActionButton(...)`，进出子页瞬间显示/隐藏，无 AnimatedVisibility 动画。AI 填写页浮层（原 `AnimatedVisibility(slideInHorizontally)`）改为 `if (repo.aiOpen) AiFillPage(...)` 瞬间打开/关闭。

## 3. 仍然保留的内容级动画（不是页面入场）

- 图表载入：`Charts.kt` 的 `SChartCanvas`（约 :214）用 `tween(860)` 进度做横向擦除 `clipRect(right = left + pw*prog)`；`ChartCard` 新增 `animated: Boolean = true` 参数（dev.16），标签页图表保持 true，RankScreen（排名子页）两张图传 `animated = false` 保持静态。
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


## 7. dev.16：子页动画全部删除

- 用户 m02845：「我不要这个动画了，你这一次把子页动画都删除」。
- 改动（MainActivity.kt）：任何涉及子页的转场 `EnterTransition.None togetherWith ExitTransition.None`；底栏/FAB 改 `if (showBar)` 无动画；AI 填写页浮层改 `if (repo.aiOpen)` 无动画；RankScreen 两张图表 `ChartCard(..., animated = false)`。tags 标签页之间的纵向切换保留。
- 遗留未动：子页内交互触发的动画（录入页单科/全科切换的 expandVertically、设置更新检查的 animateContentSize、对话框/按钮/滑块等弹簧、图表 morph 与点选动画）、预测性返回手势跟手预览。
- 版本：1.4.0-dev.16（versionCode 23）。

## 8. dev.17：targetSdk 回退 35 的对照实验（排查「从下向上」）

- 用户反馈（m02902/m02915/m02949）：打开/关闭子页（A：设置、详情、录入等）时仍看到「从下向上」动画；用户自行对比认为问题从 dev.7 → dev.8 出现。
- dev.7（31c4ccd）→ dev.8（b077421）git 差异核实（8 文件 +225/-80）：
  - AnimatedContent 的 targetState = route 与 transitionSpec 在 dev.7 / dev.8 逐字相同（进子页横向右滑入、出子页横向滑出、标签页之间纵向 fade/slide/scale）。
  - 动画相关新增只有：BackHandler → PredictiveBackHandler（dev.8 起现 :344-359）+ AnimatedContent 容器 graphicsLayer 跟手缩放/淡出/translationX（现 :383-390）；Charts.kt 选中点 rememberInfiniteTransition 脉动光晕 + 数据点逐点弹跳揭晓；Charts 点裁剪改为 clipRect 横向揭开。
  - 其他：路由 var sub: String? → var stack: List<String>（openSub/rootSub/backSub/closeSubs）；showBar = repo.sub == null && !repo.aiOpen；Scaffold contentWindowInsets = WindowInsets.statusBars；子页尾部 Spacer(Modifier.navigationBarsPadding())；删除/覆盖确认弹窗；Manifest 新增 android:enableOnBackInvokedCallback="true"。
  - 构建升级：Compose BOM 2024.12.01 → 2026.12.00（Compose 1.13.1）、activity-compose 1.9.3 → 1.13.1、core-ktx 1.15.0 → 1.20.0、compileSdk/targetSdk 35 → 37、AGP 8.7.3 → 9.5.3、Kotlin 2.0.21 → 2.4.21、Gradle 8.9 → 9.6.0；versionCode 14 → 15。
  - 结论：dev.8 源码里没有新增页面级纵向动画；若现象确从 dev.8 起出现，只可能来自 targetSdk 37/Android 17 平台行为（含预测性返回）或 Compose 1.13.1 库行为。
- dev.16 源码核查（e1e86e9）：子页转场已为 EnterTransition.None togetherWith ExitTransition.None（fromSub || toSub）；底栏/FAB/AI 浮层为 if 直接显隐；LocalEntryAnim provides false 关闭 AppearIn/SBCard；子页内仅剩录入页单科/全科切换 AnimatedVisibility(expandVertically)（首次进入 visible=true 不播）、设置更新检查 animateContentSize、图表点选/展开、预测性返回跟手 graphicsLayer。理论上 A 场景（点进子页/返回）不应有任何向上动画。
- 设备版本重要发现：用户多次在 Download 里的多个 artifact 之间切换安装。2027-01-01 22:01–22:30（设备时间）装的是 dev.16（versionCode 23，zip (14) md5 4418892a6f83472a8674628a8281c1df）；22:30:02 又装回了 dev.14（versionCode 21，md5 7f5f24307ae1805ba3e68ede5a7c06d2 = zip (12)）。dev.14 仍有 AppearIn/SBCard 24/28dp 上移、底栏弹上、FAB 放大与子页横向滑入——在 dev.14 上看到「从下向上」是预期行为。以后排查症状前必须先确认当时安装的 versionCode/md5。
- dev.17 改动（在 e1e86e9 基础）：android/app/build.gradle.kts 的 targetSdk = 37 → 35（compileSdk 保持 37.1，Compose BOM 保持 2026.12.00，Manifest 保留 enableOnBackInvokedCallback=true 以免破坏返回手势）；versionCode 24 / versionName 1.4.0-dev.17；Model.kt APP_VERSION。没有任何动画代码改动。
- 判定方法：在 Android 17 设备上分别装 dev.16（zip (14)）与 dev.17，同一操作（点进设置/详情再返回）对比：
  - dev.17 动画消失 → 是 Android 17 对 targetSdk 37 应用的平台窗口/返回过渡；可进一步只回退 Compose BOM 或把 dev.7 平台配置逐项恢复定位。
  - dev.17 仍有 → 与 targetSdk 无关；下一步回退 Compose BOM/activity-compose 到 dev.7 版本，或录屏逐帧定位移动的具体 Composable。
