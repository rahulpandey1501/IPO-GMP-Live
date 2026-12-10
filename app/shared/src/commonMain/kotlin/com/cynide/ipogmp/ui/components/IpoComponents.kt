package com.cynide.ipogmp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingFlat
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cynide.ipogmp.model.ClosedStatusFilter
import com.cynide.ipogmp.model.GmpTrendPoint
import com.cynide.ipogmp.model.IpoCategory
import com.cynide.ipogmp.ui.UpdateDownloadState
import com.cynide.ipogmp.model.IpoFilterState
import com.cynide.ipogmp.model.IpoItem
import com.cynide.ipogmp.model.IpoSortOption
import com.cynide.ipogmp.model.IpoStatus
import com.cynide.ipogmp.model.IpoTab
import com.cynide.ipogmp.platform.decodeImageBitmap
import com.cynide.ipogmp.ui.theme.LocalIpoColors
import kotlin.math.abs
import kotlin.math.roundToInt

fun formatDecimal(value: Double, decimals: Int = 2): String {
    val factor = if (decimals == 1) 10.0 else 100.0
    val rounded = (value * factor).roundToInt()
    val sign = if (rounded < 0) "-" else ""
    val absVal = abs(rounded)
    val whole = absVal / factor.toInt()
    val frac = absVal % factor.toInt()
    return if (frac == 0) "$sign$whole" else "$sign$whole.${frac.toString().padStart(decimals, '0')}"
}

fun formatRupees(value: Double?): String {
    if (value == null) return "--"
    val rounded = value.roundToInt()
    return if (abs(value - rounded) < 0.01) {
        "₹${formatIndianNumber(rounded)}"
    } else {
        "₹${formatDecimal(value, 2)}"
    }
}

fun formatCompactRupees(value: Double?): String {
    if (value == null) return "--"
    val absVal = abs(value)
    return when {
        absVal >= 100_000.0 -> "₹${formatDecimal(value / 100_000.0, 2).trimEnd('0').trimEnd('.')}L"
        absVal >= 1_000.0 -> "₹${formatDecimal(value / 1_000.0, 1)}k"
        else -> formatRupees(value)
    }
}

fun formatSignedRupees(value: Double?): String {
    if (value == null) return "--"
    val prefix = if (value > 0.0) "+" else ""
    return "$prefix${formatRupees(value)}"
}

private fun formatIndianNumber(number: Int): String {
    val neg = if (number < 0) "-" else ""
    val digits = abs(number).toString()
    if (digits.length <= 3) return "$neg$digits"
    val lastThree = digits.takeLast(3)
    val rest = digits.dropLast(3)
    val grouped = rest.reversed().chunked(2).joinToString(",").reversed()
    return "$neg$grouped,$lastThree"
}

fun formatPercent(value: Double?): String {
    if (value == null) return "--"
    val prefix = if (value > 0) "+" else ""
    return "$prefix${formatDecimal(value, 2)}%"
}

@Composable
fun gmpBadgeColors(gmpPercent: Double?): Pair<Color, Color> {
    val semantic = LocalIpoColors.current
    return when {
        gmpPercent == null || gmpPercent == 0.0 -> semantic.neutralContainer to semantic.onNeutralContainer
        gmpPercent > 0.0 -> semantic.gainContainer to semantic.onGainContainer
        else -> semantic.lossContainer to semantic.onLossContainer
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IpoCard(
    item: IpoItem,
    isSelected: Boolean,
    isClosingToday: Boolean,
    customAlertThreshold: Double?,
    trendPoints: List<GmpTrendPoint> = emptyList(),
    logoBytes: ByteArray? = null,
    onClick: () -> Unit,
    onAlertClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalIpoColors.current
    val (gmpBg, gmpFg) = gmpBadgeColors(item.gmpPercent)
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        animationSpec = tween(220),
        label = "cardContainer",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        },
        animationSpec = tween(220),
        label = "cardBorder",
    )

    val cardShape = RoundedCornerShape(20.dp)
    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
            .clip(cardShape)
            .clickable(onClick = onClick),
        shape = cardShape,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 2.dp else 0.5.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header: Logo + Name + Tags + Alert action (44dp optical parity)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IpoLogoAvatar(
                    name = item.name,
                    logoBytes = logoBytes,
                    size = 44.dp,
                    cornerRadius = 12.dp,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (isClosingToday) {
                            ClosingTodayPill()
                        } else {
                            StatusPill(status = item.status)
                        }
                        MetaTag(
                            text = if (item.category == IpoCategory.MAINBOARD) {
                                item.category.label
                            } else {
                                item.exchangeBadge
                            },
                        )
                        if (item.fireRating > 0) {
                            FireRatingTag(rating = item.fireRating, accent = semantic.fireAccent)
                        }
                    }
                }
                if (item.status.isActiveForAlerts) {
                    AlertTriggerChip(
                        customAlertThreshold = customAlertThreshold,
                        onClick = onAlertClick,
                    )
                }
            }

            // Modern GMP Hero Block with Area Sparkline
            GmpShowcaseBlock(
                item = item,
                trendPoints = trendPoints,
                containerColor = gmpBg,
                contentColor = gmpFg,
            )

            // Actual listing summary if already listed
            item.listingSummary?.takeIf { it.isNotBlank() }?.let { summary ->
                val isGain = item.status == IpoStatus.LISTED_GAIN
                val bg = if (isGain) semantic.gainContainer else semantic.lossContainer
                val fg = if (isGain) semantic.onGainContainer else semantic.onLossContainer
                Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = "Listed: $summary",
                        style = MaterialTheme.typography.labelSmall,
                        color = fg,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            // Clean Tonal Metrics Strip
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    MetricColumn(label = "Min Invest", value = formatCompactRupees(item.minInvestment))
                    MetricColumn(label = "Sub", value = item.subscription)
                    MetricColumn(label = "Size", value = item.ipoSize, alignEnd = true)
                }
            }

            // Footer: Dates & Last updated
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val datesText = buildString {
                    if (item.openDate.isNotBlank() || item.closeDate.isNotBlank()) {
                        append("${item.openDate.ifBlank { "TBA" }} – ${item.closeDate.ifBlank { "TBA" }}")
                    } else {
                        append("Dates TBA")
                    }
                    if (item.listingDate.isNotBlank()) {
                        append(" · List ${item.listingDate}")
                    }
                }
                Text(
                    text = datesText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (item.updatedOn.isNotBlank()) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = item.updatedOn,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun FireRatingTag(rating: Int, accent: Color) {
    Surface(
        color = accent.copy(alpha = 0.14f),
        shape = RoundedCornerShape(6.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.LocalFireDepartment,
                contentDescription = "Rating $rating",
                tint = accent,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = "$rating/5",
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun GmpShowcaseBlock(
    item: IpoItem,
    trendPoints: List<GmpTrendPoint>,
    containerColor: Color,
    contentColor: Color,
) {
    val gmpPercent = item.gmpPercent
    val trendIcon = when {
        gmpPercent == null || gmpPercent == 0.0 -> Icons.AutoMirrored.Filled.TrendingFlat
        gmpPercent > 0.0 -> Icons.AutoMirrored.Filled.TrendingUp
        else -> Icons.AutoMirrored.Filled.TrendingDown
    }
    val subLine = buildString {
        append("Issue ${formatRupees(item.price)}")
        item.estListingPrice?.let { append(" · Est. ${formatRupees(it)}") }
    }

    Surface(
        color = containerColor.copy(alpha = 0.78f),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = trendIcon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "GMP",
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Medium,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = formatPercent(gmpPercent),
                        style = MaterialTheme.typography.headlineSmall,
                        color = contentColor,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                    item.gmpAmount?.let { amount ->
                        Surface(
                            color = contentColor.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = formatSignedRupees(amount),
                                style = MaterialTheme.typography.labelMedium,
                                color = contentColor,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(
                    text = subLine,
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.80f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(10.dp))
            GmpAreaSparkline(
                points = trendPoints,
                lineColor = contentColor,
                modifier = Modifier
                    .width(116.dp)
                    .height(56.dp),
            )
        }
    }
}

@Composable
private fun GmpAreaSparkline(
    points: List<GmpTrendPoint>,
    lineColor: Color,
    modifier: Modifier = Modifier,
) {
    val hasTrend = points.size >= 2
    val morphProgress by animateFloatAsState(
        targetValue = if (hasTrend) 1f else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "sparklineMorph",
    )

    Canvas(modifier = modifier) {
        val padX = 4.dp.toPx()
        val padTop = 6.dp.toPx()
        val padBottom = 5.dp.toPx()
        val w = (size.width - padX * 2).coerceAtLeast(1f)
        val h = (size.height - padTop - padBottom).coerceAtLeast(1f)
        val baselineY = padTop + h * 0.55f

        val coords = if (hasTrend) {
            val minVal = points.minOf { it.gmpAmount }
            val maxVal = points.maxOf { it.gmpAmount }
            val span = (maxVal - minVal).takeIf { it > 0.001 } ?: 1.0
            points.mapIndexed { idx, pt ->
                val x = padX + (idx.toFloat() / (points.size - 1).coerceAtLeast(1)) * w
                val normY = if (maxVal - minVal <= 0.001) 0.5f else ((pt.gmpAmount - minVal) / span).toFloat().coerceIn(0f, 1f)
                val targetY = padTop + h * (1f - normY)
                val y = baselineY + (targetY - baselineY) * morphProgress
                Offset(x, y)
            }
        } else {
            listOf(
                Offset(padX, baselineY),
                Offset(padX + w, baselineY),
            )
        }

        val linePath = Path().apply {
            moveTo(coords.first().x, coords.first().y)
            for (i in 0 until coords.lastIndex) {
                val p0 = coords[i]
                val p1 = coords[i + 1]
                val midX = (p0.x + p1.x) / 2f
                cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
            }
        }

        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(coords.last().x, size.height)
            lineTo(coords.first().x, size.height)
            close()
        }

        val topAlpha = if (hasTrend) 0.10f + 0.22f * morphProgress else 0.10f
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    lineColor.copy(alpha = topAlpha),
                    lineColor.copy(alpha = 0.01f),
                ),
                startY = padTop,
                endY = size.height,
            ),
        )

        drawPath(
            path = linePath,
            color = lineColor.copy(alpha = if (hasTrend) 0.45f + 0.55f * morphProgress else 0.35f),
            style = Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )

        val end = coords.last()
        val dotAlpha = if (hasTrend) 0.4f + 0.6f * morphProgress else 0.35f
        drawCircle(
            color = lineColor.copy(alpha = 0.24f * dotAlpha),
            radius = 5.dp.toPx(),
            center = end,
        )
        drawCircle(
            color = lineColor.copy(alpha = dotAlpha),
            radius = 2.8.dp.toPx(),
            center = end,
        )
    }
}

@Composable
private fun GmpRangeBar(
    item: IpoItem,
    contentColor: Color,
) {
    val low = item.gmpLow
    val high = item.gmpHigh
    val current = item.gmpAmount
    if (low != null && high != null && current != null && high > low) {
        val targetFraction = ((current - low) / (high - low)).toFloat().coerceIn(0f, 1f)
        val animatedFraction by animateFloatAsState(
            targetValue = targetFraction.coerceAtLeast(0.06f),
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            ),
            label = "gmpRangeFraction",
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(contentColor.copy(alpha = 0.18f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFraction)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(contentColor.copy(alpha = 0.85f)),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Low ${formatRupees(low)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.78f),
                )
                Text(
                    text = "High ${formatRupees(high)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.78f),
                )
            }
        }
    }
}

@Composable
private fun AlertTriggerChip(
    customAlertThreshold: Double?,
    onClick: () -> Unit,
) {
    val bg by animateColorAsState(
        targetValue = if (customAlertThreshold != null) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = tween(200),
        label = "alertChipBg",
    )
    Surface(
        color = bg,
        shape = CircleShape,
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = if (customAlertThreshold != null) {
                    Icons.Filled.NotificationsActive
                } else {
                    Icons.Outlined.NotificationsNone
                },
                contentDescription = "Set IPO GMP alert",
                tint = if (customAlertThreshold != null) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(16.dp),
            )
            if (customAlertThreshold != null) {
                Text(
                    text = "≥${customAlertThreshold.roundToInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
fun ClosingTodayPill() {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(6.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = "Closing Today",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun MetricColumn(
    label: String,
    value: String,
    alignEnd: Boolean = false,
) {
    Column(horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

@Composable
fun StatusPill(status: IpoStatus) {
    val semantic = LocalIpoColors.current
    val (bg, fg) = when (status) {
        IpoStatus.OPEN -> semantic.gainContainer to semantic.onGainContainer
        IpoStatus.UPCOMING -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        IpoStatus.CLOSED -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        IpoStatus.LISTED_GAIN -> semantic.gainContainer to semantic.onGainContainer
        IpoStatus.LISTED_LOSS -> semantic.lossContainer to semantic.onLossContainer
    }
    Surface(color = bg, shape = RoundedCornerShape(6.dp)) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

@Composable
fun MetaTag(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(6.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

@Composable
private fun IpoLogoAvatar(
    name: String,
    logoBytes: ByteArray?,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    cornerRadius: Dp = 14.dp,
) {
    val bitmap = remember(logoBytes) { logoBytes?.let(::decodeImageBitmap) }
    val initials = remember(name) {
        name.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(2)
            .map { it.first().uppercaseChar() }
            .joinToString("")
            .ifBlank { "IP" }
    }

    Surface(
        color = if (bitmap != null) Color.White else MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(cornerRadius),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = modifier.size(size),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize(),
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = "$name logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (size <= 44.dp) 4.dp else 6.dp),
                )
            } else {
                Text(
                    text = initials,
                    style = if (size <= 44.dp) {
                        MaterialTheme.typography.titleSmall
                    } else {
                        MaterialTheme.typography.titleMedium
                    },
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun IpoDetailPane(
    item: IpoItem?,
    isClosingToday: Boolean,
    showBackButton: Boolean,
    customAlertThreshold: Double?,
    globalAlertThreshold: Double,
    globalAlertEnabled: Boolean,
    gmpTrend: List<GmpTrendPoint>,
    isTrendLoading: Boolean,
    logoBytes: ByteArray? = null,
    onBack: () -> Unit,
    onEditAlert: (IpoItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (item == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceContainerLow),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp),
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    shape = CircleShape,
                    modifier = Modifier.size(64.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Select an IPO to inspect",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Explore live GMP range, lot profit estimate, schedule, and alert targets.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        return
    }

    val semantic = LocalIpoColors.current
    val (_, gmpFg) = gmpBadgeColors(item.gmpPercent)
    val scrollState = rememberScrollState()
    val gmpPercent = item.gmpPercent
    val trendIcon = when {
        gmpPercent == null || gmpPercent == 0.0 -> Icons.AutoMirrored.Filled.TrendingFlat
        gmpPercent > 0.0 -> Icons.AutoMirrored.Filled.TrendingUp
        else -> Icons.AutoMirrored.Filled.TrendingDown
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        TopAppBar(
            title = {
                Text(
                    text = item.name,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.SemiBold,
                )
            },
            navigationIcon = {
                if (showBackButton) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                }
            },
            actions = {
                if (item.status.isActiveForAlerts) {
                    IconButton(onClick = { onEditAlert(item) }) {
                        Icon(
                            imageVector = if (customAlertThreshold != null) {
                                Icons.Filled.NotificationsActive
                            } else {
                                Icons.Outlined.NotificationsNone
                            },
                            contentDescription = "Configure alert",
                            tint = if (customAlertThreshold != null) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Minimalistic Hero Card (matched 20dp shape & 16dp padding to sibling cards)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IpoLogoAvatar(
                            name = item.name,
                            logoBytes = logoBytes,
                            size = 44.dp,
                            cornerRadius = 12.dp,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                if (isClosingToday) {
                                    ClosingTodayPill()
                                } else {
                                    StatusPill(item.status)
                                }
                                MetaTag(item.exchangeBadge)
                                if (item.fireRating > 0) {
                                    FireRatingTag(rating = item.fireRating, accent = semantic.fireAccent)
                                }
                                if (item.hasAnchor) MetaTag("Anchor ✓")
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = trendIcon,
                                    contentDescription = null,
                                    tint = gmpFg,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = "Grey Market Premium",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = formatSignedRupees(item.gmpAmount),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = gmpFg,
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Surface(
                                color = gmpFg.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text(
                                    text = formatPercent(gmpPercent),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = gmpFg,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            if (item.updatedOn.isNotBlank()) {
                                Text(
                                    text = item.updatedOn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    GmpRangeBar(item = item, contentColor = gmpFg)

                    // Compact tonal spotlight strip: Est. Listing | Est. 1-Lot Profit
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = "Est. Listing",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = formatRupees(item.estListingPrice),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            HorizontalDivider(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(28.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = "Est. 1-Lot Profit",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = formatSignedRupees(item.estimatedLotProfit),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = gmpFg,
                                )
                            }
                        }
                    }
                }
            }

            // GMP Trend Line Chart (live InvestorGain history)
            if (isTrendLoading || gmpTrend.size >= 2) {
                GmpTrendChartCard(
                    points = gmpTrend,
                    isLoading = isTrendLoading,
                    accentColor = gmpFg,
                )
            }

            // Expressive 2x2 Bento Valuation Grid
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Key Metrics",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ExpressiveMetricTile(
                        icon = Icons.Filled.CurrencyRupee,
                        label = "Issue Price",
                        value = formatRupees(item.price),
                        subValue = item.lotSize?.let { "$it shares / lot" } ?: "Lot TBA",
                        modifier = Modifier.weight(1f),
                    )
                    ExpressiveMetricTile(
                        icon = Icons.Filled.AccountBalanceWallet,
                        label = "Min Investment",
                        value = formatRupees(item.minInvestment),
                        subValue = "1 Retail Lot",
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ExpressiveMetricTile(
                        icon = Icons.Filled.Groups,
                        label = "Subscription",
                        value = item.subscription,
                        subValue = "Demand",
                        modifier = Modifier.weight(1f),
                    )
                    ExpressiveMetricTile(
                        icon = Icons.Filled.Assessment,
                        label = "Issue Size",
                        value = item.ipoSize,
                        subValue = "P/E: ${item.peRatio}",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Expressive IPO Timeline Stepper
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
                shape = RoundedCornerShape(20.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "IPO Schedule",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    val milestones = listOf(
                        TimelineStep("Offer Opens", item.openDate.ifBlank { "TBA" }, item.status != IpoStatus.UPCOMING),
                        TimelineStep("Offer Closes", item.closeDate.ifBlank { "TBA" }, item.status == IpoStatus.CLOSED || item.status.isListed),
                        TimelineStep("Allotment (BoA)", item.boaDate.ifBlank { "TBA" }, item.status.isListed),
                        TimelineStep("Listing Date", item.listingDate.ifBlank { "TBA" }, item.status.isListed),
                    )
                    Column {
                        milestones.forEachIndexed { index, step ->
                            TimelineStepRow(
                                step = step,
                                isLast = index == milestones.lastIndex,
                            )
                        }
                    }

                    item.listingSummary?.takeIf { it.isNotBlank() }?.let { summary ->
                        val isGain = item.status == IpoStatus.LISTED_GAIN
                        val fg = if (isGain) semantic.onGainContainer else semantic.onLossContainer
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Actual Listing",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = summary,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = fg,
                                )
                            }
                        }
                    }
                }
            }

            // Expressive Alert Card (only for Open & Upcoming IPOs)
            if (item.status.isActiveForAlerts) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = CircleShape,
                                modifier = Modifier.size(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.NotificationsActive,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "GMP Price Alert",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                val statusText = when {
                                    customAlertThreshold != null ->
                                        "Custom target active at ≥ ${customAlertThreshold.roundToInt()}%"
                                    globalAlertEnabled ->
                                        "Covered by global target (≥ ${globalAlertThreshold.roundToInt()}%)"
                                    else -> "Tap to set a custom GMP % alert"
                                }
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        FilledTonalButton(onClick = { onEditAlert(item) }) {
                            Text(if (customAlertThreshold != null) "Edit" else "Set")
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun GmpTrendChartCard(
    points: List<GmpTrendPoint>,
    isLoading: Boolean,
    accentColor: Color,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "GMP Trend",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (points.size >= 2) {
                        Text(
                            text = "${points.size} sessions · ${points.first().dateLabel} – ${points.last().dateLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (points.size >= 2) {
                    val delta = points.last().gmpAmount - points.first().gmpAmount
                    val deltaPrefix = if (delta > 0.0) "+" else ""
                    Surface(
                        color = accentColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = "$deltaPrefix${formatRupees(delta)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            if (isLoading && points.isEmpty()) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape),
                )
            } else if (points.size >= 2) {
                val minVal = points.minOf { it.gmpAmount }
                val maxVal = points.maxOf { it.gmpAmount }
                val span = (maxVal - minVal).takeIf { it > 0.001 } ?: 1.0
                val gridLineColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                val dotBg = MaterialTheme.colorScheme.surfaceContainerLow

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(144.dp),
                ) {
                    val padH = 10.dp.toPx()
                    val padTop = 12.dp.toPx()
                    val padBottom = 12.dp.toPx()
                    val chartW = (size.width - padH * 2).coerceAtLeast(1f)
                    val chartH = (size.height - padTop - padBottom).coerceAtLeast(1f)

                    // Subtle horizontal guide lines
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                    listOf(0f, 0.5f, 1f).forEach { frac ->
                        val y = padTop + chartH * frac
                        drawLine(
                            color = gridLineColor,
                            start = Offset(padH, y),
                            end = Offset(size.width - padH, y),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = dashEffect,
                        )
                    }

                    val coords = points.mapIndexed { idx, pt ->
                        val x = padH + (idx.toFloat() / (points.size - 1).coerceAtLeast(1)) * chartW
                        val normY = ((pt.gmpAmount - minVal) / span).toFloat().coerceIn(0f, 1f)
                        val y = padTop + chartH * (1f - normY)
                        Offset(x, y)
                    }

                    val linePath = Path().apply {
                        moveTo(coords.first().x, coords.first().y)
                        for (i in 0 until coords.lastIndex) {
                            val p0 = coords[i]
                            val p1 = coords[i + 1]
                            val midX = (p0.x + p1.x) / 2f
                            cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                        }
                    }

                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(coords.last().x, padTop + chartH)
                        lineTo(coords.first().x, padTop + chartH)
                        close()
                    }

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.28f),
                                accentColor.copy(alpha = 0.0f),
                            ),
                            startY = padTop,
                            endY = padTop + chartH,
                        ),
                    )

                    drawPath(
                        path = linePath,
                        color = accentColor,
                        style = Stroke(
                            width = 2.75.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )

                    coords.forEachIndexed { idx, pt ->
                        val isEnd = idx == coords.lastIndex
                        drawCircle(
                            color = dotBg,
                            radius = if (isEnd) 5.5.dp.toPx() else 4.dp.toPx(),
                            center = pt,
                        )
                        drawCircle(
                            color = accentColor,
                            radius = if (isEnd) 3.8.dp.toPx() else 2.5.dp.toPx(),
                            center = pt,
                        )
                    }
                }

                // Min / Mid / Latest summary row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = "Low",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = formatRupees(minVal),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "High",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = formatRupees(maxVal),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Latest (${points.last().dateLabel})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = formatRupees(points.last().gmpAmount),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpressiveMetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    subValue: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subValue,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private data class TimelineStep(
    val title: String,
    val date: String,
    val completed: Boolean,
)

@Composable
private fun TimelineStepRow(
    step: TimelineStep,
    isLast: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(24.dp),
        ) {
            if (step.completed) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            } else {
                Box(
                    modifier = Modifier
                        .padding(top = 3.dp)
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.outlineVariant),
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(24.dp)
                        .background(
                            if (step.completed) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            },
                        ),
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = if (isLast) 0.dp else 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = step.title,
                style = MaterialTheme.typography.bodyMedium,
                color = if (step.completed) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                fontWeight = if (step.completed) FontWeight.Medium else FontWeight.Normal,
            )
            Text(
                text = step.date,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterBottomSheet(
    tab: IpoTab,
    filter: IpoFilterState,
    sortOption: IpoSortOption,
    sortAscending: Boolean,
    matchingCount: Int,
    globalThresholdPercent: Double,
    onSelectSort: (IpoSortOption) -> Unit,
    onToggleSortDirection: () -> Unit,
    onToggleClosedStatus: (ClosedStatusFilter) -> Unit,
    onToggleAboveThreshold: (Boolean) -> Unit,
    onOnlyPositiveGmpChange: (Boolean) -> Unit,
    onMinGmpChange: (Double?) -> Unit,
    onMinFireRatingChange: (Int) -> Unit,
    onOnlyWithAlertChange: (Boolean) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (filter.activeFilterCount > 0) {
                    TextButton(onClick = onClearAll) {
                        Text("Reset (${filter.activeFilterCount})")
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Sort By", style = MaterialTheme.typography.labelLarge)
                    TextButton(onClick = onToggleSortDirection) {
                        Text(if (sortAscending) "Ascending ↑" else "Descending ↓")
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    IpoSortOption.entries.forEach { option ->
                        val selected = sortOption == option
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectSort(option) },
                            label = { Text(option.label) },
                            leadingIcon = if (selected) {
                                { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            if (tab == IpoTab.CLOSED) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Closed Status (Multi-select)", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ClosedStatusFilter.entries.forEach { status ->
                            val selected = status in filter.selectedClosedStatuses
                            FilterChip(
                                selected = selected,
                                onClick = { onToggleClosedStatus(status) },
                                label = { Text(status.label) },
                                leadingIcon = if (selected) {
                                    { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null,
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Quick Signals (Multi-select)", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterChip(
                        selected = filter.onlyAboveThreshold,
                        onClick = { onToggleAboveThreshold(!filter.onlyAboveThreshold) },
                        label = { Text("Above Threshold (≥${globalThresholdPercent.roundToInt()}%)") },
                        leadingIcon = if (filter.onlyAboveThreshold) {
                            { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                    )
                    FilterChip(
                        selected = filter.onlyPositiveGmp,
                        onClick = { onOnlyPositiveGmpChange(!filter.onlyPositiveGmp) },
                        label = { Text("Positive GMP") },
                        leadingIcon = if (filter.onlyPositiveGmp) {
                            { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                    )
                    if (tab != IpoTab.CLOSED) {
                        FilterChip(
                            selected = filter.onlyWithAlert,
                            onClick = { onOnlyWithAlertChange(!filter.onlyWithAlert) },
                            label = { Text("Custom Alerted") },
                            leadingIcon = if (filter.onlyWithAlert) {
                                { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Minimum GMP %", style = MaterialTheme.typography.labelLarge)
                val presets = listOf<Double?>(null, 10.0, 20.0, 30.0, 50.0)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    presets.forEach { preset ->
                        val selected = filter.minGmpPercent == preset
                        FilterChip(
                            selected = selected,
                            onClick = { onMinGmpChange(preset) },
                            label = { Text(if (preset == null) "Any" else "≥ ${preset.roundToInt()}%") },
                        )
                    }
                }
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Show $matchingCount ${if (matchingCount == 1) "IPO" else "IPOs"}")
            }
        }
    }
}

@Composable
fun PerIpoAlertDialog(
    item: IpoItem,
    currentThreshold: Double?,
    defaultThreshold: Double,
    onSave: (Double?) -> Unit,
    onDismiss: () -> Unit,
) {
    var sliderValue by rememberSaveable(item.id) {
        mutableFloatStateOf((currentThreshold ?: defaultThreshold).toFloat().coerceIn(5f, 100f))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.NotificationsActive, contentDescription = null) },
        title = { Text("GMP Alert") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Notify me when GMP crosses ${sliderValue.roundToInt()}% (Current: ${formatPercent(item.gmpPercent)}).",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Slider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    valueRange = 5f..100f,
                    steps = 18,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(10, 20, 30, 50).forEach { preset ->
                        AssistChip(
                            onClick = { sliderValue = preset.toFloat() },
                            label = { Text("$preset%", maxLines = 1, softWrap = false) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(sliderValue.roundToInt().toDouble()) }) {
                Text("Save Alert")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (currentThreshold != null) {
                    TextButton(onClick = { onSave(null) }) {
                        Text("Remove")
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        },
    )
}

@Composable
fun UpdateTopBarAction(
    state: UpdateDownloadState,
    onInstall: () -> Unit,
    onTapStatus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = state !is UpdateDownloadState.Idle,
        enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.85f, animationSpec = tween(180)),
        exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.85f, animationSpec = tween(140)),
        modifier = modifier.padding(end = 4.dp),
    ) {
        when (state) {
            is UpdateDownloadState.Downloading -> {
                Surface(
                    onClick = onTapStatus,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        val progress = state.progress
                        val ringColor = MaterialTheme.colorScheme.primary
                        val trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.22f)
                        if (progress != null) {
                            val animated by animateFloatAsState(
                                targetValue = progress.coerceIn(0f, 1f),
                                animationSpec = tween(140),
                                label = "topBarUpdateProgress",
                            )
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokePx = 2.8.dp.toPx()
                                val inset = strokePx / 2f
                                val arcSize = androidx.compose.ui.geometry.Size(
                                    size.width - strokePx,
                                    size.height - strokePx,
                                )
                                val topLeft = Offset(inset, inset)
                                drawArc(
                                    color = trackColor,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                                )
                                drawArc(
                                    color = ringColor,
                                    startAngle = -90f,
                                    sweepAngle = (360f * animated).coerceAtLeast(10f),
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                                )
                            }
                        } else {
                            CircularProgressIndicator(
                                strokeWidth = 2.8.dp,
                                strokeCap = StrokeCap.Round,
                                color = ringColor,
                                trackColor = trackColor,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.Download,
                            contentDescription = "Update download progress",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }

            is UpdateDownloadState.ReadyToInstall -> {
                Surface(
                    onClick = onInstall,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SystemUpdate,
                            contentDescription = "Install update",
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "Install",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            is UpdateDownloadState.Failed -> {
                Surface(
                    onClick = onTapStatus,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.ErrorOutline,
                            contentDescription = "Update failed, tap for details",
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            UpdateDownloadState.Idle -> Unit
        }
    }
}
