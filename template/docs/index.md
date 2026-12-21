# docs 허브

`docs/`는 이 앱의 구현 문서다. 문서별 내용과 갱신 규칙을 여기서 찾는다. 작업별로 먼저 읽을 문서는 루트 [`AGENTS.md`](../AGENTS.md)의 표에 있다.

## 구조 문서

구조나 규칙을 바꾸면 해당 문서도 같은 PR에서 고친다.

| 문서 | 내용 |
|---|---|
| [architecture/module-structure.md](architecture/module-structure.md) | 모듈 구성, 의존 규칙, 네이밍 |
| [architecture/state-management.md](architecture/state-management.md) | 화면 상태(MVI 컨테이너) |
| [architecture/adding-feature.md](architecture/adding-feature.md) | 새 feature 추가 순서, 화면 이동 등록 |
| [architecture/data-layer.md](architecture/data-layer.md) | 데이터 흐름, 오류 처리, 저장소, base URL |
| [architecture/design-system.md](architecture/design-system.md) | 디자인 토큰, 공용 컴포넌트 |
| [architecture/preview.md](architecture/preview.md) | 프리뷰, 스크린샷 캡처, 카탈로그 앱 |
| [architecture/build-and-release.md](architecture/build-and-release.md) | 검증 task, 빌드 설정, release 서명 |
| [code-conventions.md](code-conventions.md) | Kotlin 주석·KDoc 규약 |

## 기록 문서

| 문서 | 내용 | 갱신 규칙 |
|---|---|---|
| [status.md](status.md) | 기능별 현재 상태 | 덮어쓰기만 한다 |
| [log.md](log.md) | 문서 점검과 구조 변경 기록 | 끝에 추가만 한다 |
| [synthesis/open-questions.md](synthesis/open-questions.md) | 구현에서 아직 정하지 못한 것 | 미해결 질문은 여기서만 추적한다 |
