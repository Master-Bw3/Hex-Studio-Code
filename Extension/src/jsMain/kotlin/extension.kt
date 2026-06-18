import hextools.renderer.HexAngle
import hextools.renderer.HexDir
import hextools.renderer.HexPattern
import vscode.ExtensionMode
import vscode.Uri


@JsExport
fun activate(context: vscode.ExtensionContext) {
    val disposable = vscode.commands.registerCommand("hex-studio-code.helloWorld", {
        val hexdir = HexPattern(HexDir.NORTH_EAST, arrayOf(HexAngle.LEFT))
        vscode.window.showInformationMessage("Hello World from 5 ${hexdir}!")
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

fun extensionUri(context: vscode.ExtensionContext): Uri =
    if (context.extensionMode == ExtensionMode.Development) {
        Uri.joinPath(context.extensionUri, "kotlin")
    } else {
        context.extensionUri
    }

