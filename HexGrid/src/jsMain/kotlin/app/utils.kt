package app

import kotlinx.css.CssBuilder
import org.w3c.dom.HTMLElement


external fun requestAnimationFrame(callback: (Double) -> Unit): Int
external fun cancelAnimationFrame(handle: Int)


fun <T : HTMLElement> T.style(builder: CssBuilder.() -> Unit): T {
    this.style.cssText = CssBuilder().apply(builder).toString()
    return this
}

fun cssVar(name: String): String {
    return "var(--$name)"
}