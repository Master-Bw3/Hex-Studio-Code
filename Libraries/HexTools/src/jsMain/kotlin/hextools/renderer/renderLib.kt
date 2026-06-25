package hextools.renderer

public fun screenCol(col: RGBColor): RGBColor {
    return RGBColor(screen(col.r), screen(col.g), screen(col.b))
}


public fun screenCol(col: RGBAColor): RGBAColor {
    return RGBAColor(screen(col.r), screen(col.g), screen(col.b), col.a)
}

public fun screen(n: Double): Double {
    return (n + 1.0) / 2.0
}