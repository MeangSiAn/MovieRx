package com.mosstis.movierx.core.network

import com.mosstis.movierx.core.common.error.AppError
import com.mosstis.movierx.core.common.error.AppException
import retrofit2.HttpException
import java.io.IOException
import java.io.InterruptedIOException

/** API 호출 예외를 AppException으로 바꿔서 던진다. (InterruptedIOException은 IOException보다 먼저 잡아야 함) **/
suspend fun <T> safeApiCall(block: suspend () -> T): T {
    return try {
        block()
    } catch (exception: HttpException) {
        throw AppException(AppError.Server(exception.code()), exception) // 서버 실패 응답 (4xx/5xx)
    } catch (exception: InterruptedIOException) {
        throw AppException(AppError.Timeout, exception) // 응답 시간 초과 (connect/read/call 타임아웃)
    } catch (exception: IOException) {
        throw AppException(AppError.Network, exception) // 인터넷 연결 끊김, 서버 연결 실패
    }
}
