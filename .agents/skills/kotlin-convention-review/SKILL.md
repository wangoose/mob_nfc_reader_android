---
name: kotlin-convention-review
description: Review Kotlin code for clarity, immutability, visibility, coroutine usage, state modeling, and error handling conventions.
---

# Kotlin Convention Review
> Purpose: Kotlin 코드가 프로젝트의 명확성, 불변성, visibility, coroutine, 오류 처리 규칙을 따르는지 검토한다.

## 사용 시점

- Kotlin source를 추가하거나 수정한 뒤.
- 상태 모델, sealed type, coroutine/Flow, mapper, extension function을 변경할 때.

## 절차

1. `AGENTS.md`를 읽는다.
2. `docs/android/kotlin-convention.md`를 읽는다.
3. 변경된 Kotlin 파일과 주변 코드를 확인한다.
4. 다음 항목을 중심으로 리뷰한다.
   - 불필요한 public API가 없는가.
   - mutable state와 nullable이 필요한 경우에만 쓰였는가.
   - 닫힌 상태를 boolean 조합 대신 sealed type으로 표현했는가.
   - `GlobalScope`, `!!`, 중첩 scope function, 예외 control flow가 없는가.
   - 단일 사용처를 위한 과한 abstraction이 없는가.

## 출력 형식

- 문제를 severity 순서로 정리한다.
- 각 문제는 파일/라인 근거, 영향, 수정 방향을 포함한다.
- 문제가 없으면 "Kotlin convention 관점의 blocker는 확인되지 않았습니다."라고 보고한다.
