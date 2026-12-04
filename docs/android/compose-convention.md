# Compose Convention
> Purpose: Jetpack Compose 화면과 재사용 UI를 작성할 때 따르는 상태, 경계, preview, theme 규칙을 정리한다.

## 최우선 원칙

- 화면 진입용 composable과 재사용 UI composable의 역할을 분리한다.
- state는 hoist하고, UI는 가능한 stateless하게 유지한다.
- ViewModel은 화면 루트에서만 알고, 하위 composable로는 `state + callback`만 전달한다.
- recomposition 안정성을 위해 immutable state를 사용한다.

## 화면 구성 패턴

- 최상위 public screen entry composable은 ViewModel, navigator, controller 같은 orchestration만 담당한다.
- 실제 렌더링은 private composable로 분리한다.
- third-party composable이 Preview 렌더링을 방해하면 예외적으로 최상위 screen에 둘 수 있다.

Good.

```kotlin
@Composable
fun HomeScreen(viewModel: HomeViewModel) {
  val state by viewModel.state.collectAsStateWithLifecycle()

  HomeScreen(
    state = state,
    onIntent = viewModel::onIntent,
  )
}

@Composable
private fun HomeScreen(
  state: HomeState,
  onIntent: (HomeIntent) -> Unit,
) {
  // Render UI.
}
```

## 상태 수집

- 화면 state는 `collectAsStateWithLifecycle()`로 수집한다.
- side effect는 `LaunchedEffect(Unit)` 내부에서 collect한다.
- effect key는 정말 다시 실행되어야 하는 값만 사용한다.
- 단순 계산값은 `LaunchedEffect` 대신 파생 계산으로 해결한다.

## ViewModel 경계

- `hiltViewModel()` 호출은 navigation entry layer까지만 허용한다.
- 재사용 composable 내부에서 ViewModel을 직접 생성하거나 주입하지 않는다.
- 하위 composable에 ViewModel을 넘기지 않는다.
- 하위 composable은 `state`, `modifier`, `onClick`, `onValueChange` 같은 UI 계약만 받는다.

## State 모델

- 화면 state는 `data class`로 정의한다.
- Compose 안정성을 위해 `@Stable`을 우선 고려한다.
- 리스트/맵 상태는 immutable collection을 사용한다.
- `List`, `MutableList`, `Map`, `MutableMap`을 state에 그대로 두지 않는다.

## Intent / SideEffect

- 사용자 입력은 `sealed interface Intent`로 정의한다.
- navigation, toast처럼 일회성 동작은 `SideEffect`로 분리한다.
- UI에서는 비즈니스 판단을 하지 않고 intent만 전달한다.

## Modifier 규칙

- 재사용 composable은 가능하면 `modifier: Modifier = Modifier`를 제공한다.
- 화면 진입 composable처럼 외부에서 modifier를 받을 필요가 없는 경우는 예외로 둔다.
- 전달받은 modifier는 반드시 루트 노드에 우선 적용한다.
- 클릭 가능 영역, padding, background 순서는 실제 터치 영역이 의도대로 동작하는지 기준으로 배치한다.

## 파라미터 순서

- 필수 파라미터를 먼저 둔다.
- event callback은 state 다음에 둔다.
- `modifier`는 optional 파라미터의 앞쪽 또는 마지막에 일관되게 둔다.
- trailing lambda로 받을 content slot은 항상 마지막 파라미터로 둔다.

## remember 사용 규칙

- composition을 넘어서 유지되어야 하는 객체만 `remember`한다.
- controller, scanner, pager state, text measurer 같은 Compose 수명 객체는 `remember...` 패턴을 사용한다.
- `remember` 없이 매 recomposition마다 객체를 새로 만들지 않는다.

## Preview 규칙

- Preview 함수명은 반드시 `Preview` suffix로 끝낸다.
- Preview는 `private`를 기본으로 한다.
- Preview는 실제 앱 theme로 감싼다.

## CompositionLocal 규칙

- CompositionLocal은 정말 전역 문맥이어야 하는 경우에만 추가한다.
- navigation, result store, design system처럼 앱 단위 context가 필요한지 검토한다.
- 새 CompositionLocal을 추가했다면 관련 lint, config, 문서도 함께 업데이트한다.

## Resource 사용 규칙

- 사용자에게 노출되는 문자열은 기본적으로 `stringResource()`로 관리한다.
- drawable, font, icon 접근은 resource API를 사용한다.
- preview/test-only 문자열이 아니라면 하드코딩을 지양한다.

## Theme 사용 규칙

- 색상, typography, 공통 component는 shared presentation theme layer에 모은다.
- feature 화면에서 hex color, magic number typography를 직접 사용하지 않는다.
- 공통 스타일이 2회 이상 반복되면 shared component로 승격한다.

## Navigation 규칙

- 화면 이동은 UI에서 navigator를 직접 호출하지 말고, 가능하면 side effect를 통해 screen에서 처리한다.
- NavKey는 `api` 모듈에 둔다.
- entry 등록은 feature `impl/di` 모듈에서 담당한다.

## Android View Interop

- View 기반 SDK와의 연결은 별도 wrapper composable로 감싼다.
- View 생성과 lifecycle 연결 로직은 UI 본문과 분리한다.
- 외부 SDK 객체는 feature 내부에 가둔다.

## 추가 가이드

- 재사용될 composable은 명확한 의미 단위로 쪼갠다.
- one-shot action은 callback 이름을 `onXxxClick`, `onXxxChange`처럼 UI 이벤트 중심으로 맞춘다.
- 여러 개의 content slot은 꼭 필요한 경우에만 사용한다.

