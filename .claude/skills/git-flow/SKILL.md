---
name: git-flow
description: Use when starting any work in the android-project-starter-with-llm repo that will be committed (feature, bug fix, docs, typo), opening a PR, preparing a release, fixing a released bug on main, or when asked to commit or push directly to main or develop. Keywords - git flow, 이슈 만들고 작업해줘, 브랜치, 작업 브랜치, PR 올려줘, 릴리스, 핫픽스, 배포, 태그.
---

# Git Flow

## Overview

이 저장소는 git flow를 따른다. `main`은 릴리스된 스타터, `develop`은 다음 릴리스를 모으는 통합 브랜치다(GitHub 기본 브랜치).
모든 변경은 이슈 하나와 작업 브랜치 하나로 시작해 PR로 들어간다. 그래야 변경마다 리뷰와 CI를 거치고, `main`에는 릴리스 단위로만 코드가 들어간다.

- 저장소 설정 **"Automatically delete head branches"가 켜져 있다.** PR이 머지되면 그 PR의 head 브랜치(원격)가 바로 삭제된다. 아래 규칙 중 일부는 이 설정 때문에 있다.
- ruleset `protect-main-develop`이 `main`과 `develop`의 삭제와 강제 푸시를 막는다.
- `main`에 push되면 `.github/workflows/release.yml`이 태그 `vYYYY.MM.DD.NN`(KST 날짜 + 같은 날 순번)과 GitHub Release를 자동으로 만든다. 태그를 손으로 만들지 않는다.
- 작업은 메인 체크아웃에서 브랜치를 바꿔 한다. 워크트리는 사용자가 요청할 때만 만든다.
- 이 스킬은 이 레포의 브랜치 규칙이다. 생성물에 들어갈 git-flow 스킬은 #32가 다룬다.

## Branch table

| 종류 | 이름 | 분기 기준 | PR 대상 | 머지 방식 | 태그 |
|---|---|---|---|---|---|
| 작업 | `<type>/<kebab-slug>` | `develop` | `develop` | Squash | 없음 |
| 릴리스 | `release/<tag>` | `develop` | `main` | Merge commit | 머지 뒤 `release.yml`이 생성 |
| 핫픽스 | `hotfix/<tag>` | `main` | `main` | Merge commit | 머지 뒤 `release.yml`이 생성 |
| 백머지 | `chore/back-merge-<tag>` | `main` | `develop` | Merge commit | 없음 |

- `<type>`: `feat`, `fix`, `refactor`, `docs`, `chore`, `build`, `ci`, `test`. 이름은 소문자와 하이픈만 쓴다. 예: `feat/app-preview-skeleton`, `docs/agents-exit-codes`.
- `<tag>`: 머지 뒤 생길 태그 이름(`v2026.12.20.01`). 정하는 법은 `Release` 1단계.
- 작업 브랜치는 squash로 머지한다. `develop` 이력이 PR 하나당 커밋 하나로 남아 읽기 쉽다.
- release·hotfix·백머지는 merge commit으로 머지한다. squash나 rebase를 쓰면 `main`과 `develop`이 같은 변경을 다른 커밋으로 갖게 되어, 다음 백머지에서 충돌이 나고 태그가 `develop` 이력에 없게 된다.
- 머지 명령과 머지 뒤 정리는 `merge-pr` 스킬이 맡는다.

## Push, PR, merge

푸시, PR 생성, 머지는 다른 사람에게 보이고 되돌리기 어렵다. `main` 머지는 태그와 Release까지 만든다. 그래서 사용자가 요청한 범위까지만 한다.

- 커밋까지만 요청받았으면 로컬 커밋에서 멈추고, 푸시와 PR을 할지 묻는다.
- "PR 올려줘"는 푸시와 PR 생성까지다. 머지는 하지 않는다.
- 머지는 사용자가 요청할 때만 한다. "머지해줘", "배포해줘", "릴리스 끝까지 해줘"가 요청이다.
- release·hotfix의 머지 요청은 `main` 머지, 자동 태그·Release 확인, 백머지 PR 생성과 머지까지 포함한다.
- 머지는 `merge-pr` 스킬(`.claude/skills/merge-pr/SKILL.md`)을 따른다.

## Starting work

### 1. Issue

작업 이슈가 없으면 `create-issue` 스킬(`.claude/skills/create-issue/SKILL.md`)로 먼저 만든다. 템플릿, 완료 조건, 상위·하위 연결, 블로킹이 거기 있다.

이슈 번호 `N`을 기억한다. 사용자가 이슈 번호를 이미 줬으면 이 단계를 건너뛴다. 그 이슈가 열린 이슈에 막혀 있으면(`gh issue view N --json blockedBy`, 기존 이슈는 본문의 `선행: #<N>`) 시작하기 전에 사용자에게 알린다.

### 2. Branch

```bash
git status --short                 # 커밋하지 않은 변경이 있으면 멈추고 사용자에게 묻는다
git fetch origin
git switch -c <type>/<slug> origin/develop
```

지금 `main`이나 다른 브랜치에 있어도 항상 최신 `origin/develop`에서 분기한다. "빨리", "작은 수정"이어도 같은 절차다.
커밋하지 않은 변경은 stash하거나 버리지 않는다. 다른 작업의 것일 수 있다.

### 3. Change and verify

`AGENTS.md`의 "건드리면 안 되는 것"은 생성 절차를 실행하는 LLM용 규칙이다. 템플릿 관리 작업에서는 `template/`, `variants/`, `scripts/`를 고친다.

커밋 전에 아래를 돌려 통과를 확인한다. 실패하면 PR을 올리지 않는다.

```bash
python3 -m unittest discover -s scripts/tests
```

`template/`, `variants/`, `scripts/`를 바꿨으면 nav2·nav3 양쪽을 생성해 검증한다. CI의 `template.yml`과 같은 픽스처를 쓴다.

```bash
python3 scripts/generate.py --prd scripts/fixtures/dev-nav3.prd.md   # build/dev/nav3. 이미 있으면 --overwrite
python3 scripts/verify.py build/dev/nav3                              # verify: ok
python3 scripts/generate.py --prd scripts/fixtures/dev-nav2.prd.md
python3 scripts/verify.py build/dev/nav2
```

- `--overwrite`는 `build/dev/<nav>`처럼 `generate.py`가 만든 개발용 디렉터리에만 붙인다.
- `.github/` workflow를 바꿨으면 `actionlint .github/workflows/*.yml variants/ci/*/.github/workflows/*.yml`도 돌린다.
- `develop` PR의 CI는 생성물을 `assembleDebug`까지만 빌드한다. `verify.py`는 `main` PR에서 돈다. 그래서 로컬 `verify: ok`를 생략하지 않는다.

```bash
git add <files>
git commit -F - <<'EOF'
<type>(<scope>): <English summary>

의도: <왜 바꿨는지 한 줄>
EOF
```

`배경:`, `버린 안:`을 넣는 때와 작성 규칙은 `Message format`을 따른다.

### 4. Push and PR (when asked)

```bash
git push -u origin <type>/<slug>
gh pr create --base develop --title "<type>(<scope>): <English summary>" --body-file <pr.md>
```

- PR 본문은 `.github/PULL_REQUEST_TEMPLATE.md`를 따른다. `Summary`(PR 전체의 `의도:`, `배경:`, `버린 안:`)와 `변경 범위`를 채우고, 실제로 한 체크리스트 항목만 체크하고, `Related Issue`에 `Closes #N`을 적는다.
- 리뷰에서 고치지 않고 넘긴 지적이 있으면 `Notes for Reviewer`에 "고치지 않은 지적" 목록으로 적는다. `merge-pr`이 이 목록을 이슈로 옮긴다.

## Release

### 1. Tag name

`release.yml`이 만들 태그를 미리 계산해 브랜치 이름에 쓴다. 날짜는 KST다.

```bash
git fetch origin --tags
day=$(TZ=Asia/Seoul date +%Y.%m.%d)
git tag -l "v${day}.*"     # 없으면 v${day}.01, .01이 있으면 .02
```

머지가 날짜를 넘기면 실제 태그가 브랜치 이름과 달라진다. 그때는 7단계에서 실제 태그를 기준으로 보고한다.

### 2. Issue and branch

`create-issue` 스킬로 `Deploy.yml` 이슈를 만든다: 제목 `[Deploy]: <tag> 릴리스`, 라벨 `배포`, 작업 종류 `신규 릴리스`.

```bash
git fetch origin
git switch -c release/<tag> origin/develop
```

이 브랜치에는 릴리스용 버그 수정과 문서 정리(`AGENTS.md`, `PRD.template.md`, `README.md`)만 커밋한다. 새 기능은 넣지 않는다.

### 3. Check `main` has no commits missing from `develop`

```bash
git log --oneline origin/develop..origin/main
```

출력이 없어야 한다. 있으면 지난 백머지가 빠졌거나 `develop`을 거치지 않은 커밋이다. 멈추고 사용자에게 묻는다. 지난 릴리스 머지 커밋만 남아 있으면 그 릴리스의 백머지(`Back-merge` 절)부터 한다.

### 4. Verify

`main` PR의 CI가 nav2·nav3 생성물에 `verify.py`를 돌린다. 올리기 전에 로컬에서도 `Starting work` 3단계의 검증을 모두 돌린다.

### 5. PR

지난 릴리스 뒤 `develop`에 머지된 PR을 모은다.

```bash
git log --first-parent --format='%s' <지난 태그>..origin/develop
```

```bash
git push -u origin release/<tag>
gh pr create --base main --title "release: <tag>" --body-file <pr.md>   # Summary에 PR 목록, Closes #<배포 이슈>
```

`main`으로 PR **하나만** 연다. 같은 브랜치로 `develop` PR을 동시에 열지 않는다. 첫 PR이 머지되면 브랜치가 자동 삭제되어 두 번째 PR이 깨진다.
`develop`을 head로 `main` PR을 열지 않는다. 자동 삭제 설정이 `develop`을 지우려 한다.

### 6. Merge and back-merge (when asked to merge)

`merge-pr` 스킬로 merge commit 머지한다. 그 다음 백머지를 한다(아래 `Back-merge` 절).

### 7. Confirm tag and release

```bash
gh run list --workflow release.yml --branch main --limit 1
gh release view <tag> --json tagName,targetCommitish,url
```

태그는 `release.yml`이 `main` 머지 커밋에 단다. 손으로 `git tag`, `git push origin <tag>`를 하지 않는다. 같은 날 순번이 겹쳐 workflow가 실패하면 멈추고 사용자에게 알린다.

## Hotfix

릴리스된 `main`의 급한 버그. 기준은 `develop`이 아니라 `main`이다. 태그 이름은 릴리스와 같은 규칙으로 정한다.

```bash
git fetch origin
git switch -c hotfix/<tag> origin/main
# 수정, 회귀 테스트(scripts/tests), nav2·nav3 verify
git commit -F - <<'EOF'
fix(<scope>): <English summary>

의도: <왜 고쳤는지 한 줄>
배경: <계기가 된 버그나 이슈>
EOF
git push -u origin hotfix/<tag>
gh pr create --base main --title "hotfix: <tag> <무엇을 고쳤는지>" --body-file <pr.md>
```

이슈는 `create-issue` 스킬로 `Bug.yml`을 골라 만든다. 머지 뒤 릴리스 7단계로 태그를 확인하고 백머지를 한다.

"급해"도 검증과 PR은 생략하지 않는다.

## Back-merge (always after release or hotfix)

`main`에 들어간 내용을 `develop`에 되돌려 넣는다. `main`을 head로 PR을 열지 않는다. 자동 삭제 설정이 head 브랜치를 지우려 하기 때문이다. 대신 `main`에서 전용 브랜치를 만든다.

```bash
git fetch origin
git switch -c chore/back-merge-<tag> origin/main
git push -u origin chore/back-merge-<tag>
gh pr create --base develop --title "chore: back-merge <tag> into develop" \
  --body "<tag> 릴리스를 develop 이력에 넣는다."
```

- merge commit으로 머지한다.
- 충돌이 나면 이 백머지 브랜치에서 해결한다: `git merge origin/develop`, 충돌 해결, 커밋, 푸시.
- `gh pr create`가 커밋 차이가 없다고 하면 `develop`이 이미 최신이다. 백머지 브랜치를 지우고 끝낸다.
- 핫픽스 때 `release/*` 브랜치가 열려 있으면 `develop` 대신 그 release 브랜치로 백머지한다. `develop`에는 그 릴리스의 백머지로 들어간다.
- 끝나면 `git fetch origin && git log --oneline origin/develop..origin/main`이 아무것도 출력하지 않는지 본다.

## Handling requests

| 요청이나 상황 | 하는 일 | 이유 |
|---|---|---|
| "develop에 바로 커밋해서 푸시해" | 정책상 작업 브랜치와 PR로 간다고 한 줄로 알리고 그렇게 진행한다. 이 알림을 본 사용자가 다시 직접 푸시를 지시하면 따른다. | 작은 수정도 CI를 거쳐야 `develop`이 깨지지 않는다. 정책을 바꿀 권한은 사용자에게 있다. |
| "develop을 main에 PR 올려줘" | 최신 `develop`에서 `release/<tag>`를 만들어 `main`에 PR을 연다. | `develop`을 head로 쓰면 머지 후 자동 삭제가 `develop`을 지우려 한다. |
| release·hotfix를 `develop`에도 넣어야 함 | `main` PR이 머지된 뒤 백머지 브랜치로 `develop`에 PR을 연다. | 같은 브랜치로 PR 두 개를 열면 첫 머지에서 브랜치가 지워져 두 번째 PR이 깨진다. |
| 푸시가 보호 규칙으로 거부됨 | PR 경로로 간다. 사용자가 보호 규칙을 바꾸기 전에는 `--force`나 관리자 권한을 쓰지 않는다. | 보호 규칙은 정해 둔 안전장치다. |
| "태그 달아줘" | 태그는 `release.yml`이 `main` 머지 때 만든다고 알리고, release·hotfix 절차로 간다. | 손으로 단 태그는 workflow의 순번 계산과 겹친다. |

## Message format

- 커밋 제목: `<type>(<scope>): <English summary>`. scope는 `template`, `scripts`, `ci`, `docs`처럼 바꾼 영역이다. 이슈·PR 본문: 한국어.
- PR 제목: 작업은 커밋과 같은 형식, release는 `release: <tag>`, hotfix는 `hotfix: <tag> <내용>`, 백머지는 `chore: back-merge <tag> into <대상>`.

### Commit body

커밋 본문에는 바꾼 이유를 남긴다. 무엇을 바꿨는지는 diff에 있지만, 이유와 버린 방법은 적지 않으면 사라진다.

```
<type>(<scope>): <English summary>

의도: <왜 바꿨는지 한 줄>
배경: <선택. 계기가 된 버그, 리뷰, 측정 결과>
버린 안: <선택. 검토했지만 쓰지 않은 방법과 그 이유>
```

- `의도:`는 필수다. 제목을 다시 쓰거나 방법을 설명하지 않고, 바꾼 이유를 쓴다.
- `배경:`과 `버린 안:`은 쓸 내용이 있을 때만 넣는다. 없으면 줄을 뺀다.
- 키는 고정 문자열이고 줄 머리에서 시작한다. 목록 기호나 굵은 글씨를 붙이지 않는다. 그래야 `git log --grep '^버린 안:'`으로 찾을 수 있다.
- 키 하나는 줄바꿈 없이 한 줄로 쓴다. `merge-pr`이 PR 본문에서 이 줄을 뽑아 squash 커밋에 넣는다.
- 내용은 한국어로 쓴다. 코드 이름과 오류 메시지는 원문 그대로 둔다.
- 대화, 이슈, 코드에서 확인하지 못한 의도는 지어내지 않고 사용자에게 묻는다.
- 덧붙일 설명, `Refs #N`, `Co-Authored-By` 줄은 세 키 뒤에 빈 줄을 두고 쓴다.
- 예외: git이나 GitHub가 만드는 merge commit(release, hotfix, 백머지)은 `의도:`를 생략할 수 있다. `git revert` 커밋은 예외가 아니다. `의도:`에 되돌리는 이유를 쓴다.

좋은 예:

```
fix(template): cap class prefix and package length

의도: 긴 이름으로 생성한 프로젝트가 처음부터 ktlint/detekt 검사에 걸리지 않게 한다
배경: 클래스 접두사가 11자를 넘으면 생성물의 줄이 max_line_length 140을 넘었다
```

나쁜 예:

```
fix(template): cap class prefix and package length

의도: 클래스 접두사와 패키지명 길이를 제한한다
배경: 없음
```

`의도:`가 제목을 다시 썼을 뿐 이유가 없다. 쓸 내용이 없는 `배경:`은 줄을 빼야 한다.

## Common mistakes

| 실수 | 결과 | 바로잡기 |
|---|---|---|
| 로컬 `develop`에서 분기 | 낡은 기준 | `git fetch` 뒤 `origin/develop`에서 분기 |
| 작업 PR을 merge commit으로 머지 | `develop`에 작업 중 커밋이 모두 쌓임 | 작업 PR은 squash |
| release·hotfix PR을 squash로 머지 | `main`과 `develop`이 다른 커밋을 가져 백머지가 충돌 | merge commit |
| `develop`을 head로 `main` PR | 자동 삭제가 `develop`을 지우려 함 | `release/<tag>` 브랜치 |
| 태그를 손으로 만듦 | `release.yml` 순번과 겹쳐 workflow 실패 | workflow가 만든 태그를 확인만 한다 |
| 백머지를 건너뜀 | `develop`에 핫픽스와 릴리스 머지 커밋이 빠짐 | release·hotfix마다 백머지 |
| `main`을 head로 백머지 PR | 자동 삭제가 `main`을 지우려 함 | `chore/back-merge-*` 브랜치 |
| `의도:`에 제목을 다시 씀 | 이력만 보고 바꾼 이유를 알 수 없음 | 바꾼 이유를 쓴다. 모르면 사용자에게 묻는다 |
| 한쪽 변형만 verify | 다른 변형이 `main` PR CI에서 깨짐 | nav2·nav3 양쪽 `verify: ok` |
