---
name: merge-pr
description: Use when the user asks to merge a PR in the android-project-starter-with-llm repo, or asks to update issues after a merge. Keywords - 머지, 머지해줘, 이슈 현행화, 이슈 정리, 코멘트 달아둬, 진행 현황, 남겨 둔 지적, 넘기는 것.
---

# Merge PR

## Overview

PR을 머지하고, 머지로 바뀐 사실을 이슈에 남긴다.
이슈는 다른 세션이 대화 기록 없이 이어서 일할 때 읽는 기록이다. 머지만 하고 끝내면 다음 세션이 같은 사실을 다시 찾아야 한다.

브랜치를 만들고 PR을 올리는 일은 `git-flow` 스킬이 맡는다. 이 스킬은 머지부터 맡는다.

## When to start

- 사용자가 머지를 요청했을 때만 머지한다. "머지해줘", "머지하고 이슈 정리해" 같은 말이 요청이다. "PR 올려줘"는 요청이 아니다.
- "이슈 현행화해줘"만 들었고 PR이 이미 머지돼 있으면 1~3단계를 건너뛰고 4단계부터 한다.

## Steps

### 1. Pre-merge checks

```bash
gh pr view <PR> --json state,baseRefName,headRefName,mergeable,reviewDecision,closingIssuesReferences,body
gh pr checks <PR> --watch
```

- CI(`template.yml`)가 끝날 때까지 기다린다. 사용자가 서둘러도 기다린다. 실패한 템플릿이 `develop`이나 `main`에 들어가면 그 위에서 일하는 모두와, 그 사이에 생성한 사용자가 깨진 상태를 받는다.
- CI 실패, 머지 불가, 리뷰 차단 중 하나라도 있으면 머지하지 않는다. 사용자에게 상황을 알리고 기다린다.
- `baseRefName`이 `git-flow` `Branch table`의 PR 대상과 다르면(예: 작업 브랜치가 `main`을 향함, `develop`이 head인 `main` PR) 머지하지 않고 알린다.
- PR이 닫는 이슈가 열린 이슈에 막혀 있으면(`blockedBy`, 기존 이슈는 본문의 `선행: #<N>`) 머지 전에 사용자에게 알리고 답을 기다린다. 머지 요청을 이미 받았어도 기다린다. 요청할 때 사용자가 이 사실을 몰랐을 수 있다.

### 2. Merge

머지 방식은 `git-flow`의 `Branch table`을 따른다.

작업 브랜치(`<type>/*`)는 PR 본문의 의도, 배경, 버린 안으로 커밋 본문을 만들어 squash로 머지한다. 본문을 넘기지 않으면 저장소 설정이 작업 커밋 메시지를 모두 이어 붙여 PR 단위의 의도가 흩어진다.

```bash
f=<scratch>/squash-body.md
gh pr view <PR> --json body --jq .body | tr -d '\r' > "$f.pr"
gh pr view <PR> --json commits --jq '.commits[].messageBody' | tr -d '\r' > "$f.commits"
{
  grep -E '^(의도|배경|버린 안): *[^ ]' "$f.pr"
  echo
  cat "$f.pr" "$f.commits" | grep -E '^(Refs|Closes) #[0-9]' | sort -u
  echo
  grep -i '^co-authored-by:' "$f.commits" | sort -fu
} > "$f"
cat "$f"
```

출력에서 아래를 확인한다.

- `의도:` 줄이 있어야 한다. 없으면 머지하지 않고, 작업 커밋의 `의도:`와 이슈에서 PR 단위의 의도를 정리해 PR 본문을 먼저 고친다. 거기서도 확인되지 않으면 지어내지 않고 사용자에게 묻는다.
- 작성 규칙은 `git-flow`의 `Message format`을 따른다.
- `Refs`·`Closes` 줄과 `Co-authored-by` 줄이 PR 본문, 작업 커밋과 같은지 본다. 빠지면 이슈 연결과 공동 작성자 기록이 사라진다.

확인한 뒤 머지한다.

```bash
gh pr merge <PR> --squash --body-file <scratch>/squash-body.md
```

release·hotfix·백머지는 본문 없이 merge commit으로 머지한다.

```bash
gh pr merge <PR> --merge    # release/*, hotfix/*, chore/back-merge-*
```

- `--delete-branch`는 붙이지 않는다. 원격 head 브랜치는 저장소 설정이 지운다.
- `--admin`으로 보호 규칙을 넘지 않는다.
- release·hotfix면 머지 뒤 `git-flow`의 `Release` 7단계(자동 태그·Release 확인)와 `Back-merge`를 끝낸 다음 3단계로 온다.

### 3. Confirm merge and clean up locally

```bash
gh pr view <PR> --json state,mergeCommit --jq '.state, .mergeCommit.oid[0:7]'
gh issue view <닫힐 이슈> --json state --jq .state    # Closes로 CLOSED여야 한다
git status --short                                    # 출력이 있으면 아래 정리를 건너뛴다
git switch develop && git pull --ff-only origin develop
git fetch --prune
git branch --list <head 브랜치>    # 출력이 있을 때만 다음 줄
git branch -D <head 브랜치>    # squash 머지라 -d는 거부한다
```

- 커밋하지 않은 변경이 있으면 로컬 정리를 건너뛰고 보고에 적는다. stash나 강제 전환은 하지 않는다.
- 짧은 sha는 4단계 코멘트에 쓴다.
- `Closes`로 닫혀야 할 이슈가 열려 있으면 사용자에게 알린다. 직접 닫지 않는다. PR 본문의 `Closes` 줄이 잘못됐을 수 있다.
- `main`으로 머지한 PR의 `Closes`는 기본 브랜치(`develop`)가 아니어서 이슈를 닫지 않을 수 있다. 열려 있으면 사용자에게 알리고, 닫아 달라고 하면 그때 닫는다.
- release·hotfix·백머지 브랜치는 Release 확인까지 끝낸 뒤 지운다.

### 4. Update issues

먼저 관련 이슈를 모은다. 상위·선행 관계는 GitHub 링크(sub-issue, blocked by)를 기준으로 본다. `create-issue` 스킬이 그렇게 건다.

```bash
R=citytexi/android-project-starter-with-llm
gh issue view <닫힌 이슈> -R $R --json parent,blocking \
  --jq '"parent: \(.parent.number // "none")", "blocking: \([.blocking.nodes[] | "\(.number) \(.state)"])"'
gh issue view <상위 이슈> -R $R --json subIssues,blocking \
  --jq '(.subIssues.nodes[] | "\(.number) \(.state) \(.title)"), "blocking: \([.blocking.nodes[].number])"'
```

링크가 없는 기존 이슈(#7~#32)는 본문 `참고 사항`의 `상위: #<N>`, `선행: #<N>` 줄을 대신 본다.

```bash
gh issue view <닫힌 이슈> -R $R --json body --jq .body | grep -E '상위|선행'
gh issue list -R $R --state open --search '"상위: #<상위 이슈>" in:body' --json number,title   # 본문으로만 묶인 형제 이슈
gh issue list -R $R --state open --search '"선행: #<닫힌 이슈>" in:body' --json number,title   # 본문으로만 적힌 후행 이슈
```

아래 표의 각 줄을 차례로 확인하고, "언제" 칸이 맞으면 그 일을 한다. 맞지 않는 줄은 건너뛰고 보고에 "해당 없음"으로 적는다.

| 대상 | 언제 | 하는 일 |
|---|---|---|
| 닫힌 이슈 | 항상 | 닫힘 코멘트 (형식 A) |
| 상위 이슈 | 상위 이슈가 있을 때 | 진행 현황 코멘트 (형식 B) |
| 상위 이슈 본문의 체크 줄 | 본문에 `- [ ] #<닫힌 이슈>` 줄이 있을 때 | 그 줄만 `- [x]`로 바꾼다. 다른 줄은 건드리지 않는다 |
| 다음에 시작할 이슈 | 이 PR이 정한 값·인터페이스·규칙을 그 이슈가 써야 할 때 | 이어받을 것 코멘트 (형식 C) |
| 남겨 둔 지적 | PR 본문에 "고치지 않은 지적"이 있을 때 | 정리 이슈 (형식 D) |
| 최상위 추적 이슈 | 상위 사슬의 맨 위 이슈가 있고, 이 PR이 그 아래 모든 이슈에 걸리는 새 규칙을 만들었을 때 | 공통 규칙 코멘트 (형식 E) |

- "다음에 시작할 이슈"는 같은 상위 이슈의 열린 형제 이슈와, 닫힌 이슈가 막고 있던 이슈(`blocking` 링크, 기존 이슈는 본문에 `선행: #<닫힌 이슈>`가 있는 이슈)다. 그 이슈의 다른 `blockedBy`가 모두 닫혔으면 형식 C에 "이제 이 이슈를 시작할 수 있다"를 적는다. 상위 이슈가 함께 닫혔으면 상위 이슈가 막고 있던 이슈도 포함한다. 정리 이슈(형식 D 대상)는 여기서 빼고 형식 D만 적용한다.
- 상위 이슈도 이 PR로 함께 닫혔으면, 상위 이슈에는 형식 A를 따로 달지 않는다. 제목에 "완료"를 붙인 형식 B가 닫힘 코멘트를 겸한다. 그 위 이슈에는 체크 줄만 바꾸고, 새 공통 규칙이 있을 때만 형식 E를 단다.
- 이 PR이 다른 이슈의 범위 일부를 이미 채웠으면(예: #40이 #29의 nav2 골격을 함께 처리) 그 이슈에 형식 C로 채운 부분과 남은 부분을 적는다.
- 코멘트에는 확인한 사실만 적는다. PR 본문, diff, 테스트 출력에서 확인하지 않은 내용은 쓰지 않는다.
- 이슈 본문은 체크 줄 말고는 고치지 않는다. 바꿀 내용은 코멘트로 남긴다.
- 코멘트 본문은 스크래치 파일에 써서 `gh issue comment <N> -R $R --body-file <파일>`로 단다.

### 5. Report

사용자에게 다음을 짧게 알린다: 머지 sha, 닫힌 이슈, 단 코멘트와 만든 이슈의 링크, 표에서 "해당 없음"이었던 줄, 건너뛴 로컬 정리. release·hotfix면 생성된 태그와 Release 링크, 백머지 PR도 적는다.

## Comment formats

**형식 A: 닫힌 이슈**

```markdown
#<PR> 머지로 닫힘 (squash `<sha>`).

완료 조건 확인:
- <이슈 본문의 완료 조건 하나>: <어떻게 확인했는지. 테스트 이름, 파일 경로, 명령 출력>
- ...

이 PR에서 고치지 않은 지적:
- <지적>: <남긴 이유나 넘긴 곳>
```

완료 조건은 이슈 본문의 `### 완료 조건` 목록을 그대로 따라가며 하나씩 적는다. 기존 이슈처럼 `참고 사항` 안에 `완료 조건:` 줄로 있으면 그 줄을 쓴다. 둘 다 없으면 본문의 항목 목록(예: `어떤 기능인가요?`의 대상 목록)을 기준으로 적는다. 고치지 않은 항목은 PR 본문에 적힌 이유를 옮긴다. 고치지 않은 지적이 없으면 마지막 절을 뺀다. release·hotfix·백머지는 `squash` 대신 `merge`로 적는다.

**형식 B: 상위 이슈 진행 현황**

```markdown
## 진행 현황: <순번> 머지 (#<PR>, #<닫힌 이슈> 닫힘)

develop에 머지됨(squash `<sha>`). <남은 하위 이슈와 다음 작업>.

이 이슈 완료 조건 대비:
- [x] <채운 조건>: <채운 PR과 근거>
- [ ] <남은 조건> (<맡은 이슈>)
```

완료 조건 목록은 상위 이슈 본문의 `### 완료 조건`에서 가져온다. 앞선 진행 현황 코멘트에서 `[x]`였던 조건은 그 근거와 함께 그대로 `[x]`로 옮긴다. 이번 PR이 채운 조건만 새로 확인한다.

`<순번>`은 닫힌 이슈 제목의 `PR<k>`(예: `[Feature]: app-preview PR1 - ...`)에서 가져와 `PR <k>`로 쓴다. 제목에 순번이 없으면 닫힌 이슈 제목의 설명 부분을 쓴다. 상위 이슈의 조건이 모두 채워졌으면 제목 끝에 "#<상위 이슈> 완료"를 붙이고, 막혀 있던 이슈가 이제 시작할 수 있다고 적는다.

**형식 C: 이어받을 것**

```markdown
#<PR>(#<닫힌 이슈>)가 develop에 머지됐다(`<sha>`). <이 이슈를 시작할 수 있으면: 이제 이 이슈를 시작할 수 있다.>

<PR 이름>에서 이어받을 것:
- <정한 값·인터페이스·규칙>: <위치(파일 경로, 문서 절)>와 지켜야 할 점
```

이어받을 사실이 없는 이슈에는 코멘트를 달지 않는다. "머지됐다"만 있는 코멘트는 달지 않는다.

**형식 D: 남겨 둔 지적**

같은 상위 이슈 아래에 아직 시작하지 않은 열린 정리 이슈("리뷰에서 넘긴 지적 정리")가 있으면, 그 이슈에 코멘트로 더한다. 연결된 PR이나 작업 브랜치가 있으면 이미 진행 중이므로 새 정리 이슈를 만든다.

새 이슈는 `create-issue` 스킬의 규칙(템플릿, `-R`, 생성 뒤 조회)을 따라 닫힌 이슈와 같은 템플릿·라벨로 만든다. 닫힌 이슈에 상위 이슈가 있으면 `--parent`로 그 상위의 하위 이슈로 붙이고, 상위 이슈 본문의 `### 하위 이슈`에 체크 줄을 더한다.

```bash
gh issue create -R citytexi/android-project-starter-with-llm --label "기능" \
  --title "[Feature]: <PR들> 리뷰에서 넘긴 지적 정리" \
  --body-file <파일> --parent <상위 이슈>   # 상위 이슈가 없으면 --parent를 뺀다
```

```markdown
### 어떤 기능인가요?
<PR들>에서 고치지 않고 넘긴 지적이다. 하나씩 판단해 고치거나 닫는다.

**<PR>에서 넘긴 것**
- **<짧은 이름>**: <무엇이 문제인지, 어떤 입력(PRD 값, nav 변형)에서 드러나는지>

### 변경 범위
<지적이 걸린 경로: template/, variants/navigation/, scripts/ 등>

### 참고 사항
- 먼저 머지돼야 할 이슈: <같은 파일을 건드리는 열린 이슈. 없으면 줄을 뺀다>
- 리뷰 기록: <PR 본문, 이슈 코멘트 위치>

### 완료 조건
- 위 지적마다 고쳤거나, 고치지 않는 이유를 닫힘 코멘트에 적었다
- `python3 -m unittest discover -s scripts/tests` 통과
- nav2·nav3 `verify: ok`
```

헤딩은 고른 템플릿의 입력 `label`을 따른다(위는 `Feature.yml` 기준).
정리 이슈를 닫는 PR이 일부 지적을 고치지 않기로 했으면, 그 지적은 형식 A의 "고치지 않은 지적"에 이유와 함께 적고 끝낸다. 새 이슈를 만들지 않는다.

**형식 E: 최상위 추적 이슈의 공통 규칙**

```markdown
#<이슈> <PR 이름>: #<PR> (머지 완료, `<sha>`)

**모든 하위 이슈에 걸리는 새 규칙**
- **<규칙>**: <이유와 지키는 방법>

**해당 이슈에 코멘트로 남김**: #<N>, #<M>.
```

## Common mistakes

| 실수 | 바로잡기 |
|---|---|
| CI가 끝나기 전에 머지 | `gh pr checks --watch`가 끝나고 모두 통과한 뒤 머지한다. |
| 작업 PR을 `--merge`로, release PR을 `--squash`로 머지 | `git-flow` `Branch table`의 머지 방식을 따른다. |
| 작업 PR을 `--body-file` 없이 squash | 작업 커밋 메시지가 모두 이어 붙는다. 2단계대로 PR 본문의 의도, 배경, 버린 안을 넣는다. |
| release 머지 뒤 태그를 손으로 만듦 | `release.yml`이 만든다. `gh release view <tag>`로 확인만 한다. |
| 상위·선행 관계를 본문 텍스트에서만 찾음 | GitHub 링크(`parent`, `blocking`)를 먼저 본다. 텍스트는 링크가 없는 기존 이슈(#7~#32)용이다. |
| 상위 이슈 코멘트를 "링크가 진행도를 보여 준다"며 건너뜀 | 진행도 막대는 완료 조건을 보여 주지 않는다. 형식 B를 단다. |
| 남겨 둔 지적을 PR 본문에만 둠 | PR은 닫히면 다시 읽히지 않는다. 형식 D로 이슈에 남긴다. |
| 진행 중인 정리 이슈에 새 지적을 더함 | 그 이슈를 닫는 PR의 범위가 바뀐다. 새 정리 이슈를 만든다. |
| 완료 조건을 추측으로 체크함 | 확인한 근거(테스트, 경로, 출력)가 없으면 `- [ ]`로 남긴다. |
| `Closes`로 안 닫힌 이슈를 직접 닫음 | PR 본문이 잘못됐을 수 있다. 사용자에게 알린다. |
