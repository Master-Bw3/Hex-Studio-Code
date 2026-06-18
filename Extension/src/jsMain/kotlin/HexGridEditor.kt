import vscode.CancellationToken
import vscode.CustomTextEditorProvider
import vscode.Disposable
import vscode.ExtensionContext
import vscode.TextDocument
import vscode.Uri
import vscode.WebviewOptions
import vscode.WebviewPanel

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
                    <script>console.log("WHAT)</script>
                    </body>
                </html>
            """.trimIndent()
        }


        fun dispose() {}
    }


    companion object {
        private const val viewType = "hex-studio-code.hexcasting"

        fun register(context: ExtensionContext): Disposable {
            val provider = HexGridEditorProvider(context)
            return vscode.window.registerCustomEditorProvider(
                viewType,
                provider
            )
        }
    }
}

