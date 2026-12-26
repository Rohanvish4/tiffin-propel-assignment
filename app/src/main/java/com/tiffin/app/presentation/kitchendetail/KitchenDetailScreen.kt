package com.tiffin.app.presentation.kitchendetail

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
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
                MealPhoto(kitchen.id, Modifier.fillMaxWidth().heightIn(max = 300.dp).aspectRatio(1.63f))
                RoundAction(onBack, Modifier.padding(14.dp))
            }
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(kitchen.name, style = MaterialTheme.typography.headlineLarge,
                        modifier = Modifier.weight(1f))
                    Rating(kitchen)
                }
                Spacer(Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { KitchenInfo(kitchen) }
                    Text("₹${kitchen.price} / tiffin", color = Forest, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(24.dp))
                Text("Weekly menu", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(12.dp))
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(Sage).padding(16.dp)) {
                    Text("TODAY’S TIFFIN", color = Forest, style = MaterialTheme.typography.labelMedium,
                        letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(kitchen.mealOn(today.dayOfWeek), fontWeight = FontWeight.Bold, fontSize = 19.sp)
                    Spacer(Modifier.height(3.dp))
                    Text(kitchen.sides, color = Forest, style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(Modifier.height(8.dp))
                for (offset in 1L..6L) {
                    val date = today.plusDays(offset)
                    Row(Modifier.fillMaxWidth().padding(vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(weekday.format(date), color = Muted, modifier = Modifier.widthIn(min = 55.dp))
                        if (member) {
                            Text(kitchen.mealOn(date.dayOfWeek), fontWeight = FontWeight.Medium)
                        } else {
                            Text("Members only", modifier = Modifier.weight(1f), color = Muted,
                                style = MaterialTheme.typography.bodyMedium)
                            Icon(painterResource(R.drawable.lock), null, tint = Muted)
                        }
                    }
                    if (offset < 6) HorizontalDivider()
                }
            }
        }
        HorizontalDivider()
        if (member) {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.tiffin), null, Modifier.size(28.dp))
                Spacer(Modifier.width(10.dp))
                Text("Membership active", color = Forest, fontWeight = FontWeight.Bold)
            }
        } else {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Unlock the full week and delivery slots", color = Muted, fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                PrimaryButton("Subscribe for ₹1", onSubscribe)
            }
        }
    }
}
