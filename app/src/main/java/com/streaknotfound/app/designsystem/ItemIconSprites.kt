package com.streaknotfound.app.designsystem

import com.streaknotfound.app.domain.model.IconId

/**
 * 16x16 pixel item icons drawn on Compose Canvas from the shared SpritePalette.
 */
object ItemIconSprites {

    fun get(icon: IconId): PixelSprite = when (icon) {
        IconId.MACE -> mace
        IconId.SPYGLASS -> spyglass
        IconId.TOTEM -> totem
        IconId.BOOK -> book
        IconId.DIAMOND -> diamond
        IconId.REDSTONE -> redstone
        IconId.PICKAXE -> pickaxe
        IconId.COMPASS -> compass
        IconId.POTION -> potion
        IconId.SWORD -> sword
    }

    private val mace = PixelSprite(
        16, 16,
        listOf(
            PixelRect(7, 1, 7, 7, SpritePalette.IronDark),
            PixelRect(8, 2, 5, 5, SpritePalette.IronHead),
            PixelRect(8, 2, 3, 2, SpritePalette.IronHighlight),
            PixelRect(10, 4, 2, 2, SpritePalette.PurpleCore),
            PixelRect(6, 8, 2, 2, SpritePalette.PurpleGlow),
            PixelRect(4, 10, 2, 2, SpritePalette.SlateLegs),
            PixelRect(2, 12, 2, 2, SpritePalette.IronDark)
        )
    )

    private val spyglass = PixelSprite(
        16, 16,
        listOf(
            PixelRect(10, 2, 4, 4, SpritePalette.DiamondCyan),
            PixelRect(11, 3, 2, 1, SpritePalette.WhitePure),
            PixelRect(8, 4, 4, 4, SpritePalette.GoldCrown),
            PixelRect(9, 5, 1, 1, SpritePalette.GoldHighlight),
            PixelRect(5, 7, 4, 4, SpritePalette.GoldShadow),
            PixelRect(2, 10, 4, 4, SpritePalette.DirtWood)
        )
    )

    private val totem = PixelSprite(
        16, 16,
        listOf(
            PixelRect(5, 2, 6, 5, SpritePalette.GoldCrown),
            PixelRect(6, 3, 4, 1, SpritePalette.GoldHighlight),
            PixelRect(6, 4, 1, 1, SpritePalette.XpLime),
            PixelRect(9, 4, 1, 1, SpritePalette.XpLime),
            PixelRect(2, 7, 12, 3, SpritePalette.GoldShadow),
            PixelRect(4, 7, 8, 2, SpritePalette.GoldCrown),
            PixelRect(5, 10, 6, 4, SpritePalette.GoldCrown),
            PixelRect(6, 14, 4, 1, SpritePalette.GoldShadow)
        )
    )

    private val book = PixelSprite(
        16, 16,
        listOf(
            PixelRect(3, 2, 10, 12, SpritePalette.DirtWood),
            PixelRect(4, 3, 8, 10, SpritePalette.PurpleCore),
            PixelRect(3, 3, 2, 10, SpritePalette.GoldShadow),
            PixelRect(6, 5, 5, 2, SpritePalette.GoldHighlight),
            PixelRect(5, 12, 8, 2, SpritePalette.WhitePure)
        )
    )

    private val diamond = PixelSprite(
        16, 16,
        listOf(
            PixelRect(6, 2, 4, 2, SpritePalette.DiamondCyan),
            PixelRect(4, 4, 8, 2, SpritePalette.DiamondCyan),
            PixelRect(3, 6, 10, 4, SpritePalette.DiamondCyan),
            PixelRect(5, 5, 2, 2, SpritePalette.WhitePure),
            PixelRect(4, 10, 8, 2, SpritePalette.DiamondCyan),
            PixelRect(6, 12, 4, 2, SpritePalette.IronDark)
        )
    )

    private val redstone = PixelSprite(
        16, 16,
        listOf(
            PixelRect(6, 3, 4, 2, SpritePalette.RedstoneBright),
            PixelRect(4, 5, 8, 4, SpritePalette.RedstoneBright),
            PixelRect(6, 6, 2, 2, SpritePalette.WhitePure),
            PixelRect(3, 9, 10, 3, SpritePalette.RedstoneBright),
            PixelRect(5, 12, 6, 2, SpritePalette.InkBlack)
        )
    )

    private val pickaxe = PixelSprite(
        16, 16,
        listOf(
            PixelRect(4, 2, 8, 2, SpritePalette.DiamondCyan),
            PixelRect(10, 4, 3, 4, SpritePalette.DiamondCyan),
            PixelRect(11, 8, 2, 2, SpritePalette.IronDark),
            PixelRect(8, 4, 2, 2, SpritePalette.WhitePure),
            PixelRect(7, 6, 2, 2, SpritePalette.DirtWood),
            PixelRect(5, 8, 2, 2, SpritePalette.DirtWood),
            PixelRect(3, 10, 2, 2, SpritePalette.DirtWood),
            PixelRect(2, 12, 2, 2, SpritePalette.DirtWood)
        )
    )

    private val compass = PixelSprite(
        16, 16,
        listOf(
            PixelRect(5, 2, 6, 12, SpritePalette.IronDark),
            PixelRect(2, 5, 12, 6, SpritePalette.IronDark),
            PixelRect(4, 4, 8, 8, SpritePalette.StoneLight),
            PixelRect(7, 5, 2, 3, SpritePalette.RedstoneBright),
            PixelRect(7, 8, 2, 3, SpritePalette.InkBlack)
        )
    )

    private val potion = PixelSprite(
        16, 16,
        listOf(
            PixelRect(6, 2, 4, 2, SpritePalette.DirtWood),
            PixelRect(7, 4, 2, 2, SpritePalette.StoneLight),
            PixelRect(4, 6, 8, 8, SpritePalette.StoneLight),
            PixelRect(5, 8, 6, 5, SpritePalette.PurpleGlow),
            PixelRect(6, 9, 2, 2, SpritePalette.WhitePure)
        )
    )

    private val sword = PixelSprite(
        16, 16,
        listOf(
            PixelRect(11, 2, 3, 3, SpritePalette.DiamondCyan),
            PixelRect(9, 4, 3, 3, SpritePalette.DiamondCyan),
            PixelRect(7, 6, 3, 3, SpritePalette.DiamondCyan),
            PixelRect(10, 4, 1, 1, SpritePalette.WhitePure),
            PixelRect(4, 8, 6, 2, SpritePalette.GoldCrown),
            PixelRect(6, 10, 2, 2, SpritePalette.GoldCrown),
            PixelRect(4, 10, 2, 2, SpritePalette.DirtWood),
            PixelRect(2, 12, 2, 2, SpritePalette.IronDark)
        )
    )
}
