package com.tiffin.app.presentation.kitchenlist

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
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

private enum class Diet(val label: Int, val veg: Boolean?) {
    All(R.string.all, null),
    Veg(R.string.veg, true),
    Meat(R.string.non_veg, false),
}

@Composable
fun KitchenListScreen(
    kitchens: List<Kitchen>,
    today: LocalDate,
    member: Boolean,
    onOpen: (String) -> Unit,
) {
    var diet by rememberSaveable { mutableStateOf(Diet.All) }
    val listState = rememberLazyListState()
    val filtered =
        remember(diet, kitchens) {
            kitchens.filter { diet.veg == null || it.vegetarian == diet.veg }
        }
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().safeDrawingPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        item(key = "header") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.tiffin), null, Modifier.size(32.dp))
                Spacer(Modifier.width(7.dp))
                Text(
                    stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Forest,
                )
                Spacer(Modifier.weight(1f))
                if (member) {
                    Text(
                        stringResource(R.string.member),
                        color = Forest,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.background(Sage, CircleShape).padding(13.dp, 5.dp),
                    )
                } else {
                    Image(painterResource(R.drawable.sun), null)
                    Spacer(Modifier.width(7.dp))
                    Text(
                        today.format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH)),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
            Spacer(Modifier.height(23.dp))
            Text(
                stringResource(R.string.list_title),
                style = MaterialTheme.typography.headlineLarge,
            )
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()).selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Diet.entries.forEach { choice -> Filter(choice, choice == diet) { diet = choice } }
            }
        }
        items(filtered, key = { it.id }) { kitchen -> KitchenRow(kitchen) { onOpen(kitchen.id) } }
        if (filtered.isEmpty())
            item {
                Text(stringResource(R.string.filter_empty))
                TextButton(onClick = { diet = Diet.All }) {
                    Text(stringResource(R.string.clear_filter))
                }
            }
    }
}

@Composable
private fun Filter(choice: Diet, active: Boolean, onSelect: () -> Unit) {
    Row(
        Modifier.heightIn(min = 48.dp)
            .clip(CircleShape)
            .selectable(active, role = Role.RadioButton, onClick = onSelect),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier.background(if (active) Forest else Color.White, CircleShape)
                .border(1.dp, if (active) Forest else Line, CircleShape)
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            choice.veg?.let { DietMark(it, active) }
            Text(
                stringResource(choice.label),
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = if (active) Color.White else Ink,
            )
        }
    }
}

@Composable
private fun KitchenRow(kitchen: Kitchen, onClick: () -> Unit) {
    val action = stringResource(R.string.view_menu)
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(role = Role.Button, onClickLabel = action, onClick = onClick)
    ) {
        Box {
            MealPhoto(
                kitchen.id,
                Modifier.fillMaxWidth()
                    .heightIn(max = 250.dp)
                    .aspectRatio(2.15f)
                    .clip(RoundedCornerShape(18.dp)),
            )
            Rating(kitchen, Modifier.align(Alignment.TopEnd).padding(12.dp))
        }
        Row(
            Modifier.fillMaxWidth().padding(start = 3.dp, end = 3.dp, top = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(kitchen.name, style = MaterialTheme.typography.titleLarge)
                KitchenInfo(kitchen)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    stringResource(R.string.price, kitchen.price),
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Forest,
                )
                Text(stringResource(R.string.per_tiffin), color = Muted, fontSize = 13.sp)
            }
        }
    }
}
