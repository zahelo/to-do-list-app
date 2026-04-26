package com.example.todolist.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todolist.R
import com.example.todolist.data.Task
import com.example.todolist.ui.theme.AppColors
import com.example.todolist.util.formatDeadline


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskCard(
    task: Task,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    // State untuk swipe behavior
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            // Hanya terima swipe
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else {
                false
            }
        },
        // Threshold: seberapa jauh harus digeser baru dianggap "dismiss"
        positionalThreshold = { totalDistance -> totalDistance * 0.5f }
    )

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier,
        // Disable swipe ke kanan
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,

        backgroundContent = { SwipeBackground(dismissState) },
    ) {

        TaskCardContent(task = task, onToggle = onToggle)
    }
}

/**
 * Background merah akan muncul di belakang card pada saat diswicpe
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeBackground(dismissState: SwipeToDismissBoxState) {
    val isActive = dismissState.targetValue == SwipeToDismissBoxValue.EndToStart
    val bgColor by animateColorAsState(
        targetValue = if (isActive) AppColors.Urgent
        else AppColors.Urgent.copy(alpha = 0.4f),
        animationSpec = tween(200),
        label = "swipe_bg"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.Delete,
                contentDescription = "Delete",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                "Delete",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun TaskCardContent(
    task: Task,
    onToggle: () -> Unit,
) {
    val bgColor by animateColorAsState(
        targetValue = if (task.isDone) AppColors.ParchmentDark else AppColors.ParchmentLight,
        animationSpec = tween(250),
        label = "card_bg"
    )
    val titleColor by animateColorAsState(
        targetValue = if (task.isDone) AppColors.Purple else AppColors.BrownDark,
        animationSpec = tween(250),
        label = "title_color"
    )
    val bulletColor by animateColorAsState(
        targetValue = if (task.isDone) AppColors.Purple else AppColors.BrownMid,
        animationSpec = tween(250),
        label = "bullet_color"
    )

    Card(
        modifier = Modifier,
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (task.isDone) AppColors.GoldDark.copy(alpha = 0.6f)
            else AppColors.BorderTan
        ),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {

            Column(modifier = Modifier.weight(1f)) {

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .rotate(45f)
                            .background(bulletColor)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        task.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = titleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textDecoration = if (task.isDone) TextDecoration.LineThrough else null,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (task.location.isNotEmpty()) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = AppColors.BrownLight,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            task.location,
                            fontSize = 12.sp,
                            color = AppColors.BrownLight,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    Text(
                        "★".repeat(task.difficulty),
                        fontSize = 11.sp,
                        color = AppColors.StarGold,
                        letterSpacing = 1.sp
                    )
                    formatDeadline(task.deadline)?.let { (text, urgent) ->
                        DeadlineChip(text, urgent)
                    }
                }
            }

            Spacer(Modifier.width(8.dp))

            // Reward
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                RewardBox(
                    iconRes = R.drawable.ic_gems,
                    bgColor = AppColors.GemBoxBg,
                    value = task.rewards,
                    dim = task.isDone
                )
            }

            Spacer(Modifier.width(8.dp))

            // Check box
            CircularCheckbox(
                checked = task.isDone,
                onCheckedChange = { onToggle() }
            )
        }
    }
}

@Composable
fun CircularCheckbox(
    checked: Boolean,
    onCheckedChange: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (checked) AppColors.Purple else Color.Transparent,
        animationSpec = tween(250),
        label = "checkbox_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) AppColors.Purple else AppColors.BrownLight.copy(alpha = 0.5f),
        animationSpec = tween(250),
        label = "checkbox_border"
    )

    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(2.dp, borderColor, CircleShape)
            .clickable { onCheckedChange() },
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                Icons.Default.Check,
                contentDescription = "Done",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun DeadlineChip(text: String, urgent: Boolean) {
    val bg = if (urgent) AppColors.Urgent.copy(alpha = 0.15f)
    else AppColors.BrownLight.copy(alpha = 0.12f)
    val fg = if (urgent) AppColors.Urgent else AppColors.BrownLight

    Row(
        modifier = Modifier
            .background(bg, RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Default.Schedule,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(10.dp)
        )
        Spacer(Modifier.width(3.dp))
        Text(text, fontSize = 10.sp, color = fg, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun RewardBox(
    iconRes: Int,
    bgColor: Color,
    value: Int?,
    dim: Boolean
) {
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (dim) 0.5f else 1f),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(30.dp)
            )
            if (value != null) {
                Text(
                    "$value",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFE0A0),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-6).dp, y = 3.dp)
                )
            }
        }
    }
}