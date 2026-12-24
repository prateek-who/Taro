package com.prateek.taro.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import com.prateek.taro.ui.components.KeyFact
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import cafe.adriel.voyager.core.screen.Screen
import com.prateek.taro.R
import com.prateek.taro.report.BarSpan
import com.prateek.taro.report.DateRange
import com.prateek.taro.report.RangeData
import com.prateek.taro.report.RangeDay
import com.prateek.taro.report.RangeMetric
import com.prateek.taro.report.RangePreset
import com.prateek.taro.report.RangeTotals
import com.prateek.taro.report.RangeView
import com.prateek.taro.report.ReportData
import com.prateek.taro.ui.components.BentoNote
import com.prateek.taro.ui.components.BentoTile
import com.prateek.taro.ui.components.BoneText
import com.prateek.taro.ui.components.BoneTile
import com.prateek.taro.ui.components.Fact
import com.prateek.taro.ui.components.IconDisc
import com.prateek.taro.ui.components.LinkText
import com.prateek.taro.ui.components.Panel
import com.prateek.taro.ui.components.SectionLabel
import com.prateek.taro.ui.components.Skeleton
import com.prateek.taro.ui.components.TaroDialog
import com.prateek.taro.ui.components.monotonePath
import com.prateek.taro.ui.components.partial
import com.prateek.taro.ui.components.rememberBarGrowth
import com.prateek.taro.ui.components.rememberDrawIn
import com.prateek.taro.ui.theme.TaroTheme
import com.prateek.taro.util.Database
import com.prateek.taro.util.Util
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

class TotalsScreen(private val start: String, private val end: String, private val metric: String = RangeMetric.DISTANCE.name) : Screen {
    @Composable
    override fun Content() {
        TotalsContent(
            DateRange.of(LocalDate.parse(start), LocalDate.parse(end)),
            runCatching { RangeMetric.valueOf(metric) }.getOrDefault(RangeMetric.DISTANCE),
        )
    }
}

fun totalsScreen(range: DateRange, metric: RangeMetric = RangeMetric.DISTANCE) =
    TotalsScreen(range.start.toString(), range.end.toString(), metric.name)

fun totalsPreset(preset: RangePreset): DateRange = RangeTotals.preset(preset, Util.logicalToday(), ReportData.firstDayOfWeek())

private data class MetricLook(val name: String, val verb: String, val unit: String, val color: Color, @DrawableRes val icon: Int)

@Composable
private fun look(metric: RangeMetric): MetricLook {
    val colors = TaroTheme.colors
    val kcal = stringResource(R.string.home_kcal_unit)
    return when (metric) {
        RangeMetric.DISTANCE -> MetricLook(stringResource(R.string.totals_metric_distance), stringResource(R.string.totals_verb_distance), Util.distanceUnit(), colors.goal, R.drawable.ic_distance)
        RangeMetric.STEPS -> MetricLook(stringResource(R.string.totals_metric_steps), stringResource(R.string.totals_verb_steps), stringResource(R.string.totals_unit_steps), colors.goal, R.drawable.ic_steps)
        RangeMetric.MOVING -> MetricLook(stringResource(R.string.totals_metric_moving), stringResource(R.string.totals_verb_moving), kcal, colors.flame, R.drawable.ic_calories)
        RangeMetric.EATEN -> MetricLook(stringResource(R.string.totals_metric_eaten), stringResource(R.string.totals_verb_eaten), kcal, colors.special, R.drawable.ic_calorie_goal)
        RangeMetric.SLEEP -> MetricLook(stringResource(R.string.totals_metric_sleep), stringResource(R.string.totals_verb_sleep), stringResource(R.string.totals_unit_night), colors.sleep, R.drawable.ic_sleep)
    }
}

@Composable
private fun formatted(metric: RangeMetric, value: Double?): String {
    if (value == null) return stringResource(R.string.totals_none)
    return when (metric) {
        RangeMetric.DISTANCE -> "%.1f".format(Locale.getDefault(), Util.metersToDistance(value))
        RangeMetric.SLEEP -> value.roundToInt().let { stringResource(R.string.sleep_duration, it / 60, it % 60) }
        else -> Util.formatSteps(value.roundToInt())
    }
}

@Composable
private fun withUnit(metric: RangeMetric, value: Double?): String =
    if (metric == RangeMetric.SLEEP) formatted(metric, value) else "${formatted(metric, value)} ${look(metric).unit}"

private val dayFormat: DateTimeFormatter get() = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())

private fun shortDate(date: LocalDate, today: LocalDate): String =
    if (date.year == today.year) date.format(dayFormat) else date.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault()))

private fun monthName(date: LocalDate, today: LocalDate): String {
    val name = date.month.getDisplayName(TextStyle.FULL_STANDALONE, Locale.getDefault())
    return if (date.year == today.year) name else "$name ${date.year}"
}

@Composable
private fun rangeText(range: DateRange, today: LocalDate): String {
    val month = YearMonth.from(range.start)
    return when (RangeTotals.presetOf(range, today, ReportData.firstDayOfWeek())) {
        RangePreset.WEEK -> stringResource(R.string.totals_this_week)
        RangePreset.LAST_WEEK -> stringResource(R.string.totals_last_week)
        RangePreset.DAYS_30 -> stringResource(R.string.totals_last_30)
        RangePreset.YEAR -> stringResource(R.string.totals_this_year)
        RangePreset.MONTH, RangePreset.LAST_MONTH -> stringResource(R.string.totals_in, monthName(range.start, today))
        null -> when {
            range.days == 1 -> stringResource(R.string.totals_on, shortDate(range.start, today))
            range.start.dayOfMonth == 1 && YearMonth.from(range.end) == month && (range.end == month.atEndOfMonth() || range.end == today) ->
                stringResource(R.string.totals_in, monthName(range.start, today))
            range.start.dayOfYear == 1 && range.end == range.start.withDayOfYear(range.start.lengthOfYear()) ->
                stringResource(R.string.totals_in, range.start.year.toString())
            else -> stringResource(R.string.totals_from_to, shortDate(range.start, today), shortDate(range.end, today))
        }
    }
}

@Composable
private fun previousName(range: DateRange, today: LocalDate): String {
    val previous = RangeTotals.previous(range)
    val months = RangeTotals.monthsSpanned(range)
    return when {
        range.wholeMonths && months == 1 -> monthName(previous.start, today)
        range.wholeMonths && months == YEAR_MONTHS && range.start.dayOfYear == 1 -> previous.start.year.toString()
        else -> stringResource(R.string.totals_days_before, range.days)
    }
}

@Composable
private fun TotalsContent(initial: DateRange, initialMetric: RangeMetric) {
    val context = LocalContext.current
    val spacing = TaroTheme.spacing
    val quickLog = rememberQuickLog()
    val today = Util.logicalToday()
    var start by rememberSaveable { mutableStateOf(initial.start.toString()) }
    var end by rememberSaveable { mutableStateOf(initial.end.toString()) }
    var metric by rememberSaveable { mutableStateOf(initialMetric) }
    var picking by remember { mutableStateOf(false) }
    var choosing by remember { mutableStateOf(false) }
    val range = DateRange(LocalDate.parse(start), LocalDate.parse(end))
    val dataVersion = rememberDataVersion()
    val view = rememberInBackground(range, dataVersion) { RangeData.load(context, range) }?.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        AppOverflowMenu(back = true, title = stringResource(R.string.totals_title), actions = quickLogActions(quickLog, today))
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = spacing.loose, end = spacing.loose, bottom = spacing.wide + spacing.wide),
        ) {
            if (view == null) {
                TotalsSkeleton()
                return@Column
            }
            Sentence(view, metric, today, onMetric = { choosing = true }, onRange = { picking = true })
            ChangeLine(view, metric, today)
            if (metric.summed && view.days.size > 1) RunningChart(view, metric, today)
            BarsTile(view, metric, Modifier.padding(top = spacing.loose))
            SectionLabel(pluralStringResource(R.plurals.totals_section, view.range.days, shortDate(view.range.start, today), view.range.days, shortDate(view.range.end, today)))
            FactsPanel(view, metric) { metric = it }
        }
    }

    if (choosing && view != null) {
        MetricDialog(view, metric, onPick = { metric = it; choosing = false }, onDismiss = { choosing = false })
    }
    if (picking) {
        RangeDialog(
            range,
            today,
            onPick = {
                start = it.start.toString()
                end = it.end.toString()
                picking = false
            },
            onDismiss = { picking = false },
        )
    }
    QuickLogDialogs(quickLog, today)
}

@Composable
private fun TotalsSkeleton() {
    val type = TaroTheme.text
    val spacing = TaroTheme.spacing
    Skeleton(Modifier.fillMaxWidth().padding(top = spacing.gap)) {
        BoneText(type.value, SKELETON_LINE)
        BoneText(type.hero, SKELETON_HERO)
        BoneText(type.value, SKELETON_LINE)
        BoneTile(Modifier.fillMaxWidth().padding(top = spacing.loose).aspectRatio(RUNNING_ASPECT)) {}
        BoneTile(Modifier.fillMaxWidth().padding(top = spacing.loose).aspectRatio(BARS_TILE_ASPECT)) {}
    }
}

@Composable
private fun Tappable(text: String, color: Color, onClick: () -> Unit) {
    val spacing = TaroTheme.spacing
    val density = LocalDensity.current
    Text(
        text = text,
        style = TaroTheme.text.value,
        color = color,
        modifier = Modifier
            .clip(RoundedCornerShape(spacing.tight))
            .clickable(onClick = onClick)
            .drawBehind {
                val stroke = with(density) { spacing.hair.toPx() }
                val dash = stroke * DASH_SHARE
                drawLine(
                    color,
                    Offset(0f, size.height - stroke),
                    Offset(size.width, size.height - stroke),
                    strokeWidth = stroke,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash)),
                )
            },
    )
}

@Composable
private fun Sentence(view: RangeView, metric: RangeMetric, today: LocalDate, onMetric: () -> Unit, onRange: () -> Unit) {
    val type = TaroTheme.text
    val spacing = TaroTheme.spacing
    val look = look(metric)
    val onSurface = MaterialTheme.colorScheme.onSurface
    Column(modifier = Modifier.padding(top = spacing.gap, start = spacing.hair)) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text("${stringResource(R.string.totals_you)} ", style = type.value, color = onSurface)
            Tappable(look.verb, look.color, onMetric)
        }
        Row(verticalAlignment = Alignment.Bottom) {
            BasicText(
                text = formatted(metric, RangeTotals.total(view.days, metric)),
                style = type.hero.copy(color = look.color),
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(maxFontSize = type.hero.fontSize),
                modifier = Modifier.weight(1f, fill = false),
            )
            if (RangeTotals.total(view.days, metric) != null) {
                Text(
                    " ${look.unit}",
                    style = type.unit,
                    color = TaroTheme.colors.accent,
                    maxLines = 1,
                    modifier = Modifier.padding(bottom = spacing.gap),
                )
            }
        }
        Tappable(rangeText(view.range, today), onSurface, onRange)
    }
}

@Composable
private fun ChangeLine(view: RangeView, metric: RangeMetric, today: LocalDate) {
    val colors = TaroTheme.colors
    val change = RangeTotals.change(view.days, view.previous, metric) ?: return
    val up = change >= 0
    val tone = when {
        metric == RangeMetric.EATEN -> colors.special
        up -> colors.goal
        else -> colors.flame
    }
    val ongoing = metric.summed && view.range.end == today && view.range.wholeMonths
    val name = previousName(view.range, today)
    val tail = stringResource(if (ongoing) R.string.totals_change_so_far else R.string.totals_change, name)
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(color = tone)) { append("${if (up) "↑" else "↓"} ${(abs(change) * 100).roundToInt()}%") }
            append(" $tail")
        },
        style = TaroTheme.text.note,
        color = colors.accent,
        modifier = Modifier.padding(top = TaroTheme.spacing.gap, start = TaroTheme.spacing.hair),
    )
}

private data class Scale(val step: Double, val top: Double, val lines: Int)

private fun scaleFor(max: Double, hours: Boolean): Scale {
    if (max <= 0) return Scale(1.0, 1.0, 1)
    val raw = max / AXIS_LINES
    val step = if (hours) {
        ceil(raw).coerceAtLeast(1.0)
    } else {
        val magnitude = 10.0.pow(floor(log10(raw)))
        NICE_STEPS.first { it >= raw / magnitude } * magnitude
    }
    val lines = ceil(max / step).toInt().coerceAtLeast(1)
    return Scale(step, step * lines, lines)
}

private fun display(metric: RangeMetric, value: Double): Double = when (metric) {
    RangeMetric.DISTANCE -> Util.metersToDistance(value).toDouble()
    RangeMetric.SLEEP -> value / MINUTES_PER_HOUR
    else -> value
}

private fun axisLabel(metric: RangeMetric, value: Double, step: Double): String {
    val locale = Locale.getDefault()
    return when (metric) {
        RangeMetric.DISTANCE -> "${if (step < 1) "%.1f".format(locale, value) else "%.0f".format(locale, value)} ${Util.distanceUnit()}"
        RangeMetric.SLEEP -> "%.0fh".format(locale, value)
        else -> when {
            value >= THOUSAND && value % THOUSAND == 0.0 -> "%.0fk".format(locale, value / THOUSAND)
            value >= THOUSAND -> "%.1fk".format(locale, value / THOUSAND)
            else -> "%.0f".format(locale, value)
        }
    }
}

private class AxisPlot(val labels: List<TextLayoutResult>, val gutter: Float, val scale: Scale)

@Composable
private fun rememberAxis(metric: RangeMetric, max: Double): AxisPlot {
    val measurer = rememberTextMeasurer()
    val style = TaroTheme.text.axis.copy(color = TaroTheme.colors.accent)
    val spacing = TaroTheme.spacing
    val density = LocalDensity.current
    return remember(metric, max, style, measurer) {
        val scale = scaleFor(max, metric == RangeMetric.SLEEP)
        val labels = (1..scale.lines).map { measurer.measure(axisLabel(metric, scale.step * it, scale.step), style) }
        AxisPlot(labels, (labels.maxOfOrNull { it.size.width } ?: 0) + with(density) { spacing.tight.toPx() }, scale)
    }
}

private fun DrawScope.drawAxis(axis: AxisPlot, top: Float, bottom: Float, grid: Color, stroke: Float) {
    drawLine(grid, Offset(axis.gutter, bottom), Offset(size.width, bottom), strokeWidth = stroke)
    axis.labels.forEachIndexed { i, label ->
        val y = bottom - (bottom - top) * (i + 1) / axis.scale.lines
        drawLine(grid, Offset(axis.gutter, y), Offset(size.width, y), strokeWidth = stroke)
        drawText(label, topLeft = Offset(0f, y - label.size.height / 2f))
    }
}

@Composable
private fun RunningChart(view: RangeView, metric: RangeMetric, today: LocalDate) {
    val colors = TaroTheme.colors
    val spacing = TaroTheme.spacing
    val color = look(metric).color
    val current = RangeTotals.running(view.days, metric)
    val before = RangeTotals.running(view.previous, metric)
    val count = maxOf(current.size, before.size)
    val progress = rememberDrawIn(view.range to metric)
    val density = LocalDensity.current
    val grid = MaterialTheme.colorScheme.onSurface.copy(alpha = GRID_ALPHA)
    val ink = MaterialTheme.colorScheme.onSurface
    val axis = rememberAxis(metric, display(metric, maxOf(current.lastOrNull() ?: 0.0, before.lastOrNull() ?: 0.0)))
    var selected by remember(view.range, metric) { mutableStateOf<Int?>(null) }
    fun indexAt(x: Float, width: Int): Int {
        val inner = width - axis.gutter
        return (((x - axis.gutter) / inner) * (count - 1)).roundToInt().coerceIn(0, current.size - 1)
    }
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = spacing.loose)
            .aspectRatio(RUNNING_ASPECT)
            .pointerInput(view.range, metric) {
                detectTapGestures { tap -> selected = indexAt(tap.x, size.width).takeIf { it != selected } }
            }
            .pointerInput(view.range, metric) {
                detectHorizontalDragGestures { change, _ -> selected = indexAt(change.position.x, size.width) }
            },
    ) {
        val stroke = with(density) { spacing.hair.toPx() } * LINE_SHARE
        val top = axis.labels.firstOrNull()?.size?.height?.div(2f) ?: 0f
        val bottom = size.height - stroke
        drawAxis(axis, top, bottom, grid, stroke * GRID_SHARE)
        fun x(i: Int) = axis.gutter + (size.width - axis.gutter - stroke) * i / (count - 1).coerceAtLeast(1)
        fun y(v: Double) = bottom - (bottom - top) * (display(metric, v) / axis.scale.top).toFloat()
        fun points(values: List<Double>) = values.mapIndexed { i, v -> Offset(x(i), y(v)) }
        if (before.size > 1) {
            drawPath(
                monotonePath(points(before)),
                colors.accent.copy(alpha = PREVIOUS_ALPHA),
                style = Stroke(stroke * PREVIOUS_SHARE, pathEffect = PathEffect.dashPathEffect(floatArrayOf(stroke * 2, stroke * 2))),
            )
        }
        val line = points(current)
        val path = monotonePath(line)
        val fill = Path().apply {
            addPath(path)
            lineTo(line.last().x, bottom)
            lineTo(line.first().x, bottom)
            close()
        }
        drawPath(fill, color.copy(alpha = FILL_ALPHA * progress.fill()))
        drawPath(path.partial(progress.value), color, style = Stroke(stroke, cap = StrokeCap.Round))
        val at = selected
        if (at != null) {
            drawLine(ink.copy(alpha = SELECT_ALPHA), Offset(x(at), top), Offset(x(at), bottom), strokeWidth = stroke * GRID_SHARE)
            before.getOrNull(at)?.let { drawCircle(colors.accent, stroke * DOT_SHARE * PREVIOUS_SHARE, Offset(x(at), y(it))) }
            drawCircle(color, stroke * DOT_SHARE, line[at])
        } else if (progress.value >= 1f) {
            drawCircle(color, stroke * DOT_SHARE, line.last())
        }
    }
    val at = selected ?: (current.size - 1)
    val previousRange = RangeTotals.previous(view.range)
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing.wide),
        modifier = Modifier.padding(top = spacing.gap, start = spacing.hair),
    ) {
        KeyFact(color, withUnit(metric, current[at]), stringResource(R.string.totals_by, shortDate(view.range.start.plusDays(at.toLong()), today)))
        before.getOrNull(at)?.let {
            KeyFact(colors.accent, withUnit(metric, it), stringResource(R.string.totals_by, shortDate(previousRange.start.plusDays(at.toLong()), today)))
        }
    }
}

@Composable
private fun BarsTile(view: RangeView, metric: RangeMetric, modifier: Modifier = Modifier) {
    val colors = TaroTheme.colors
    val spacing = TaroTheme.spacing
    val look = look(metric)
    val firstDay = ReportData.firstDayOfWeek()
    val bars = RangeTotals.bars(view.days, metric, firstDay)
    val average = RangeTotals.average(view.days, metric)
    val best = RangeTotals.best(view.days, metric)
    val goal = if (metric == RangeMetric.STEPS) view.days.lastOrNull()?.goal?.takeIf { it > 0 } else null
    val today = Util.logicalToday()
    val title = when (bars.span) {
        BarSpan.DAY -> R.string.totals_day_by_day
        BarSpan.WEEK -> R.string.totals_week_by_week
        BarSpan.MONTH -> R.string.totals_month_by_month
    }
    var selected by remember(view.range, metric) { mutableStateOf<Int?>(null) }
    BentoTile(look.color, label = stringResource(title), tinted = true, modifier = modifier.fillMaxWidth()) {
        if (average == null) {
            BentoNote(stringResource(R.string.totals_none))
            return@BentoTile
        }
        val above = bars.bars.count { it.value >= average }
        BentoNote(
            when (bars.span) {
                BarSpan.DAY -> stringResource(R.string.totals_above_days, above, bars.bars.size)
                BarSpan.WEEK -> "${stringResource(R.string.totals_above_weeks, above, bars.bars.size)}. ${stringResource(R.string.totals_each_week)}"
                BarSpan.MONTH -> "${stringResource(R.string.totals_above_months, above, bars.bars.size)}. ${stringResource(R.string.totals_each_month)}"
            }
        )
        val values = bars.bars.map { display(metric, it.value) }
        val axis = rememberAxis(metric, maxOf(values.maxOrNull() ?: 0.0, goal?.toDouble() ?: 0.0))
        val growth = rememberBarGrowth(view.range to metric, bars.bars.size)
        val onSurface = MaterialTheme.colorScheme.onSurface
        val grid = onSurface.copy(alpha = GRID_ALPHA)
        val density = LocalDensity.current
        fun slot(width: Int) = (width - axis.gutter) / RangeTotals.MAX_BARS
        fun left(width: Int) = axis.gutter + (width - axis.gutter - values.size * slot(width) + slot(width) * (1 - BAR_SHARE)) / 2
        fun center(i: Int, width: Int) = left(width) + i * slot(width) + slot(width) * BAR_SHARE / 2
        fun indexAt(x: Float, width: Int) = ((x - left(width)) / slot(width)).toInt().coerceIn(0, values.size - 1)
        Layout(
            content = {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(BARS_ASPECT)
                        .pointerInput(view.range, metric) {
                            detectTapGestures { tap -> selected = indexAt(tap.x, size.width).takeIf { it != selected } }
                        }
                        .pointerInput(view.range, metric) {
                            detectHorizontalDragGestures { change, _ -> selected = indexAt(change.position.x, size.width) }
                        },
                ) {
                    val stroke = with(density) { spacing.hair.toPx() } * AVERAGE_SHARE
                    val top = axis.labels.firstOrNull()?.size?.height?.div(2f) ?: 0f
                    val bottom = size.height
                    drawAxis(axis, top, bottom, grid, stroke * GRID_SHARE)
                    val slot = slot(size.width.toInt())
                    val width = slot * BAR_SHARE
                    val left = left(size.width.toInt())
                    fun y(v: Double) = bottom - (bottom - top) * (v / axis.scale.top).toFloat()
                    val avg = display(metric, average)
                    values.forEachIndexed { i, v ->
                        val h = (bottom - y(v)).coerceAtLeast(width / 2) * growth.bar(i)
                        val lit = if (selected != null) i == selected else v >= avg
                        drawRoundRect(
                            look.color.copy(alpha = if (lit) 1f else BELOW_ALPHA),
                            topLeft = Offset(left + i * slot, bottom - h),
                            size = Size(width, h),
                            cornerRadius = CornerRadius(width / 2),
                        )
                    }
                    goal?.let {
                        drawLine(colors.special, Offset(axis.gutter, y(it.toDouble())), Offset(size.width, y(it.toDouble())), strokeWidth = stroke)
                    }
                    drawLine(
                        onSurface.copy(alpha = AVERAGE_ALPHA),
                        Offset(axis.gutter, y(avg)),
                        Offset(size.width, y(avg)),
                        strokeWidth = stroke,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(stroke * 3, stroke * 3)),
                    )
                }
                selected?.let { BarBubble(view, bars.span, bars.bars[it].start, bars.bars[it].end, today) }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = spacing.loose),
        ) { measurables, constraints ->
            val chart = measurables[0].measure(constraints)
            val bubble = measurables.getOrNull(1)?.measure(Constraints(maxWidth = (chart.width * BUBBLE_SHARE).toInt()))
            layout(chart.width, maxOf(chart.height, bubble?.height ?: 0)) {
                chart.place(0, 0)
                val at = selected
                if (bubble != null && at != null) {
                    val gap = spacing.gap.roundToPx()
                    val x = center(at, chart.width)
                    val place = if (x > chart.width / 2f) x - gap - bubble.width else x + gap
                    bubble.place(place.roundToInt().coerceIn(0, chart.width - bubble.width), 0)
                }
            }
        }
        val label: (LocalDate) -> String = { date ->
            if (bars.span == BarSpan.MONTH) date.month.getDisplayName(TextStyle.SHORT, Locale.getDefault()) else shortDate(date, today)
        }
        Row(modifier = Modifier.fillMaxWidth().padding(top = spacing.tight, start = with(density) { axis.gutter.toDp() })) {
            Text(label(bars.bars.first().start), style = TaroTheme.text.axis, color = colors.accent, maxLines = 1, modifier = Modifier.weight(1f))
            Text(label(bars.bars.last().start), style = TaroTheme.text.axis, color = colors.accent, maxLines = 1)
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.wide),
            verticalArrangement = Arrangement.spacedBy(spacing.tight),
            modifier = Modifier.padding(top = spacing.gap),
        ) {
            KeyFact(onSurface, withUnit(metric, average), stringResource(if (metric == RangeMetric.SLEEP) R.string.totals_key_night else R.string.totals_key_day))
            best?.let { KeyFact(look.color, withUnit(metric, RangeTotals.value(it, metric)), stringResource(R.string.totals_key_best, it.date.format(longDay))) }
            goal?.let { KeyFact(colors.special, Util.formatSteps(it), stringResource(R.string.totals_goal_key)) }
        }
    }
}

private val longDay: DateTimeFormatter get() = DateTimeFormatter.ofPattern("EEE d MMM", Locale.getDefault())

@Composable
private fun BarBubble(view: RangeView, span: BarSpan, from: LocalDate, to: LocalDate, today: LocalDate) {
    val colors = TaroTheme.colors
    val spacing = TaroTheme.spacing
    val type = TaroTheme.text
    val days = view.days.filter { !it.date.isBefore(from) && !it.date.isAfter(to) }
    val title = when (span) {
        BarSpan.DAY -> from.format(longDay)
        BarSpan.WEEK -> stringResource(R.string.totals_week_of, shortDate(from, today))
        BarSpan.MONTH -> monthName(from, today).replaceFirstChar { it.titlecase(Locale.getDefault()) }
    }
    val lines = listOf(
        RangeMetric.STEPS to R.string.totals_unit_steps,
        RangeMetric.DISTANCE to null,
        RangeMetric.MOVING to R.string.totals_kcal_moving,
        RangeMetric.EATEN to R.string.totals_kcal_eaten,
        RangeMetric.SLEEP to R.string.totals_slept,
    ).mapNotNull { (metric, label) -> RangeTotals.average(days, metric)?.let { Triple(metric, it, label) } }
    val shape = RoundedCornerShape(spacing.loose)
    Column(
        modifier = Modifier
            .clip(shape)
            .background(colors.dialogSurface)
            .padding(horizontal = spacing.gap + spacing.hair, vertical = spacing.gap),
    ) {
        Text(title, style = type.meterLabel, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
        if (span != BarSpan.DAY) Text(stringResource(R.string.totals_average_day_note), style = type.axis, color = colors.accent, maxLines = 1)
        lines.forEach { (metric, value, label) ->
            Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = spacing.hair)) {
                Text(formatted(metric, value), style = type.meterValue, color = look(metric).color, maxLines = 1)
                Text(" ${label?.let { stringResource(it) } ?: Util.distanceUnit()}", style = type.note, color = colors.accent, maxLines = 1)
            }
        }
    }
}

private data class GridFact(val value: String, val label: String, val color: Color, @DrawableRes val icon: Int, val metric: RangeMetric? = null)

@Composable
private fun FactsPanel(view: RangeView, selected: RangeMetric, onSelect: (RangeMetric) -> Unit) {
    val colors = TaroTheme.colors
    val spacing = TaroTheme.spacing
    val days = view.days
    val logged = days.filter { it.eaten != null }
    val weight = view.weightChange?.let { "%+.1f".format(Locale.getDefault(), Util.kgToDisplay(it)) } ?: stringResource(R.string.totals_none)
    val facts = listOf(
        GridFact(formatted(RangeMetric.DISTANCE, RangeTotals.total(days, RangeMetric.DISTANCE)), Util.distanceUnit(), colors.goal, R.drawable.ic_distance, RangeMetric.DISTANCE),
        GridFact(formatted(RangeMetric.STEPS, RangeTotals.total(days, RangeMetric.STEPS)), stringResource(R.string.totals_unit_steps), colors.goal, R.drawable.ic_steps, RangeMetric.STEPS),
        GridFact("${RangeTotals.goalDays(days)}/${days.size}", stringResource(R.string.totals_goal_days), colors.special, R.drawable.ic_badge_week),
        GridFact(formatted(RangeMetric.MOVING, RangeTotals.total(days, RangeMetric.MOVING)), stringResource(R.string.totals_kcal_moving), colors.flame, R.drawable.ic_calories, RangeMetric.MOVING),
        GridFact(formatted(RangeMetric.EATEN, RangeTotals.average(days, RangeMetric.EATEN)), stringResource(R.string.totals_kcal_day), colors.special, R.drawable.ic_calorie_goal, RangeMetric.EATEN),
        GridFact(
            logged.takeIf { it.isNotEmpty() }?.let { "${it.sumOf(RangeDay::protein).div(it.size).roundToInt()} g" } ?: stringResource(R.string.totals_none),
            stringResource(R.string.totals_protein_day),
            PROTEIN_BLUE,
            R.drawable.ic_badge_bolt,
        ),
        GridFact(formatted(RangeMetric.SLEEP, RangeTotals.average(days, RangeMetric.SLEEP)), stringResource(R.string.totals_unit_night), colors.sleep, R.drawable.ic_sleep, RangeMetric.SLEEP),
        GridFact(weight, stringResource(R.string.totals_weight_trend, Util.weightUnit()), colors.weight, R.drawable.ic_weight),
        GridFact(view.workouts.toString(), pluralStringResource(R.plurals.totals_workouts, view.workouts), colors.flame, R.drawable.ic_act_strength),
    )
    Panel {
        facts.chunked(GRID_COLUMNS).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth()) {
                row.forEach { fact ->
                    val on = fact.metric != null && fact.metric == selected
                    Box(
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(spacing.gap))
                            .background(if (on) fact.color.copy(alpha = SELECTED_ALPHA) else Color.Transparent)
                            .then(if (fact.metric != null) Modifier.clickable { onSelect(fact.metric) } else Modifier)
                            .padding(vertical = spacing.tight),
                    ) {
                        Fact(fact.value, fact.label, fact.color, icon = fact.icon, style = TaroTheme.text.factCompact, alignment = Alignment.CenterStart)
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricDialog(view: RangeView, selected: RangeMetric, onPick: (RangeMetric) -> Unit, onDismiss: () -> Unit) {
    val spacing = TaroTheme.spacing
    val type = TaroTheme.text
    TaroDialog(title = stringResource(R.string.totals_what), onDismiss = onDismiss, dismissText = null) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.hair)) {
            RangeMetric.entries.forEach { metric ->
                val look = look(metric)
                val on = metric == selected
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.gap),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(spacing.loose))
                        .background(if (on) look.color.copy(alpha = SELECTED_ALPHA) else Color.Transparent)
                        .clickable { onPick(metric) }
                        .padding(horizontal = spacing.gap, vertical = spacing.tight),
                ) {
                    IconDisc(look.icon, look.color)
                    Text(look.name, style = type.meterLabel, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                    Text(withUnit(metric, RangeTotals.total(view.days, metric)), style = type.meterValue, color = look.color, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun RangeDialog(current: DateRange, today: LocalDate, onPick: (DateRange) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val colors = TaroTheme.colors
    val spacing = TaroTheme.spacing
    val firstDay = ReportData.firstDayOfWeek()
    val earliest = remember { Database.getInstance(context).firstEntry?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: today }
    var anchor by remember { mutableStateOf<LocalDate?>(null) }
    var picked by remember { mutableStateOf(current) }
    var month by remember { mutableStateOf(YearMonth.from(current.end)) }
    val goalDays = rememberInBackground(month) { RangeData.goalDays(context, DateRange(month.atDay(1), month.atEndOfMonth())) }?.value.orEmpty()
    val chosen = RangeTotals.presetOf(picked, today, firstDay)

    TaroDialog(
        title = stringResource(R.string.totals_pick),
        onDismiss = onDismiss,
        confirmText = pluralStringResource(R.plurals.totals_show, picked.days, picked.days),
        confirmEnabled = anchor == null,
        onConfirm = { onPick(picked) },
    ) {
        Column {
            Text(
                if (anchor != null) stringResource(R.string.totals_pick_last)
                else pluralStringResource(R.plurals.totals_section, picked.days, shortDate(picked.start, today), picked.days, shortDate(picked.end, today)),
                style = TaroTheme.text.note,
                color = colors.accent,
            )
            PresetTiles(chosen.takeIf { anchor == null }, today, firstDay, onPick, Modifier.padding(top = spacing.gap))
            RangeCalendar(
                month = month,
                range = picked,
                earliest = earliest,
                today = today,
                goalDays = goalDays,
                onMonth = { month = it },
                onTap = { day ->
                    val first = anchor
                    if (first == null) {
                        anchor = day
                        picked = DateRange(day, day)
                    } else {
                        picked = DateRange.of(first, day)
                        anchor = null
                    }
                },
                modifier = Modifier.padding(top = spacing.gap),
            )
            if (anchor == null) {
                Text(stringResource(R.string.totals_pick_first), style = TaroTheme.text.axis, color = colors.accent, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

private val PRESETS = listOf(
    RangePreset.WEEK to R.string.totals_preset_week,
    RangePreset.MONTH to R.string.totals_preset_month,
    RangePreset.LAST_MONTH to R.string.totals_preset_last_month,
    RangePreset.LAST_WEEK to R.string.totals_preset_last_week,
    RangePreset.DAYS_30 to R.string.totals_preset_30,
    RangePreset.YEAR to R.string.totals_preset_year,
)

@Composable
private fun presetSpan(preset: RangePreset, range: DateRange, today: LocalDate): String = when (preset) {
    RangePreset.LAST_MONTH -> monthName(range.start, today).replaceFirstChar { it.titlecase(Locale.getDefault()) }
    RangePreset.YEAR -> stringResource(R.string.totals_since, shortDate(range.start, today))
    else -> if (YearMonth.from(range.start) == YearMonth.from(range.end)) {
        stringResource(R.string.totals_span_month, range.start.dayOfMonth, shortDate(range.end, today))
    } else {
        stringResource(R.string.totals_span, shortDate(range.start, today), shortDate(range.end, today))
    }
}

@Composable
private fun PresetTiles(chosen: RangePreset?, today: LocalDate, firstDay: DayOfWeek, onPick: (DateRange) -> Unit, modifier: Modifier = Modifier) {
    val colors = TaroTheme.colors
    val spacing = TaroTheme.spacing
    val type = TaroTheme.text
    val shape = RoundedCornerShape(spacing.loose)
    Column(verticalArrangement = Arrangement.spacedBy(spacing.tight), modifier = modifier) {
        PRESETS.chunked(PRESET_COLUMNS).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.tight), modifier = Modifier.height(IntrinsicSize.Min)) {
                row.forEach { (preset, label) ->
                    val range = RangeTotals.preset(preset, today, firstDay)
                    val on = preset == chosen
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(shape)
                            .background(if (on) colors.goal.copy(alpha = PRESET_ON_ALPHA) else colors.accentOpaque)
                            .then(if (on) Modifier.border(spacing.hair * PRESET_BORDER_SHARE, colors.goal, shape) else Modifier)
                            .clickable { onPick(range) }
                            .padding(horizontal = spacing.gap, vertical = spacing.gap),
                    ) {
                        Text(stringResource(label), style = type.meterValue, color = if (on) colors.goal else MaterialTheme.colorScheme.onSurface, maxLines = 1)
                        Text(presetSpan(preset, range, today), style = type.axis, color = colors.accent, maxLines = 2)
                    }
                }
            }
        }
    }
}

@Composable
private fun RangeCalendar(
    month: YearMonth,
    range: DateRange,
    earliest: LocalDate,
    today: LocalDate,
    goalDays: Set<LocalDate>,
    onMonth: (YearMonth) -> Unit,
    onTap: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TaroTheme.colors
    val type = TaroTheme.text
    val spacing = TaroTheme.spacing
    val firstDay = ReportData.firstDayOfWeek()
    val onSurface = MaterialTheme.colorScheme.onSurface
    val chevron = with(LocalDensity.current) { type.meterValue.lineHeight.toDp() }
    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onMonth(month.minusMonths(1)) }, enabled = month.atDay(1).isAfter(earliest)) {
                Icon(painterResource(R.drawable.ic_chevron_right), null, modifier = Modifier.size(chevron).rotate(180f))
            }
            Text(
                monthName(month.atDay(1), today).replaceFirstChar { it.titlecase(Locale.getDefault()) },
                style = type.meterLabel,
                color = onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = { onMonth(month.plusMonths(1)) }, enabled = month < YearMonth.from(today)) {
                Icon(painterResource(R.drawable.ic_chevron_right), null, modifier = Modifier.size(chevron))
            }
        }
        Row(modifier = Modifier.padding(bottom = spacing.tight)) {
            (0L until DAYS_IN_WEEK).forEach {
                Text(
                    firstDay.plus(it).getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                    style = type.axis,
                    color = colors.accent,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        val lead = (month.atDay(1).dayOfWeek.value - firstDay.value + DAYS_IN_WEEK.toInt()) % DAYS_IN_WEEK.toInt()
        val cells = lead + month.lengthOfMonth()
        val band = colors.goal.copy(alpha = BAND_ALPHA)
        (0 until (cells + DAYS_IN_WEEK.toInt() - 1) / DAYS_IN_WEEK.toInt()).forEach { week ->
            Row {
                (0 until DAYS_IN_WEEK.toInt()).forEach { weekday ->
                    val dayNumber = week * DAYS_IN_WEEK.toInt() + weekday - lead + 1
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f),
                    ) {
                        if (dayNumber < 1 || dayNumber > month.lengthOfMonth()) return@Box
                        val date = month.atDay(dayNumber)
                        val enabled = !date.isAfter(today) && !date.isBefore(earliest)
                        val inside = range.contains(date)
                        val edge = date == range.start || date == range.end
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .drawBehind {
                                    if (inside && range.days > 1) {
                                        val from = if (date == range.start) size.width / 2 else 0f
                                        val to = if (date == range.end) size.width / 2 else size.width
                                        val inset = size.height * BAND_INSET
                                        drawRect(band, Offset(from, inset), Size(to - from, size.height - inset * 2))
                                    }
                                    if (goalDays.contains(date) && !edge) {
                                        drawCircle(colors.goal, size.minDimension * PIP_SHARE, Offset(size.width / 2, size.height * PIP_Y))
                                    }
                                }
                                .then(if (enabled) Modifier.clickable { onTap(date) } else Modifier),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize(EDGE_SHARE)
                                    .clip(CircleShape)
                                    .background(if (edge) colors.goal else Color.Transparent),
                            ) {
                                Text(
                                    dayNumber.toString(),
                                    style = type.meterValue,
                                    color = when {
                                        edge -> MaterialTheme.colorScheme.surface
                                        enabled -> onSurface
                                        else -> colors.accent.copy(alpha = OFF_ALPHA)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private const val YEAR_MONTHS = 12
private const val DAYS_IN_WEEK = 7L
private const val GRID_COLUMNS = 3
private const val RUNNING_ASPECT = 2.4f
private const val BARS_ASPECT = 2.2f
private const val BARS_TILE_ASPECT = 1.6f
private const val BAR_SHARE = 0.7f
private const val BELOW_ALPHA = 0.4f
private const val AVERAGE_ALPHA = 0.8f
private const val AVERAGE_SHARE = 0.75f
private const val LINE_SHARE = 1.5f
private const val PREVIOUS_SHARE = 0.7f
private const val PREVIOUS_ALPHA = 0.7f
private const val FILL_ALPHA = 0.12f
private const val DOT_SHARE = 1.7f
private const val DASH_SHARE = 2f
private const val SELECTED_ALPHA = 0.12f
private const val BAND_ALPHA = 0.18f
private const val BAND_INSET = 0.1f
private const val EDGE_SHARE = 0.8f
private const val PIP_SHARE = 0.04f
private const val PIP_Y = 0.86f
private const val OFF_ALPHA = 0.45f
private const val SKELETON_LINE = 0.45f
private const val SKELETON_HERO = 0.6f
private const val PRESET_COLUMNS = 3
private const val PRESET_ON_ALPHA = 0.16f
private const val PRESET_BORDER_SHARE = 0.75f
private const val AXIS_LINES = 3
private val NICE_STEPS = listOf(1.0, 2.0, 2.5, 5.0, 10.0)
private const val MINUTES_PER_HOUR = 60.0
private const val THOUSAND = 1000.0
private const val GRID_ALPHA = 0.08f
private const val GRID_SHARE = 0.6f
private const val SELECT_ALPHA = 0.35f
private const val BUBBLE_SHARE = 0.62f
