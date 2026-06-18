package hextools.renderer

import hextools.obj
import io.github.mackimaow.kotlin.union.MatchCases
import io.github.master_bw3.kendec.Endec
import io.github.master_bw3.kendec.PrimitiveEndecs
import io.github.master_bw3.kendec.StructEndec
import io.github.master_bw3.kendec.impl.StructEndecBuilder
import io.github.master_bw3.kendec.rangedMax
import kotlin.js.unsafeCast


object HexToolsEndecs {
    val RGB_COLOR = StructEndecBuilder.of(
        PrimitiveEndecs.DOUBLE.fieldOf("r", RGBColor::r),
        PrimitiveEndecs.DOUBLE.fieldOf("g", RGBColor::g),
        PrimitiveEndecs.DOUBLE.fieldOf("b", RGBColor::b),
        RGBColor::invoke
    )

    val HEX_COORD = StructEndecBuilder.of(
        PrimitiveEndecs.DOUBLE.fieldOf("q", HexCoord::q),
        PrimitiveEndecs.DOUBLE.fieldOf("r", HexCoord::r),
        HexCoord::invoke
    )

    val HEX_ANGLE = PrimitiveEndecs.BYTE.rangedMax(5.toByte(), false)
        .xmap({ HexAngle.entries[it.toInt()] }, { it.ordinal.toByte() })


    val HEX_DIR = PrimitiveEndecs.BYTE.rangedMax(5.toByte(), false)
        .xmap({ HexDir.entries[it.toInt()] }, { it.ordinal.toByte() })

    val HEX_PATTERN = StructEndecBuilder.of(
        HEX_DIR.fieldOf("startDir", HexPattern::startDir),
        HEX_ANGLE.listOf().xmap({ it.toTypedArray() }, { it.toList() })
            .fieldOf("angles", HexPattern::angles),
        ::HexPattern
    )
    val RESOLVED_PATTERN_TYPE = StructEndecBuilder.of(
        RGB_COLOR.fieldOf("color", ResolvedPatternType::color),
        RGB_COLOR.fieldOf("fade_color", ResolvedPatternType::fadeColor),
        PrimitiveEndecs.BOOLEAN.fieldOf("success", ResolvedPatternType::success),
        ResolvedPatternType::invoke
    )

    val NAMED_RESOLVED_PATTERN_TYPE = StructEndecBuilder.of(
        RGB_COLOR.fieldOf("color", NamedResolvedPatternType::color),
        RGB_COLOR.fieldOf("fade_color", NamedResolvedPatternType::fadeColor),
        PrimitiveEndecs.BOOLEAN.fieldOf("success", NamedResolvedPatternType::success),
        PrimitiveEndecs.STRING.fieldOf("name", NamedResolvedPatternType::name),
        NamedResolvedPatternType::invoke
    )


    val RESOLVED_PATTERN = StructEndecBuilder.of(
        HEX_PATTERN.fieldOf("pattern", ResolvedPattern::pattern),
        HEX_COORD.fieldOf("origin", ResolvedPattern::origin),
        RESOLVED_PATTERN_TYPE.fieldOf("type", ResolvedPattern::type),
        ResolvedPattern::invoke
    )
}


object DotsMode : MatchCases<DotsMode>() {
    val NONE by obj("none")
    val MOUSE by obj("mouse")
    val ALL by obj("all")
}

object ShakeAction : MatchCases<ShakeAction>() {
    val NONE by obj("none")
    val UNDO by obj("undo")
    val CLEAR by obj("clear")
}
