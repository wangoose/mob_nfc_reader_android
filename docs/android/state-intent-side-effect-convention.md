# State, Intent, SideEffect 규칙

> Purpose: 화면에서 발생하는 상태, 입력 이벤트와 일회성 SideEffect의 종류 및 네이밍 규칙을 정의한다.

## 1. 기본 구분

화면의 데이터와 동작은 다음 세 가지로 구분한다.


| 구분           | 방향                 | 역할                 | 예시                                       |
| ------------ | ------------------ | ------------------ | ---------------------------------------- |
| `UiState`    | ViewModel → UI     | 화면에 계속 유지되는 상태     | `isLoading`, `email`, `selectedCategory` |
| `Intent`     | UI·시스템 → ViewModel | 사용자의 입력 또는 시스템 이벤트 | `OnLoginClicked`, `OnEmailChanged`       |
| `SideEffect` | ViewModel → UI·시스템 | 한 번만 수행해야 하는 명령     | `NavigateToDetail`, `ShowSnackbar`       |


버튼 클릭이나 토글 변경은 `SideEffect`가 아니라 `Intent`에 해당한다. `Intent`를 처리한 결과로 화면 이동, Snackbar 표시, 권한 요청 등을 수행해야 할 때 `SideEffect`를 발행한다.

UI callback은 `on<대상><이벤트>` 형식의 lower camel case를 사용하고, Intent 타입과 멤버는 `On<대상><이벤트>` 형식의 UpperCamelCase를 사용한다.

## 2. State 모델

화면 State는 `data class`로 정의한다. Compose 안정성을 위해 `@Stable`을 우선 고려한다.

리스트와 맵을 State에 포함할 때는 `ImmutableList`, `ImmutableMap`, `persistentListOf`, `persistentMapOf`를 사용한다. `List`, `MutableList`, `Map`, `MutableMap`을 State에 그대로 두지 않는다.

### 2.1 권장 예시

```kotlin
import androidx.compose.runtime.Stable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Stable
data class HomeState(
    val contents: ImmutableList<String> = persistentListOf(),
)
```

### 2.2 지양하는 예시

```kotlin
data class HomeState(
    val barcodes: List<String> = mutableListOf(),
)
```

화면에 표시할 값, 로딩 상태, 에러 상태, 선택 상태처럼 지속되어야 하는 값은 State에 둔다. 한 번만 수행해야 하는 동작은 State에 저장하지 않고 SideEffect로 분리한다.

## 3. Intent 종류

사용자 입력은 `sealed interface Intent`로 정의한다. UI에서는 비즈니스 판단을 하지 않고 발생한 이벤트를 Intent로 전달한다.

### 3.1 클릭과 제스처


| 상황       | 권장 suffix                             | 예시                                    |
| -------- | ------------------------------------- | ------------------------------------- |
| 클릭       | `Clicked`                             | `OnLoginClicked`, `OnRetryClicked`    |
| 탭        | `Tapped`                              | `OnTabTapped`, `OnImageTapped`        |
| 길게 누름    | `LongPressed`                         | `OnItemLongPressed`                   |
| 두 번 탭    | `DoubleTapped`                        | `OnImageDoubleTapped`                 |
| 누름 시작·종료 | `Pressed`, `Released`                 | `OnButtonPressed`, `OnButtonReleased` |
| 스와이프     | `Swiped`                              | `OnItemSwiped`                        |
| 드래그      | `DragStarted`, `Dragged`, `DragEnded` | `OnItemDragEnded`                     |


실제 UI 컴포넌트보다 의미 있는 업무 동작을 우선한다.

```kotlin
// UI 클릭 자체를 구분해야 하는 경우
OnSubmitClicked

// 로그인 요청이라는 의미가 중요한 경우
OnLoginRequested
```

### 3.2 입력값과 선택값 변경


| 상황       | 권장 suffix                    | 예시                                               |
| -------- | ---------------------------- | ------------------------------------------------ |
| 텍스트 변경   | `Changed`                    | `OnEmailChanged`, `OnSearchQueryChanged`         |
| 숫자·범위 변경 | `Changed`                    | `OnQuantityChanged`, `OnVolumeChanged`           |
| 체크·토글 변경 | `Changed`                    | `OnNotificationEnabledChanged(Boolean)`          |
| 항목 선택    | `Selected`                   | `OnCategorySelected`, `OnItemSelected`           |
| 항목 해제    | `Deselected`                 | `OnItemDeselected`                               |
| 날짜·시간 선택 | `Selected`                   | `OnDateSelected`, `OnTimeSelected`               |
| 증가·감소    | `Incremented`, `Decremented` | `OnQuantityIncremented`, `OnQuantityDecremented` |


값을 전달하는 이벤트는 변경된 값을 함께 전달한다.

```kotlin
data class OnEmailChanged(val email: String) : LoginIntent
data class OnNotificationEnabledChanged(val enabled: Boolean) : SettingsIntent
data class OnCategorySelected(val category: Category) : FilterIntent
```

토글은 `Toggled`보다 `OnEnabledChanged(Boolean)`처럼 최종값을 표현하는 방식을 우선한다. 현재 상태를 반전시키는 명령 자체가 필요한 경우에만 `OnToggleRequested`를 사용한다.

### 3.3 제출·확인·취소·닫기


| 상황      | 권장 suffix                        | 예시                                            |
| ------- | -------------------------------- | --------------------------------------------- |
| 폼·검색 제출 | `Submitted`                      | `OnFormSubmitted`, `OnSearchSubmitted`        |
| 동작 요청   | `Requested`                      | `OnSaveRequested`, `OnRefreshRequested`       |
| 확인      | `Confirmed`                      | `OnDeleteConfirmed`, `OnPurchaseConfirmed`    |
| 취소      | `Cancelled`                      | `OnDialogCancelled`, `OnPaymentCancelled`     |
| 닫기·해제   | `Dismissed`                      | `OnDialogDismissed`, `OnBottomSheetDismissed` |
| 뒤로가기    | `BackRequested` 또는 `BackPressed` | `OnBackRequested`                             |


`Clicked`는 실제 클릭이라는 입력 방식이 중요할 때 사용한다. 동일한 동작을 키보드, 음성 명령, 외부 이벤트에서도 실행할 수 있다면 `Requested` 또는 `Submitted`처럼 의미 중심으로 이름을 짓는다. 이 경우에도 Intent에는 `On` 접두사를 유지한다.

### 3.4 목록과 화면 이벤트


| 상황        | 권장 suffix               | 예시                      |
| --------- | ----------------------- | ----------------------- |
| 화면 진입     | `Entered`               | `OnScreenEntered`       |
| 화면 재개     | `Resumed`               | `OnScreenResumed`       |
| 화면 일시정지   | `Paused`                | `OnScreenPaused`        |
| 새로고침      | `RefreshRequested`      | `OnRefreshRequested`    |
| 다음 페이지 요청 | `LoadMoreRequested`     | `OnLoadMoreRequested`   |
| 스크롤       | `Scrolled`              | `OnListScrolled`        |
| 항목 펼침·접힘  | `Expanded`, `Collapsed` | `OnSectionExpanded`     |
| 항목 삭제     | `DeleteRequested`       | `OnItemDeleteRequested` |
| 재시도       | `RetryRequested`        | `OnLoadRetryRequested`  |

### 3.5 시스템·외부 이벤트

ViewModel이 시스템이나 외부 컴포넌트의 결과를 입력으로 받는 경우에도 `Intent`로 표현할 수 있다.


| 상황                    | 권장 suffix        | 예시                           |
| --------------------- | ---------------- | ---------------------------- |
| 스캔 결과 수신              | `Scanned`        | `OnBarcodeScanned`           |
| 권한 결과 수신              | `ResultReceived` | `OnPermissionResultReceived` |
| Activity·Picker 결과 수신 | `ResultReceived` | `OnFilePickerResultReceived` |
| 딥링크 수신                | `Received`       | `OnDeepLinkReceived`         |
| 알림 클릭                 | `Clicked`        | `OnNotificationClicked`      |
| 네트워크 재연결              | `Reconnected`    | `OnNetworkReconnected`       |

## 4. SideEffect 종류

SideEffect는 이미 결정된 일회성 동작을 명령형으로 표현한다.


| 분류                    | 권장 prefix                      | 예시                                    |
| --------------------- | ------------------------------ | ------------------------------------- |
| 화면 이동                 | `Navigate`                     | `NavigateToDetail`, `NavigateBack`    |
| Snackbar·Toast        | `Show`                         | `ShowSnackbar`, `ShowErrorToast`      |
| Dialog·BottomSheet 표시 | `Show`                         | `ShowLoginDialog`, `ShowFilterSheet`  |
| Dialog·BottomSheet 닫기 | `Dismiss`                      | `DismissDialog`, `DismissBottomSheet` |
| 권한 요청                 | `Request`                      | `RequestCameraPermission`             |
| 포커스 요청                | `RequestFocus`                 | `RequestFocusOnSearchField`           |
| 외부 URL·설정 열기          | `Open`                         | `OpenUrl`, `OpenAppSettings`          |
| 외부 Activity·Picker 실행 | `Launch`                       | `LaunchFilePicker`, `LaunchCamera`    |
| 클립보드 복사               | `Copy`                         | `CopyToClipboard`                     |
| 공유                    | `Share`                        | `ShareText`                           |
| 키보드 제어                | `ShowKeyboard`, `HideKeyboard` | `HideKeyboard`                        |
| 진동·사운드                | `Vibrate`, `Play`              | `Vibrate`, `PlayScanSound`            |
| 앱 종료                  | `Finish`                       | `FinishActivity`                      |


Intent와 SideEffect의 대응 관계는 다음과 같다.


| Intent                        | SideEffect                           |
| ----------------------------- | ------------------------------------ |
| `OnCameraPermissionRequested` | `RequestCameraPermission`            |
| `OnItemSelected`              | `NavigateToDetail`                   |
| `OnCopyButtonClicked`         | `CopyToClipboard`                    |
| `OnLoginSubmitted`            | `NavigateToHome` 또는 `ShowLoginError` |
| `OnBarcodeScanned`            | `PlayScanSound` 또는 `ShowScanError`   |

## 5. 최종 네이밍 규칙

### 5.1 공통 규칙

- UI callback은 `on<대상><이벤트>` 형식을 사용한다. 예를 들어 `onLoginClick`, `onEmailChange`와 같이 작성한다.
- Intent 타입과 멤버는 `On<대상><이벤트>` 형식을 사용한다. 예를 들어 `OnLoginClicked`, `OnEmailChanged`와 같이 작성한다.
- 이벤트 이름은 `<대상><이벤트>` 순서를 사용한다.
- UI 컴포넌트 이름보다 의미 있는 대상과 동작을 우선한다.
- 값이 변경되는 이벤트는 `Changed`를 사용하고 변경된 값을 전달한다.
- 선택 결과는 `Selected`, 해제 결과는 `Deselected`를 사용한다.
- 사용자가 동작을 요청하는 의미라면 `Requested`를 사용한다.
- 실제 입력 방식이 중요한 경우에만 `Clicked`, `Tapped`, `LongPressed`를 사용한다.
- 외부 시스템이나 컴포넌트에서 결과가 들어오는 이벤트는 `Received`, `Scanned` 등을 사용한다.
- `Started`, `Completed`, `Failed`는 기본적으로 `Intent`보다 `UiState` 또는 내부 처리 결과로 표현한다.

### 5.2 권장 예시

```kotlin
sealed interface LoginIntent {
    data class OnEmailChanged(val email: String) : LoginIntent
    data class OnPasswordChanged(val password: String) : LoginIntent
    data object OnLoginRequested : LoginIntent
    data object OnPasswordVisibilityToggled : LoginIntent
}

sealed interface LoginSideEffect {
    data object NavigateToHome : LoginSideEffect
    data class ShowErrorToast(val message: String) : LoginSideEffect
    data object RequestFocusOnEmail : LoginSideEffect
}
```

### 5.3 지양하는 예시

```kotlin
OnLoginButtonClicked // UI 구현 세부사항인 Button을 포함한다.
OnClickedLoginButton // 이벤트와 대상의 순서가 뒤바뀌었다.
OnToggleNotification // 토글의 최종값을 표현하지 않는다.
OnChangeEmail // 대상과 이벤트의 순서가 뒤바뀌었다.
DoNavigateHome
ShowToastEffect
```

위 이름들은 `On` 접두사는 사용하지만 UI 구현 세부사항을 포함하거나, 대상과 이벤트의 순서가 맞지 않거나, 최종 상태를 표현하지 않는다. 다음처럼 통일한다.

```kotlin
OnLoginRequested
OnNotificationEnabledChanged(enabled)
OnEmailChanged(email)
NavigateToHome
ShowErrorToast(message)
```

## 6. 빠른 선택 기준

이벤트 이름을 정할 때 다음 순서로 판단한다.

1. 화면에 지속되어야 하는 값인가. 그렇다면 `UiState`로 둔다.
2. UI나 시스템에서 ViewModel로 들어오는가. 그렇다면 `Intent`로 둔다.
3. 한 번만 수행해야 하는 동작인가. 그렇다면 `SideEffect`로 둔다.
4. 값의 변화인가. 그렇다면 `Changed`를 사용한다.
5. 의미 있는 동작 요청인가. 그렇다면 `Requested`를 사용한다.
6. 실제 클릭·탭 방식이 중요한가. 그렇다면 `Clicked` 또는 `Tapped`를 사용한다.
