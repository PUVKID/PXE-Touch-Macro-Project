# PXE 56차 · 5.6.0

[English](../en/docs/pxe56.md) · [검증 결과](검증_결과.md) · [55차와 비교](직전비교.md) · [소스](source/)

반복 위젯의 진행 바는 **완료가 확인된 횟수**까지 채워집니다. 실행이 성공하면 테두리가 두 번 반짝이고, 복구 중이거나 실패하면 바와 테두리가 빨간색으로 바뀝니다.

| 읽기 수준 | 내용 |
| --- | --- |
| [LEVEL 1](#user-content-reading-level-1) | 화면에서 달라진 점 |
| [LEVEL 2](#user-content-reading-level-2) | 대기·일시정지·완료·오류 |
| [LEVEL 3](#user-content-reading-level-3) | 화면에서 확인하는 순서 |
| [LEVEL 4](#user-content-reading-level-4) | Android 상태와 Rust 곡선 |
| [LEVEL 5](#user-content-reading-level-5) | 검증 결과와 측정 범위 |

<a name="reading-level-1"></a>

## LEVEL 1 · 입문

정해 둔 반복 중 어디까지 끝났는지 바의 길이로 확인할 수 있습니다. 무한 반복에서는 화면 복구 중이거나 실행에 실패했을 때만 바가 표시됩니다.

| 실행 중 | 성공 완료 | 오류 |
| :---: | :---: | :---: |
| [진행 바](화면/56_progress_run.png) | [완료 테두리](화면/56_progress_completed.png) | [빨간색 상태](화면/56_progress_error.png) |

<a name="reading-level-2"></a>

## LEVEL 2 · 초급

| 상태 | 진행 바 |
| --- | --- |
| 반복 횟수 증가 | 확인된 완료 횟수 ÷ 계획 횟수 위치까지 이동 |
| 정상 대기·일시정지 | 정상 색을 유지하며 일시정지 시 이동을 멈춤 |
| 성공 종료 | 완료 폭 유지. 시스템 애니메이션이 켜져 있으면 테두리만 0.92초 동안 두 번 점멸 |
| 화면 캡처·인식·창 조회 복구 또는 실행 실패 | 바와 테두리를 빨간색으로 표시 |

<a name="reading-level-3"></a>

## LEVEL 3 · 중급

횟수를 정해 반복을 시작한 뒤 카운터가 늘 때마다 바가 새 위치까지 채워지는지 확인합니다. 이동 중 일시정지한 뒤 재개하고, 성공 종료에서는 채운 부분과 테두리의 동작을 비교할 수 있습니다. 실패와 작은 화면의 확인 범위는 [검증 결과](검증_결과.md)에 정리했습니다.

<a name="reading-level-4"></a>

## LEVEL 4 · 고급

[RunHud](source/app/src/main/java/kr/yunseok/touchmacro/RunHud.java)가 횟수와 실행 상태를 [RepeatProgress](source/app/src/main/java/kr/yunseok/touchmacro/RepeatProgress.java)에 전달합니다. [HudViewport](source/app/src/main/java/kr/yunseok/touchmacro/HudViewport.java)는 [Rust](source/android-native/src/lib.rs)의 보간 곡선 `t²(3−2t)`를 호출합니다. 네이티브 라이브러리를 읽을 수 없으면 동일한 식을 Java로 계산합니다. 전환은 170~540ms이며 Android 설정에서 애니메이션을 끄면 목표 폭을 즉시 표시합니다.

<a name="reading-level-5"></a>

## LEVEL 5 · 전문가

단위 검사 **137개**, lint, APK 서명 검증을 통과했습니다. Android 12 에뮬레이터 계측 검사 **40개**, OCR 터치 15회, 뒤로가기 1회, 위젯 누락 0/840프레임을 확인했습니다. 시간은 [55차와 비교](직전비교.md)에 기록했습니다.

[빌드 안내](source/빌드방법.txt)의 도구 경로를 지정하세요. [이전 공개 소스](https://github.com/PUVKID/PXE-Touch-Macro-Project/tree/943440ef61e75fd0686f0792b009bc1184e4c8c3/54%EC%B0%A8/source)의 `app/src/main/res/font/nanum_gothic_bold.ttf`가 필요합니다. 이 차수 소스의 같은 상대 경로에 복사하고 `PXE_GRADLE`에 Gradle 8.13을 지정하세요.
