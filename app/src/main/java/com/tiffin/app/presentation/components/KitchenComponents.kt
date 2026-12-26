package com.tiffin.app.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tiffin.app.R
import com.tiffin.app.domain.Kitchen
import com.tiffin.app.presentation.theme.*

@Composable
fun MealPhoto(id: String, modifier: Modifier) {
    AsyncImage(
        model = "file:///android_asset/photos/$id.webp",
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.background(Line),
    )
}

@Composable
fun DietMark(vegetarian: Boolean, inverted: Boolean = false) {
    val color = if (inverted) Paper else if (vegetarian) Color(0xFF20703C) else Color(0xFFAB4025)
    Canvas(Modifier.size(14.dp).border(1.dp, color, RoundedCornerShape(3.dp))) {
        val w = size.width
        if (vegetarian) drawCircle(color, w * .27f)
        else
            drawPath(
                Path().apply {
                    moveTo(w * .5f, w * .18f)
                    lineTo(w * .83f, w * .76f)
                    lineTo(w * .17f, w * .76f)
                    close()
                },
                color,
            )
    }
}

@Composable
fun KitchenInfo(kitchen: Kitchen) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        DietMark(kitchen.vegetarian)
        Text(
            if (kitchen.vegetarian) stringResource(R.string.veg)
            else stringResource(R.string.non_veg),
            color = Muted,
            fontSize = 14.sp,
        )
        Text("·", color = Muted)
        Text(kitchen.cuisine, color = Muted, fontSize = 14.sp)
    }
}

@Composable
fun Rating(kitchen: Kitchen, modifier: Modifier = Modifier) {
    Text(
        "★  ${kitchen.rating}",
        color = Color.White,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Bold,
        modifier =
            modifier
                .background(Forest, RoundedCornerShape(8.dp))
                .padding(horizontal = 9.dp, vertical = 4.dp),
    )
}

@Composable
fun RoundAction(onClick: () -> Unit, modifier: Modifier = Modifier, close: Boolean = false) {
    IconButton(onClick, modifier.size(48.dp).background(Paper, CircleShape)) {
        Icon(
            painterResource(if (close) R.drawable.close else R.drawable.back),
            contentDescription =
                if (close) stringResource(R.string.close) else stringResource(R.string.back),
        )
    }
}

@Composable
fun PrimaryButton(label: String, onClick: () -> Unit, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
        shape = RoundedCornerShape(16.dp),
    ) {
        Text(label, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    }
}
