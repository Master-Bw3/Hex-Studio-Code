package shared

import hextools.renderer.HexAngle
import hextools.renderer.HexCoord
import hextools.renderer.HexDir
import hextools.renderer.HexPattern
import hextools.renderer.HexToolsEndecs
import io.github.master_bw3.kendec.PrimitiveEndecs
import io.github.master_bw3.kendec.impl.BuiltInEndecs
import io.github.master_bw3.kendec.impl.StructEndecBuilder

data class HexGridSyncedState(val patterns: List<HexPattern> = listOf(), val patternData: List<PatternData>? = null) {

    companion object {
        val ENDEC = StructEndecBuilder.of(
            HexToolsEndecs.HEX_PATTERN.listOf().fieldOf("patterns", HexGridSyncedState::patterns),
            PatternData.ENDEC.listOf().nullableOf().fieldOf("patternData", HexGridSyncedState::patternData),
            ::HexGridSyncedState
        )
    }

    data class PatternData(val origin: HexCoord, val startDir: HexDir, val hash: String) {
        companion object {
            val ENDEC = StructEndecBuilder.of(
                HexToolsEndecs.HEX_COORD.fieldOf("origin", PatternData::origin),
                HexToolsEndecs.HEX_DIR.fieldOf("start_dir", PatternData::startDir),
                PrimitiveEndecs.STRING.fieldOf("hash", PatternData::hash),
                ::PatternData
            )
        }
    }
}