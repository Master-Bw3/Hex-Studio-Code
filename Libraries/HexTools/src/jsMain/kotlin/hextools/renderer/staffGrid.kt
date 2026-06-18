@file:JsModule("@hextools/renderer/staffGrid")
@file:JsNonModule

package hextools.renderer

import kotlinx.js.JsPlainObject
import org.khronos.webgl.WebGLRenderingContext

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

@JsPlainObject
external interface GuiSpellcastingParams {
    val gl: WebGLRenderingContext
    val settings: GuiSpellcastingSettings
    val patternType: ResolvedPatternType
    val onPatternsChange: ((Array<ResolvedPattern>) -> dynamic)?
    val patterns: Array<ResolvedPattern>
}

@JsPlainObject
external interface MousePos {
    val mouseX: Double
    val mouseY: Double
}

@JsPlainObject
external interface RenderParams {
    val mouseX: Double
    val mouseY: Double
    val isCtrlDown: Boolean
    val timestamp: dynamic //DOMHighResTimeStamp
    val zappyMultiplier: Double
}

@JsPlainObject
external interface GetDefaultSettingsParams {
    val istouchscreen: Boolean
}

@JsName("GuiSpellcasting")
external class GuiSpellCasting(params: GuiSpellcastingParams) {
    val width: Double
    val height: Double
    val hexSize: Double
    val coordsOffset: Double

    fun scaleMousePos(mousePos: MousePos): MousePos
    fun scaleValue(value: Double): Double
    fun addPattern(resolvedPattern: ResolvedPattern)
    fun setPatterns(resolvedPatterns: Array<ResolvedPattern>)
    fun mouseClicked(rawMousePos: MousePos)
    fun mouseMoved(rawMousePos: MousePos)
    fun mouseDragged(rawMousePos: MousePos)
    fun mouseReleased(rawMousePos: MousePos)
    fun mouseCanceled()
    fun render(renderParams: RenderParams)
    fun coordToPx(coord: HexCoord)
    fun pxToCoord(px: Array<Float>)

    companion object {
        fun getDefaultSettings(params: GetDefaultSettingsParams): GuiSpellcastingSettings
    }
}

external object PATTERN_TYPES {
    val Evaaluated: NamedResolvedPatternType
    val Escaped: NamedResolvedPatternType
    val Undone: NamedResolvedPatternType
    val Errored: NamedResolvedPatternType
    val Invalid: NamedResolvedPatternType
    val Unresolved: NamedResolvedPatternType
}

external val PATTERN_TYPES_VALUES: Array<NamedResolvedPatternType>

external val DEFAULT_PATTERN_TYPE: NamedResolvedPatternType