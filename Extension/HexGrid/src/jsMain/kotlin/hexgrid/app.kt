package hexgrid

import hextools.renderer.DEFAULT_PATTERN_TYPE
import hextools.renderer.GetDefaultSettingsParams
import hextools.renderer.GuiSpellCasting
import hextools.renderer.GuiSpellcastingParams
import hextools.renderer.MousePos
import hextools.renderer.RenderParams
import io.github.master_bw3.kendec.Endec
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.css.*
import kotlinx.html.dom.create
import kotlinx.html.js.canvas
import org.khronos.webgl.WebGLRenderingContext
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.HTMLElement
import shared.BackendToHexGridMsg
import shared.HexGridToBackendMsg
import shared.HexGridSharedState


fun main() {
    HexGridWebView.init()
}

object HexGridWebView :
    SyncedWebView<HexGridSharedState, BackendToHexGridMsg, HexGridToBackendMsg>(HexGridSharedState()) {
    override val receiveFromExtensionMsgEnded: Endec<BackendToHexGridMsg> = BackendToHexGridMsg.ENDEC
    override val sendToExtensionMsgEndec: Endec<HexGridToBackendMsg> = HexGridToBackendMsg.ENDEC
    override val syncedStateEndec: Endec<HexGridSharedState> = HexGridSharedState.ENDEC


    lateinit var hexGrid: GuiSpellCasting

    override fun handleSyncedStateUpdate(state: HexGridSharedState) {
        hexGrid.setPatterns(state.patterns.toTypedArray(), false)
    }

    override fun handleReceiveMsg(msg: BackendToHexGridMsg) {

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
                { syncedState = syncedState.copy(patterns = it.toList()) },
                syncedState.patterns.toTypedArray()
            )
        )

        // set up event handlers
        var mouseX = 0.0
        var mouseY = 0.0
        var mouseDown = false

        canvas.onpointerdown = {
            mouseDown = true
            hexGrid.mouseClicked(MousePos(mouseX, mouseY))
        }
        canvas.onpointerup = {
            mouseDown = false
            hexGrid.mouseReleased(MousePos(mouseX, mouseY))
        }
        canvas.onpointermove = {
            mouseX = it.offsetX
            mouseY = it.offsetY
            val handler = if (mouseDown) hexGrid::mouseDragged else hexGrid::mouseMoved
            handler(MousePos(mouseX, mouseY))
        }
        canvas.onpointercancel = {
            mouseDown = false
            hexGrid.mouseCanceled()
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


        // attach canvas and start render loop
        targetElement.append(canvas)
        window.requestAnimationFrame(::handleAnimationFrame)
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

