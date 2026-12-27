package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DriveFileMove
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Routine
import com.example.data.model.RoutineFolder
import com.example.data.model.UiState
import com.example.ui.components.HevyActionBottomSheet
import com.example.ui.components.HevyConfirmDialog
import com.example.ui.components.HevyIcons
import com.example.ui.components.HevySheetAction
import com.example.ui.theme.PrGold

@Composable
fun WorkoutTabScreen(
    foldersState: UiState<List<RoutineFolder>>,
    routinesState: UiState<List<Routine>>,
    onStartEmptyWorkout: () -> Unit,
    onStartRoutine: (Routine) -> Unit,
    onOpenRoutineDetail: (Routine) -> Unit,
    onCreateNewRoutine: (folderId: String) -> Unit,
    onEditRoutine: (Routine) -> Unit,
    onDuplicateRoutine: (Routine) -> Unit,
    onDeleteRoutine: (String) -> Unit,
    onMoveRoutine: (Routine, String) -> Unit,
    onCreateFolder: (String) -> Unit,
    onRenameFolder: (String, String) -> Unit,
    onDeleteFolder: (String) -> Unit,
    onInstallSixDaySplit: () -> Unit,
    onOpenExploreExercises: () -> Unit,
    onOpenPlateCalculator: () -> Unit,
    onRetrySync: () -> Unit = {},
    contentBottomPadding: PaddingValues = PaddingValues(bottom = 24.dp),
) {
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var renamingFolder by remember { mutableStateOf<RoutineFolder?>(null) }
    var folderMenuTarget by remember { mutableStateOf<RoutineFolder?>(null) }
    var routineMenuTarget by remember { mutableStateOf<Routine?>(null) }
    var deletingRoutineTarget by remember { mutableStateOf<Routine?>(null) }
    var movingRoutine by remember { mutableStateOf<Routine?>(null) }
    val collapsedFolders = remember { mutableStateMapOf<String, Boolean>() }
    var uncatCollapsed by remember { mutableStateOf(false) }
    var showProUnlockedDialog by remember { mutableStateOf(false) }

    val folders = (foldersState as? UiState.Success)?.data.orEmpty()
    val routines = (routinesState as? UiState.Success)?.data.orEmpty()
    val folderIds = remember(folders) { folders.map { it.id }.toSet() }
    val uncategorizedRoutines = remember(routines, folderIds) {
        routines.filter { it.folderId.isBlank() || it.folderId !in folderIds }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = contentBottomPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Hevy Top Header ("Workout v" + Plate Calc + Unlocked PRO badge, recording 00:00)
            item(key = "header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable {
                                val allCollapsed = folders.all { collapsedFolders[it.id] == true } && uncatCollapsed
                                folders.forEach { collapsedFolders[it.id] = !allCollapsed }
                                uncatCollapsed = !allCollapsed
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Workout",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = "Toggle routine folders",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        IconButton(
                            onClick = onOpenPlateCalculator,
                            modifier = Modifier.testTag("open_plate_calculator_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Calculate,
                                contentDescription = "Plate Calculator",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp),
                            )
                        }

                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { showProUnlockedDialog = true }
                                .testTag("pro_unlocked_badge"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                color = PrGold,
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Text(
                                    text = "PRO",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.Black,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Hevy Full-Width Dark "+ Start Empty Workout" Button (recording 00:00)
            item(key = "quick_start") {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clickable { onStartEmptyWorkout() }
                        .testTag("start_empty_workout_button"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Start Empty Workout",
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }

            // Routines Header + Folder Icon + [New Routine] / [Explore] Row (recording 00:00)
            item(key = "routines_header") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Routines",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        IconButton(
                            onClick = { showCreateFolderDialog = true },
                            modifier = Modifier.testTag("new_folder_icon_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CreateNewFolder,
                                contentDescription = "Create routine folder",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { onCreateNewRoutine("") }
                                .testTag("new_routine_button"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Description,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "New Routine",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { onOpenExploreExercises() }
                                .testTag("explore_exercises_button"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Explore",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            if (routinesState is UiState.Loading) {
                item(key = "loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else if (routinesState is UiState.Error) {
                item(key = "error") {
                    val friendlyHint = if (routinesState.message.contains("PERMISSION_DENIED", ignoreCase = true)) {
                        "Cloud access was denied while loading your routines. Tap Retry to refresh your session."
                    } else {
                        routinesState.message
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = friendlyHint,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Button(
                                onClick = onRetrySync,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("workout_retry_sync_button"),
                            ) {
                                Text("Retry", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            } else {
                // Collapsible Routine Folders
                items(folders, key = { "folder_${it.id}" }) { folder ->
                    val folderRoutines = routines.filter { it.folderId == folder.id }
                    val isCollapsed = collapsedFolders[folder.id] == true

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { collapsedFolders[folder.id] = !isCollapsed }
                                .padding(top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = if (isCollapsed) Icons.Filled.ExpandMore else Icons.Filled.ExpandLess,
                                    contentDescription = if (isCollapsed) "Expand folder" else "Collapse folder",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "${folder.name} (${folderRoutines.size})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            IconButton(onClick = { folderMenuTarget = folder }) {
                                Icon(
                                    imageVector = Icons.Filled.MoreHoriz,
                                    contentDescription = "Folder options",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        AnimatedVisibility(visible = !isCollapsed) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                if (folderRoutines.isEmpty()) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = "Empty folder",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            TextButton(onClick = { onCreateNewRoutine(folder.id) }) {
                                                Text("+ Add Routine")
                                            }
                                        }
                                    }
                                } else {
                                    folderRoutines.forEach { routine ->
                                        HevyRoutineCard(
                                            routine = routine,
                                            onOpenDetail = { onOpenRoutineDetail(routine) },
                                            onStart = { onStartRoutine(routine) },
                                            onOpenMenu = { routineMenuTarget = routine },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Uncategorized Routines ("My Routines")
                if (uncategorizedRoutines.isNotEmpty()) {
                    item(key = "uncat_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { uncatCollapsed = !uncatCollapsed }
                                .padding(top = 6.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = if (uncatCollapsed) Icons.Filled.ExpandMore else Icons.Filled.ExpandLess,
                                contentDescription = if (uncatCollapsed) "Expand" else "Collapse",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "My Routines (${uncategorizedRoutines.size})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    if (!uncatCollapsed) {
                        items(uncategorizedRoutines, key = { "routine_${it.id}" }) { routine ->
                            HevyRoutineCard(
                                routine = routine,
                                onOpenDetail = { onOpenRoutineDetail(routine) },
                                onStart = { onStartRoutine(routine) },
                                onOpenMenu = { routineMenuTarget = routine },
                            )
                        }
                    }
                }

                // Empty State
                if (routines.isEmpty()) {
                    item(key = "empty_routines") {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = HevyIcons.Dumbbell,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(38.dp),
                                )
                                Text(
                                    text = "No routines yet",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = "Create unlimited workout routines or load the ready-made 6-day Push / Pull / Legs split.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(Modifier.height(4.dp))
                                OutlinedButton(
                                    onClick = onInstallSixDaySplit,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("load_6day_split_button"),
                                ) {
                                    Text("Load 6-Day Split")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Routine Overflow Bottom Sheet (matching Hevy recording 01:23)
    routineMenuTarget?.let { routine ->
        val actions = buildList {
            add(
                HevySheetAction(
                    label = "Duplicate Routine",
                    icon = Icons.Filled.ContentCopy,
                    onClick = { onDuplicateRoutine(routine) },
                )
            )
            add(
                HevySheetAction(
                    label = "Edit Routine",
                    icon = Icons.Filled.Edit,
                    onClick = { onEditRoutine(routine) },
                )
            )
            if (folders.isNotEmpty()) {
                add(
                    HevySheetAction(
                        label = "Move to Folder",
                        icon = Icons.Filled.DriveFileMove,
                        onClick = { movingRoutine = routine },
                    )
                )
            }
            add(
                HevySheetAction(
                    label = "Delete Routine",
                    icon = Icons.Filled.Delete,
                    destructive = true,
                    onClick = { deletingRoutineTarget = routine },
                )
            )
        }
        HevyActionBottomSheet(
            title = routine.title,
            actions = actions,
            onDismiss = { routineMenuTarget = null },
        )
    }

    // Hevy Delete Routine Confirmation Dialog (matching recording 01:24)
    deletingRoutineTarget?.let { routine ->
        HevyConfirmDialog(
            message = "Are you sure you want to delete this routine?",
            confirmLabel = "Delete Routine",
            destructive = true,
            onConfirm = {
                onDeleteRoutine(routine.id)
                deletingRoutineTarget = null
            },
            onDismiss = { deletingRoutineTarget = null },
        )
    }

    // Folder Overflow Bottom Sheet
    folderMenuTarget?.let { folder ->
        HevyActionBottomSheet(
            title = folder.name,
            actions = listOf(
                HevySheetAction(
                    label = "Add Routine to Folder",
                    icon = Icons.Filled.Add,
                    onClick = { onCreateNewRoutine(folder.id) },
                ),
                HevySheetAction(
                    label = "Rename Folder",
                    icon = Icons.Filled.Edit,
                    onClick = { renamingFolder = folder },
                ),
                HevySheetAction(
                    label = "Delete Folder",
                    icon = Icons.Filled.Delete,
                    destructive = true,
                    onClick = { onDeleteFolder(folder.id) },
                ),
            ),
            onDismiss = { folderMenuTarget = null },
        )
    }

    if (showCreateFolderDialog) {
        FolderNameDialog(
            title = "Create Routine Folder",
            initialName = "",
            confirmLabel = "Create",
            onDismiss = { showCreateFolderDialog = false },
            onConfirm = { name ->
                onCreateFolder(name)
                showCreateFolderDialog = false
            },
        )
    }

    renamingFolder?.let { folder ->
        FolderNameDialog(
            title = "Rename Folder",
            initialName = folder.name,
            confirmLabel = "Save",
            onDismiss = { renamingFolder = null },
            onConfirm = { newName ->
                onRenameFolder(folder.id, newName)
                renamingFolder = null
            },
        )
    }

    movingRoutine?.let { routine ->
        AlertDialog(
            onDismissRequest = { movingRoutine = null },
            title = { Text("Move Routine to Folder") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(
                        onClick = {
                            onMoveRoutine(routine, "")
                            movingRoutine = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("My Routines (No Folder)", modifier = Modifier.fillMaxWidth())
                    }
                    folders.forEach { folder ->
                        TextButton(
                            onClick = {
                                onMoveRoutine(routine, folder.id)
                                movingRoutine = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(folder.name, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { movingRoutine = null }) { Text("Cancel") }
            },
        )
    }
    if (showProUnlockedDialog) {
        AlertDialog(
            onDismissRequest = { showProUnlockedDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = PrGold)
                    Text("All Pro Features Unlocked", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(
                    text = "Unlimited routines & folders (including 6-day splits), unlimited custom exercises, full training analytics, monthly reports, body measurements, warm-up calculator, and barbell plate calculator are permanently enabled.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                TextButton(onClick = { showProUnlockedDialog = false }) {
                    Text("Got it", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
            },
        )
    }
}

@Composable
private fun HevyRoutineCard(
    routine: Routine,
    onOpenDetail: () -> Unit,
    onStart: () -> Unit,
    onOpenMenu: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenDetail() }
            .testTag("routine_card_${routine.id}"),
    ) {
        Column(
            modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = routine.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )

                IconButton(
                    onClick = onOpenMenu,
                    modifier = Modifier.testTag("routine_more_${routine.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.MoreHoriz,
                        contentDescription = "Routine options",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            if (routine.exercises.isNotEmpty()) {
                val preview = routine.exercises.joinToString(", ") { it.exerciseName }
                Text(
                    text = preview,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            } else {
                Text(
                    text = "Tap to add exercises",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onStart,
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(vertical = 0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("start_routine_${routine.id}"),
            ) {
                Text(
                    text = "Start Routine",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun FolderNameDialog(
    title: String,
    initialName: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(60) },
                label = { Text("Folder Name") },
                placeholder = { Text("e.g. 6-Day Push / Pull / Legs") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name.trim()) },
                enabled = name.trim().isNotEmpty(),
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
