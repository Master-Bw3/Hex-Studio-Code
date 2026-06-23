import com.github.h0tk3y.betterParse.grammar.parseToEnd
import dev.karmakrafts.kompress.deflate.Deflater
import dev.karmakrafts.kompress.deflate.Inflater
import hexparser.HexParser
import hexparser.Program
import hexparser.toPatternList
import hexxyApi.HexxyRegistry
import io.github.master_bw3.kendec.Endec
import io.github.master_bw3.kendec.format.buffer.BufferDeserializer
import io.github.master_bw3.kendec.format.buffer.BufferSerializer
import kotlinx.coroutines.Deferred
import kotlinx.html.ScriptCrossorigin
import kotlinx.html.body
import kotlinx.html.head
import kotlinx.html.html
import kotlinx.html.id
import kotlinx.html.meta
import kotlinx.html.script
import kotlinx.html.stream.appendHTML
import okio.Buffer
import shared.BackendToHexGridMsg
import shared.HexGridSyncedState
import shared.HexGridToBackendMsg
import vscode.CancellationToken
import vscode.CustomTextEditorProvider
import vscode.Disposable
import vscode.ExtensionContext
import vscode.Position
import vscode.Range
import vscode.TextDocument
import vscode.Uri
import vscode.WebviewPanel
import vscode.WorkspaceEdit
import vscode.window.registerCustomEditorProvider
import vscode.workspace.applyEdit
import kotlin.io.encoding.Base64

class HexGridEditorProvider(
    val context: ExtensionContext,
    val hexxyRegistry: HexxyRegistry,
) : CustomTextEditorProvider {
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
    ) : SyncedCustomTextEditor<HexGridSyncedState, BackendToHexGridMsg, HexGridToBackendMsg>(
        document,
        webviewPanel,
        token,
        context
    ) {

        override val sendToWebViewMsgEndec: Endec<BackendToHexGridMsg> = BackendToHexGridMsg.ENDEC
        override val receiveFromWebViewMsgEndec: Endec<HexGridToBackendMsg> = HexGridToBackendMsg.ENDEC
        override val syncedStateEndec: Endec<HexGridSyncedState> = HexGridSyncedState.ENDEC

        val nonce = nonce()
        val scriptUri = Uri.joinPath(extensionUri(context), "HexGrid.js")

        override val pageContent: String = StringBuilder("<!doctype html>\n").appendHTML()
            .html {
                head {
                    meta { charset = "UTF-8" }
                    meta {
                        name = "viewport"
                        content = "width=device-width, initial-scale=1"
                    }
                }
                body {
                    id = "target"
                    script {
                        crossorigin = ScriptCrossorigin.anonymous
                        nonce = this@HexGridEditor.nonce
                        src = webview.asWebviewUri(scriptUri).toString()
                    }
                }
            }.toString()

        override fun handleMsgFromWebView(msg: HexGridToBackendMsg) {
            when (msg) {
                is HexGridToBackendMsg.DummyMsg -> Unit
            }
        }

        override fun saveStateToDocument(state: HexGridSyncedState, document: TextDocument) {
            val code = state.patterns.joinToString("\n") { it.asString(hexxyRegistry::getActionBySignature) }

            val gridState = state.patternData
            val gridStateString = gridState?.let {
                HexGridSyncedState.PatternData.ENDEC.listOf().encodeFully({ BufferSerializer(Buffer()) }, gridState)
                    .run { readByteArray() }
                    .let { Deflater.compress(it, Deflater.MAX_LEVEL) }
                    .let { Base64.encode(it) }
            }

            val edit = WorkspaceEdit().apply {
                replace(
                    document.uri,
                    Range(0, 0, document.lineCount, 0),
                    code
                )
                if (gridStateString != null) {
                    insert(document.uri, Position(0, 0), "//grid-data:$gridStateString\n")
                }
            }

            applyEdit(edit)
        }

        override fun loadStateFromDocument(document: TextDocument): HexGridSyncedState {
            val ast = try {
                HexParser().parseToEnd(document.getText().trim())
            } catch (_: Exception) {
                console.warn("failed to parse document ${document.uri}")
                Program(listOf())
            }

            console.log(ast)

            val patterns = ast.toPatternList(hexxyRegistry)

            val dataStrComment = document.lineAt(0).text
            var patternData = if (dataStrComment.startsWith("//grid-data:")) {
                try {
                    val dataStr = dataStrComment.removePrefix("//grid-data:")
                    val decoded = Base64.decode(dataStr)
                    val deflated = Inflater.decompress(decoded)
                    val buffer = Buffer().apply { write(deflated) }
                    HexGridSyncedState.PatternData.ENDEC.listOf().decodeFully(::BufferDeserializer, buffer)
                } catch (_: Exception) {
                    null
                }
            } else null

            if (patternData != null && (patternData.size != patterns.size ||
                        patternData.zip(patterns).any { it.first.hash != it.second.anglesSignature() })
            ) {
                patternData = null
            }

            return HexGridSyncedState(patterns, patternData)
        }

        override fun dispose() {

        }
    }


    companion object {
        private const val VIEW_TYPE = "hex-studio-code.hexcasting"

        suspend fun register(
            context: ExtensionContext,
            hexxyRegistry: Deferred<HexxyRegistry?>,
        ): Disposable {
            val provider = HexGridEditorProvider(context, hexxyRegistry.await()!!)
            return registerCustomEditorProvider(
                VIEW_TYPE,
                provider
            )
        }
    }
}

