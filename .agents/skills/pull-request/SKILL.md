---
name: pull-request
description: Draft DEEP.FINE Android pull request titles and bodies from branch diffs and create GitHub PRs when explicitly requested.
---

# Pull Request
> Purpose: Android 변경 브랜치의 전체 diff를 분석해 DEEP.FINE 기준의 PR 제목과 본문을 작성하고, 사용자가 요청한 경우 GitHub PR 생성까지 수행한다.

## 사용 시점

- 사용자가 "PR 만들어", "pull request", "PR 본문 작성", "PR 올려줘", "create PR"을 요청할 때.
- merge request 성격의 요약, 테스트 계획, 변경 범위 정리가 필요할 때.

## 기본 원칙

- PR summary는 현재 branch의 전체 변경 범위를 기준으로 작성한다.
- 마지막 commit 하나만 보고 작성하지 않는다.
- push, rebase, PR 생성은 사용자가 명시적으로 요청했을 때만 실행한다.
- uncommitted change가 있으면 먼저 사용자에게 처리 방식을 확인한다.
- force push가 필요한 경우 `--force-with-lease`만 사용하고, 위험을 보고한다.

## Workflow

1. `git status --short`로 작업 트리 상태를 확인한다.
2. `git branch --show-current`와 `git branch -vv`로 현재 branch와 upstream을 확인한다.
3. base branch가 사용자 요청에 있으면 그 값을 사용한다.
4. base branch가 없으면 `origin/HEAD`, `main`, `master`, `develop` 순서로 추정하되 불확실하면 확인한다.
5. uncommitted change가 있으면 commit, stash, 제외 중 무엇을 할지 확인한다.
6. 사용자가 rebase를 요청한 경우에만 `git fetch` 후 rebase를 수행한다.
7. 다음 정보를 기준으로 전체 변경을 분석한다.
   - `git log <base>..HEAD --oneline`.
   - `git diff <base>...HEAD --stat`.
   - `git diff <base>...HEAD`.
8. PR 제목과 본문을 작성한다.
9. 사용자가 PR 생성까지 요청하면 push 후 `gh pr create`를 실행한다.

## PR Title

- 70자 이내로 작성한다.
- 결과 중심으로 작성한다.
- branch name을 반복하지 않는다.
- Android module 또는 feature area가 명확하면 제목에 반영한다.
- 커밋 메시지 type/scope를 그대로 강제하지 않는다.

## PR Body

기본 형식.

```markdown
## Summary
- <전체 변경 요약>

## Changes
- <주요 변경 묶음>

## Test Plan
- [x] <실행한 검증>
- [ ] <실행하지 못한 검증과 이유>
```

작성 기준.

- `Summary`는 전체 변경을 1-3개 bullet로 압축한다.
- `Changes`는 파일 나열보다 behavior, module, layer 단위로 묶는다.
- `Test Plan`에는 실제 실행한 명령과 결과를 적는다.
- 실행하지 못한 검증은 unchecked item으로 남기고 이유를 쓴다.

## GitHub PR 생성

사용자가 생성까지 요청한 경우에만 실행한다.

```bash
gh pr create --title "<title>" --base <base-branch> --body-file <body-file>
```

`--body`에 긴 heredoc을 직접 넣기보다 임시 body file을 사용한다.

## 주의사항

- conflict가 발생하면 자동 해결하지 않고 파일 목록과 상태를 보고한다.
- PR 생성 전에 remote URL과 repository owner/name을 확인한다.
- `gh` 인증 실패 시 에러를 보고하고 PR 제목/본문은 그대로 제공한다.
- CI, review template, issue key 요구사항이 repo에 있으면 해당 형식을 우선한다.
