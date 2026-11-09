package com.mosstis.movierx.core.network

import com.mosstis.movierx.core.common.error.AppError
import com.mosstis.movierx.core.common.error.AppException
import retrofit2.HttpException
import java.io.IOException

/** API 호출에서 난 네트워크 예외를 [AppException]으로 바꿔 던진다. */
suspend fun <T> safeApiCall(block: suspend () -> T): T {
    return try {
        block()
    } catch (exception: HttpException) {
        throw AppException(AppError.Server(exception.code()), exception)
    } catch (exception: IOException) {
        throw AppException(AppError.Network, exception)
    }
}
