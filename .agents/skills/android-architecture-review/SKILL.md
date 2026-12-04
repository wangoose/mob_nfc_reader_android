---
name: android-architecture-review
description: Review Android changes for module boundaries, dependency direction, and data/domain/presentation responsibility separation.
---

# Android Architecture Review
> Purpose: Android 변경 사항이 모듈 경계, 의존성 방향, data/domain/presentation 책임을 지키는지 검토한다.

## 사용 시점

- 새 feature, module, navigation, repository, use case를 추가하거나 변경할 때.
- presentation, domain, data 경계가 애매한 변경을 검토할 때.
- Gradle module dependency가 바뀔 때.

## 절차

1. `AGENTS.md`를 읽는다.
2. `docs/android/android-architecture.md`를 읽는다.
3. 변경 diff와 관련 module build file을 확인한다.
4. 다음 항목을 중심으로 리뷰한다.
   - 의존성 방향이 올바른가.
   - feature가 다른 feature의 `impl`에 직접 의존하지 않는가.
   - domain에 Android framework, DTO, SDK model이 들어오지 않았는가.
   - ViewModel이 network/socket/database 세부 구현을 직접 다루지 않는가.
   - 새 dependency가 version catalog와 convention plugin 규칙을 따르는가.

## 출력 형식

- 문제를 severity 순서로 정리한다.
- 각 문제는 파일/라인 근거, 영향, 수정 방향을 포함한다.
- 문제가 없으면 "아키텍처 관점의 blocker는 확인되지 않았습니다."라고 보고하고 남은 검증 리스크를 적는다.
