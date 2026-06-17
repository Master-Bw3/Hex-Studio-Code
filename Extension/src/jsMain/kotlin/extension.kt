import hextools.renderer.HexAngle
import hextools.renderer.HexDir
import hextools.renderer.HexPattern


@JsExport
fun activate(context: vscode.ExtensionContext) {
    val disposable = vscode.commands.registerCommand("hex-studio-code.helloWorld", {
        val hexdir = HexPattern(HexDir.NORTH_EAST, arrayOf(HexAngle.LEFT))
        vscode.window.showInformationMessage("Hello World from ${hexdir}!")
    })

    context.subscriptions.asDynamic().push(disposable)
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