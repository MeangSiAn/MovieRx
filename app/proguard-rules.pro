# 앱 전용 R8 keep 규칙.
# 라이브러리(Retrofit, OkHttp, kotlinx.serialization, Hilt, Room, Coil)는 자체 규칙을 포함하므로
# release 테스트에서 문제가 생긴 클래스만 여기에 추가한다.
