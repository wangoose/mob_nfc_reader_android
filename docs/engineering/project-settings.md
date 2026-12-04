# Project Settings Guideline
> Purpose: Android 프로젝트 설정, Gradle, dependency 변경의 기본 운영 기준을 정리한다.

## Gradle

- convention plugin이 있으면 우선 사용한다.
- module build file에는 version string을 직접 하드코딩하지 않는다.
- dependency와 plugin version은 `gradle/libs.versions.toml`에서 관리한다.
- feature 또는 data implementation module이 앱에 포함되어야 하면 app module dependency를 함께 확인한다.

## Dependency

- 새 dependency는 실제 필요성과 기존 대체재를 먼저 확인한다.
- AndroidX, Kotlin, Compose, Hilt 등 주요 dependency는 프로젝트의 BOM 또는 version catalog 정책을 따른다.
- 단일 사용처의 작은 utility를 위해 큰 library를 추가하지 않는다.
- dependency 변경은 `update($project)` commit type을 우선 사용한다.

## SDK / AGP / Gradle Version

- SDK, AGP, Gradle 변경은 release note와 breaking change를 확인한다.
- build cache, CI, wrapper, convention plugin 영향을 함께 확인한다.
- version update 후 최소 assemble 또는 affected module build를 실행한다.

