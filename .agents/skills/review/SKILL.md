---
name: review
description: Review Android changes against DEEP.FINE AI guidelines with findings prioritized by bugs, regressions, and test gaps.
---

# Review
> Purpose: Android 변경 사항을 DEEP.FINE AI 가이드 기준으로 검토하고, 버그·회귀·테스트 공백·규칙 위반을 우선순위대로 보고한다.

## 사용 시점

- 사용자가 "리뷰", "PR 리뷰", "변경 검토", "커밋 전 확인"을 요청할 때.
- 코드 변경 후 architecture, Kotlin, Compose, resource, Gradle, 테스트 관점의 종합 점검이 필요할 때.

## Review Stance

- findings를 먼저 제시한다.
- 심각도 높은 문제부터 정렬한다.
- 파일과 line 근거를 포함한다.
- 취향성 의견보다 버그, 회귀, 테스트 누락, layer 경계 위반을 우선한다.
- 문제가 없으면 명확히 그렇게 말하고 남은 검증 공백을 적는다.

## 준비

1. `AGENTS.md`를 읽는다.
2. 관련 문서를 읽는다.
   - `docs/android/android-architecture.md`.
   - `docs/android/kotlin-convention.md`.
   - `docs/android/compose-convention.md`.
   - 화면의 State, Intent, SideEffect가 변경되었으면 `docs/android/state-intent-side-effect-convention.md`.
   - `docs/android/android-resource-convention.md`.
   - `docs/engineering/development-workflow.md`.
   - `docs/engineering/git-commit-message.md`.
3. `git status --short`로 변경 파일을 확인한다.
4. `git diff --staged`가 있으면 staged diff를 우선 검토한다.
5. staged diff가 없으면 `git diff`를 검토한다.
6. 필요하면 관련 테스트, build file, 인접 구현을 추가로 읽는다.

## 체크리스트

- Architecture.
  - 의존성 방향이 올바른가.
  - feature가 다른 feature의 `impl`에 직접 의존하지 않는가.
  - domain이 Android framework, DTO, SDK model에 의존하지 않는가.
  - ViewModel이 network/socket/database 세부 구현을 직접 다루지 않는가.

- Kotlin.
  - 불필요한 public API가 없는가.
  - nullable, mutable state, boolean 조합이 과하게 쓰이지 않았는가.
  - coroutine cancellation과 Flow 상태 노출이 안전한가.
  - 단일 사용처 abstraction이 과하지 않은가.

- Compose.
  - screen entry와 render composable 책임이 분리되었는가.
  - 하위 composable이 ViewModel을 직접 알지 않는가.
  - state hoisting, modifier, theme, stringResource 규칙을 따르는가.

- State / Intent / SideEffect.
  - 지속 상태와 일회성 명령이 각각 `UiState`와 `SideEffect`로 분리되었는가.
  - UI 입력이 `Intent`로 전달되고 callback과 Intent 네이밍 규칙을 따르는가.
  - mutable collection이 State에 직접 노출되지 않는가.
  - navigation, Snackbar, 권한 요청 등 일회성 동작이 SideEffect로 처리되는가.

- Resource / Gradle.
  - resource 이름과 위치가 사용 범위에 맞는가.
  - 사용자 노출 문자열이 resource로 관리되는가.
  - 새 dependency가 version catalog 또는 convention plugin 정책을 따르는가.

- Verification.
  - 변경된 동작을 검증하는 테스트가 있는가.
  - 변경 범위에 맞는 Gradle 검증이 실행되었는가.
  - 실행하지 못한 검증의 이유가 타당한가.

## 출력 형식

문제가 있는 경우.

```text
Findings
- [High] path/to/File.kt:42 - 문제 요약.
  영향: 어떤 버그나 회귀가 생기는지.
  수정: 어떤 방향으로 고쳐야 하는지.

Open Questions
- 확인이 필요한 제품/기술 결정.

Verification Gaps
- 실행되지 않은 검증과 남은 리스크.
```

문제가 없는 경우.

```text
Findings
- 확인된 blocker는 없습니다.

Verification Gaps
- <남은 검증 공백 또는 "없음">
```

## 주의사항

- 리뷰 중 관련 없는 변경을 수정하지 않는다.
- line number는 실제 파일을 읽어 확인한 뒤 제시한다.
- diff만으로 확신할 수 없으면 추정이라고 표시한다.
- 간단한 오타나 스타일은 실제 위험이 있을 때만 finding으로 올린다.
