import hextools.renderer.HexAngles
import hextools.renderer.HexDirs
import hextools.renderer.HexPattern
import hextools.renderer.HexToolsEndecs
import hextools.renderer.ResolvedPattern
import io.github.master_bw3.kendec.format.buffer.BufferDeserializer
import io.github.master_bw3.kendec.format.json.JsonDeserializer
import io.github.master_bw3.kendec.format.json.JsonSerializer
import vscode.CancellationToken
import vscode.CustomTextEditorProvider
import vscode.Disposable
import vscode.ExtensionContext
import vscode.TextDocument
import vscode.Uri
import vscode.WebviewOptions
import vscode.WebviewPanel
import kotlinx.serialization.json.Json
import io.github.master_bw3.kendec.format.buffer.BufferSerializer
import kotlinx.browser.window
import kotlinx.serialization.SerializationException
import okio.Buffer
import shared.BackendToHexGridMsg
import shared.HexGridToBackendMsg
import vscode.Range
import vscode.WorkspaceEdit
import vscode.window.registerCustomEditorProvider
import vscode.workspace.applyEdit
import vscode.workspace.onDidChangeTextDocument

class HexGridEditorProvider(val context: ExtensionContext) : CustomTextEditorProvider {
    override fun resolveCustomTextEditor(
        document: TextDocument,
        webviewPanel: WebviewPanel,
        token: CancellationToken
    ): Any = launch {
        val editor = HexGridEditor(document, webviewPanel, token)
        editor.init()
    }

    inner class HexGridEditor(
        val document: TextDocument,
        val webviewPanel: WebviewPanel,
        val token: CancellationToken
    ) {
        val webview = webviewPanel.webview
        val nonce = nonce()

        fun init() {
            val scriptUri = Uri.joinPath(extensionUri(context), "HexGrid.js")

            webview.options = WebviewOptions(enableScripts = true)
            webview.html = """
                <!doctype html>
                    <html>
                    <head>
                        <meta charset="UTF-8">
                        <meta content="width=device-width, initial-scale=1" name="viewport">
                    </head>
                    <body id="target">
                    Loading...
                    <script crossorigin nonce=$nonce src="${webview.asWebviewUri(scriptUri)}"></script>
                    </body>
                </html>
            """.trimIndent()

            updateWebView()

            webview.onDidReceiveMessage(
                { encodedMsg: Any ->
                    val msg =
                        HexGridToBackendMsg.ENDEC.decodeFully(
                            JsonDeserializer::of,
                            Json.parseToJsonElement(encodedMsg as String)
                        )

                    when (msg) {
                        is HexGridToBackendMsg.UpdateDocument -> applyDocumentEdit(msg.resolvedPatterns)
                    }
                }
            )

            val changeDocumentSubscription = onDidChangeTextDocument({
                updateWebView()
            })
            webviewPanel.onDidDispose({ changeDocumentSubscription.dispose() })
        }

        fun getDocumentData(): List<ResolvedPattern> {
            return try {
                HexToolsEndecs.RESOLVED_PATTERN.listOf()
                    .decodeFully(JsonDeserializer::of, Json.parseToJsonElement(document.getText()))
            } catch (e: Exception) {
                console.warn("failed to parse document ${document.uri}")
                listOf()
            }
        }

        fun encodeDocumentData(data: List<ResolvedPattern>): String = Json.encodeToString(
            HexToolsEndecs.RESOLVED_PATTERN.listOf()
                .encodeFully(JsonSerializer::of, data)
        )

        fun updateWebView() {
            val encoded = BackendToHexGridMsg.ENDEC
                .encodeFully(JsonSerializer::of, BackendToHexGridMsg.UpdateGrid(getDocumentData()))

            webview.postMessage(Json.encodeToString(encoded))
        }

        fun applyDocumentEdit(next: List<ResolvedPattern>) {
            val edit = WorkspaceEdit()

            edit.replace(
                document.uri,
                Range(0, 0, document.lineCount, 0),
                encodeDocumentData(next)
            )
            applyEdit(edit)
        }

    }


    companion object {
        private const val viewType = "hex-studio-code.hexcasting"

        fun register(context: ExtensionContext): Disposable {
            val provider = HexGridEditorProvider(context)
            return registerCustomEditorProvider(
                viewType,
                provider
            )
        }
    }
}

