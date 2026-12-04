---
name: commit
description: Create DEEP.FINE Android commit messages from the current diff and commit changes when explicitly requested.
---

# Commit
> Purpose: 현재 변경 사항을 분석해 DEEP.FINE Android 규칙에 맞는 커밋 메시지를 만들고, 사용자가 요청한 경우 `git commit`까지 수행한다.

## 사용 시점

- 사용자가 커밋 메시지만 요청할 때.
- 사용자가 "커밋해줘", "commit", "커밋 메시지 만들고 커밋", `--amend`, `--push`, `--no-verify`를 요청할 때.
- 변경 사항을 한 커밋 단위로 정리해야 할 때.
- staged 또는 unstaged diff를 바탕으로 메시지 초안을 만들 때.

## 옵션

- `--amend`: 사용자가 기존 마지막 커밋을 수정하려고 명시한 경우에만 사용한다.
- `--push`: 커밋 성공 후 원격 저장소로 푸시해야 할 때만 사용한다.
- `--no-verify`: pre-commit hook을 건너뛰어야 한다고 사용자가 명시한 경우에만 사용한다.
- 옵션이 없으면 새 커밋을 만든다.

## 기본 원칙

- `docs/engineering/git-commit-message.md`를 단일 기준으로 따른다.
- 실제 diff에 있는 변경만 커밋 메시지에 반영한다.
- 한 커밋은 한 논리적 변경만 담는다.
- 사용자가 만들지 않은 변경을 되돌리지 않는다.
- 변경 의도가 불명확하거나 여러 커밋으로 나누는 것이 명확하면 커밋 전에 사용자에게 확인한다.

## Workflow

1. `git status --short`로 변경 파일을 확인한다.
2. `git diff --staged`를 먼저 확인한다.
3. staged diff가 없으면 `git diff`를 확인한다.
4. staged 변경이 없고 사용자가 커밋을 요청했다면 현재 변경을 stage할지 확인한다. 단, 변경 범위가 모두 현재 요청과 연결되는 것이 명확하면 stage 후 진행할 수 있다.
5. 변경의 type, scope, summary를 정한다.
6. 필요한 경우에만 한국어 body를 추가한다.
7. 커밋 메시지를 사용자에게 보여준다.
8. 사용자가 커밋 실행까지 요청했다면 `git commit`을 수행한다.
9. `--amend`, `--no-verify`, `--push` 옵션은 사용자가 명시한 경우에만 적용한다.
10. `--push`가 있으면 commit 성공 후 현재 branch와 upstream을 확인하고 push한다.
11. 커밋 실행을 요청하지 않은 경우에는 메시지만 출력한다.

## Commit Message Rules

```text
<type>($<scope>): <summary>

- <optional detail>
```

Types.

- `feat`: 사용자 기능 추가.
- `fix`: 버그 수정.
- `refactor`: 외부 동작 변경 없는 내부 구조 개선.
- `chore`: 정리, 이동, rename, 공통화, `.gitignore`, 유지보수.
- `update`: project setting, SDK, AGP, Gradle, library, dependency, version 변경.

Scope.

- scope는 반드시 `$`로 시작한다.
- 주된 Android module 또는 feature area를 사용한다.
- 명확한 module이나 feature area가 없으면 `$project`를 사용한다.
- dependency, Gradle, SDK, AGP 변경은 보통 `$project`를 사용한다.

Body.

- 상세 설명은 필요한 경우만 작성한다.
- 상세 설명은 한국어로 작성하고 각 줄은 `-`로 시작한다.
- `fix`, `refactor`에서 전후가 명확하면 `AS-IS`, `TO-BE`를 사용한다.

## 출력 형식

커밋을 실행하지 않는 경우.

```text
<commit message>
```

커밋을 실행한 경우.

- commit SHA.
- 전체 commit message.
- 변경 파일 요약.
- push 요청이 있었다면 push 결과.

## 주의사항

- 아무 변경이 없으면 커밋하지 않고 변경 없음으로 보고한다.
- untracked file이 많거나 관련성이 불명확하면 stage 전에 확인한다.
- pre-commit hook 실패 시 실제 에러를 보고하고 추측으로 우회하지 않는다.
- `--no-verify`는 사용자가 명시한 경우에만 사용한다.
