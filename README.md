# Mobile Memo Exam

모바일 프로그래밍 기말 9번 요구사항에 맞춘 Kotlin Android 메모 앱입니다. 사용자는 제목과 내용을 입력하고, 필요하면 갤러리/문서 선택기에서 이미지를 골라 메모와 함께 저장한 뒤 목록에서 다시 확인할 수 있습니다.

## 주요 코드 흐름

1. `MainActivity`의 Compose 화면에서 제목, 내용, 이미지 선택 이벤트를 받습니다.
2. `MemoViewModel`이 입력 중인 초안 상태를 `SavedStateHandle`에 보관해 화면 회전 시에도 유지합니다.
3. 저장 버튼을 누르면 `InputSanitizer`가 제어 문자와 과도한 길이를 정리합니다.
4. `MemoRepository`가 `Dispatchers.IO`에서 `SQLiteOpenHelper` 기반 DB에 메모를 저장하고 목록을 다시 읽습니다.
5. 저장된 `content://` 이미지 URI는 `ImageLoader`가 축소 디코딩하고 `LruCache`에 보관해 큰 이미지로 인한 OOM 위험을 낮춥니다.

## 기술적 트레이드오프

- UI 방식은 Jetpack Compose를 선택했습니다. XML ViewBinding이나 RecyclerView보다 상태 기반 UI를 짧게 구성할 수 있고, `LazyColumn`으로 목록을 선언적으로 관리할 수 있기 때문입니다.
- DB는 Room 대신 `SQLiteOpenHelper`를 사용했습니다. 시험 범위 안에서 데이터 계층을 명확히 분리하면서도 외부 코드 생성 의존성을 줄이기 위한 선택입니다.
- 이미지 선택은 파일 경로가 아니라 `content://` URI를 저장합니다. Scoped Storage 정책에 맞고 앱이 직접 외부 저장소 경로를 다루지 않습니다.
- 이미지 로딩 라이브러리는 추가하지 않고 `ImageDecoder`, `BitmapFactory`, `LruCache`를 사용했습니다. 과제에서 요구한 리사이징/캐싱 의도를 코드로 직접 드러내기 위한 선택입니다.

## 요구사항 대응

- Kotlin 구현: 전체 앱 코드가 Kotlin으로 작성되었습니다.
- 상태 및 생명주기: `ViewModel`, `SavedStateHandle`, `viewModelScope`를 사용합니다.
- 권한/예외: 이미지 권한 거부 시 앱이 종료되지 않고 Snackbar 메시지를 표시합니다.
- 보안/무결성: 입력 문자열을 정규화하고 길이를 제한하며, 이미지 참조는 `content://` URI를 사용합니다.
- 코드 품질: UI, 상태, 저장소, DB, 유틸 로직을 별도 파일로 분리했습니다.
