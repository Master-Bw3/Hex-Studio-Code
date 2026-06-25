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
import vscode.TreeViewOptions
import vscode.Uri
import vscode.WebviewPanel
import vscode.WorkspaceEdit
import vscode.commands.registerCommand
import vscode.window.registerCustomEditorProvider
import vscode.workspace.applyEdit
import vscode.workspace.onDidChangeTextDocument
import kotlin.io.encoding.Base64

class HexGridEditorProvider(
    val context: ExtensionContext,
    val hexxyRegistry: HexxyRegistry,
    val treeDataProvider: PatternsTreeViewProvider,
) : CustomTextEditorProvider {
    var activeEditor: HexGridEditor? = null
        private set

    override fun resolveCustomTextEditor(
        document: TextDocument,
        webviewPanel: WebviewPanel,
        token: CancellationToken
    ) {
        val editor = HexGridEditor(document, webviewPanel, token)
        editor.init()
        openHexGridEditors.add(editor)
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
        val treeView = vscode.window.createTreeView("patterns", TreeViewOptions(treeDataProvider = treeDataProvider, canSelectMany = true))

        val changeDocumentSubscription = onDidChangeTextDocument({
            treeDataProvider.items = HexExpressionTreeItem.fromPatternList(syncedState.patterns, hexxyRegistry)
        })

        val changeViewStateSubscription = webviewPanel.onDidChangeViewState({
            treeDataProvider.items = HexExpressionTreeItem.fromPatternList(syncedState.patterns, hexxyRegistry)

            updateActiveWebviewPanel()
        })

        init {
            updateActiveWebviewPanel()
            treeDataProvider.items = HexExpressionTreeItem.fromPatternList(syncedState.patterns, hexxyRegistry)
        }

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
                is HexGridToBackendMsg.PatternWasDeletedMsg -> Unit
                is HexGridToBackendMsg.SelectPatternMsg -> treeDataProvider.setSelectedPatterns(treeView, listOfNotNull(msg.index))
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
            if (webviewPanel == this@HexGridEditorProvider.activeEditor) {
                this@HexGridEditorProvider.activeEditor = null
            }
//            treeView.dispose()
            changeDocumentSubscription.dispose()
            changeViewStateSubscription.dispose()
        }


        fun sort() {
            sendMessage(BackendToHexGridMsg.SortMsg())
        }

        private fun updateActiveWebviewPanel() {
            if (webviewPanel.active) {
                this@HexGridEditorProvider.activeEditor = this
            } else if (webviewPanel == this@HexGridEditorProvider.activeEditor?.webviewPanel) {
                this@HexGridEditorProvider.activeEditor = null
            }
        }
    }


    companion object {
        private const val VIEW_TYPE = "hexStudioCode.hexGrid"

        private var editorId = 0

        suspend fun register(
            context: ExtensionContext,
            hexxyRegistry: Deferred<HexxyRegistry?>,
        ): Disposable {
            val (patternsTreeViewProvider, treeViewDisposable) = PatternsTreeViewProvider.register(context)
            context.subscriptions.asDynamic().push(treeViewDisposable)

            val provider = HexGridEditorProvider(context, hexxyRegistry.await()!!, patternsTreeViewProvider)

            val sortCommand = registerCommand("hexStudioCode.sortPatterns", {
                val editor = provider.activeEditor
                if (editor != null) {
                    provider.activeEditor?.sort()
                }
            })
            context.subscriptions.asDynamic().push(sortCommand)

            val newGridCommand = registerCommand("hexStudioCode.hexGrid.new", callback@{
                val workspaceFolders = vscode.workspace.workspaceFolders
                if (workspaceFolders.isNullOrEmpty()) {
                    vscode.window.showErrorMessage("Creating a new hex grid requires opening a workspace")
                    return@callback Unit
                }

                val uri = Uri.joinPath(workspaceFolders[0].uri, "new-${editorId++}.hexpattern")
                .with(js("{ scheme: \"untitled\" }"))

                vscode.commands.executeCommand<Unit>("vscode.openWith", uri, VIEW_TYPE)
            })
            context.subscriptions.asDynamic().push(newGridCommand)


            return registerCustomEditorProvider(
                VIEW_TYPE,
                provider
            )
        }
    }
}

