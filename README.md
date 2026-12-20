# android-project-starter-with-llm

PRD 한 장을 채우면 LLM 도구(Claude Code, Cursor, Codex, Gemini CLI 등)가 Android 프로젝트를 만들어 주는 동아리용 스타터입니다. 파일 생성과 치환은 스크립트(`scripts/generate.py`)가 하고 LLM은 그 스크립트를 실행하고 결과를 검증합니다. 그래서 어떤 도구로 만들어도 같은 프로젝트가 나옵니다.

## 필요한 환경

- JDK 21
- Android SDK (platform 37 설치). `ANDROID_HOME` 또는 생성된 프로젝트의 `local.properties`에 `sdk.dir`이 설정돼 있어야 합니다.
- Python 3.10 이상
- git

Windows에서는 `python3` 대신 `python` 또는 `py -3`을 쓰고, 생성물에서는 `gradlew.bat`을 씁니다.

## 사용법

1. `PRD.template.md`를 `PRD.md`로 복사해서 값을 채웁니다. `packageName`은 비워 둬도 됩니다. LLM이 앱 이름으로 후보를 제안하면 고르면 됩니다. 클래스 이름 접두사는 `classPrefix`로 정할 수 있고, 비우면 패키지명 마지막 세그먼트로 만듭니다(충돌하거나 20자를 넘을 때만 물어봅니다).

   ```bash
   cp PRD.template.md PRD.md
   ```

   `PRD.md`는 `.gitignore`에 들어 있어서 실수로 커밋되지 않습니다.
2. 쓰는 LLM 도구에 이렇게 요청합니다.

   > AGENTS.md대로 PRD.md로 프로젝트 만들어줘

   Claude Code에서는 `/android-init`을 쓰면 됩니다. 다른 PRD 파일은 `/android-init 경로`로 지정합니다.
3. 결과를 확인합니다. LLM이 생성 경로, 선택한 옵션, 다음에 할 일을 알려 줍니다. Android Studio에서 생성된 프로젝트를 열고 그 안의 `AGENTS.md`를 읽어 보세요. git 사용자 정보(`user.name`, `user.email`)가 설정돼 있으면 생성물에 첫 커밋이 이미 있습니다(없으면 경고만 나오고 프로젝트는 그대로 만들어집니다). GitHub 연결은 직접 합니다(`git remote add origin <URL>`, `git push -u origin main`).

검증이 실패하면 LLM은 생성물을 고치지 않고 멈춰서 보고합니다. 템플릿 버그일 가능성이 높으니 이 레포에 이슈로 알려 주세요.

## 고정 스택

생성되는 프로젝트는 항상 아래 구성입니다.

- Kotlin, Jetpack Compose, Material 3
- Hilt (DI)
- Retrofit + OkHttp + kotlinx.serialization (네트워크)
- Room (로컬 DB), DataStore (설정)
- 멀티 모듈: `app`, `app-preview`, `core:*`, `data`, `domain`, `feature:sample`, `konsist`
- 테스트와 린트: Konsist, Roborazzi, detekt, ktlint
- 샘플 화면 `feature:sample`: API 호출, Room 캐시, DataStore 설정을 한 화면에서 보여줍니다.
- `app-preview`: 디자인 시스템 카탈로그 앱(debug 전용, release 빌드 없음)

정확한 버전은 `template/gradle/libs.versions.toml`에 있습니다.

## 선택 옵션

PRD의 `navigation`과 `ci`로 고릅니다.

| 키 | 값 | 설명 |
| --- | --- | --- |
| `navigation` | `nav2` | Navigation Compose |
| `navigation` | `nav3` (기본) | Navigation 3 |
| `ci` | `build-debug` | debug 빌드 workflow |
| `ci` | `build-release` | release 빌드 workflow (수동 실행, `release` environment) |
| `ci` | `test` | 테스트 workflow (`testStarter` 실행) |
| `ci` | `ui-diff` | UI 스크린샷 diff workflow |

`ci`는 쉼표로 여러 개를 고르거나 비울 수 있습니다. 비우면 `.github/`가 만들어지지 않습니다. 비공개 저장소에서는 GitHub Actions 실행 시간이 유료로 과금될 수 있으니 필요한 것만 켜세요.

## 템플릿 관리자용

레포 구조는 다음과 같습니다.

- `template/`: 실제로 빌드되는 Android 프로젝트 (패키지 `com.example.starter`, 이름 `Starter` 기준)
- `variants/`: `template/` 위에 덮어쓰는 파일들 (`navigation/nav2`, `navigation/nav3`, `ci/*`)
- `scripts/`: `generate.py`(복사, 치환, variant 적용), `verify.py`(검증), `tests/`, `fixtures/`

개발 루프는 이렇습니다. 템플릿을 고친 뒤 개발용 PRD로 생성하고 검증합니다.

```bash
python3 scripts/generate.py --prd scripts/fixtures/dev-nav3.prd.md --overwrite
python3 scripts/verify.py build/dev/nav3
```

`outputDir`은 빈 디렉터리이거나 깨끗한 git 저장소의 루트(GitHub에서 만들고 clone한 레포 등)여야 합니다. 기존 레포면 `chore/android-project-setup` 브랜치를 새로 만들어 커밋하고, 이름이 같은 파일(`README.md` 등)은 템플릿 파일로 바꿉니다. 빈 디렉터리에 만든 생성물 루트에는 `.starter-generated` 표식이 생기고, `--overwrite`는 이 표식이 있는 디렉터리만 지웁니다. 레포 안에서는 `build/` 아래에만 생성할 수 있습니다. 생성된 프로젝트에서 빠르게 확인할 때는 `./gradlew testStarter`(유닛 테스트, 계측 테스트 컴파일, Konsist, `build-logic`의 `ModuleRulesTest`, detekt, ktlint), 마무리 게이트는 `./gradlew verifyStarter`(여기에 debug/release 빌드와 스크린샷 기록 추가)입니다.

스크립트 단위 테스트는 다음과 같이 실행합니다.

```bash
python3 -m unittest discover -s scripts/tests
```

릴리스는 `main`에 머지하면 `.github/workflows/release.yml`이 자동으로 만듭니다. 태그는 `vYYYY.MM.DD.NN`(KST 날짜와 그날의 회차, 예: `v2026.11.17.01`)이고 GitHub Release 노트는 자동 생성됩니다. git 태그 이름에 `:`를 쓸 수 없어서 회차 앞도 `.`로 구분합니다. `develop` 대상 PR의 CI는 생성물의 `assembleDebug`만 확인하고, `main` 대상 PR에서 `verify.py` 전체를 돌립니다.

`AGENTS.md`는 LLM이 따라야 할 전체 절차이고 `CLAUDE.md`는 이를 참조합니다. 절차를 바꿀 때는 `AGENTS.md`만 고치세요.

## 라이선스

Apache-2.0. 자세한 내용은 [LICENSE](LICENSE)를 참고하세요.
