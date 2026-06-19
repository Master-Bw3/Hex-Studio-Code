package hexgrid

import io.github.master_bw3.kendec.format.buffer.BufferDeserializer
import kotlinx.css.CssBuilder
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
        val decoded = HexGridToBackendMsg.ENDEC
            .decodeFully(::BufferDeserializer, Buffer().write(message.unsafeCast<ByteArray>()))

        console.log("posted message:", decoded)
    }

    override fun getState(): T {
        console.log("retrieved state:", state)
        return state
    }

    override fun setState(newState: T): T {
        console.log("set state:", newState)

        this.state = newState
        return this.state
    }

}