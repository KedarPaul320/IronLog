package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Custom vector icons matching the exact horizontal Hevy dumbbell silhouettes
 * from the bottom navigation bar, empty states, dashboard tiles, and settings.
 */
object HevyIcons {

    /**
     * Bottom navigation "Workout" tab icon (unselected) — horizontal hollow dumbbell
     * with tall rounded inner plates, crisp outer end-plates, and centered bar.
     */
    val WorkoutTab: ImageVector by lazy {
        buildWorkoutTabIcon(strokeWidth = 1.85f)
    }

    /**
     * Bottom navigation "Workout" tab icon (selected) — identical horizontal hollow
     * silhouette with slightly heavier stroke weight for active blue state.
     */
    val WorkoutTabSelected: ImageVector by lazy {
        buildWorkoutTabIcon(strokeWidth = 2.15f)
    }

    /**
     * Horizontal 4-plate outlined dumbbell used in Active Workout ("Get started"),
     * Profile ("No workouts", "Exercises" tile), Routine Editor, and Settings ("Workouts").
     */
    val Dumbbell: ImageVector by lazy {
        ImageVector.Builder(
            name = "HevyDumbbell",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            val stroke = SolidColor(Color.Black)
            val sw = 1.75f

            // Far-left bar end tip
            path(
                stroke = stroke,
                strokeLineWidth = sw,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(1.4f, 12f)
                lineTo(2.9f, 12f)
            }

            // Left outer shorter plate (hollow rounded rect)
            path(
                stroke = stroke,
                strokeLineWidth = sw,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathFillType = PathFillType.NonZero,
            ) {
                roundedRect(left = 2.9f, top = 7.7f, right = 5.6f, bottom = 16.3f, radius = 0.9f)
            }

            // Left inner taller plate (hollow rounded rect)
            path(
                stroke = stroke,
                strokeLineWidth = sw,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathFillType = PathFillType.NonZero,
            ) {
                roundedRect(left = 5.6f, top = 4.8f, right = 9.0f, bottom = 19.2f, radius = 1.15f)
            }

            // Center horizontal bar
            path(
                stroke = stroke,
                strokeLineWidth = sw,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(9.0f, 12f)
                lineTo(15.0f, 12f)
            }

            // Right inner taller plate (hollow rounded rect)
            path(
                stroke = stroke,
                strokeLineWidth = sw,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathFillType = PathFillType.NonZero,
            ) {
                roundedRect(left = 15.0f, top = 4.8f, right = 18.4f, bottom = 19.2f, radius = 1.15f)
            }

            // Right outer shorter plate (hollow rounded rect)
            path(
                stroke = stroke,
                strokeLineWidth = sw,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathFillType = PathFillType.NonZero,
            ) {
                roundedRect(left = 18.4f, top = 7.7f, right = 21.1f, bottom = 16.3f, radius = 0.9f)
            }

            // Far-right bar end tip
            path(
                stroke = stroke,
                strokeLineWidth = sw,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(21.1f, 12f)
                lineTo(22.6f, 12f)
            }
        }.build()
    }

    private fun buildWorkoutTabIcon(strokeWidth: Float): ImageVector =
        ImageVector.Builder(
            name = "HevyWorkoutTab_$strokeWidth",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            val stroke = SolidColor(Color.Black)

            // Left outer short vertical plate
            path(
                stroke = stroke,
                strokeLineWidth = strokeWidth,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(2.4f, 8.6f)
                lineTo(2.4f, 15.4f)
            }

            // Left outer collar connector
            path(
                stroke = stroke,
                strokeLineWidth = strokeWidth,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(2.4f, 12f)
                lineTo(5.0f, 12f)
            }

            // Left tall hollow rounded plate
            path(
                stroke = stroke,
                strokeLineWidth = strokeWidth,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathFillType = PathFillType.NonZero,
            ) {
                roundedRect(left = 5.0f, top = 5.0f, right = 9.4f, bottom = 19.0f, radius = 1.5f)
            }

            // Center horizontal handle bar
            path(
                stroke = stroke,
                strokeLineWidth = strokeWidth,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(9.4f, 12f)
                lineTo(14.6f, 12f)
            }

            // Right tall hollow rounded plate
            path(
                stroke = stroke,
                strokeLineWidth = strokeWidth,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathFillType = PathFillType.NonZero,
            ) {
                roundedRect(left = 14.6f, top = 5.0f, right = 19.0f, bottom = 19.0f, radius = 1.5f)
            }

            // Right outer collar connector
            path(
                stroke = stroke,
                strokeLineWidth = strokeWidth,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(19.0f, 12f)
                lineTo(21.6f, 12f)
            }

            // Right outer short vertical plate
            path(
                stroke = stroke,
                strokeLineWidth = strokeWidth,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(21.6f, 8.6f)
                lineTo(21.6f, 15.4f)
            }
        }.build()

    private fun PathBuilder.roundedRect(
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        radius: Float,
    ) {
        val r = radius.coerceAtMost((right - left) / 2f).coerceAtMost((bottom - top) / 2f)
        moveTo(left + r, top)
        lineTo(right - r, top)
        quadTo(right, top, right, top + r)
        lineTo(right, bottom - r)
        quadTo(right, bottom, right - r, bottom)
        lineTo(left + r, bottom)
        quadTo(left, bottom, left, bottom - r)
        lineTo(left, top + r)
        quadTo(left, top, left + r, top)
        close()
    }
}
