package hexgrid

import io.github.master_bw3.kendec.Endec
import io.github.master_bw3.kendec.format.json.JsonDeserializer
import io.github.master_bw3.kendec.format.json.JsonSerializer
import io.github.master_bw3.kendec.impl.EitherEndec
import io.github.master_bw3.kendec.util.Either
import kotlinx.browser.window
import kotlinx.serialization.json.Json
import org.w3c.dom.MessageEvent
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

abstract class SyncedWebView<SyncedStateType, ReceiveFromExtensionMsgType, SendToExtensionMsgType>(initialState: SyncedStateType) {
    private val webviewApi: WebviewApi<String?> = vscodeApi

    abstract val receiveFromExtensionMsgEnded: Endec<ReceiveFromExtensionMsgType>
    abstract val sendToExtensionMsgEndec: Endec<SendToExtensionMsgType>
    abstract val syncedStateEndec: Endec<SyncedStateType>

    protected var syncedState: SyncedStateType by WebViewApiSyncedStateDelegate(
        webviewApi,
        { syncedStateEndec },
        initialState
    )

    private val wrappedReceiveFromExtensionMsgEndec: EitherEndec<SyncedStateType, ReceiveFromExtensionMsgType>
        get() = EitherEndec(syncedStateEndec, receiveFromExtensionMsgEnded, true)

    private val wrappedSendToExtensionMsgEndec: EitherEndec<SyncedStateType, SendToExtensionMsgType>
        get() = EitherEndec(syncedStateEndec, sendToExtensionMsgEndec, true)

    abstract fun handleSyncedStateUpdate(state: SyncedStateType)

    abstract fun handleReceiveMsg(msg: ReceiveFromExtensionMsgType)

    protected fun sendMessage(msg: SendToExtensionMsgType) {
        val encoded = wrappedSendToExtensionMsgEndec
            .encodeFully(JsonSerializer::of, Either.Right(msg))

        webviewApi.postMessage(Json.encodeToString(encoded))
    }

    protected fun receiveMessage(event: MessageEvent) {
        val msg = try {
            wrappedReceiveFromExtensionMsgEndec.decodeFully(
                JsonDeserializer::of, Json.parseToJsonElement(event.data as String)
            )
        } catch (err: Exception) {
            console.warn("unexpected message received:", event, err)
            return
        }

        when (msg) {
            is Either.Left -> {
                webviewApi.setState(event.data as String)
                handleSyncedStateUpdate(msg.value)
            }

            is Either.Right -> handleReceiveMsg(msg.value)
        }
    }

    open fun init() {
        window.addEventListener("message") { receiveMessage(it as MessageEvent) }
    }
}

private class WebViewApiSyncedStateDelegate<SharedStateType>(
    private val api: WebviewApi<String?>,
    private val syncedStateEndec: () -> Endec<SharedStateType>,
    private val initialState: SharedStateType
) : ReadWriteProperty<Any?, SharedStateType> {

    override fun getValue(thisRef: Any?, property: KProperty<*>): SharedStateType {
        return api.getState()
            ?.let {
                syncedStateEndec().decodeFully(
                    JsonDeserializer::of,
                    Json.parseToJsonElement(it)
                )
            } ?: initialState
    }

    override fun setValue(thisRef: Any?, property: KProperty<*>, value: SharedStateType) {
        api.setState(
            Json.encodeToString(
                syncedStateEndec().encodeFully(
                    JsonSerializer::of,
                    value
                )
            )
        )
        // send sync state message
        val encoded = EitherEndec(syncedStateEndec(), syncedStateEndec(), true)
            .encodeFully(JsonSerializer::of, Either.Left(value))

        api.postMessage(Json.encodeToString(encoded))
    }
}