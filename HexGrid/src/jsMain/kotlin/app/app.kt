package app


import dev.fritz2.core.render


fun main() {
    HexGrid.register()

    render("#target") { // using id selector here, leave blank to use document.body by default
        hexGrid {
            patterns(arrayOf())
        }
    }
}

