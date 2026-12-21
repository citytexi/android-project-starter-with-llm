# AGENTS.md

LLM 도구(Claude Code, Cursor, Codex)와 팀원이 이 프로젝트에서 지킬 규칙이다. 코드를 바꾸기 전에 읽는다.

- 패키지 루트: `com.example.starter`, 클래스 접두사: `Starter`
- 앱 표시 이름: `app/src/main/res/values/strings.xml`의 `app_name`
- 스택: Kotlin, Compose, Hilt, Room, Retrofit, DataStore
- 런처 아이콘은 `app/src/main/res`의 자리표시자다. 배포 전에 교체한다.
- Gradle configuration cache가 켜져 있다(`gradle.properties`). 빌드 스크립트에서 설정 시점에 파일이나 환경변수를 읽으면 캐시 오류가 날 수 있다.

## 1. 모듈 구성 (15개)

| 모듈 | 종류 | 역할 |
|---|---|---|
| `:app` | Android | `MainActivity`, Hilt Application, 앱 전체 nav 조립(`StarterNavHost`) |
| `:app-preview` | Android | 디자인 시스템 카탈로그 앱(debug 전용, 13장). release variant 없음 |
| `:feature:sample` | Android | 예시 화면. Route, Screen, ViewModel, UiState/Intent/SideEffect. 새 feature의 복사 원본 |
| `:domain` | JVM | 모델, `*Repository` 인터페이스, `*UseCase`. Android 의존 금지 |
| `:data` | Android | `*RepositoryImpl`, Hilt 바인딩(`DataModule`) |
| `:core:designsystem` | Android | 테마와 디자인 토큰(11장), 공용 컴포넌트(12장: `StarterButton`, `LoadingContent`) |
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

## 2. 의존 규칙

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
- ViewModel의 `MutableMviContainer` 프로퍼티는 `private`이어야 한다(4장 참고).

데이터는 항상 **Repository → UseCase → ViewModel** 순서로 흐른다. Konsist가 강제한다.

- Repository(`domain`의 인터페이스, `data`의 구현)는 실패하면 예외를 던진다. `Result`를 반환하지 않는다.
- UseCase의 `suspend operator fun invoke`는 반환 타입을 `Result<T>`로 명시하고 `runSuspendCatching { }`(`core:common`)으로 감싼다. Repository를 그대로 부르기만 하는 경우에도 UseCase를 만든다.
- ViewModel은 UseCase만 주입받는다. Repository를 주입하지 않는다. 결과는 `onSuccess`/`onFailure`로 처리한다.
- `runSuspendCatching`은 `CancellationException`을 다시 던진다(stdlib `runCatching`은 취소를 실패로 바꿔 버린다). 블록에 suspend 호출이 없으면 stdlib `runCatching`을 쓴다.

## 3. 네이밍 규칙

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

## 4. 화면 상태: MVI 컨테이너

화면 하나는 `UiState`, `UiIntent`, `UiSideEffect`(`core.ui.mvi`)로 표현한다. BaseViewModel은 없다. ViewModel이 컨테이너를 가지고(조합), 화면에는 읽기 전용 뷰만 연다(`StateFlow`/`MutableStateFlow`와 같은 방식).

```kotlin
// <Name>UiState.kt, <Name>Intent.kt, <Name>SideEffect.kt (파일당 최상위 타입 1개, 3장)
data class <Name>UiState(...) : UiState
sealed interface <Name>Intent : UiIntent { data object Refresh : <Name>Intent }
sealed interface <Name>SideEffect : UiSideEffect { data class ShowError(val error: <Name>Error) : <Name>SideEffect }

// <Name>ViewModel.kt
private val _container = MutableMviContainer<<Name>UiState, <Name>SideEffect>(viewModelScope, <Name>UiState())
val container: MviContainer<<Name>UiState, <Name>SideEffect> = _container
fun onIntent(intent: <Name>Intent) { when (intent) { ... } }

// <Name>Route.kt
val state by viewModel.container.collectAsStateWithLifecycle()
viewModel.container.collectSideEffect { effect -> ... }
<Name>Screen(state = state, onIntent = viewModel::onIntent)
```

- 사용자 동작은 `onIntent(<Name>Intent)` 하나로 받는다. 화면(`*Screen`)은 `state`와 `onIntent`만 받는 stateless composable이다.
- 상태 변경은 `_container.updateState { copy(...) }`로만 한다.
- 한 번만 처리할 일(스낵바, 화면 이동)은 `UiSideEffect`로 보낸다(`_container.postSideEffect(...)`). 화면에 계속 보여야 하는 것은 state에 둔다. `sideEffect`는 Route 한 곳에서만 `collectSideEffect`로 수집한다(채널이라 두 곳에서 받으면 나뉜다).
- 작업은 `_container.launch(key = ...) { }`로 실행한다. 같은 key가 실행 중이면 무시한다(연타 방지). 예상 못 한 예외를 effect로 바꾸려면 `onError`를 넘긴다.
- 데이터 관찰(UseCase의 `Flow`)은 `_container.launchWhileSubscribed(source = { ... }) { updateState }`로 한다. 화면이 보이는 동안(Route가 state를 수집하는 동안)만 수집한다.
- 테스트는 `viewModel.container.state.value`와 `viewModel.container.sideEffect.test { }`(Turbine)로 확인한다(`SampleViewModelTest`). 데이터 관찰은 state 수집자가 있어야 시작하므로 테스트에서도 state를 수집한다.

## 5. 새 feature 추가

1. `feature/sample`을 `feature/<name>`으로 복사한다. `sample`을 `<name>`으로 바꾼다(디렉터리, 패키지 `com.example.starter.feature.<name>`, `namespace`, 클래스 이름).
   - `build.gradle.kts`는 플러그인 `starter.android.feature`(library + compose + hilt)와 `starter.android.screenshot`을 쓰고 `namespace = "com.example.starter.feature.<name>"`로 둔다.
   - 이름을 바꾸면 `domain`에 없는 `Sample*` 타입을 참조하는 파일이 깨진다: `SampleViewModel`, `SampleUiState`, `SampleScreen`, `SampleViewModelTest`, `SampleScreenScreenshotTest`(`domain.model.SampleItem`, `Observe/Refresh/...SampleUseCase`, `FakeSampleRepository` 등). 규칙: `domain.*Sample*` import를 모두 새 feature의 타입으로 다시 쓰거나 지운다. 데이터가 필요 없으면 해당 파일과 의존(`domain`)을 비운다.
2. `settings.gradle.kts`에 `include(":feature:<name>")`을 추가한다. `app/build.gradle.kts`에도 `implementation(project(":feature:<name>"))`을 추가한다.
3. 데이터가 필요하면 아래 순서로 만든다.
   - `domain`: 모델, `<Name>Repository` 인터페이스(실패 시 예외), `<Action><Name>UseCase`(`operator fun invoke`. suspend면 `Result<T>` 반환, `runSuspendCatching`으로 감쌈)
   - `data`: `<Name>RepositoryImpl`, `DataModule`에 `@Binds` 추가
   - `feature`: `@HiltViewModel` ViewModel은 UseCase만 주입받는다. Repository를 직접 주입하지 않는다.
   - 새 데이터 소스(API, DB, 설정)는 아래 "데이터 소스 추가"를 따른다.
   - 오류 표시: `data`는 Retrofit `HttpException`을 `mapHttpErrors { }`로 `HttpStatusException`(`IOException`)으로 바꾼다. ViewModel은 UseCase가 돌려준 `Result`의 실패(`onFailure`) 예외를 `SampleError` 같은 타입으로만 바꾸고(`HttpStatusException`이면 서버, 그 밖의 `IOException`이면 네트워크, 나머지는 알 수 없음. `HttpStatusException`이 `IOException`의 하위 타입이라 먼저 검사한다) 문구는 들고 있지 않는다. 화면 쪽이 문구를 고른다(sample은 `SampleSideEffect.ShowError`를 Route가 스낵바로 보여 준다).
4. nav 등록. **먼저 프로젝트가 쓰는 variant를 확인한다.** `core/navigation/build.gradle.kts`에 `navigation-compose`(`androidx.navigation.compose`)가 있으면 nav2, `navigation3`가 있으면 nav3다.
   - 시작 화면은 nav2는 `StarterNavHost`의 `startDestination = ...`, nav3는 `rememberNavBackStack(...)`에서 정한다.

   **nav2**
   - `core/navigation/.../StarterRoutes.kt`에 `@Serializable data object <Name>NavRoute`를 추가한다.
   - `feature/<name>/.../navigation/<Name>Navigation.kt`에 `fun NavGraphBuilder.<name>Screen() { composable<<Name>NavRoute> { <Name>Route() } }`를 만든다.
   - `app/.../navigation/StarterNavHost.kt`의 `NavHost { }` 블록에서 `<name>Screen()`을 호출한다.

   **nav3**
   - `core/navigation/.../StarterNavKeys.kt`에 `@Serializable data object <Name>Key : NavKey`를 추가한다.
   - `feature/<name>/.../navigation/<Name>Navigation.kt`에 `fun EntryProviderScope<NavKey>.<name>Entry() { entry<<Name>Key> { <Name>Route() } }`를 만든다.
   - `app/.../navigation/StarterNavHost.kt`의 `entryProvider { }` 블록에서 `<name>Entry()`를 호출한다.

5. 사용자에게 보이는 문구는 `feature/<name>/src/main/res/values/strings.xml`에 두고(sample은 한국어) `stringResource`로 쓴다. 스크린샷 테스트가 깨지지 않게 문구와 함께 갱신한다.
6. 테스트를 쓴다(ViewModel 단위 테스트, 화면 스크린샷 테스트는 `SampleViewModelTest`, `SampleScreenScreenshotTest` 참고). UseCase는 mock하지 않는다. `domain/src/testFixtures`의 `FakeSampleRepository`처럼 가짜 Repository를 만들고 실제 UseCase에 넣는다. feature는 `testImplementation(testFixtures(project(":domain")))`로 받는다. 작업 중에는 `./gradlew testStarter`, 마무리는 `./gradlew verifyStarter`로 한다.

### 데이터 소스 추가 (3단계 상세)

`data`의 `RepositoryImpl`이 아래 core 모듈을 조합한다. feature는 이 모듈을 쓰지 못한다.

- `core:network`: `model/`에 `@Serializable` DTO(`SampleItemResponse` 참고), `SampleApi` 같은 Retrofit 인터페이스를 만들고 `NetworkModule`에서 `@Provides`한다. 경로를 정할 때 base URL은 `/`로 끝나므로 `@GET`은 `/` 없이 시작한다.
- `core:database`: `model/`에 entity, `dao/`에 DAO를 만들고 `@Database(entities = [...])`에 entity를 추가한 뒤 `DatabaseModule`에서 DAO를 제공한다.
  - **스키마를 바꾸면 `@Database`의 `version`을 올리고 마이그레이션을 반드시 추가한다.** 버전을 안 올리면 기존 설치에서 크래시한다. 방법(AutoMigration, `AutoMigrationSpec`, 수동 `Migration`)은 `StarterDatabase` KDoc에 있다.
  - 새 스키마 json(`core/database/schemas/`)을 커밋한다. 이미 배포한 버전의 json은 고치지 않는다.
  - `StarterDatabaseMigrationTest`에 이전 버전에서 현재 버전으로 여는 케이스를 추가한다.
- `core:datastore`: 일반 설정은 `SettingsDataSource`(키를 추가), 민감 값은 `SecureStore`(8장)를 쓴다.
- 변환 위치: DTO, entity는 `data`에서 `domain` 모델로 바꾼다. DTO나 entity가 `domain`, `feature`로 새지 않게 한다.

## 6. 검증

변경을 끝내기 전에 반드시 실행한다.

```bash
./gradlew verifyStarter
```

task는 두 개다. 모듈에 없는 task는 건너뛴다.

- `testStarter`: 작업 중 자주 돌리는 빠른 검사. CI의 `test` workflow가 이것을 돌린다.
  - Android: `testDebugUnitTest`, `assembleDebugAndroidTest`(컴파일만)
  - JVM: `test` (`:konsist` 포함, 아키텍처 규칙)
  - `build-logic`: `:convention:test` (`ModuleRulesTest`)
  - 전체: `detekt`, `ktlintCheck`
- `verifyStarter`: 끝내기 전의 완료 게이트. `testStarter` 전부에 더해 Android 모듈의 `assembleDebug`, `assembleRelease`, `recordRoborazziDebug`를 실행한다.

포맷 오류는 `./gradlew ktlintFormat`으로 고친다. 기준 스크린샷은 커밋하지 않는다.

`starter.android.screenshot`을 쓰는 모듈은 모듈 namespace 아래의 모든 `@Preview`(private 포함)를 Roborazzi가 자동으로 캡처한다. 따로 스크린샷 테스트를 쓰지 않아도 된다.

- 프리뷰는 `@StarterPreview`(`core:ui`의 `core.ui.preview`, Light·Dark·2배 글자)를 붙이고 본문을 `StarterPreviewTheme { }`(`core:designsystem`)으로 감싼다. `StarterTheme`과 달리 테마 배경과 기본 글자색을 깔아서, `showBackground`의 흰 바탕 위에 다크 프리뷰가 그려지지 않는다. 같은 파일의 private 도우미 함수가 감싸도 되는데, 이름에 `Preview`가 들어가야 한다(`XxxPreviewContent`).
- `StarterPreviewTheme`은 프리뷰에서만 쓴다. 화면과 컴포넌트는 `StarterTheme`을 쓴다. Konsist `PreviewThemeRulesTest`가 두 규칙을 검사한다(`@Preview`, `@PreviewLightDark` 같은 tooling 프리뷰와 `@StarterPreview` 같은 multipreview 모두).
- Robolectric이 그릴 수 없는 프리뷰(Hilt, ViewModel)나 실행마다 달라지는 프리뷰(시간, 난수)는 `@ScreenshotExcluded`로 뺀다. build-logic은 이 어노테이션을 FQN 문자열로 참조하므로 옮기거나 이름을 바꾸면 Konsist `ScreenshotExclusionRulesTest`가 실패한다.
- `starter.android.screenshot`을 쓰는 모듈은 `core:ui`에 의존해야 한다. 자동 캡처가 `ScreenshotExcluded` 클래스를 test classpath에서 찾기 때문이다(`feature:*`는 `starter.android.feature`가 이미 넣는다).
- 자동 캡처 테스트는 task graph에 Roborazzi 실행 task(`recordRoborazziDebug` 등)가 있을 때만 돈다. `testStarter`에서는 빠지고 `verifyStarter`에서 돈다.

## 7. 금지 사항

- `feature`에서 `data`, `core:network`, `core:database`, `core:datastore`를 의존하거나 import하지 않는다. UI가 저장소 구현에 묶이면 교체와 테스트가 어려워진다.
- `domain`에 Android/androidx 타입을 쓰지 않는다. 순수 JVM이어야 단위 테스트가 빠르다.
- `ModuleRules`나 Konsist 테스트를 약화하거나 삭제하지 않는다. 규칙이 막으면 구조를 고친다.
- `@Suppress`, detekt baseline, ktlint 비활성화로 검사를 우회하지 않는다. 이유 없이 린트가 통과한 것처럼 보이게 된다.
- ViewModel에서 Repository 구현이나 `Context`를 직접 쓰지 않는다. UseCase를 거친다.
- 비밀값(토큰, 키스토어 비밀번호, API 키)을 코드, `gradle.properties`, 커밋에 넣지 않는다. 키스토어 값은 `local.properties` 또는 환경변수로만 준다.
- 토큰 같은 민감 값을 평문 DataStore나 SharedPreferences에 저장하지 않는다. `SecureStore`를 쓴다.
- 기준 스크린샷과 `local.properties`, 키스토어 파일을 커밋하지 않는다.
- `verifyStarter`를 건너뛰고 완료를 선언하지 않는다. 일부 모듈만 돌려서는 모듈 간 규칙 위반을 놓친다.

## 8. SecureStore

`core:datastore`의 `SecureStore`는 값을 AndroidKeyStore 키로 암호화해 저장하는 key-value 저장소다.

```kotlin
interface SecureStore {
    suspend fun get(key: String): String?   // 없거나 지금 읽을 수 없으면 null. 예외를 던지지 않음
    suspend fun put(key: String, value: String)   // 쓰기/암호화 실패 시 예외
    suspend fun remove(key: String)
}
```

- `DataStoreModule`이 Hilt `SingletonComponent`에 바인딩한다. 생성자 주입으로 받는다.
- `feature`는 `core:datastore`를 쓸 수 없다. `data`의 `RepositoryImpl`에서 주입받고, `domain`의 Repository 인터페이스로 감싸 노출한다.
- 키가 사라졌거나(재설치, 백업 복원) 값이 손상되면 값을 지우고 `null`을 돌려준다. 호출부는 `null`을 "로그인 필요" 같은 재입력 상태로 처리한다.
- Keystore가 잠깐 실패하거나(`KeyStoreException`, `ProviderException`) 파일을 읽지 못하면 값은 지우지 않고 `null`을 돌려준다. 다음 호출에서 다시 읽힐 수 있다.
- `put`은 파일 쓰기(`IOException`)나 암호화(`GeneralSecurityException`, `ProviderException`)가 실패하면 예외를 던진다. `data`의 RepositoryImpl은 이 예외를 그대로 두고, 그 Repository를 부르는 UseCase가 `runSuspendCatching`으로 감싼다.
- DataStore 주입은 `@SecurePreferences`/`@SettingsPreferences` qualifier로 구분한다.
- 모든 호출은 `suspend`다. 메인 스레드 블로킹을 하지 않는다.

## 9. release 서명

`release`는 아래 4개 값이 모두 있으면 해당 키스토어로 서명한다. 하나도 없으면 debug 키로 서명하고, `assembleRelease`/`bundleRelease`를 실행할 때 경고를 출력한다(그 빌드는 업로드하지 않는다). 일부만 있으면 빠진 키 이름을 알려 주며 빌드가 실패한다. 값은 루트 `local.properties`와 환경변수에서 읽고, 둘 다 있으면 `local.properties`가 우선한다.

| 이름 | 의미 |
|---|---|
| `STARTER_KEYSTORE_PATH` | 키스토어 파일 경로(프로젝트 루트 기준) |
| `STARTER_KEYSTORE_PASSWORD` | 키스토어 비밀번호 |
| `STARTER_KEY_ALIAS` | 키 alias |
| `STARTER_KEY_PASSWORD` | 키 비밀번호 |

## 10. sample API 경로와 base URL 바꾸기

샘플 데이터는 `sample/items` 경로에서 가져온다.

- base URL: 루트 `gradle.properties`의 `starter.baseUrl`. `core:network`가 `BuildConfig.BASE_URL`로 읽는다. 값은 `/`로 끝나야 한다. 처음에는 PRD에서 넣은 값이 들어 있다. 실제 서버 주소가 아니면 바꾼다.
- 경로: `core/network/.../SampleApi.kt`의 `@GET("sample/items")`.
- 응답 모양이 바뀌면 DTO, Room entity, `SampleRepositoryImpl`의 매핑, `SampleItem`을 순서대로 맞추고 관련 테스트를 고친다.

## 11. 디자인 토큰

`core:designsystem`의 `theme/` 아래에 토큰이 있다. 화면과 컴포넌트는 `StarterTheme.colors`, `.typography`, `.dimension`, `.radius`, `.shadows`, `.motion`으로 읽는다(`MaterialTheme`처럼 `StarterTheme { }` 안에서). 글자 스타일도 `MaterialTheme.typography`가 아니라 `StarterTheme.typography`에서 고른다.

| 패키지 | 내용 |
|---|---|
| `theme.color` | `Palette`(원색 단계, internal), `StarterColors`(`bg`/`fg`/`stroke` 용도 색), `LightColors`/`DarkColors`(용도 → 팔레트 연결) |
| `theme.dimension` | `StarterDimension`(`x1`의 배수인 간격 단계 `xN`, 용도 간격 `spacingX`/`spacingY`), `StarterRadius` |
| `theme.typography` | `StarterTypography`(`t1`~`t14` 크기 × Regular/Medium/Bold), `AppFontFamily` |
| `theme.motion` | `StarterMotion`(`duration` 밀리초, `timingFunction` easing) |
| `theme.shadow` | `StarterShadows`(`s1`~`s3`), `Modifier.tokenShadow(token, shape)` |
| `theme` | `StarterTheme`, `StarterPreviewTheme`(프리뷰 전용, 6장), `MaterialMapping`(토큰 → Material 3 `ColorScheme`/`Typography`/`Shapes`) |

- 값은 중립 기본값이다. 앱 브랜드에 맞게 바꾼다.
  - 색: `Palette`의 값, `LightColors`/`DarkColors`의 연결, `theme/MaterialOnlyColors.kt`의 `LightMaterialOnlyColors`/`DarkMaterialOnlyColors`(용도 토큰에 없는 Material 칸: `onPrimary`, `inversePrimary`, surface container 5단계).
  - 그 밖의 값: 각 `Default*`(`DefaultDimension`, `DefaultRadius`, `DefaultTypography`, `DefaultMotion`)와 `LightShadows`/`DarkShadows`.
  - 앱 리소스: 런처 아이콘 배경과 스플래시 색(`app/src/main/res/values*/colors.xml`)은 Compose 밖이라 토큰을 읽지 못한다. 주석에 적힌 토큰 값과 같게 맞춘다.
- 화면 코드에 색이나 dp 값을 직접 쓰지 않고 토큰을 읽는다. Konsist `DesignTokenRulesTest`가 `feature`와 `app`에서 다음을 막는다(주석과 문자열은 보지 않는다). dp 값은 아직 검사하지 않는다.
  - `androidx.compose.material3.MaterialTheme` import(별칭 import 포함)
  - import 없이 쓰는 `androidx.compose.material3.MaterialTheme`
  - `Color(0x…)`, `Color(red = …)` 같은 색 직접 생성
- 브랜드 폰트는 `res/font`에 넣고 `AppFontFamily`를 바꾼다.
- `MaterialMapping`은 `ColorScheme`의 모든 칸과 글자 15칸, `Shapes`를 채운다. Material 기본값(보라)이 섞이지 않게 하기 위해서다. `primary`는 글자·아이콘 색으로도 쓰이므로 `fg.brand`에 연결하고, `*Fixed` 칸은 라이트 토큰으로 고정한다.
- 테스트
  - `ColorContrastTest`: solid 배경 위 글자 대비 4.5:1 이상(평상시·눌림, Light·Dark).
  - `FoundationScaleTest`: 값이 아니라 관계를 본다. 간격 단계는 `x1`의 배수, 모든 단계는 엄격히 오름차순, 용도 간격은 간격 단계 중 하나, 다크 그림자가 라이트보다 진하다.
  - `MaterialMappingTest`: Material 칸마다 연결된 토큰, surface container 순서, `primary` 대비, Light·Dark에서 같은 `*Fixed` 값.
  - `StarterThemeTest`: 테마가 Light/Dark에 맞는 토큰을 주는지, 테마 밖 기본값이 라이트인지.
  - 값을 바꾸다 대비·관계 테스트가 실패하면 테스트를 고치지 말고 값을 고친다. 연결 자체를 바꿀 때(`MaterialMapping`의 칸을 다른 토큰에 연결)만 `MaterialMappingTest`의 기대값을 함께 바꾼다.

## 12. 디자인 시스템 컴포넌트

공용 컴포넌트는 `core:designsystem`의 `component.<종류>` 패키지에 둔다(`component.button`의 `StarterButton`, `component.loading`의 `LoadingContent`). `component` 패키지 바로 아래에는 두지 않는다.

- 누르는 컴포넌트는 `component.pressable`의 `StarterPressableSurface`(internal) 위에 만든다. 이 표면이 맡는 것은 다음과 같다.
  - 클릭, 또는 `selected`를 주면 토글(`PressableSelectionMode.TOGGLE`)이나 단일 선택(`SINGLE`). 버튼 표면은 `onClickLabel`로 TalkBack이 읽을 동작 이름을 받는다.
  - 눌림 표시: ripple 없이 배경이 `pressedColor`로 바뀌고 표면이 줄어든다. 기준 길이(높이, 너비÷4, 24dp 중 가장 큰 값)가 2dp 짧아지는 비율이다. 표면 전체를 줄일지 내용만 줄일지는 `PressScaleScope`로 정한다.
  - 키보드·D-pad 포커스 테두리(`stroke.focusRing`). ripple을 끄면 기본 포커스 표시도 사라지기 때문이다.
  - 테두리, 눌린 동안만 보이는 테두리, 그림자, 로딩 의미 정보.
  - 비활성·로딩 중이거나 시스템의 "애니메이션 삭제"가 켜져 있으면 줄지 않는다(`ReduceMotion`).
- Konsist `ComponentRulesTest`가 검사하는 규칙은 다음 넷이다.
  - 컴포넌트는 `component.<종류>`에 둔다.
  - `component.pressable`에는 public 선언을 두지 않는다. 컴포넌트를 이 패키지에 넣어 아래 규칙을 피하지 못하게 하기 위해서다.
  - 탭 처리(`clickable`, `combinedClickable`, `toggleable`, `triStateToggleable`, `selectable`, `indication`, `ripple`, `pointerInput`, `detectTapGestures`, semantics `onClick`)는 `core.designsystem` 안에서 `component.pressable`만 쓴다. 주석과 문자열은 검사하지 않는다.
  - Material 3에서는 `Icon`, `Text`, `CircularProgressIndicator`, `LinearProgressIndicator`, `ProgressIndicatorDefaults`, `HorizontalDivider`, `VerticalDivider`, `LocalContentColor`만 import한다. `Button`, `Surface(onClick)`, `IconButton`, `FilterChip` 같은 부품은 자체 ripple과 눌림 처리를 가져온다.
- 새 public 컴포넌트는 `:app-preview`에 카탈로그 화면도 추가한다(13장, `PreviewCoverageRulesTest`).
- 테스트
  - `PressableTest`: 축소 배율, 비활성·로딩·애니메이션 삭제 중 축소 없음, 비활성 클릭 무시, 취소 뒤 복귀, `interactionSource` 교체, 재사용·재부착 뒤 상태, 가장자리 탭 유지, 배경만 바뀜.
  - `StarterPressableSurfaceTest`: 내용 축소, 토글·단일 선택 역할, 테두리, 눌린 테두리, 포커스 테두리, 로딩 상태 설명, `onClickLabel`.
  - `StarterButtonTest`: 클릭, 비활성, 눌림 색, 48dp 높이.

## 13. 프리뷰 카탈로그 앱 (`:app-preview`)

디자인 시스템을 기기에서 보는 debug 전용 앱이다. `./gradlew :app-preview:installDebug`로 설치한다. release variant는 꺼져 있어 출시되지 않는다.

- 화면 아래 컨트롤 바에서 테마(라이트·다크·시스템)와 글자 크기(1×·1.3×·2×)를 고른다. 모든 화면에 함께 적용된다.
- 화면을 추가할 때는 `catalog/PreviewCatalog.kt`의 `previewCatalog`에 `PreviewCatalogItem(분류, 제목) { onBack -> PreviewScaffold(제목, onBack) { 내용 } }` 항목을 넣는다. `scaffold/PreviewScaffold`가 뒤로 버튼, 제목, 세로 스크롤을 그린다. 제목으로 화면을 찾으므로 제목은 겹치면 안 된다(`PreviewCatalogTest`).
- Foundation 분류에는 Color(bg·fg·stroke 색 토큰), Typography(글자 스타일), Shape(간격·모서리·그림자), Material(Material 3 기본 컴포넌트가 앱 토큰으로 그려지는지) 화면이 있다(`foundation/`). 토큰을 추가하거나 지우면 이 화면의 목록도 고친다.
- Component 분류에는 디자인 시스템의 public 컴포넌트마다 화면이 하나씩 있다(`component/`: `StarterButton`, `LoadingContent`). 화면 함수 이름은 `<컴포넌트>PreviewContent`(public, 배경 없음, `@StarterPreview` 프리뷰 포함)이고, 카탈로그 제목은 컴포넌트 이름 그대로다.
- Konsist `PreviewCoverageRulesTest`가 Component 화면을 검사한다. 제목으로 검사하므로 nav2·nav3에서 같다.
  - 대상: `core.designsystem.component.*`의 public 최상위 `@Composable` 중 이름이 대문자로 시작하고 값을 돌려주지 않는 것. `rememberXxxState()` 같은 값 반환 함수, 프리뷰, `component.pressable`(internal), `theme`의 `StarterTheme`·`StarterPreviewTheme`은 대상이 아니다.
  - 대상마다 `preview.component`(하위 패키지 포함)에 public `<Name>PreviewContent`가 있어야 한다.
  - `preview` 패키지 안에 `PreviewCatalogItem(PreviewCategory.COMPONENT, "<Name>")` 항목(이름 붙인 인자도 됨)이 있고, 그 항목의 내용이 `<Name>PreviewContent()`를 불러야 한다. 다른 항목에서 부르면 실패한다. 주석 안의 항목은 세지 않는다.
  - 컴포넌트를 추가하면 화면 함수와 카탈로그 항목을 함께 추가한다.
- `FoundationCatalogScreenshotTest`: foundation 화면을 라이트·다크로 전체 길이 캡처한다(Typography는 2× 글자 크기도). 기준 이미지는 커밋하지 않고 ui-diff workflow가 PR에서 비교한다.
- 화면 전환은 `navigation/PreviewNavHost.kt` 하나에만 있고 nav 변형마다 다르다(nav2 `NavHost`, nav3 `NavDisplay`). 화면을 추가해도 이 파일은 고치지 않는다.
- `PreviewAppTest`: 카탈로그의 모든 화면이 열리고 뒤로 버튼으로 홈에 돌아오는지, 테마와 글자 크기가 홈과 열린 화면에 적용되는지, 화면 열기와 돌아가기, 뒤로 연타 시 앱이 닫히지 않는지, 홈에서 뒤로 가면 앱이 닫히는지, 상태를 저장·복원(프로세스 재생성)해도 열린 화면이 유지되는지(카탈로그에서 빠진 화면이면 빈 화면에서 뒤로 홈에 돌아오는지) 확인한다. 두 nav 변형에서 같은 테스트가 돈다.
