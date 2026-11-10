package com.mosstis.movierx.core.common.error

/** 화면에 전달하는 공통 에러 분류. */
sealed interface AppError {
    /** 인터넷 연결 끊김, DNS 실패 등 서버에 닿지 못한 경우 */
    data object Network : AppError

    /** 서버에 요청은 했지만 제한 시간 안에 응답이 오지 않은 경우 */
    data object Timeout : AppError

    /** 서버가 실패 응답(HTTP 4xx/5xx)을 준 경우 */
    data class Server(val code: Int) : AppError

    /** 그 밖의 예외 (응답 파싱 실패, 로컬 저장소 오류 등) */
    data object Unknown : AppError
}

/** data 레이어에서 원인 예외를 [AppError]로 분류해 던질 때 사용한다. */
class AppException(
    val error: AppError,
    cause: Throwable? = null,
) : Exception(cause)
