package com.anaekran.app.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.anaekran.app.R

data class WallpaperOption(
    val id: WallpaperId,
    val name: String,
    @DrawableRes val drawableRes: Int?,
    val fallbackBrush: Brush,
    val scrimBrush: Brush,
    val previewBrush: Brush,
)

val WALLPAPER_OPTIONS: List<WallpaperOption> = listOf(
    WallpaperOption(
        id = WallpaperId.ALPINE,
        name = "Alpler",
        drawableRes = R.drawable.wallpaper_alpine_dusk,
        fallbackBrush = Brush.verticalGradient(
            listOf(Color(0xFF3B536D), Color(0xFF7D8DA0), Color(0xFFD9C5B2), Color(0xFF23303D))
        ),
        scrimBrush = Brush.verticalGradient(
            0f to Color(0x8C020617),
            0.5f to Color(0x52020617),
            1f to Color(0xAD020617),
        ),
        previewBrush = Brush.linearGradient(
            listOf(Color(0xFF4F6B8A), Color(0xFF99A3AD), Color(0xFF1E293B))
        ),
    ),
    WallpaperOption(
        id = WallpaperId.FJORD,
        name = "Fiyort",
        drawableRes = R.drawable.wallpaper_botanical_mist,
        fallbackBrush = Brush.verticalGradient(
            listOf(Color(0xFF889699), Color(0xFF4D6261), Color(0xFF162626))
        ),
        scrimBrush = Brush.verticalGradient(
            0f to Color(0x94020617),
            0.5f to Color(0x61020617),
            1f to Color(0xB3020617),
        ),
        previewBrush = Brush.linearGradient(
            listOf(Color(0xFF9AA8A9), Color(0xFF3D5252), Color(0xFF0F1F1F))
        ),
    ),
    WallpaperOption(
        id = WallpaperId.DUNE,
        name = "Çöl",
        drawableRes = R.drawable.wallpaper_warm_dune,
        fallbackBrush = Brush.verticalGradient(
            listOf(Color(0xFFCBC7C1), Color(0xFF8E8275), Color(0xFF3C3835))
        ),
        scrimBrush = Brush.verticalGradient(
            0f to Color(0x940C0A09),
            0.5f to Color(0x6B0C0A09),
            1f to Color(0xB80C0A09),
        ),
        previewBrush = Brush.linearGradient(
            listOf(Color(0xFFD6D2CB), Color(0xFF8F8273), Color(0xFF34302D))
        ),
    ),
    WallpaperOption(
        id = WallpaperId.OBSIDIAN,
        name = "Gece",
        drawableRes = null,
        fallbackBrush = Brush.verticalGradient(
            listOf(Color(0xFF27272A), Color(0xFF111318), Color(0xFF07080A))
        ),
        scrimBrush = Brush.verticalGradient(
            listOf(Color(0x26000000), Color(0x26000000))
        ),
        previewBrush = Brush.linearGradient(
            listOf(Color(0xFF27272A), Color(0xFF0F1115), Color(0xFF050507))
        ),
    ),
)
