package com.prateek.taro.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cafe.adriel.voyager.core.screen.Screen
import com.prateek.taro.R
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.foundation.layout.width
import java.time.format.DateTimeFormatter
import java.time.YearMonth
import com.prateek.taro.ui.theme.TaroColors
import com.prateek.taro.ui.components.ChoiceMenu
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.Spacer
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.AnimatedVisibility
import androidx.annotation.StringRes
import com.prateek.taro.energy.DietGoal
import com.prateek.taro.energy.TrendPoint
import com.prateek.taro.energy.WeightJournal
import com.prateek.taro.energy.WeightTrend
import com.prateek.taro.ui.components.BentoNote
import com.prateek.taro.ui.components.BentoTile
import com.prateek.taro.ui.components.BentoValue
import com.prateek.taro.ui.components.CardStats
import com.prateek.taro.ui.components.ChangeOrRemove
import com.prateek.taro.ui.components.EditRow
import com.prateek.taro.ui.components.Fact
import com.prateek.taro.ui.components.IconDisc
import com.prateek.taro.ui.components.LinkText
import com.prateek.taro.ui.components.LocalToast
import com.prateek.taro.ui.components.Panel
import com.prateek.taro.ui.components.RowDivider
import com.prateek.taro.ui.components.SectionLabel
import com.prateek.taro.ui.components.SwitchRow
import com.prateek.taro.ui.components.TaroDialog
import com.prateek.taro.ui.components.TextTabs
import com.prateek.taro.ui.components.TimeRow
import com.prateek.taro.ui.components.ToastKind
import com.prateek.taro.ui.components.dayLabel
import com.prateek.taro.ui.components.infoOf
import com.prateek.taro.ui.theme.TaroTheme
import com.prateek.taro.util.AppPreferences
import com.prateek.taro.util.Util
import com.prateek.taro.util.WeightReminder
import com.prateek.taro.util.WeightReminderScheduler
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Calendar
import java.util.Date
import java.util.Locale

object WeightScreen : Screen {
    @Composable
    override fun Content() {
        WeightContent()
    }
}

private val CALENDAR_DAYS = listOf(
    Calendar.MONDAY to DayOfWeek.MONDAY,
    Calendar.TUESDAY to DayOfWeek.TUESDAY,
    Calendar.WEDNESDAY to DayOfWeek.WEDNESDAY,
    Calendar.THURSDAY to DayOfWeek.THURSDAY,
    Calendar.FRIDAY to DayOfWeek.FRIDAY,
    Calendar.SATURDAY to DayOfWeek.SATURDAY,
    Calendar.SUNDAY to DayOfWeek.SUNDAY,
)
private const val CHART_ASPECT = 1.7f
private const val MONTH_STEP = 7
private const val RANKED_STEP = 10
private const val CHANGE_EPSILON = 0.05

private fun kg(value: Double) = "%.1f".format(Locale.getDefault(), Util.kgToDisplay(value))
private const val DAY_LETTER_ALPHA = 0.22f
private const val LETTER_SHARE = 1.5f

@Composable
private fun WeightContent() {
    val context = LocalContext.current
    val toast = LocalToast.current
    val colors = TaroTheme.colors
    val spacing = TaroTheme.spacing
    val quickLog = rememberQuickLog()
    var range by rememberSaveable { mutableStateOf(TrendRange.QUARTER) }
    var editing by remember { mutableStateOf<TrendPoint?>(null) }
    var editingReminder by remember { mutableStateOf(false) }
    var open by remember { mutableStateOf<String?>(null) }
    var sort by rememberSaveable { mutableStateOf(WeighSort.NEWEST) }
    var ranked by rememberSaveable { mutableStateOf(RANKED_STEP) }
    var openMonths by remember { mutableStateOf<Set<YearMonth>?>(null) }
    var shownPerMonth by remember { mutableStateOf(mapOf<YearMonth, Int>()) }

    val dataVersion = rememberDataVersion()
    val raw = rememberRefreshed(dataVersion) { WeightJournal.points(context) }
    val insights by rememberBodyInsights()
    val allPoints = insights?.model.tissueTrend(raw)
    val calorieGoal by AppPreferences.calorieGoalFlow().collectAsStateWithLifecycle(AppPreferences.calorieGoal)
    val reminder by AppPreferences.weightReminderFlow().collectAsStateWithLifecycle(AppPreferences.weightReminder)
    val today = Util.logicalToday()
    val latest = allPoints.lastOrNull()
    val lightest = allPoints.minByOrNull { it.kg }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        AppOverflowMenu(back = true, title = stringResource(R.string.weight_title), actions = quickLogActions(quickLog, today))
        Column(
            verticalArrangement = Arrangement.spacedBy(spacing.gap),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = spacing.loose, end = spacing.loose, bottom = spacing.loose),
        ) {
            BentoTile(colors.weight, label = stringResource(R.string.energy_weight_trend), tinted = true, modifier = Modifier.fillMaxWidth()) {
                if (latest == null) {
                    BentoNote(stringResource(R.string.weight_empty))
                    LinkText(stringResource(R.string.weight_log), colors.weight, onClick = { quickLog.weight = true }, icon = R.drawable.ic_add)
                    return@BentoTile
                }
                Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.fillMaxWidth()) {
                    BentoValue(
                        "%.1f".format(Locale.getDefault(), Util.kgToDisplay(latest.trend)),
                        MaterialTheme.colorScheme.onSurface,
                        Modifier.weight(1f),
                        unit = Util.weightUnit(),
                    )
                    weekChange(allPoints)?.let {
                        Text(
                            stringResource(R.string.weight_week_chip, Util.formatWeightChange(it)),
                            style = TaroTheme.text.meterValue,
                            color = colors.weight,
                            modifier = Modifier.padding(bottom = spacing.tight),
                        )
                    }
                }
                PaceMessage(
                    assessment = WeightTrend.assess(
                        WeightTrend.weeklyRate(allPoints),
                        calorieGoal?.goal,
                        calorieGoal?.adjustment ?: 0,
                        latest.trend,
                    ),
                    goal = calorieGoal?.goal,
                    modifier = Modifier.padding(top = spacing.tight),
                )
            }

            if (latest != null) {
                Panel {
                    TextTabs(
                        options = TrendRange.entries.map { it to stringResource(it.label) },
                        selected = range,
                        onSelect = { range = it },
                        color = colors.weight,
                    )
                    WeightCourse(allPoints, insights?.model, range.days, CHART_ASPECT)
                    val shown = allPoints.filter { !it.date.isBefore(today.minusDays(range.days.toLong())) }
                    if (shown.isNotEmpty()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(top = spacing.gap)) {
                            val style = TaroTheme.text.factCompact
                            Fact(
                                Util.formatWeightChange(shown.last().trend - shown.first().trend),
                                stringResource(R.string.weight_range_change),
                                colors.weight,
                                Modifier.weight(1f),
                                style = style,
                            )
                            Fact(Util.formatWeight(shown.minOf { it.kg }), stringResource(R.string.weight_lowest), MaterialTheme.colorScheme.onSurface, Modifier.weight(1f), style = style)
                            Fact(
                                Util.formatWeightChange(latest.kg - latest.trend),
                                stringResource(R.string.weight_water),
                                PROTEIN_BLUE,
                                Modifier.weight(1f),
                                info = infoOf(R.string.weight_water, R.string.info_weight_water),
                                style = style,
                            )
                            Fact(shown.size.toString(), stringResource(R.string.weight_count), MaterialTheme.colorScheme.onSurface, Modifier.weight(1f), style = style)
                        }
                    }
                }
            }

            SectionLabel(stringResource(R.string.weight_reminder_section))
            Panel {
                EditRow(
                    icon = R.drawable.ic_notification,
                    color = colors.special,
                    label = stringResource(R.string.weight_reminder),
                    value = reminderText(reminder),
                    onClick = { editingReminder = true },
                )
            }

            if (allPoints.isNotEmpty()) {
                SectionLabel(
                    text = stringResource(R.string.weight_entries),
                    action = {
                        ChoiceMenu(
                            options = WeighSort.entries.map { it to stringResource(it.label) },
                            selected = sort,
                            onSelect = {
                                sort = it
                                ranked = RANKED_STEP
                                open = null
                            },
                            color = colors.weight,
                        )
                    },
                )
                val previous = remember(allPoints) { allPoints.zipWithNext { before, after -> after.date to before }.toMap() }
                val row: @Composable (TrendPoint, Int?) -> Unit = { point, rank ->
                    val key = point.date.toString()
                    WeighInRow(
                        point = point,
                        previous = previous[point.date],
                        goal = calorieGoal?.goal,
                        rank = rank,
                        lightest = rank == null && point == lightest,
                        expanded = open == key,
                        onClick = { open = if (open == key) null else key },
                        onChange = { editing = point },
                        onRemove = {
                            WeightJournal.delete(context, key)
                            open = null
                            toast.show(context.getString(R.string.weight_deleted), ToastKind.INFO)
                        },
                    )
                }
                if (sort == WeighSort.NEWEST || sort == WeighSort.OLDEST) {
                    val months = remember(allPoints) { allPoints.groupBy { YearMonth.from(it.date) } }
                    val keys = months.keys.sorted().let { if (sort == WeighSort.NEWEST) it.reversed() else it }
                    val latestMonth = months.keys.max()
                    val opened = openMonths ?: setOfNotNull(
                        latestMonth,
                        latestMonth.minusMonths(1).takeIf { (months[latestMonth]?.size ?: 0) < MONTH_STEP },
                    )
                    keys.forEach { month ->
                        val entries = months.getValue(month).let { if (sort == WeighSort.NEWEST) it.asReversed() else it }
                        val before = months[month.minusMonths(1)]
                        MonthGroup(
                            month = month,
                            entries = entries,
                            change = before?.let { entries.map { it.kg }.average() - it.map { it.kg }.average() },
                            goal = calorieGoal?.goal,
                            expanded = month in opened,
                            shown = shownPerMonth[month] ?: MONTH_STEP,
                            onToggle = { openMonths = if (month in opened) opened - month else opened + month },
                            onMore = { shownPerMonth = shownPerMonth + (month to (shownPerMonth[month] ?: MONTH_STEP) + MONTH_STEP) },
                            row = row,
                        )
                    }
                } else {
                    val sorted = remember(allPoints, sort) {
                        when (sort) {
                            WeighSort.LIGHTEST -> allPoints.sortedBy { it.kg }
                            WeighSort.HEAVIEST -> allPoints.sortedByDescending { it.kg }
                            else -> allPoints.filter { previous[it.date] != null }.sortedByDescending { kotlin.math.abs(it.kg - previous.getValue(it.date).kg) }
                        }
                    }
                    BentoNote(stringResource(sort.note), Modifier.padding(horizontal = spacing.gap))
                    Panel {
                        sorted.take(ranked).forEachIndexed { index, point ->
                            if (index > 0) RowDivider()
                            row(point, index + 1)
                        }
                        if (sorted.size > ranked) {
                            ShowMore(minOf(RANKED_STEP, sorted.size - ranked), colors.weight) { ranked += RANKED_STEP }
                        }
                    }
                }
            }
        }
    }

    QuickLogDialogs(quickLog, today)
    editing?.let { point ->
        LogWeightDialog(
            title = stringResource(R.string.weight_dialog_edit_title, dayLabel(point.date, today)),
            initialKg = point.kg,
            initialDate = point.date,
            onSave = { kg, date ->
                WeightJournal.move(context, point.date.toString(), date.toString(), kg)
                editing = null
                toast.show(context.getString(R.string.weight_saved), ToastKind.SUCCESS)
            },
            onDismiss = { editing = null },
        )
    }
    if (editingReminder) {
        ReminderDialog(
            initial = reminder,
            onSave = {
                AppPreferences.weightReminder = it
                WeightReminderScheduler.schedule(context)
                editingReminder = false
            },
            onDismiss = { editingReminder = false },
        )
    }
}

private enum class WeighSort(@StringRes val label: Int, @StringRes val note: Int) {
    NEWEST(R.string.weight_sort_newest, R.string.weight_sort_newest),
    OLDEST(R.string.weight_sort_oldest, R.string.weight_sort_oldest),
    LIGHTEST(R.string.weight_sort_lightest, R.string.weight_ranked_lightest),
    HEAVIEST(R.string.weight_sort_heaviest, R.string.weight_ranked_heaviest),
    JUMPS(R.string.weight_sort_jumps, R.string.weight_ranked_jumps),
}

private fun changeColor(change: Double, goal: DietGoal?, colors: TaroColors): Color = when {
    kotlin.math.abs(change) < CHANGE_EPSILON -> colors.accent
    (change < 0) == (goal != DietGoal.BULK) -> colors.goal
    else -> colors.flame
}

@Composable
private fun MonthGroup(
    month: YearMonth,
    entries: List<TrendPoint>,
    change: Double?,
    goal: DietGoal?,
    expanded: Boolean,
    shown: Int,
    onToggle: () -> Unit,
    onMore: () -> Unit,
    row: @Composable (TrendPoint, Int?) -> Unit,
) {
    val colors = TaroTheme.colors
    val spacing = TaroTheme.spacing
    val type = TaroTheme.text
    val turn by animateFloatAsState(if (expanded) 90f else 0f, label = "month")
    val iconSize = with(LocalDensity.current) { type.meterValue.lineHeight.toDp() }
    val name = remember(month) {
        val pattern = if (month.year == Util.logicalToday().year) "LLLL" else "LLLL yyyy"
        month.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault())).replaceFirstChar { it.titlecase(Locale.getDefault()) }
    }
    Panel {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(spacing.gap))
                .clickable(onClick = onToggle)
                .padding(horizontal = spacing.tight, vertical = spacing.gap),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(name, style = type.title, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    pluralStringResource(R.plurals.weight_month_note, entries.size, entries.size, Util.formatWeight(entries.map { it.kg }.average())),
                    style = type.note,
                    color = colors.accent,
                )
            }
            Text(
                text = when {
                    change == null -> stringResource(R.string.weight_month_first)
                    kotlin.math.abs(change) < CHANGE_EPSILON -> stringResource(R.string.weight_month_steady)
                    change < 0 -> stringResource(R.string.weight_month_down, Util.formatWeight(-change))
                    else -> stringResource(R.string.weight_month_up, Util.formatWeight(change))
                },
                style = type.meterValue,
                color = change?.let { changeColor(it, goal, colors) } ?: colors.accent,
                modifier = Modifier.padding(start = spacing.gap),
            )
            Icon(
                painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier
                    .padding(start = spacing.tight)
                    .size(iconSize)
                    .graphicsLayer { rotationZ = turn },
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column {
                entries.take(shown).forEach { point ->
                    RowDivider()
                    row(point, null)
                }
                if (entries.size > shown) {
                    RowDivider()
                    ShowMore(minOf(MONTH_STEP, entries.size - shown), colors.weight, onMore)
                }
            }
        }
    }
}

@Composable
private fun ShowMore(count: Int, color: Color, onClick: () -> Unit) {
    val spacing = TaroTheme.spacing
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(spacing.gap))
            .clickable(onClick = onClick)
            .padding(vertical = spacing.gap),
    ) {
        Text(pluralStringResource(R.plurals.weight_show_more, count, count), style = TaroTheme.text.meterValue, color = color)
    }
}

@Composable
private fun WeighInRow(
    point: TrendPoint,
    previous: TrendPoint?,
    goal: DietGoal?,
    rank: Int?,
    lightest: Boolean,
    expanded: Boolean,
    onClick: () -> Unit,
    onChange: () -> Unit,
    onRemove: () -> Unit,
) {
    val colors = TaroTheme.colors
    val spacing = TaroTheme.spacing
    val type = TaroTheme.text
    val change = previous?.let { point.kg - it.kg }
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val changeWidth = with(density) { measurer.measure("↓ 00.0", type.note).size.width.toDp() }
    val kgWidth = with(density) { measurer.measure("000.0", type.meterValue).size.width.toDp() }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(spacing.gap))
            .clickable(onClick = onClick)
            .padding(horizontal = spacing.tight, vertical = spacing.gap),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                rank?.let {
                    Text(it.toString(), style = type.note, color = colors.accent, modifier = Modifier.padding(end = spacing.gap))
                }
                Text(
                    dayLabel(point.date, Util.logicalToday()),
                    style = type.meterLabel,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (lightest) {
                    Text(
                        stringResource(R.string.weight_lightest).uppercase(),
                        style = type.axis,
                        color = colors.special,
                        maxLines = 1,
                        modifier = Modifier.padding(start = spacing.tight),
                    )
                }
            }
            Text(
                text = when {
                    change == null -> ""
                    kotlin.math.abs(change) < CHANGE_EPSILON -> "="
                    change < 0 -> "↓ " + kg(-change)
                    else -> "↑ " + kg(change)
                },
                style = type.note,
                color = change?.let { changeColor(it, goal, colors) } ?: colors.accent,
                textAlign = TextAlign.End,
                maxLines = 1,
                modifier = Modifier
                    .padding(start = spacing.gap)
                    .width(changeWidth),
            )
            Text(
                kg(point.kg),
                style = type.meterValue,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                maxLines = 1,
                modifier = Modifier
                    .padding(start = spacing.loose)
                    .width(kgWidth),
            )
        }
        if (expanded) {
            CardStats(
                listOf(
                    Triple(MaterialTheme.colorScheme.onSurface, Util.formatWeight(point.kg), stringResource(R.string.weight_scale)),
                    Triple(colors.weight, Util.formatWeight(point.trend), stringResource(R.string.energy_weight_trend).lowercase()),
                    Triple(PROTEIN_BLUE, Util.formatWeightChange(point.kg - point.trend), stringResource(R.string.weight_water).lowercase()),
                )
            )
        }
        ChangeOrRemove(expanded, onChange, onRemove)
    }
}

@Composable
private fun reminderText(reminder: WeightReminder): String {
    if (!reminder.enabled) return stringResource(R.string.weight_reminder_off)
    val context = LocalContext.current
    val time = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, reminder.minuteOfDay / 60)
        set(Calendar.MINUTE, reminder.minuteOfDay % 60)
    }
    val clock = android.text.format.DateFormat.getTimeFormat(context).format(Date(time.timeInMillis))
    if (!reminder.weekly) return stringResource(R.string.weight_reminder_daily_at, clock)
    val day = CALENDAR_DAYS.firstOrNull { it.first == reminder.dayOfWeek }?.second?.getDisplayName(TextStyle.FULL, Locale.getDefault()).orEmpty()
    return stringResource(R.string.weight_reminder_weekly_at, day, clock)
}

@Composable
private fun ReminderDialog(initial: WeightReminder, onSave: (WeightReminder) -> Unit, onDismiss: () -> Unit) {
    var draft by remember { mutableStateOf(initial) }
    val colors = TaroTheme.colors
    val spacing = TaroTheme.spacing
    val type = TaroTheme.text
    TaroDialog(
        title = stringResource(R.string.weight_reminder),
        onDismiss = onDismiss,
        confirmText = stringResource(R.string.action_save),
        onConfirm = { onSave(draft) },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.gap)) {
            SwitchRow(text = stringResource(R.string.weight_remind_me), checked = draft.enabled, onCheckedChange = { draft = draft.copy(enabled = it) })
            if (draft.enabled) {
                TextTabs(
                    options = listOf(false to stringResource(R.string.weight_reminder_daily), true to stringResource(R.string.weight_reminder_weekly)),
                    selected = draft.weekly,
                    onSelect = { draft = draft.copy(weekly = it) },
                    color = colors.weight,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
                if (draft.weekly) {
                    val letter = with(LocalDensity.current) { type.title.lineHeight.toDp() } * LETTER_SHARE
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        CALENDAR_DAYS.forEach { (calendarDay, day) ->
                            val on = draft.dayOfWeek == calendarDay
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(letter)
                                    .clip(CircleShape)
                                    .background(if (on) colors.weight.copy(alpha = DAY_LETTER_ALPHA) else Color.Transparent)
                                    .clickable { draft = draft.copy(dayOfWeek = calendarDay) },
                            ) {
                                Text(
                                    day.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                                    style = type.title,
                                    color = if (on) MaterialTheme.colorScheme.onSurface else colors.accent,
                                )
                            }
                        }
                    }
                }
                TimeRow(label = stringResource(R.string.weight_reminder_time), minuteOfDay = draft.minuteOfDay, onChange = { draft = draft.copy(minuteOfDay = it) })
                Text(stringResource(R.string.weight_reminder_hint), style = type.note, color = colors.accent)
            }
        }
    }
}
