import hextools.renderer.HexAngles
import hextools.renderer.HexDirs
import hextools.renderer.HexPattern
import vscode.ExtensionContext
import vscode.ExtensionMode
import vscode.Uri
import vscode.commands.registerCommand
import vscode.window.showInformationMessage


@JsExport
fun activate(context: ExtensionContext) {
    val disposable = registerCommand("hex-studio-code.helloWorld", {
        val hexdir = HexPattern(HexDirs.NORTH_EAST, arrayOf(HexAngles.LEFT))
        showInformationMessage("Hello World from ${hexdir}!")
    })

    context.subscriptions.asDynamic().push(disposable)
    context.subscriptions.asDynamic().push(HexGridEditorProvider.register(context))
}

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

