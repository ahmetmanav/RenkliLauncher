package com.anaekran.app.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap

enum class SortMode(val key: String) {
    CUSTOM("custom"),
    ALPHA("alpha"),
    COLOR("color");

    companion object {
        fun fromKey(key: String?): SortMode =
            entries.firstOrNull { it.key == key } ?: CUSTOM
    }
}

enum class SortDirection(val key: String) {
    ASC("asc"),
    DESC("desc");

    companion object {
        fun fromKey(key: String?): SortDirection =
            entries.firstOrNull { it.key == key } ?: ASC
    }
}

enum class ColorFamily(
    val key: String,
    val label: String,
    val swatchColor: Color,
    val order: Int,
) {
    ALL("all", "Tümü", Color.Unspecified, -1),
    RED("red", "Kırmızı", Color(0xFFEF4444), 0),
    ORANGE("orange", "Turuncu", Color(0xFFF97316), 1),
    YELLOW("yellow", "Sarı", Color(0xFFEAB308), 2),
    GREEN("green", "Yeşil", Color(0xFF22C55E), 3),
    CYAN("cyan", "Turkuaz", Color(0xFF06B6D4), 4),
    BLUE("blue", "Mavi", Color(0xFF2563EB), 5),
    PURPLE("purple", "Mor", Color(0xFF8B5CF6), 6),
    PINK("pink", "Pembe", Color(0xFFEC4899), 7),
    NEUTRAL("neutral", "Nötr", Color(0xFF475569), 8),
}

enum class WallpaperId(val key: String) {
    ALPINE("alpine"),
    FJORD("fjord"),
    DUNE("dune"),
    OBSIDIAN("obsidian");

    companion object {
        fun fromKey(key: String?): WallpaperId =
            entries.firstOrNull { it.key == key } ?: ALPINE
    }
}

data class HslColor(
    val h: Int, // 0..360
    val s: Int, // 0..100
    val l: Int, // 0..100
) {
    fun formatted(): String = "$h° $s% $l%"
}

data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val categoryLabel: String,
    val icon: ImageBitmap,
    val dominantColorInt: Int,
    val dominantHex: String,
    val hsl: HslColor,
    val colorFamily: ColorFamily,
    val colorSortKey: Double,
    val defaultOrder: Int,
) {
    val dominantColor: Color get() = Color(dominantColorInt)
}
