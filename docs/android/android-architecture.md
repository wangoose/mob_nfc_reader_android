# Android Architecture Guideline
> Purpose: Android 프로젝트의 모듈 경계, 의존성 방향, 화면 아키텍처, data/domain/presentation 책임을 정리한다.

## 핵심 원칙

- 의존성 방향은 바깥에서 안쪽으로 흐른다.
- UI는 상태를 렌더링하고 intent를 전달한다.
- ViewModel은 상태 조합과 화면 로직을 담당한다.
- domain은 비즈니스 계약과 use case를 가진다.
- data는 외부 데이터 소스와 domain 계약 사이를 연결한다.
- app은 구현 모듈을 조립하는 composition root 역할을 한다.

## 권장 모듈 구조

```text
app
domain
data
  ├─ <source>:api
  └─ <source>:impl
navigator
presentation
  ├─ scheme
  ├─ <feature>:api
  └─ <feature>:impl
```

프로젝트 규모가 작으면 모든 계층을 처음부터 분리하지 않아도 된다. 다만 한 번 분리한 뒤에는 `api`와 `impl`, `domain`과 `data`, `presentation` 경계를 지킨다.

## 모듈 책임

### app

- Android application entry.
- flavor/build type 정의.
- 최종 구현 모듈 조립.
- 앱 전역 manifest와 app-level resource 소유.

### presentation

- 공통 Compose theme와 UI foundation.
- 여러 feature가 공유하는 UI asset, component, extension.
- 화면 rendering과 사용자 intent 전달.

### presentation:<feature>:api

- 외부 feature가 알아야 하는 최소 계약만 공개.
- `NavKey`, 공개 model, 외부 진입 contract.
- Screen, ViewModel, 내부 route helper는 포함하지 않는다.

### presentation:<feature>:impl

- 실제 화면 UI, ViewModel, State, Intent, SideEffect.
- feature DI module.
- navigation entry builder 등록.

### navigator

- navigation abstraction.
- 화면 간 이동, result 전달, back stack 관련 공통 도구.

### domain

- entity/model.
- repository interface.
- use case.
- Android framework, DTO, SDK model, database entity에 의존하지 않는다.

### data

- repository 구현.
- data source 조립.
- domain interface 구현.
- DTO, SDK model, local entity를 domain model로 변환.

### data:<source>:api

- 외부 data layer가 참조할 contract.
- datasource interface, DTO, event model contract.
- 구현체, client 생성, Android context 접근은 포함하지 않는다.

### data:<source>:impl

- 실제 network, database, SDK 구현.
- Ktor, Room, Android framework 같은 세부 의존 보유.
- `data:<source>:api` contract 구현체를 DI로 제공.

## 의존성 규칙

- `app -> implementation modules`.
- `presentation:<feature>:impl -> presentation, navigator, domain`.
- `presentation:<feature>:impl -> presentation:<feature>:api`.
- `data -> domain + data:*:api`.
- `data:*:impl -> data:*:api`.
- `domain`은 어떤 구현 모듈도 참조하지 않는다.
- feature끼리는 가능하면 `api`를 통해서만 연결한다.

Good.

```kotlin
dependencies {
  implementation(projects.domain)
  implementation(projects.navigator)
  implementation(projects.presentation)
  implementation(projects.presentation.selection.api)
}
```

Bad.

```kotlin
dependencies {
  implementation(projects.presentation.selection.impl)
  implementation(projects.data.network.impl)
}
```

## Feature 추가 규칙

- 새 화면 단위 기능은 `presentation/<feature>/api`, `presentation/<feature>/impl` 구조를 기본으로 만든다.
- 외부에서 진입 가능한 화면이면 `api`에 `NavKey`를 둔다.
- feature 화면 등록은 `impl/di/<Feature>Module.kt`에서 처리한다.
- 공통 로직이 아니라면 처음부터 shared module로 올리지 않는다.
- 작은 feature는 `contract` 패키지 없이 가까운 위치에 State, Intent, SideEffect를 둘 수 있다.
- 새 구조를 만들기 위해 기존 feature를 불필요하게 이동하지 않는다.

권장 파일 구성.

```text
presentation/<feature>/impl/src/main/kotlin/<package>/<feature>/
├── di/<Feature>Module.kt
├── ui/<Feature>Screen.kt
├── viewmodel/<Feature>ViewModel.kt
└── contract/
    ├── <Feature>State.kt
    ├── <Feature>Intent.kt
    └── <Feature>SideEffect.kt
```

## UI 아키텍처 규칙

- 화면 상태는 `State`.
- 사용자 액션은 `Intent`.
- 일회성 이벤트는 `SideEffect`.
- ViewModel은 `onIntent()` 진입점으로 상태 전이를 관리한다.
- Screen composable은 state render와 effect 처리만 담당한다.
- Compose 세부 규칙은 `compose-convention.md`를 따른다.

흐름.

```text
UI event
  -> Intent
  -> ViewModel
  -> UseCase
  -> Repository
  -> DataSource
  -> Repository
  -> ViewModel State update
  -> UI render
```

## Navigation 규칙

- NavKey는 feature `api`에 둔다.
- entry registration은 feature `impl`의 DI module에서 제공한다.
- 화면 이동은 navigator 추상화를 통해 수행한다.
- 가능하면 화면 이동 intent를 ViewModel이 SideEffect로 내보내고, screen entry layer에서 처리한다.
- feature 간 값 전달은 `NavKey` 또는 result store 패턴으로 해결한다.

## DI 규칙

- 구현 바인딩은 가장 가까운 layer에서 제공한다.
- repository 바인딩은 `data` 모듈이 담당한다.
- network/database 제공은 해당 `impl` 모듈이 담당한다.
- feature 화면 entry 등록은 feature별 module로 분리한다.
- module 이름은 역할이 드러나야 한다.

## Domain 규칙

- domain model은 UI 프레임워크 세부사항에 오염되지 않도록 유지한다.
- repository interface는 domain에 둔다.
- 비즈니스 행동은 use case로 감싼다.
- 여러 data source 조합이나 validation 규칙은 ViewModel이 아니라 domain/use case 쪽에 둔다.
- Android framework 타입, Ktor 타입, DTO, database entity를 domain model에 섞지 않는다.

## Data 규칙

- repository 구현은 domain interface를 충족하는 데 집중한다.
- network/database model과 domain model 변환은 data layer에서 끝낸다.
- IO, serialization, persistence 세부 구현은 `impl`에만 둔다.
- DTO와 SDK model을 presentation으로 올리지 않는다.
- UI module에서 직접 `HttpClient`, Socket client, Bluetooth client를 주입하지 않는다.

## Mapper 규칙

- DTO, SDK model, local entity, domain model, UI model 사이의 변환은 명시적인 mapper로 분리한다.
- DTO 또는 SDK model에서 domain으로 가는 변환은 data 경계 근처에 둔다.
- domain에서 UI state/model로 가는 변환은 feature presentation에 둔다.
- feature 전용 화면 표시 변환은 domain에 두지 않는다.
- 여러 feature가 공유하는 변환만 공통 모듈 이동을 검토한다.
- mapper는 예외를 숨기는 장소가 아니다.

## 외부 연동 규칙

- HTTP contract와 DTO는 `data/network/api`, 구현은 `data/network/impl`에 둔다.
- Socket, Bluetooth, Android system 연동도 `api`와 `impl` 경계를 나눈다.
- Scanner, Camera UI는 가능한 경우 shared `presentation` 모듈의 component를 우선 재사용한다.
- 새 endpoint는 contract/DTO를 먼저 만들고 구현과 DI bind를 추가한다.

## Gradle 규칙

- 모듈 build file은 convention plugin을 우선 사용한다.
- 새 dependency가 필요하면 `gradle/libs.versions.toml`에 version/library/bundle/plugin을 등록한다.
- module build file에서는 `libs.*` accessor를 사용한다.
- 새 feature나 data 구현 모듈이 앱에 포함되어야 하면 `app/build.gradle.kts`에 해당 `impl` 모듈을 추가한다.
- 새 dependency나 plugin version은 module build file에 직접 하드코딩하지 않는다.

## Resource 책임

- app-level manifest, splash, backup, data extraction, launcher icon은 `app`이 소유한다.
- 공통 theme와 여러 feature에서 공유하는 asset은 `presentation`이 소유한다.
- feature 전용 asset은 해당 `presentation/<feature>/impl`이 소유한다.
- 상세 resource 규칙은 `android-resource-convention.md`를 따른다.

## Testing / Verification

변경 범위에 맞는 가장 좁은 검증을 실행한다.

```bash
./gradlew spotlessCheck
./gradlew :domain:test
./gradlew :presentation:<feature>:impl:test
./gradlew :app:assembleDebug
```

문서만 수정한 경우에는 Gradle 빌드 대신 markdown 내용 검토와 관련 키워드 검색으로 충분할 수 있다. 코드 변경이 있으면 해당 모듈 test/build와 formatter check를 우선 실행한다.

## Anti-patterns

- `domain`에서 Android framework, Ktor, Socket.IO, Bluetooth SDK, data implementation을 import.
- presentation feature가 다른 feature의 `impl` 모듈에 의존.
- UI layer에서 DTO, `ApiResponse`, SDK model을 직접 사용.
- `data/*/api`에 실제 client 생성, Android context 접근, SDK 초기화 구현을 배치.
- ViewModel에 endpoint 호출 세부사항, form body 조립, socket protocol 처리 로직을 직접 작성.
- 단일 사용처를 위해 과한 abstraction이나 범용 mapper hierarchy를 도입.
- 새 dependency/plugin version을 module build file에 직접 하드코딩.
- 기존 feature를 새 패턴에 맞춘다는 이유만으로 대규모 이동.

