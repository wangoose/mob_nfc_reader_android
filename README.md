# Android Template Compose

[![Build Status](https://github.com/deepfine/mob_android_template_compose/actions/workflows/build.yml/badge.svg?branch=develop)](https://github.com/deepfine/mob_android_template_compose/actions)

## 📚 목차

- [✨ Overview](#overview)
- [🛠️ Requirements](#requirements)
- [🏗️ Project Structure](#project-structure)
- [🧩 Android Studio Plugin](#android-studio-plugin)
- [📏 Repository Convention](#repository-convention)
- [⚙️ Repository Settings](#repository-settings)

<a id="overview"></a>

## Overview

Kotlin, Jetpack Compose, MVI architecture, multi-module structure를 기반으로 구성

Feature, data source, navigation 책임을 모듈 단위로 분리하여 화면 추가와 기능 확장을 일관된 구조 안에서 진행할 수 있도록 설계

주요 방향.

- Compose 기반 UI 개발
- MVI 패턴 기반 상태 관리
- Feature 단위 presentation 모듈 분리
- `api` / `impl` 모듈 구분을 통한 의존성 경계 관리
- Gradle Version Catalog와 Convention Plugin 기반 빌드 설정 관리

<a id="requirements"></a>

## Requirements

| 항목                     | 기준      |
|------------------------|---------|
| Android Studio         | Quail 2 2026.1.2   |
| JDK                    | 21      |
| Gradle Wrapper         | 9.6.1   |
| Kotlin                 | 2.4.10  |
| minSdk                 | 24      |
| targetSdk / compileSdk | 37 / 37 |

<a id="project-structure"></a>

## Project Structure

<!-- TREE_START -->
![Navigation graph](.navgraph/nav-graph.png)
<!-- TREE_END -->

### 모듈 책임

**App**

- `app`: application entry, flavor/build type, 최종 구현 모듈 조립
- `buildconfig`: application build configuration 제공
- `buildconfig-stub`: local 또는 stub configuration 제공

**Domain & Data**

- `domain`: entity, repository interface, use case
- `data`: domain contract에 대한 repository 구현
- `data:*:api`: data source contract, DTO, event model contract
- `data:*:impl`: network, database, SDK 등 실제 data source 구현

**Navigation & Presentation**

- `navigator`: navigation abstraction, back stack, result 전달
- `presentation`: 공통 Compose theme, UI foundation, component
- `presentation:<feature>:api`: 외부 feature가 참조하는 최소 navigation contract
- `presentation:<feature>:impl`: 화면 UI, ViewModel, State, Intent, SideEffect, DI 등록

<a id="android-studio-plugin"></a>

## Android Studio Plugin

[`mob_android_plugin_compose`](https://github.com/deepfine/mob_android_plugin_compose)는 Presentation과 Data 모듈 골격을 생성하는 Android Studio Plugin.

### 설치 및 사용

1. [최신 릴리스](https://github.com/deepfine/mob_android_plugin_compose/releases/latest)에서 플러그인 배포 파일 다운로드
2. Android Studio의 **Settings/Preferences > Plugins > Install Plugin from Disk...**에서 배포 파일 설치
3. Project 창에서 생성 위치를 선택한 뒤 **New > Presentation Module** 또는 **New > Data Module** 실행

### 생성기 버전

플러그인은 프로젝트 루트의 [`.scripts/plugin`](.scripts/plugin)을 읽어 Presentation과 Data 모듈에 적용할 생성기 버전을 선택하는 구조. 파일 형식은 Java Properties이며 현재 템플릿의 기준 버전은 모두 `3`.

```properties
data=3
presentation=3
```

- `data`: **New > Data Module**에서 사용할 Data 모듈 생성기 버전
- `presentation`: **New > Presentation Module**에서 사용할 Presentation 모듈 생성기 버전

프로젝트 구조와 생성 코드 규칙이 변경되면 플러그인이 지원하는 버전을 확인한 뒤 각 항목을 독립적으로 조정하는 방식.

<a id="repository-convention"></a>

## Repository Convention

### Repository Name

```text
mob_${Project Name}_android_${device}
```

Examples.

- `mob_logifine_android`
- `mob_logifine_android_glass`

<a id="repository-settings"></a>

## Repository Settings

### 1. Create a new repository

![Create a new repository](https://github.com/user-attachments/assets/5081fd52-0d31-468d-ac09-321b18456606)

### 2. Add ruleset to your repository
[ruleset-develop.json](https://github.com/user-attachments/files/31674782/ruleset-develop.json)

### 3. Pull Requests Settings

Settings > General > Pull Requests

![Pull request settings](https://github.com/user-attachments/assets/d66f1075-17c7-428d-bc8e-acea5a5e5270)

### 4. Add teams on Collaborators and teams to access

![Collaborators and teams](https://github.com/user-attachments/assets/36e4e624-b513-4c79-90a0-1cf008270e86)
