package hexgrid

import io.github.master_bw3.kendec.format.buffer.BufferDeserializer
import io.github.master_bw3.kendec.format.json.JsonDeserializer
import kotlinx.css.CssBuilder
import kotlinx.serialization.json.Json
import okio.Buffer
import org.w3c.dom.HTMLElement
import shared.BackendToHexGridMsg
import shared.HexGridToBackendMsg


external fun requestAnimationFrame(callback: (Double) -> Unit): Int
external fun cancelAnimationFrame(handle: Int)


fun <T : HTMLElement> T.style(builder: CssBuilder.() -> Unit): T {
    this.style.cssText = CssBuilder().apply(builder).toString()
    return this
}

fun cssVar(name: String): String {
    return "var(--$name)"
}

class MockWebViewApi<T>(private var state: T) : WebviewApi<T> {

    override fun postMessage(message: Any) {
        console.info("posted message:", message)
    }

    override fun getState(): T {
        console.info("retrieved state:", state)
        return state
    }

    override fun setState(newState: T): T {
        console.info("set state:", newState)

        this.state = newState
        return this.state
    }

}