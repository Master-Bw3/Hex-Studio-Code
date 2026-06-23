import hextools.renderer.HexPattern
import hexxyApi.Action


fun HexPattern.asString(actionBySignature: (String) -> Action?): String {
    val name = actionBySignature(this.anglesSignature())?.name

    return name ?: "<$this>"
}