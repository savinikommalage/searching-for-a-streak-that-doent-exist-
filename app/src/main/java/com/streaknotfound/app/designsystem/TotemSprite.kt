package com.streaknotfound.app.designsystem

import androidx.compose.ui.graphics.Color

object TotemSprite {

    const val SIZE = 16

    val grid: List<String> = listOf(
        "................",
        ".....GGGGGG.....",
        "....GCCCCCCG....",
        "....ICAABBCI....",
        "....IDDBCDDI....",
        "....IAEDDAEI....",
        "....IEHABEHI....",
        "....IFDBCDFI....",
        ".GGGGIFCCFIGGGG.",
        ".GCDICDFFDFIFDI.",
        "..IIGBABCCDGII..",
        "....GCDDDDFI....",
        "....IGGGGGGI....",
        ".....IDFFFI.....",
        ".....IDFFDI.....",
        "......IIII......"
    )

    private val colors = mapOf(
        'A' to Color(0xFFFDFBEE),
        'B' to Color(0xFFF8EEA5),
        'C' to Color(0xFFEADB84),
        'D' to Color(0xFFD1A75D),
        'E' to Color(0xFF41E67F),
        'F' to Color(0xFFC58742),
        'G' to Color(0xFFA05B23),
        'H' to Color(0xFF00BB46),
        'I' to Color(0xFF85400F)
    )

    fun colorAt(row: Int, col: Int): Color? = grid.getOrNull(row)?.getOrNull(col)?.let(colors::get)

    val sprite: PixelSprite = PixelSprite(
        width = SIZE,
        height = SIZE,
        rects = (0 until SIZE).flatMap { row ->
            (0 until SIZE).mapNotNull { col -> colorAt(row, col)?.let { PixelRect(col, row, 1, 1, it) } }
        }
    )
}
