package com.tiffin.app.presentation.kitchendetail

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tiffin.app.R
import com.tiffin.app.domain.Kitchen
import com.tiffin.app.presentation.components.*
import com.tiffin.app.presentation.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val weekday = DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH)

@Composable
fun KitchenDetailScreen(
    kitchen: Kitchen,
    today: LocalDate,
    member: Boolean,
    onBack: () -> Unit,
    onSubscribe: () -> Unit,
) {
    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Box {
                MealPhoto(
                    kitchen.id,
                    Modifier.fillMaxWidth().heightIn(max = 300.dp).aspectRatio(1.63f),
                )
                RoundAction(onBack, Modifier.padding(14.dp))
            }
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        kitchen.name,
                        style = MaterialTheme.typography.headlineLarge,
                        modifier = Modifier.weight(1f),
                    )
                    Rating(kitchen)
                }
                Spacer(Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { KitchenInfo(kitchen) }
                    Text(
                        stringResource(R.string.detail_price, kitchen.price),
                        color = Forest,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    kitchen.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted,
                )
                Spacer(Modifier.height(20.dp))
                Text(
                    stringResource(R.string.weekly_menu),
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(Modifier.height(12.dp))
                WeeklyMenu(kitchen, today, member, onSubscribe)
            }
        }
        HorizontalDivider()
        if (member) {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.tiffin), null, Modifier.size(28.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    stringResource(R.string.member_active),
                    color = Forest,
                    fontWeight = FontWeight.Bold,
                )
            }
        } else {
            Column(
                Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(stringResource(R.string.unlock), color = Muted, fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                PrimaryButton(stringResource(R.string.subscribe), onSubscribe)
            }
        }
    }
}

@Composable
private fun WeeklyMenu(
    kitchen: Kitchen,
    today: LocalDate,
    member: Boolean,
    onSubscribe: () -> Unit,
) {
    var offset by rememberSaveable(today, kitchen.id) { mutableIntStateOf(0) }
    val selected = today.plusDays(offset.toLong())
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        repeat(7) { index ->
            val day = today.plusDays(index.toLong())
            val active = offset == index
            val locked = index != 0 && !member
            Column(
                Modifier.widthIn(min = 48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (active) Forest else Paper)
                    .selectable(selected = active, role = Role.Tab) {
                        if (locked) onSubscribe() else offset = index
                    }
                    .semantics {
                        contentDescription =
                            "${day.dayOfWeek} ${day.dayOfMonth}" +
                                if (locked) ", subscription required" else ""
                    }
                    .padding(vertical = 10.dp, horizontal = 3.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    weekday.format(day),
                    color = if (active) Paper else Muted,
                    style = MaterialTheme.typography.labelMedium,
                )
                Spacer(Modifier.height(5.dp))
                if (locked) {
                    Icon(painterResource(R.drawable.lock), null, Modifier.size(20.dp), tint = Muted)
                } else {
                    Text(
                        day.dayOfMonth.toString(),
                        color = if (active) Paper else Ink,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 20.sp,
                    )
                }
            }
        }
    }
    Spacer(Modifier.height(16.dp))
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Sage).padding(18.dp)
    ) {
        Text(
            if (offset == 0) stringResource(R.string.today_tiffin)
            else stringResource(R.string.day_meal, selected.dayOfWeek.toString()),
            color = Forest,
            style = MaterialTheme.typography.labelMedium,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(6.dp))
        Text(kitchen.mealOn(selected.dayOfWeek), fontWeight = FontWeight.Bold, fontSize = 19.sp)
        Spacer(Modifier.height(3.dp))
        Text(kitchen.sides, color = Forest, style = MaterialTheme.typography.bodyMedium)
    }
    if (member) {
        Spacer(Modifier.height(22.dp))
        Text(stringResource(R.string.delivery_slots), style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(6.dp))
        Text(stringResource(R.string.slot_times), color = Muted)
    }
}
