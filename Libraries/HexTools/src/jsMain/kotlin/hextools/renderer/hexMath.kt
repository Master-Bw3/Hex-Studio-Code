@file:JsModule("@hextools/renderer/staffGrid")
@file:JsNonModule

package hextools.renderer


external interface HexCoord {
    val q: Double
    val r: Double
}


external enum class HexAngle {
    FORWARD,
    RIGHT,
    RIGHT_BACK,
    BACK,
    LEFT_BACK,
    LEFT
}


external enum class HexDir {
    NORTH_EAST,
    EAST,
    SOUTH_EAST,
    SOUTH_WEST,
    WEST,
    NORTH_WEST,
}


external class HexPattern(val startDir: HexDir, val angles: Array<HexAngle> = definedExternally) {
    fun tryAppendDir(newDir: HexDir): Boolean

    fun finalDir(): HexDir

    fun anglesSignature(): String

    fun toShorthand(): String

    override fun  toString(): String
}

