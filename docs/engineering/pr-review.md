# Pull Request Review Guideline
> Purpose: Android PR을 만들거나 리뷰할 때 확인할 품질 기준을 정리한다.

## PR 작성 기준

- 전체 변경 범위를 기준으로 summary를 작성한다.
- commit 하나만 보지 말고 base branch 대비 diff를 확인한다.
- 변경 이유보다 실제 변경 내용을 먼저 설명한다.
- 테스트 계획에는 실행한 명령과 결과를 적는다.
- 실행하지 못한 검증은 이유를 명시한다.

## Review 기준

- 버그, 회귀, 누락된 테스트, layer 경계 위반을 우선 확인한다.
- severity가 높은 문제부터 제시한다.
- 파일과 line을 근거로 남긴다.
- 취향성 스타일 변경은 프로젝트 규칙 위반이 아닌 한 blocker로 다루지 않는다.

## Android 체크리스트

- feature가 다른 feature의 `impl`에 직접 의존하지 않는가.
- domain이 Android framework, DTO, SDK model에 의존하지 않는가.
- ViewModel이 network/socket/database 세부 구현을 직접 다루지 않는가.
- Compose 하위 component가 ViewModel을 직접 알지 않는가.
- 사용자 노출 문자열이 resource로 관리되는가.
- 새 dependency가 version catalog 또는 convention plugin 규칙을 따르는가.
- 변경 범위에 맞는 Gradle 검증이 실행되었는가.

