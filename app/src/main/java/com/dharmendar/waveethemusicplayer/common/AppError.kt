package com.dharmendar.waveethemusicplayer.common

sealed interface AppError {
    data class AlreadyExists(val name: String = "") : AppError
    data object PermissionDenied : AppError
    data object Storage : AppError
    data object Cancel : AppError

    data object Null : AppError
    data object Unknown : AppError
}