package com.anaekran.app.data

import android.graphics.Bitmap
import android.graphics.Color
import java.text.Collator
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Uygulama simgelerinden gerçek baskın rengi hesaplar.
 * Beyaz/saydam kenarların rengi bozmasını önlemek için doygunluk ve
 * görünürlük ağırlıklı 36 dilimli Hue (renk tonu) histogramı kullanır.
 */
object ColorAnalyzer {

    val turkishLocale: Locale = Locale("tr", "TR")

    val turkishCollator: Collator = Collator.getInstance(turkishLocale).apply {
        strength = Collator.PRIMARY
    }

    data class DominantColorResult(
        val colorInt: Int,
        val hex: String,
        val hsl: HslColor,
        val family: ColorFamily,
        val sortKey: Double,
    )

    fun extractDominantColor(bitmap: Bitmap): DominantColorResult {
        val sampleSize = 36
        val scaled = Bitmap.createScaledBitmap(bitmap, sampleSize, sampleSize, true)
        val pixels = IntArray(sampleSize * sampleSize)
        scaled.getPixels(pixels, 0, sampleSize, 0, 0, sampleSize, sampleSize)

        val binCount = 36 // Her dilim 10°
        val binWeight = DoubleArray(binCount)
        val binR = DoubleArray(binCount)
        val binG = DoubleArray(binCount)
        val binB = DoubleArray(binCount)

        var totalChromaticWeight = 0.0
        var neutralWeight = 0.0
        var neutralR = 0.0
        var neutralG = 0.0
        var neutralB = 0.0

        for (pixel in pixels) {
            val a = Color.alpha(pixel)
            if (a < 120) continue

            val r = Color.red(pixel)
            val g = Color.green(pixel)
            val b = Color.blue(pixel)
            val hsl = rgbToHsl(r, g, b)

            val alphaWeight = a / 255.0

            // Doygun ve ne çok karanlık ne de tam beyaz olan pikselleri renkli say
            if (hsl.s >= 22 && hsl.l in 12..92) {
                val satWeight = (hsl.s / 100.0) * (hsl.s / 100.0)
                val lumBoost = 1.0 - abs(hsl.l - 52) / 60.0
                val weight = alphaWeight * (0.35 + satWeight * 1.45) * max(0.25, lumBoost)
                val bin = (hsl.h / 10).coerceIn(0, binCount - 1)

                binWeight[bin] += weight
                binR[bin] += r * weight
                binG[bin] += g * weight
                binB[bin] += b * weight
                totalChromaticWeight += weight
            } else {
                // Düz beyaz arka planları çok baskın olmaması için hafifçe bastır
                val whitePenalty = if (hsl.l > 92) 0.25 else 1.0
                val weight = alphaWeight * whitePenalty
                neutralR += r * weight
                neutralG += g * weight
                neutralB += b * weight
                neutralWeight += weight
            }
        }

        if (scaled !== bitmap && !scaled.isRecycled) {
            scaled.recycle()
        }

        val finalColorInt = if (totalChromaticWeight > neutralWeight * 0.14) {
            var bestBin = 0
            var bestScore = -1.0
            for (i in 0 until binCount) {
                // Komşu dilimlerden yumuşak katkı alarak gürültüyü azalt
                val prev = binWeight[(i - 1 + binCount) % binCount]
                val next = binWeight[(i + 1) % binCount]
                val smoothed = binWeight[i] * 0.65 + (prev + next) * 0.175
                if (smoothed > bestScore) {
                    bestScore = smoothed
                    bestBin = i
                }
            }

            val w = binWeight[bestBin]
            if (w > 0.0) {
                Color.rgb(
                    (binR[bestBin] / w).roundToInt().coerceIn(0, 255),
                    (binG[bestBin] / w).roundToInt().coerceIn(0, 255),
                    (binB[bestBin] / w).roundToInt().coerceIn(0, 255),
                )
            } else {
                Color.rgb(71, 85, 105)
            }
        } else if (neutralWeight > 0.0) {
            Color.rgb(
                (neutralR / neutralWeight).roundToInt().coerceIn(0, 255),
                (neutralG / neutralWeight).roundToInt().coerceIn(0, 255),
                (neutralB / neutralWeight).roundToInt().coerceIn(0, 255),
            )
        } else {
            Color.rgb(71, 85, 105)
        }

        val r = Color.red(finalColorInt)
        val g = Color.green(finalColorInt)
        val b = Color.blue(finalColorInt)
        val hsl = rgbToHsl(r, g, b)
        val family = classifyColorFamily(hsl)
        val sortKey = computeSortKey(hsl, family)
        val hex = String.format(Locale.US, "#%02X%02X%02X", r, g, b)

        return DominantColorResult(
            colorInt = finalColorInt,
            hex = hex,
            hsl = hsl,
            family = family,
            sortKey = sortKey,
        )
    }

    fun rgbToHsl(r: Int, g: Int, b: Int): HslColor {
        val rn = r / 255.0
        val gn = g / 255.0
        val bn = b / 255.0
        val maxC = max(rn, max(gn, bn))
        val minC = min(rn, min(gn, bn))
        val delta = maxC - minC
        val l = (maxC + minC) / 2.0

        var h = 0.0
        var s = 0.0

        if (delta != 0.0) {
            s = delta / (1.0 - abs(2.0 * l - 1.0))
            h = when (maxC) {
                rn -> ((gn - bn) / delta + if (gn < bn) 6.0 else 0.0) * 60.0
                gn -> ((bn - rn) / delta + 2.0) * 60.0
                else -> ((rn - gn) / delta + 4.0) * 60.0
            }
        }

        return HslColor(
            h = h.roundToInt().coerceIn(0, 360),
            s = (s * 100.0).roundToInt().coerceIn(0, 100),
            l = (l * 100.0).roundToInt().coerceIn(0, 100),
        )
    }

    fun classifyColorFamily(hsl: HslColor): ColorFamily {
        if (hsl.s < 20 || hsl.l < 12 || hsl.l > 95) {
            return ColorFamily.NEUTRAL
        }
        return when {
            hsl.h >= 344 || hsl.h < 14 -> ColorFamily.RED
            hsl.h in 14..41 -> ColorFamily.ORANGE
            hsl.h in 42..67 -> ColorFamily.YELLOW
            hsl.h in 68..161 -> ColorFamily.GREEN
            hsl.h in 162..195 -> ColorFamily.CYAN
            hsl.h in 196..251 -> ColorFamily.BLUE
            hsl.h in 252..295 -> ColorFamily.PURPLE
            else -> ColorFamily.PINK
        }
    }

    /**
     * Web uygulamasındakiyle birebir aynı sıcak → soğuk spektrum sıralaması:
     * Kırmızı → Turuncu → Sarı → Yeşil → Turkuaz → Mavi → Mor → Pembe → Nötr
     */
    fun computeSortKey(hsl: HslColor, family: ColorFamily): Double {
        val bucket = family.order
        if (family == ColorFamily.NEUTRAL) {
            return bucket * 10000.0 + (100 - hsl.l) * 100.0 + hsl.s
        }
        val normalizedHue = if (family == ColorFamily.RED && hsl.h >= 344) {
            hsl.h - 360
        } else {
            hsl.h
        }
        return bucket * 10000.0 + (normalizedHue + 20) * 10.0 + (100 - hsl.l) * 0.05
    }
}
