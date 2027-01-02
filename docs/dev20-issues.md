# dev.20 问题记录（MiuiX 分支）

> 分支：miuix（原 dsh-ea59b7de-16ad），包含 dev.19 双界面风格与 dev.20 MiuiX 侧重做；dev.20 提交 4b80921 + 378cc1b + 82684b7，CI run 53339177494 success，产物 scorebook-release-apk 16,116,366 字节；未合并 main、未打 tag/Release。
> 记录时间：2027-01-02。用户 m03790 评价 dev.20 的沉浸式导航栏/预测性返回「做得不对头」，改为回到 main（dev.18）重做；本分支保留作参考。

## dev.20 的问题

1. **沉浸式导航栏只做在 MiuiX 侧，还替换了底栏**：实际只改了 MiuiX 分支（换成模板 `GlassNavigationBar`）并引入整套 miuix 依赖（miuix-core/ui/blur/material/glass/icons-symbol/squircle:0.9.5-rc08 等），Material 3 侧完全没动；而 dev.18 本来已有 `enableEdgeToEdge`（`MainActivity.kt:255-259`）与透明系统栏（`:237-242`），真正缺的是内容延伸到底栏后、悬浮半透明底栏、统一 inset 处理。把 M3 侧继续留在旧的不透明整条底栏，等于两套界面行为不一致。
2. **预测性返回是手写假动画**：`PredictiveBackHandler` + `backProgress` 只对整页 `graphicsLayer` 做缩小/淡出/右移（scale 1-0.05p、alpha 1-0.08p、translationX 24dp*p），取消时 spring(0.75, MediumLow) 回弹；Manifest 虽然在 dev.20 加了 `android:enableOnBackInvokedCallback="true"`，但返回过程没有预览返回目标页，抬手后才切路由——这不是系统预测性返回应有的「跟手预览目标页」。
3. **另起 2132 行 `MiuixApp.kt`，路由分叉**：所有 MiuiX 页面（13 个）、全部对话框、GlassNavigationBar/GlassFloatingActionButton、预测性返回逻辑都在这个新文件里单独实现，AI 填写页、对话框、编辑返回详情等返回逻辑与 M3 的 `ScorebookApp` 各一套，后续改路由/动画要改两处，容易再漂移。
4. 附加问题：解 dev.20 的首次 CI（run 53338553617）还遇到 `pointerInput`、`layerBackdrop` 缺 import，以及 miuix-blur minSdk 33 与 minSdk 26 冲突（用 `uses-sdk tools:overrideLibrary` 绕过）；说明这次大改未先在本地核对依赖边界就推了 CI。

## 正确整改方向（供以后参考）

- 沉浸式导航栏统一在 M3 主路径上做：保留透明系统栏/边到边，底栏改悬浮半透明圆角胶囊、内容延伸其下、统一处理底部 inset（去掉 Detail 里多余的 `navigationBarsPadding()` 双安全区），不引入整套 miuix 依赖。
- 预测性返回用真正的 `androidx.activity.compose.PredictiveBackHandler` 跟手预览返回目标页（不是整页缩放），Manifest 开 `enableOnBackInvokedCallback`，根页面不拦截交给系统。
- 不在两套 App 里复制路由逻辑。
