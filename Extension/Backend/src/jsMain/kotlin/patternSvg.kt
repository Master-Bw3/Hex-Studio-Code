import dev.jamesyox.svg4kt.attr.SvgAttributeType
import dev.jamesyox.svg4kt.attr.attrs.StrokeLinejoin
import dev.jamesyox.svg4kt.attr.attrs.ViewBox
import dev.jamesyox.svg4kt.attr.attrs.fill
import dev.jamesyox.svg4kt.attr.attrs.points
import dev.jamesyox.svg4kt.attr.attrs.stroke
import dev.jamesyox.svg4kt.attr.attrs.strokeLinejoin
import dev.jamesyox.svg4kt.attr.attrs.strokeWidth
import dev.jamesyox.svg4kt.attr.attrs.viewBox
import dev.jamesyox.svg4kt.attr.types.obj.Point
import dev.jamesyox.svg4kt.attr.types.obj.SvgColor
import dev.jamesyox.svg4kt.attr.types.obj.SvgPaint
import dev.jamesyox.svg4kt.attr.types.obj.none
import dev.jamesyox.svg4kt.attr.types.obj.px
import dev.jamesyox.svg4kt.consumers.svgString
import dev.jamesyox.svg4kt.tags.polyline
import dev.jamesyox.svg4kt.tags.svg
import hextools.renderer.CoordToPxOptions
import hextools.renderer.DEFAULT_PATTERN_TYPE
import hextools.renderer.HexPattern
import hextools.renderer.RGBColor
import hextools.renderer.coordToPx
import hextools.renderer.screenCol
import js.iterable.toArray
import vscode.ThemeColor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

fun HexPattern.toSvg(color: RGBColor): String {
    var coordinates = this.positions().toArray()
        .map { coordToPx(CoordToPxOptions(coord = it, size = 1.0, offset = arrayOf(0.0, 0.0))) }
    if (coordinates.size > 2 && coordinates.last().contentEquals(coordinates.first())) {
        coordinates = coordinates.plusElement(coordinates[1])
    }

    val minX = coordinates.minOf { it[0] }
    val maxX = coordinates.maxOf { it[0] }
    val minY = coordinates.minOf { it[1] }
    val maxY = coordinates.maxOf { it[1] }
    val width = maxX - minX
    val height = maxY - minY
    val footprint = max(max(width, height), 3.5)

    val targetSize = 100.0

    val perimeter = coordinates.zipWithNext().sumOf { (a, b) ->
        hypot(a[0] - b[0], a[1] - b[1])
    }

    val t = 1.0 / perimeter
    val curve = t.pow(0.5)

    val strokeSize = (curve * 40.0)
        .coerceIn(4.0, 10.0)

    val padding = strokeSize / 2.0

    val scale = (targetSize - padding * 2) / footprint

    val scaledWidth = width * scale
    val scaledHeight = height * scale

    val offsetX = padding + (targetSize - padding * 2 - scaledWidth) / 2.0
    val offsetY = padding + (targetSize - padding * 2 - scaledHeight) / 2.0

    val normalizedPoints = coordinates.map {
        Point(
            offsetX + (it[0] - minX) * scale,
            offsetY + (it[1] - minY) * scale
        )
    }

    val screenColor = screenCol(color)
    return svgString {
        svg {
            viewBox = ViewBox(0.0, 0.0, targetSize, targetSize)

            // base
            polyline {
                points = normalizedPoints
                fill = SvgPaint.None
                stroke = SvgPaint.Color(
                    SvgColor.RGB(
                        (color.r * 255).toInt(),
                        (color.g * 255).toInt(),
                        (color.b * 255).toInt()
                    )
                )
                strokeWidth = strokeSize.none
                strokeLinejoin = StrokeLinejoin.Bevel
            }

            // screen
            polyline {
                points = normalizedPoints
                fill = SvgPaint.None
                stroke = SvgPaint.Color(
                    SvgColor.RGB(
                        (screenColor.r * 255).toInt(),
                        (screenColor.g * 255).toInt(),
                        (screenColor.b * 255).toInt()
                    )
                )
                strokeWidth = (strokeSize * 0.4).none
                strokeLinejoin = StrokeLinejoin.Bevel
            }
        }
    }
}