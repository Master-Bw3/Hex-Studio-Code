package shared

import hextools.renderer.HexToolsEndecs
import hextools.renderer.ResolvedPattern
import io.github.master_bw3.kendec.impl.StructEndecBuilder

data class HexGridSharedState(val patterns: List<ResolvedPattern> = listOf()) {

    companion object {
        val ENDEC = StructEndecBuilder.of(
            HexToolsEndecs.RESOLVED_PATTERN.listOf().fieldOf("patterns", HexGridSharedState::patterns),
            ::HexGridSharedState
        )
    }
}