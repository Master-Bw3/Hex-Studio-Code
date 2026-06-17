import vscode.CancellationToken
import vscode.CustomTextEditorProvider
import vscode.Disposable
import vscode.ExtensionContext
import vscode.TextDocument
import vscode.Uri
import vscode.WebviewPanel
import kotlin.js.Promise

class HexGridEditorProvider(val context: ExtensionContext) : CustomTextEditorProvider {
    override fun resolveCustomTextEditor(
        document: TextDocument,
        webviewPanel: WebviewPanel,
        token: CancellationToken
    ): Any? {

        return 1;
    }

    inner class HexGridEditor(
        val document: TextDocument,
        val webviewPanel: WebviewPanel,
        val token: CancellationToken
    ) {
        val webview = webviewPanel.webview
        val nonce = nonce()

        init {
            val dir = Uri.joinPath(context.extensionUri, "out/dist/assets")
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

