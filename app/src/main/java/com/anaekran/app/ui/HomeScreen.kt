package com.anaekran.app.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anaekran.app.data.AppRepository
import com.anaekran.app.data.ColorAnalyzer
import com.anaekran.app.data.ColorFamily
import com.anaekran.app.data.InstalledApp
import com.anaekran.app.data.SortDirection
import com.anaekran.app.data.SortMode
import com.anaekran.app.data.WALLPAPER_OPTIONS
import com.anaekran.app.ui.components.AppIconCell
import com.anaekran.app.ui.components.AppInfoSheet
import com.anaekran.app.ui.components.DockBar
import com.anaekran.app.ui.components.SearchAndSortBar
import com.anaekran.app.ui.components.StatusBarHeader
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val repository = remember(context) { AppRepository(context.applicationContext) }
    val scope = rememberCoroutineScope()

    var installedApps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var query by remember { mutableStateOf("") }
    var sortMode by remember { mutableStateOf(repository.loadSortMode()) }
    var sortDirection by remember { mutableStateOf(repository.loadSortDirection()) }
    var colorFilter by remember { mutableStateOf(ColorFamily.ALL) }
    var wallpaperId by remember { mutableStateOf(repository.loadWallpaper()) }
    var dockedPackages by remember { mutableStateOf(repository.loadDockedPackages()) }
    val currentDockedPackages by rememberUpdatedState(dockedPackages)
    var inspectedApp by remember { mutableStateOf<InstalledApp?>(null) }
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val timeFormat = remember { SimpleDateFormat("HH:mm", ColorAnalyzer.turkishLocale) }
    val dateFormat = remember { SimpleDateFormat("d MMMM EEEE", ColorAnalyzer.turkishLocale) }

    // Canlı saat güncellemesi
    LaunchedEffect(Unit) {
        while (true) {
            currentTimeMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    // Yüklü uygulamaları PackageManager üzerinden yükle
    LaunchedEffect(Unit) {
        val loaded = repository.loadInstalledApps()
        installedApps = loaded
        if (dockedPackages.isEmpty() && loaded.isNotEmpty()) {
            val initialDock = loaded.take(4).map { it.packageName }
            dockedPackages = initialDock
            repository.saveDockedPackages(initialDock)
        } else {
            val validDock = dockedPackages.filter { pkg -> loaded.any { it.packageName == pkg } }
            if (validDock != dockedPackages) {
                dockedPackages = validDock
                repository.saveDockedPackages(validDock)
            }
        }
        isLoading = false
    }

    // Yeni uygulama yüklendiğinde / kaldırıldığında listeyi otomatik yenile
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                scope.launch {
                    val refreshed = repository.loadInstalledApps()
                    installedApps = refreshed
                    val latestDock = currentDockedPackages
                    val validDock = latestDock.filter { pkg -> refreshed.any { it.packageName == pkg } }
                    if (validDock != latestDock) {
                        dockedPackages = validDock
                        repository.saveDockedPackages(validDock)
                    }
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        onDispose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    val activeWallpaper = remember(wallpaperId) {
        WALLPAPER_OPTIONS.firstOrNull { it.id == wallpaperId } ?: WALLPAPER_OPTIONS.first()
    }

    val dockedSet = remember(dockedPackages) { dockedPackages.toSet() }
    val dockedApps = remember(installedApps, dockedPackages) {
        dockedPackages.mapNotNull { pkg -> installedApps.firstOrNull { it.packageName == pkg } }
    }

    // Arama aktifken rıhtımdaki uygulamalar da sonuçlara dahil edilir
    val isSearching = query.isNotBlank()
    val basePool = remember(installedApps, dockedSet, isSearching) {
        if (isSearching) installedApps else installedApps.filterNot { it.packageName in dockedSet }
    }

    val availableFamilies = remember(basePool) {
        basePool.map { it.colorFamily }.toSet()
    }

    val visibleApps = remember(basePool, query, sortMode, sortDirection, colorFilter) {
        val normalizedQuery = query.trim().lowercase(ColorAnalyzer.turkishLocale)

        val filtered = basePool.filter { app ->
            if (sortMode == SortMode.COLOR && colorFilter != ColorFamily.ALL && app.colorFamily != colorFilter) {
                return@filter false
            }
            if (normalizedQuery.isEmpty()) return@filter true

            val haystack = buildString {
                append(app.label).append(' ')
                append(app.categoryLabel).append(' ')
                append(app.colorFamily.label).append(' ')
                append(app.packageName)
            }.lowercase(ColorAnalyzer.turkishLocale)

            haystack.contains(normalizedQuery)
        }

        when (sortMode) {
            SortMode.ALPHA -> {
                filtered.sortedWith { a, b ->
                    val cmp = ColorAnalyzer.turkishCollator.compare(a.label, b.label)
                    if (sortDirection == SortDirection.ASC) cmp else -cmp
                }
            }
            SortMode.COLOR -> {
                filtered.sortedWith { a, b ->
                    val cmp = a.colorSortKey.compareTo(b.colorSortKey)
                    val result = if (cmp != 0) cmp else ColorAnalyzer.turkishCollator.compare(a.label, b.label)
                    if (sortDirection == SortDirection.ASC) result else -result
                }
            }
            SortMode.CUSTOM -> filtered.sortedBy { it.defaultOrder }
        }
    }

    val currentDate = remember(currentTimeMillis) { Date(currentTimeMillis) }
    val timeText = remember(currentTimeMillis) { timeFormat.format(currentDate) }
    val dateText = remember(currentTimeMillis) { dateFormat.format(currentDate) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Tam ekran duvar kâğıdı + fallback gradyan
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(activeWallpaper.fallbackBrush),
        ) {
            activeWallpaper.drawableRes?.let { resId ->
                Image(
                    painter = painterResource(resId),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        // Okunabilirlik için ölçülmüş koyuluk katmanı (scrim)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(activeWallpaper.scrimBrush),
        )

        // Ana içerik
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            StatusBarHeader(
                timeText = timeText,
                selectedWallpaperId = wallpaperId,
                onSelectWallpaper = { id ->
                    wallpaperId = id
                    repository.saveWallpaper(id)
                },
            )

            // Canlı saat & tarih kahraman alanı
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = timeText,
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Normal,
                        letterSpacing = (-1.2).sp,
                        fontFeatureSettings = "tnum",
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.5f),
                            offset = Offset(0f, 2f),
                            blurRadius = 10f,
                        ),
                    ),
                )
                Text(
                    text = dateText,
                    style = TextStyle(
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.5f),
                            offset = Offset(0f, 1f),
                            blurRadius = 6f,
                        ),
                    ),
                )
            }

            // Anlık arama çubuğu & tek tuşla sıralama kontrolleri
            SearchAndSortBar(
                query = query,
                onQueryChange = { query = it },
                onSearchSubmit = {
                    // Klavyeden Arama tuşuna basınca ilk eşleşen uygulamayı doğrudan aç
                    visibleApps.firstOrNull()?.let { repository.launchApp(it.packageName) }
                },
                sortMode = sortMode,
                sortDirection = sortDirection,
                onSortClick = { mode ->
                    if (mode == SortMode.CUSTOM) {
                        sortMode = SortMode.CUSTOM
                        sortDirection = SortDirection.ASC
                        colorFilter = ColorFamily.ALL
                    } else if (sortMode == mode) {
                        sortDirection = if (sortDirection == SortDirection.ASC) {
                            SortDirection.DESC
                        } else {
                            SortDirection.ASC
                        }
                    } else {
                        sortMode = mode
                        sortDirection = SortDirection.ASC
                        if (mode != SortMode.COLOR) {
                            colorFilter = ColorFamily.ALL
                        }
                    }
                    repository.saveSortMode(sortMode)
                    repository.saveSortDirection(sortDirection)
                },
                colorFilter = colorFilter,
                onColorFilterChange = { colorFilter = it },
                availableFamilies = availableFamilies,
                resultCount = visibleApps.size,
                totalCount = basePool.size,
                modifier = Modifier.padding(bottom = 14.dp),
            )

            // Uygulama ızgarası
            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 2.5.dp)
                            Text(
                                text = "Uygulamalar ve renkler analiz ediliyor...",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 13.sp,
                            )
                        }
                    }
                }

                visibleApps.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 20.dp),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0x52020617))
                                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(24.dp))
                                .padding(horizontal = 24.dp, vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "Eşleşen uygulama bulunamadı",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "Farklı bir isim, kategori veya renk adı deneyebilirsiniz.",
                                color = Color.White.copy(alpha = 0.68f),
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                            )
                            Button(
                                onClick = {
                                    query = ""
                                    colorFilter = ColorFamily.ALL
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF020617),
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.padding(top = 10.dp),
                            ) {
                                Text(
                                    text = "Aramayı temizle",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }
                }

                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = 112.dp,
                        ),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        items(
                            items = visibleApps,
                            key = { it.packageName },
                        ) { app ->
                            AppIconCell(
                                app = app,
                                showColorMeta = sortMode == SortMode.COLOR,
                                onClick = { repository.launchApp(app.packageName) },
                                onLongClick = { inspectedApp = app },
                                modifier = Modifier.animateItem(
                                    placementSpec = spring(
                                        dampingRatio = 0.85f,
                                        stiffness = Spring.StiffnessMediumLow,
                                    ),
                                ),
                            )
                        }
                    }
                }
            }
        }

        // Alt yüzen rıhtım (Dock)
        DockBar(
            apps = dockedApps,
            onLaunchApp = { repository.launchApp(it.packageName) },
            onInspectApp = { inspectedApp = it },
            modifier = Modifier.align(Alignment.BottomCenter),
        )

        // Uzun basıldığında açılan renk & bilgi sayfası
        inspectedApp?.let { app ->
            val isDocked = app.packageName in dockedSet
            AppInfoSheet(
                app = app,
                isDocked = isDocked,
                canPinMore = dockedPackages.size < 4,
                onDismiss = { inspectedApp = null },
                onLaunch = { repository.launchApp(app.packageName) },
                onToggleDock = {
                    val updated = if (isDocked) {
                        dockedPackages.filterNot { it == app.packageName }
                    } else if (dockedPackages.size < 4) {
                        dockedPackages + app.packageName
                    } else {
                        dockedPackages
                    }
                    dockedPackages = updated
                    repository.saveDockedPackages(updated)
                },
                onOpenSystemSettings = { repository.openAppInfo(app.packageName) },
            )
        }
    }
}
