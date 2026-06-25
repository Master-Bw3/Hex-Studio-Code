package shared

import io.github.master_bw3.kendec.Endec
import io.github.master_bw3.kendec.PrimitiveEndecs
import io.github.master_bw3.kendec.StructEndec
import io.github.master_bw3.kendec.dispatchedStructEndecOf
import io.github.master_bw3.kendec.impl.StructEndecBuilder
import io.github.master_bw3.kendec.unitEndecOf

sealed interface BackendToHexGridMsg {

    companion object {
        private enum class MsgType {
            SORT,
        }

        private val variants =
            mapOf(
                MsgType.SORT to SortMsg.ENDEC,
            )

        private fun instanceToVariant(msg: BackendToHexGridMsg) = when (msg) {
            is SortMsg -> MsgType.SORT
        }

        val ENDEC: StructEndec<BackendToHexGridMsg> =
            dispatchedStructEndecOf(
                { type -> variants[type] ?: error("Unknown message type: $type") },
                BackendToHexGridMsg::instanceToVariant,
                enumEndec<MsgType>()
            )
    }

    class SortMsg : BackendToHexGridMsg {
        companion object {
            val ENDEC = unitEndecOf(::SortMsg)
        }
    }
}


sealed interface HexGridToBackendMsg {

    companion object {
        private enum class MsgType {
            PATTERN_DELETED,
            SELECT_PATTERN,
        }

        private val variants =
            mapOf(
                MsgType.PATTERN_DELETED to PatternWasDeletedMsg.ENDEC,
                MsgType.SELECT_PATTERN to SelectPatternMsg.ENDEC
            )

        private fun instanceToVariant(msg: HexGridToBackendMsg) = when (msg) {
            is PatternWasDeletedMsg -> MsgType.PATTERN_DELETED
            is SelectPatternMsg -> MsgType.SELECT_PATTERN
        }

        val ENDEC: StructEndec<HexGridToBackendMsg> =
            dispatchedStructEndecOf(
                { type -> variants[type] ?: error("Unknown message type: $type") },
                HexGridToBackendMsg::instanceToVariant,
                enumEndec<MsgType>()
            )
    }

    data class PatternWasDeletedMsg(val index: Int) : HexGridToBackendMsg {
        companion object {
            val ENDEC = StructEndecBuilder.of(
                PrimitiveEndecs.INT.fieldOf("index", PatternWasDeletedMsg::index),
                ::PatternWasDeletedMsg
            )
        }
    }

    data class SelectPatternMsg(val index: Int?) : HexGridToBackendMsg {
        companion object {
            val ENDEC = StructEndecBuilder.of(
                PrimitiveEndecs.INT.nullableOf().fieldOf("index", SelectPatternMsg::index),
                ::SelectPatternMsg
            )
        }
    }
}


inline fun <reified E : Enum<E>> enumEndec(): Endec<E> =
    PrimitiveEndecs.STRING.xmap(
        ::enumValueOf,
        Enum<E>::name
    )