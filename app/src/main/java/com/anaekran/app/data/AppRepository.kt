package com.anaekran.app.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    suspend fun loadInstalledApps(): List<InstalledApp> = withContext(Dispatchers.Default) {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos: List<ResolveInfo> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(mainIntent, 0)
        }

        val ownPackage = context.packageName
        val seenPackages = HashSet<String>()

        resolveInfos
            .asSequence()
            .filter { info ->
                val pkg = info.activityInfo.packageName
                pkg != ownPackage && seenPackages.add(pkg)
            }
            .mapIndexedNotNull { index, info ->
                runCatching {
                    val pkg = info.activityInfo.packageName
                    val activityName = info.activityInfo.name
                    val label = info.loadLabel(pm).toString().trim().ifEmpty { pkg }
                    val drawable = info.loadIcon(pm)
                    val bitmap = drawable.toBitmap(
                        width = ICON_RENDER_PX,
                        height = ICON_RENDER_PX,
                        config = Bitmap.Config.ARGB_8888,
                    )
                    val colorResult = ColorAnalyzer.extractDominantColor(bitmap)
                    val categoryLabel = resolveCategoryLabel(info.activityInfo.applicationInfo)

                    InstalledApp(
                        packageName = pkg,
                        activityName = activityName,
                        label = label,
                        categoryLabel = categoryLabel,
                        icon = bitmap.asImageBitmap(),
                        dominantColorInt = colorResult.colorInt,
                        dominantHex = colorResult.hex,
                        hsl = colorResult.hsl,
                        colorFamily = colorResult.family,
                        colorSortKey = colorResult.sortKey,
                        defaultOrder = index,
                    )
                }.getOrNull()
            }
            .sortedWith { a, b ->
                ColorAnalyzer.turkishCollator.compare(a.label, b.label)
            }
            .mapIndexed { idx, app -> app.copy(defaultOrder = idx) }
            .toList()
    }

    private fun resolveCategoryLabel(appInfo: ApplicationInfo): String {
        return when (appInfo.category) {
            ApplicationInfo.CATEGORY_GAME -> "Oyun"
            ApplicationInfo.CATEGORY_AUDIO -> "Ses"
            ApplicationInfo.CATEGORY_VIDEO -> "Video"
            ApplicationInfo.CATEGORY_IMAGE -> "Medya"
            ApplicationInfo.CATEGORY_SOCIAL -> "Sosyal"
            ApplicationInfo.CATEGORY_NEWS -> "Haberler"
            ApplicationInfo.CATEGORY_MAPS -> "Haritalar"
            ApplicationInfo.CATEGORY_PRODUCTIVITY -> "Üretkenlik"
            else -> if ((appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0) "Sistem" else "Uygulama"
        }
    }

    fun launchApp(packageName: String) {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching {
                context.startActivity(intent)
            }.onFailure {
                Toast.makeText(context, "Uygulama açılamadı", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Başlatma bağlantısı bulunamadı", Toast.LENGTH_SHORT).show()
        }
    }

    fun openAppInfo(packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(intent)
        }
    }

    fun loadSortMode(): SortMode = SortMode.fromKey(prefs.getString(KEY_SORT_MODE, null))
    fun saveSortMode(mode: SortMode) = prefs.edit().putString(KEY_SORT_MODE, mode.key).apply()

    fun loadSortDirection(): SortDirection =
        SortDirection.fromKey(prefs.getString(KEY_SORT_DIR, null))

    fun saveSortDirection(dir: SortDirection) =
        prefs.edit().putString(KEY_SORT_DIR, dir.key).apply()

    fun loadWallpaper(): WallpaperId =
        WallpaperId.fromKey(prefs.getString(KEY_WALLPAPER, null))

    fun saveWallpaper(id: WallpaperId) =
        prefs.edit().putString(KEY_WALLPAPER, id.key).apply()

    fun loadDockedPackages(): List<String> {
        val raw = prefs.getString(KEY_DOCKED, null) ?: return emptyList()
        return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.take(4)
    }

    fun saveDockedPackages(packages: List<String>) {
        prefs.edit().putString(KEY_DOCKED, packages.take(4).joinToString(",")).apply()
    }

    companion object {
        private const val PREFS_NAME = "ana_ekran_prefs"
        private const val KEY_SORT_MODE = "sort_mode"
        private const val KEY_SORT_DIR = "sort_direction"
        private const val KEY_WALLPAPER = "wallpaper_id"
        private const val KEY_DOCKED = "docked_packages"
        private const val ICON_RENDER_PX = 144
    }
}
