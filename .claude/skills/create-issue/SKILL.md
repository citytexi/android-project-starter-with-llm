---
name: create-issue
description: Use when work in the android-project-starter-with-llm repo needs a GitHub issue that does not exist yet, or when asked to create, split, or link issues (parent/sub-issues, blocking). Call before git-flow branches when there is no issue for the work. Keywords - 이슈 만들어, 이슈 생성, 이슈 나눠, 하위 이슈, 상위 이슈, 블로킹, 선행, 막힘, 이슈 연결.
---

# Create Issue

## Overview

이슈를 만들고, 나누고, 연결한다.
이슈는 다른 세션이 대화 기록 없이 이어서 일할 때 읽는 기록이다. 그래서 템플릿 형식, 완료 조건, 상위·하위 관계, 블로킹이 처음부터 맞아야 한다.

- 작업 이슈가 없으면 이 스킬로 이슈를 먼저 만들고, 그다음 `git-flow` 스킬로 브랜치를 만든다.
- 머지 뒤 이슈 현행화(코멘트, 체크 줄, 정리 이슈)는 `merge-pr` 스킬이 맡는다. 이 스킬은 다루지 않는다.
- 상위·선행 관계는 GitHub 링크(sub-issue, blocked by)로만 표시한다. 본문에 `상위: #<N>`, `선행: #<N>` 텍스트를 쓰지 않는다. 링크와 텍스트를 함께 두면 둘이 어긋난다.
- 이 레포의 이슈는 두 종류다. 이 레포 자체(`scripts/`, 문서, `.github/`)를 바꾸는 이슈와, 생성물에 들어갈 것(`template/`, `variants/`)을 바꾸는 이슈다. 생성물용 이슈는 `변경 범위`에 그 경로를 적는다.

## Steps

### 1. Pick a template

`.github/ISSUE_TEMPLATE/*.yml`에서 작업 종류에 맞는 템플릿을 고른다.

| 템플릿 | 제목 접두사 | 라벨 | 필수 섹션 (`###`) | 선택 섹션 |
|---|---|---|---|---|
| `Feature.yml` | `[Feature]: ` | `기능` | 어떤 기능인가요? | 변경 범위, 참고 사항 |
| `Bug.yml` | `[Bug]: ` | `버그` | 요약, 발생 단계, PRD 값, 재현 절차, 종료 코드와 로그, 기대 동작, 실행 환경 | 추가 설명 |
| `Docs.yml` | `[Docs]: ` | `문서화` | 문서화 종류, 어떤 내용을 문서화하나요? | 왜 문서화가 필요한가요?, 참고 사항 |
| `Refactor.yml` | `[Refactoring]: ` | `리팩터링` | 무슨 문제점이 있나요?, 어떻게 변경할 것인가요?, 얻을 수 있는 이점은 무엇인가요? | 영향 범위 |
| `Build.yml` | `[Build]: ` | `빌드` | 작업 종류, 작업 내용, 작업 이유 | 영향 범위 |
| `Deploy.yml` | `[Deploy]: ` | `배포` | 작업 종류, 작업 내용, 릴리스 정보 | 체크리스트 |

- 표는 만들 때마다 템플릿 파일과 대조한다. 템플릿이 바뀌었으면 파일이 기준이다: `grep -E '^(title|labels):|label:|required:' .github/ISSUE_TEMPLATE/<파일>`.
- 제목 접두사와 폼 필드의 `label`을 그대로 쓴다. 필드 하나가 본문의 `### <label>` 섹션 하나가 된다. 순서도 템플릿을 따른다.
- `required: true` 필드는 빠뜨리지 않는다. 선택 필드는 쓸 내용이 있을 때만 넣는다.
- dropdown 필드(`발생 단계`, `문서화 종류`, `작업 종류`)는 템플릿의 `options` 중 하나를 그대로 한 줄로 적는다.
- `PRD 값`은 ```` ```properties ```` 블록으로 적는다. 실제 `baseUrl`처럼 공개하면 안 되는 값은 `https://api.example.com/`으로 바꾼다.
- 템플릿 섹션 뒤에 `### 완료 조건`을 둔다(4단계). 템플릿에 없는 섹션은 이것과 상위 이슈의 `### 하위 이슈`만 더한다.
- 라벨은 `--label`로 직접 붙인다. CLI로 만들면 템플릿의 `labels`가 자동으로 붙는다는 보장이 없다.
- `gh issue create -T`(템플릿)는 쓰지 않는다. YAML 이슈 폼에 동작하는지 문서에 없다. 본문은 `--body-file`로 넣는다.
- issue type(`--type`)은 지정하지 않는다. 분류는 템플릿이 정한 라벨이고, `merge-pr`도 라벨을 쓴다.

### 2. Decide whether to split

아래 중 하나라도 맞으면 상위 이슈와 하위 이슈로 나눈다. 하위 이슈 하나가 PR 하나가 되게 한다.

- PR 하나로 리뷰하기 어렵다. 예: 새 모듈 골격과 그 안의 화면 여러 개, 생성 스크립트 변경과 그 스크립트를 쓰는 템플릿 변경.
- 검증 방법이 다르다. 예: `scripts/tests` 유닛 테스트만 필요한 스크립트 변경과 nav2·nav3 생성 후 `verify.py`가 필요한 템플릿 변경.

나눌 때 규칙:

- 여러 하위 이슈가 함께 쓰는 **계약**은 첫 하위 이슈로 따로 둔다. 나머지 하위 이슈는 그 이슈에 막히게 한다. 계약이 먼저 머지돼야 나머지가 같은 기준으로 구현된다. 이 레포에서 계약은 다음이다.
  - PRD 키와 값 규칙(`scripts/starter_prd.py`, `PRD.template.md`)
  - `generate.py`·`verify.py`의 종료 코드와 오류 메시지(`AGENTS.md` 종료 코드 표)
  - 치환 토큰(`com.example.starter`, `Starter`)과 `generate.py`가 바꾸는 파일·줄
  - nav2·nav3 변형이 같은 시그니처로 제공해야 하는 파일(예: `PreviewNavHost`)
  - `template/`의 디자인 시스템 공개 API(파라미터, 상태 타입)와 토큰, Konsist 규칙
- 블로킹은 실제 선후가 있을 때만 건다. 막힌 이슈가 그 이슈 없이는 시작할 수 없을 때만 해당한다. 함께 정리하면 좋은 정도의 관계는 `참고 사항`에 적고 블로킹은 걸지 않는다.
- 하위 이슈 제목은 `<상위 주제> PR<k> - <내용>`으로 쓴다. 예: `[Feature]: app-preview PR2 - foundation 카탈로그 화면`. `merge-pr` 형식 B가 이 `PR<k>`를 순번으로 쓴다.
- 상위 이슈 본문에는 목표, `### 완료 조건`, `### 하위 이슈` 체크 줄(`- [ ] #<N> <짧은 설명>`)을 둔다. `merge-pr`가 머지 뒤 이 줄을 `- [x]`로 바꾼다. 하위 이슈를 만든 뒤 번호를 채워 넣는다(6단계).

### 3. Apply repo criteria

이 레포의 목표는 어떤 LLM 도구로 실행해도 같은 프로젝트가 나오는 것이다(`AGENTS.md`). 이슈 본문에 이 기준을 반영한다.

- `template/`·`variants/` 변경은 nav2·nav3 양쪽에서 무엇이 달라지는지 `변경 범위`나 `참고 사항`에 적는다. 한쪽 변형에만 들어가면 그 이유를 적는다.
- PRD 키, 종료 코드, 오류 메시지가 바뀌면 `AGENTS.md`와 `PRD.template.md` 반영을 완료 조건에 넣는다.
- 새 모듈이나 라이브러리가 들어가면 그 결정과 근거를 `참고 사항`에 적는다. 라이브러리는 `template/gradle/libs.versions.toml`이 기준이다.
- 계약 이슈에는 정할 이름·타입을 적고, 고른 근거와 확정 시점을 적는다. 예: "카탈로그 항목 타입은 계약 이슈 #<N>에서 확정한다".

### 4. Write completion conditions

`### 완료 조건`은 머지 뒤 확인할 수 있는 문장으로 쓴다. `merge-pr`가 형식 A에서 이 목록을 하나씩 확인한다.

```markdown
### 완료 조건
- `python3 -m unittest discover -s scripts/tests` 통과
- nav2·nav3 dev 픽스처로 생성한 프로젝트에서 `python3 scripts/verify.py build/dev/<nav>`가 `verify: ok`
- `PreviewCatalogTest`가 카탈로그 제목 중복을 잡는다
```

- "잘 동작한다"처럼 확인할 수 없는 문장은 쓰지 않는다. 테스트 이름, 파일 경로, 명령 출력으로 확인할 수 있어야 한다.
- 모든 작업 이슈에 `python3 -m unittest discover -s scripts/tests` 통과를 넣는다. 문서만 바꾸는 이슈도 같다.
- `template/`·`variants/`·`scripts/`를 바꾸는 이슈에는 nav2·nav3 양쪽의 `verify: ok`를 넣는다.

### 5. Confirm with the user

이슈 생성은 다른 사람에게 보이는 작업이다. 만들기 전에 아래를 표로 보여 주고 확인을 받는다.

- 만들 이슈 목록: 제목, 라벨
- 상위·하위 관계
- 블로킹 관계와 그 이유

사용자가 이미 "이슈 만들어줘", "이슈 만들고 작업해줘"라고 했으면 확인 없이 바로 만든다. 분할안만 물었으면 만들지 않는다.

### 6. Create

이슈마다 파일 하나를 만든다. 첫 줄은 제목, 둘째 줄부터 본문이다. 스크래치 디렉터리에 둔다.

```bash
# <scratch>/issue-contract.md
# 1행: [Feature]: app-preview PR1 - 카탈로그 항목 타입 확정
# 2행부터: 본문

f=<scratch>/issue-contract.md
title=$(head -n 1 "$f")
tail -n +2 "$f" > "$f.body"
gh issue create -R citytexi/android-project-starter-with-llm \
  --title "$title" --label 기능 --body-file "$f.body" \
  --parent 25
```

- 셸 배열 인덱스로 제목과 본문을 짝짓지 않는다. zsh 배열은 1부터 시작해 bash 습관대로 쓰면 한 칸씩 어긋난다.
- `-R citytexi/android-project-starter-with-llm`을 항상 붙인다. 저장소 밖(스크래치 디렉터리 등)에서 `gh`를 실행하면 `not a git repository`로 실패한다.
- 막는 이슈를 먼저 만든다. `--blocked-by`에는 이미 있는 번호만 넣을 수 있다. 순서: 상위 이슈, 계약 이슈, 나머지.
- 만든 이슈 번호는 `gh issue create` 출력의 URL에서 읽는다. 추측하지 않는다.
- 하위 이슈를 다 만든 뒤 상위 이슈 본문의 `### 하위 이슈` 체크 줄을 실제 번호로 채운다: `gh issue edit <상위> -R citytexi/android-project-starter-with-llm --body-file <파일>`.

### 7. Link

1순위는 gh CLI 플래그다. 이슈 번호나 URL을 그대로 받는다(gh 2.103 기준).

```bash
# 만들면서 연결
gh issue create ... --parent 25 --blocked-by 26 --blocking 29
# 만든 뒤 연결
gh issue edit 25 --add-sub-issue 27,28
gh issue edit 28 --parent 25
gh issue edit 28 --add-blocked-by 26 --add-blocking 29
# 연결 해제
gh issue edit 28 --remove-parent
gh issue edit 25 --remove-sub-issue 28
gh issue edit 28 --remove-blocked-by 26 --remove-blocking 29
```

gh 플래그가 없는 환경이거나 순서 변경이 필요하면 REST를 쓴다.
경로의 `{n}`은 이슈 **번호**, 본문의 `sub_issue_id`·`issue_id`는 이슈 **`.id`**다. 둘을 섞으면 실패한다.

```bash
R=repos/citytexi/android-project-starter-with-llm
id=$(gh api $R/issues/<N> --jq .id)
gh api -X POST $R/issues/<상위>/sub_issues -F sub_issue_id=$id
gh api -X POST $R/issues/<막힌 이슈>/dependencies/blocked_by -F issue_id=$id
```

| 동작 | 엔드포인트 |
|---|---|
| 하위 이슈 추가 | `POST /repos/O/R/issues/{n}/sub_issues` `{sub_issue_id, replace_parent?}` |
| 하위 이슈 제거 | `DELETE /repos/O/R/issues/{n}/sub_issue` `{sub_issue_id}` (단수형 경로) |
| 하위 이슈 순서 | `PATCH /repos/O/R/issues/{n}/sub_issues/priority` `{sub_issue_id, after_id 또는 before_id}` |
| 하위 이슈 목록 / 부모 | `GET .../sub_issues`, `GET .../parent` |
| 블로킹 추가 | `POST /repos/O/R/issues/{n}/dependencies/blocked_by` `{issue_id}` |
| 블로킹 제거 | `DELETE .../dependencies/blocked_by/{issue_id}` |
| 블로킹 목록 | `GET .../dependencies/blocked_by`, `GET .../dependencies/blocking` |

GraphQL 대안: `addSubIssue`, `removeSubIssue`, `reprioritizeSubIssue`, `addBlockedBy`, `removeBlockedBy`.

제약:

- 하위 이슈는 부모당 최대 100개, 중첩은 최대 8단계다.
- 부모는 하나뿐이다. 다른 부모로 옮길 때는 REST의 `replace_parent: true`를 쓴다.
- REST로는 `blocked_by`만 걸 수 있다. "A가 B를 막는다"는 B에 `blocked_by A`로 건다.

기존 이슈 중에는 본문 `참고 사항`에만 `상위: #<N>`, `선행: #<N>`을 적은 것이 있다(#7~#32). 그 이슈를 새로 연결해 달라는 요청을 받으면 위 명령으로 링크를 걸고, 본문 텍스트는 그대로 둔다.

### 8. Verify and report

만든 이슈마다 다시 조회한다.

```bash
gh issue view <N> -R citytexi/android-project-starter-with-llm \
  --json number,title,labels,body,parent,subIssues,blockedBy,blocking
```

- 제목과 본문이 짝이 맞는지, 라벨이 붙었는지, parent와 blockedBy가 분할안과 같은지, 상위 이슈 체크 줄 번호가 맞는지 본다.
- 틀린 것이 있으면 `gh issue edit`로 고친 뒤 다시 조회한다.
- 사용자에게 표로 보고한다: 번호, 제목, 라벨, 상위, 막는 이슈, 링크.

## Common mistakes

| 실수 | 바로잡기 |
|---|---|
| 템플릿에 없는 섹션 이름을 지어냄 | 폼 필드 `label`을 그대로 `###`으로 쓴다. `완료 조건`, 상위 이슈의 `하위 이슈`만 더한다. |
| `[Refactor]: `로 제목을 씀 | 리팩터링 템플릿 접두사는 `[Refactoring]: `다. 표와 템플릿 파일을 대조한다. |
| Bug 본문에 `PRD 값`, `종료 코드와 로그`를 뺌 | 이 레포 Bug 템플릿은 둘 다 필수다. 파일을 대조한다. |
| 본문에 `상위: #N`, `선행: #N`을 적음 | `--parent`, `--blocked-by`로 링크를 건다. |
| 라벨이 자동으로 붙을 거라 믿음 | `--label`로 직접 붙이고 8단계에서 확인한다. |
| 함께 하면 좋은 이슈끼리 블로킹을 검 | 블로킹은 시작할 수 없을 때만 건다. 나머지는 `참고 사항`에 적는다. |
| 템플릿 변경 이슈에 한쪽 변형만 적음 | nav2·nav3 양쪽 영향과 `verify: ok`를 적는다. |
| REST 경로에 `.id`를, 본문에 번호를 넣음 | 경로는 번호, 본문은 `.id`다. |
| 만든 결과를 확인하지 않고 보고함 | 8단계 조회 결과로 보고한다. |
