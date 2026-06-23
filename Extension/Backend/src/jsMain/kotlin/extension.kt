import hextools.renderer.HexAngles
import hextools.renderer.HexDirs
import hextools.renderer.HexPattern
import hexxyApi.BookOfHexxyApi
import hexxyApi.HexDebugApi
import hexxyApi.HexxyRegistry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import vscode.CancellationToken
import vscode.DocumentFilter
import vscode.DocumentFormattingEditProvider
import vscode.ExtensionContext
import vscode.ExtensionMode
import vscode.FormattingOptions
import vscode.TextDocument
import vscode.Uri
import vscode.WebviewPanel
import vscode.commands.registerCommand
import vscode.window.showInformationMessage


const val hexVersion = "latest/main"
val bookOfHexxyApi = BookOfHexxyApi("https://book.hexxy.media")
val hexDebugApi = HexDebugApi("https://hexbug.hexxy.media")

val openHexGridEditors: MutableSet<HexGridEditorProvider.HexGridEditor> = mutableSetOf()

@JsExport
fun activate(context: ExtensionContext) = CoroutineScope(Dispatchers.Default).launch {
    val bookOfHexxyRegistry: Deferred<HexxyRegistry?> = async { bookOfHexxyApi.getData(hexVersion) }

    context.subscriptions.asDynamic().push(HexGridEditorProvider.register(context, bookOfHexxyRegistry))
}.let { }

@JsExport
fun deactivate() {

}


fun nonce(): String {
    var text = ""
    val possible =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
    for (i in 0 until 32) {
        text += possible.random()
    }
    return text
}

fun extensionUri(context: ExtensionContext): Uri =
    if (context.extensionMode == ExtensionMode.Development) {
        Uri.joinPath(context.extensionUri, "kotlin")
    } else {
        context.extensionUri
    }

