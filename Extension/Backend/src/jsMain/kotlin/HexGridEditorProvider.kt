import com.github.h0tk3y.betterParse.grammar.parseToEnd
import hexparser.HexParser
import hexparser.Program
import hextools.renderer.HexToolsEndecs
import hextools.renderer.ResolvedPattern
import hexxyApi.HexxyRegistry
import io.github.master_bw3.kendec.Endec
import io.github.master_bw3.kendec.format.json.JsonDeserializer
import io.github.master_bw3.kendec.format.json.JsonSerializer
import kotlinx.serialization.json.Json
import shared.BackendToHexGridMsg
import shared.HexGridSharedState
import shared.HexGridToBackendMsg
import vscode.CancellationToken
import vscode.CustomTextEditorProvider
import vscode.Disposable
import vscode.ExtensionContext
import vscode.Range
import vscode.TextDocument
import vscode.Uri
import vscode.WebviewPanel
import vscode.WorkspaceEdit
import vscode.window.registerCustomEditorProvider
import vscode.workspace.applyEdit

class HexGridEditorProvider(val context: ExtensionContext, val hexxyRegistry: HexxyRegistry) : CustomTextEditorProvider {
    override fun resolveCustomTextEditor(
        document: TextDocument,
        webviewPanel: WebviewPanel,
        token: CancellationToken
    ) {
        val editor = HexGridEditor(document, webviewPanel, token)
        editor.init()
    }

    inner class HexGridEditor(
        document: TextDocument,
        webviewPanel: WebviewPanel,
        token: CancellationToken,
    ) : SyncedCustomTextEditor<HexGridSharedState, BackendToHexGridMsg, HexGridToBackendMsg>(
        document,
        webviewPanel,
        token,
        context
    ) {

        override val sendToWebViewMsgEndec: Endec<BackendToHexGridMsg> = BackendToHexGridMsg.ENDEC
        override val receiveFromWebViewMsgEndec: Endec<HexGridToBackendMsg> = HexGridToBackendMsg.ENDEC
        override val syncedStateEndec: Endec<HexGridSharedState> = HexGridSharedState.ENDEC

        val nonce = nonce()
        val scriptUri = Uri.joinPath(extensionUri(context), "HexGrid.js")

        override val pageContent: String = """
               <!doctype html>
                   <html>
                   <head>
                       <meta charset="UTF-8">
                       <meta content="width=device-width, initial-scale=1" name="viewport">
                   </head>
                   <body id="target">
                   Loading...
                   <script crossorigin .nonce=$nonce src="${webview.asWebviewUri(scriptUri)}"></script>
                   </body>
               </html>
           """.trimIndent()

        override fun handleMsgFromWebView(msg: HexGridToBackendMsg) {
            when (msg) {
                is HexGridToBackendMsg.DummyMsg -> Unit
            }
        }

        override fun saveStateToDocument(state: HexGridSharedState, document: TextDocument) {
            val newDocumentContent = HexToolsEndecs.RESOLVED_PATTERN.listOf()
                .encodeFully(JsonSerializer::of, state.patterns)
                .let { Json.encodeToString(it) }

            val edit = WorkspaceEdit().apply {
                replace(
                    document.uri,
                    Range(0, 0, document.lineCount, 0),
                    newDocumentContent
                )
            }

            applyEdit(edit)
        }

        override fun loadStateFromDocument(document: TextDocument): HexGridSharedState {
//            val AST = try {
//                HexParser().parseToEnd(document.getText())
//            } catch (e: Exception) {
//                console.warn("failed to parse document ${document.uri}")
//                Program(listOf())
//            }
//
//            val patterns = AST.statements.map { action ->
//                ResolvedPattern
//            }
//
//            return HexGridSharedState(patterns = patterns)
            TODO()
        }

        override fun dispose() {

        }
    }


    companion object {
        private const val viewType = "hex-studio-code.hexcasting"

        fun register(context: ExtensionContext, hexxyRegistry: HexxyRegistry): Disposable {
            val provider = HexGridEditorProvider(context, hexxyRegistry)
            return registerCustomEditorProvider(
                viewType,
                provider
            )
        }
    }
}

