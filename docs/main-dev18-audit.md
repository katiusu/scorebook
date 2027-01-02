# main（dev.18）动画与导航/返回问题审计（2027-01-02）

> 基线：`main` = `58846c0`（1.4.0-dev.18，versionCode 25）。设备当时安装的是 dev.20（versionCode 27），需先装回 dev.18 验证。
> 本文件由对话记录 + 源码逐行核对生成；本地无 Android SDK/Gradle，未编译、未真机验证。

## 一、上一轮（dev.20）做得不对的地方（已撇掉，仅存档）

1. 沉浸式导航栏只做在 MiuiX 专用分支里，还替换成模板 `GlassNavigationBar` 并引入整套 miuix 依赖；dev.18 只有 Material 3 一套 UI，M3 侧完全没改。而 dev.18 本来已有 `enableEdgeToEdge`（`MainActivity.kt:255-259`）与透明系统栏（`:237-242`），缺的是内容真正延伸到导航栏后 + 悬浮/半透明底栏 + 统一 inset 处理。
2. 预测性返回是手写假动画：`PredictiveBackHandler` + `backProgress` 只对整页 `graphicsLayer` 做缩小/淡出/右移（scale 1-0.05p、alpha 1-0.08p、translationX 24dp*p），既没有在 Manifest 开启 `enableOnBackInvokedCallback`（dev.18 清单无此属性），也没有预览返回目标页，抬手后才切路由。
3. dev.20 另起 2132 行 `MiuixApp.kt`，路由返回逻辑与 M3 分叉（AI 填写页、对话框、编辑返回详情各自一套）。
4. dev.20 分支 `dsh-ea59b7de-16ad` 保留不动，未合并 main。

## 二、dev.18（main）现状：页面里还有哪些「从下向上」/问题动画

按源码行号（`android/app/src/main/java/io/github/scorebook/MainActivity.kt`，基线 `58846c0`）：

| 位置 | 动画 | 表现 |
|---|---|---|
| `:346-350` | 底栏 `AnimatedVisibility` enter = `slideInVertically(spring(0.68, MediumLow)) { it } + fadeIn(220)` | 进/出子页、切标签页时底栏从屏幕底部整条弹上来（约 700ms） |
| `:353-357` | FAB `AnimatedVisibility` enter = `scaleIn(spring(0.4, Medium), 0.4f) + fadeIn(200)` | 底栏同节奏放大弹出 |
| `:448-460` | `AppearIn`：`translationY` 28dp→0 spring + alpha tween360，`delay(idx*45ms)` | 标签页卡片错峰从下往上淡入 |
| `:544-556` | `SBCard`：`translationY` 24dp→0 spring + alpha tween380 | 同上，卡片上移 |
| `:399-401` | `LocalEntryAnim provides !isSubPage` | 只关闭了 7 个子页内部的 AppearIn/SBCard；标签页仍全部播上移动画 |
| `:394-395` | 标签页间切换 `fadeIn(320)+slideInVertically(380){it/16}+scaleIn(0.97)` togetherWith `fadeOut(150)+slideOutVertically(240){-it/24}+scaleOut(0.985)` | 切标签页整页从下往上滑 |
| `:379-383` | 子页转场：右滑入 `it/3`、左移退出 `-it/10`、返回右滑出 `it/3`、淡入 | 子页打开/关闭仍有横向转场（dev.16 已删，main 没有） |
| `:795-799` | 首页展开/收起全部考试 `AnimatedContent` + `slideInVertically{it/14}` | 展开时向上滑入 |
| `:1178-1182` | 趋势页「各次成绩」列表 `AnimatedContent` + `slideInVertically{it/12}` | 切换科目/成绩更新时向上滑入 |
| `:828, :843, :965, :1258-1264, :1750-1806, :1891, :2149, :2326...` | 各页面内 `AppearIn(i)` 调用 | Home/Stats/About/Entry/AI 页大量错峰上移 |
| `:2129-2173` | 录入页全科/单科切换 `AnimatedVisibility(expandVertically)` | 单科区域展开/收起 |
| `:2243-2246` | AI 填写页 `AnimatedVisibility(slideInHorizontally{it/4})` | 横向滑入 |
| `:2377-2380` | AI 复制提示 `expandVertically` | 展开 |
| `:1638-1641` | 设置强调色选中勾 `scaleIn` | 弹性放大 |
| `:1689` | 关于页 logo `rememberInfiniteTransition` 呼吸 | 持续缩放 |
| Charts.kt `:238` | 图表载入 `tween(860)` 横向裁剪擦除 | 图表载入 |
| Charts.kt `:485` | 中位数/平均数摘要 `AnimatedContent(slideInVertically{it/8})` | 向上滑入 |

结论：dev.18 仍保有「标签页卡片 AppearIn/SBCard 上移 + 底栏整条弹上 + FAB 放大 + 标签页切换整页上滑 + 首页/趋势/图表摘要上滑」这一整套从下向上的动画，与被回滚前用户反复报告的现象同源。

## 三、为什么 main 会有这些问题（根因）

1. **重建范围只到 dev.14**：dev.18（`58846c0`）是以 dev.7（`31c4ccd`）为父、`git revert` 掉 dev.8 后，只把 dev.9–dev.14 的功能搬回来（用户 m03102 要求「到 dev14」）。
2. **修复这些动画的提交在 dev.15/dev.16，晚于 dev.14，因此不在 main 里**：
   - `ae3d9b2`（dev.15）：全局 `LocalEntryAnim provides false`（关掉所有 AppearIn/SBCard 上移）、底栏 enter 改纯 `fadeIn(220)`、FAB enter 改纯 `fadeIn(200)`。
   - `e1e86e9`（dev.16）：子页转场全部 `EnterTransition.None togetherWith ExitTransition.None`；底栏/FAB 由 `AnimatedVisibility` 改 `if (showBar)` 直接显隐；AI 填写页改瞬时；RankScreen 图表关载入擦除。
   - 这两个提交只在 `backup-dev17` 分支上；`git merge-base --is-ancestor ae3d9b2 main` = NO，`e1e86e9 main` = NO。
3. **dev.13/dev.14 只修了子页局部**：dev.13 只让子页内部 `LocalEntryAnim=false`（Detail 本来 `SBCard(animate=false)`，观感小），dev.14 只按前进/返回重排子页横向转场；标签页入场、底栏/FAB 弹入、标签页纵向切换都没动，所以重建回 dev.14 后「从下向上」的问题又回来了。
4. dev.17（`90f984e`，只回退 targetSdk 35 做对照）同样不在 main 历史里；dev.18 构建链是 dev.7 那套（AGP 8.7.3 / Kotlin 2.0.21 / Compose BOM 2024.12.01 / targetSdk 35），不是平台动画差异导致。

## 四、若要继续整改（待用户确认，尚未动代码）

- 在 main（dev.18）上直接做：
  1. 沉浸式导航栏（M3 统一）：保持透明系统栏/边到边，底栏改悬浮半透明圆角胶囊、内容延伸其下、统一 inset（去掉 Detail 的额外 navigationBarsPadding 双安全区）。
  2. 预测性返回：Manifest `enableOnBackInvokedCallback="true"` + `PredictiveBackHandler` 跟手真实目标页预览（不是整页缩放），取消弹簧回弹。
  3. 是否同时把 dev.15/dev.16 里「全局关闭 AppearIn/SBCard、底栏/FAB 瞬时、子页无转场」的修复在 main 上补回（消除从下向上动画）。
  4. 贡献者 zhengeren → Epsilune（链接 https://github.com/Epsilune、昵称 Epsilune、@Epsilune、头像 avatar_epsilune.png，删 avatar_zhengeren.png；README 第 21 行同步）。
  5. 版本 1.4.0-rc.1（versionCode 25→26，Model.kt:21 / build.gradle.kts / README 同步）；不 tag、不发 Release。
