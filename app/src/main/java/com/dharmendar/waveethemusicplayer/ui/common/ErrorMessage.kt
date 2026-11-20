package com.dharmendar.waveethemusicplayer.ui.common

import android.content.Context
import com.dharmendar.waveethemusicplayer.R
import com.dharmendar.waveethemusicplayer.common.AppError

fun AppError.toMessage(context: Context): String = when(this){
    AppError.Cancel -> context.getString(R.string.error_cancel)
    AppError.PermissionDenied -> context.getString(R.string.error_permission_denied)
    AppError.Storage -> context.getString(R.string.error_storage)
    is AppError.Unknown -> context.getString(R.string.error_unknown)
    is AppError.AlreadyExists -> this.name
    AppError.Null -> "Null"
}