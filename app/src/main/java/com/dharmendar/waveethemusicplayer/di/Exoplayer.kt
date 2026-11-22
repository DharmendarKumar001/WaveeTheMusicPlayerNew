package com.dharmendar.waveethemusicplayer.di

import android.content.Context
import android.os.SystemClock
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.exoplayer.ExoPlayer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

//
//@Module
//@InstallIn(SingletonComponent::class)
// object Exoplayer {
//    @Provides
//    @Singleton
//    fun provideAudioAttributes() = AudioAttributes.Builder()
//        .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
//        .setUsage(C.USAGE_MEDIA)
//        .build()
//
//    @Provides
//    @Singleton
//    fun providePlayer(@ApplicationContext ctx: Context, attrs: AudioAttributes): ExoPlayer =
//        ExoPlayer.Builder(ctx)
//            .setAudioAttributes(attrs, /* handleAudioFocus = */ true) // pauses on calls/other apps
//            .setHandleAudioBecomingNoisy(true)                        // pauses when headphones unplug
//            .build()
//}