package com.anaekran.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anaekran.app.data.ColorFamily
import com.anaekran.app.data.SortDirection
import com.anaekran.app.data.SortMode

private val SpectrumColors = listOf(
    Color(0xFFDC2626),
    Color(0xFFF97316),
    Color(0xFFEAB308),
    Color(0xFF22C55E),
    Color(0xFF06B6D4),
    Color(0xFF2563EB),
    Color(0xFF9333EA),
    Color(0xFFEC4899),
    Color(0xFF475569),
)

@Composable
fun SearchAndSortBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    sortMode: SortMode,
    sortDirection: SortDirection,
    onSortClick: (SortMode) -> Unit,
    colorFilter: ColorFamily,
    onColorFilterChange: (ColorFamily) -> Unit,
    availableFamilies: Set<ColorFamily>,
    resultCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier,
) {
    val isFiltered = query.isNotBlank() || colorFilter != ColorFamily.ALL

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Anlık arama çubuğu
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0x66020617))
                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                .padding(start = 14.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.72f),
                modifier = Modifier.size(19.dp),
            )

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "Uygulama, kategori veya renk ara...",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Normal,
                    ),
                    cursorBrush = SolidColor(Color.White),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearchSubmit() }),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Aramayı temizle",
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        // Tek tuşla sıralama düğmeleri: Özel / A–Z / Renk
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0x66020617))
                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            SortSegmentButton(
                label = "Özel",
                icon = Icons.Rounded.GridView,
                selected = sortMode == SortMode.CUSTOM,
                onClick = { onSortClick(SortMode.CUSTOM) },
                modifier = Modifier.weight(1f),
            )
            SortSegmentButton(
                label = if (sortMode == SortMode.ALPHA && sortDirection == SortDirection.DESC) "Z–A" else "A–Z",
                icon = Icons.Rounded.SortByAlpha,
                selected = sortMode == SortMode.ALPHA,
                onClick = { onSortClick(SortMode.ALPHA) },
                modifier = Modifier.weight(1f),
            )
            SortSegmentButton(
                label = "Renk",
                icon = Icons.Rounded.Palette,
                selected = sortMode == SortMode.COLOR,
                onClick = { onSortClick(SortMode.COLOR) },
                modifier = Modifier.weight(1f),
            )
        }

        // Renk spektrum çubuğu ve filtre butonları
        AnimatedVisibility(
            visible = sortMode == SortMode.COLOR,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = if (sortDirection == SortDirection.ASC) {
                                    SpectrumColors
                                } else {
                                    SpectrumColors.reversed()
                                }
                            )
                        ),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ColorFamily.entries.forEach { family ->
                        val show = family == ColorFamily.ALL || availableFamilies.contains(family)
                        if (show) {
                            val active = colorFilter == family
                            Row(
                                modifier = Modifier
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(
                                        if (active) Color.White else Color(0x52020617)
                                    )
                                    .then(
                                        if (active) {
                                            Modifier
                                        } else {
                                            Modifier.border(
                                                1.dp,
                                                Color.White.copy(alpha = 0.14f),
                                                RoundedCornerShape(11.dp),
                                            )
                                        }
                                    )
                                    .clickable { onColorFilterChange(family) }
                                    .padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (family == ColorFamily.ALL) {
                                                Brush.sweepGradient(SpectrumColors)
                                            } else {
                                                SolidColor(family.swatchColor)
                                            }
                                        ),
                                )
                                Text(
                                    text = family.label,
                                    color = if (active) Color(0xFF020617) else Color.White.copy(alpha = 0.88f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Yalın durum satırı (kutucuksuz metadata)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val sortLabel = when (sortMode) {
                SortMode.CUSTOM -> "Özel düzen"
                SortMode.ALPHA -> if (sortDirection == SortDirection.ASC) "Alfabetik (A–Z)" else "Alfabetik (Z–A)"
                SortMode.COLOR -> if (sortDirection == SortDirection.ASC) "Baskın renk (Sıcak → Soğuk)" else "Baskın renk (Ters)"
            }
            val countLabel = if (isFiltered) {
                "$resultCount / $totalCount uygulama · $sortLabel"
            } else {
                "$totalCount uygulama · $sortLabel"
            }

            Text(
                text = countLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
                style = TextStyle(
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 12.sp,
                    fontFeatureSettings = "tnum",
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.55f),
                        offset = Offset(0f, 1f),
                        blurRadius = 4f,
                    ),
                ),
            )

            if (isFiltered) {
                Text(
                    text = "Filtreyi sıfırla",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .clickable {
                            onQueryChange("")
                            onColorFilterChange(ColorFamily.ALL)
                        },
                )
            }
        }
    }
}

@Composable
private fun SortSegmentButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) Color.White else Color.Transparent)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) Color(0xFF020617) else Color.White.copy(alpha = 0.84f),
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = label,
            color = if (selected) Color(0xFF020617) else Color.White.copy(alpha = 0.86f),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
    }
}
