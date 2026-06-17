import hextools.renderer.HexAngle
import hextools.renderer.HexDir
import hextools.renderer.HexPattern


@JsExport
fun activate(context: vscode.ExtensionContext) {
    val disposable = vscode.commands.registerCommand("helloworld.helloWorld", {
        val hexdir = HexPattern(HexDir.NORTH_EAST, arrayOf(HexAngle.LEFT))
        vscode.window.showInformationMessage("Hello World from ${hexdir}!")
    })

    context.subscriptions.asDynamic().push(disposable)
}

@JsExport
fun deactivate() {

}
