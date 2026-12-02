package com.prateek.taro.ui

import androidx.compose.ui.focus.FocusRequester
import com.prateek.taro.ui.components.FactField
import com.prateek.taro.ui.components.ValueField
import androidx.compose.ui.res.pluralStringResource
import com.prateek.taro.food.FoodEdits
import com.prateek.taro.food.EditScope
import kotlin.math.abs
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.prateek.taro.ui.components.cornerGlow
import com.prateek.taro.ui.theme.TaroMotion
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.text.style.TextAlign
import com.prateek.taro.food.Macros
import com.prateek.taro.ui.components.IconTile
import com.prateek.taro.ui.components.IconTileGrid
import com.prateek.taro.ui.components.StepperField
import com.prateek.taro.ui.components.WhenDialog
import com.prateek.taro.ui.components.TextTabs
import com.prateek.taro.ui.components.StackBar
import com.prateek.taro.ui.components.BentoTile
import com.prateek.taro.ui.components.BentoValue
import com.prateek.taro.ui.components.BentoNote
import com.prateek.taro.ui.components.Fact
import com.prateek.taro.ui.components.RowDivider
import com.prateek.taro.ui.components.dayLabel
import com.prateek.taro.food.FoodUnit
import com.prateek.taro.food.Units
import kotlinx.coroutines.delay
import androidx.compose.runtime.produceState
import com.prateek.taro.food.LabelScanner
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.compose.rememberLauncherForActivityResult
import android.net.Uri
import com.prateek.taro.ui.components.TimePickerDialog
import com.prateek.taro.ui.components.infoOf
import java.util.Date
import com.prateek.taro.util.DayClock
import com.prateek.taro.ui.components.TimeRow
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.zIndex
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.key
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prateek.taro.util.AppPreferences
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.prateek.taro.R
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.animation.core.animateFloatAsState
import com.prateek.taro.ui.components.NameDialog
import androidx.compose.foundation.layout.Spacer
import com.prateek.taro.ui.components.LinkText
import com.prateek.taro.ui.components.ReorderColumn
import androidx.compose.runtime.mutableDoubleStateOf
import com.prateek.taro.ui.components.TitleField
import com.prateek.taro.ui.components.IconDisc
import androidx.compose.ui.unit.Dp
import androidx.compose.animation.AnimatedVisibility
import com.prateek.taro.data.CustomFood
import com.prateek.taro.data.FoodLog
import com.prateek.taro.food.FoodCatalog
import com.prateek.taro.food.FoodItem
import com.prateek.taro.food.MealSlot
import com.prateek.taro.food.Meals
import com.prateek.taro.food.Recipes
import com.prateek.taro.food.Ingredient
import com.prateek.taro.food.Portion
import com.prateek.taro.ui.components.LocalToast
import com.prateek.taro.ui.components.NumberField
import com.prateek.taro.ui.components.Panel
import com.prateek.taro.ui.components.PrimaryButton
import com.prateek.taro.ui.components.SecondaryButton
import com.prateek.taro.ui.components.SectionLabel
import com.prateek.taro.ui.components.TaroDialog
import com.prateek.taro.ui.components.TaroTextField
import com.prateek.taro.ui.components.ToastKind
import com.prateek.taro.ui.theme.TaroTheme
import com.prateek.taro.util.Database
import com.prateek.taro.util.Util
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.util.Locale
import kotlin.math.roundToInt

val PROTEIN_BLUE = Color(0xFF4FC3F7)
val CARB_VIOLET = Color(0xFFB39DFF)
val FAT_CORAL = Color(0xFFFF8A65)

private const val SEPARATE_TIME_MS = 15 * 60_000L
private const val SEARCH_DELAY_MS = 120L
private const val HISTORY_LOGS = 400
private const val USUAL_COUNT = 6
private const val RECENT_COUNT = 8
private const val PAST_MEAL_DAYS = 14L
private const val PAST_MEAL_COUNT = 4
private const val SAVED_MEAL_NAME = 40
private const val UNWEIGHED_GRAMS = 100.0
private const val ACTION_COLUMNS = 3
private const val TRAY_ROOM = 6
private const val ADD_DISC_SHARE = 1.6f
private const val ADD_DISC_ALPHA = 0.18f
private const val ADDED_FLASH_MS = 1800L
private const val COUNT_BUMP = 1.3f
private const val TRAY_BORDER_ALPHA = 0.7f
private const val FLOAT_RISE_SHARE = 2.2f
private const val BASE_STEP = 10.0
private const val UNIT_STEP = 0.5

data class FoodTotals(val kcal: Double, val protein: Double, val carbs: Double = 0.0, val fat: Double = 0.0)

fun List<FoodLog>.totals() = FoodTotals(sumOf { it.kcal }, sumOf { it.protein }, sumOf { it.carbs ?: 0.0 }, sumOf { it.fat ?: 0.0 })

internal fun number(value: Double) = Util.formatSteps(value.roundToInt())

internal fun grams(value: Double) = "%.0f g".format(Locale.getDefault(), value)

@Composable
fun MealsSection(
    date: LocalDate,
    meals: List<MealSlot>,
    logs: List<FoodLog>,
    onAdd: (String) -> Unit,
    onEdit: (FoodLog) -> Unit,
    onDelete: (FoodLog) -> Unit,
    extraAction: (@Composable () -> Unit)? = null,
) {
    var managing by remember { mutableStateOf(false) }
    var open by remember(date) { mutableStateOf(setOf<String>()) }
    var retiming by remember { mutableStateOf<List<FoodLog>?>(null) }
    val context = LocalContext.current
    val timeFormat = remember { android.text.format.DateFormat.getTimeFormat(context) }
    val known = meals.map { it.key }.toSet()
    val orphans = logs.filter { it.meal !in known }
    val orders by AppPreferences.mealOrdersFlow().collectAsStateWithLifecycle(AppPreferences.mealOrders)
    val arranged = orders.arrange(meals, date)
    val shown = arranged.filter { meal -> meal.plannedOn(date) || logs.any { it.meal == meal.key } }
    val groups = shown + listOfNotNull(orphans.takeIf { it.isNotEmpty() }?.let { MealSlot("", stringResource(R.string.meal_other)) })
    SectionLabel(
        text = stringResource(R.string.food_meals),
        info = infoOf(R.string.info_meals_title, R.string.info_meals),
    )
    val type = TaroTheme.text
    val spacing = TaroTheme.spacing
    val colors = TaroTheme.colors
    val iconSize = with(LocalDensity.current) { type.note.lineHeight.toDp() }
    val trailing = LocalMinimumInteractiveComponentSize.current
    Panel {
        groups.forEachIndexed { index, meal ->
            val entries = if (meal.key.isEmpty()) orphans else logs.filter { it.meal == meal.key }
            val start = entries.minOfOrNull { it.loggedAt }
            val expanded = meal.key in open && entries.isNotEmpty()
            if (index > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.tight)
                        .height(Dp.Hairline)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = DIVIDER_ALPHA)),
                )
            }
            val shade by animateColorAsState(
                if (expanded) MaterialTheme.colorScheme.onSurface.copy(alpha = OPEN_MEAL_ALPHA) else Color.Transparent,
                label = "meal",
            )
            val turn by animateFloatAsState(if (expanded) 90f else 0f, label = "chevron")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = spacing.hair)
                    .clip(RoundedCornerShape(spacing.loose))
                    .background(shade),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = entries.isNotEmpty() || meal.key.isNotEmpty()) {
                            if (entries.isEmpty()) onAdd(meal.key) else open = if (expanded) open - meal.key else open + meal.key
                        }
                        .padding(start = spacing.gap, top = spacing.gap, bottom = spacing.gap),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = meal.name,
                            style = type.title,
                            color = if (entries.isEmpty()) colors.accent else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (expanded && start != null) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = spacing.hair)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(spacing.tight))
                                        .clickable { retiming = entries }
                                        .padding(end = spacing.tight),
                                ) {
                                    Icon(painterResource(R.drawable.ic_schedule), contentDescription = stringResource(R.string.meal_time), tint = colors.special, modifier = Modifier.padding(end = spacing.hair).size(iconSize))
                                    Text(timeFormat.format(Date(start)), style = type.note, color = colors.special, maxLines = 1)
                                    Icon(painterResource(R.drawable.ic_edit), contentDescription = null, tint = colors.special, modifier = Modifier.padding(start = spacing.hair).size(iconSize * EDIT_ICON_SHARE))
                                }
                                Text(
                                    text = "· " + pluralStringResource(R.plurals.meal_items, entries.size, entries.size),
                                    style = type.note,
                                    color = colors.accent,
                                    maxLines = 1,
                                )
                            }
                        } else {
                            Text(
                                text = if (start == null) {
                                    stringResource(R.string.meal_usually, timeFormat.format(Date(Util.momentOf(date, Meals.usualMinute(meal)))))
                                } else {
                                    (listOf(timeFormat.format(Date(start))) + entries.joinToString(", ") { it.name }).joinToString(" · ")
                                },
                                style = type.note,
                                color = colors.accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = spacing.hair),
                            )
                        }
                    }
                    if (entries.isNotEmpty()) {
                        Text(
                            text = number(entries.totals().kcal),
                            style = type.title,
                            color = if (expanded) colors.special else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(start = spacing.gap),
                        )
                    }
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(trailing)) {
                        if (entries.isEmpty()) {
                            if (meal.key.isNotEmpty()) AddCircle(stringResource(R.string.food_add_to, meal.name), iconSize)
                        } else {
                            Icon(
                                painterResource(R.drawable.ic_chevron_right),
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier
                                    .size(iconSize)
                                    .graphicsLayer { rotationZ = turn },
                            )
                        }
                    }
                }
                AnimatedVisibility(visible = expanded) {
                    Column(modifier = Modifier.padding(bottom = spacing.tight)) {
                        entries.forEachIndexed { i, log ->
                            if (i > 0) RowDivider(Modifier.padding(horizontal = spacing.gap))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onEdit(log) }
                                    .padding(start = spacing.gap, top = spacing.gap, bottom = spacing.gap),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(log.name, style = type.meterLabel, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    val ownTime = timeFormat.format(Date(log.loggedAt)).takeIf { start != null && log.loggedAt - start >= SEPARATE_TIME_MS }
                                    Text(
                                        text = (listOfNotNull(ownTime, log.amount, log.grams?.let { Units.format(it, log.unit) }).distinct() + stringResource(R.string.food_protein_short, number(log.protein))).joinToString(" · "),
                                        style = type.note,
                                        color = colors.accent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Text(number(log.kcal), style = type.meterValue, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(start = spacing.gap))
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(trailing)
                                        .clip(CircleShape)
                                        .clickable { onDelete(log) },
                                ) {
                                    Icon(painterResource(R.drawable.ic_close), contentDescription = stringResource(R.string.food_delete, log.name), tint = colors.accent, modifier = Modifier.size(iconSize))
                                }
                            }
                        }
                        if (meal.key.isNotEmpty()) {
                            RowDivider(Modifier.padding(horizontal = spacing.gap))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onAdd(meal.key) }
                                    .padding(horizontal = spacing.gap, vertical = spacing.gap),
                            ) {
                                Icon(painterResource(R.drawable.ic_add), contentDescription = null, tint = colors.special, modifier = Modifier.padding(end = spacing.tight).size(iconSize))
                                Text(stringResource(R.string.food_add_more), style = type.meterValue, color = colors.special, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.tight, vertical = spacing.hair),
        ) {
            LinkText(
                text = stringResource(R.string.meal_edit_all),
                color = colors.accent,
                onClick = { managing = true },
                icon = R.drawable.ic_edit,
            )
            Spacer(Modifier.weight(1f))
            extraAction?.invoke()
        }
    }

    retiming?.let { entries ->
        val first = entries.minOf { it.loggedAt }
        TimePickerDialog(
            title = stringResource(R.string.meal_time),
            initialHour = DayClock.minuteOfDay(first) / 60,
            initialMinute = DayClock.minuteOfDay(first) % 60,
            is24Hour = android.text.format.DateFormat.is24HourFormat(context),
            onConfirm = { hour, minute ->
                val shift = Util.momentOf(date, hour * 60 + minute) - first
                Database.getInstance(context).updateFoods(entries.map { it.copy(loggedAt = it.loggedAt + shift) })
                retiming = null
            },
            onDismiss = { retiming = null },
        )
    }

    if (managing) {
        ManageMealsDialog(
            meals = arranged,
            date = date,
            onSave = { list ->
                val edited = list.associateBy { it.key }
                val saved = meals.mapNotNull { edited[it.key] } + list.filter { meal -> meals.none { it.key == meal.key } }
                AppPreferences.saveMeals(saved)
                val keys = list.map { it.key }
                if (orders.arrange(saved, date).map { it.key } != keys) AppPreferences.saveMealOrder(date, keys, meals.map { it.key })
                managing = false
            },
            onDismiss = { managing = false },
        )
    }
}

@Composable
private fun AddCircle(description: String, iconSize: Dp) {
    val color = TaroTheme.colors.special
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .padding(start = TaroTheme.spacing.gap)
            .clip(CircleShape)
            .background(color)
            .padding(TaroTheme.spacing.tight + TaroTheme.spacing.hair),
    ) {
        Icon(painterResource(R.drawable.ic_add), contentDescription = description, tint = MaterialTheme.colorScheme.background, modifier = Modifier.size(iconSize))
    }
}

private const val DIVIDER_ALPHA = 0.08f

@Composable
private fun ManageMealsDialog(meals: List<MealSlot>, date: LocalDate, onSave: (List<MealSlot>) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val day = date.toString()
    val used = remember { Database.getInstance(context).usedMealKeys() }
    var list by remember { mutableStateOf(meals.filter { it.plannedOn(date) || it.key in used }) }
    var naming by remember { mutableStateOf<MealSlot?>(null) }
    val colors = TaroTheme.colors
    val spacing = TaroTheme.spacing
    val type = TaroTheme.text
    val density = LocalDensity.current
    val line = with(density) { type.title.lineHeight.toDp() }
    val linkLine = with(density) { type.meterValue.lineHeight.toDp() } + spacing.tight * 2
    val rowHeight = line + linkLine + spacing.tight * 2

    fun move(from: Int, to: Int) {
        list = list.toMutableList().apply { add(to, removeAt(from)) }
    }

    TaroDialog(
        title = stringResource(R.string.meal_edit_all),
        onDismiss = onDismiss,
        confirmText = stringResource(R.string.action_save),
        onConfirm = { onSave(list) },
    ) {
        Column {
            ReorderColumn(list, { it.key }, rowHeight, stringResource(R.string.meal_drag), ::move) { meal ->
                val planned = meal.plannedOn(date)
                fun change(updated: MealSlot) {
                    list = list.map { if (it.key == meal.key) updated else it }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = meal.name,
                        style = type.title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (planned) MaterialTheme.colorScheme.onSurface else colors.accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(spacing.tight))
                            .clickable { naming = meal },
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.gap), modifier = Modifier.height(linkLine)) {
                        Text(
                            text = stringResource(
                                when {
                                    meal.daily -> R.string.meal_every_day
                                    planned -> R.string.meal_this_day
                                    else -> R.string.meal_not_this_day
                                }
                            ),
                            style = type.note,
                            color = colors.accent,
                            maxLines = 1,
                        )
                        if (!planned) LinkText(stringResource(R.string.meal_show_today), colors.goal, onClick = { change(meal.copy(days = meal.days + day)) })
                        if (!meal.daily) LinkText(stringResource(R.string.meal_every_day), colors.goal, onClick = { change(meal.copy(daily = true, days = emptySet())) })
                    }
                }
                if (if (meal.daily) list.count { it.daily } > 1 else day in meal.days) {
                    IconButton(onClick = {
                        if (meal.key in used) {
                            change(if (meal.daily) meal.copy(daily = false) else meal.copy(days = meal.days - day))
                        } else {
                            list = list.filterNot { it.key == meal.key }
                        }
                    }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_delete),
                            contentDescription = stringResource(R.string.meal_delete_named, meal.name),
                            tint = colors.accent,
                            modifier = Modifier.size(line),
                        )
                    }
                }
            }
            LinkText(
                text = stringResource(R.string.meal_add),
                color = colors.goal,
                icon = R.drawable.ic_add,
                onClick = { naming = MealSlot(Meals.newKey(), "") },
                modifier = Modifier.padding(top = spacing.tight),
            )
            Text(
                text = stringResource(R.string.meal_order_hint) + " " + stringResource(R.string.meal_delete_hint),
                style = type.note,
                color = colors.accent,
                modifier = Modifier.padding(top = spacing.gap),
            )
        }
    }

    naming?.let { meal ->
        MealDialog(
            title = stringResource(if (meal.name.isEmpty()) R.string.meal_add else R.string.meal_rename),
            initial = meal.name,
            daily = if (meal.daily) true else if (day in meal.days) false else null,
            canLeaveDaily = !meal.daily || list.none { it.key == meal.key } || list.count { it.daily } > 1,
            onSave = { name, daily ->
                val saved = when (daily) {
                    true -> meal.copy(name = name, daily = true, days = emptySet())
                    false -> meal.copy(name = name, daily = false, days = meal.days + day)
                    null -> meal.copy(name = name)
                }
                list = if (list.any { it.key == meal.key }) list.map { if (it.key == meal.key) saved else it } else list + saved
                naming = null
            },
            onDismiss = { naming = null },
        )
    }
}

@Composable
private fun MealDialog(
    title: String,
    initial: String,
    daily: Boolean?,
    canLeaveDaily: Boolean,
    onSave: (String, Boolean?) -> Unit,
    onDismiss: () -> Unit,
) {
    var shows by remember { mutableStateOf(daily) }
    NameDialog(
        title = title,
        label = stringResource(R.string.meal_name),
        initial = initial,
        maxLength = Meals.MAX_NAME,
        clean = Meals::cleanName,
        onSave = { onSave(it, shows) },
        onDismiss = onDismiss,
    ) {
        if (canLeaveDaily) {
            TextTabs<Boolean?>(
                options = listOf(true to stringResource(R.string.meal_every_day), false to stringResource(R.string.meal_this_day)),
                selected = shows,
                onSelect = { shows = it },
                color = TaroTheme.colors.goal,
                modifier = Modifier.padding(top = TaroTheme.spacing.gap),
            )
            Text(
                text = stringResource(if (shows == true) R.string.meal_every_day_hint else R.string.meal_this_day_hint),
                style = TaroTheme.text.note,
                color = TaroTheme.colors.accent,
                modifier = Modifier.padding(top = TaroTheme.spacing.tight),
            )
        }
    }
}

class AddFoodScreen(private val date: LocalDate, private val meal: String) : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        AddFoodContent(date, meal, onDone = { navigator.pop() })
    }
}

private sealed interface FoodDialog {
    data class Amount(val item: FoodItem, val grams: Double? = null) : FoodDialog
    data class QuickFrom(val log: FoodLog) : FoodDialog
    data object Quick : FoodDialog
    data object Create : FoodDialog
    data class EditCustom(val food: CustomFood) : FoodDialog
    data class PastEntries(val food: CustomFood, val count: Int) : FoodDialog
    data class NameMeal(val logs: List<FoodLog>) : FoodDialog
}

@Composable
private fun AddFoodContent(initialDate: LocalDate, initialMeal: String, onDone: () -> Unit) {
    val context = LocalContext.current
    val navigator = LocalNavigator.currentOrThrow
    val toast = LocalToast.current
    var date by remember { mutableStateOf(initialDate) }
    var meal by remember { mutableStateOf(initialMeal) }
    var minute by remember { mutableIntStateOf(DayClock.minuteOfDay(System.currentTimeMillis())) }
    var timeTouched by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf(TextFieldValue()) }
    var dialog by remember { mutableStateOf<FoodDialog?>(null) }
    var added by remember { mutableStateOf<List<FoodLog>>(emptyList()) }
    var flashed by remember { mutableStateOf<Pair<String, Int>?>(null) }
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(flashed) {
        if (flashed != null) {
            delay(ADDED_FLASH_MS)
            flashed = null
        }
    }
    var pickingWhen by remember { mutableStateOf(false) }
    val dataVersion = rememberDataVersion()
    val meals by AppPreferences.mealsFlow(context).collectAsStateWithLifecycle(AppPreferences.meals(context))
    var catalog by remember { mutableStateOf<List<FoodItem>>(emptyList()) }
    LaunchedEffect(Unit) { catalog = withContext(Dispatchers.IO) { FoodCatalog.load(context) } }
    val custom = remember(dataVersion) { Database.getInstance(context).customFoods().map(FoodCatalog::custom) }
    val history = rememberRefreshed(dataVersion) { Database.getInstance(context).recentFood(HISTORY_LOGS) }
    val usual = remember(history) {
        history.groupBy { it.name.lowercase() to it.grams }.values
            .filter { it.size >= 2 }
            .sortedByDescending { it.size }
            .take(USUAL_COUNT)
            .map { it.first() }
    }
    val recent = remember(history, usual) {
        val shown = usual.map { it.name.lowercase() to it.grams }.toSet()
        history.distinctBy { it.name.lowercase() to it.grams }.filterNot { (it.name.lowercase() to it.grams) in shown }.take(RECENT_COUNT)
    }
    val boost = remember(history) { history.mapNotNull { it.foodKey }.groupingBy { it }.eachCount() }
    val pastMeals = rememberRefreshed(dataVersion, date, meal) {
        Database.getInstance(context).foodBetween(date.minusDays(PAST_MEAL_DAYS).toString(), date.minusDays(1).toString())
            .filter { it.meal == meal }
            .groupBy { it.date }
            .toSortedMap(compareByDescending { it })
            .values.take(PAST_MEAL_COUNT)
    }
    val usedMeals = rememberRefreshed(dataVersion) { Database.getInstance(context).usedMealKeys() }
    val searchable = remember(catalog, custom) { custom + catalog }
    val results = rememberFoodSearch(searchable, query.text, boost = boost)

    fun copy(logs: List<FoodLog>) {
        val first = logs.minOf { it.loggedAt }
        val shift = Util.momentOf(date, minute) - first
        val copies = logs.map { it.copy(id = 0, date = date.toString(), meal = meal, loggedAt = it.loggedAt + shift) }
        Database.getInstance(context).logFoods(copies)
        added = added + copies
        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
    }
    LaunchedEffect(date, meal, meals) {
        if (!timeTouched) {
            minute = if (date == Util.logicalToday()) {
                DayClock.minuteOfDay(System.currentTimeMillis())
            } else {
                Database.getInstance(context).foodOn(date.toString()).filter { it.meal == meal }.maxOfOrNull { it.loggedAt }
                    ?.let(DayClock::minuteOfDay) ?: Meals.usualMinute(meals.firstOrNull { it.key == meal })
            }
        }
    }

    fun save(log: FoodLog) {
        val entry = log.copy(id = 0, date = date.toString(), meal = meal, loggedAt = Util.momentOf(date, minute))
        Database.getInstance(context).logFood(entry)
        added = added + entry
        flashed = rowKey(log) to added.size
        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        dialog = null
    }

    fun open(log: FoodLog) {
        val item = log.foodKey?.let { key -> searchable.firstOrNull { it.key == key } }
        dialog = if (item != null) FoodDialog.Amount(item, log.grams) else FoodDialog.QuickFrom(log)
    }

    val spacing = TaroTheme.spacing
    val colors = TaroTheme.colors
    val mealName = meals.firstOrNull { it.key == meal }?.name ?: stringResource(R.string.meal_other)
    val timeFormat = remember { android.text.format.DateFormat.getTimeFormat(context) }
    val addLabel = stringResource(R.string.food_add_to_meal, mealName.lowercase())
    fun summary(log: FoodLog) = listOfNotNull(log.amount, log.grams?.let { Units.format(it, log.unit) }).distinct().joinToString(" · ")

    val whenText = stringResource(R.string.food_quick_when, mealName, dayLabel(date, Util.logicalToday()).lowercase(), timeFormat.format(Date(Util.momentOf(date, minute))))
    val whenLink: @Composable () -> Unit = {
        LinkText(whenText, MaterialTheme.colorScheme.onSurface, onClick = { pickingWhen = true }, icon = R.drawable.ic_schedule, trailingIcon = R.drawable.ic_edit)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        AppOverflowMenu(
            back = true,
            title = mealName,
            center = {
                LinkText(
                    stringResource(R.string.food_when_value, dayLabel(date, Util.logicalToday()).lowercase(), timeFormat.format(Date(Util.momentOf(date, minute)))),
                    colors.accent,
                    onClick = { pickingWhen = true },
                    trailingIcon = R.drawable.ic_edit,
                )
            },
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = spacing.loose, end = spacing.loose, bottom = if (added.isEmpty()) spacing.loose else spacing.loose * TRAY_ROOM),
            ) {
                SearchField(query, { query = it }, stringResource(R.string.food_search))
                IconTileGrid(
                    listOf(
                        Triple(R.drawable.ic_badge_bolt, stringResource(R.string.food_quick_add), colors.special) to { dialog = FoodDialog.Quick },
                        Triple(R.drawable.ic_camera, stringResource(R.string.food_create), colors.goal) to { dialog = FoodDialog.Create },
                        Triple(R.drawable.ic_recipe, stringResource(R.string.food_recipe_tile), colors.flame) to { navigator.push(RecipeScreen(null)) },
                    ),
                    columns = ACTION_COLUMNS,
                    modifier = Modifier.padding(top = spacing.gap),
                ) { (look, action), modifier ->
                    IconTile(look.first, look.second, look.third, modifier, selected = false, onClick = action)
                }

                if (query.text.isBlank()) {
                    if (usual.isNotEmpty()) {
                        SectionLabel(stringResource(R.string.food_usual), info = infoOf(R.string.food_usual, R.string.info_usual_foods))
                        Panel {
                            usual.forEachIndexed { index, log ->
                                if (index > 0) RowDivider()
                                FoodRow(
                                    title = log.name,
                                    subtitle = summary(log),
                                    kcal = log.kcal,
                                    protein = log.protein,
                                    carbs = log.carbs,
                                    fat = log.fat,
                                    onClick = { open(log) },
                                    onAdd = { save(log) },
                                    justAdded = flashed?.first == rowKey(log),
                                )
                            }
                        }
                    }
                    if (pastMeals.isNotEmpty()) {
                        SectionLabel(stringResource(R.string.food_copy_meal), info = infoOf(R.string.food_copy_meal, R.string.info_copy_meal))
                        Panel {
                            pastMeals.forEachIndexed { index, logs ->
                                if (index > 0) RowDivider()
                                val totals = logs.totals()
                                FoodRow(
                                    title = dayLabel(LocalDate.parse(logs.first().date), Util.logicalToday()),
                                    subtitle = logs.joinToString(", ") { it.name },
                                    kcal = totals.kcal,
                                    protein = totals.protein,
                                    carbs = totals.carbs,
                                    fat = totals.fat,
                                    onClick = { copy(logs) },
                                    action = stringResource(R.string.food_copy),
                                    onEdit = { dialog = FoodDialog.NameMeal(logs) },
                                    editLabel = stringResource(R.string.food_name_meal),
                                )
                            }
                        }
                    }
                    if (recent.isNotEmpty()) {
                        SectionLabel(stringResource(R.string.food_recent))
                        Panel {
                            recent.forEachIndexed { index, log ->
                                if (index > 0) RowDivider()
                                FoodRow(
                                    title = log.name,
                                    subtitle = summary(log),
                                    kcal = log.kcal,
                                    protein = log.protein,
                                    carbs = log.carbs,
                                    fat = log.fat,
                                    onClick = { open(log) },
                                    onAdd = { save(log) },
                                    justAdded = flashed?.first == rowKey(log),
                                )
                            }
                        }
                    }
                    if (custom.isNotEmpty()) {
                        SectionLabel(stringResource(R.string.food_yours))
                        Panel {
                            custom.forEachIndexed { index, item ->
                                if (index > 0) RowDivider()
                                FoodRow(
                                    title = item.name,
                                    subtitle = if (item.recipeId != null) stringResource(R.string.recipe_per_100g) else if (item.unit == Units.SERVING) stringResource(R.string.food_per_serving) else stringResource(R.string.food_per_100g, item.unit),
                                    unit = item.unit,
                                    kcal = item.kcal,
                                    protein = item.protein,
                                    carbs = item.carbs,
                                    fat = item.fat,
                                    perHundred = true,
                                    onClick = { dialog = FoodDialog.Amount(item) },
                                    onEdit = {
                                        val id = item.key.removePrefix("custom:").toLongOrNull()
                                        if (item.recipeId != null) {
                                            navigator.push(RecipeScreen(item.recipeId))
                                        } else {
                                            id?.let(Database.getInstance(context)::customFood)?.let { dialog = FoodDialog.EditCustom(it) }
                                        }
                                    },
                                )
                            }
                        }
                    }
                } else {
                    SectionLabel(stringResource(R.string.food_results))
                    if (results.isEmpty()) {
                        BentoNote(stringResource(R.string.food_no_results), Modifier.padding(start = spacing.tight))
                        LinkText(
                            stringResource(R.string.food_create_named, query.text.trim()),
                            colors.special,
                            onClick = { dialog = FoodDialog.Create },
                            icon = R.drawable.ic_add,
                            modifier = Modifier.padding(top = spacing.tight),
                        )
                    } else {
                        Panel {
                            results.forEachIndexed { index, item ->
                                if (index > 0) RowDivider()
                                FoodRow(
                                    title = item.name,
                                    subtitle = stringResource(
                                        when (item.source) {
                                            FoodCatalog.SOURCE_CUSTOM -> R.string.food_source_custom
                                            FoodCatalog.SOURCE_INDIAN -> R.string.food_source_indian
                                            else -> R.string.food_source_usda
                                        }
                                    ),
                                    kcal = item.kcal,
                                    protein = item.protein,
                                    carbs = item.carbs,
                                    fat = item.fat,
                                    perHundred = true,
                                    unit = item.unit,
                                    onClick = { dialog = FoodDialog.Amount(item) },
                                )
                            }
                        }
                    }
                }
            }
            FoodTrayHost(added, mealName, onDone, Modifier.align(Alignment.BottomCenter).padding(spacing.gap))
        }
    }

    if (pickingWhen) {
        var draftMeal by remember { mutableStateOf(meal) }
        WhenDialog(
            title = stringResource(R.string.food_where_title),
            date = date,
            minuteOfDay = minute,
            timeLabel = stringResource(R.string.food_time),
            onSave = { day, at ->
                date = day
                minute = at
                timeTouched = true
                meal = draftMeal
                pickingWhen = false
            },
            onDismiss = { pickingWhen = false },
            top = {
                Column {
                    AppPreferences.mealOrders.arrange(meals, date).filter { it.plannedOn(date) || it.key in usedMeals || it.key == meal }.forEach { slot ->
                        ChoiceRow(slot.name, slot.key == draftMeal) { draftMeal = slot.key }
                    }
                }
            },
        )
    }

    when (val current = dialog) {
        is FoodDialog.Amount -> AmountDialog(current.item, initialGrams = current.grams, onSave = ::save, onDismiss = { dialog = null }, confirmLabel = addLabel)
        is FoodDialog.QuickFrom -> QuickAddDialog(initial = current.log, onSave = ::save, onDismiss = { dialog = null }, header = whenLink, confirmLabel = addLabel)
        FoodDialog.Quick -> QuickAddDialog(initial = null, onSave = ::save, onDismiss = { dialog = null }, header = whenLink, confirmLabel = addLabel)
        FoodDialog.Create -> CreateFoodDialog(
            initialName = query.text.trim(),
            onSave = { food ->
                val id = Database.getInstance(context).saveCustomFood(food)
                dialog = FoodDialog.Amount(FoodCatalog.custom(food.copy(id = id)))
            },
            onDismiss = { dialog = null },
        )
        is FoodDialog.EditCustom -> CreateFoodDialog(
            initial = current.food,
            onSave = { food ->
                val database = Database.getInstance(context)
                database.saveCustomFood(food)
                val count = database.pastEntryCount(food)
                if (count > 0) {
                    dialog = FoodDialog.PastEntries(food, count)
                } else {
                    toast.show(context.getString(R.string.food_custom_saved, food.name), ToastKind.SUCCESS)
                    dialog = null
                }
            },
            onDelete = {
                Database.getInstance(context).deleteCustomFood(current.food.id)
                toast.show(context.getString(R.string.recipe_deleted, current.food.name), ToastKind.INFO)
                dialog = null
            },
            onDismiss = { dialog = null },
        )
        is FoodDialog.PastEntries -> PastEntriesDialog(current.food, current.count, onDone = { dialog = null })
        is FoodDialog.NameMeal -> NameDialog(
            title = stringResource(R.string.food_name_meal),
            label = stringResource(R.string.meal_name),
            initial = "",
            maxLength = SAVED_MEAL_NAME,
            onSave = { name ->
                val items = current.logs.map {
                    Ingredient(it.foodKey, it.name, it.grams ?: UNWEIGHED_GRAMS, it.kcal, it.protein, it.carbs, it.fat, it.unit?.takeIf { unit -> unit != Units.GRAMS })
                }
                Database.getInstance(context).saveCustomFood(
                    Recipes.build(name, items, cookedGrams = null, servings = 1, servingLabel = context.getString(R.string.recipe_serving))
                )
                toast.show(context.getString(R.string.food_meal_named, name), ToastKind.SUCCESS)
                dialog = null
            },
            onDismiss = { dialog = null },
        )
        null -> Unit
    }
}

@Composable
fun rememberFoodSearch(items: List<FoodItem>, query: String, limit: Int = 40, boost: Map<String, Int> = emptyMap()): List<FoodItem> {
    val results by produceState(emptyList<FoodItem>(), items, query, boost) {
        if (query.isBlank()) {
            value = emptyList()
            return@produceState
        }
        delay(SEARCH_DELAY_MS)
        value = withContext(Dispatchers.Default) { FoodCatalog.search(items, query, limit, boost) }
    }
    return results
}

@Composable
fun PastEntriesDialog(food: CustomFood, count: Int, onDone: () -> Unit) {
    val context = LocalContext.current
    val toast = LocalToast.current
    TaroDialog(
        title = stringResource(R.string.food_past_title),
        onDismiss = {
            toast.show(context.getString(R.string.food_custom_saved, food.name), ToastKind.SUCCESS)
            onDone()
        },
        confirmText = stringResource(R.string.food_past_all),
        dismissText = stringResource(R.string.food_past_future),
        onConfirm = {
            val updated = Database.getInstance(context).recalculateFoodLogs(food)
            toast.show(context.resources.getQuantityString(R.plurals.food_past_updated, updated, updated), ToastKind.SUCCESS)
            onDone()
        },
    ) {
        Text(
            text = context.resources.getQuantityString(R.plurals.food_past_message, count, food.name, count),
            style = TaroTheme.text.note,
        )
    }
}

@Composable
internal fun FoodRow(
    title: String,
    subtitle: String,
    kcal: Double,
    protein: Double,
    onClick: () -> Unit,
    perHundred: Boolean = false,
    unit: String = Units.GRAMS,
    onEdit: (() -> Unit)? = null,
    editLabel: String? = null,
    carbs: Double? = null,
    fat: Double? = null,
    onAdd: (() -> Unit)? = null,
    action: String? = null,
    justAdded: Boolean = false,
) {
    val spacing = TaroTheme.spacing
    val type = TaroTheme.text
    val colors = TaroTheme.colors
    val iconSize = with(LocalDensity.current) { type.meterValue.lineHeight.toDp() }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.gap),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(spacing.gap))
            .then(if (justAdded) Modifier.cornerGlow(colors.special) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = spacing.tight, vertical = spacing.gap),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = type.title, color = MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (subtitle.isNotBlank()) Text(subtitle, style = type.note, color = colors.accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Column(horizontalAlignment = Alignment.End, modifier = Modifier.width(IntrinsicSize.Max)) {
            Text(
                text = when {
                    !perHundred -> stringResource(R.string.energy_kcal, number(kcal))
                    unit == Units.SERVING -> stringResource(R.string.food_kcal_per_serving, number(kcal))
                    else -> stringResource(R.string.food_kcal_per_100, number(kcal), unit)
                },
                style = type.meterValue,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (carbs != null || fat != null) {
                StackBar(
                    parts = listOf(
                        protein * Macros.PROTEIN_KCAL to PROTEIN_BLUE,
                        (carbs ?: 0.0) * Macros.CARB_KCAL to CARB_VIOLET,
                        (fat ?: 0.0) * Macros.FAT_KCAL to FAT_CORAL,
                    ),
                    height = spacing.hair,
                    modifier = Modifier.fillMaxWidth().padding(top = spacing.hair),
                )
            } else {
                Text(stringResource(R.string.food_protein_short, number(protein)), style = type.note, color = PROTEIN_BLUE)
            }
        }
        action?.let { LinkText(it, colors.special, onClick = onClick) }
        if (onEdit != null) {
            Icon(
                painterResource(R.drawable.ic_edit),
                contentDescription = editLabel ?: stringResource(R.string.recipe_edit, title),
                tint = colors.accent,
                modifier = Modifier.clip(CircleShape).clickable(onClick = onEdit).padding(spacing.hair).size(iconSize),
            )
        }
        if (onAdd != null) {
            val fill by animateColorAsState(if (justAdded) colors.special else colors.special.copy(alpha = ADD_DISC_ALPHA), label = "add disc")
            Box(contentAlignment = Alignment.Center) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(iconSize * ADD_DISC_SHARE)
                        .clip(CircleShape)
                        .background(fill)
                        .clickable(onClick = onAdd),
                ) {
                    AnimatedContent(justAdded, label = "add icon") { done ->
                        Icon(
                            painterResource(if (done) R.drawable.ic_check else R.drawable.ic_add),
                            contentDescription = stringResource(R.string.food_add_one, title),
                            tint = if (done) colors.background else colors.special,
                            modifier = Modifier.size(iconSize),
                        )
                    }
                }
                if (justAdded) FloatingKcal(stringResource(R.string.food_added_kcal, number(kcal)))
            }
        }
    }
}

@Composable
private fun SearchField(value: TextFieldValue, onValueChange: (TextFieldValue) -> Unit, hint: String) {
    val spacing = TaroTheme.spacing
    val type = TaroTheme.text
    val colors = TaroTheme.colors
    val iconSize = with(LocalDensity.current) { type.title.lineHeight.toDp() }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.gap),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(spacing.loose))
            .background(colors.accentOpaque)
            .padding(horizontal = spacing.loose, vertical = spacing.gap),
    ) {
        Icon(painterResource(R.drawable.ic_search), contentDescription = null, tint = colors.accent, modifier = Modifier.size(iconSize))
        Box(modifier = Modifier.weight(1f)) {
            if (value.text.isEmpty()) Text(hint, style = type.title, color = colors.accent)
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = type.title.copy(color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(colors.special),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (value.text.isNotEmpty()) {
            Icon(
                painterResource(R.drawable.ic_close),
                contentDescription = stringResource(R.string.food_search_clear),
                tint = colors.accent,
                modifier = Modifier.clip(CircleShape).clickable { onValueChange(TextFieldValue()) }.size(iconSize),
            )
        }
    }
}

@Composable
private fun FoodTrayHost(added: List<FoodLog>, mealName: String, onDone: () -> Unit, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = added.isNotEmpty(),
        enter = slideInVertically(TaroMotion.bouncy()) { it } + fadeIn(),
        modifier = modifier,
    ) {
        FoodTray(added, mealName, onDone)
    }
}

@Composable
private fun FoodTray(added: List<FoodLog>, mealName: String, onDone: () -> Unit, modifier: Modifier = Modifier) {
    val spacing = TaroTheme.spacing
    val type = TaroTheme.text
    val colors = TaroTheme.colors
    val shape = RoundedCornerShape(spacing.loose + spacing.tight)
    val bump = remember { Animatable(1f) }
    LaunchedEffect(added.size) {
        bump.snapTo(COUNT_BUMP)
        bump.animateTo(1f, TaroMotion.bouncy())
    }
    val disc = with(LocalDensity.current) { type.title.lineHeight.toDp() } * ADD_DISC_SHARE
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.gap),
        modifier = modifier
            .fillMaxWidth()
            .shadow(spacing.gap, shape, ambientColor = colors.special, spotColor = colors.special)
            .clip(shape)
            .background(colors.dialogSurface)
            .cornerGlow(colors.special)
            .border(spacing.hair / 2, colors.special.copy(alpha = TRAY_BORDER_ALPHA), shape)
            .padding(horizontal = spacing.loose, vertical = spacing.gap),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .graphicsLayer {
                    scaleX = bump.value
                    scaleY = bump.value
                }
                .size(disc)
                .clip(CircleShape)
                .background(colors.special),
        ) {
            Text(added.size.toString(), style = type.title, color = colors.background)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                if (added.all { it.meal == added.first().meal }) stringResource(R.string.food_tray_title, mealName.lowercase()) else stringResource(R.string.food_tray_mixed),
                style = type.title,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                stringResource(R.string.food_tray_note, added.joinToString(", ") { it.name }, number(added.sumOf { it.kcal })),
                style = type.note,
                color = colors.accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            stringResource(R.string.food_done),
            style = type.title,
            color = colors.background,
            modifier = Modifier
                .clip(CircleShape)
                .background(colors.special)
                .clickable(onClick = onDone)
                .padding(horizontal = spacing.loose, vertical = spacing.tight),
        )
    }
}

@Composable
private fun FloatingKcal(text: String) {
    val rise = remember { Animatable(0f) }
    val lift = with(LocalDensity.current) { TaroTheme.text.title.lineHeight.toPx() } * FLOAT_RISE_SHARE
    LaunchedEffect(Unit) { rise.animateTo(1f, tween(ADDED_FLASH_MS.toInt())) }
    Text(
        text,
        style = TaroTheme.text.note,
        color = TaroTheme.colors.special,
        maxLines = 1,
        softWrap = false,
        modifier = Modifier
            .wrapContentSize(unbounded = true)
            .graphicsLayer {
                translationY = -lift * rise.value
                alpha = 1f - rise.value * rise.value
            },
    )
}

private fun rowKey(log: FoodLog) = "${log.name}|${log.grams}"

@Composable
private fun ChoiceRow(label: String, selected: Boolean, onClick: () -> Unit) {
    val spacing = TaroTheme.spacing
    val type = TaroTheme.text
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(spacing.gap))
            .clickable(onClick = onClick)
            .padding(horizontal = spacing.tight, vertical = spacing.gap),
    ) {
        Text(label, style = type.title, color = if (selected) MaterialTheme.colorScheme.onSurface else TaroTheme.colors.accent, modifier = Modifier.weight(1f))
        if (selected) Icon(painterResource(R.drawable.ic_check), contentDescription = null, tint = TaroTheme.colors.special, modifier = Modifier.size(with(LocalDensity.current) { type.title.lineHeight.toDp() }))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AmountDialog(
    item: FoodItem,
    initialGrams: Double?,
    onSave: (FoodLog) -> Unit,
    onDismiss: () -> Unit,
    header: (@Composable () -> Unit)? = null,
    confirmLabel: String? = null,
    initialValues: Nutrition? = null,
) {
    val start = initialGrams ?: item.portions.firstOrNull()?.grams ?: 100.0
    val baseUnit = Units.base(item)
    var text by remember { mutableStateOf(TextFieldValue(Util.formatMeasure(start / baseUnit.size))) }
    var portion by remember { mutableStateOf<Portion?>(item.portions.firstOrNull { it.grams == start }) }
    var unit by remember { mutableStateOf(baseUnit) }
    val entered = Util.parseMeasure(text.text)?.takeIf { it > 0 }
    val amount = entered?.let { Units.toBase(it, unit, item) }?.takeIf { it < 5_000 }
    var rates by remember { mutableStateOf(initialValues?.takeIf { start > 0 && !it.matches(item, start) }?.per(start)) }
    var editing by remember { mutableStateOf(false) }
    var scope by remember { mutableStateOf(EditScope.ENTRY) }
    val values = (amount ?: 0.0).let { grams -> rates?.times(grams) ?: Nutrition.of(item, grams) }
    val context = LocalContext.current
    val pastCount = rememberInBackground(item.key) { Database.getInstance(context).weighedLogCount(item.key) }?.value ?: 0

    TaroDialog(
        title = item.name,
        onDismiss = onDismiss,
        confirmText = confirmLabel ?: stringResource(R.string.action_save),
        confirmEnabled = amount != null,
        onConfirm = {
            val grams = amount ?: return@TaroDialog
            val per100 = rates?.times(100.0)
            val key = if (per100 != null && scope != EditScope.ENTRY && FoodEdits.canUpdate(item)) {
                FoodEdits.saveValues(context, item, per100.kcal, per100.protein, per100.carbs, per100.fat, past = scope == EditScope.PAST)
            } else {
                item.key
            }
            onSave(
                FoodLog(
                    date = "",
                    meal = "",
                    name = item.name,
                    grams = grams,
                    amount = portion?.takeIf { it.grams == grams }?.label
                        ?: entered?.takeIf { unit != baseUnit }?.let { "${Util.formatMeasure(it)} ${unit.label}" },
                    unit = item.unit.takeIf { it != Units.GRAMS },
                    kcal = values.kcal,
                    protein = values.protein,
                    carbs = values.carbs,
                    fat = values.fat,
                    foodKey = key,
                    loggedAt = 0,
                )
            )
        },
    ) {
        val spacing = TaroTheme.spacing
        val colors = TaroTheme.colors
        val type = TaroTheme.text
        fun step(direction: Int) {
            val size = if (unit == FoodUnit.GRAM || unit == FoodUnit.ML) BASE_STEP else UNIT_STEP
            val next = (((entered ?: 0.0) / size).roundToInt() + direction).coerceAtLeast(1) * size
            text = TextFieldValue(Util.formatMeasure(next))
            portion = null
        }
        Column(verticalArrangement = Arrangement.spacedBy(spacing.gap), modifier = Modifier.verticalScroll(rememberScrollState())) {
            header?.invoke()
            StepperField(
                value = text,
                onValueChange = {
                    text = it
                    portion = null
                },
                unit = if (unit == FoodUnit.SERVING) pluralStringResource(R.plurals.food_servings_unit, if (entered == 1.0) 1 else 2) else unit.label,
                onMinus = { step(-1) },
                onPlus = { step(1) },
                decimal = true,
            )
            val choices = Units.choices(item)
            if (choices.isNotEmpty()) {
                TextTabs(
                    options = choices.map { it to it.label },
                    selected = unit,
                    onSelect = {
                        unit = it
                        portion = null
                    },
                    color = colors.special,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }
            if (unit != baseUnit) {
                Text(
                    text = stringResource(
                        if (Units.approximate(unit, item)) R.string.food_unit_approx else R.string.food_unit_equals,
                        Units.format(amount ?: 0.0, item.unit),
                    ),
                    style = type.note,
                    color = colors.accent,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (item.portions.isNotEmpty() && baseUnit != FoodUnit.SERVING) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.gap, Alignment.CenterHorizontally), modifier = Modifier.fillMaxWidth()) {
                    item.portions.forEach { option ->
                        LinkText(
                            "${option.label} · ${Units.format(option.grams, item.unit)}",
                            if (portion == option) colors.special else colors.accent,
                            onClick = {
                                portion = option
                                unit = baseUnit
                                text = TextFieldValue(Util.formatMeasure(option.grams))
                            },
                        )
                    }
                }
            }
            NutritionPanel(
                values = values,
                amount = amount,
                editing = editing,
                edited = rates != null,
                onEdit = { editing = true },
                onChange = { changed -> amount?.takeIf { it > 0 }?.let { rates = changed.per(it) } },
                onReset = {
                    rates = null
                    editing = false
                },
                note = if (baseUnit == FoodUnit.SERVING) {
                    stringResource(R.string.food_serving_values, number(item.kcal), number(item.protein))
                } else {
                    stringResource(R.string.food_per_100g_values, number(item.kcal), number(item.protein), item.unit)
                },
                scope = scope.takeIf { FoodEdits.canUpdate(item) },
                onScope = { scope = it },
                scopeNote = when (scope) {
                    EditScope.ENTRY -> stringResource(R.string.food_scope_entry_note)
                    EditScope.FOOD -> stringResource(if (FoodEdits.isCustom(item)) R.string.food_scope_food_note else R.string.food_scope_own_note, item.name)
                    EditScope.PAST -> pluralStringResource(R.plurals.food_scope_past_note, pastCount, item.name, pastCount)
                },
            )
        }
    }
}

data class Nutrition(val kcal: Double, val protein: Double, val carbs: Double?, val fat: Double?) {
    fun per(grams: Double) = Nutrition(kcal / grams, protein / grams, carbs?.div(grams), fat?.div(grams))

    fun times(grams: Double) = Nutrition(kcal * grams, protein * grams, carbs?.times(grams), fat?.times(grams))

    fun matches(item: FoodItem, grams: Double): Boolean {
        fun close(a: Double?, b: Double?, tolerance: Double) = if (a == null || b == null) a == b else abs(a - b) <= tolerance
        return close(kcal, item.kcalFor(grams), KCAL_TOLERANCE) && close(protein, item.proteinFor(grams), GRAM_TOLERANCE) &&
            close(carbs, item.carbsFor(grams), GRAM_TOLERANCE) && close(fat, item.fatFor(grams), GRAM_TOLERANCE)
    }

    companion object {
        private const val KCAL_TOLERANCE = 0.5
        private const val GRAM_TOLERANCE = 0.05

        fun of(item: FoodItem, grams: Double) = Nutrition(item.kcalFor(grams), item.proteinFor(grams), item.carbsFor(grams), item.fatFor(grams))

        fun of(log: FoodLog) = Nutrition(log.kcal, log.protein, log.carbs, log.fat)
    }
}

@Composable
private fun NutritionPanel(
    values: Nutrition,
    amount: Double?,
    editing: Boolean,
    edited: Boolean,
    onEdit: () -> Unit,
    onChange: (Nutrition) -> Unit,
    onReset: () -> Unit,
    note: String,
    scope: EditScope? = null,
    onScope: (EditScope) -> Unit = {},
    scopeNote: String = "",
) {
    val colors = TaroTheme.colors
    val spacing = TaroTheme.spacing
    val type = TaroTheme.text
    BentoTile(color = colors.flame, tinted = true, modifier = Modifier.fillMaxWidth(), onClick = if (editing) null else onEdit) {
        if (editing) {
            NutritionFields(values, amount, onChange)
        } else {
            BentoValue(number(values.kcal), colors.flame, unit = "kcal")
            MacroBar(values)
            Row(modifier = Modifier.fillMaxWidth()) {
                Fact(stringResource(R.string.food_grams_value, number(values.protein)), stringResource(R.string.food_protein), PROTEIN_BLUE, Modifier.weight(1f), style = type.factCompact)
                Fact(values.carbs?.let { stringResource(R.string.food_grams_value, number(it)) } ?: "-", stringResource(R.string.food_carbs), CARB_VIOLET, Modifier.weight(1f), style = type.factCompact)
                Fact(values.fat?.let { stringResource(R.string.food_grams_value, number(it)) } ?: "-", stringResource(R.string.food_fat), FAT_CORAL, Modifier.weight(1f), style = type.factCompact)
            }
        }
        if (edited && scope != null) {
            TextTabs(
                options = listOf(
                    EditScope.ENTRY to stringResource(R.string.food_scope_entry),
                    EditScope.FOOD to stringResource(R.string.food_scope_food),
                    EditScope.PAST to stringResource(R.string.food_scope_past),
                ),
                selected = scope,
                onSelect = onScope,
                color = colors.special,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = spacing.gap),
            )
            BentoNote(scopeNote, Modifier.padding(top = spacing.tight), color = colors.special)
        } else {
            BentoNote(if (edited) stringResource(R.string.food_values_edited) else note, Modifier.padding(top = spacing.tight), color = if (edited) colors.special else colors.accent)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.wide), modifier = Modifier.padding(top = spacing.tight)) {
            if (!editing) LinkText(stringResource(R.string.food_edit_values), colors.flame, onClick = onEdit, icon = R.drawable.ic_edit)
            if (edited) LinkText(stringResource(R.string.food_reset_values), colors.accent, onClick = onReset)
        }
    }
}

@Composable
private fun NutritionFields(values: Nutrition, amount: Double?, onChange: (Nutrition) -> Unit) {
    val input = remember(amount) { NutritionInput(values.kcal.roundToInt().toDouble(), values.protein, values.carbs, values.fat) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    NutritionInputFields(input, focus) { input.nutrition()?.let(onChange) }
}

class NutritionInput(kcal: Double?, protein: Double?, carbs: Double?, fat: Double?) {
    var kcal by mutableStateOf(text(kcal?.let { it.roundToInt().toDouble() }))
    var protein by mutableStateOf(text(protein))
    var carbs by mutableStateOf(text(carbs))
    var fat by mutableStateOf(text(fat))
    var kcalMax by mutableDoubleStateOf(MAX_KCAL)
    var gramsMax by mutableDoubleStateOf(MAX_GRAMS)

    private fun grams(field: TextFieldValue) = Util.parseMeasure(field.text)?.takeIf { it in 0.0..gramsMax }
    val kcalValue: Double? get() = Util.parseMeasure(kcal.text)?.takeIf { it in 0.0..kcalMax }
    val kcalOk: Boolean get() = kcal.text.isBlank() || kcalValue != null
    val proteinOk: Boolean get() = protein.text.isBlank() || grams(protein) != null
    val carbsOk: Boolean get() = carbs.text.isBlank() || grams(carbs) != null
    val fatOk: Boolean get() = fat.text.isBlank() || grams(fat) != null
    val gramsOk: Boolean get() = proteinOk && carbsOk && fatOk

    fun nutrition(): Nutrition? {
        val k = kcalValue ?: return null
        if (!gramsOk) return null
        return Nutrition(k, grams(protein) ?: 0.0, grams(carbs), grams(fat))
    }

    fun preview() = Nutrition(kcalValue ?: 0.0, grams(protein) ?: 0.0, grams(carbs), grams(fat))

    fun fill(kcal: Double?, protein: Double?, carbs: Double?, fat: Double?) {
        kcal?.let { this.kcal = text(it) }
        protein?.let { this.protein = text(it) }
        carbs?.let { this.carbs = text(it) }
        fat?.let { this.fat = text(it) }
    }

    private companion object {
        fun text(value: Double?) = TextFieldValue(value?.let { Util.formatMeasure((it * 10).roundToInt() / 10.0) }.orEmpty())
    }
}

@Composable
private fun NutritionInputFields(input: NutritionInput, focus: FocusRequester? = null, onChange: () -> Unit = {}) {
    val type = TaroTheme.text
    val error = MaterialTheme.colorScheme.error
    ValueField(input.kcal, {
        input.kcal = it
        onChange()
    }, if (input.kcalOk) TaroTheme.colors.flame else error, unit = "kcal", focusRequester = focus)
    MacroBar(input.preview())
    Row(modifier = Modifier.fillMaxWidth()) {
        FactField(input.protein, {
            input.protein = it
            onChange()
        }, stringResource(R.string.food_protein), if (input.proteinOk) PROTEIN_BLUE else error, Modifier.weight(1f), unit = "g", style = type.factCompact)
        FactField(input.carbs, {
            input.carbs = it
            onChange()
        }, stringResource(R.string.food_carbs), if (input.carbsOk) CARB_VIOLET else error, Modifier.weight(1f), unit = "g", style = type.factCompact)
        FactField(input.fat, {
            input.fat = it
            onChange()
        }, stringResource(R.string.food_fat), if (input.fatOk) FAT_CORAL else error, Modifier.weight(1f), unit = "g", style = type.factCompact)
    }
}

@Composable
private fun NutritionInputTile(input: NutritionInput, note: String, basis: String, modifier: Modifier = Modifier, label: String? = null, noteColor: Color? = null, focus: FocusRequester? = null) {
    val colors = TaroTheme.colors
    val limit = when {
        !input.kcalOk -> stringResource(R.string.food_limit_kcal, number(input.kcalMax), basis)
        !input.gramsOk -> stringResource(R.string.food_limit_grams, number(input.gramsMax), basis)
        else -> null
    }
    BentoTile(color = colors.flame, tinted = true, label = label, modifier = modifier.fillMaxWidth()) {
        NutritionInputFields(input, focus)
        BentoNote(limit ?: note, Modifier.padding(top = TaroTheme.spacing.tight), color = if (limit != null) MaterialTheme.colorScheme.error else noteColor ?: colors.accent)
    }
}

@Composable
private fun MacroBar(values: Nutrition) {
    StackBar(
        parts = listOf(
            values.protein * Macros.PROTEIN_KCAL to PROTEIN_BLUE,
            (values.carbs ?: 0.0) * Macros.CARB_KCAL to CARB_VIOLET,
            (values.fat ?: 0.0) * Macros.FAT_KCAL to FAT_CORAL,
        ),
        modifier = Modifier.fillMaxWidth().padding(vertical = TaroTheme.spacing.tight),
    )
}

private const val MAX_KCAL = 10_000.0
private const val MAX_GRAMS = 1_000.0
private const val MAX_KCAL_PER_100 = 900.0
private const val OPEN_MEAL_ALPHA = 0.05f
private const val EDIT_ICON_SHARE = 0.8f
private const val SERVING_LABEL = "1 serving"

@Composable
fun QuickAddDialog(
    initial: FoodLog?,
    onSave: (FoodLog) -> Unit,
    onDismiss: () -> Unit,
    header: (@Composable () -> Unit)? = null,
    confirmLabel: String? = null,
) {
    val context = LocalContext.current
    val colors = TaroTheme.colors
    var name by remember { mutableStateOf(TextFieldValue(initial?.name.orEmpty())) }
    val input = remember { NutritionInput(initial?.kcal, initial?.protein?.takeIf { it > 0 }, initial?.carbs, initial?.fat) }
    var keep by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { if (initial == null) focus.requestFocus() }

    TaroDialog(
        title = stringResource(R.string.food_quick_add),
        onDismiss = onDismiss,
        confirmText = confirmLabel ?: stringResource(R.string.action_save),
        confirmEnabled = name.text.isNotBlank() && input.nutrition() != null,
        onConfirm = {
            val values = input.nutrition() ?: return@TaroDialog
            val log = (initial ?: FoodLog(date = "", meal = "", name = "", grams = null, amount = null, kcal = 0.0, protein = 0.0, carbs = null, fat = null, foodKey = null, loggedAt = 0))
                .copy(name = name.text.trim(), kcal = values.kcal, protein = values.protein, carbs = values.carbs, fat = values.fat)
            if (keep) {
                val id = Database.getInstance(context).saveCustomFood(
                    CustomFood(
                        name = log.name,
                        kcal = values.kcal,
                        protein = values.protein,
                        carbs = values.carbs,
                        fat = values.fat,
                        servingLabel = SERVING_LABEL,
                        servingGrams = FoodUnit.SERVING.size,
                        createdAt = System.currentTimeMillis(),
                        unit = Units.SERVING,
                    )
                )
                onSave(log.copy(foodKey = FoodCatalog.customKey(id), grams = FoodUnit.SERVING.size, unit = Units.SERVING))
            } else {
                onSave(log)
            }
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(TaroTheme.spacing.gap), modifier = Modifier.verticalScroll(rememberScrollState())) {
            header?.invoke()
            TitleField(name, { name = it }, stringResource(R.string.food_quick_name), colors.flame, focusRequester = focus)
            NutritionInputTile(input, stringResource(R.string.food_quick_note), basis = "", modifier = Modifier.padding(top = TaroTheme.spacing.tight))
            if (initial?.foodKey == null) {
                LinkText(
                    stringResource(R.string.food_quick_keep),
                    if (keep) colors.special else colors.accent,
                    onClick = { keep = !keep },
                    icon = if (keep) R.drawable.ic_check else R.drawable.ic_add,
                )
            }
        }
    }
}

@Composable
internal fun CreateFoodDialog(
    onSave: (CustomFood) -> Unit,
    onDismiss: () -> Unit,
    initialName: String = "",
    initial: CustomFood? = null,
    onDelete: (() -> Unit)? = null,
) {
    val colors = TaroTheme.colors
    val spacing = TaroTheme.spacing
    val type = TaroTheme.text
    var name by remember { mutableStateOf(TextFieldValue(initial?.name ?: initialName)) }
    val input = remember { NutritionInput(initial?.kcal, initial?.protein?.takeIf { it > 0 }, initial?.carbs, initial?.fat) }
    var serving by remember { mutableStateOf(TextFieldValue(initial?.servingGrams?.takeIf { initial.unit != Units.SERVING }?.let(Util::formatMeasure).orEmpty())) }
    var unit by remember { mutableStateOf(initial?.unit ?: Units.GRAMS) }
    var scanned by remember { mutableStateOf<Int?>(null) }
    val perServing = unit == Units.SERVING
    input.kcalMax = if (perServing) MAX_KCAL else MAX_KCAL_PER_100
    input.gramsMax = if (perServing) MAX_GRAMS else 100.0
    val servingValue = if (serving.text.isBlank()) null else Util.parseMeasure(serving.text)?.takeIf { it > 0 && it < MAX_GRAMS * 5 }
    val servingUnit = if (perServing) Units.GRAMS else unit
    val basis = if (perServing) stringResource(R.string.food_per_serving) else stringResource(R.string.food_per_100g, unit)
    val context = LocalContext.current
    val toast = LocalToast.current
    val scope = rememberCoroutineScope()
    var scanning by remember { mutableStateOf(false) }
    val cameraUri = remember { LabelScanner.photoUri(context) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { if (initial == null && initialName.isBlank()) focus.requestFocus() }

    fun read(uri: Uri) {
        scanning = true
        scope.launch {
            val values = runCatching { LabelScanner.read(context, uri) }.getOrNull()
            scanning = false
            if (values == null || values.found == 0) {
                toast.show(context.getString(R.string.scan_nothing), ToastKind.ERROR)
                return@launch
            }
            input.fill(values.kcal, values.protein, values.carbs, values.fat)
            values.servingGrams?.let { serving = TextFieldValue(Util.formatMeasure(it)) }
            unit = values.unit
            scanned = values.found
        }
    }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { taken -> if (taken) read(cameraUri) }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> uri?.let(::read) }

    TaroDialog(
        title = stringResource(if (initial == null) R.string.food_create else R.string.food_edit_custom),
        onDismiss = onDismiss,
        confirmText = stringResource(R.string.action_save),
        confirmEnabled = name.text.isNotBlank() && input.nutrition() != null && (serving.text.isBlank() || servingValue != null),
        onConfirm = {
            val values = input.nutrition() ?: return@TaroDialog
            val weighed = if (perServing) servingValue else null
            val scale = weighed?.let { 100.0 / it } ?: 1.0
            onSave(
                CustomFood(
                    id = initial?.id ?: 0,
                    name = name.text.trim(),
                    kcal = values.kcal * scale,
                    protein = values.protein * scale,
                    carbs = values.carbs?.times(scale),
                    fat = values.fat?.times(scale),
                    servingLabel = if (perServing || servingValue != null) SERVING_LABEL else null,
                    servingGrams = if (perServing && weighed == null) FoodUnit.SERVING.size else servingValue,
                    createdAt = initial?.createdAt ?: System.currentTimeMillis(),
                    unit = (if (weighed != null) Units.GRAMS else unit).takeIf { it != Units.GRAMS },
                )
            )
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.gap), modifier = Modifier.verticalScroll(rememberScrollState())) {
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.wide)) {
                LinkText(
                    stringResource(if (scanning) R.string.scan_reading else R.string.scan_label),
                    colors.goal,
                    onClick = { if (!scanning) camera.launch(cameraUri) },
                    icon = R.drawable.ic_camera,
                )
                LinkText(
                    stringResource(R.string.scan_photo),
                    MaterialTheme.colorScheme.onSurface,
                    onClick = { if (!scanning) gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    icon = R.drawable.ic_image,
                )
            }
            TitleField(name, { name = it }, stringResource(R.string.food_name), colors.flame, focusRequester = focus)
            TextTabs(
                options = listOf(
                    Units.GRAMS to stringResource(R.string.food_per_100g, Units.GRAMS),
                    Units.ML to stringResource(R.string.food_per_100g, Units.ML),
                    Units.SERVING to stringResource(R.string.food_per_serving),
                ),
                selected = unit,
                onSelect = { unit = it },
                color = colors.flame,
                modifier = Modifier.padding(top = spacing.tight),
            )
            NutritionInputTile(
                input = input,
                note = scanned?.let { pluralStringResource(R.plurals.scan_found_note, it, it) }
                    ?: stringResource(if (perServing) R.string.food_create_serving_hint else R.string.food_create_hint),
                basis = " $basis",
                label = basis,
                noteColor = if (scanned != null) colors.goal else null,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.gap)) {
                IconDisc(R.drawable.ic_weight, if (servingValue != null) colors.special else colors.accent)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(if (perServing) R.string.food_serving_weight_title else R.string.food_serving_title),
                        style = type.meterLabel,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = when {
                            servingValue == null -> stringResource(if (perServing) R.string.food_serving_unknown else R.string.food_serving_none)
                            perServing -> stringResource(R.string.food_serving_weighed, Units.format(servingValue, Units.GRAMS))
                            else -> stringResource(R.string.food_serving_kcal, Units.format(servingValue, unit), number((input.kcalValue ?: 0.0) * servingValue / 100))
                        },
                        style = type.note,
                        color = colors.accent,
                    )
                }
                FactField(serving, { serving = it }, servingUnit, colors.special, style = type.factCompact)
            }
            if (initial != null) {
                BentoNote(stringResource(R.string.food_edit_custom_hint))
            }
            if (onDelete != null) {
                LinkText(stringResource(R.string.food_delete_custom), MaterialTheme.colorScheme.error, onClick = onDelete, icon = R.drawable.ic_delete)
            }
        }
    }
}

@Composable
fun EditFoodDialog(log: FoodLog, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val toast = LocalToast.current
    var item by remember { mutableStateOf<FoodItem?>(null) }
    var resolved by remember { mutableStateOf(false) }
    LaunchedEffect(log.foodKey) {
        item = withContext(Dispatchers.IO) {
            val key = log.foodKey ?: return@withContext null
            if (key.startsWith("custom:")) {
                Database.getInstance(context).customFoods().firstOrNull { "custom:${it.id}" == key }?.let(FoodCatalog::custom)
            } else {
                FoodCatalog.load(context).firstOrNull { it.key == key }
            }
        }
        resolved = true
    }
    if (!resolved) return

    var minute by remember { mutableIntStateOf(DayClock.minuteOfDay(log.loggedAt)) }
    val timeRow: @Composable () -> Unit = {
        TimeRow(label = stringResource(R.string.food_time), minuteOfDay = minute, onChange = { minute = it })
    }

    fun update(updated: FoodLog) {
        val moment = Util.momentOf(LocalDate.parse(log.date), minute)
        Database.getInstance(context).updateFood(updated.copy(id = log.id, date = log.date, meal = log.meal, loggedAt = moment))
        toast.show(context.getString(R.string.food_updated), ToastKind.SUCCESS)
        onDismiss()
    }

    val current = item
    if (current != null && log.grams != null) {
        AmountDialog(current, initialGrams = log.grams, onSave = ::update, onDismiss = onDismiss, header = timeRow, initialValues = Nutrition.of(log))
    } else {
        QuickAddDialog(initial = log, onSave = ::update, onDismiss = onDismiss, header = timeRow)
    }
}

@Composable
fun FoodDayToggle(date: String, incompleteDays: Set<String>, modifier: Modifier = Modifier) {
    val incomplete = date in incompleteDays
    LinkText(
        text = stringResource(if (incomplete) R.string.food_day_incomplete else R.string.food_day_complete),
        color = if (incomplete) MaterialTheme.colorScheme.error else TaroTheme.colors.goal,
        onClick = { AppPreferences.setFoodDayIncomplete(date, !incomplete) },
        icon = if (incomplete) R.drawable.ic_close else R.drawable.ic_check,
        modifier = modifier,
        info = infoOf(R.string.info_incomplete_title, R.string.info_incomplete),
    )
}
