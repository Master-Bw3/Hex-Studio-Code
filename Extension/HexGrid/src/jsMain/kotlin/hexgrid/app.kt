package hexgrid

import hextools.renderer.DEFAULT_PATTERN_TYPE
import hextools.renderer.GetDefaultSettingsParams
import hextools.renderer.GuiSpellCasting
import hextools.renderer.GuiSpellcastingParams
import hextools.renderer.HexPattern
import hextools.renderer.MousePos
import hextools.renderer.RenderParams
import hextools.renderer.ResolvedPattern
import io.github.master_bw3.kendec.Endec
import js.iterable.toList
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.css.*
import kotlinx.html.dom.create
import kotlinx.html.js.canvas
import org.khronos.webgl.WebGLRenderingContext
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.events.KeyboardEvent
import shared.BackendToHexGridMsg
import shared.HexGridToBackendMsg
import shared.HexGridSyncedState


fun main() {
    HexGridWebView.init()
}

object HexGridWebView :
    SyncedWebView<HexGridSyncedState, BackendToHexGridMsg, HexGridToBackendMsg>(HexGridSyncedState()) {
    override val receiveFromExtensionMsgEnded: Endec<BackendToHexGridMsg> = BackendToHexGridMsg.ENDEC
    override val sendToExtensionMsgEndec: Endec<HexGridToBackendMsg> = HexGridToBackendMsg.ENDEC
    override val syncedStateEndec: Endec<HexGridSyncedState> = HexGridSyncedState.ENDEC

    lateinit var hexGrid: GuiSpellCasting

    override fun handleSyncedStateUpdate(state: HexGridSyncedState) {
        val resolvedPatterns = stateToResolvedPatterns(state)
        hexGrid.setPatterns(resolvedPatterns, false)
    }

    override fun handleReceiveMsg(msg: BackendToHexGridMsg) {
        when (msg) {
            is BackendToHexGridMsg.SortMsg -> sort()
        }
    }

    override fun init() {
        super.init()

        // style body to remove scroll and margins
        document.body?.style {
            margin = Margin(0.px)
            padding = Padding(0.px)
            overflow = Overflow.hidden
            backgroundColor = Color(cssVar("vscode-editor-background"))
        } ?: return

        // get target (body) and inject canvas element
        val targetElement = document.getElementById("target") as? HTMLElement ?: return
        targetElement.innerHTML = ""
        val canvas = document.create.canvas {
            attributes["data-vscode-context"] = "{\"preventDefaultContextMenuItems\": true}"
        }.style {
            width = 100.vw
            height = 100.vh
        }

        // initialize hex grid
        val gl = canvas.getContext("webgl2")?.unsafeCast<WebGLRenderingContext>() ?: return
        val settings = GuiSpellCasting.getDefaultSettings(
            GetDefaultSettingsParams(
                istouchscreen = js("'ontouchstart' in document.documentElement") as Boolean
            )
        )
        hexGrid = GuiSpellCasting(
            GuiSpellcastingParams(
                gl,
                settings,
                DEFAULT_PATTERN_TYPE,
                { syncedState = copyResolvedPatternsToState(syncedState, it) },
                arrayOf()
            )
        )
        val initialPatterns = stateToResolvedPatterns(syncedState)
        hexGrid.setPatterns(initialPatterns, false)

        // set up event handlers
        var mouseX = 0.0
        var mouseY = 0.0
        var mouseDown = false

        canvas.onpointerdown = { event ->
            if (event.buttons == 2.toShort()) {
                event.preventDefault()
            } else {
                val primaryMouseButtonDown = (event.buttons.toInt() and 1) != 0
                console.log(primaryMouseButtonDown)
                if (primaryMouseButtonDown) {
                    mouseDown = true
                    hexGrid.mouseClicked(MousePos(mouseX, mouseY))
                    val selectedPattern = hexGrid.selectPattern(arrayOf(mouseX, mouseY))
                    val index = selectedPattern?.let { hexGrid.getPatterns().indexOf(it) }
                    if (selectedPattern != null) sendMessage(HexGridToBackendMsg.SelectPatternMsg(index))
                }
            }
        }
        canvas.onpointerup = { event ->
            if (event.buttons == 2.toShort()) event.preventDefault()

            mouseDown = false
            hexGrid.mouseReleased(MousePos(mouseX, mouseY))
        }
        canvas.onpointermove = { event ->
            val prevMouseX = mouseX
            val prevMouseY = mouseY
            mouseX = event.offsetX
            mouseY = event.offsetY

            val primaryMouseButtonDown = (event.buttons.toInt() and 1) != 0
            if (primaryMouseButtonDown && !mouseDown) {
                mouseDown = true
                hexGrid.mouseClicked(MousePos(mouseX, mouseY))
            }

            val mousePos = MousePos(mouseX, mouseY)
            val middleMouseDown = (event.buttons.toInt() and 4) != 0
            if (middleMouseDown) {
                hexGrid.pan(arrayOf(mouseX - prevMouseX, mouseY - prevMouseY))
            } else if (mouseDown) {
                hexGrid.mouseDragged(mousePos)
            } else {
                hexGrid.mouseMoved(mousePos)
            }
        }
        canvas.onpointercancel = {
            mouseDown = false
            hexGrid.mouseCanceled()
        }

        canvas.onwheel = handler@{ event ->
            event.preventDefault()

            val offset = hexGrid.coordsOffset.map { it * settings.guiScale }
            val zoomFactor = if (event.deltaY < 0) 1.1 else 1 / 1.1

            hexGrid.pan(
                arrayOf(
                    (event.offsetX - offset[0]) * (1 - zoomFactor),
                    (event.offsetY - offset[1]) * (1 - zoomFactor),
                )
            )
            settings.gridZoom /= zoomFactor
            settings.guiScale *= zoomFactor
        }

        document.addEventListener("keydown") { it ->
            val event = it as KeyboardEvent

            if (event.key == "d") {
                val patternToRemove = hexGrid.selectPattern(
                    arrayOf(
                        mouseX,
                        mouseY,
                    )
                )
                if (patternToRemove !== undefined) {
                    val patterns = hexGrid.getPatterns().toMutableList()
                    val index = patterns.indexOf(patternToRemove)
                    if (index != -1) {
                        patterns.removeAt(index)
                        hexGrid.setPatterns(patterns.toTypedArray(), true)
                        sendMessage(HexGridToBackendMsg.PatternWasDeletedMsg(index))
                    }
                }
            }
        }

        // render loop
        fun handleAnimationFrame(timestamp: Double) {
            maybeResizeCanvas(canvas, gl)
            hexGrid.render(
                RenderParams(
                    mouseX,
                    mouseY,
                    false,
                    timestamp,
                    1.0
                )
            )
            window.requestAnimationFrame(::handleAnimationFrame)
        }

        hexGrid.width

        // attach canvas and start render loop
        targetElement.append(canvas)
        window.requestAnimationFrame(::handleAnimationFrame)
    }


    private fun stateToResolvedPatterns(state: HexGridSyncedState): Array<ResolvedPattern> {
        val patternData = state.patternData
        return if (patternData != null) {
            state.patterns.zip(patternData).map {
                ResolvedPattern(
                    HexPattern(it.second.startDir, it.first.angles),
                    it.second.origin,
                    DEFAULT_PATTERN_TYPE
                )
            }
        } else {
            val unresolvedPatterns = hexGrid.layoutPatterns(state.patterns.toTypedArray())
            unresolvedPatterns.map { ResolvedPattern(it.pattern, it.origin, DEFAULT_PATTERN_TYPE) }.toList()
        }.toTypedArray()
    }

    private fun sort() {
        val unresolvedPatterns = hexGrid.layoutPatterns(syncedState.patterns.toTypedArray())
        val resolvedPatterns =
            unresolvedPatterns.map { ResolvedPattern(it.pattern, it.origin, DEFAULT_PATTERN_TYPE) }.toList()
                .toTypedArray()
        hexGrid.setPatterns(resolvedPatterns, true)
    }

    private fun copyResolvedPatternsToState(
        state: HexGridSyncedState,
        resolvedPatterns: Array<ResolvedPattern>
    ): HexGridSyncedState {
        val patterns = resolvedPatterns.map(ResolvedPattern::pattern)
        val patternData = resolvedPatterns.map {
            HexGridSyncedState.PatternData(
                it.origin,
                it.pattern.startDir,
                it.pattern.anglesSignature()
            )
        }
        return state.copy(patterns = patterns, patternData = patternData)
    }


    private fun maybeResizeCanvas(
        canvas: HTMLCanvasElement,
        gl: WebGLRenderingContext,
    ) {
        if (canvas.width != canvas.clientWidth || canvas.height != canvas.clientHeight) {
            canvas.width = canvas.clientWidth
            canvas.height = canvas.clientHeight
            gl.viewport(0, 0, canvas.width, canvas.height)
        }
    }

}

