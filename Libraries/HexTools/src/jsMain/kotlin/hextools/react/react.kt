@file:JsModule("@hextools/react")
@file:JsNonModule

package hextools.react

import hextools.renderer.GuiSpellcastingSettings
import hextools.renderer.ResolvedPattern
import hextools.renderer.ResolvedPatternType
import kotlinx.js.JsPlainObject

@JsPlainObject
external interface StaffGridPropsWithoutRef {
    val patterns: Array<ResolvedPattern>
    val onPatternsChange: (patterns: Array<ResolvedPattern>) -> dynamic
    val patternType: ResolvedPatternType
    val settings: GuiSpellcastingSettings
}

@JsPlainObject
external interface StaffGridProps : StaffGridPropsWithoutRef {
    val ref: dynamic
}

external fun StaffGrid(parameters: StaffGridProps): dynamic