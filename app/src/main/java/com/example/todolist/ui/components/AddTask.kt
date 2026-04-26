package com.example.todolist.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.todolist.ui.theme.AppColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onCreate: (title: String, location: String, deadline: Long, rewards: Int, difficulty: Int) -> Unit
) {
    var title      by remember { mutableStateOf("") }
    var location   by remember { mutableStateOf("") }
    var deadline   by remember { mutableLongStateOf(0L) }
    var gemIdx   by remember { mutableIntStateOf(2) }  // default 60
    var diffIdx    by remember { mutableIntStateOf(1) }  // default Medium
    var titleError by remember { mutableStateOf(false) }

    val gemOptions = listOf(20, 40, 60, 100)
    val diffLabels   = listOf("Easy ★", "Medium ★★", "Hard ★★★")
    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            shape  = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.ParchmentLight),
            border = BorderStroke(2.dp, AppColors.BottomBarBg),
        ) {
            Column {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(AppColors.BottomBarBg, AppColors.BrownMid)
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                "New Task",
                                color = AppColors.ParchmentLight,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Form
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Title
                    FormLabel("TASK TITLE", required = true)
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            titleError = false
                        },
                        placeholder = {
                            Text(
                                "Ex: Belajar kotlin",
                                fontSize = 14.sp,
                                color = AppColors.BrownLight.copy(alpha = 0.6f)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        isError = titleError,
                        singleLine = true,
                        shape = RoundedCornerShape(7.dp),
                        colors = appFieldColors()
                    )

                    // Location
                    FormLabel("LOCATION")
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        placeholder = {
                            Text(
                                "Ex: Kamar kos",
                                fontSize = 14.sp,
                                color = AppColors.BrownLight.copy(alpha = 0.6f)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(7.dp),
                        colors = appFieldColors()
                    )

                    // Deadline picker
                    FormLabel("DEADLINE")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(7.dp))
                            .background(Color(0xFFFAF4E8))
                            .border(1.5.dp, AppColors.BorderTan, RoundedCornerShape(7.dp))
                            .clickable {
                                showDateTimePicker(context) { millis ->
                                    deadline = millis
                                }
                            }
                            .padding(horizontal = 11.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = AppColors.BrownLight,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (deadline == 0L) "Tap to choose deadline"
                            else SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date(deadline)),
                            fontSize = 14.sp,
                            color = if (deadline == 0L) AppColors.BrownLight.copy(alpha = 0.7f)
                            else AppColors.BrownDark
                        )
                        Spacer(Modifier.weight(1f))
                        if (deadline != 0L) {
                            Text(
                                "Delete",
                                fontSize = 11.sp,
                                color = AppColors.Urgent,
                                modifier = Modifier.clickable { deadline = 0L }
                            )
                        }
                    }

                    // reward
                    FormLabel("TOTAL REWARDS GEM")
                    SegmentedButtons(
                        options = gemOptions.map { it.toString() },
                        selectedIndex = gemIdx,
                        onSelect = { gemIdx = it }
                    )

                    // Difficulty
                    FormLabel("DIFFICULTY")
                    SegmentedButtons(
                        options = diffLabels,
                        selectedIndex = diffIdx,
                        onSelect = { diffIdx = it }
                    )
                }

                // Actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(42.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppColors.BorderTan,
                            contentColor   = AppColors.BrownMid
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Cancel", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                titleError = true
                                return@Button
                            }
                            onCreate(title, location, deadline, gemOptions[gemIdx], diffIdx + 1)
                        },
                        modifier = Modifier.weight(1.4f).height(42.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppColors.SuccessGreen,
                            contentColor   = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Add Task", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun FormLabel(label: String, required: Boolean = false) {
    Row {
        Text(
            label,
            fontSize = 11.sp,
            color = AppColors.BrownMid,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        if (required) {
            Text(" *", color = AppColors.Urgent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun appFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor   = AppColors.Purple,
    unfocusedBorderColor = AppColors.BorderTan,
    focusedContainerColor   = Color(0xFFFAF4E8),
    unfocusedContainerColor = Color(0xFFFAF4E8),
    focusedTextColor    = AppColors.BrownDark,
    unfocusedTextColor  = AppColors.BrownDark,
    errorBorderColor    = AppColors.Urgent,
)

@Composable
fun SegmentedButtons(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        options.forEachIndexed { i, label ->
            val selected = i == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(
                        if (selected) AppColors.Purple else AppColors.Parchment
                    )
                    .border(
                        1.5.dp,
                        if (selected) AppColors.PurpleDark else AppColors.BorderTan,
                        RoundedCornerShape(7.dp)
                    )
                    .clickable { onSelect(i) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    fontSize = 12.sp,
                    color = if (selected) Color.White else AppColors.BrownMid,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/** Helper - Show native Android DatePicker + TimePicker */
private fun showDateTimePicker(
    context: android.content.Context,
    onPicked: (Long) -> Unit
) {
    val cal = Calendar.getInstance()
    DatePickerDialog(
        context,
        { _, year, month, day ->
            TimePickerDialog(
                context,
                { _, hour, minute ->
                    cal.set(year, month, day, hour, minute, 0)
                    onPicked(cal.timeInMillis)
                },
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                true
            ).show()
        },
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH),
        cal.get(Calendar.DAY_OF_MONTH)
    ).show()
}
