# 모듈 구성, 의존 규칙, 네이밍

## 모듈 구성 (15개)

| 모듈 | 종류 | 역할 |
|---|---|---|
| `:app` | Android | `MainActivity`, Hilt Application, 앱 전체 nav 조립(`StarterNavHost`) |
| `:app-preview` | Android | 디자인 시스템 카탈로그 앱(debug 전용, [preview.md](preview.md)). release variant 없음 |
| `:feature:sample` | Android | 예시 화면. Route, Screen, ViewModel, UiState/Intent/SideEffect. 새 feature의 복사 원본 |
| `:domain` | JVM | 모델, `*Repository` 인터페이스, `*UseCase`. Android 의존 금지 |
| `:data` | Android | `*RepositoryImpl`, Hilt 바인딩(`DataModule`) |
| `:core:designsystem` | Android | 테마와 디자인 토큰, 공용 컴포넌트(`StarterButton`, `LoadingContent`). [design-system.md](design-system.md) |
| `:core:ui` | Android | feature와 디자인 시스템이 함께 쓰는 UI 유틸, MVI 컨테이너(`core.ui.mvi`). Material 3와 디자인 시스템에 의존하지 않음 |
| `:core:navigation` | Android | route/key 정의. nav 라이브러리를 `api`로 노출 |
| `:core:network` | Android | Retrofit, OkHttp, `SampleApi`, `BuildConfig.BASE_URL` |
| `:core:database` | Android | Room. 스키마를 바꿀 때는 `StarterDatabase` KDoc(버전, AutoMigration)과 `StarterDatabaseMigrationTest`를 따른다 |
| `:core:datastore` | Android | DataStore 설정, `SecureStore` |
| `:core:common` | JVM | 공용 타입과 함수(`runSuspendCatching`, `HttpStatusException` 등), dispatcher qualifier와 Hilt 바인딩(`DispatcherModule`, JVM용 `hilt-core`) |
| `:core:testing:jvm` | JVM | JVM 테스트 도구 |
| `:core:testing:android` | Android | 계측/Robolectric 테스트 도구 |
| `:konsist` | JVM | 아키텍처 규칙 테스트(소스 경로만 읽음) |

JVM 모듈은 `domain`, `core:common`, `core:testing:jvm`, `konsist`이고 나머지는 Android다.

## 의존 규칙

Gradle `build-logic`의 `ModuleRules`가 모든 모듈의 프로젝트 의존을 검사하고 어기면 빌드가 실패한다. `implementation`/`api`뿐 아니라 직접 만든 구성과 `extendsFrom`으로 이어진 구성, `afterEvaluate`에서 추가한 의존도 검사한다. test 구성(`test`, `androidTest`, `testFixtures` 등 이름에 `test`/`Test` 단어가 있는 구성)은 검사하지 않는다. 대신 test 구성이 아닌 곳에서 `testFixtures(project(...))`를 요청하면(`implementation(testFixtures(project(":domain")))` 등) 모듈 표와 관계없이 실패한다.

| 모듈 | 의존해도 되는 모듈 |
|---|---|
| `feature:*` | `domain`, `core:designsystem`, `core:ui`, `core:navigation`, `core:common` |
| `domain` | `core:common` |
| `data` | `domain`, `core:network`, `core:database`, `core:datastore`, `core:common` |
| `core:designsystem`, `core:ui`, `core:navigation` | 이 셋과 `core:common`만(UI core는 `network`, `database`, `datastore`에 의존하지 못함). 단 `core:ui`는 `core:designsystem`에 의존하지 못함 |
| 그 밖의 `core:*` | 다른 `core:*`만. `core:testing:*`은 test/androidTest 구성에서만 쓰고, 자신은 아무 `core:*`에나 의존할 수 있음 |
| `app` | 전부 |
| `app-preview` | `core:designsystem`, `core:ui`, `core:navigation`, `core:common` |
| `konsist` | 없음 |

`feature:*` → `core:common`은 설계 문서의 목록에는 없지만 허용한다. `domain`이 `core:common`을 `api`로 노출하고, ViewModel이 dispatcher qualifier를 주입받을 수 있어야 하기 때문이다.

Konsist(`konsist/src/test`)가 import도 검사한다.

- `feature`는 `com.example.starter.data`, `core.network`, `core.database`, `core.datastore` 패키지를 import하지 않는다(와일드카드 포함).
- `domain`은 `android`, `androidx`를 import하지 않는다.
- `core:ui`는 `com.example.starter.core.designsystem`과 `androidx.compose.material3`를 import하지 않는다. 디자인 시스템이 `core:ui` 위에 있다.
- ViewModel의 `MutableMviContainer` 프로퍼티는 `private`이어야 한다([state-management.md](state-management.md) 참고).

데이터가 흐르는 순서(Repository → UseCase → ViewModel)도 Konsist가 강제한다. [data-layer.md](data-layer.md#데이터-흐름)에 있다.

## 네이밍 규칙

Konsist가 강제하는 규칙이다. 어기면 `testStarter`가 실패한다.

| 대상 | 위치 |
|---|---|
| `*ViewModel` | `feature` 또는 `app`(`MainViewModel`) |
| `*Repository` 인터페이스 | `domain` |
| `*RepositoryImpl` | `data`. `domain`의 Repository를 구현해야 함 |
| `*UseCase` | `domain`. `operator fun invoke`를 가져야 함 |

production 파일 하나에는 최상위 class, interface, object를 하나만 둔다(`FileStructureRulesTest`). 중첩 타입과 최상위 함수·프로퍼티는 세지 않는다. 파일 이름은 그 타입 이름으로 짓는다(`SampleError.kt`).

지역 함수를 두지 않는다(`LocalFunctionRulesTest`). 함수 본문, 람다(Compose `Layout { }`, Gradle `subprojects { }` 블록 포함), `init`, 접근자 안에 이름 있는 `fun`을 선언하지 않고, 필요한 값을 파라미터로 받는 `private` 최상위 함수나 멤버 함수로 뺀다. 클래스 본문(지역 클래스, `object :` 식 포함)의 멤버, 익명 함수 `fun(x: Int) { }`, `.kts`의 최상위 함수는 괜찮다. 검사 범위는 production·테스트 소스와 `build-logic`의 모든 `.kt`, `.kts`다.

관례(검사하지 않음): nav 파일 이름은 `StarterRoutes`/`StarterNavKeys`처럼 접두사를 쓰고, feature의 화면 composable은 `*Route`, `*Screen`으로 짓는다.
