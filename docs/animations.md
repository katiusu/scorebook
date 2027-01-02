# 动画与返回手势存档

## Material 3 侧（MainActivity.kt）

- `AnimatedContent(targetState = repo.sub ?: repo.tab)` 的 transitionSpec：
  - `toSub && !fromSub`：新页右侧滑入（`slideInHorizontally(360){it/3}+fadeIn(240)`），旧页左移淡出。
  - `fromSub && !toSub`：子页右滑出，标签页只淡入。
  - `fromSub && toSub && (about→settings / credits→about / entry→detail)`：子页右滑出，父级从左侧轻微滑入。
  - 其余（标签页之间）：纵向 `slideInVertically{it/16}+fadeIn+scaleIn(0.97)` 对 `slideOutVertically{-it/24}+fadeOut+scaleOut(0.985)`。
- `AppearIn` / `SBCard` 的从下到上入场由 `LocalEntryAnim` 控制：子页为 false，标签页为 true。
- 底栏/FAB 用 `AnimatedVisibility` 弹簧入场（M3 侧）。
- 注意：本文件在 dev.18 回滚重建时随 docs/ 一起丢失过，dev.20 已补回并加入 MiuiX 侧内容。

## MiuiX 侧（MiuixApp.kt）

- 不使用 `AnimatedContent`；页面切换瞬时。底栏 `GlassNavigationBar`、FAB `GlassFloatingActionButton` 直接条件显示。
- 预测性返回：`PredictiveBackHandler(enabled = repo.sub != null)` + `Animatable backProgress`；跟手变换 `scale = 1-0.05p`、`alpha = 1-0.08p`、`translationX = 24dp*p`；提交后回退路由，取消弹簧回弹。
- 模板组件自身的滚动模糊/顶栏动画由 miuix 库提供；对话框为 `GlassDialog` 内置过渡。
- 图表（Charts.kt）继续复用，点选弹簧/光晕/全屏展开动画未改动。

## 关键教训

- Compose 中 `AnimatedContent` 切换会销毁旧内容，子页内共享的入场动画（AppearIn/SBCard）在返回时重建重播；统一用 `LocalEntryAnim` 关闭。
- 用户感知的「从下向上」动画来自标签页卡片入场与底栏/FAB 弹簧，而非子页转场。
- 用户要求所有技术信息落盘存档，因此文档改动必须随代码一起提交。
