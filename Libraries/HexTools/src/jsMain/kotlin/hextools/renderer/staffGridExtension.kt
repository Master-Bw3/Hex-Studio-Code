package hextools.renderer

import io.github.mackimaow.kotlin.union.MatchCases
import io.github.mackimaow.kotlin.union.ObjectCase
import io.github.master_bw3.kendec.Endec
import io.github.master_bw3.kendec.PrimitiveEndecs
import io.github.master_bw3.kendec.StructEndec
import io.github.master_bw3.kendec.impl.StructEndecBuilder
import io.github.master_bw3.kendec.rangedMax
import kotlin.js.unsafeCast


public object HexToolsEndecs {
    public val RGB_COLOR: StructEndec<RGBColor> = StructEndecBuilder.of(
        PrimitiveEndecs.DOUBLE.fieldOf("r", RGBColor::r),
        PrimitiveEndecs.DOUBLE.fieldOf("g", RGBColor::g),
        PrimitiveEndecs.DOUBLE.fieldOf("b", RGBColor::b),
        RGBColor::invoke
    )

    public val HEX_COORD: StructEndec<HexCoord> = StructEndecBuilder.of(
        PrimitiveEndecs.INT.fieldOf("q", HexCoord::q),
        PrimitiveEndecs.INT.fieldOf("r", HexCoord::r),
        HexCoord::invoke
    )

    public val HEX_ANGLE: Endec<HexAngle> = PrimitiveEndecs.INT.rangedMax(5, false)
        .xmap({ it.unsafeCast<HexAngle>() }, { it.unsafeCast<Int>() })

    public val HEX_DIR: Endec<HexDir> = PrimitiveEndecs.INT.rangedMax(5, false)
        .xmap({ it.unsafeCast<HexDir>() }, { it.unsafeCast<Int>() })

    public val HEX_PATTERN: StructEndec<HexPattern> = StructEndecBuilder.of(
        HEX_DIR.fieldOf("startDir", HexPattern::startDir),
        HEX_ANGLE.listOf().xmap({ it.toTypedArray() }, { it.toList() })
            .fieldOf("angles", HexPattern::angles),
        ::HexPattern
    )
    public val RESOLVED_PATTERN_TYPE: StructEndec<ResolvedPatternType> = StructEndecBuilder.of(
        RGB_COLOR.fieldOf("color", ResolvedPatternType::color),
        RGB_COLOR.fieldOf("fade_color", ResolvedPatternType::fadeColor),
        PrimitiveEndecs.BOOLEAN.fieldOf("success", ResolvedPatternType::success),
        ResolvedPatternType::invoke
    )

    public val NAMED_RESOLVED_PATTERN_TYPE: StructEndec<NamedResolvedPatternType> = StructEndecBuilder.of(
        RGB_COLOR.fieldOf("color", NamedResolvedPatternType::color),
        RGB_COLOR.fieldOf("fade_color", NamedResolvedPatternType::fadeColor),
        PrimitiveEndecs.BOOLEAN.fieldOf("success", NamedResolvedPatternType::success),
        PrimitiveEndecs.STRING.fieldOf("name", NamedResolvedPatternType::name),
        NamedResolvedPatternType::invoke
    )

    public val RESOLVED_PATTERN: StructEndec<ResolvedPattern> = StructEndecBuilder.of(
        HEX_PATTERN.fieldOf("pattern", ResolvedPattern::pattern),
        HEX_COORD.fieldOf("origin", ResolvedPattern::origin),
        RESOLVED_PATTERN_TYPE.fieldOf("type", ResolvedPattern::type),
        ResolvedPattern::invoke
    )
}


public object DotsMode : MatchCases<DotsMode>() {
    public val NONE: ObjectCase<DotsMode, String> by obj("none")
    public val MOUSE: ObjectCase<DotsMode, String> by obj("mouse")
    public val ALL: ObjectCase<DotsMode, String> by obj("all")
}

public object ShakeAction : MatchCases<ShakeAction>() {
    public val NONE: ObjectCase<ShakeAction, String> by obj("none")
    public val UNDO: ObjectCase<ShakeAction, String> by obj("undo")
    public val CLEAR: ObjectCase<ShakeAction, String> by obj("clear")
}

public interface HexAngle

public object HexAngles {
    private val angles: Map<String, HexAngle> = buildMap {
        put("FORWARD", _hexAngles.FORWARD)
        put("RIGHT", _hexAngles.RIGHT)
        put("RIGHT_BACK", _hexAngles.RIGHT_BACK)
        put("BACK", _hexAngles.BACK)
        put("LEFT_BACK", _hexAngles.LEFT_BACK)
        put("LEFT", _hexAngles.LEFT)
    }

    public val FORWARD: HexAngle by angles
    public val RIGHT: HexAngle by angles
    public val RIGHT_BACK: HexAngle by angles
    public val BACK: HexAngle by angles
    public val LEFT_BACK: HexAngle by angles
    public val LEFT: HexAngle by angles

    public operator fun get(key: String): HexAngle? =
        angles[key]

    public fun fromLetter(letter: String): HexAngle? =
        when (letter) {
            "w" -> FORWARD
            "e" -> RIGHT
            "d" -> RIGHT_BACK
            "s" -> BACK
            "a" -> LEFT_BACK
            "q" -> LEFT
            else -> null
        }

    public fun fromLetter(letter: Char): HexAngle? =
        fromLetter(letter.toString())
}

public interface HexDir

public object HexDirs {
    private val dirs: Map<String, HexDir> = buildMap {
        put("NORTH_EAST", _hexDirs.NORTH_EAST)
        put("EAST", _hexDirs.EAST)
        put("SOUTH_EAST",_hexDirs.SOUTH_EAST)
        put("SOUTH_WEST", _hexDirs.SOUTH_WEST)
        put("WEST",_hexDirs.WEST)
        put("NORTH_WEST", _hexDirs.NORTH_WEST)
    }

    public val NORTH_EAST: HexDir by dirs
    public val EAST: HexDir by dirs
    public val SOUTH_EAST: HexDir by dirs
    public val SOUTH_WEST: HexDir by dirs
    public val WEST: HexDir by dirs
    public val NORTH_WEST: HexDir by dirs

    public operator fun get(key: String): HexDir? =
        dirs[key]
}

public fun HexAngle.toLetter(): String = angleToLetter[this]

public interface AngleToLetterMap

public operator fun AngleToLetterMap.get(angle: HexAngle): String =
    asDynamic()[angle] as String


