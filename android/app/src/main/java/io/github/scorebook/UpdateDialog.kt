package io.github.scorebook

import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

// 发现新版本时的更新弹窗：查看说明、应用内下载 APK、校验后交给系统安装器。
@Composable
fun UpdateDialog(repo: Repo, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val info = repo.update?.info
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var downloading by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf<Int?>(null) }
    var errMsg by remember { mutableStateOf<String?>(null) }
    var pendingInstall by remember { mutableStateOf<File?>(null) }

    fun installApk(file: File) {
        try {
            val uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".updates", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            ctx.startActivity(intent)
        } catch (e: Exception) {
            errMsg = e.message ?: repo.t("无法启动安装", "Unable to start installer")
        }
    }

    val settingsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        val file = pendingInstall ?: return@rememberLauncherForActivityResult
        if (!file.exists()) {
            errMsg = repo.t("安装包已不存在，请重新下载", "The APK is gone; download again")
            pendingInstall = null
        } else if (ctx.packageManager.canRequestPackageInstalls()) {
            installApk(file)
        } else {
            errMsg = repo.t("未授予安装未知应用权限", "Permission to install unknown apps was not granted")
        }
    }

    fun requestInstall(file: File) {
        if (ctx.packageManager.canRequestPackageInstalls()) {
            installApk(file)
        } else {
            pendingInstall = file
            try {
                val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + ctx.packageName))
                settingsLauncher.launch(intent)
            } catch (e: Exception) {
                errMsg = repo.t("无法打开安装权限设置", "Unable to open unknown-sources settings")
            }
        }
    }

    if (info == null || !info.available) return
    val percent = progress
    AlertDialog(
        onDismissRequest = { if (!downloading) onDismiss() },
        title = { Text(repo.t("发现新版本 v", "New version available: v") + info.version) },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                Text(
                    repo.t("当前版本 v", "Current version v") + APP_VERSION + " → " + repo.t("最新版本 v", "Latest version v") + info.version,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (info.title.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(info.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                }
                if (info.notes.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(info.notes, style = MaterialTheme.typography.bodySmall)
                }
                if (downloading || percent != null) {
                    Spacer(Modifier.height(12.dp))
                    if (percent != null) {
                        LinearProgressIndicator(progress = { percent / 100f }, modifier = Modifier.fillMaxWidth())
                    } else {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (percent != null) repo.t("正在下载… ", "Downloading… ") + percent + "%" else repo.t("正在下载…", "Downloading…"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                errMsg?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
                if (!downloading && percent == 100 && pendingInstall != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(repo.t("下载完成，点「安装」交给系统安装器。", "Download complete; tap Install to open the system installer."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        confirmButton = {
            val file = pendingInstall
            if (file != null && !downloading) {
                TextButton(onClick = { requestInstall(file) }) { Text(repo.t("安装", "Install")) }
            } else {
                TextButton(enabled = !downloading, onClick = {
                    downloading = true
                    progress = null
                    errMsg = null
                    pendingInstall = null
                    scope.launch {
                        try {
                            val saved = withContext(Dispatchers.IO) {
                                downloadUpdateApk(ctx, info) { p -> mainHandler.post { progress = p } }
                            }
                            pendingInstall = saved
                            downloading = false
                            progress = 100
                            requestInstall(saved)
                        } catch (e: CancellationException) {
                            downloading = false
                            throw e
                        } catch (e: Exception) {
                            downloading = false
                            errMsg = e.message ?: repo.t("下载失败", "Download failed")
                        }
                    }
                }) { Text(if (downloading) repo.t("下载中…", "Downloading…") else repo.t("立即更新", "Update now")) }
            }
        },
        dismissButton = {
            TextButton(enabled = !downloading, onClick = onDismiss) { Text(repo.t("稍后", "Later")) }
        }
    )
}
