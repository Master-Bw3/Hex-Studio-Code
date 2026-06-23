@file:JsModule("@hextools/renderer")
@file:JsNonModule

package hextools.renderer

import kotlinx.js.JsPlainObject

@JsPlainObject
public external interface RGBColor {
    public val r: Double
    public val g: Double
    public val b: Double

}