package com.example.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.DrawerIconShape
import java.io.File
import kotlin.math.abs

data class PresetBackgroundOption(
    val id: String,
    val title: String,
    val colors: List<Color>,
    val previewColor: Color
)

data class AccentColorOption(
    val hex: String,
    val label: String,
    val color: Color
)

object VaultDrawerPalettes {
    val presetBackgrounds = listOf(
        PresetBackgroundOption(
            id = "amoled",
            title = "AMOLED Puro",
            colors = listOf(Color(0xFF000000), Color(0xFF000000)),
            previewColor = Color(0xFF000000)
        ),
        PresetBackgroundOption(
            id = "midnight_cyan",
            title = "Cian Nocturno",
            colors = listOf(Color(0xFF020B16), Color(0xFF061B2E), Color(0xFF000000)),
            previewColor = Color(0xFF0A2E4D)
        ),
        PresetBackgroundOption(
            id = "violet_aurora",
            title = "Aurora Violeta",
            colors = listOf(Color(0xFF120524), Color(0xFF210B3E), Color(0xFF000000)),
            previewColor = Color(0xFF331161)
        ),
        PresetBackgroundOption(
            id = "emerald_matrix",
            title = "Verde Matrix",
            colors = listOf(Color(0xFF021610), Color(0xFF072B1E), Color(0xFF000000)),
            previewColor = Color(0xFF0B422E)
        ),
        PresetBackgroundOption(
            id = "amber_eclipse",
            title = "Eclipse Ámbar",
            colors = listOf(Color(0xFF1A0D03), Color(0xFF2E1706), Color(0xFF000000)),
            previewColor = Color(0xFF4A2509)
        )
    )

    val accentColors = listOf(
        AccentColorOption("#38BDF8", "Cian", Color(0xFF38BDF8)),
        AccentColorOption("#3B82F6", "Azul", Color(0xFF3B82F6)),
        AccentColorOption("#8B5CF6", "Morado", Color(0xFF8B5CF6)),
        AccentColorOption("#10B981", "Esmeralda", Color(0xFF10B981)),
        AccentColorOption("#F59E0B", "Ámbar", Color(0xFFF59E0B)),
        AccentColorOption("#F43F5E", "Coral", Color(0xFFF43F5E)),
        AccentColorOption("#EC4899", "Fucsia", Color(0xFFEC4899)),
        AccentColorOption("#F8FAFC", "Blanco", Color(0xFFF8FAFC))
    )

    val clockColors = listOf(
        AccentColorOption("#F8FAFC", "Blanco Puro", Color(0xFFF8FAFC)),
        AccentColorOption("#38BDF8", "Cian", Color(0xFF38BDF8)),
        AccentColorOption("#A78BFA", "Lavanda", Color(0xFFA78BFA)),
        AccentColorOption("#34D399", "Menta", Color(0xFF34D399)),
        AccentColorOption("#FBBF24", "Dorado", Color(0xFFFBBF24)),
        AccentColorOption("#FB7185", "Rosa", Color(0xFFFB7185))
    )

    val surfaceTints = listOf(
        AccentColorOption("#0D1017", "Obsidiana", Color(0xFF0D1017)),
        AccentColorOption("#11192B", "Azul Noche", Color(0xFF11192B)),
        AccentColorOption("#191229", "Púrpura", Color(0xFF191229)),
        AccentColorOption("#0D1F1A", "Bosque", Color(0xFF0D1F1A)),
        AccentColorOption("#1C140E", "Bronce", Color(0xFF1C140E))
    )

    private val iconBackdrops = listOf(
        listOf(Color(0xFF2563EB), Color(0xFF06B6D4)),
        listOf(Color(0xFF7C3AED), Color(0xFFEC4899)),
        listOf(Color(0xFF059669), Color(0xFF10B981)),
        listOf(Color(0xFFEA580C), Color(0xFFF59E0B)),
        listOf(Color(0xFFDB2777), Color(0xFF9333EA)),
        listOf(Color(0xFF0284C7), Color(0xFF4F46E5))
    )

    fun iconGradientFor(seed: String): Brush {
        val index = abs(seed.hashCode()) % iconBackdrops.size
        return Brush.linearGradient(iconBackdrops[index])
    }

    fun parseHexColor(hex: String, fallback: Color): Color {
        return runCatching {
            val cleaned = hex.removePrefix("#")
            val parsed = cleaned.toLong(16)
            when (cleaned.length) {
                6 -> Color(0xFF000000 or parsed)
                8 -> Color(parsed)
                else -> fallback
            }
        }.getOrDefault(fallback)
    }

    fun shapeFor(option: DrawerIconShape, iconSize: Dp): Shape {
        return when (option) {
            DrawerIconShape.CIRCLE -> CircleShape
            DrawerIconShape.SQUIRCLE -> RoundedCornerShape((iconSize.value * 0.30f).dp)
            DrawerIconShape.ROUNDED_SQUARE -> RoundedCornerShape((iconSize.value * 0.16f).dp)
        }
    }

    fun innerImageShapeFor(option: DrawerIconShape, iconSize: Dp): Shape {
        return when (option) {
            DrawerIconShape.CIRCLE -> CircleShape
            DrawerIconShape.SQUIRCLE -> RoundedCornerShape((iconSize.value * 0.25f).dp)
            DrawerIconShape.ROUNDED_SQUARE -> RoundedCornerShape((iconSize.value * 0.13f).dp)
        }
    }

    fun loadSampledWallpaper(path: String?): ImageBitmap? {
        if (path.isNullOrBlank()) return null
        val file = File(path)
        if (!file.exists() || file.length() == 0L) return null
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            var sampleSize = 1
            val maxDim = 1600
            while (bounds.outWidth / sampleSize > maxDim || bounds.outHeight / sampleSize > maxDim) {
                sampleSize *= 2
            }
            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            BitmapFactory.decodeFile(file.absolutePath, decodeOptions)?.asImageBitmap()
        }.getOrNull()
    }
}
