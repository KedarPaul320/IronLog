package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.catalog.ExerciseCatalog
import com.example.data.model.ExerciseType
import com.example.ui.theme.FailureCrimson
import com.example.ui.theme.HevyBlue

private enum class CreateExercisePicker {
    NONE,
    EQUIPMENT,
    PRIMARY_MUSCLE,
    OTHER_MUSCLES,
    EXERCISE_TYPE,
}

private val HevyEquipmentOptions = listOf(
    "None",
    "Barbell",
    "Dumbbell",
    "Kettlebell",
    "Machine",
    "Plate",
    "Resistance Band",
    "Suspension Band",
    "Other",
)

/**
 * Full-screen dark Hevy Create Exercise flow matching recording 01:39–01:46:
 * - Centered circular camera picker ("Add Asset") via zero-permission Android Photo Picker
 * - Borderless "Exercise Name" input + inline red validation ("Add exercise name", "Please select >")
 * - Full-screen Equipment Type selector with crisp circular white icons (01:42–01:44)
 * - Primary Muscle Group, Other Muscles (optional), and Exercise Type selectors
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateExerciseScreen(
    onBack: () -> Unit,
    onSave: (
        name: String,
        primaryMuscle: String,
        secondaryMuscles: List<String>,
        equipment: String,
        exerciseType: ExerciseType,
        instructions: String,
    ) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var selectedEquipment by remember { mutableStateOf<String?>(null) }
    var selectedPrimaryMuscle by remember { mutableStateOf<String?>(null) }
    val selectedOtherMuscles = remember { mutableStateListOf<String>() }
    var selectedExerciseType by remember { mutableStateOf<ExerciseType?>(null) }
    var assetUri by remember { mutableStateOf<Uri?>(null) }
    var showValidationErrors by remember { mutableStateOf(false) }
    var activePicker by remember { mutableStateOf(CreateExercisePicker.NONE) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) assetUri = uri
    }

    BackHandler {
        if (activePicker != CreateExercisePicker.NONE) {
            activePicker = CreateExercisePicker.NONE
        } else {
            onBack()
        }
    }

    when (activePicker) {
        CreateExercisePicker.EQUIPMENT -> {
            SelectEquipmentTypeScreen(
                selected = selectedEquipment,
                onSelect = {
                    selectedEquipment = it
                    activePicker = CreateExercisePicker.NONE
                },
                onBack = { activePicker = CreateExercisePicker.NONE },
            )
            return
        }

        CreateExercisePicker.PRIMARY_MUSCLE -> {
            SimpleHevyPickerScreen(
                title = "Select Muscle Group",
                options = ExerciseCatalog.muscleGroups,
                selectedOptions = setOfNotNull(selectedPrimaryMuscle),
                multiSelect = false,
                onToggle = {
                    selectedPrimaryMuscle = it
                    activePicker = CreateExercisePicker.NONE
                },
                onBack = { activePicker = CreateExercisePicker.NONE },
            )
            return
        }

        CreateExercisePicker.OTHER_MUSCLES -> {
            SimpleHevyPickerScreen(
                title = "Other Muscles",
                options = ExerciseCatalog.muscleGroups.filterNot { it == selectedPrimaryMuscle },
                selectedOptions = selectedOtherMuscles.toSet(),
                multiSelect = true,
                onToggle = { muscle ->
                    if (selectedOtherMuscles.contains(muscle)) {
                        selectedOtherMuscles.remove(muscle)
                    } else {
                        selectedOtherMuscles.add(muscle)
                    }
                },
                onBack = { activePicker = CreateExercisePicker.NONE },
            )
            return
        }

        CreateExercisePicker.EXERCISE_TYPE -> {
            SimpleHevyPickerScreen(
                title = "Select Exercise Type",
                options = ExerciseType.entries.map { it.displayName },
                selectedOptions = setOfNotNull(selectedExerciseType?.displayName),
                multiSelect = false,
                onToggle = { label ->
                    selectedExerciseType = ExerciseType.entries.firstOrNull { it.displayName == label }
                    activePicker = CreateExercisePicker.NONE
                },
                onBack = { activePicker = CreateExercisePicker.NONE },
            )
            return
        }

        CreateExercisePicker.NONE -> Unit
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Create Exercise",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("create_exercise_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            val trimmed = name.trim()
                            val eq = selectedEquipment
                            val muscle = selectedPrimaryMuscle
                            val exType = selectedExerciseType
                            if (trimmed.isEmpty() || eq == null || muscle == null || exType == null) {
                                showValidationErrors = true
                            } else {
                                onSave(
                                    trimmed,
                                    muscle,
                                    selectedOtherMuscles.toList(),
                                    if (eq == "None") "Bodyweight" else eq,
                                    exType,
                                    "",
                                )
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HevyBlue,
                            contentColor = Color.White,
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .height(36.dp)
                            .testTag("create_exercise_save_button"),
                    ) {
                        Text("Save", fontWeight = FontWeight.SemiBold)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(bottom = 36.dp),
            ) {
                // Centered Camera Circle + "Add Asset" (recording 01:39–01:46)
                item(key = "asset_picker") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp, bottom = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                .background(Color.Transparent)
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("create_exercise_add_asset"),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (assetUri != null) {
                                AsyncImage(
                                    model = assetUri,
                                    contentDescription = "Exercise photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.PhotoCamera,
                                    contentDescription = "Add exercise image",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }
                        Text(
                            text = if (assetUri != null) "Change Asset" else "Add Asset",
                            color = HevyBlue,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        )
                    }
                }

                // Exercise Name input + inline red validation
                item(key = "exercise_name_field") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                        ) {
                            if (name.isEmpty()) {
                                Text(
                                    text = "Exercise Name",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            BasicTextField(
                                value = name,
                                onValueChange = { name = it.take(80) },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.titleMedium.copy(
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontWeight = FontWeight.Medium,
                                ),
                                cursorBrush = SolidColor(HevyBlue),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("create_exercise_name_input"),
                            )
                        }
                        val nameError = showValidationErrors && name.trim().isEmpty()
                        HorizontalDivider(
                            color = if (nameError) FailureCrimson else MaterialTheme.colorScheme.outlineVariant,
                            thickness = 0.8.dp,
                        )
                        if (nameError) {
                            Text(
                                text = "Add exercise name",
                                color = FailureCrimson,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                }

                // Equipment Row
                item(key = "row_equipment") {
                    CreateExerciseSelectRow(
                        label = "Equipment",
                        value = selectedEquipment,
                        showError = showValidationErrors && selectedEquipment == null,
                        onClick = { activePicker = CreateExercisePicker.EQUIPMENT },
                        modifier = Modifier.testTag("create_exercise_equipment_row"),
                    )
                }

                // Primary Muscle Group Row
                item(key = "row_primary_muscle") {
                    CreateExerciseSelectRow(
                        label = "Primary Muscle Group",
                        value = selectedPrimaryMuscle,
                        showError = showValidationErrors && selectedPrimaryMuscle == null,
                        onClick = { activePicker = CreateExercisePicker.PRIMARY_MUSCLE },
                        modifier = Modifier.testTag("create_exercise_muscle_row"),
                    )
                }

                // Other Muscles Row (optional)
                item(key = "row_other_muscles") {
                    CreateExerciseSelectRow(
                        label = "Other Muscles",
                        value = selectedOtherMuscles.takeIf { it.isNotEmpty() }?.joinToString(", "),
                        optionalSuffix = " (optional)",
                        showError = false,
                        onClick = { activePicker = CreateExercisePicker.OTHER_MUSCLES },
                        modifier = Modifier.testTag("create_exercise_other_muscles_row"),
                    )
                }

                // Exercise Type Row
                item(key = "row_exercise_type") {
                    CreateExerciseSelectRow(
                        label = "Exercise Type",
                        value = selectedExerciseType?.displayName,
                        showError = showValidationErrors && selectedExerciseType == null,
                        onClick = { activePicker = CreateExercisePicker.EXERCISE_TYPE },
                        modifier = Modifier.testTag("create_exercise_type_row"),
                    )
                }
            }
        }
    }
}

@Composable
private fun CreateExerciseSelectRow(
    label: String,
    value: String?,
    optionalSuffix: String = "",
    showError: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Medium,
                )
                Row {
                    Text(
                        text = value ?: "Select",
                        style = MaterialTheme.typography.bodyMedium,
                        color = HevyBlue,
                    )
                    if (value == null && optionalSuffix.isNotEmpty()) {
                        Text(
                            text = optionalSuffix,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            if (showError) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "Please select",
                        style = MaterialTheme.typography.bodySmall,
                        color = FailureCrimson,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = FailureCrimson,
                        modifier = Modifier.size(18.dp),
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
            thickness = 0.75.dp,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
    }
}

/** Exact Hevy "Select Equipment Type" screen matching recording 01:42–01:44 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectEquipmentTypeScreen(
    selected: String?,
    onSelect: (String) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Select Equipment Type",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(vertical = 6.dp),
        ) {
            items(HevyEquipmentOptions, key = { it }) { eq ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(eq) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        EquipmentCircleBadge(equipment = eq)
                        Text(
                            text = eq,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f),
                        )
                        if (selected == eq) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Selected",
                                tint = HevyBlue,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                        thickness = 0.75.dp,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun EquipmentCircleBadge(equipment: String) {
    val dark = Color(0xFF23262C)
    val mid = Color(0xFF6B7280)
    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(Color.White),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(38.dp)) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.5f
            when (equipment) {
                "None" -> {
                    // Standing body silhouette
                    drawCircle(dark, radius = w * 0.10f, center = Offset(cx, h * 0.16f))
                    drawLine(dark, Offset(cx, h * 0.26f), Offset(cx, h * 0.56f), 6.5f, StrokeCap.Round)
                    drawLine(dark, Offset(cx - 10f, h * 0.34f), Offset(cx + 10f, h * 0.34f), 4f, StrokeCap.Round)
                    drawLine(dark, Offset(cx - 4f, h * 0.56f), Offset(cx - 6f, h * 0.88f), 4.5f, StrokeCap.Round)
                    drawLine(dark, Offset(cx + 4f, h * 0.56f), Offset(cx + 6f, h * 0.88f), 4.5f, StrokeCap.Round)
                }
                "Barbell" -> {
                    drawLine(mid, Offset(w * 0.06f, cy), Offset(w * 0.94f, cy), 3.2f, StrokeCap.Round)
                    drawRoundRect(dark, Offset(w * 0.14f, h * 0.26f), Size(w * 0.09f, h * 0.48f), CornerRadius(3f, 3f))
                    drawRoundRect(dark, Offset(w * 0.25f, h * 0.33f), Size(w * 0.06f, h * 0.34f), CornerRadius(2f, 2f))
                    drawRoundRect(dark, Offset(w * 0.77f, h * 0.26f), Size(w * 0.09f, h * 0.48f), CornerRadius(3f, 3f))
                    drawRoundRect(dark, Offset(w * 0.69f, h * 0.33f), Size(w * 0.06f, h * 0.34f), CornerRadius(2f, 2f))
                }
                "Dumbbell" -> {
                    drawLine(mid, Offset(w * 0.22f, cy), Offset(w * 0.78f, cy), 4.5f, StrokeCap.Round)
                    drawRoundRect(dark, Offset(w * 0.12f, h * 0.26f), Size(w * 0.18f, h * 0.48f), CornerRadius(4f, 4f))
                    drawRoundRect(dark, Offset(w * 0.70f, h * 0.26f), Size(w * 0.18f, h * 0.48f), CornerRadius(4f, 4f))
                }
                "Kettlebell" -> {
                    drawArc(dark, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.28f, h * 0.14f), size = Size(w * 0.44f, h * 0.36f), style = Stroke(4.5f))
                    drawCircle(dark, radius = w * 0.30f, center = Offset(cx, h * 0.64f))
                }
                "Machine" -> {
                    drawRoundRect(dark, Offset(w * 0.26f, h * 0.16f), Size(w * 0.48f, h * 0.68f), CornerRadius(4f, 4f), style = Stroke(3.2f))
                    for (i in 0..3) {
                        val y = h * (0.28f + i * 0.12f)
                        drawLine(dark, Offset(w * 0.34f, y), Offset(w * 0.66f, y), 3.5f, StrokeCap.Round)
                    }
                }
                "Plate" -> {
                    drawCircle(dark, radius = w * 0.40f, center = Offset(cx, cy))
                    drawCircle(Color.White, radius = w * 0.11f, center = Offset(cx, cy))
                }
                "Resistance Band" -> {
                    drawOval(HevyBlue, topLeft = Offset(w * 0.16f, h * 0.22f), size = Size(w * 0.68f, h * 0.56f), style = Stroke(5f))
                }
                "Suspension Band" -> {
                    drawLine(dark, Offset(cx, h * 0.12f), Offset(w * 0.24f, h * 0.76f), 4f, StrokeCap.Round)
                    drawLine(dark, Offset(cx, h * 0.12f), Offset(w * 0.76f, h * 0.76f), 4f, StrokeCap.Round)
                    drawLine(Color(0xFFEAB308), Offset(w * 0.16f, h * 0.80f), Offset(w * 0.34f, h * 0.80f), 5f, StrokeCap.Round)
                    drawLine(Color(0xFFEAB308), Offset(w * 0.66f, h * 0.80f), Offset(w * 0.84f, h * 0.80f), 5f, StrokeCap.Round)
                }
                else -> {
                    drawCircle(mid, radius = 3.5f, center = Offset(w * 0.28f, cy))
                    drawCircle(mid, radius = 3.5f, center = Offset(cx, cy))
                    drawCircle(mid, radius = 3.5f, center = Offset(w * 0.72f, cy))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimpleHevyPickerScreen(
    title: String,
    options: List<String>,
    selectedOptions: Set<String>,
    multiSelect: Boolean,
    onToggle: (String) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (multiSelect) {
                        Button(
                            onClick = onBack,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = HevyBlue, contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .height(34.dp),
                        ) {
                            Text("Done", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            items(options, key = { it }) { opt ->
                val isSelected = selectedOptions.contains(opt)
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggle(opt) }
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = opt,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Selected",
                                tint = HevyBlue,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                        thickness = 0.75.dp,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }
        }
    }
}
