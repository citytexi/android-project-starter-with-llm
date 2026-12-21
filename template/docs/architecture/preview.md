# 프리뷰와 카탈로그 앱

## 프리뷰와 자동 캡처

`starter.android.screenshot`을 쓰는 모듈은 모듈 namespace 아래의 모든 `@Preview`(private 포함)를 Roborazzi가 자동으로 캡처한다. 따로 스크린샷 테스트를 쓰지 않아도 된다.

- 프리뷰는 `@StarterPreview`(`core:ui`의 `core.ui.preview`, Light·Dark·2배 글자)를 붙이고 본문을 `StarterPreviewTheme { }`(`core:designsystem`)으로 감싼다. `StarterTheme`과 달리 테마 배경과 기본 글자색을 깔아서, `showBackground`의 흰 바탕 위에 다크 프리뷰가 그려지지 않는다. 같은 파일의 private 도우미 함수가 감싸도 되는데, 이름에 `Preview`가 들어가야 한다(`XxxPreviewContent`).
- `StarterPreviewTheme`은 프리뷰에서만 쓴다. 화면과 컴포넌트는 `StarterTheme`을 쓴다. Konsist `PreviewThemeRulesTest`가 두 규칙을 검사한다(`@Preview`, `@PreviewLightDark` 같은 tooling 프리뷰와 `@StarterPreview` 같은 multipreview 모두).
- Robolectric이 그릴 수 없는 프리뷰(Hilt, ViewModel)나 실행마다 달라지는 프리뷰(시간, 난수)는 `@ScreenshotExcluded`로 뺀다. build-logic은 이 어노테이션을 FQN 문자열로 참조하므로 옮기거나 이름을 바꾸면 Konsist `ScreenshotExclusionRulesTest`가 실패한다.
- `starter.android.screenshot`을 쓰는 모듈은 `core:ui`에 의존해야 한다. 자동 캡처가 `ScreenshotExcluded` 클래스를 test classpath에서 찾기 때문이다(`feature:*`는 `starter.android.feature`가 이미 넣는다).
- 자동 캡처 테스트는 task graph에 Roborazzi 실행 task(`recordRoborazziDebug` 등)가 있을 때만 돈다. `testStarter`에서는 빠지고 `verifyStarter`에서 돈다.

## 프리뷰 카탈로그 앱 (`:app-preview`)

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
