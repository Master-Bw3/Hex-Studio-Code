package hexgrid

import io.github.master_bw3.kendec.format.json.JsonDeserializer
import io.github.master_bw3.kendec.format.json.JsonSerializer
import kotlinx.serialization.json.Json
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty


object VSCodeApi {
    private val api by lazy { acquireVsCodeApi() }

    private val stateDelegate by lazy { WebviewStateDelegate(api) }

    var sharedState: SharedState by stateDelegate
        private set

    fun mapState(mapper: (SharedState) -> SharedState) {
        sharedState = mapper(sharedState)
    }

    fun postMessage(message: Any) {
        api.postMessage(message)
    }
}


private class WebviewStateDelegate(
    private val api: WebviewApi<String>
) : ReadWriteProperty<Any?, SharedState> {

    override fun getValue(thisRef: Any?, property: KProperty<*>): SharedState {
        return api.getState()
            ?.let {
                SharedState.ENDEC.decodeFully(
                    JsonDeserializer::of,
                    Json.parseToJsonElement(it)
                )
            } ?: SharedState()
    }

    override fun setValue(thisRef: Any?, property: KProperty<*>, value: SharedState) {
        api.setState(
            Json.encodeToString(
                SharedState.ENDEC.encodeFully(
                    JsonSerializer::of,
                    value
                )
            )
        )
    }
}

private external fun acquireVsCodeApi(): WebviewApi<dynamic>

external interface WebviewApi<T> {
    fun postMessage(message: Any)

    fun getState(): T?

    fun setState(newState: T): T
}