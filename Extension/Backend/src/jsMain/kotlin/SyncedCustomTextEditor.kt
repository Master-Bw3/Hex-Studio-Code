import io.github.master_bw3.kendec.Endec
import io.github.master_bw3.kendec.format.json.JsonDeserializer
import io.github.master_bw3.kendec.format.json.JsonSerializer
import io.github.master_bw3.kendec.impl.EitherEndec
import io.github.master_bw3.kendec.util.Either
import kotlinx.serialization.json.Json
import vscode.CancellationToken
import vscode.ExtensionContext
import vscode.TextDocument
import vscode.WebviewOptions
import vscode.WebviewPanel
import vscode.workspace.onDidChangeTextDocument

abstract class SyncedCustomTextEditor<SyncedStateType, SendToWebViewMsgType, ReceiveFromWebViewMsgType>(
    val document: TextDocument,
    val webviewPanel: WebviewPanel,
    val token: CancellationToken,
    val context: ExtensionContext,
) {
    abstract val pageContent: String
    abstract val sendToWebViewMsgEndec: Endec<SendToWebViewMsgType>
    abstract val receiveFromWebViewMsgEndec: Endec<ReceiveFromWebViewMsgType>
    abstract val syncedStateEndec: Endec<SyncedStateType>

    protected var syncedState: SyncedStateType
        get() = loadStateFromDocument(document)
        set(newState) = saveStateToDocument(newState, document)

    private val wrappedSendToWebViewMsgEndec: EitherEndec<SyncedStateType, SendToWebViewMsgType>
        get() = EitherEndec(syncedStateEndec, sendToWebViewMsgEndec, true)

    private val wrappedReceiveFromWebViewMsgEndec: EitherEndec<SyncedStateType, ReceiveFromWebViewMsgType>
        get() = EitherEndec(syncedStateEndec, receiveFromWebViewMsgEndec, true)

    abstract fun handleMsgFromWebView(msg: ReceiveFromWebViewMsgType)

    abstract fun saveStateToDocument(state: SyncedStateType, document: TextDocument)

    abstract fun loadStateFromDocument(document: TextDocument): SyncedStateType

    abstract fun dispose()

    protected fun sendMessage(msg: SendToWebViewMsgType) {
        val encoded = wrappedSendToWebViewMsgEndec
            .encodeFully(JsonSerializer::of, Either.Right(msg))

        webview.postMessage(Json.encodeToString(encoded))
    }

    protected fun receiveMessage(encodedMsg: Any) {
        val msg = wrappedReceiveFromWebViewMsgEndec.decodeFully(
            JsonDeserializer::of, Json.parseToJsonElement(encodedMsg as String)
        )

        when (msg) {
            is Either.Left -> saveStateToDocument(msg.value, this.document)
            is Either.Right -> handleMsgFromWebView(msg.value)
        }
    }

    fun syncToWebView() {
        val encoded = wrappedSendToWebViewMsgEndec
            .encodeFully(JsonSerializer::of, Either.Left(loadStateFromDocument(this.document)))

        webview.postMessage(Json.encodeToString(encoded))
    }

    val webview = webviewPanel.webview

    fun init() {
        webview.options = WebviewOptions(enableScripts = true)
        webview.html = pageContent

        // handle messages sent from web view
        webview.onDidReceiveMessage(this::receiveMessage)

        // handle document edits
        val changeDocumentSubscription = onDidChangeTextDocument({
            syncToWebView()
        })
        val changeViewSubscription = webviewPanel.onDidChangeViewState({
            syncToWebView()
        })

        // dispose disposables
        webviewPanel.onDidDispose({
            changeDocumentSubscription.dispose()
            changeViewSubscription.dispose()
            dispose()
        })

        syncToWebView()
    }
}