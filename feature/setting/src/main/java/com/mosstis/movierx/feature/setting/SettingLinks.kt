package com.mosstis.movierx.feature.setting

/** 설정 화면에서 여는 외부 웹 페이지 주소. (공개 페이지라 앱에 상수로 둬도 된다) */
internal object SettingLinks {
    const val TERMS = "https://movie.mosstis.com/terms"     // 이용약관
    const val PRIVACY = "https://movie.mosstis.com/privacy" // 개인정보 처리방침
    const val CONTACT_MAIL = "mailto:admin@mosstis.com"      // 문의하기 (메일 앱 작성 화면이 수신자 채워진 상태로 열림)
}
