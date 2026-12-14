package com.streaknotfound.app.designsystem

import com.streaknotfound.app.domain.model.MascotId
import com.streaknotfound.app.domain.model.MascotPose

/**
 * Recreated pixel sprite grids for all 4 mascots (Main, Mace, Py Glace, Wembu)
 * across Idle, Celebrating, Slumped, Head (and Pointing for Main).
 * Zero raster PNG/JPG assets embedded.
 */
object MascotSprites {

    fun get(mascot: MascotId, pose: MascotPose): PixelSprite = when (mascot) {
        MascotId.MAIN -> when (pose) {
            MascotPose.IDLE -> mainIdle
            MascotPose.CELEBRATING -> mainCelebrating
            MascotPose.SLUMPED -> mainSlumped
            MascotPose.HEAD -> mainHead
            MascotPose.POINTING -> mainPointing
        }
        MascotId.MACE -> when (pose) {
            MascotPose.IDLE, MascotPose.POINTING -> maceIdle
            MascotPose.CELEBRATING -> maceCelebrating
            MascotPose.SLUMPED -> maceSlumped
            MascotPose.HEAD -> maceHead
        }
        MascotId.PY_GLACE -> when (pose) {
            MascotPose.IDLE, MascotPose.POINTING -> pyGlaceIdle
            MascotPose.CELEBRATING -> pyGlaceCelebrating
            MascotPose.SLUMPED -> pyGlaceSlumped
            MascotPose.HEAD -> pyGlaceHead
        }
        MascotId.WEMBU -> when (pose) {
            MascotPose.IDLE, MascotPose.POINTING -> wembuIdle
            MascotPose.CELEBRATING -> wembuCelebrating
            MascotPose.SLUMPED -> wembuSlumped
            MascotPose.HEAD -> wembuHead
        }
    }

    // ==================== MAIN SKIN (purple headband + yin-yang hoodie) ====================

    private val mainIdle = PixelSprite(
        width = 24, height = 32,
        rects = listOf(
            PixelRect(7, 1, 10, 2, SpritePalette.HairDark),
            PixelRect(6, 2, 12, 2, SpritePalette.HairMid),
            PixelRect(6, 4, 12, 2, SpritePalette.PurpleCore),
            PixelRect(11, 4, 2, 2, SpritePalette.StoneLight),
            PixelRect(7, 6, 10, 5, SpritePalette.SkinPeach),
            PixelRect(8, 7, 1, 2, SpritePalette.InkBlack),
            PixelRect(15, 7, 1, 2, SpritePalette.InkBlack),
            PixelRect(10, 9, 4, 1, SpritePalette.InkBlack),
            PixelRect(6, 11, 12, 10, SpritePalette.HoodieBody),
            PixelRect(3, 11, 3, 8, SpritePalette.HoodieSleeve),
            PixelRect(3, 19, 3, 2, SpritePalette.SkinPeach),
            PixelRect(18, 11, 3, 8, SpritePalette.HoodieSleeve),
            PixelRect(18, 19, 3, 2, SpritePalette.SkinPeach),
            // Yin-yang chest emblem
            PixelRect(9, 13, 6, 6, SpritePalette.StoneLight),
            PixelRect(12, 13, 3, 6, SpritePalette.InkBlack),
            PixelRect(10, 14, 1, 1, SpritePalette.InkBlack),
            PixelRect(13, 17, 1, 1, SpritePalette.StoneLight),
            PixelRect(7, 21, 4, 8, SpritePalette.PantsDark),
            PixelRect(13, 21, 4, 8, SpritePalette.PantsDark),
            PixelRect(7, 29, 4, 2, SpritePalette.StoneLight),
            PixelRect(13, 29, 4, 2, SpritePalette.StoneLight)
        )
    )

    private val mainCelebrating = PixelSprite(
        width = 24, height = 32,
        rects = listOf(
            // Raised arms
            PixelRect(2, 4, 3, 8, SpritePalette.HoodieSleeve),
            PixelRect(2, 2, 3, 2, SpritePalette.SkinPeach),
            PixelRect(19, 4, 3, 8, SpritePalette.HoodieSleeve),
            PixelRect(19, 2, 3, 2, SpritePalette.SkinPeach),
            // Head
            PixelRect(7, 1, 10, 2, SpritePalette.HairDark),
            PixelRect(6, 2, 12, 2, SpritePalette.HairMid),
            PixelRect(6, 4, 12, 2, SpritePalette.PurpleCore),
            PixelRect(11, 4, 2, 2, SpritePalette.StoneLight),
            PixelRect(7, 6, 10, 5, SpritePalette.SkinPeach),
            PixelRect(8, 7, 1, 2, SpritePalette.InkBlack),
            PixelRect(15, 7, 1, 2, SpritePalette.InkBlack),
            PixelRect(10, 9, 4, 1, SpritePalette.InkBlack),
            // Torso + yin-yang
            PixelRect(6, 11, 12, 10, SpritePalette.HoodieBody),
            PixelRect(9, 13, 6, 6, SpritePalette.StoneLight),
            PixelRect(12, 13, 3, 6, SpritePalette.InkBlack),
            PixelRect(10, 14, 1, 1, SpritePalette.InkBlack),
            PixelRect(13, 17, 1, 1, SpritePalette.StoneLight),
            // Legs + XP glow sneakers
            PixelRect(7, 21, 4, 8, SpritePalette.PantsDark),
            PixelRect(13, 21, 4, 8, SpritePalette.PantsDark),
            PixelRect(7, 29, 4, 2, SpritePalette.XpLime),
            PixelRect(13, 29, 4, 2, SpritePalette.XpLime)
        )
    )

    private val mainSlumped = PixelSprite(
        width = 24, height = 32,
        rects = listOf(
            PixelRect(7, 5, 10, 2, SpritePalette.HairDark),
            PixelRect(6, 6, 12, 2, SpritePalette.HairMid),
            PixelRect(6, 8, 12, 2, SpritePalette.PurpleCore),
            PixelRect(11, 8, 2, 2, SpritePalette.StoneLight),
            PixelRect(7, 10, 10, 5, SpritePalette.SkinPeach),
            // Tired horizontal eyes
            PixelRect(8, 12, 2, 1, SpritePalette.InkBlack),
            PixelRect(14, 12, 2, 1, SpritePalette.InkBlack),
            PixelRect(10, 14, 4, 1, SpritePalette.InkBlack),
            PixelRect(6, 15, 12, 8, SpritePalette.HoodieBody),
            PixelRect(3, 16, 3, 8, SpritePalette.HoodieSleeve),
            PixelRect(18, 16, 3, 8, SpritePalette.HoodieSleeve),
            PixelRect(9, 16, 6, 5, SpritePalette.StoneLight),
            PixelRect(12, 16, 3, 5, SpritePalette.InkBlack),
            PixelRect(7, 23, 4, 6, SpritePalette.PantsDark),
            PixelRect(13, 23, 4, 6, SpritePalette.PantsDark),
            PixelRect(7, 29, 4, 2, SpritePalette.StoneDark),
            PixelRect(13, 29, 4, 2, SpritePalette.StoneDark)
        )
    )

    private val mainPointing = PixelSprite(
        width = 24, height = 32,
        rects = listOf(
            PixelRect(7, 1, 10, 2, SpritePalette.HairDark),
            PixelRect(6, 2, 12, 2, SpritePalette.HairMid),
            PixelRect(6, 4, 12, 2, SpritePalette.PurpleCore),
            PixelRect(11, 4, 2, 2, SpritePalette.StoneLight),
            PixelRect(7, 6, 10, 5, SpritePalette.SkinPeach),
            PixelRect(8, 7, 1, 2, SpritePalette.InkBlack),
            PixelRect(15, 7, 1, 2, SpritePalette.InkBlack),
            PixelRect(10, 9, 4, 1, SpritePalette.InkBlack),
            PixelRect(6, 11, 12, 10, SpritePalette.HoodieBody),
            PixelRect(3, 11, 3, 8, SpritePalette.HoodieSleeve),
            PixelRect(3, 19, 3, 2, SpritePalette.SkinPeach),
            // Pointing arm right
            PixelRect(18, 11, 4, 3, SpritePalette.HoodieSleeve),
            PixelRect(22, 11, 2, 3, SpritePalette.SkinPeach),
            PixelRect(9, 13, 6, 6, SpritePalette.StoneLight),
            PixelRect(12, 13, 3, 6, SpritePalette.InkBlack),
            PixelRect(7, 21, 4, 8, SpritePalette.PantsDark),
            PixelRect(13, 21, 4, 8, SpritePalette.PantsDark),
            PixelRect(7, 29, 4, 2, SpritePalette.StoneLight),
            PixelRect(13, 29, 4, 2, SpritePalette.StoneLight)
        )
    )

    private val mainHead = PixelSprite(
        width = 16, height = 16,
        rects = listOf(
            PixelRect(2, 1, 12, 3, SpritePalette.HairDark),
            PixelRect(2, 4, 12, 2, SpritePalette.PurpleCore),
            PixelRect(7, 4, 2, 2, SpritePalette.StoneLight),
            PixelRect(2, 6, 12, 8, SpritePalette.SkinPeach),
            PixelRect(4, 8, 2, 2, SpritePalette.InkBlack),
            PixelRect(10, 8, 2, 2, SpritePalette.InkBlack),
            PixelRect(6, 11, 4, 1, SpritePalette.InkBlack)
        )
    )

    // ==================== WEMBU (purple body + gold crown + magenta gem) ====================

    private val wembuIdle = PixelSprite(
        width = 24, height = 32,
        rects = listOf(
            // Crown
            PixelRect(6, 1, 2, 2, SpritePalette.GoldCrown),
            PixelRect(11, 1, 2, 2, SpritePalette.GoldCrown),
            PixelRect(16, 1, 2, 2, SpritePalette.GoldCrown),
            PixelRect(6, 3, 12, 2, SpritePalette.GoldCrown),
            PixelRect(11, 3, 2, 2, SpritePalette.MagentaGem),
            // Head
            PixelRect(6, 5, 12, 7, SpritePalette.PurpleBright),
            PixelRect(7, 7, 2, 2, SpritePalette.InkBlack),
            PixelRect(15, 7, 2, 2, SpritePalette.InkBlack),
            PixelRect(9, 9, 6, 2, SpritePalette.InkBlack),
            PixelRect(11, 9, 2, 1, SpritePalette.PurpleBright),
            // Body & limbs
            PixelRect(6, 12, 12, 9, SpritePalette.PurpleCore),
            PixelRect(3, 12, 3, 8, SpritePalette.PurpleDeep),
            PixelRect(18, 12, 3, 8, SpritePalette.PurpleDeep),
            PixelRect(7, 21, 4, 9, SpritePalette.PurpleDeep),
            PixelRect(13, 21, 4, 9, SpritePalette.PurpleDeep)
        )
    )

    private val wembuCelebrating = PixelSprite(
        width = 24, height = 32,
        rects = listOf(
            PixelRect(2, 4, 3, 8, SpritePalette.PurpleBright),
            PixelRect(19, 4, 3, 8, SpritePalette.PurpleBright),
            PixelRect(6, 1, 2, 2, SpritePalette.GoldCrown),
            PixelRect(11, 1, 2, 2, SpritePalette.GoldCrown),
            PixelRect(16, 1, 2, 2, SpritePalette.GoldCrown),
            PixelRect(6, 3, 12, 2, SpritePalette.GoldCrown),
            PixelRect(11, 3, 2, 2, SpritePalette.MagentaGem),
            PixelRect(6, 5, 12, 7, SpritePalette.PurpleBright),
            PixelRect(7, 7, 2, 2, SpritePalette.InkBlack),
            PixelRect(15, 7, 2, 2, SpritePalette.InkBlack),
            PixelRect(9, 9, 6, 2, SpritePalette.InkBlack),
            PixelRect(11, 9, 2, 1, SpritePalette.PurpleBright),
            PixelRect(6, 12, 12, 9, SpritePalette.PurpleCore),
            PixelRect(7, 21, 4, 9, SpritePalette.PurpleDeep),
            PixelRect(13, 21, 4, 9, SpritePalette.PurpleDeep)
        )
    )

    private val wembuSlumped = PixelSprite(
        width = 24, height = 32,
        rects = listOf(
            PixelRect(6, 5, 2, 2, SpritePalette.GoldCrown),
            PixelRect(11, 5, 2, 2, SpritePalette.GoldCrown),
            PixelRect(16, 5, 2, 2, SpritePalette.GoldCrown),
            PixelRect(6, 7, 12, 2, SpritePalette.GoldCrown),
            PixelRect(11, 7, 2, 2, SpritePalette.MagentaGem),
            PixelRect(6, 9, 12, 7, SpritePalette.PurpleBright),
            PixelRect(7, 11, 2, 1, SpritePalette.InkBlack),
            PixelRect(15, 11, 2, 1, SpritePalette.InkBlack),
            PixelRect(10, 14, 4, 1, SpritePalette.InkBlack),
            PixelRect(6, 16, 12, 7, SpritePalette.PurpleCore),
            PixelRect(3, 17, 3, 7, SpritePalette.PurpleDeep),
            PixelRect(18, 17, 3, 7, SpritePalette.PurpleDeep),
            PixelRect(7, 23, 4, 7, SpritePalette.PurpleDeep),
            PixelRect(13, 23, 4, 7, SpritePalette.PurpleDeep)
        )
    )

    private val wembuHead = PixelSprite(
        width = 16, height = 16,
        rects = listOf(
            PixelRect(2, 1, 2, 2, SpritePalette.GoldCrown),
            PixelRect(7, 1, 2, 2, SpritePalette.GoldCrown),
            PixelRect(12, 1, 2, 2, SpritePalette.GoldCrown),
            PixelRect(2, 3, 12, 2, SpritePalette.GoldCrown),
            PixelRect(7, 3, 2, 2, SpritePalette.MagentaGem),
            PixelRect(2, 5, 12, 10, SpritePalette.PurpleBright),
            PixelRect(3, 8, 2, 2, SpritePalette.InkBlack),
            PixelRect(11, 8, 2, 2, SpritePalette.InkBlack),
            PixelRect(5, 11, 6, 3, SpritePalette.InkBlack),
            PixelRect(7, 11, 2, 1, SpritePalette.PurpleBright)
        )
    )

    // ==================== PY GLACE (green skin + white arch-brow & eyes) ====================

    private val pyGlaceIdle = PixelSprite(
        width = 24, height = 32,
        rects = listOf(
            PixelRect(6, 2, 12, 9, SpritePalette.GrassBright),
            PixelRect(8, 3, 8, 2, SpritePalette.WhitePure),
            PixelRect(8, 5, 2, 2, SpritePalette.WhitePure),
            PixelRect(14, 5, 2, 2, SpritePalette.WhitePure),
            PixelRect(8, 8, 2, 2, SpritePalette.WhitePure),
            PixelRect(14, 8, 2, 2, SpritePalette.WhitePure),
            PixelRect(6, 11, 12, 10, SpritePalette.GrassBright),
            PixelRect(3, 11, 3, 9, SpritePalette.GrassDark),
            PixelRect(18, 11, 3, 9, SpritePalette.GrassDark),
            PixelRect(7, 21, 4, 9, SpritePalette.GrassDark),
            PixelRect(13, 21, 4, 9, SpritePalette.GrassDark)
        )
    )

    private val pyGlaceCelebrating = PixelSprite(
        width = 24, height = 32,
        rects = listOf(
            PixelRect(2, 4, 3, 8, SpritePalette.GrassDark),
            PixelRect(19, 4, 3, 8, SpritePalette.GrassDark),
            PixelRect(6, 2, 12, 9, SpritePalette.GrassBright),
            PixelRect(8, 3, 8, 2, SpritePalette.WhitePure),
            PixelRect(8, 5, 2, 2, SpritePalette.WhitePure),
            PixelRect(14, 5, 2, 2, SpritePalette.WhitePure),
            PixelRect(8, 8, 2, 2, SpritePalette.XpLime),
            PixelRect(14, 8, 2, 2, SpritePalette.XpLime),
            PixelRect(6, 11, 12, 10, SpritePalette.GrassBright),
            PixelRect(7, 21, 4, 9, SpritePalette.GrassDark),
            PixelRect(13, 21, 4, 9, SpritePalette.GrassDark)
        )
    )

    private val pyGlaceSlumped = PixelSprite(
        width = 24, height = 32,
        rects = listOf(
            PixelRect(6, 6, 12, 9, SpritePalette.GrassBright),
            PixelRect(8, 7, 8, 2, SpritePalette.WhitePure),
            PixelRect(8, 11, 2, 1, SpritePalette.WhitePure),
            PixelRect(14, 11, 2, 1, SpritePalette.WhitePure),
            PixelRect(6, 15, 12, 8, SpritePalette.GrassBright),
            PixelRect(3, 16, 3, 8, SpritePalette.GrassDark),
            PixelRect(18, 16, 3, 8, SpritePalette.GrassDark),
            PixelRect(7, 23, 4, 7, SpritePalette.GrassDark),
            PixelRect(13, 23, 4, 7, SpritePalette.GrassDark)
        )
    )

    private val pyGlaceHead = PixelSprite(
        width = 16, height = 16,
        rects = listOf(
            PixelRect(2, 2, 12, 12, SpritePalette.GrassBright),
            PixelRect(4, 3, 8, 2, SpritePalette.WhitePure),
            PixelRect(4, 5, 2, 2, SpritePalette.WhitePure),
            PixelRect(10, 5, 2, 2, SpritePalette.WhitePure),
            PixelRect(4, 9, 2, 3, SpritePalette.WhitePure),
            PixelRect(10, 9, 2, 3, SpritePalette.WhitePure)
        )
    )

    // ==================== MACE (anthropomorphic iron mace head + breeze rod) ====================

    private val maceIdle = PixelSprite(
        width = 24, height = 32,
        rects = listOf(
            PixelRect(6, 2, 12, 9, SpritePalette.IronDark),
            PixelRect(7, 3, 10, 7, SpritePalette.IronHead),
            PixelRect(8, 3, 4, 3, SpritePalette.IronHighlight),
            PixelRect(9, 6, 2, 2, SpritePalette.InkBlack),
            PixelRect(14, 6, 2, 2, SpritePalette.InkBlack),
            PixelRect(10, 11, 4, 10, SpritePalette.PurpleCore),
            PixelRect(7, 12, 3, 6, SpritePalette.SlateLimb),
            PixelRect(14, 12, 3, 6, SpritePalette.SlateLimb),
            PixelRect(9, 21, 6, 8, SpritePalette.SlateLegs),
            PixelRect(8, 29, 8, 2, SpritePalette.InkBlack)
        )
    )

    private val maceCelebrating = PixelSprite(
        width = 24, height = 32,
        rects = listOf(
            PixelRect(4, 4, 3, 7, SpritePalette.SlateLimb),
            PixelRect(17, 4, 3, 7, SpritePalette.SlateLimb),
            PixelRect(6, 1, 12, 9, SpritePalette.IronDark),
            PixelRect(7, 2, 10, 7, SpritePalette.IronHead),
            PixelRect(8, 2, 4, 3, SpritePalette.IronHighlight),
            PixelRect(9, 5, 2, 2, SpritePalette.XpLime),
            PixelRect(14, 5, 2, 2, SpritePalette.XpLime),
            PixelRect(10, 10, 4, 11, SpritePalette.PurpleCore),
            PixelRect(9, 21, 6, 8, SpritePalette.SlateLegs),
            PixelRect(8, 29, 8, 2, SpritePalette.XpLime)
        )
    )

    private val maceSlumped = PixelSprite(
        width = 24, height = 32,
        rects = listOf(
            PixelRect(6, 6, 12, 9, SpritePalette.IronDark),
            PixelRect(7, 7, 10, 7, SpritePalette.IronHead),
            PixelRect(8, 7, 4, 2, SpritePalette.IronHighlight),
            PixelRect(9, 11, 2, 1, SpritePalette.InkBlack),
            PixelRect(14, 11, 2, 1, SpritePalette.InkBlack),
            PixelRect(10, 15, 4, 8, SpritePalette.PurpleCore),
            PixelRect(7, 16, 3, 6, SpritePalette.SlateLimb),
            PixelRect(14, 16, 3, 6, SpritePalette.SlateLimb),
            PixelRect(9, 23, 6, 6, SpritePalette.SlateLegs),
            PixelRect(8, 29, 8, 2, SpritePalette.StoneDark)
        )
    )

    private val maceHead = PixelSprite(
        width = 16, height = 16,
        rects = listOf(
            PixelRect(2, 2, 12, 12, SpritePalette.IronDark),
            PixelRect(3, 3, 10, 10, SpritePalette.IronHead),
            PixelRect(4, 3, 4, 4, SpritePalette.IronHighlight),
            PixelRect(5, 7, 2, 3, SpritePalette.InkBlack),
            PixelRect(10, 7, 2, 3, SpritePalette.InkBlack)
        )
    )
}
