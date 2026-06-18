@file:JsModule("@hextools/renderer/staffGrid")
@file:JsNonModule

package hextools.renderer

import kotlinx.js.JsPlainObject

@JsPlainObject
external interface HexCoord {
    val q: Double
    val r: Double
}

external enum class HexAngle {
    FORWARD, RIGHT, RIGHT_BACK, BACK, LEFT_BACK, LEFT;
}

external enum class HexDir {
    NORTH_EAST, EAST, SOUTH_EAST, SOUTH_WEST, WEST, NORTH_WEST;
}

external class HexPattern(val startDir: HexDir, val angles: Array<HexAngle> = definedExternally) {
    fun tryAppendDir(newDir: HexDir): Boolean

    fun finalDir(): HexDir

    fun anglesSignature(): String

    fun toShorthand(): String

    override fun toString(): String
}

@JsPlainObject
external interface ResolvedPattern {
    val pattern: HexPattern
    val origin: HexCoord
    val type: ResolvedPatternType

}

@JsPlainObject
external interface ResolvedPatternType {
    val color: RGBColor
    val fadeColor: RGBColor
    val success: Boolean

}

@JsPlainObject
external interface NamedResolvedPatternType : ResolvedPatternType {
    val name: String
}



@JsPlainObject
external interface GuiSpellcastingSettings {
    var guiScale: Double
    var gridZoom: Double
    var enableZappyPoints: Boolean
    var zappyVariance: Double
    var ctrlTogglesOffStrokeOrder: Boolean
    var dotsMode: DotsMode
    var mouseDotsRadius: Double
    var clickingTogglesDrawing: Boolean
    var zappyOnShake: Boolean
    var shakeAction: ShakeAction
}