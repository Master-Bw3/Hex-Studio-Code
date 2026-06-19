package shared

import hextools.renderer.HexToolsEndecs
import hextools.renderer.ResolvedPattern
import io.github.master_bw3.kendec.Endec
import io.github.master_bw3.kendec.PrimitiveEndecs
import io.github.master_bw3.kendec.StructEndec
import io.github.master_bw3.kendec.dispatchedStructEndecOf
import io.github.master_bw3.kendec.impl.StructEndecBuilder

sealed interface BackendToHexGridMsg {

    companion object {
        private enum class MsgType {
            UPDATE_GRID,
        }

        private val variants =
            mapOf(
                MsgType.UPDATE_GRID to UpdateGrid.ENDEC,
            )

        private fun instanceToVariant(msg: BackendToHexGridMsg) = when (msg) {
            is UpdateGrid -> MsgType.UPDATE_GRID
        }

        val ENDEC: StructEndec<BackendToHexGridMsg> =
            dispatchedStructEndecOf(
                { type -> variants[type] ?: error("Unknown message type: $type") },
                BackendToHexGridMsg::instanceToVariant,
                enumEndec<MsgType>()
            )
    }

    data class UpdateGrid(
        val resolvedPatterns: List<ResolvedPattern>,
    ) : BackendToHexGridMsg {

        companion object {
            val ENDEC = StructEndecBuilder.of(
                HexToolsEndecs.RESOLVED_PATTERN
                    .listOf()
                    .fieldOf("resolved_patterns", UpdateGrid::resolvedPatterns),
                ::UpdateGrid
            )
        }
    }
}


sealed interface HexGridToBackendMsg {

    companion object {
        private enum class MsgType {
            UPDATE_DOCUMENT,
        }

        private val variants =
            mapOf(
                MsgType.UPDATE_DOCUMENT to UpdateDocument.ENDEC,
            )

        private fun instanceToVariant(msg: HexGridToBackendMsg) = when (msg) {
            is UpdateDocument -> MsgType.UPDATE_DOCUMENT
        }

        val ENDEC: StructEndec<HexGridToBackendMsg> =
            dispatchedStructEndecOf(
                { type -> variants[type] ?: error("Unknown message type: $type") },
                HexGridToBackendMsg::instanceToVariant,
                enumEndec<MsgType>()
            )
    }

    data class UpdateDocument(
        val resolvedPatterns: List<ResolvedPattern>,
    ) : HexGridToBackendMsg {

        companion object {
            val ENDEC = StructEndecBuilder.of(
                HexToolsEndecs.RESOLVED_PATTERN
                    .listOf()
                    .fieldOf("resolved_patterns", UpdateDocument::resolvedPatterns),
                ::UpdateDocument
            )
        }
    }
}


inline fun <reified E : Enum<E>> enumEndec(): Endec<E> =
    PrimitiveEndecs.STRING.xmap(
        ::enumValueOf,
        Enum<E>::name
    )