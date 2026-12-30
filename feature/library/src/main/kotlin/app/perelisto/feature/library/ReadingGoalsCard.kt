package app.perelisto.feature.library

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.perelisto.core.data.library.DayReadingProgress
import app.perelisto.core.data.library.ReadingStats
import app.perelisto.core.designsystem.Perelisto
import app.perelisto.core.designsystem.PerelistoRadius
import app.perelisto.core.designsystem.PerelistoType
import app.perelisto.core.designsystem.SerifDisplay
import app.perelisto.core.designsystem.components.AdaptiveWidth
import app.perelisto.core.designsystem.components.CircleButton
import app.perelisto.core.designsystem.components.PerelistoSheet
import app.perelisto.core.designsystem.components.GroupedCard
import app.perelisto.core.designsystem.components.GroupedRow
import app.perelisto.core.designsystem.components.SheetHeader
import app.perelisto.core.designsystem.components.centeredMaxWidth
import app.perelisto.core.designsystem.components.horizontalSafePadding
import java.time.format.TextStyle
import java.util.Locale

private val GoalPresets = listOf(0, 5, 10, 15, 20, 30, 45, 60, 90)

/**
 * «Цели по чтению» band on «Главная» (`.agents/design/home-library.md`):
 * centered title, open-bottom brand-accent progress arc, 7 weekday indicators, and streak summary.
 */
@Composable
internal fun ReadingGoalsCard(
    stats: ReadingStats,
    onEditGoal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Perelisto.colors
    val animatedFraction by animateFloatAsState(
        targetValue = stats.todayFraction,
        animationSpec = tween(500),
        label = "goalFraction",
    )

    Column(
        modifier
            .fillMaxWidth()
            .horizontalSafePadding()
            .centeredMaxWidth(AdaptiveWidth.Settings)
            .padding(horizontal = 32.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            stringResource(R.string.goals_title),
            style = PerelistoType.title1,
            color = c.label,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            stringResource(R.string.goals_subtitle),
            style = PerelistoType.footnote,
            color = c.secondaryLabel,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(22.dp))

        Box(
            Modifier
                .size(232.dp)
                .clip(CircleShape)
                .clickable(onClick = onEditGoal),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.matchParentSize()) {
                val strokeWidth = 14.dp.toPx()
                val pad = strokeWidth / 2f + 2.dp.toPx()
                val arcSize = Size(size.width - pad * 2, size.height - pad * 2)
                val topLeft = Offset(pad, pad)
                val startAngle = 140f
                val maxSweep = 260f
                drawArc(
                    color = c.fill,
                    startAngle = startAngle,
                    sweepAngle = maxSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
                val sweep = when {
                    animatedFraction > 0f -> (maxSweep * animatedFraction).coerceAtLeast(8f)
                    else -> 0f
                }
                if (sweep > 0f) {
                    drawArc(
                        color = c.accent,
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (stats.goalMetToday) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = c.accent, modifier = Modifier.size(16.dp))
                        Text(stringResource(R.string.goals_met), style = PerelistoType.footnote.copy(fontWeight = FontWeight.SemiBold), color = c.accent)
                    }
                } else {
                    Text(stringResource(R.string.goals_today), style = PerelistoType.sheetTitle, color = c.label)
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    stringResource(R.string.goals_minutes, stats.todayMinutes),
                    fontFamily = SerifDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 38.sp,
                    lineHeight = 44.sp,
                    color = c.label,
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    Modifier
                        .clip(CircleShape)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(R.string.goals_target, stats.goalMinutes),
                        style = PerelistoType.footnote.copy(fontWeight = FontWeight.Medium),
                        color = c.accent,
                    )
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = c.accent, modifier = Modifier.size(16.dp))
                }
            }
        }

        if (stats.week.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                stats.week.forEach { day -> DayCircle(day) }
            }
        }

        Spacer(Modifier.height(16.dp))
        val streakText = if (stats.currentStreak > 0) {
            pluralStringResource(R.plurals.goals_streak, stats.currentStreak, stats.currentStreak)
        } else {
            stringResource(R.string.goals_streak_zero)
        }
        val bestText = if (stats.bestStreak > 0) {
            pluralStringResource(R.plurals.goals_best_streak, stats.bestStreak, stats.bestStreak)
        } else {
            null
        }
        Column(
            Modifier
                .clip(RoundedCornerShape(PerelistoRadius.Ripple))
                .clickable(onClick = onEditGoal)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                streakText,
                style = if (stats.currentStreak > 0) PerelistoType.subheadlineStrong else PerelistoType.subheadline,
                color = if (stats.currentStreak > 0) c.label else c.secondaryLabel,
                textAlign = TextAlign.Center,
            )
            if (bestText != null) {
                Text(bestText, style = PerelistoType.footnote, color = c.secondaryLabel, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun DayCircle(day: DayReadingProgress) {
    val c = Perelisto.colors
    val label = day.date.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()).uppercase()
    Box(Modifier.size(30.dp), contentAlignment = Alignment.Center) {
        when {
            day.met -> {
                Box(Modifier.matchParentSize().clip(CircleShape).background(c.accent), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Check, null, tint = c.onAccent, modifier = Modifier.size(16.dp))
                }
            }
            day.isToday -> {
                Canvas(Modifier.matchParentSize()) {
                    val stroke = 2.5.dp.toPx()
                    val pad = stroke / 2f
                    val arcSize = Size(size.width - pad * 2, size.height - pad * 2)
                    drawArc(c.fill, 0f, 360f, false, Offset(pad, pad), arcSize, style = Stroke(stroke))
                    if (day.fraction > 0f) {
                        drawArc(c.accent, -90f, (360f * day.fraction).coerceAtLeast(18f), false, Offset(pad, pad), arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
                    }
                }
                Text(label, style = PerelistoType.caption.copy(fontWeight = FontWeight.SemiBold), color = c.label)
            }
            day.isFuture -> {
                Box(Modifier.matchParentSize().clip(CircleShape).border(1.dp, c.separator, CircleShape), contentAlignment = Alignment.Center) {
                    Text(label, style = PerelistoType.caption, color = c.tertiaryLabel)
                }
            }
            else -> {
                Box(Modifier.matchParentSize().clip(CircleShape).background(c.fill), contentAlignment = Alignment.Center) {
                    Text(label, style = PerelistoType.caption, color = c.secondaryLabel)
                }
            }
        }
    }
}

/** Bottom sheet to adjust the daily reading goal and inspect total reading statistics. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ReadingGoalSheet(
    stats: ReadingStats,
    onSetGoal: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    PerelistoSheet(onDismiss = onDismiss, grouped = true) {
        val sc = Perelisto.colors
        SheetHeader(
            title = stringResource(R.string.goals_sheet_title),
            trailing = { CircleButton(Icons.Outlined.Close, stringResource(R.string.book_info_close), onDismiss) },
        )
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(top = 8.dp, bottom = 24.dp)) {
            GroupedCard {
                FlowRow(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    GoalPresets.forEach { preset ->
                        val selected = stats.goalMinutes == preset
                        val text = if (preset == 0) {
                            stringResource(R.string.goals_off)
                        } else {
                            stringResource(R.string.goals_minutes, preset)
                        }
                        Box(
                            Modifier
                                .defaultMinSize(minHeight = 44.dp)
                                .clip(CircleShape)
                                .clickable { onSetGoal(preset) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text,
                                style = if (selected) PerelistoType.subheadlineStrong else PerelistoType.subheadline,
                                color = if (selected) sc.background else sc.label,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (selected) sc.label else sc.fill)
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            GroupedCard {
                GroupedRow(
                    stringResource(R.string.goals_stat_streak),
                    value = pluralStringResource(R.plurals.goals_days_count, stats.currentStreak, stats.currentStreak),
                )
                GroupedRow(
                    stringResource(R.string.goals_stat_best),
                    value = pluralStringResource(R.plurals.goals_days_count, stats.bestStreak, stats.bestStreak),
                )
                GroupedRow(
                    stringResource(R.string.goals_stat_total),
                    value = formatTotalReadingTime(stats.totalMinutes),
                )
                GroupedRow(
                    stringResource(R.string.goals_stat_finished_year),
                    value = pluralStringResource(R.plurals.goals_books_count, stats.finishedThisYear, stats.finishedThisYear),
                    showDivider = false,
                )
            }
        }
    }
}

@Composable
private fun formatTotalReadingTime(totalMinutes: Int): String {
    val hours = totalMinutes / 60
    val mins = totalMinutes % 60
    return if (hours > 0) {
        stringResource(R.string.goals_hours_min, hours, mins)
    } else {
        stringResource(R.string.goals_minutes, mins)
    }
}
