---
name: state-intent-side-effect-convention
description: Apply the DEEP.FINE State, Intent, and SideEffect conventions when designing, implementing, or reviewing Android/Compose screens, ViewModels, UI state models, event callbacks, intents, and one-shot effects.
---

# State, Intent, SideEffect

화면의 State, Intent, SideEffect를 설계·구현·리뷰할 때 사용한다. 상세 네이밍과 예시는 [state-intent-side-effect-convention.md](../../docs/android/state-intent-side-effect-convention.md)를 기준으로 한다.

## 적용 절차

1. 대상 저장소의 가장 가까운 `AGENTS.md`와 관련 Compose/Kotlin 문서를 먼저 읽는다.
2. 변경된 화면, ViewModel, `UiState`, `Intent`, `SideEffect`, UI callback, 테스트를 확인한다.
3. 아래의 State → Intent → SideEffect 흐름으로 책임을 분리한다.
4. 신규 구현이면 구현 후 관련 테스트와 좁은 범위의 Gradle 검증을 실행한다.
5. 리뷰이면 findings를 버그·회귀·규칙 위반·테스트 공백의 심각도 순으로 보고한다.

## 신규 기능 개발

- 화면에 계속 표시되거나 유지되어야 하는 값은 `data class UiState`에 둔다.
- State의 리스트와 맵은 `ImmutableList`, `ImmutableMap`, `persistentListOf`, `persistentMapOf`를 사용한다.
- UI callback은 `on<대상><이벤트>` lower camel case로 작성한다.
- UI와 시스템의 입력은 `sealed interface Intent`로 ViewModel에 전달한다.
- UI에서는 유효성 판단, 분기, navigation, Snackbar 같은 비즈니스·일회성 동작을 직접 수행하지 않는다.
- 값의 변경은 `Changed`와 변경된 값을 사용하고, 의미 있는 동작 요청은 `Requested`를 우선한다.
- Intent 처리 결과로 한 번만 수행할 navigation, Snackbar, 권한 요청, 외부 Activity 실행 등은 `SideEffect`로 발행한다.
- SideEffect 이름은 `Navigate`, `Show`, `Dismiss`, `Request`, `Open`, `Launch`, `Copy`, `Share`, `Play` 등 명령형 prefix를 사용한다.
- `Started`, `Completed`, `Failed`는 기본적으로 Intent로 만들지 않고 State 또는 내부 처리 결과로 표현한다.

## 리뷰 체크리스트

- [ ] 지속 상태가 State에 있고 일회성 동작이 State에 저장되지 않았는가.
- [ ] State가 `data class`이며 mutable `List`, `MutableList`, `Map`, `MutableMap`을 직접 노출하지 않는가.
- [ ] UI 입력이 Intent로 전달되고 UI가 비즈니스 판단을 하지 않는가.
- [ ] UI callback이 `on<대상><이벤트>`, Intent가 `On<대상><이벤트>` 순서를 따르는가.
- [ ] 값 변경은 `Changed`, 선택은 `Selected`, 해제는 `Deselected`, 의미 중심 요청은 `Requested`를 사용하는가.
- [ ] UI 구현 세부사항이 아니라 업무 의미를 대상 이름에 반영했는가.
- [ ] navigation, Snackbar/Toast, 권한 요청, 외부 실행 등 일회성 명령이 SideEffect로 분리되었는가.
- [ ] SideEffect를 재수집하거나 recomposition마다 반복 실행할 위험이 없는가.
- [ ] 변경된 Intent 처리와 SideEffect 발행에 대한 테스트가 있는가.

## 리뷰 결과 형식

문제가 있으면 다음 형식으로 작성한다.

```text
Findings
- [High|Medium|Low] path/to/File.kt:42 - 문제 요약.
  영향: 발생 가능한 버그, 회귀 또는 유지보수 문제.
  수정: 권장 수정 방향.

Verification Gaps
- 실행하지 못한 검증과 남은 리스크.
```

문제가 없으면 다음과 같이 보고한다.

```text
Findings
- State, Intent, SideEffect 규칙 관점의 blocker는 확인되지 않았습니다.

Verification Gaps
- 없음 또는 실행하지 못한 검증.
```

## 주의사항

- 기존 변경을 새 규칙에 맞춘다는 이유만으로 관련 없는 코드를 수정하지 않는다.
- 규칙과 실제 제품 요구가 충돌하면 임의로 이름을 바꾸지 말고 충돌 지점과 대안을 보고한다.
- 확신할 수 없는 경우 문서의 예시를 기계적으로 적용하지 말고 이벤트의 방향, 지속성, 일회성 여부를 먼저 판단한다.
