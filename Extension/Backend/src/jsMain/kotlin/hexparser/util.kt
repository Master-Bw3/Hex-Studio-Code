package hexparser

import hextools.renderer.HexAngles
import hextools.renderer.HexDirs
import hextools.renderer.HexPattern
import hexxyApi.HexxyRegistry

fun Program.toPatternList(hexxyRegistry: HexxyRegistry): List<HexPattern> {
    return statements.mapNotNull { statement ->
        when (statement) {
            is Embed.Plain -> embedToHexPattern(statement)
            is Iota.Action -> actionToHexPattern(statement, hexxyRegistry)
        }
    }
}

private fun actionToHexPattern(action: Iota.Action, hexxyRegistry: HexxyRegistry): HexPattern? {
        val fullName = when (action.value) {
            null -> action.name
            else -> "${action.name}: ${action.value}"
        }

        val actionData = hexxyRegistry.getActionByName(fullName) ?: return null
        val startDir = HexDirs[actionData.direction] ?: return null
        val angles = actionData.signature.mapNotNull(HexAngles::fromLetter).toTypedArray()

       return  HexPattern(startDir, angles)
}

private fun embedToHexPattern(embed: Embed): HexPattern?  {
    return if(embed is Embed.Plain && embed.iota is Iota.Pattern) {
        val startDir = HexDirs[embed.iota.direction.name] ?: return null
        val angles = embed.iota.angles.mapNotNull(HexAngles::fromLetter).toTypedArray()

        HexPattern(startDir, angles)
    } else null
}