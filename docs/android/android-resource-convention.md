# Android Resource Convention
> Purpose: Android resource 배치, 네이밍, 문자열, 이미지, 다국어 기준을 정리한다.

## 기본 원칙

- 모든 resource name은 소문자 `snake_case`를 사용한다.
- 사용자 노출 문자열은 기본적으로 string resource로 관리한다.
- resource 위치는 소유권과 재사용 범위를 기준으로 정한다.

## 모듈별 책임

### app/src/main/res

- 앱 런처 아이콘.
- 앱 테마 XML.
- manifest에서 직접 참조하는 resource.
- splash, backup, data extraction 같은 application-level XML.
- flavor 또는 build type에 의해 바뀌는 app-level 값.

### presentation/src/main/res

- 공통 font.
- 여러 feature에서 공유하는 UI asset.
- 공통 theme가 직접 참조하는 resource.

### presentation/<feature>/impl/src/main/res

- 해당 feature 전용 drawable.
- 해당 feature 화면에서만 쓰는 image/icon.
- 다른 feature가 재사용하지 않는 asset.

## String 규칙

- 사용자에게 보이는 문자열은 `strings.xml`로 관리한다.
- key 이름은 "화면/영역 + 역할 + 의미" 순서로 작성한다.
- 축약어보다 의미가 분명한 이름을 우선한다.

Good.

```text
confirm
error_network_timeout
```

Bad.

```text
title1
btn_ok
text_test
```

## Drawable 네이밍 규칙

- 런처 아이콘처럼 Android 관례가 있는 경우 시스템 이름을 따른다.
- 아이콘은 `ico_` prefix를 기본으로 사용한다.
- 일반 image/thumbnail asset은 `img_` prefix를 기본으로 사용한다.
- background drawable은 `bg_` prefix를 기본으로 사용한다.
- shape/decoration XML은 `shape_` prefix를 기본으로 사용한다.

예시.

- `ico_torch_on.xml`.
- `ico_torch_off.xml`.
- `ico_shutter.png`.
- `ic_launcher.xml`.

## Color resource 규칙

- XML color는 꼭 필요한 경우에만 둔다.
- Compose theme에서 직접 관리하는 design token은 Kotlin color source를 우선한다.
- color name은 색상값이 아니라 역할 중심으로 작성한다.

Good.

```text
splash_background
brand_primary
text_inverse
```

Bad.

```text
blue_01
gray2
```

## Font 규칙

- font file은 소문자 `snake_case`를 사용한다.
- family명과 weight 형태를 기본으로 한다.

예시.

- `noto_sans_kr_100.ttf`.
- `noto_sans_kr_700.ttf`.

## XML resource 규칙

- 목적이 분명한 descriptive name을 사용한다.
- Android platform이 기대하는 표준 파일명은 유지한다.

예시.

- `backup_rules.xml`.
- `data_extraction_rules.xml`.
- `network_security_config.xml`.

## Resource 배치 기준

- 한 feature에서만 사용하면 feature `impl`에 둔다.
- 2개 이상 feature에서 사용하면 shared presentation으로 승격한다.
- 앱 전역 설정과 manifest 연계 resource는 `app`에 둔다.

## 문자열 하드코딩 정책

- 운영 화면에 표시되는 문구는 하드코딩하지 않는다.
- preview 전용 샘플 텍스트와 로그/디버깅 전용 문자열은 예외로 둘 수 있다.

## 다국어 정책

- 기본 locale을 먼저 정의하고, 번역이 필요한 순간 locale별 `values-xx`를 추가한다.
- format string은 placeholder를 명시한다.

```xml
<string name="item_count">%1$d items</string>
```

## Resource 품질 규칙

- 사용하지 않는 resource는 남기지 않는다.
- 유사한 asset을 약간 다른 이름으로 복제하지 않는다.
- png보다 vector/xml로 표현 가능한 icon은 vector를 우선한다.
- density별 raster asset이 필요하면 누락 없이 세트를 맞춘다.

## 추가 가이드

- 코드 component로 해결 가능한 것은 drawable보다 Compose를 우선한다.
- resource 추가 시 사용처와 소유 모듈이 일치하는지 확인한다.

