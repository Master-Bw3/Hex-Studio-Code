import hextools.renderer.HexPattern
import hexxyApi.Action

fun List<HexPattern>.asString(actionBySignature: (String) -> Action?): String {
    return this.map {
        val name = actionBySignature(it.anglesSignature())?.name

        name ?: "<$it>"
    }.joinToString("\n")
}