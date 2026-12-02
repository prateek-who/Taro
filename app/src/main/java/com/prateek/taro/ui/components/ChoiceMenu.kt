package com.prateek.taro.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import com.prateek.taro.R
import com.prateek.taro.ui.theme.TaroTheme

@Composable
fun <T> ChoiceMenu(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit, color: Color, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    val spacing = TaroTheme.spacing
    val type = TaroTheme.text
    val iconSize = with(LocalDensity.current) { type.meterValue.lineHeight.toDp() }
    Box(modifier) {
        LinkText(
            text = options.firstOrNull { it.first == selected }?.second.orEmpty(),
            color = color,
            onClick = { open = true },
            trailingIcon = R.drawable.ic_expand_more,
        )
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            shape = RoundedCornerShape(spacing.loose + spacing.tight),
            containerColor = TaroTheme.colors.dialogSurface,
            shadowElevation = spacing.gap,
        ) {
            options.forEach { (value, label) ->
                val on = value == selected
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.tight)
                        .clip(RoundedCornerShape(spacing.gap))
                        .clickable {
                            open = false
                            onSelect(value)
                        }
                        .padding(horizontal = spacing.gap, vertical = spacing.gap),
                ) {
                    Text(label, style = type.meterValue, color = if (on) color else MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(spacing.wide))
                    Icon(
                        painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier
                            .size(iconSize)
                            .alpha(if (on) 1f else 0f),
                    )
                }
            }
        }
    }
}
