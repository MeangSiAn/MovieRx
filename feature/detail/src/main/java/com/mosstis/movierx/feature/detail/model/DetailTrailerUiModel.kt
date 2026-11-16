package com.mosstis.movierx.feature.detail.model

import androidx.compose.runtime.Immutable
import com.mosstis.movierx.domain.movie.model.MovieTrailer

/** 예고편. 화면은 유튜브 key로 embed 페이지를 직접 만들어 재생한다. */
@Immutable
data class DetailTrailerUiModel(
    val key : String,       // 유튜브 영상 id
    val name : String,      // 예고편 제목 (접근성 설명용)
) {
    /**
     * iframe을 감싼 최소 HTML.
     * embed 주소를 loadUrl로 직접 열면 Referer/origin이 없어 "동영상 플레이어 구성 오류(153)"가 뜬다.
     * 반드시 loadDataWithBaseURL(EMBED_BASE_URL, ...) 로 출처를 붙여 로드해야 한다.
     * playsinline=1 이 없으면 일부 기기에서 전체화면 플레이어로 튀어나간다.
     */
    val embedHtml : String
        get() = """
            <!DOCTYPE html>
            <html><head>
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <style>html,body{margin:0;padding:0;background:transparent;overflow:hidden}
            /* WebView 안에서는 레이아웃 뷰포트 높이가 0으로 잡혀 %·vh가 전부 0이 된다. fixed+inset만 실제 크기를 받는다 */
            iframe{position:fixed;inset:0;width:100%;height:100%;border:0}</style>
            </head><body>
            <iframe src="https://www.youtube.com/embed/$key?playsinline=1&rel=0&origin=$EMBED_BASE_URL"
                    allow="accelerometer; encrypted-media; gyroscope; picture-in-picture"
                    allowfullscreen></iframe>
            </body></html>
        """.trimIndent()

    companion object {
        /**
         * 임베드 요청의 Referer/origin. 앱 자신의 https 출처를 쓴다.
         * youtube.com으로 두면 유튜브를 사칭하는 것으로 보고 "Error 152-4"로 재생을 막는다.
         */
        const val EMBED_BASE_URL = "https://movie.mosstis.com"
    }
}

/** key가 비어 있으면 재생이 불가능하므로 null로 돌려 섹션 자체를 숨긴다. */
fun MovieTrailer.toUiModel() : DetailTrailerUiModel? {
    if (key.isBlank()) return null
    return DetailTrailerUiModel(
        key = key,
        name = name,
    )
}
