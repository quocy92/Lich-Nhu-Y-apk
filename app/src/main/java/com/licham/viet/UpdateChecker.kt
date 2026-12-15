package com.licham.viet

import android.app.Activity
import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class UpdateChecker(
    private val activity: Activity,
    private val versionJsonUrl: String
) {
    private val prefs = activity.getSharedPreferences("lich_nhu_y_update", Context.MODE_PRIVATE)

    fun checkForUpdate(showNoUpdateToastOrDialog: Boolean = false) {
        thread {
            try {
                val conn = (URL(versionJsonUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10000
                    readTimeout = 10000
                    instanceFollowRedirects = true
                }
                val jsonText = conn.inputStream.bufferedReader().use { it.readText() }
                conn.disconnect()

                val json = JSONObject(jsonText)
                val remoteVersionCode = json.optInt("versionCode", 0)
                val remoteVersionName = json.optString("versionName", "")
                val apkUrl = json.optString("apkUrl", "")
                val changelog = json.optString("changelog", "Có phiên bản mới.")

                val currentVersionCode = getCurrentVersionCode()

                activity.runOnUiThread {
                    if (remoteVersionCode > currentVersionCode && apkUrl.isNotBlank()) {
                        prefs.edit().putString("pending_apk_url", apkUrl).apply()
                        showUpdateDialog(remoteVersionName, changelog, apkUrl)
                    } else if (showNoUpdateToastOrDialog) {
                        AlertDialog.Builder(activity)
                            .setTitle("Cập nhật ứng dụng")
                            .setMessage("Bạn đang dùng phiên bản mới nhất.")
                            .setPositiveButton("Đóng", null)
                            .show()
                    }
                }
            } catch (_: Exception) {
                if (showNoUpdateToastOrDialog) {
                    activity.runOnUiThread {
                        AlertDialog.Builder(activity)
                            .setTitle("Lỗi kiểm tra cập nhật")
                            .setMessage("Không thể kiểm tra phiên bản mới lúc này.")
                            .setPositiveButton("Đóng", null)
                            .show()
                    }
                }
            }
        }
    }

    fun resumePendingDownloadIfPermitted() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            activity.packageManager.canRequestPackageInstalls()
        ) {
            val savedUrl = prefs.getString("pending_apk_url", null)
            if (!savedUrl.isNullOrBlank()) {
                prefs.edit().remove("pending_apk_url").apply()
                downloadAndInstallApk(savedUrl)
            }
        }
    }

    private fun getCurrentVersionCode(): Long {
        val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.packageManager.getPackageInfo(
                activity.packageName,
                PackageManager.PackageInfoFlags.of(0)
            )
        } else {
            @Suppress("DEPRECATION")
            activity.packageManager.getPackageInfo(activity.packageName, 0)
        }

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pkgInfo.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            pkgInfo.versionCode.toLong()
        }
    }

    private fun showUpdateDialog(versionName: String, changelog: String, apkUrl: String) {
        AlertDialog.Builder(activity)
            .setTitle("Có bản cập nhật $versionName")
            .setMessage(changelog)
            .setPositiveButton("Cập nhật ngay") { _, _ ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                    !activity.packageManager.canRequestPackageInstalls()
                ) {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:${activity.packageName}")
                    )
                    activity.startActivity(intent)
                } else {
                    prefs.edit().remove("pending_apk_url").apply()
                    downloadAndInstallApk(apkUrl)
                }
            }
            .setNegativeButton("Để sau", null)
            .show()
    }

    private fun downloadAndInstallApk(apkUrl: String) {
        @Suppress("DEPRECATION")
        val progress = ProgressDialog(activity).apply {
            setMessage("Đang tải bản cập nhật...")
            setCancelable(false)
            show()
        }

        thread {
            try {
                val outFile = File(activity.externalCacheDir ?: activity.cacheDir, "update_latest.apk")
                val conn = (URL(apkUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15000
                    readTimeout = 30000
                    instanceFollowRedirects = true
                }
                conn.inputStream.use { input ->
                    FileOutputStream(outFile).use { output ->
                        input.copyTo(output)
                    }
                }
                conn.disconnect()

                activity.runOnUiThread {
                    progress.dismiss()
                    installApk(outFile)
                }
            } catch (_: Exception) {
                activity.runOnUiThread {
                    progress.dismiss()
                    AlertDialog.Builder(activity)
                        .setTitle("Tải bản cập nhật thất bại")
                        .setMessage("Vui lòng thử lại sau.")
                        .setPositiveButton("Đóng", null)
                        .show()
                }
            }
        }
    }

    private fun installApk(apkFile: File) {
        val apkUri: Uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            FileProvider.getUriForFile(
                activity,
                "${activity.packageName}.fileprovider",
                apkFile
            )
        } else {
            Uri.fromFile(apkFile)
        }

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        activity.startActivity(intent)
    }
}
