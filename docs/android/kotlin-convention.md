# Kotlin Convention
> Purpose: Android Kotlin 코드의 명확성, 불변성, 타입 안정성, 오류 처리 기준을 정리한다.

## 기본 원칙

- 간결함보다 명확함을 우선한다.
- 불변성을 기본값으로 둔다.
- 타입 시스템으로 표현할 수 있는 상태는 문자열, nullable, boolean 조합으로 숨기지 않는다.
- 같은 파일과 같은 모듈의 기존 스타일을 우선 따른다.
- 단일 사용처를 위해 과한 abstraction을 만들지 않는다.

## 기본 포맷 규칙

- 들여쓰기는 공백 2칸을 사용한다.
- 파일 끝에는 항상 newline을 둔다.
- trailing whitespace는 허용하지 않는다.
- trailing comma는 선언부와 호출부 모두 허용한다.
- 사용하지 않는 import는 남기지 않는다.

## 패키지와 모듈 네이밍

- 패키지명은 모두 소문자로 작성한다.
- package name에는 underscore를 사용하지 않는다.
- module namespace는 모듈 역할과 일치시킨다.

Good.

```kotlin
package com.company.domain
```

Bad.

```kotlin
package com.company.domain_module
```

## 타입 네이밍

- Class, Interface, Object는 `PascalCase`.
- Function, Property, Parameter는 `camelCase`.
- Constant는 `UPPER_SNAKE_CASE`.
- sealed 하위 타입은 상태나 결과 의미가 드러나게 이름 짓는다.

## 파일 구성

- 파일은 한 가지 책임만 가진다.
- 상태 모델은 `model/` 또는 feature의 `contract/` 패키지에 분리한다.
- 작은 private helper나 같은 화면에만 종속된 private composable은 같은 파일에 둘 수 있다.
- 새 구조를 만들기 위해 기존 파일을 불필요하게 이동하지 않는다.

## Visibility

- 기본값은 `private` 또는 `internal`이다.
- 다른 모듈이 직접 참조해야 하는 타입만 `public`으로 노출한다.
- public API는 호출자가 알아야 하는 최소 계약만 드러낸다.

## 불변성과 상태

- 특별한 이유가 없으면 `var`보다 `val`을 사용한다.
- 데이터 전달 모델은 immutable하게 유지한다.
- 상태 변경은 기존 값을 변경하지 말고 `copy()`로 새 값을 만든다.
- 닫힌 집합 표현은 `sealed interface`를 기본으로 사용한다.
- Compose state의 리스트/맵은 immutable collection을 우선한다.

Good.

```kotlin
data class User(
  val id: String,
  val name: String,
  val email: String,
)
```

Bad.

```kotlin
data class User(
  var name: String,
  var email: String,
)
```

## Nullability

- nullable은 진짜 null 상태가 도메인적으로 의미 있을 때만 사용한다.
- `!!`는 금지에 가깝게 취급하고, 꼭 필요한 경우 근거가 명확해야 한다.
- nullable 처리 분기는 호출 경계에서 빠르게 끝낸다.
- null이 실패나 상태를 의미한다면 sealed type, `Result`, 명시적 state 사용을 검토한다.

## Data / Value Class

- 값 전달이 주 목적이면 `data class`를 사용한다.
- primitive나 `String`만으로 의미가 불분명한 domain 값은 `@JvmInline value class`를 고려한다.
- value class의 validation은 생성 시점에 끝내고, 메시지는 원인을 알 수 있게 작성한다.
- Android framework 타입, DTO, SDK model을 domain value object에 섞지 않는다.

## Sealed Interface

- 닫힌 상태, intent, side effect, use case result는 `sealed interface`로 표현한다.
- 분기 처리는 `when` expression으로 exhaustiveness를 얻는다.
- boolean 여러 개로 상호 배타 상태를 표현하지 않는다.

Good.

```kotlin
sealed interface ScanResult {
  data class Success(val barcode: String) : ScanResult
  data object InvalidFormat : ScanResult
}
```

Bad.

```kotlin
data class ScanState(
  val success: Boolean,
  val invalidFormat: Boolean,
  val barcode: String?,
)
```

## 함수 작성 규칙

- 짧고 명확한 단일 표현식 함수는 expression body를 우선한다.
- 여러 단계 로직, early return, 예외 처리, 주석이 필요한 로직은 block body를 사용한다.
- `when`은 가능하면 expression으로 사용해 누락 분기를 줄인다.
- 함수는 한 가지 의도를 가져야 한다.

## Flow / Coroutine 규칙

- 상태 스트림은 `MutableStateFlow`로 관리하고 외부에는 `StateFlow`로 노출한다.
- 일회성 UI 이벤트는 `Channel`과 `receiveAsFlow()` 조합을 사용한다.
- 상태 변경은 가능하면 `update { ... }`를 우선 사용한다.
- coroutine은 structured concurrency를 따른다.
- `GlobalScope`는 사용하지 않는다.
- `CancellationException`은 삼키지 않는다.
- 독립 실패가 허용되는 병렬 작업에만 `supervisorScope`를 사용한다.

## Scope Function 규칙

- scope function은 목적이 분명할 때만 사용한다.
- `let`은 nullable 처리나 값 변환에 사용한다.
- `apply`는 객체 설정에 사용한다.
- `also`는 logging 같은 부수 효과에 사용한다.
- `run`은 receiver 기반 계산 결과 반환에 사용한다.
- scope function 중첩은 피한다.

## Extension Function 규칙

- 확장 함수는 실제로 재사용될 때만 만든다.
- domain 의미가 있는 변환이나 경계 변환에 우선 사용한다.
- 너무 넓은 타입의 generic extension으로 namespace를 오염시키지 않는다.
- feature 내부에서만 쓰는 extension은 `private`으로 둔다.

## Collection 처리 규칙

- collection chain은 읽기 쉬운 순서로 작성한다.
- filtering, sorting, mapping이 길어지면 중간 이름을 부여한다.
- 매우 큰 collection이나 lazy evaluation이 필요한 경우에만 `Sequence`를 검토한다.
- mutable collection은 builder 내부나 국소적인 성능 최적화가 필요한 경우로 제한한다.

## 예외와 에러 처리

- 조용히 실패시키지 않는다.
- 사용자 액션과 연결된 실패는 state 또는 side effect로 UI에 전달한다.
- logging만 하고 삼키는 코드는 지양한다.
- `require`는 caller 입력 전제 검증에 사용한다.
- `check`는 객체 상태나 내부 invariant 검증에 사용한다.
- 예상 가능한 실패는 nullable, sealed result, Kotlin `Result` 등 명시적 표현을 검토한다.
- 예외를 control flow로 남용하지 않는다.

## 주석

- 주석은 "무엇"보다 "왜"를 설명할 때만 추가한다.
- 코드가 설명할 수 있는 내용은 이름과 구조로 표현한다.
- 임시 주석, 죽은 코드, 오래된 설명은 남기지 않는다.

## Anti-patterns

- `!!`로 nullable을 강제 unwrap.
- mutable property를 가진 data class.
- boolean 여러 개로 닫힌 상태 표현.
- `GlobalScope` 사용.
- `CancellationException` 삼키기.
- 중첩된 scope function.
- 예상 가능한 실패를 예외 control flow로 처리.
- 단일 사용처를 위한 extension, mapper, helper abstraction 추가.
- public으로 노출할 필요가 없는 타입을 public으로 유지.
- 기존 파일을 새 패턴에 맞춘다는 이유만으로 대규모 이동.

