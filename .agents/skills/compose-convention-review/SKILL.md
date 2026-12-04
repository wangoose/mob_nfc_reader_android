---
name: compose-convention-review
description: Review Compose screens and reusable UI for state hoisting, ViewModel boundaries, previews, and theme conventions.
---

# Compose Convention Review
> Purpose: Compose 화면과 재사용 UI가 state hoisting, ViewModel 경계, preview, theme 규칙을 따르는지 검토한다.

## 사용 시점

- Compose screen, component, theme, preview를 추가하거나 수정한 뒤.
- ViewModel과 UI state/event 연결 방식을 바꿀 때.

## 절차

1. `AGENTS.md`를 읽는다.
2. `docs/android/compose-convention.md`를 읽는다.
3. State, Intent, SideEffect가 관련되면 `docs/android/state-intent-side-effect-convention.md`와 `state-intent-side-effect-convention` skill을 읽는다.
4. 변경된 Compose 파일과 관련 ViewModel/State/Intent를 확인한다.
5. 다음 항목을 중심으로 리뷰한다.
   - screen entry와 render composable의 책임이 분리되었는가.
   - 하위 composable이 ViewModel을 직접 알지 않는가.
   - state는 hoist되고 callback은 UI event 중심으로 전달되는가.
   - `collectAsStateWithLifecycle()`과 `LaunchedEffect` key가 적절한가.
   - theme, stringResource, modifier, preview 규칙을 따르는가.
   - UI 입력이 Intent로 전달되고 일회성 동작이 SideEffect로 분리되었는가.

## 출력 형식

- 문제를 severity 순서로 정리한다.
- 각 문제는 파일/라인 근거, 영향, 수정 방향을 포함한다.
- 문제가 없으면 "Compose convention 관점의 blocker는 확인되지 않았습니다."라고 보고한다.
