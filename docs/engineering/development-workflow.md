# Development Workflow
> Purpose: Android 프로젝트에서 AI와 함께 기능 구현, 검증, 리뷰를 진행하는 기본 흐름을 정리한다.

## 적용 기준

이 workflow는 여러 파일을 변경하거나 설계 판단이 필요한 작업에 적용한다. 단순 typo, 문서 한 줄 수정, 명백한 설정 변경은 필요한 단계만 축소해도 된다.

## Workflow

1. Research.
   - 관련 모듈, 기존 구현, 테스트, Gradle 설정을 먼저 읽는다.
   - 라이브러리나 Android API 동작이 중요하면 공식 문서를 확인한다.
   - 이미 프로젝트에 있는 helper, convention plugin, component를 우선 재사용한다.

2. Plan.
   - 변경 대상과 성공 기준을 짧게 정리한다.
   - layer 경계, module dependency, migration 필요 여부를 확인한다.
   - 불확실한 제품 의도는 구현 전에 질문한다.

3. Implement.
   - 요청 범위에 맞춰 좁게 수정한다.
   - 기존 style, package, naming, test pattern을 따른다.
   - unrelated refactor는 하지 않는다.

4. Verify.
   - 변경 범위에 맞는 가장 좁은 검증을 실행한다.
   - 코드 변경이 있으면 module test, assemble, formatter check 중 적절한 명령을 실행한다.
   - 실패하면 실제 에러를 읽고 원인을 확인한 뒤 수정한다.

5. Review.
   - architecture, Kotlin, Compose, resource, commit 규칙 위반이 없는지 확인한다.
   - 사용자 변경이나 관련 없는 dirty worktree를 되돌리지 않는다.

6. Commit.
   - 한 커밋은 한 논리적 변경만 담는다.
   - 커밋 메시지는 `git-commit-message.md`의 DEEP.FINE 규칙을 따른다.

## Verification 예시

```bash
./gradlew spotlessCheck
./gradlew :domain:test
./gradlew :presentation:<feature>:impl:test
./gradlew :app:assembleDebug
```

문서만 변경했다면 markdown 검토와 관련 키워드 검색으로 충분할 수 있다.

## Anti-patterns

- 관련 코드와 문서를 읽지 않고 바로 구현.
- 사용자 요청보다 넓은 구조 변경.
- 테스트나 빌드 없이 완료 보고.
- 에러 메시지를 읽지 않고 흔한 수정부터 적용.
- 여러 논리 변경을 하나의 커밋에 누적.

