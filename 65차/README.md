# PXE 65차 · 6.5.0

[English](../en/docs/pxe65.md) · [검증 결과](검증_결과.md) · [64차와 비교](직전비교.md) · [소스](source/)

**이미 찜한 카드를 지나 다음 순위로 진행하고, 한 바퀴가 끝나면 1순위부터 다시 확인합니다.**

| Level | 읽을 내용 |
| --- | --- |
| [LEVEL 1](#user-content-reading-level-1) | 이미 찜한 카드를 만났을 때 |
| [LEVEL 2](#user-content-reading-level-2) | 찜 입력과 건너뛰기 조건 |
| [LEVEL 3](#user-content-reading-level-3) | 순위·뒤로가기·카드 이동 시험 |
| [LEVEL 4](#user-content-reading-level-4) | Rust 윤곽 판정과 캡처 처리 |
| [LEVEL 5](#user-content-reading-level-5) | 시험 범위와 측정 |

<a name="reading-level-1"></a>

## LEVEL 1 · 입문

이미 찜한 카드만 건너뛰고 나머지 순위를 계속 확인합니다. 지정 순위를 다 확인하면 1순위부터 다시 살펴보고, 새 대상이 없을 때 설정한 새로고침 주기로 돌아갑니다.

<a name="reading-level-2"></a>

## LEVEL 2 · 초급

| 화면 상태 | 동작 |
| --- | --- |
| 빨간색이나 옅은 분홍색으로 채워진 하트 | 찜 상태를 유지하고 입력 생략 |
| 반복 종료 뒤 같은 카드와 비어 있는 테두리 하트 확인 | 하트 한 번 입력 |
| 카드가 달라졌거나 판정이 불확실함 | 하트 입력 보류 |

<a name="reading-level-3"></a>

## LEVEL 3 · 중급

합성 목록에서는 3순위까지 찜된 카드를 건너뛴 뒤 1순위부터 확인하고 새로고침하는 흐름을 시험했습니다. 6순위 작은 글자로 진입하는 시험에서는 15회 입력한 뒤 복귀했고, 위치가 달라진 카드에만 하트 한 번을 눌렀습니다. [합성 목록 시험](source/app/src/androidTest/java/kr/yunseok/touchmacro/ListWishlist61Test.java)

<a name="reading-level-4"></a>

## LEVEL 4 · 고급

[MacroService](source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java)는 복귀 후 이전 카드의 이미지·텍스트 영역을 다시 대조합니다. [Rust JNI](source/android-native/src/lib.rs)는 윤곽 점수 기준에 도달할 수 없는 후보를 일찍 제외하고, 주변 밝기 최댓값을 미리 계산합니다. [CapturePacer](source/app/src/main/java/kr/yunseok/touchmacro/CapturePacer.java)는 Android 11에서 정상 캡처의 콜백으로 이미 경과한 대기 시간을 최대 80ms까지 활용합니다.

<a name="reading-level-5"></a>

## LEVEL 5 · 전문가

원본 기록에서 단위 **138개**, Android 11·12 **17회**, lint, 동일 서명, ARM64·x86_64 JNI를 확인했습니다. Android 11의 전체 사이클은 64차 대비 이번 표본에서 단축되지 않았습니다. 갤럭시 실기기와 블루스택의 실제 판매 앱은 미검증입니다. [검증과 측정 범위](검증_결과.md)

[이전 공개 사본](https://github.com/PUVKID/PXE-Touch-Macro-Project/tree/943440ef61e75fd0686f0792b009bc1184e4c8c3/54%EC%B0%A8/source)의 필수 글꼴을 같은 위치에 두고 [빌드 안내](source/빌드방법.txt)를 따르세요.
