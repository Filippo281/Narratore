package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.NarratorType
import com.example.model.TextEvaluationResult
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedBg
import com.example.ui.theme.GoldStar
import com.example.ui.theme.GoldStarBg
import com.example.ui.theme.StorySerifFontFamily
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenBg

fun NarratorType.icon(): ImageVector = when (this) {
    NarratorType.OMNISCIENT -> Icons.Default.Visibility
    NarratorType.INTERNAL_FIXED -> Icons.Default.Person
    NarratorType.INTERNAL_MULTIPLE -> Icons.Default.Groups
    NarratorType.INTERNAL_VARIABLE -> Icons.Default.SwapHoriz
    NarratorType.EXTERNAL -> Icons.Default.Videocam
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabSectionTopBar(
    title: String,
    subtitle: String? = null,
    xp: Int,
    onBack: () -> Unit
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        },
        navigationIcon = {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("top_bar_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Torna indietro"
                )
            }
        },
        actions = {
            Surface(
                color = GoldStarBg,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, GoldStar.copy(alpha = 0.5f)),
                modifier = Modifier.padding(end = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFB45309),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$xp XP",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF78350F),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

@Composable
fun NarratorPillTag(
    type: NarratorType,
    modifier: Modifier = Modifier
) {
    Surface(
        color = type.containerColor,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, type.accentColor.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Icon(
                imageVector = type.icon(),
                contentDescription = null,
                tint = type.accentColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = type.shortTitle,
                style = MaterialTheme.typography.labelMedium,
                color = type.accentColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Custom visual camera-metaphor diagram illustrating how each narrator observes the characters.
 */
@Composable
fun NarratorCameraDiagram(
    type: NarratorType,
    modifier: Modifier = Modifier
) {
    val accent = type.accentColor
    val bg = type.containerColor
    val neutral = Color(0xFF64748B)
    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)

    Surface(
        color = bg.copy(alpha = 0.7f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = type.icon(),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = type.cameraTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = type.degreeBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                val w = size.width
                val h = size.height
                val charY = h * 0.74f
                val headR = h * 0.11f

                fun drawPerson(cx: Float, color: Color, hasThought: Boolean) {
                    drawCircle(color = color, radius = headR, center = Offset(cx, charY - headR * 1.4f))
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(cx - headR * 1.25f, charY - headR * 0.2f),
                        size = Size(headR * 2.5f, headR * 2.1f),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                    if (hasThought) {
                        val bx = cx + headR * 1.4f
                        val by = charY - headR * 2.7f
                        drawCircle(color = Color.White, radius = headR * 0.85f, center = Offset(bx, by))
                        drawCircle(
                            color = color,
                            radius = headR * 0.85f,
                            center = Offset(bx, by),
                            style = Stroke(width = 3f)
                        )
                        drawCircle(color = color, radius = 3.5f, center = Offset(cx + headR * 0.7f, charY - headR * 2.0f))
                    }
                }

                fun drawCamera(cx: Float, cy: Float, color: Color) {
                    val cw = 36f
                    val ch = 22f
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(cx - cw / 2f, cy - ch / 2f),
                        size = Size(cw, ch),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawCircle(color = Color.White, radius = 6f, center = Offset(cx, cy))
                    drawCircle(color = color, radius = 3f, center = Offset(cx, cy))
                }

                when (type) {
                    NarratorType.OMNISCIENT -> {
                        val camPos = Offset(w * 0.5f, h * 0.18f)
                        val xs = listOf(w * 0.22f, w * 0.5f, w * 0.78f)
                        xs.forEach { px ->
                            drawLine(
                                color = accent.copy(alpha = 0.5f),
                                start = Offset(camPos.x, camPos.y + 12f),
                                end = Offset(px, charY - headR * 2.5f),
                                strokeWidth = 3f,
                                pathEffect = dashEffect
                            )
                            drawPerson(px, accent, hasThought = true)
                        }
                        // Overhead eye/camera halo
                        drawCircle(
                            color = accent.copy(alpha = 0.18f),
                            radius = 28f,
                            center = camPos
                        )
                        drawCamera(camPos.x, camPos.y, accent)
                    }

                    NarratorType.INTERNAL_FIXED -> {
                        val p1 = w * 0.26f
                        val p2 = w * 0.58f
                        val p3 = w * 0.80f
                        drawCamera(p1, h * 0.2f, accent)
                        drawLine(
                            color = accent,
                            start = Offset(p1, h * 0.31f),
                            end = Offset(p1, charY - headR * 2.6f),
                            strokeWidth = 4f
                        )
                        drawPerson(p1, accent, hasThought = true)
                        drawPerson(p2, neutral.copy(alpha = 0.45f), hasThought = false)
                        drawPerson(p3, neutral.copy(alpha = 0.45f), hasThought = false)
                    }

                    NarratorType.INTERNAL_MULTIPLE -> {
                        val xs = listOf(w * 0.24f, w * 0.76f)
                        xs.forEachIndexed { idx, px ->
                            val c = if (idx == 0) accent else Color(0xFF1D3566)
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.65f),
                                topLeft = Offset(px - w * 0.19f, 6f),
                                size = Size(w * 0.38f, h - 12f),
                                cornerRadius = CornerRadius(14f, 14f)
                            )
                            drawRoundRect(
                                color = c.copy(alpha = 0.45f),
                                topLeft = Offset(px - w * 0.19f, 6f),
                                size = Size(w * 0.38f, h - 12f),
                                cornerRadius = CornerRadius(14f, 14f),
                                style = Stroke(width = 2.5f)
                            )
                            drawCamera(px, h * 0.22f, c)
                            drawPerson(px, c, hasThought = true)
                        }
                    }

                    NarratorType.INTERNAL_VARIABLE -> {
                        val xs = listOf(w * 0.20f, w * 0.50f, w * 0.80f)
                        // Moving camera rail at top
                        drawLine(
                            color = accent,
                            start = Offset(xs.first(), h * 0.2f),
                            end = Offset(xs.last(), h * 0.2f),
                            strokeWidth = 3.5f,
                            pathEffect = dashEffect,
                            cap = StrokeCap.Round
                        )
                        xs.forEachIndexed { i, px ->
                            val alpha = if (i == 1) 1f else 0.55f
                            drawCamera(px, h * 0.2f, accent.copy(alpha = alpha))
                            drawLine(
                                color = accent.copy(alpha = alpha * 0.6f),
                                start = Offset(px, h * 0.31f),
                                end = Offset(px, charY - headR * 2.5f),
                                strokeWidth = 3f
                            )
                            drawPerson(px, accent.copy(alpha = alpha), hasThought = true)
                        }
                    }

                    NarratorType.EXTERNAL -> {
                        val camX = w * 0.16f
                        val camY = h * 0.5f
                        drawCamera(camX, camY, accent)
                        // Tripod legs
                        drawLine(accent, Offset(camX, camY + 12f), Offset(camX - 14f, h * 0.88f), strokeWidth = 3f)
                        drawLine(accent, Offset(camX, camY + 12f), Offset(camX + 14f, h * 0.88f), strokeWidth = 3f)
                        // Camera cone framing people from outside
                        drawLine(accent.copy(alpha = 0.4f), Offset(camX + 18f, camY), Offset(w * 0.42f, h * 0.15f), strokeWidth = 2.5f, pathEffect = dashEffect)
                        drawLine(accent.copy(alpha = 0.4f), Offset(camX + 18f, camY), Offset(w * 0.42f, h * 0.9f), strokeWidth = 2.5f, pathEffect = dashEffect)
                        drawRoundRect(
                            color = accent.copy(alpha = 0.4f),
                            topLeft = Offset(w * 0.42f, h * 0.15f),
                            size = Size(w * 0.50f, h * 0.75f),
                            cornerRadius = CornerRadius(12f, 12f),
                            style = Stroke(width = 3f, pathEffect = dashEffect)
                        )
                        drawPerson(w * 0.57f, accent, hasThought = false)
                        drawPerson(w * 0.77f, accent, hasThought = false)
                    }
                }
            }

            Text(
                text = type.cameraDescription,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun StoryPassageCard(
    text: String,
    title: String? = null,
    highlightClues: List<String> = emptyList(),
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    val annotated = buildAnnotatedString {
        append(text)
        if (highlightClues.isNotEmpty()) {
            val lowerText = text.lowercase()
            highlightClues.forEach { clue ->
                val clean = clue.trim()
                if (clean.isNotEmpty()) {
                    val idx = lowerText.indexOf(clean.lowercase())
                    if (idx >= 0) {
                        addStyle(
                            style = SpanStyle(
                                background = Color(0xFFFDE047),
                                color = Color(0xFF1A1D24),
                                fontWeight = FontWeight.Bold
                            ),
                            start = idx,
                            end = (idx + clean.length).coerceAtMost(text.length)
                        )
                    }
                }
            }
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            if (!title.isNullOrBlank()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            Text(
                text = annotated,
                fontFamily = StorySerifFontFamily,
                fontSize = 16.5.sp,
                lineHeight = 26.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun EvaluationResultCard(
    result: TextEvaluationResult,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = result.overallBadge,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = result.sourceLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = result.encouragingSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            result.criteria.forEach { item ->
                val (bg, fg, icon) = when {
                    item.status.equals("Ottimo", ignoreCase = true) ->
                        Triple(SuccessGreenBg, SuccessGreen, Icons.Default.CheckCircle)
                    item.status.equals("Da migliorare", ignoreCase = true) ->
                        Triple(ErrorRedBg, ErrorRed, Icons.Default.ErrorOutline)
                    else ->
                        Triple(GoldStarBg, Color(0xFFB45309), Icons.Default.Lightbulb)
                }
                Surface(
                    color = bg.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = fg,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = item.criterion,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = item.status,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fg,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.comment,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (result.suggestions.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Consigli per migliorare (senza riscrivere al posto tuo):",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        result.suggestions.forEach { tip ->
                            Text(
                                text = "• $tip",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
