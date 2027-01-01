# 成绩本（原生 Android）

Material 3 Expressive 风格的原生 Android 成绩记录应用，Kotlin + Jetpack Compose 实现（无 WebView/Web 技术）。

- 包名 `io.github.scorebook`，版本 `1.3.0-dev.1`（versionCode 4），Apache-2.0。
- 功能：首页 / 记录 / 趋势 / 统计 / 我的；录入考试；科目与目标管理；设置（外观、语言、自动检查更新、关于）；备份（SAF 文件导入导出、剪贴板、旧版备份文本迁移）；GitHub 私有仓库同步（按 exam id 合并 + tombstone，冲突二选一，PAT 仅存本机）；更新检查（最新 Release，无 Release 时比较 main 最新提交与构建提交）。
- 动画始终开启：页面切换、列表、数字、图表路径与主题变化均用 Compose 弹簧/缓动动画。
- 只支持 Android 8.0+（minSdk 26）。

## 构建

APK 只通过 GitHub Actions 构建（`.github/workflows/build.yml`），产物为 `scorebook-debug-apk`。本地不安装 Android SDK/Gradle 工具链。

## 数据与旧版

数据保存在应用私有存储（`SharedPreferences`，键 `scorebook.state.v1`），同步配置单独保存。旧版 `com.scorebook.highschool` 的备份文本（JSON）可通过“粘贴导入文本/导入 JSON”迁移。

## 许可证

Apache-2.0（见 [LICENSE](LICENSE)）。
