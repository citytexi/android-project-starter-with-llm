# 디자인 시스템

## 디자인 토큰

`core:designsystem`의 `theme/` 아래에 토큰이 있다. 화면과 컴포넌트는 `StarterTheme.colors`, `.typography`, `.dimension`, `.radius`, `.shadows`, `.motion`으로 읽는다(`MaterialTheme`처럼 `StarterTheme { }` 안에서). 글자 스타일도 `MaterialTheme.typography`가 아니라 `StarterTheme.typography`에서 고른다.

| 패키지 | 내용 |
|---|---|
| `theme.color` | `Palette`(원색 단계, internal), `StarterColors`(`bg`/`fg`/`stroke` 용도 색), `LightColors`/`DarkColors`(용도 → 팔레트 연결) |
| `theme.dimension` | `StarterDimension`(`x1`의 배수인 간격 단계 `xN`, 용도 간격 `spacingX`/`spacingY`), `StarterRadius` |
| `theme.typography` | `StarterTypography`(`t1`~`t14` 크기 × Regular/Medium/Bold), `AppFontFamily` |
| `theme.motion` | `StarterMotion`(`duration` 밀리초, `timingFunction` easing) |
| `theme.shadow` | `StarterShadows`(`s1`~`s3`), `Modifier.tokenShadow(token, shape)` |
| `theme` | `StarterTheme`, `StarterPreviewTheme`(프리뷰 전용, [preview.md](preview.md#프리뷰와-자동-캡처)), `MaterialMapping`(토큰 → Material 3 `ColorScheme`/`Typography`/`Shapes`) |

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

## 디자인 시스템 컴포넌트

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
- 새 public 컴포넌트는 `:app-preview`에 카탈로그 화면도 추가한다([preview.md](preview.md#프리뷰-카탈로그-앱-app-preview), `PreviewCoverageRulesTest`).
- 테스트
  - `PressableTest`: 축소 배율, 비활성·로딩·애니메이션 삭제 중 축소 없음, 비활성 클릭 무시, 취소 뒤 복귀, `interactionSource` 교체, 재사용·재부착 뒤 상태, 가장자리 탭 유지, 배경만 바뀜.
  - `StarterPressableSurfaceTest`: 내용 축소, 토글·단일 선택 역할, 테두리, 눌린 테두리, 포커스 테두리, 로딩 상태 설명, `onClickLabel`.
  - `StarterButtonTest`: 클릭, 비활성, 눌림 색, 48dp 높이.
