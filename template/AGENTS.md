# AGENTS.md

LLM 도구(Claude Code, Cursor, Codex)와 팀원이 이 프로젝트에서 지킬 규칙이다. 코드를 바꾸기 전에 읽는다.

- 앱: (한 줄 설명을 적는다)
- 패키지 루트: `com.example.starter`, 클래스 접두사: `Starter`
- 앱 표시 이름: `app/src/main/res/values/strings.xml`의 `app_name`
- 스택: Kotlin, Compose, Hilt, Room, Retrofit, DataStore

## 작업별로 먼저 읽을 문서

이 문서에는 모든 작업에 걸리는 것만 둔다. 세부 규칙은 아래 문서에 있다. 작업을 시작하기 전에 해당하는 문서를 읽는다.

| 작업 | 먼저 읽을 문서 |
|---|---|
| 모듈 추가, 의존 변경, Kotlin 파일 작성(이름, 파일당 타입 하나, 지역 함수 금지) | [`docs/architecture/module-structure.md`](docs/architecture/module-structure.md) |
| 화면 상태(ViewModel, Route, Screen) | [`docs/architecture/state-management.md`](docs/architecture/state-management.md) |
| 새 feature 추가, 화면 이동(nav2·nav3) 등록 | [`docs/architecture/adding-feature.md`](docs/architecture/adding-feature.md), [`docs/architecture/state-management.md`](docs/architecture/state-management.md) |
| Repository, UseCase, 오류 처리, API·Room·DataStore, `SecureStore`, base URL | [`docs/architecture/data-layer.md`](docs/architecture/data-layer.md) |
| 디자인 토큰, 공용 컴포넌트 | [`docs/architecture/design-system.md`](docs/architecture/design-system.md), [`docs/architecture/preview.md`](docs/architecture/preview.md) |
| `@Preview`, 스크린샷, 카탈로그 앱(`:app-preview`) | [`docs/architecture/preview.md`](docs/architecture/preview.md) |
| 빌드 스크립트, 검증 task, release 서명, 배포 준비 | [`docs/architecture/build-and-release.md`](docs/architecture/build-and-release.md) |
| Kotlin 주석·KDoc 작성, 구현·리뷰를 서브에이전트에 맡기기 | [`docs/code-conventions.md`](docs/code-conventions.md) |
| `docs/` 문서 추가·수정, 기능 상태·미해결 질문 확인 | [`docs/index.md`](docs/index.md) |

## 언어

- 문서, 이슈, PR 본문: 한국어
- 코드(식별자, 파일 이름, 주석, KDoc), PR 제목: 영어. 화면에 보이는 문구는 해당하지 않는다.
- 커밋 메시지: `type: 한국어 설명` (예: `docs: 로그인 흐름 문서 추가`)

## 문서

- `docs/`에는 코드로 재현할 수 없는 것만 쓴다: 결정과 그 이유, 함정, 미해결 질문. 코드에서 바로 읽히는 사실은 쓰지 않는다.
- 어느 문서에 쓸지는 [`docs/index.md`](docs/index.md)에서 찾는다.

## 검증

변경을 끝내기 전에 반드시 실행한다.

```bash
./gradlew verifyStarter
```

작업 중에는 빠른 검사인 `./gradlew testStarter`를 돌린다. 두 task가 실행하는 것은 [`docs/architecture/build-and-release.md`](docs/architecture/build-and-release.md)에 있다.

## 금지 사항

- `feature`에서 `data`, `core:network`, `core:database`, `core:datastore`를 의존하거나 import하지 않는다. UI가 저장소 구현에 묶이면 교체와 테스트가 어려워진다.
- `domain`에 Android/androidx 타입을 쓰지 않는다. 순수 JVM이어야 단위 테스트가 빠르다.
- `ModuleRules`나 Konsist 테스트를 약화하거나 삭제하지 않는다. 규칙이 막으면 구조를 고친다.
- `@Suppress`, detekt baseline, ktlint 비활성화로 검사를 우회하지 않는다. 이유 없이 린트가 통과한 것처럼 보이게 된다.
- ViewModel에서 Repository 구현이나 `Context`를 직접 쓰지 않는다. UseCase를 거친다.
- 비밀값(토큰, 키스토어 비밀번호, API 키)을 코드, `gradle.properties`, 커밋에 넣지 않는다. 키스토어 값은 `local.properties` 또는 환경변수로만 준다.
- 토큰 같은 민감 값을 평문 DataStore나 SharedPreferences에 저장하지 않는다. `SecureStore`를 쓴다.
- 기준 스크린샷과 `local.properties`, 키스토어 파일을 커밋하지 않는다.
- `verifyStarter`를 건너뛰고 완료를 선언하지 않는다. 일부 모듈만 돌려서는 모듈 간 규칙 위반을 놓친다.
