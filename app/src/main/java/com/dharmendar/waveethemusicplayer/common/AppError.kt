package com.dharmendar.waveethemusicplayer.common

sealed interface AppError {
    data object PermissionDenied : AppError
    data object Storage : AppError
    data object Cancel : AppError
    data class Unknown(val message: String?) : AppError
}