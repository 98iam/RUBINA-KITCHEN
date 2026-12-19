package com.rubinakitchen.update

import android.app.Application
import android.content.Intent
import android.content.pm.PackageInfo
import android.os.Build
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rubinakitchen.network.AppVersionDto
import com.rubinakitchen.network.RubinaApiClient
import com.rubinakitchen.network.SessionStore
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

sealed interface UpdateUiState {
    data object Idle : UpdateUiState
    data class Available(val info: AppVersionDto) : UpdateUiState
    data class Downloading(val info: AppVersionDto, val progress: Float?) : UpdateUiState
    data class NeedsInstallPermission(
        val info: AppVersionDto,
        val apkFile: File,
        val message: String = "Allow installs from this app to finish updating.",
    ) : UpdateUiState
    data class ReadyToInstall(val info: AppVersionDto, val apkFile: File) : UpdateUiState
    data class Error(val info: AppVersionDto, val message: String) : UpdateUiState
    data object Done : UpdateUiState
}

class AppUpdateController(application: Application) : AndroidViewModel(application) {
    private val app: Application = application
    private val api = RubinaApiClient(SessionStore(application))
    private val downloader = AppApkDownloader()

    private val _state = MutableStateFlow<UpdateUiState>(UpdateUiState.Idle)
    val state: StateFlow<UpdateUiState> = _state.asStateFlow()

    private var checked = false
    private var activeAppKey: String = ""
    private var downloadJob: Job? = null

    fun checkForUpdate(appKey: String) {
        if (checked) return
        checked = true
        activeAppKey = appKey

        viewModelScope.launch {
            val installed = installedVersionCode()
            withContext(Dispatchers.IO) { cleanupOldUpdates(appKey, installed) }

            val remote = withTimeoutOrNull(8_000L) {
                runCatching { api.getAppVersion(appKey) }.getOrNull()
            } ?: return@launch

            if (
                remote.versionCode.toLong() > installed &&
                remote.apkUrl.startsWith("https://") &&
                SHA256_REGEX.matches(remote.sha256)
            ) {
                _state.value = UpdateUiState.Available(remote)
            }
        }
    }

    fun onUpdateClicked() {
        val info = when (val current = _state.value) {
            is UpdateUiState.Available -> current.info
            is UpdateUiState.Error -> current.info
            else -> return
        }
        val appKey = activeAppKey.ifBlank { info.app }
        val expectedSha = info.sha256.lowercase()
        val dest = apkDestination(appKey, info.versionCode)

        downloadJob?.cancel()
        downloadJob = viewModelScope.launch {
            val cachedMatches = withContext(Dispatchers.IO) {
                dest.exists() && runCatching { AppApkDownloader.sha256Of(dest) == expectedSha }.getOrDefault(false)
            }
            if (cachedMatches) {
                beginInstall(info, dest)
                return@launch
            }

            _state.value = UpdateUiState.Downloading(info, progress = null)
            try {
                val actualSha = downloader.download(
                    url = info.apkUrl,
                    dest = dest,
                    onProgress = { progress ->
                        _state.value = UpdateUiState.Downloading(info, progress)
                    },
                )
                if (actualSha != expectedSha) {
                    withContext(Dispatchers.IO) { dest.delete() }
                    _state.value = UpdateUiState.Error(info, "Update failed verification. Try again.")
                    return@launch
                }
                beginInstall(info, dest)
            } catch (_: CancellationException) {
                withContext(Dispatchers.IO) {
                    File(dest.parentFile, "${dest.name}.tmp").delete()
                }
                _state.value = UpdateUiState.Available(info)
            } catch (_: Throwable) {
                withContext(Dispatchers.IO) {
                    File(dest.parentFile, "${dest.name}.tmp").delete()
                    dest.delete()
                }
                _state.value = UpdateUiState.Error(info, "Could not download the update. Please try again.")
            }
        }
    }

    private fun beginInstall(info: AppVersionDto, apkFile: File) {
        if (!app.packageManager.canRequestPackageInstalls()) {
            _state.value = UpdateUiState.NeedsInstallPermission(info, apkFile)
            return
        }
        _state.value = UpdateUiState.ReadyToInstall(info, apkFile)
        launchInstaller(info, apkFile)
    }

    fun onPermissionResult() {
        val current = _state.value as? UpdateUiState.NeedsInstallPermission ?: return
        if (app.packageManager.canRequestPackageInstalls()) {
            _state.value = UpdateUiState.ReadyToInstall(current.info, current.apkFile)
            launchInstaller(current.info, current.apkFile)
        } else {
            _state.value = current.copy(
                message = "Install permission is required to finish updating. Enable it in Settings and try again.",
            )
        }
    }

    private fun launchInstaller(info: AppVersionDto, apkFile: File) {
        runCatching {
            val uri = FileProvider.getUriForFile(
                app,
                "${app.packageName}.fileprovider",
                apkFile,
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            app.startActivity(intent)
        }.onFailure {
            _state.value = UpdateUiState.Error(info, "Could not open the installer")
        }
    }

    fun onCancelDownload() {
        downloadJob?.cancel()
    }

    fun onLater() {
        _state.value = UpdateUiState.Idle
    }

    fun onDismissError() {
        _state.value = UpdateUiState.Idle
    }

    override fun onCleared() {
        downloadJob?.cancel()
        api.client.close()
        super.onCleared()
    }

    private fun installedVersionCode(): Long {
        val pkgInfo: PackageInfo = app.packageManager.getPackageInfo(app.packageName, 0)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pkgInfo.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            pkgInfo.versionCode.toLong()
        }
    }

    private fun updateDir(): File = File(app.cacheDir, UPDATE_DIR_NAME)

    private fun apkDestination(appKey: String, versionCode: Int): File =
        File(updateDir(), "$appKey-$versionCode.apk")

    private fun cleanupOldUpdates(appKey: String, installedVersion: Long) {
        val dir = updateDir()
        if (!dir.exists()) return
        val prefix = "$appKey-"
        dir.listFiles()?.forEach { file ->
            val name = file.name
            if (name.endsWith(".tmp")) {
                file.delete()
                return@forEach
            }
            if (name.startsWith(prefix) && name.endsWith(".apk")) {
                val versionPart = name.removePrefix(prefix).removeSuffix(".apk").toLongOrNull()
                if (versionPart != null && versionPart <= installedVersion) {
                    file.delete()
                }
            }
        }
    }

    companion object {
        private const val UPDATE_DIR_NAME = "app_update"
        private val SHA256_REGEX = Regex("^[0-9a-fA-F]{64}$")
    }
}
