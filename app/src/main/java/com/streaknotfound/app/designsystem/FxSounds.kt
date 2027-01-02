package com.streaknotfound.app.designsystem

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import com.streaknotfound.app.R

enum class FxSound(val resource: Int) {
    ORB(R.raw.fx_orb),
    LEVEL_UP(R.raw.fx_level_up),
    POP(R.raw.fx_pop),
    HISS(R.raw.fx_hiss),
    EXPLODE(R.raw.fx_explode)
}

class FxSounds(context: Context) {
    private val pool = SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()
    private val ids = FxSound.entries.associateWith { pool.load(context, it.resource, 1) }

    fun play(sound: FxSound): Int = pool.play(ids.getValue(sound), 0.6f, 0.6f, 1, 0, 1f)

    fun stop(playing: Int) = pool.stop(playing)

    fun release() = pool.release()
}

val LocalFxSounds = staticCompositionLocalOf<FxSounds?> { null }

@Composable
fun rememberFxSounds(): FxSounds {
    val context = LocalContext.current.applicationContext
    val sounds = remember { FxSounds(context) }
    DisposableEffect(sounds) { onDispose { sounds.release() } }
    return sounds
}
