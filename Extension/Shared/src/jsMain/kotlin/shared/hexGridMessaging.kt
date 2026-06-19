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
            DUMMY_MSG,
        }

        private val variants =
            mapOf(
                MsgType.DUMMY_MSG to DummyMsg.ENDEC,
            )

        private fun instanceToVariant(msg: BackendToHexGridMsg) = when (msg) {
            is DummyMsg -> MsgType.DUMMY_MSG
        }

        val ENDEC: StructEndec<BackendToHexGridMsg> =
            dispatchedStructEndecOf(
                { type -> variants[type] ?: error("Unknown message type: $type") },
                BackendToHexGridMsg::instanceToVariant,
                enumEndec<MsgType>()
            )
    }

    data class DummyMsg(val fakeVal: Boolean) : BackendToHexGridMsg {
        companion object {
            val ENDEC = StructEndecBuilder.of(
                PrimitiveEndecs.BOOLEAN.fieldOf("fake_val", DummyMsg::fakeVal),
                ::DummyMsg
            )
        }
    }
}


sealed interface HexGridToBackendMsg {

    companion object {
        private enum class MsgType {
            DUMMY_MSG,
        }

        private val variants =
            mapOf(
                MsgType.DUMMY_MSG to DummyMsg.ENDEC,
            )

        private fun instanceToVariant(msg: HexGridToBackendMsg) = when (msg) {
            is DummyMsg -> MsgType.DUMMY_MSG
        }

        val ENDEC: StructEndec<HexGridToBackendMsg> =
            dispatchedStructEndecOf(
                { type -> variants[type] ?: error("Unknown message type: $type") },
                HexGridToBackendMsg::instanceToVariant,
                enumEndec<MsgType>()
            )
    }

    data class DummyMsg(val fakeVal: Boolean) : HexGridToBackendMsg {
        companion object {
            val ENDEC = StructEndecBuilder.of(
                PrimitiveEndecs.BOOLEAN.fieldOf("fake_val", DummyMsg::fakeVal),
                ::DummyMsg
            )
        }
    }
}


inline fun <reified E : Enum<E>> enumEndec(): Endec<E> =
    PrimitiveEndecs.STRING.xmap(
        ::enumValueOf,
        Enum<E>::name
    )