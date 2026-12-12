# PXE 55차 · 5.5.0

[English](../en/docs/pxe55.md) · [검증 결과](검증_결과.md) · [54차와 비교](직전비교.md) · [소스](source/)

진행 위젯에서 **현재 횟수와 전체 횟수**를 한눈에 읽을 수 있도록 숫자 폭과 기준선을 맞추고, 가운데 슬래시 위치를 고정했습니다.

| 읽기 수준 | 내용 |
| --- | --- |
| [LEVEL 1](#user-content-reading-level-1) | 화면에서 달라진 점 |
| [LEVEL 2](#user-content-reading-level-2) | 두 숫자 칸과 슬래시 |
| [LEVEL 3](#user-content-reading-level-3) | 화면에서 확인하는 순서 |
| [LEVEL 4](#user-content-reading-level-4) | Android와 Rust의 역할 |
| [LEVEL 5](#user-content-reading-level-5) | 검증 결과와 측정 범위 |

<a name="reading-level-1"></a>

## LEVEL 1 · 입문

접힌 위젯과 펼친 위젯 모두에서 `1/2`의 슬래시가 가운데에 놓입니다. 진행 숫자가 한 자리에서 여러 자리로 바뀌어도 숫자가 같은 기준선 위에 표시됩니다.

| 접힌 위젯 | 펼친 위젯 |
| :---: | :---: |
| [접힌 1/2 화면](화면/55_1of2_compact.png) | [펼친 1/2 화면](화면/55_1of2_expanded.png) |

<a name="reading-level-2"></a>

## LEVEL 2 · 초급

왼쪽은 현재 횟수, 오른쪽은 전체 횟수입니다. 두 칸에는 더 넓은 쪽을 기준으로 같은 폭을 배정합니다. 가운데에는 슬래시를 고정하고, 글자가 좁은 칸이나 낮은 위젯을 넘을 때는 비율을 유지하며 줄입니다.

<a name="reading-level-3"></a>

## LEVEL 3 · 중급

두 번 반복을 실행한 뒤 `1/2`에서 위젯을 접고 펼쳐 숫자 기준선과 슬래시 중앙을 확인합니다. 큰 글꼴 160%에서 비교할 때는 720×1280 세로 화면 조건을 사용합니다. 숫자와 무한대 표기의 렌더링 확인 범위는 [검증 결과](검증_결과.md)에 정리했습니다.

<a name="reading-level-4"></a>

## LEVEL 4 · 고급

[RunHud](source/app/src/main/java/kr/yunseok/touchmacro/RunHud.java)가 [RepeatCounter](source/app/src/main/java/kr/yunseok/touchmacro/RepeatCounter.java)를 사용합니다. Android가 고정폭 글꼴로 각 글리프를 측정하고 기준선을 배치하며, [HudViewport](source/app/src/main/java/kr/yunseok/touchmacro/HudViewport.java)의 JNI 호출을 통해 [Rust](source/android-native/src/lib.rs)가 대칭 배치에 필요한 폭과 축소 비율을 계산합니다. 네이티브 라이브러리 로딩에 실패하면 동일한 계산식의 Java 경로를 사용합니다.

<a name="reading-level-5"></a>

## LEVEL 5 · 전문가

빌드에서 단위 검사 137개와 lint를 통과했고, Android 에뮬레이터에서 기기 검사 37개를 통과했습니다. OCR 15회 검증의 첫 실행은 중단됐고 같은 APK 재검에서는 터치 15회, 뒤로가기 1회, 위젯 누락 0/817프레임을 확인했습니다. [직전 환경과의 단일 측정 비교](직전비교.md)에서 시작·복귀·완료 시간을 확인할 수 있습니다. 실기기 소요 시간은 미측정입니다.

[빌드 안내](source/빌드방법.txt)에는 로컬 환경 변수와 도구 조건이 있습니다. 빌드 전에 `app/src/main/res/font/nanum_gothic_bold.ttf`를 55차 소스의 같은 상대 경로로 복사하세요. `PXE_GRADLE`에 Gradle 8.13을 지정하면 래퍼 없이 빌드할 수 있습니다. 글꼴과 Gradle 래퍼는 [기존 검토판의 공개 사본](https://github.com/PUVKID/PXE-Touch-Macro-Project/tree/943440ef61e75fd0686f0792b009bc1184e4c8c3/54%EC%B0%A8/source)에서 확인할 수 있습니다.
