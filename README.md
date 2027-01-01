# 成绩本（Scorebook）

Material 3 Expressive 风格的原生 Android 成绩记录应用，使用 Kotlin + Jetpack Compose 实现，不使用 WebView 或 Web 技术。

- 包名 `io.github.scorebook`，版本 `1.4.0-dev.8`（versionCode 15），Apache-2.0。
- 只支持 Android 8.0+（minSdk 26），应用完全离线可用。
- 启动器图标沿用原版蓝紫渐变成绩折线样式；面向 Android 17（compileSdk / targetSdk 37）：全面 edge-to-edge 沉浸式（内容延伸至透明状态栏与手势导航栏下方）、启用预测性返回手势并支持手势跟手预览。

## 功能

- **五个页面**：首页 / 记录 / 趋势 / 统计 / 我的，加号进入考试录入页。
- **成绩管理**：全科（不需要选择科目，始终显示所有科目）或单科（单选一个科目，只填写该科分数与该科班排/年排；不填写、不保存总分排名）录入；切换全科/单科或单科切换科目时若已填内容会先弹确认，关闭确认不做任何更改；日期使用 `yyyymmdd` 并带 Material 3 日期选择器；支持整场考试与每个科目各自可选的班排/年排、备注；可筛选考试类型。单科记录只参与该科趋势与各科统计，不计入总分（首页总分与目标进度、总分趋势、平均/最高/最近总分均只统计全科记录）。
- **AI 辅助填写**：录入页顶部进入「用 AI 生成 JSON 填写」二级页：内含可直接复制的提示词（格式要求、单科与全科规则区分、信息不足先追问规则，并自动带入当前科目列表）、三步引导与「从剪贴板导入 JSON」；AI 返回的 JSON 会解析并自动回填到录入页（支持 `name/date/type/mode/note/ranks/scores/subjectRanks`）。JSON 标准：`mode:"full"` 用于两科及以上，`ranks` 为总分排名、`subjectRanks` 为各科排名；`mode:"single"` 时 `scores` 与 `subjectRanks` 只能有一个相同科目，只填该科 `subjectRanks`，不写 `ranks`；多科但说成单科时由 AI 改用 `full` 并在 JSON 后通知「已按全科处理」；App 导入端会对单科模式做兜底校验，遇到 `ranks` 或多科会提示让 AI 按最新标准重新生成。
- **趋势图表**：总分、单科平滑折线图，切换数据时曲线从旧形状渐变到新形状（包含面积渐变、数据点与坐标轴）；图上用粗虚线标出中位数（亮青色 #00C8D7）、平均数（亮粉色 #FF2D95）与目标分数（亮橙色 #FF8A00，仅分数图且设置过目标时显示，总分图用目标总分、单科图用该科目标），图下有对应颜色图例；点击数据点显示日期、考试名称与数值；每张图下方只显示中位数与平均数，右下角放大按钮打开可横向滑动的全屏长图（默认滚动到最右端，可继续点选数据点，虚线同样显示）。排名图（班排/年排）只有中位数与平均数虚线。
- **排名趋势**：趋势页的「各次成绩」下方进入排名二级页，仅包含当前范围（总分或该单科）的班排/年排两张折线图；含该科成绩但未填排名的考试仍会列出，以灰色点显示。
- **目标与科目**：目标总分、各科目标；自定义科目、满分、颜色、是否计入总分与是否赋分（赋分/原始双线）。
- **设置（二级页）**：外观（主题跟随系统/浅色/深色、五种强调色）、语言（简体中文 / English）、更新检查（自动检查更新开关即时生效）。
- **关于（二级页）**：版本与构建提交、检查更新、GitHub 仓库、贡献者（头像、昵称与 @ 账号，点击跳转 GitHub 个人页：远方缘分的天空 @katiusu、正e人 @ZhengERen）、开源致谢（独立二级页，列出名称与地址）、许可证与隐私。
- **备份**：SAF 导出/导入 JSON 文件、复制备份文本、粘贴导入文本、兼容旧版备份文本；清空数据会写入 tombstone 以便同步传播。我的页删除科目会先弹出警告（该科成绩与排名会从所有考试移除并同步到云端，不可恢复），关闭确认不做更改。
- **GitHub 同步**：向任意私有仓库 + 分支 + 路径（默认 `data/scorebook.json`）整份同步；按考试 id 与 `updatedAt` 合并、tombstone 标记删除；冲突时弹窗选择云端或本地；Fine-grained PAT 只存本机；支持手动拉取/推送/一键同步与启动自动拉取。
- **网络与更新检查**：只有配置同步或检查更新时才会联网；更新检查优先读取 GitHub Atom 源（`releases.atom` 与 `commits/main.atom`，无需 token 且不受匿名 API 限流），失败时回退 GitHub API；先比较最新 Release（含开发版预发布）与当前版本，没有更新的 Release 时再比较 main 最新提交与安装包构建提交，并修正了预发布版本号的数值比较。
- **删除与覆盖确认**：删除考试、删除科目、清空所有数据、清空已有目标、导入备份覆盖本机数据等会丢失数据的操作一律先弹确认框，取消、点空白或返回键关闭时不做任何更改。
- **返回栈与预测性返回**：顶部返回按钮、系统返回键与预测性返回手势统一走页面栈（关于 → 设置 → 来源页面；开源致谢 → 关于 → 设置；GitHub 同步 → 我的；排名 → 趋势；录入 → 来源页面；AI 填写覆盖层 → 录入页）。返回手势进行时页面会跟手缩放、淡出并位移，取消则回弹。
- **动画始终开启且平滑细腻**：页面方向感知切换、底部导航滑动指示器、列表交错入场与位移动画、数字滚动、折线 morph、颜色平滑过渡等，没有关闭动画的开关。折线图数据点绘制在最上层：初次揭晓时逐点弹性放大落位，曲线变形时点沿路径移动并回弹；点选时弹簧放大、持续脉动光晕与扩散波纹（卡片图与全屏长图一致，灰色无排名点同样适用）。

## 构建

APK 只通过 GitHub Actions 构建（`.github/workflows/build.yml`，JDK 21、Gradle 9.6.0、AGP 9.5.3、Kotlin 2.4.21、Compose BOM 2026.12.00、compileSdk 37.1 / targetSdk 37），使用仓库 Secrets 中的发布密钥库签名 Release 版本。推送 main、PR 或手动触发 workflow 会在 Actions 页面产出 `scorebook-release-apk` 构建产物；推送 `v*` 标签（如 `v1.3.0`）会自动创建对应 GitHub Release 并附上签名的 APK。本地不安装 Android SDK/Gradle 工具链。

## 数据与旧版

数据保存在应用私有存储（`SharedPreferences`，键 `scorebook.state.v1`），同步配置单独保存。旧版 `com.scorebook.highschool` 的备份文本（JSON）可通过“粘贴导入文本 / 导入 JSON”迁移。

## 开源致谢

- Jetpack Compose · Material 3 — Apache-2.0 — https://developer.android.com/jetpack/compose
- [m3e-canvas](https://github.com/lnkiai/m3e-canvas) — MIT — Material 3 Expressive 色板与动效参考
- [ui-moments](https://github.com/guanmo-ai/ui-moments) — MIT — 交互动效参考

## 许可证

Apache-2.0（见 [LICENSE](LICENSE)）。
