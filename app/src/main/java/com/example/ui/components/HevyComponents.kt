package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.catalog.ExerciseArtRegistry
import com.example.data.model.SetType
import com.example.domain.AnalyticsEngine
import com.example.ui.theme.DropSetViolet
import com.example.ui.theme.FailureCrimson
import com.example.ui.theme.HevyBlue
import com.example.ui.theme.WarmupAmber

/**
 * Hevy-style circular exercise demonstration avatar.
 * Renders full-color 180×180 anatomical thumbnails from `hasaneyldrm/exercises-dataset`
 * via Coil on a crisp white circle, with an instant built-in anatomical illustration
 * fallback while loading or when offline.
 */
@Composable
fun HevyExerciseAvatar(
    muscleGroup: String,
    equipment: String,
    size: Dp = 42.dp,
    highlighted: Boolean = false,
    exerciseName: String = "",
) {
    val context = LocalContext.current
    LaunchedEffect(context) {
        ExerciseArtRegistry.ensureLoaded(context)
    }
    val mediaIndex by ExerciseArtRegistry.mediaIndex.collectAsStateWithLifecycle()
    val pose = remember(exerciseName, muscleGroup, equipment) {
        resolveExercisePose(
            exerciseName = exerciseName,
            muscleGroup = muscleGroup,
            equipment = equipment,
        )
    }
    val remoteUrl = remember(exerciseName, mediaIndex) {
        ExerciseArtRegistry.resolveImageUrl(exerciseName, mediaIndex)
    }

    val ringModifier = if (highlighted) {
        Modifier.border(width = 2.dp, color = MaterialTheme.colorScheme.primary, shape = CircleShape)
    } else {
        Modifier
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(if (highlighted && remoteUrl == null) MaterialTheme.colorScheme.primary else Color.White)
            .then(ringModifier),
        contentAlignment = Alignment.Center,
    ) {
        if (remoteUrl != null) {
            SubcomposeAsyncImage(
                model = remember(remoteUrl, context) {
                    ImageRequest.Builder(context)
                        .data(remoteUrl)
                        .crossfade(true)
                        .build()
                },
                imageLoader = IronLogImageLoader.get(context),
                contentDescription = exerciseName.ifBlank { muscleGroup },
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(size * 0.04f),
                loading = {
                    HevyExercisePoseCanvas(
                        pose = pose,
                        highlighted = false,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(size * 0.05f),
                    )
                },
                error = {
                    HevyExercisePoseCanvas(
                        pose = pose,
                        highlighted = false,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(size * 0.05f),
                    )
                },
            )
        } else {
            HevyExercisePoseCanvas(
                pose = pose,
                highlighted = highlighted,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(size * 0.05f),
            )
        }
    }
}

/**
 * Anatomical Front + Back body muscle heatmap inspired by Hevy's body graph.
 * [muscleIntensity] maps normalized muscle group names to 0f..1f intensity.
 */
@Composable
fun HevyBodyHeatmap(
    muscleIntensity: Map<String, Float>,
    modifier: Modifier = Modifier,
    height: Dp = 190.dp,
    primaryColor: Color = HevyBlue,
    secondaryColor: Color = Color(0xFF60A5FA),
) {
    val baseFill = Color(0xFF4B4E54)
    val baseShadow = Color(0xFF34373C)
    val normalized = remember(muscleIntensity) {
        muscleIntensity.entries.associate { (k, v) -> k.lowercase() to v.coerceIn(0f, 1f) }
    }

    fun colorFor(vararg keys: String): Color {
        var maxVal = 0f
        for (k in keys) {
            val found = normalized[k] ?: normalized.entries.firstOrNull { it.key.contains(k) }?.value ?: 0f
            if (found > maxVal) maxVal = found
        }
        return when {
            maxVal >= 0.75f -> primaryColor
            maxVal >= 0.35f -> secondaryColor.copy(alpha = 0.85f)
            maxVal > 0f -> primaryColor.copy(alpha = 0.45f)
            else -> baseFill
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
    ) {
        val figW = (size.width * 0.44f).coerceAtMost(size.height * 0.72f)
        val figH = size.height
        val gap = (size.width - figW * 2f).coerceAtLeast(12f) * 0.28f
        val startX = (size.width - (figW * 2f + gap)) / 2f

        val chestCol = colorFor("chest", "full body")
        val shoulderCol = colorFor("shoulders", "full body")
        val bicepsCol = colorFor("biceps", "arms", "full body")
        val forearmCol = colorFor("forearms", "arms")
        val absCol = colorFor("abdominals", "core", "abs", "full body")
        val quadCol = colorFor("quadriceps", "quads", "legs", "full body")
        val calfCol = colorFor("calves", "legs")
        val trapsCol = colorFor("traps", "upper back", "back", "neck")
        val latsCol = colorFor("lats", "upper back", "back", "full body")
        val lowerBackCol = colorFor("lower back", "back")
        val tricepsCol = colorFor("triceps", "arms")
        val glutesCol = colorFor("glutes", "legs", "full body")
        val hamstringsCol = colorFor("hamstrings", "legs", "full body")

        fun drawFigure(originX: Float, isFront: Boolean) {
            val cx = originX + figW * 0.5f
            val u = figH / 100f

            // Head & Neck
            drawOval(
                color = baseShadow,
                topLeft = Offset(cx - u * 5.2f, u * 3f),
                size = Size(u * 10.4f, u * 12.2f),
            )
            drawRoundRect(
                color = if (isFront) baseFill else trapsCol,
                topLeft = Offset(cx - u * 3.2f, u * 14f),
                size = Size(u * 6.4f, u * 5f),
                cornerRadius = CornerRadius(u * 2f, u * 2f),
            )

            // Traps slope
            val trapPath = Path().apply {
                moveTo(cx - u * 12f, u * 19.5f)
                lineTo(cx - u * 3.2f, u * 15.5f)
                lineTo(cx + u * 3.2f, u * 15.5f)
                lineTo(cx + u * 12f, u * 19.5f)
                close()
            }
            drawPath(trapPath, color = trapsCol)

            // Shoulders (Delts)
            drawOval(
                color = shoulderCol,
                topLeft = Offset(cx - u * 18.5f, u * 18f),
                size = Size(u * 8.2f, u * 10.5f),
            )
            drawOval(
                color = shoulderCol,
                topLeft = Offset(cx + u * 10.3f, u * 18f),
                size = Size(u * 8.2f, u * 10.5f),
            )

            // Torso base
            if (isFront) {
                // Chest pecs
                drawRoundRect(
                    color = chestCol,
                    topLeft = Offset(cx - u * 11.2f, u * 19.5f),
                    size = Size(u * 10.4f, u * 10.5f),
                    cornerRadius = CornerRadius(u * 3f, u * 3f),
                )
                drawRoundRect(
                    color = chestCol,
                    topLeft = Offset(cx + u * 0.8f, u * 19.5f),
                    size = Size(u * 10.4f, u * 10.5f),
                    cornerRadius = CornerRadius(u * 3f, u * 3f),
                )
                // Abdominals (6-pack blocks)
                for (row in 0..2) {
                    drawRoundRect(
                        color = absCol,
                        topLeft = Offset(cx - u * 6.8f, u * (31.5f + row * 5.2f)),
                        size = Size(u * 6.0f, u * 4.2f),
                        cornerRadius = CornerRadius(u * 1.6f, u * 1.6f),
                    )
                    drawRoundRect(
                        color = absCol,
                        topLeft = Offset(cx + u * 0.8f, u * (31.5f + row * 5.2f)),
                        size = Size(u * 6.0f, u * 4.2f),
                        cornerRadius = CornerRadius(u * 1.6f, u * 1.6f),
                    )
                }
                // Obliques
                drawRoundRect(
                    color = absCol.copy(alpha = 0.85f),
                    topLeft = Offset(cx - u * 10.4f, u * 31.5f),
                    size = Size(u * 3f, u * 14.5f),
                    cornerRadius = CornerRadius(u * 1.5f, u * 1.5f),
                )
                drawRoundRect(
                    color = absCol.copy(alpha = 0.85f),
                    topLeft = Offset(cx + u * 7.4f, u * 31.5f),
                    size = Size(u * 3f, u * 14.5f),
                    cornerRadius = CornerRadius(u * 1.5f, u * 1.5f),
                )
                // Pelvis
                drawRoundRect(
                    color = baseShadow,
                    topLeft = Offset(cx - u * 10f, u * 47.5f),
                    size = Size(u * 20f, u * 6f),
                    cornerRadius = CornerRadius(u * 2.5f, u * 2.5f),
                )
            } else {
                // Upper Back / Lats
                val latsPath = Path().apply {
                    moveTo(cx - u * 12f, u * 20f)
                    lineTo(cx + u * 12f, u * 20f)
                    lineTo(cx + u * 9.5f, u * 38f)
                    lineTo(cx - u * 9.5f, u * 38f)
                    close()
                }
                drawPath(latsPath, color = latsCol)
                // Lower Back
                drawRoundRect(
                    color = lowerBackCol,
                    topLeft = Offset(cx - u * 7.5f, u * 38.5f),
                    size = Size(u * 15f, u * 8.5f),
                    cornerRadius = CornerRadius(u * 2.5f, u * 2.5f),
                )
                // Glutes
                drawOval(
                    color = glutesCol,
                    topLeft = Offset(cx - u * 11f, u * 46.5f),
                    size = Size(u * 10.6f, u * 11f),
                )
                drawOval(
                    color = glutesCol,
                    topLeft = Offset(cx + u * 0.4f, u * 46.5f),
                    size = Size(u * 10.6f, u * 11f),
                )
            }

            // Upper Arms (Biceps front / Triceps back)
            val upperArmCol = if (isFront) bicepsCol else tricepsCol
            drawRoundRect(
                color = upperArmCol,
                topLeft = Offset(cx - u * 19.2f, u * 27.5f),
                size = Size(u * 6.4f, u * 14.5f),
                cornerRadius = CornerRadius(u * 3f, u * 3f),
            )
            drawRoundRect(
                color = upperArmCol,
                topLeft = Offset(cx + u * 12.8f, u * 27.5f),
                size = Size(u * 6.4f, u * 14.5f),
                cornerRadius = CornerRadius(u * 3f, u * 3f),
            )

            // Forearms
            drawRoundRect(
                color = forearmCol,
                topLeft = Offset(cx - u * 20.4f, u * 42.8f),
                size = Size(u * 5.4f, u * 14f),
                cornerRadius = CornerRadius(u * 2.4f, u * 2.4f),
            )
            drawRoundRect(
                color = forearmCol,
                topLeft = Offset(cx + u * 15.0f, u * 42.8f),
                size = Size(u * 5.4f, u * 14f),
                cornerRadius = CornerRadius(u * 2.4f, u * 2.4f),
            )

            // Upper Legs (Quads front / Hamstrings back)
            val thighCol = if (isFront) quadCol else hamstringsCol
            drawRoundRect(
                color = thighCol,
                topLeft = Offset(cx - u * 11.2f, u * (if (isFront) 53.5f else 56f)),
                size = Size(u * 9.8f, u * (if (isFront) 21.5f else 19f)),
                cornerRadius = CornerRadius(u * 4.5f, u * 4.5f),
            )
            drawRoundRect(
                color = thighCol,
                topLeft = Offset(cx + u * 1.4f, u * (if (isFront) 53.5f else 56f)),
                size = Size(u * 9.8f, u * (if (isFront) 21.5f else 19f)),
                cornerRadius = CornerRadius(u * 4.5f, u * 4.5f),
            )

            // Lower Legs (Calves)
            drawRoundRect(
                color = calfCol,
                topLeft = Offset(cx - u * 10.2f, u * 76.2f),
                size = Size(u * 7.6f, u * 19.5f),
                cornerRadius = CornerRadius(u * 3.4f, u * 3.4f),
            )
            drawRoundRect(
                color = calfCol,
                topLeft = Offset(cx + u * 2.6f, u * 76.2f),
                size = Size(u * 7.6f, u * 19.5f),
                cornerRadius = CornerRadius(u * 3.4f, u * 3.4f),
            )
        }

        drawFigure(startX, isFront = true)
        drawFigure(startX + figW + gap, isFront = false)
    }
}

/**
 * Hevy-style bottom sheet for selecting Set Type (W / 1 / F / D / Remove Set),
 * matching Hevy recording 00:50.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HevySetTypeBottomSheet(
    currentType: SetType,
    onSelectType: (SetType) -> Unit,
    onDeleteSet: () -> Unit,
    onDismiss: () -> Unit,
) {
    var helpDialogText by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = "Select Set Type",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            data class SetOption(
                val type: SetType,
                val badge: String,
                val title: String,
                val helpDescription: String,
                val color: Color,
            )

            val options = listOf(
                SetOption(
                    SetType.WARMUP,
                    "W",
                    "Warm Up Set",
                    "Warm up sets are used to prepare the body to lift heavier weights.",
                    WarmupAmber,
                ),
                SetOption(
                    SetType.NORMAL,
                    "1",
                    "Normal Set",
                    "Normal sets refer to 'working sets', these will increase strength/muscle.",
                    MaterialTheme.colorScheme.onSurface,
                ),
                SetOption(
                    SetType.FAILURE,
                    "F",
                    "Failure Set",
                    "Failure set is a normal set, in which you reached muscular failure and were not able to complete the last rep of the exercise successfully. If you fail on your 11th rep, you should record 10 reps.",
                    FailureCrimson,
                ),
                SetOption(
                    SetType.DROP,
                    "D",
                    "Drop Set",
                    "A technique for continuing an exercise with a lower weight once muscle failure has been achieved at a higher weight.",
                    DropSetViolet,
                ),
            )
            options.forEach { opt ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectType(opt.type) }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.size(34.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = opt.badge,
                                style = MaterialTheme.typography.titleSmall,
                                color = opt.color,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    Text(
                        text = opt.title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    if (currentType == opt.type) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(onClick = { helpDialogText = opt.helpDescription }) {
                        Icon(
                            imageVector = Icons.Outlined.HelpOutline,
                            contentDescription = "About ${opt.title}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onDeleteSet() }
                    .padding(vertical = 15.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier.size(34.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = null,
                        tint = FailureCrimson,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Text(
                    text = "Remove Set",
                    style = MaterialTheme.typography.bodyLarge,
                    color = FailureCrimson,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }

    helpDialogText?.let { body ->
        Dialog(onDismissRequest = { helpDialogText = null }) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Button(
                        onClick = { helpDialogText = null },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                    ) {
                        Text("Ok", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

/**
 * Hevy Repetition Options sheet ("Reps" vs "Rep Range") matching recording 00:40.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HevyRepetitionOptionsBottomSheet(
    useRepRange: Boolean,
    onSelectUseRepRange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Text(
                text = "Repetition Options",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            listOf(
                Triple(false, "Reps", "Single target rep count per set (e.g. 10)"),
                Triple(true, "Rep Range", "Min to max rep range per set (e.g. 6 to 10)"),
            ).forEach { (rangeMode, label, desc) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onSelectUseRepRange(rangeMode)
                            onDismiss()
                        }
                        .padding(vertical = 15.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (useRepRange == rangeMode) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

data class ManageSetRowUi(
    val id: String,
    val badgeLabel: String,
    val setType: SetType,
    val summary: String,
)

/**
 * Set Manager sheet opened from the 3-dot exercise menu to add sets, add warm-up sets,
 * switch any set between Warm Up (W) / Main (1) / Failure (F) / Drop (D), or remove sets.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HevyManageSetsBottomSheet(
    exerciseName: String,
    sets: List<ManageSetRowUi>,
    onChangeSetType: (Int, SetType) -> Unit,
    onDeleteSet: (Int) -> Unit,
    onAddWarmUpSet: () -> Unit,
    onAddWorkingSet: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Modify Sets",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            if (exerciseName.isNotBlank()) {
                Text(
                    text = exerciseName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(sets.size, key = { sets[it].id }) { idx ->
                    val row = sets[idx]
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Set ${row.badgeLabel}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = when (row.setType) {
                                        SetType.WARMUP -> WarmupAmber
                                        SetType.FAILURE -> FailureCrimson
                                        SetType.DROP -> DropSetViolet
                                        SetType.NORMAL -> MaterialTheme.colorScheme.onSurface
                                    },
                                )
                                Text(
                                    text = row.summary,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            listOf(
                                Triple(SetType.WARMUP, "W", WarmupAmber),
                                Triple(SetType.NORMAL, "Main", MaterialTheme.colorScheme.onSurface),
                                Triple(SetType.FAILURE, "F", FailureCrimson),
                                Triple(SetType.DROP, "D", DropSetViolet),
                            ).forEach { (type, label, accent) ->
                                val active = row.setType == type
                                Surface(
                                    color = if (active) accent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .height(36.dp)
                                        .clickable { onChangeSetType(idx, type) },
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 9.dp),
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (active) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onDeleteSet(idx) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Remove set",
                                    tint = FailureCrimson,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .clickable { onAddWarmUpSet() },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "+ Warm-Up (W)",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmupAmber,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                Button(
                    onClick = onAddWorkingSet,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                ) {
                    Text("+ Main Set", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/**
 * Hevy-style Rest Timer picker bottom sheet matching recording 00:45.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HevyRestTimerBottomSheet(
    exerciseName: String,
    currentSeconds: Int,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val presets = remember {
        listOf(0, 15, 30, 45, 60, 75, 90, 105, 120, 135, 150, 165, 180, 210, 240, 300)
    }
    var selected by remember(currentSeconds) { mutableStateOf(currentSeconds) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Rest Timer",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            if (exerciseName.isNotBlank()) {
                Text(
                    text = "Rest Timer · $exerciseName",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 240.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(presets) { secs ->
                    val isSelected = selected == secs
                    Surface(
                        color = if (isSelected) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selected = secs },
                    ) {
                        Text(
                            text = if (secs == 0) "OFF" else AnalyticsEngine.formatDuration(secs.toLong()),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 12.dp),
                        )
                    }
                }
            }

            Button(
                onClick = { onConfirm(selected) },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Text("Done", fontWeight = FontWeight.Bold)
            }
        }
    }
}

data class HevySheetAction(
    val label: String,
    val icon: ImageVector,
    val destructive: Boolean = false,
    val onClick: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HevyActionBottomSheet(
    title: String? = null,
    actions: List<HevySheetAction>,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            if (!title.isNullOrBlank()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
            actions.forEach { action ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onDismiss()
                            action.onClick()
                        }
                        .padding(vertical = 15.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Icon(
                        imageVector = action.icon,
                        contentDescription = null,
                        tint = if (action.destructive) FailureCrimson else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = action.label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (action.destructive) FailureCrimson else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

/**
 * Hevy-style dark stacked confirmation dialog matching recording 00:07 and 01:24.
 */
@Composable
fun HevyConfirmDialog(
    message: String,
    confirmLabel: String,
    destructive: Boolean = true,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(2.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clickable { onConfirm() },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = confirmLabel,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (destructive) FailureCrimson else MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clickable { onDismiss() },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Cancel",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}
