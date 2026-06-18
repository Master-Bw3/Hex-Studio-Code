package app

import dev.fritz2.core.HtmlTag
import dev.fritz2.core.RenderContext
import dev.fritz2.core.Scope
import hextools.obj
import hextools.react.StaffGrid
import hextools.react.StaffGridPropsTypes
import hextools.renderer.GuiSpellcastingSettings
import hextools.renderer.ResolvedPattern
import kotlinx.browser.window
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import org.w3c.dom.HTMLElement

class HexGrid(job: Job, scope: Scope) : HtmlTag<HTMLElement>(HexGrid.tag, job = job, scope = scope) {
    fun patterns(value: Array<ResolvedPattern>) = attr("patterns", value)
    fun patterns(value: Flow<Array<ResolvedPattern>>) = attr("patterns", value.asString())

    fun onPatternsChange(value: (patterns: Array<ResolvedPattern>) -> dynamic) = attr("onPatternsChange", value)
    fun onPatternsChange(value: Flow<(patterns: Array<ResolvedPattern>) -> dynamic>) =
        attr("onPatternsChange", value.asString())

    fun patternType(value: Array<ResolvedPattern>) = attr("patternType", value)
    fun patternType(value: Flow<Array<ResolvedPattern>>) = attr("patternType", value.asString())

    fun settings(value: GuiSpellcastingSettings) = attr("patternType", value)
    fun settings(value: Flow<GuiSpellcastingSettings>) = attr("patternType", value.asString())

    companion object {
        const val tag = "hex-grid"
        fun register() {
            window.customElements.define(
                tag,
                r2wc(::StaffGrid, obj { props = StaffGridPropsTypes })
            )
        }
    }
}

fun RenderContext.hexGrid(content: HexGrid.() -> Unit): HexGrid = register(HexGrid(job, scope), content)