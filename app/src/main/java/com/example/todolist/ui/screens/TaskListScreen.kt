package com.example.todolist.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todolist.R
import com.example.todolist.ui.components.AddTaskDialog
import com.example.todolist.ui.components.ProgressSection
import com.example.todolist.ui.components.TaskCard
import com.example.todolist.ui.theme.AppColors
import com.example.todolist.viewmodel.SortMode
import com.example.todolist.viewmodel.TaskViewModel
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton

@Composable
fun TaskListScreen(vm: TaskViewModel = viewModel()) {
    var showAddDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    vm.toastMessage?.let { msg ->
        LaunchedEffect(msg) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            vm.clearToast()
        }
    }
    Scaffold(
        containerColor = AppColors.Parchment,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = AppColors.Purple,
                contentColor = Color.White,
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp)
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add Task",
                    modifier = Modifier.size(28.dp)
                )
            }
        },

    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            HeaderSection(
                currentSortLabel = vm.sortMode.label,
                allSortOptions = SortMode.entries,
                onSortSelected = { mode -> vm.selectSortMode(mode) },
                onMarkAllDone = { vm.markAllDone() }
            )

            HorizontalDivider(
                color = AppColors.BorderSoft.copy(alpha = 0.7f),
                thickness = 1.dp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

//            // Counter reward
//            rewardCounter(totalEarned = vm.totalPrimoEarned)


            ProgressSection(
                completed = vm.completedCount,
                total     = vm.totalCount
            )

            if (vm.tasks.isEmpty()) {
                EmptyState()
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 90.dp)
                ) {
                    items(vm.tasks, key = { it.id }) { task ->
                        TaskCard(
                            task     = task,
                            onToggle = { vm.toggleTaskDone(task.id) },
                            onDelete = { vm.deleteTask(task.id) }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddTaskDialog(
            onDismiss = { showAddDialog = false },
            onCreate = { title, loc, dl, primo, diff ->
                vm.addTask(title, loc, dl, primo, diff)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun HeaderSection(
    currentSortLabel: String,
    allSortOptions: List<com.example.todolist.viewmodel.SortMode>,
    onSortSelected: (com.example.todolist.viewmodel.SortMode) -> Unit,
    onMarkAllDone: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var confirmDialogOpen by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 32.dp, bottom = 10.dp, start = 20.dp, end = 20.dp)
    ) {
        // Title di tengah
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Daily Quest",
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.BrownMid,
                textAlign = TextAlign.Center,
                lineHeight = 46.sp
            )
            Spacer(Modifier.height(4.dp))
        }

        // Mark All Done button di pojok kiri atas
        Column(
            modifier = Modifier.align(Alignment.TopStart),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IconButton(
                onClick = { confirmDialogOpen = true },
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        AppColors.ParchmentLight,
                        shape = CircleShape
                    )
                    .border(
                        1.5.dp,
                        AppColors.BorderTan,
                        CircleShape
                    )
            ) {
                Icon(
                    Icons.Default.DoneAll,
                    contentDescription = "Mark all done",
                    tint = AppColors.Purple,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                "Mark All",
                fontSize = 9.sp,
                color = AppColors.BrownLight,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        // Sort button di pojok kanan atas
        Box(modifier = Modifier.align(Alignment.TopEnd)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            AppColors.ParchmentLight,
                            shape = CircleShape
                        )
                        .border(
                            1.5.dp,
                            AppColors.BorderTan,
                            CircleShape
                        )
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Sort,
                        contentDescription = "Sort tasks",
                        tint = AppColors.BrownMid,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    currentSortLabel,
                    fontSize = 9.sp,
                    color = AppColors.BrownLight,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                modifier = Modifier.background(AppColors.ParchmentLight)
            ) {
                Text(
                    "SORT BY",
                    fontSize = 10.sp,
                    letterSpacing = 1.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.BrownLight,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                Divider(color = AppColors.BorderTan.copy(alpha = 0.5f))

                allSortOptions.forEach { mode ->
                    val isSelected = mode.label == currentSortLabel
                    DropdownMenuItem(
                        text = {
                            Text(
                                mode.label,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) AppColors.Purple else AppColors.BrownDark
                            )
                        },
                        onClick = {
                            onSortSelected(mode)
                            menuExpanded = false
                        },
                        leadingIcon = if (isSelected) {
                            {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    tint = AppColors.Purple,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else null
                    )
                }
            }
        }
    }

    // Dialog konfirmasi
    if (confirmDialogOpen) {
        AlertDialog(
            onDismissRequest = { confirmDialogOpen = false },
            containerColor = AppColors.ParchmentLight,
            title = {
                Text(
                    "Mark All as Done?",
                    fontWeight = FontWeight.Bold,
                    color = AppColors.BrownDark
                )
            },
            text = {
                Text(
                    "All task will be marked as done. Proceed?",
                    color = AppColors.BrownMid
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onMarkAllDone()
                        confirmDialogOpen = false
                    }
                ) {
                    Text(
                        "Yes, Mark All",
                        color = AppColors.Purple,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDialogOpen = false }) {
                    Text("Cancel", color = AppColors.BrownLight)
                }
            }
        )
    }
}

@Composable
private fun EmptyState() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "⚔",
                fontSize = 48.sp,
                color = AppColors.BrownLight.copy(alpha = 0.5f)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "No task yet.\nTap + to create your first task!",
                fontSize = 13.sp,
                color = AppColors.BrownLight,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
        }
    }
}
