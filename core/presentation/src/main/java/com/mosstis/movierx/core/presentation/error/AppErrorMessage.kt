package com.mosstis.movierx.core.presentation.error

import androidx.annotation.StringRes
import com.mosstis.movierx.core.common.error.AppError
import com.mosstis.movierx.core.presentation.R

/** 화면에 보여줄 공통 에러 문구. 화면마다 문구를 따로 정하지 않고 이걸 쓴다. */
@StringRes
fun AppError.messageRes(): Int = when (this) {
    AppError.Network -> R.string.error_network
    AppError.Timeout -> R.string.error_timeout
    is AppError.Server -> R.string.error_server
    AppError.Unknown -> R.string.error_unknown
}
