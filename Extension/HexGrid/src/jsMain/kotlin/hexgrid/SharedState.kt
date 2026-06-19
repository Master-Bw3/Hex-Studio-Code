package hexgrid

import hextools.renderer.HexToolsEndecs
import hextools.renderer.ResolvedPattern
import io.github.master_bw3.kendec.impl.StructEndecBuilder

data class SharedState(val patterns: List<ResolvedPattern> = listOf()) {

    companion object {
        val ENDEC = StructEndecBuilder.of(
            HexToolsEndecs.RESOLVED_PATTERN.listOf().fieldOf("patterns", SharedState::patterns),
            ::SharedState
        )
    }
}