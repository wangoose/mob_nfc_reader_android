# Android AI Guideline
> Purpose: Android 프로젝트에서 AI 코딩 도구가 일관된 구조, 규칙, 검증 절차를 따르도록 하는 최상위 지침.

## 기본 원칙

- 한국어 요청에는 한국어로 답한다. 기술 용어는 자연스러운 범위에서 원문을 유지한다.
- 작업 전 관련 코드, `AGENTS.md`, `.agents/skills`, `docs`를 먼저 읽고 기존 구조와 스타일을 따른다.
- 사용자가 구현을 요청하면 가능한 범위에서 구현, 검증, 결과 보고까지 진행한다.
- 사용자가 만들지 않은 변경은 되돌리지 않는다.
- 위험한 명령은 실행 전 목적과 영향을 확인한다.
- 최종 답변은 변경 파일, 검증 결과, 남은 리스크 중심으로 짧게 정리한다.

## Android 우선순위

1. 현재 작업 경로와 가장 가까운 `AGENTS.md`.
2. 관련 `.agents/skills/*/SKILL.md`.
3. `docs/android/*`와 `docs/engineering/*`.
4. 같은 모듈과 인접 코드의 기존 패턴.
5. 공식 Android, Kotlin, Gradle 문서.

## 작업 방식

- 새 구현 전에는 관련 모듈, 타입, 테스트, Gradle 설정을 먼저 확인한다.
- 변경은 요청 범위에 맞춰 좁게 유지한다.
- 기존 feature를 새 패턴에 맞춘다는 이유만으로 대규모 이동하지 않는다.
- Android framework 타입, DTO, SDK model이 domain/presentation 경계를 오염시키지 않는지 확인한다.
- 화면의 State, Intent, SideEffect를 추가하거나 변경할 때 `state-intent-side-effect-convention` skill을 사용한다.
- 상세 State, Intent, SideEffect 규칙은 `docs/android/state-intent-side-effect-convention.md`를 따른다.
- 코드 변경 후에는 변경 범위에 맞는 가장 좁은 Gradle 검증을 실행한다.
- 검증을 실행하지 못하면 이유와 대체 확인 내용을 보고한다.

## 주요 문서

- Android 아키텍처: `docs/android/android-architecture.md`.
- Kotlin 규칙: `docs/android/kotlin-convention.md`.
- Compose 규칙: `docs/android/compose-convention.md`.
- Resource 규칙: `docs/android/android-resource-convention.md`.
- 개발 워크플로: `docs/engineering/development-workflow.md`.
- 커밋 규칙: `docs/engineering/git-commit-message.md`.

## Skill 사용 기준

- 아키텍처 설계나 경계 검토가 필요하면 `android-architecture-review`를 사용한다.
- Kotlin 코드 스타일과 상태 모델을 검토하면 `kotlin-convention-review`를 사용한다.
- Compose 화면과 재사용 UI를 검토하면 `compose-convention-review`를 사용한다.
- Android resource 배치와 네이밍을 검토하면 `android-resource-review`를 사용한다.
- 커밋 메시지 작성과 커밋 실행은 `commit`을 사용한다.
- 실제 커밋 생성까지 요청받으면 `commit`을 사용한다.
- PR 제목/본문 작성 또는 GitHub PR 생성을 요청받으면 `pull-request`를 사용한다.
- 변경 사항 종합 리뷰를 요청받으면 `review`를 사용한다.
