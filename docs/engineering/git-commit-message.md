# Git Commit Message Guideline
> Purpose: DEEP.FINE Android 프로젝트에서 일관된 커밋 메시지를 작성하기 위한 규칙.

## 기본 형식

```text
<type>($<scope>): <summary>

<optional body>
```

## Type

- `feat`: 사용자에게 제공되는 새 기능 또는 기능 추가.
- `fix`: 버그 수정 또는 잘못된 동작 교정.
- `refactor`: 외부 동작 변경 없이 내부 구조 개선.
- `chore`: 코드 정리, 파일 이동, rename, 공통화, `.gitignore`, 단순 유지보수.
- `update`: project setting, SDK, AGP, Gradle, library, dependency, version 변경.

project configuration, SDK, AGP, Gradle, library, dependency, version이 주된 변경이면 `chore`보다 `update`를 우선한다.

## Scope

- scope는 반드시 `$`로 시작한다.
- scope는 변경의 주된 Android module 또는 feature area를 나타낸다.
- 명확한 module이나 feature area가 없으면 `$project`를 사용한다.
- snake_case를 우선 사용한다.

## Summary

- 변경 내용을 간결하고 구체적으로 쓴다.
- 무엇이 바뀌었는지 중심으로 작성한다.
- 기본은 영어로 작성한다.
- 한국어가 더 간결하거나 자연스러우면 한국어를 사용할 수 있다.
- technical term, class name, module name, API name이 필요한 경우를 제외하면 한 문장 안에서 영어와 한국어를 섞지 않는다.
- 마침표를 붙이지 않는다.

## Body

- 상세 설명은 의미 있는 맥락이 있을 때만 추가한다.
- 각 상세 설명 줄은 `-` prefix를 사용한다.
- 상세 설명은 한국어로 작성한다.
- 단순 변경에는 불필요한 상세 설명을 추가하지 않는다.

## AS-IS / TO-BE

`fix`와 `refactor` 커밋에서는 diff에서 전후가 명확하면 `AS-IS`와 `TO-BE`를 우선 사용한다.

```text
fix($login): 로그인 response 모델 수정

- AS-IS: 서버 응답 스펙 변경으로 직렬화 오류 발생
- TO-BE: parameter nullable 및 기본값 처리를 추가하여 정상 파싱 가능하도록 수정
```

## 예시

```text
feat($main): 메인 화면 UI 구현

- 메인 화면 기본 레이아웃 추가
- 사용자 상태 표시 UI 구현
```

```text
refactor($datastore): DataStore 로직 구조 개선

- AS-IS: 여러 클래스에서 설정 값을 직접 조회
- TO-BE: Repository를 통해 공통으로 불러올 수 있도록 로직 개선
- 중복 로직 제거
```

```text
chore($presentation): 공통 UI 유틸 패키지 정리

- 공통 확장 함수 패키지 이동
- 공통 Composable 함수 패키지 정리
- 커밋 불필요 파일 .gitignore 등록
```

```text
update($project): AGP 및 Gradle 버전 업데이트

- Android Gradle Plugin 버전 상향(9.2.0 -> 9.2.1)
- Gradle 버전 상향(9.4.1 -> 9.5.1)
```

## Commit 작성 절차

1. diff에서 실제 변경을 확인한다.
2. 가장 적합한 type을 고른다.
3. 주된 module 또는 feature area를 scope로 정한다.
4. summary는 변경 결과 중심으로 작성한다.
5. 필요한 경우에만 body를 추가한다.

