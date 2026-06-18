@file:JsModule("@hextools/renderer")
@file:JsNonModule

package hextools.renderer

import kotlinx.js.JsPlainObject

@JsPlainObject
external interface RGBColor {
    val r: Double
    val g: Double
    val b: Double

}