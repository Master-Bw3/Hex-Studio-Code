@file:JsModule("@hextools/renderer/staffGrid")
@file:JsNonModule

package hextools.renderer

import js.generator.Generator
import kotlinx.js.JsPlainObject
import org.khronos.webgl.WebGLRenderingContext

@JsPlainObject
public external interface HexCoord {
    public val q: Int
    public val r: Int
}

@JsName("HexAngle")
internal external val _hexAngles: dynamic

@JsName("HexDir")
internal external val _hexDirs: dynamic

public external val angleToLetter: AngleToLetterMap

public external class HexPattern(public val startDir: HexDir, public val angles: Array<HexAngle> = definedExternally) {
    public fun tryAppendDir(newDir: HexDir): Boolean

    public fun finalDir(): HexDir

    public fun anglesSignature(): String

    public fun toShorthand(): String

    public fun positions(start: HexCoord = definedExternally): Generator<HexCoord, Any, Any>

    override fun toString(): String
}

@JsPlainObject
public external interface UnresolvedPattern {
    public val pattern: HexPattern
    public val origin: HexCoord
}

@JsPlainObject
public external interface ResolvedPattern {
    public val pattern: HexPattern
    public val origin: HexCoord
    public val type: ResolvedPatternType
}

@JsPlainObject
public external interface ResolvedPatternType {
    public val color: RGBColor
    public val fadeColor: RGBColor
    public val success: Boolean

}

@JsPlainObject
public external interface NamedResolvedPatternType : ResolvedPatternType {
    public val name: String
}

@JsPlainObject
public external interface GuiSpellcastingSettings {
    public var guiScale: Double
    public var gridZoom: Double
    public var enableZappyPoints: Boolean
    public var zappyVariance: Double
    public var ctrlTogglesOffStrokeOrder: Boolean
    public var dotsMode: DotsMode
    public var mouseDotsRadius: Double
    public var clickingTogglesDrawing: Boolean
    public var zappyOnShake: Boolean
    public var shakeAction: ShakeAction
}

@JsPlainObject
public external interface GuiSpellcastingParams {
    public val gl: WebGLRenderingContext
    public val settings: GuiSpellcastingSettings
    public val patternType: ResolvedPatternType
    public val onPatternsChange: ((Array<ResolvedPattern>) -> dynamic)?
    public val patterns: Array<ResolvedPattern>
}

@JsPlainObject
public external interface MousePos {
    public val mouseX: Double
    public val mouseY: Double
}

@JsPlainObject
public external interface RenderParams {
    public val mouseX: Double
    public val mouseY: Double
    public val isCtrlDown: Boolean
    public val timestamp: dynamic //DOMHighResTimeStamp
    public val zappyMultiplier: Double
}

@JsPlainObject
public external interface GetDefaultSettingsParams {
    public val istouchscreen: Boolean
}

@JsName("GuiSpellcasting")
public external class GuiSpellCasting(params: GuiSpellcastingParams) {
    public val width: Double
    public val height: Double
    public val hexSize: Double
    public val coordsOffset: Array<Double>

    public fun scaleMousePos(mousePos: MousePos): MousePos
    public fun scaleValue(value: Double): Double
    public fun addPattern(resolvedPattern: ResolvedPattern)
    public fun layoutPatterns(patterns: Array<HexPattern>): Generator<UnresolvedPattern, Any, Any>
    public fun setPatterns(resolvedPatterns: Array<ResolvedPattern>, notify: Boolean)
    public fun getPatterns(): Array<ResolvedPattern>
    public fun selectPattern(offset: Array<Double>): ResolvedPattern?
    public fun mouseClicked(rawMousePos: MousePos)
    public fun mouseMoved(rawMousePos: MousePos)
    public fun mouseDragged(rawMousePos: MousePos)
    public fun pan(offset: Array<Double>)
    public fun getOffset(): Array<Double>
    public fun setOffset(offset: Array<Double>)
    public fun mouseReleased(rawMousePos: MousePos)
    public fun mouseCanceled()
    public fun render(renderParams: RenderParams)
    public fun coordToPx(coord: HexCoord)
    public fun pxToCoord(px: Array<Float>)

    public companion object {
        public fun getDefaultSettings(params: GetDefaultSettingsParams): GuiSpellcastingSettings
    }
}

public external object PATTERN_TYPES {
    public val Evaaluated: NamedResolvedPatternType
    public val Escaped: NamedResolvedPatternType
    public val Undone: NamedResolvedPatternType
    public val Errored: NamedResolvedPatternType
    public val Invalid: NamedResolvedPatternType
    public val Unresolved: NamedResolvedPatternType
}

public external val PATTERN_TYPES_VALUES: Array<NamedResolvedPatternType>

public external val DEFAULT_PATTERN_TYPE: NamedResolvedPatternType

@JsPlainObject
public external interface PxToCoordOptions {
    public val px: Array<Double>
    public val size: Double
    public val offset: Array<Double>
}

public external fun pxToCoord(options: PxToCoordOptions): HexCoord

@JsPlainObject
public external interface CoordToPxOptions {
    public val coord: HexCoord
    public val size: Double
    public val offset: Array<Double>
}

public external fun coordToPx(options: CoordToPxOptions): Array<Double>