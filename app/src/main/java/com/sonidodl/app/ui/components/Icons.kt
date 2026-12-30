package com.sonidodl.app.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Iconos vectoriales compactos integrados para evitar la dependencia pesada
 * material-icons-extended (~20 MB antes de R8) y mantener la APK ultraligera.
 */
object AppIcons {

    private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()

    val Download: ImageVector by lazy {
        icon("Download") {
            path(fill = SolidColor(Color.White)) {
                moveTo(5f, 20f)
                horizontalLineTo(19f)
                verticalLineTo(18f)
                horizontalLineTo(5f)
                close()
                moveTo(19f, 9f)
                horizontalLineTo(15f)
                verticalLineTo(3f)
                horizontalLineTo(9f)
                verticalLineTo(9f)
                horizontalLineTo(5f)
                lineTo(12f, 16f)
                close()
            }
        }
    }

    val MusicNote: ImageVector by lazy {
        icon("MusicNote") {
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 3f)
                verticalLineTo(13.55f)
                curveTo(11.41f, 13.21f, 10.73f, 13f, 10f, 13f)
                curveTo(7.79f, 13f, 6f, 14.79f, 6f, 17f)
                reflectiveCurveTo(7.79f, 21f, 10f, 21f)
                reflectiveCurveTo(14f, 19.21f, 14f, 17f)
                verticalLineTo(7f)
                horizontalLineTo(18f)
                verticalLineTo(3f)
                horizontalLineTo(12f)
                close()
            }
        }
    }

    val Queue: ImageVector by lazy {
        icon("Queue") {
            path(fill = SolidColor(Color.White)) {
                moveTo(3f, 10f); horizontalLineTo(14f); verticalLineTo(12f); horizontalLineTo(3f); close()
                moveTo(3f, 6f); horizontalLineTo(14f); verticalLineTo(8f); horizontalLineTo(3f); close()
                moveTo(3f, 14f); horizontalLineTo(10f); verticalLineTo(16f); horizontalLineTo(3f); close()
                moveTo(16f, 6f); verticalLineTo(15.5f)
                lineTo(13.5f, 13f); lineTo(12.1f, 14.4f); lineTo(17f, 19.3f); lineTo(21.9f, 14.4f)
                lineTo(20.5f, 13f); lineTo(18f, 15.5f); verticalLineTo(6f); close()
            }
        }
    }

    val Settings: ImageVector by lazy {
        icon("Settings") {
            path(fill = SolidColor(Color.White)) {
                moveTo(19.14f, 12.94f)
                curveTo(19.18f, 12.64f, 19.2f, 12.33f, 19.2f, 12f)
                reflectiveCurveTo(19.18f, 11.36f, 19.14f, 11.06f)
                lineTo(21.16f, 9.48f)
                curveTo(21.34f, 9.34f, 21.39f, 9.07f, 21.28f, 8.87f)
                lineTo(19.36f, 5.55f)
                curveTo(19.24f, 5.33f, 18.99f, 5.26f, 18.77f, 5.33f)
                lineTo(16.38f, 6.29f)
                curveTo(15.88f, 5.91f, 15.35f, 5.59f, 14.76f, 5.35f)
                lineTo(14.4f, 2.81f)
                curveTo(14.36f, 2.57f, 14.16f, 2.4f, 13.92f, 2.4f)
                horizontalLineTo(10.08f)
                curveTo(9.84f, 2.4f, 9.65f, 2.57f, 9.61f, 2.81f)
                lineTo(9.25f, 5.35f)
                curveTo(8.66f, 5.59f, 8.12f, 5.92f, 7.63f, 6.29f)
                lineTo(5.24f, 5.33f)
                curveTo(5.02f, 5.25f, 4.77f, 5.33f, 4.65f, 5.55f)
                lineTo(2.74f, 8.87f)
                curveTo(2.62f, 9.08f, 2.66f, 9.34f, 2.86f, 9.48f)
                lineTo(4.88f, 11.06f)
                curveTo(4.84f, 11.36f, 4.8f, 11.69f, 4.8f, 12f)
                reflectiveCurveTo(4.82f, 12.64f, 4.86f, 12.94f)
                lineTo(2.84f, 14.52f)
                curveTo(2.66f, 14.66f, 2.61f, 14.93f, 2.72f, 15.13f)
                lineTo(4.64f, 18.45f)
                curveTo(4.76f, 18.67f, 5.01f, 18.74f, 5.23f, 18.67f)
                lineTo(7.62f, 17.71f)
                curveTo(8.12f, 18.09f, 8.65f, 18.41f, 9.24f, 18.65f)
                lineTo(9.6f, 21.19f)
                curveTo(9.65f, 21.43f, 9.84f, 21.6f, 10.08f, 21.6f)
                horizontalLineTo(13.92f)
                curveTo(14.16f, 21.6f, 14.36f, 21.43f, 14.39f, 21.19f)
                lineTo(14.75f, 18.65f)
                curveTo(15.34f, 18.41f, 15.88f, 18.09f, 16.37f, 17.71f)
                lineTo(18.76f, 18.67f)
                curveTo(18.98f, 18.75f, 19.23f, 18.67f, 19.35f, 18.45f)
                lineTo(21.27f, 15.13f)
                curveTo(21.39f, 14.91f, 21.34f, 14.66f, 21.15f, 14.52f)
                lineTo(19.14f, 12.94f)
                close()
                moveTo(12f, 15.6f)
                curveTo(10.02f, 15.6f, 8.4f, 13.98f, 8.4f, 12f)
                reflectiveCurveTo(10.02f, 8.4f, 12f, 8.4f)
                reflectiveCurveTo(15.6f, 10.02f, 15.6f, 12f)
                reflectiveCurveTo(13.98f, 15.6f, 12f, 15.6f)
                close()
            }
        }
    }

    val Play: ImageVector by lazy {
        icon("Play") {
            path(fill = SolidColor(Color.White)) {
                moveTo(8f, 5f); verticalLineTo(19f); lineTo(19f, 12f); close()
            }
        }
    }

    val Pause: ImageVector by lazy {
        icon("Pause") {
            path(fill = SolidColor(Color.White)) {
                moveTo(6f, 19f); horizontalLineTo(10f); verticalLineTo(5f); horizontalLineTo(6f); close()
                moveTo(14f, 5f); verticalLineTo(19f); horizontalLineTo(18f); verticalLineTo(5f); close()
            }
        }
    }

    val SkipNext: ImageVector by lazy {
        icon("SkipNext") {
            path(fill = SolidColor(Color.White)) {
                moveTo(6f, 18f); lineTo(14.5f, 12f); lineTo(6f, 6f); close()
                moveTo(16f, 6f); verticalLineTo(18f); horizontalLineTo(18f); verticalLineTo(6f); close()
            }
        }
    }

    val SkipPrevious: ImageVector by lazy {
        icon("SkipPrevious") {
            path(fill = SolidColor(Color.White)) {
                moveTo(6f, 6f); horizontalLineTo(8f); verticalLineTo(18f); horizontalLineTo(6f); close()
                moveTo(9.5f, 12f); lineTo(18f, 18f); verticalLineTo(6f); close()
            }
        }
    }

    val Close: ImageVector by lazy {
        icon("Close") {
            path(fill = SolidColor(Color.White)) {
                moveTo(19f, 6.41f); lineTo(17.59f, 5f); lineTo(12f, 10.59f)
                lineTo(6.41f, 5f); lineTo(5f, 6.41f); lineTo(10.59f, 12f)
                lineTo(5f, 17.59f); lineTo(6.41f, 19f); lineTo(12f, 13.41f)
                lineTo(17.59f, 19f); lineTo(19f, 17.59f); lineTo(13.41f, 12f); close()
            }
        }
    }

    val Paste: ImageVector by lazy {
        icon("Paste") {
            path(fill = SolidColor(Color.White)) {
                moveTo(19f, 2f); horizontalLineTo(14.82f)
                curveTo(14.4f, 0.84f, 13.3f, 0f, 12f, 0f)
                reflectiveCurveTo(9.6f, 0.84f, 9.18f, 2f)
                horizontalLineTo(5f)
                curveTo(3.9f, 2f, 3f, 2.9f, 3f, 4f)
                verticalLineTo(20f)
                curveTo(3f, 21.1f, 3.9f, 22f, 5f, 22f)
                horizontalLineTo(19f)
                curveTo(20.1f, 22f, 21f, 21.1f, 21f, 20f)
                verticalLineTo(4f)
                curveTo(21f, 2.9f, 20.1f, 2f, 19f, 2f); close()
                moveTo(12f, 2f)
                curveTo(12.55f, 2f, 13f, 2.45f, 13f, 3f)
                reflectiveCurveTo(12.55f, 4f, 12f, 4f)
                reflectiveCurveTo(11f, 3.55f, 11f, 3f)
                reflectiveCurveTo(11.45f, 2f, 12f, 2f); close()
                moveTo(19f, 20f); horizontalLineTo(5f); verticalLineTo(4f); horizontalLineTo(7f)
                verticalLineTo(7f); horizontalLineTo(17f); verticalLineTo(4f); horizontalLineTo(19f); close()
            }
        }
    }

    val Search: ImageVector by lazy {
        icon("Search") {
            path(fill = SolidColor(Color.White)) {
                moveTo(15.5f, 14f); horizontalLineTo(14.71f); lineTo(14.43f, 13.73f)
                curveTo(15.41f, 12.59f, 16f, 11.11f, 16f, 9.5f)
                curveTo(16f, 5.91f, 13.09f, 3f, 9.5f, 3f)
                reflectiveCurveTo(3f, 5.91f, 3f, 9.5f)
                reflectiveCurveTo(5.91f, 16f, 9.5f, 16f)
                curveTo(11.11f, 16f, 12.59f, 15.41f, 13.73f, 14.43f)
                lineTo(14f, 14.71f); verticalLineTo(15.5f)
                lineTo(19f, 20.49f); lineTo(20.49f, 19f); close()
                moveTo(9.5f, 14f)
                curveTo(7.01f, 14f, 5f, 11.99f, 5f, 9.5f)
                reflectiveCurveTo(7.01f, 5f, 9.5f, 5f)
                reflectiveCurveTo(14f, 7.01f, 14f, 9.5f)
                reflectiveCurveTo(11.99f, 14f, 9.5f, 14f); close()
            }
        }
    }

    val Delete: ImageVector by lazy {
        icon("Delete") {
            path(fill = SolidColor(Color.White)) {
                moveTo(6f, 19f)
                curveTo(6f, 20.1f, 6.9f, 21f, 8f, 21f)
                horizontalLineTo(16f)
                curveTo(17.1f, 21f, 18f, 20.1f, 18f, 19f)
                verticalLineTo(7f); horizontalLineTo(6f); close()
                moveTo(19f, 4f); horizontalLineTo(15.5f); lineTo(14.5f, 3f)
                horizontalLineTo(9.5f); lineTo(8.5f, 4f); horizontalLineTo(5f)
                verticalLineTo(6f); horizontalLineTo(19f); close()
            }
        }
    }

    val Share: ImageVector by lazy {
        icon("Share") {
            path(fill = SolidColor(Color.White)) {
                moveTo(18f, 16.08f)
                curveTo(17.24f, 16.08f, 16.56f, 16.38f, 16.04f, 16.85f)
                lineTo(8.91f, 12.7f)
                curveTo(8.96f, 12.47f, 9f, 12.24f, 9f, 12f)
                reflectiveCurveTo(8.96f, 11.53f, 8.91f, 11.3f)
                lineTo(15.96f, 7.19f)
                curveTo(16.5f, 7.69f, 17.21f, 8f, 18f, 8f)
                curveTo(19.66f, 8f, 21f, 6.66f, 21f, 5f)
                reflectiveCurveTo(19.66f, 2f, 18f, 2f)
                reflectiveCurveTo(15f, 3.34f, 15f, 5f)
                curveTo(15f, 5.24f, 15.04f, 5.47f, 15.09f, 5.7f)
                lineTo(8.04f, 9.81f)
                curveTo(7.5f, 9.31f, 6.79f, 9f, 6f, 9f)
                curveTo(4.34f, 9f, 3f, 10.34f, 3f, 12f)
                reflectiveCurveTo(4.34f, 15f, 6f, 15f)
                curveTo(6.79f, 15f, 7.5f, 14.69f, 8.04f, 14.19f)
                lineTo(15.16f, 18.35f)
                curveTo(15.11f, 18.56f, 15.08f, 18.78f, 15.08f, 19f)
                curveTo(15.08f, 20.61f, 16.39f, 21.92f, 18f, 21.92f)
                reflectiveCurveTo(20.92f, 20.61f, 20.92f, 19f)
                reflectiveCurveTo(19.61f, 16.08f, 18f, 16.08f); close()
            }
        }
    }

    val Refresh: ImageVector by lazy {
        icon("Refresh") {
            path(fill = SolidColor(Color.White)) {
                moveTo(17.65f, 6.35f)
                curveTo(16.2f, 4.9f, 14.21f, 4f, 12f, 4f)
                curveTo(7.58f, 4f, 4.01f, 7.58f, 4.01f, 12f)
                reflectiveCurveTo(7.58f, 20f, 12f, 20f)
                curveTo(15.73f, 20f, 18.84f, 17.45f, 19.73f, 14f)
                horizontalLineTo(17.65f)
                curveTo(16.83f, 16.33f, 14.61f, 18f, 12f, 18f)
                curveTo(8.69f, 18f, 6f, 15.31f, 6f, 12f)
                reflectiveCurveTo(8.69f, 6f, 12f, 6f)
                curveTo(13.66f, 6f, 15.14f, 6.69f, 16.22f, 7.78f)
                lineTo(13f, 11f); horizontalLineTo(20f); verticalLineTo(4f); close()
            }
        }
    }

    val Shuffle: ImageVector by lazy {
        icon("Shuffle") {
            path(fill = SolidColor(Color.White)) {
                moveTo(10.59f, 9.17f); lineTo(5.41f, 4f); lineTo(4f, 5.41f)
                lineTo(9.17f, 10.58f); close()
                moveTo(14.5f, 4f); lineTo(16.54f, 6.04f); lineTo(4f, 18.59f)
                lineTo(5.41f, 20f); lineTo(17.96f, 7.46f); lineTo(20f, 9.5f)
                verticalLineTo(4f); close()
                moveTo(14.83f, 13.41f); lineTo(13.42f, 14.82f); lineTo(16.55f, 17.95f)
                lineTo(14.5f, 20f); horizontalLineTo(20f); verticalLineTo(14.5f)
                lineTo(17.96f, 16.54f); close()
            }
        }
    }

    val Repeat: ImageVector by lazy {
        icon("Repeat") {
            path(fill = SolidColor(Color.White)) {
                moveTo(7f, 7f); horizontalLineTo(17f); verticalLineTo(10f); lineTo(21f, 6f)
                lineTo(17f, 2f); verticalLineTo(5f); horizontalLineTo(5f); verticalLineTo(11f)
                horizontalLineTo(7f); close()
                moveTo(17f, 17f); horizontalLineTo(7f); verticalLineTo(14f); lineTo(3f, 18f)
                lineTo(7f, 22f); verticalLineTo(19f); horizontalLineTo(19f); verticalLineTo(13f)
                horizontalLineTo(17f); close()
            }
        }
    }
}
