package com.kidory.app.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Minimalist inline vector icons (zero material-icons-extended APK bloat). */
object KidoryIcons {
    val Home: ImageVector by lazy {
        vector("Home") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(10f, 20f); verticalLineTo(14f); horizontalLineTo(14f); verticalLineTo(20f)
                horizontalLineTo(19f); verticalLineTo(12f); horizontalLineTo(22f)
                lineTo(12f, 3f); lineTo(2f, 12f); horizontalLineTo(5f); verticalLineTo(20f); close()
            }
        }
    }

    val Explore: ImageVector by lazy {
        vector("Explore") {
            circle(12f, 12f, 8.2f, filled = false)
            path(fill = SolidColor(Color.Black)) {
                moveTo(9.5f, 9.5f); lineTo(16f, 8f); lineTo(14.5f, 14.5f); lineTo(8f, 16f); close()
            }
        }
    }

    val Audio: ImageVector by lazy {
        vector("Audio") {
            stroke(2f) {
                moveTo(4f, 13f)
                curveTo(4f, 8.2f, 7.5f, 5f, 12f, 5f)
                curveTo(16.5f, 5f, 20f, 8.2f, 20f, 13f)
                verticalLineTo(17f); moveTo(4f, 13f); verticalLineTo(17f)
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(4f, 13f); horizontalLineTo(7.2f); verticalLineTo(19f); horizontalLineTo(4f); close()
                moveTo(16.8f, 13f); horizontalLineTo(20f); verticalLineTo(19f); horizontalLineTo(16.8f); close()
            }
        }
    }

    val Library: ImageVector by lazy {
        vector("Library") {
            stroke(2f) {
                moveTo(4f, 6.5f); curveTo(6.8f, 5.2f, 9.6f, 5.6f, 12f, 7.4f)
                curveTo(14.4f, 5.6f, 17.2f, 5.2f, 20f, 6.5f); verticalLineTo(18f)
                curveTo(17.2f, 16.7f, 14.4f, 17.1f, 12f, 19f)
                curveTo(9.6f, 17.1f, 6.8f, 16.7f, 4f, 18f); close()
                moveTo(12f, 7.4f); verticalLineTo(19f)
            }
        }
    }

    val Map: ImageVector by lazy {
        vector("Map") {
            stroke(2f) {
                moveTo(6f, 6f); lineTo(12f, 12f); lineTo(18f, 6f)
                moveTo(12f, 12f); lineTo(12f, 19f)
            }
            circle(6f, 6f, 2.3f, filled = true)
            circle(18f, 6f, 2.3f, filled = true)
            circle(12f, 19f, 2.3f, filled = true)
        }
    }

    val Bookmark: ImageVector by lazy {
        vector("Bookmark") {
            stroke(2f) {
                moveTo(6.5f, 4f); horizontalLineTo(17.5f); verticalLineTo(20f)
                lineTo(12f, 15.8f); lineTo(6.5f, 20f); close()
            }
        }
    }

    val BookmarkFilled: ImageVector by lazy {
        vector("BookmarkFilled") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(6f, 3.5f); horizontalLineTo(18f); verticalLineTo(20.5f)
                lineTo(12f, 16f); lineTo(6f, 20.5f); close()
            }
        }
    }

    val Back: ImageVector by lazy {
        vector("Back") {
            stroke(2.2f) { moveTo(15f, 5f); lineTo(8f, 12f); lineTo(15f, 19f) }
        }
    }

    val ChevronRight: ImageVector by lazy {
        vector("ChevronRight") {
            stroke(2.1f) { moveTo(9.5f, 6f); lineTo(15.5f, 12f); lineTo(9.5f, 18f) }
        }
    }

    val Play: ImageVector by lazy {
        vector("Play") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(7f, 5f); lineTo(19f, 12f); lineTo(7f, 19f); close()
            }
        }
    }

    val Pause: ImageVector by lazy {
        vector("Pause") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(7f, 5f); horizontalLineTo(10.5f); verticalLineTo(19f); horizontalLineTo(7f); close()
                moveTo(13.5f, 5f); horizontalLineTo(17f); verticalLineTo(19f); horizontalLineTo(13.5f); close()
            }
        }
    }

    val SkipBack: ImageVector by lazy {
        vector("SkipBack") {
            stroke(2f) { moveTo(17f, 6f); lineTo(9f, 12f); lineTo(17f, 18f); close(); moveTo(7f, 6f); verticalLineTo(18f) }
        }
    }

    val SkipForward: ImageVector by lazy {
        vector("SkipForward") {
            stroke(2f) { moveTo(7f, 6f); lineTo(15f, 12f); lineTo(7f, 18f); close(); moveTo(17f, 6f); verticalLineTo(18f) }
        }
    }

    val Search: ImageVector by lazy {
        vector("Search") {
            circle(10.5f, 10.5f, 5.8f, filled = false)
            stroke(2f) { moveTo(15f, 15f); lineTo(20f, 20f) }
        }
    }

    val Settings: ImageVector by lazy {
        vector("Settings") {
            stroke(1.9f) {
                moveTo(12f, 3f); lineTo(19.5f, 7.5f); verticalLineTo(16.5f)
                lineTo(12f, 21f); lineTo(4.5f, 16.5f); verticalLineTo(7.5f); close()
            }
            circle(12f, 12f, 2.7f, filled = false)
        }
    }

    val Shuffle: ImageVector by lazy {
        vector("Shuffle") {
            stroke(2f) {
                moveTo(4f, 7f); horizontalLineTo(8f); lineTo(16f, 17f); horizontalLineTo(20f)
                moveTo(17f, 14f); lineTo(20f, 17f); lineTo(17f, 20f)
                moveTo(4f, 17f); horizontalLineTo(8f); lineTo(10.5f, 13.8f)
                moveTo(13.5f, 10.2f); lineTo(16f, 7f); horizontalLineTo(20f)
                moveTo(17f, 4f); lineTo(20f, 7f); lineTo(17f, 10f)
            }
        }
    }

    val Flame: ImageVector by lazy {
        vector("Flame") {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
                moveTo(12f, 2.8f)
                curveTo(14.8f, 6.2f, 18.2f, 9f, 18.2f, 13.6f)
                curveTo(18.2f, 17.5f, 15.4f, 20.6f, 12f, 20.6f)
                curveTo(8.6f, 20.6f, 5.8f, 17.5f, 5.8f, 13.6f)
                curveTo(5.8f, 11.2f, 7f, 9f, 8.5f, 7.5f)
                curveTo(8.4f, 9.2f, 9.5f, 10.4f, 10.2f, 10.8f)
                curveTo(9.8f, 8f, 10.4f, 5f, 12f, 2.8f); close()
            }
        }
    }

    val Sparkle: ImageVector by lazy {
        vector("Sparkle") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 3f); lineTo(14.2f, 9.8f); lineTo(21f, 12f)
                lineTo(14.2f, 14.2f); lineTo(12f, 21f); lineTo(9.8f, 14.2f)
                lineTo(3f, 12f); lineTo(9.8f, 9.8f); close()
            }
        }
    }

    val Moon: ImageVector by lazy {
        vector("Moon") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(15.5f, 3.6f)
                curveTo(10.8f, 4.1f, 7.2f, 8f, 7.2f, 12.8f)
                curveTo(7.2f, 17.6f, 11.1f, 21.4f, 15.9f, 21.4f)
                curveTo(17.7f, 21.4f, 19.3f, 20.9f, 20.7f, 20f)
                curveTo(15.2f, 19.8f, 11.8f, 16f, 11.8f, 11.2f)
                curveTo(11.8f, 7.8f, 13.3f, 5.2f, 15.5f, 3.6f); close()
            }
        }
    }

    val Lock: ImageVector by lazy {
        vector("Lock") {
            stroke(2f) {
                moveTo(8f, 11f); verticalLineTo(8f)
                curveTo(8f, 5.5f, 9.8f, 4f, 12f, 4f)
                curveTo(14.2f, 4f, 16f, 5.5f, 16f, 8f); verticalLineTo(11f)
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(5.5f, 11f); horizontalLineTo(18.5f); verticalLineTo(20f); horizontalLineTo(5.5f); close()
            }
        }
    }

    val VolumeOn: ImageVector by lazy {
        vector("VolumeOn") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(4f, 9.5f); horizontalLineTo(8f); lineTo(13f, 5.5f)
                verticalLineTo(18.5f); lineTo(8f, 14.5f); horizontalLineTo(4f); close()
            }
            stroke(1.9f) {
                moveTo(16f, 9f); curveTo(17.5f, 10.6f, 17.5f, 13.4f, 16f, 15f)
                moveTo(18.6f, 6.6f); curveTo(21.4f, 9.6f, 21.4f, 14.4f, 18.6f, 17.4f)
            }
        }
    }

    val VolumeOff: ImageVector by lazy {
        vector("VolumeOff") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(4f, 9.5f); horizontalLineTo(8f); lineTo(13f, 5.5f)
                verticalLineTo(18.5f); lineTo(8f, 14.5f); horizontalLineTo(4f); close()
            }
            stroke(2f) {
                moveTo(16f, 9.5f); lineTo(20.5f, 14.5f)
                moveTo(20.5f, 9.5f); lineTo(16f, 14.5f)
            }
        }
    }

    val Replay: ImageVector by lazy {
        vector("Replay") {
            stroke(2f) {
                moveTo(6.5f, 12f)
                curveTo(6.5f, 8.6f, 9f, 6f, 12.4f, 6f)
                curveTo(15.8f, 6f, 18.5f, 8.7f, 18.5f, 12f)
                curveTo(18.5f, 15.3f, 15.8f, 18f, 12.4f, 18f)
                curveTo(10.4f, 18f, 8.6f, 17f, 7.6f, 15.5f)
                moveTo(6.5f, 6f); verticalLineTo(12f); horizontalLineTo(11f)
            }
        }
    }

    val Check: ImageVector by lazy {
        vector("Check") { stroke(2.4f) { moveTo(5f, 12.5f); lineTo(9.8f, 17.2f); lineTo(19f, 7f) } }
    }

    val Close: ImageVector by lazy {
        vector("Close") { stroke(2.1f) { moveTo(6f, 6f); lineTo(18f, 18f); moveTo(18f, 6f); lineTo(6f, 18f) } }
    }

    val Sun: ImageVector by lazy {
        vector("Sun") {
            circle(12f, 12f, 3.8f, filled = false)
            stroke(1.9f) {
                moveTo(12f, 3f); verticalLineTo(5.4f); moveTo(12f, 18.6f); verticalLineTo(21f)
                moveTo(3f, 12f); horizontalLineTo(5.4f); moveTo(18.6f, 12f); horizontalLineTo(21f)
                moveTo(5.6f, 5.6f); lineTo(7.3f, 7.3f); moveTo(16.7f, 16.7f); lineTo(18.4f, 18.4f)
                moveTo(18.4f, 5.6f); lineTo(16.7f, 7.3f); moveTo(7.3f, 16.7f); lineTo(5.6f, 18.4f)
            }
        }
    }

    val Quote: ImageVector by lazy {
        vector("Quote") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(6f, 14f); horizontalLineTo(10f); verticalLineTo(18f); horizontalLineTo(6f); close()
                moveTo(6f, 14f); curveTo(6f, 10f, 7.5f, 7.5f, 10.5f, 6f); lineTo(11.4f, 7.8f)
                curveTo(9.6f, 9f, 9f, 10.8f, 9f, 14f); close()
                moveTo(14f, 14f); horizontalLineTo(18f); verticalLineTo(18f); horizontalLineTo(14f); close()
                moveTo(14f, 14f); curveTo(14f, 10f, 15.5f, 7.5f, 18.5f, 6f); lineTo(19.4f, 7.8f)
                curveTo(17.6f, 9f, 17f, 10.8f, 17f, 14f); close()
            }
        }
    }

    val Share: ImageVector by lazy {
        vector("Share") {
            circle(18f, 6f, 2.3f, filled = true)
            circle(6f, 12f, 2.3f, filled = true)
            circle(18f, 18f, 2.3f, filled = true)
            stroke(2f) { moveTo(8.1f, 10.9f); lineTo(15.9f, 7.1f); moveTo(8.1f, 13.1f); lineTo(15.9f, 16.9f) }
        }
    }

    val Shield: ImageVector by lazy {
        vector("Shield") {
            stroke(1.9f) {
                moveTo(12f, 3f); lineTo(19f, 6f); verticalLineTo(11.5f)
                curveTo(19f, 16f, 16f, 19.4f, 12f, 21f)
                curveTo(8f, 19.4f, 5f, 16f, 5f, 11.5f); verticalLineTo(6f); close()
                moveTo(9f, 12f); lineTo(11.2f, 14.2f); lineTo(15.2f, 9.8f)
            }
        }
    }

    val Globe: ImageVector by lazy {
        vector("Globe") {
            circle(12f, 12f, 8.2f, filled = false)
            stroke(1.8f) {
                moveTo(4f, 12f); horizontalLineTo(20f)
                moveTo(12f, 3.8f); curveTo(15f, 7.2f, 15f, 16.8f, 12f, 20.2f)
                moveTo(12f, 3.8f); curveTo(9f, 7.2f, 9f, 16.8f, 12f, 20.2f)
            }
        }
    }

    val AlignLeft: ImageVector by lazy {
        vector("AlignLeft") {
            stroke(2f) {
                moveTo(4f, 6f); horizontalLineTo(20f); moveTo(4f, 10f); horizontalLineTo(15f)
                moveTo(4f, 14f); horizontalLineTo(20f); moveTo(4f, 18f); horizontalLineTo(13f)
            }
        }
    }

    val AlignCenter: ImageVector by lazy {
        vector("AlignCenter") {
            stroke(2f) {
                moveTo(4f, 6f); horizontalLineTo(20f); moveTo(7f, 10f); horizontalLineTo(17f)
                moveTo(4f, 14f); horizontalLineTo(20f); moveTo(8f, 18f); horizontalLineTo(16f)
            }
        }
    }

    val AlignJustify: ImageVector by lazy {
        vector("AlignJustify") {
            stroke(2f) {
                moveTo(4f, 6f); horizontalLineTo(20f); moveTo(4f, 10f); horizontalLineTo(20f)
                moveTo(4f, 14f); horizontalLineTo(20f); moveTo(4f, 18f); horizontalLineTo(20f)
            }
        }
    }

    val Heart: ImageVector by lazy {
        vector("Heart") {
            stroke(2f) {
                moveTo(12f, 19.5f)
                curveTo(7f, 16f, 4f, 12.8f, 4f, 9.2f)
                curveTo(4f, 6.7f, 5.9f, 5f, 8.2f, 5f)
                curveTo(9.8f, 5f, 11.1f, 5.8f, 12f, 7.2f)
                curveTo(12.9f, 5.8f, 14.2f, 5f, 15.8f, 5f)
                curveTo(18.1f, 5f, 20f, 6.7f, 20f, 9.2f)
                curveTo(20f, 12.8f, 17f, 16f, 12f, 19.5f); close()
            }
        }
    }

    val HeartFilled: ImageVector by lazy {
        vector("HeartFilled") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 20f)
                curveTo(6.8f, 16.3f, 3.8f, 13f, 3.8f, 9.2f)
                curveTo(3.8f, 6.5f, 5.8f, 4.7f, 8.2f, 4.7f)
                curveTo(9.8f, 4.7f, 11.2f, 5.6f, 12f, 7f)
                curveTo(12.8f, 5.6f, 14.2f, 4.7f, 15.8f, 4.7f)
                curveTo(18.2f, 4.7f, 20.2f, 6.5f, 20.2f, 9.2f)
                curveTo(20.2f, 13f, 17.2f, 16.3f, 12f, 20f); close()
            }
        }
    }

    val Grid: ImageVector by lazy {
        vector("Grid") {
            stroke(2f) {
                moveTo(4f, 4f); horizontalLineTo(10f); verticalLineTo(10f); horizontalLineTo(4f); close()
                moveTo(14f, 4f); horizontalLineTo(20f); verticalLineTo(10f); horizontalLineTo(14f); close()
                moveTo(4f, 14f); horizontalLineTo(10f); verticalLineTo(20f); horizontalLineTo(4f); close()
                moveTo(14f, 14f); horizontalLineTo(20f); verticalLineTo(20f); horizontalLineTo(14f); close()
            }
        }
    }

    val ListView: ImageVector by lazy {
        vector("ListView") {
            stroke(2f) {
                moveTo(8f, 6f); horizontalLineTo(20f)
                moveTo(8f, 12f); horizontalLineTo(20f)
                moveTo(8f, 18f); horizontalLineTo(20f)
            }
            circle(4.5f, 6f, 1.3f, filled = true)
            circle(4.5f, 12f, 1.3f, filled = true)
            circle(4.5f, 18f, 1.3f, filled = true)
        }
    }

    val Bell: ImageVector by lazy {
        vector("Bell") {
            stroke(1.9f) {
                moveTo(6f, 16f); horizontalLineTo(18f)
                moveTo(7.5f, 16f); verticalLineTo(11f)
                curveTo(7.5f, 8f, 9.4f, 6f, 12f, 6f)
                curveTo(14.6f, 6f, 16.5f, 8f, 16.5f, 11f); verticalLineTo(16f)
                moveTo(10.2f, 18.6f); curveTo(10.7f, 19.6f, 11.3f, 20f, 12f, 20f)
                curveTo(12.7f, 20f, 13.3f, 19.6f, 13.8f, 18.6f)
            }
        }
    }

    val User: ImageVector by lazy {
        vector("User") {
            circle(12f, 8.2f, 3.6f, filled = false)
            stroke(1.9f) {
                moveTo(5f, 19.6f)
                curveTo(5.8f, 15.9f, 8.5f, 14.2f, 12f, 14.2f)
                curveTo(15.5f, 14.2f, 18.2f, 15.9f, 19f, 19.6f)
            }
        }
    }

    val Layers: ImageVector by lazy {
        vector("Layers") {
            stroke(1.9f) {
                moveTo(12f, 4f); lineTo(20f, 8.5f); lineTo(12f, 13f); lineTo(4f, 8.5f); close()
                moveTo(4f, 12.5f); lineTo(12f, 17f); lineTo(20f, 12.5f)
                moveTo(4f, 16.2f); lineTo(12f, 20.5f); lineTo(20f, 16.2f)
            }
        }
    }

    val ArrowRight: ImageVector by lazy {
        vector("ArrowRight") {
            stroke(2f) {
                moveTo(5f, 12f); horizontalLineTo(18.5f)
                moveTo(13.5f, 7f); lineTo(19f, 12f); lineTo(13.5f, 17f)
            }
        }
    }

    val Eye: ImageVector by lazy {
        vector("Eye") {
            stroke(1.9f) {
                moveTo(2.5f, 12f)
                curveTo(5f, 7.2f, 8.2f, 5.8f, 12f, 5.8f)
                curveTo(15.8f, 5.8f, 19f, 7.2f, 21.5f, 12f)
                curveTo(19f, 16.8f, 15.8f, 18.2f, 12f, 18.2f)
                curveTo(8.2f, 18.2f, 5f, 16.8f, 2.5f, 12f); close()
            }
            circle(12f, 12f, 2.5f, filled = true)
        }
    }

    val ListenEar: ImageVector by lazy {
        vector("ListenEar") {
            stroke(1.9f) {
                moveTo(8f, 10.5f)
                curveTo(8f, 6.8f, 10.2f, 4.5f, 13.5f, 4.5f)
                curveTo(16.6f, 4.5f, 18.8f, 6.8f, 18.8f, 10f)
                curveTo(18.8f, 13.6f, 15.8f, 15f, 14.5f, 17.5f)
                curveTo(13.7f, 19f, 12.2f, 20f, 10.6f, 20f)
                curveTo(9f, 20f, 8f, 19f, 7.8f, 17.6f)
                moveTo(11f, 10.5f)
                curveTo(11f, 8.8f, 12f, 7.5f, 13.5f, 7.5f)
                curveTo(15f, 7.5f, 15.8f, 8.8f, 15.8f, 10.2f)
                curveTo(15.8f, 12f, 14f, 12.8f, 13f, 14.2f)
            }
        }
    }

    val PlayCircle: ImageVector by lazy {
        vector("PlayCircle") {
            circle(12f, 12f, 8.8f, filled = false)
            path(fill = SolidColor(Color.Black)) {
                moveTo(10f, 8.4f); lineTo(16f, 12f); lineTo(10f, 15.6f); close()
            }
        }
    }

    val MoreVert: ImageVector by lazy {
        vector("MoreVert") {
            circle(12f, 6f, 1.7f, filled = true)
            circle(12f, 12f, 1.7f, filled = true)
            circle(12f, 18f, 1.7f, filled = true)
        }
    }

    private fun vector(name: String, build: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply(build).build()

    private fun ImageVector.Builder.stroke(width: Float, commands: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit) {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = width, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round, pathBuilder = commands)
    }

    private fun ImageVector.Builder.circle(cx: Float, cy: Float, r: Float, filled: Boolean) {
        path(fill = if (filled) SolidColor(Color.Black) else null, stroke = if (filled) null else SolidColor(Color.Black), strokeLineWidth = if (filled) 0f else 2f) {
            moveTo(cx + r, cy)
            arcTo(r, r, 0f, isMoreThanHalf = true, isPositiveArc = true, cx - r, cy)
            arcTo(r, r, 0f, isMoreThanHalf = true, isPositiveArc = true, cx + r, cy)
            close()
        }
    }
}
