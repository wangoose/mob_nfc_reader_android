---
name: android-resource-review
description: Review Android resources for placement, naming, strings, image assets, and localization conventions.
---

# Android Resource Review
> Purpose: Android resource의 위치, 이름, 문자열, 이미지, 다국어 규칙을 검토한다.

## 사용 시점

- `res/` 파일, image, icon, font, strings.xml을 추가하거나 수정한 뒤.
- resource를 공통 모듈 또는 feature 모듈로 이동할 때.

## 절차

1. `AGENTS.md`를 읽는다.
2. `docs/android/android-resource-convention.md`를 읽는다.
3. 변경된 resource와 사용처를 확인한다.
4. 다음 항목을 중심으로 리뷰한다.
   - resource name이 소문자 `snake_case`인가.
   - resource 소유 모듈이 사용 범위와 일치하는가.
   - 사용자 노출 문자열이 `strings.xml`로 관리되는가.
   - icon/image/background/shape prefix가 적절한가.
   - 불필요한 중복 asset이나 미사용 resource가 없는가.

## 출력 형식

- 문제를 severity 순서로 정리한다.
- 각 문제는 파일/라인 근거, 영향, 수정 방향을 포함한다.
- 문제가 없으면 "Android resource convention 관점의 blocker는 확인되지 않았습니다."라고 보고한다.
