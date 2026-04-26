package com.example.todolist.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todolist.R
import com.example.todolist.ui.theme.AppColors

@Composable
fun ProgressSection(
    completed: Int,
    total: Int,
    modifier: Modifier = Modifier
) {
    val isComplete = completed == total && total > 0

    val borderColor by animateColorAsState(
        targetValue = if (isComplete) AppColors.Purple else AppColors.GoldDark,
        animationSpec = tween(400),
        label = "circle_border"
    )

    val textColor by animateColorAsState(
        targetValue = if (isComplete) AppColors.Purple else AppColors.BrownDark,
        animationSpec = tween(400),
        label = "circle_text"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .size(118.dp)
                .clip(CircleShape)
                .background(AppColors.Parchment)
                .border(7.dp, borderColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "$completed/$total",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
                Text(
                    "COMPLETED",
                    fontSize = 9.sp,
                    color = AppColors.BrownLight,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.Center,
        ) {
            val slotCount = 4
            val fillCount = if (total == 0) 0
            else ((completed.toFloat() / total) * slotCount).toInt()
                .coerceAtMost(slotCount)

            for (i in 0 until slotCount) {
                val active = i < fillCount
                DiamondIcon(active = active)
                if (i < slotCount - 1) Spacer(Modifier.width(14.dp))
            }
        }
    }
}

@Composable
fun DiamondIcon(active: Boolean) {
    val scale by animateFloatAsState(
        targetValue = if (active) 1.15f else 1f,
        animationSpec = tween(300),
        label = "diamond_scale"
    )

    val alpha by animateFloatAsState(
        targetValue = if (active) 1f else 0.55f,
        animationSpec = tween(400),
        label = "diamond_alpha"
    )

    val colorFilter = if (active) null else ColorFilter.colorMatrix(
        ColorMatrix().apply { setToSaturation(0f) }
    )

    Image(
        painter = painterResource(R.drawable.ic_dailytask),
        contentDescription = null,
        modifier = Modifier
            .size(38.dp)
            .scale(scale)
            .alpha(alpha),
        colorFilter = colorFilter
    )
}
