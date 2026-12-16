# PXE 63차 · 6.3.0

[English](../en/docs/pxe63.md) · [검증 결과](검증_결과.md) · [62차와 비교](직전비교.md) · [소스](source/)

**목록으로 돌아온 뒤 상품의 열과 행이 달라져도 같은 카드가 확인되면 한 번만 찜합니다.**

| 수준 | 읽을 내용 |
| --- | --- |
| [LEVEL 1](#user-content-reading-level-1) | 위치가 바뀐 카드 |
| [LEVEL 2](#user-content-reading-level-2) | 입력을 허용하거나 보류하는 조건 |
| [LEVEL 3](#user-content-reading-level-3) | 합성 Android 시험 |
| [LEVEL 4](#user-content-reading-level-4) | Rust 픽셀 비교와 좌표 이동 |
| [LEVEL 5](#user-content-reading-level-5) | 검증 결과와 한계 |

<a name="reading-level-1"></a>

## LEVEL 1 · 입문

상세 화면에서 반복을 마치고 목록으로 돌아오면 상품이 다른 열이나 행에 있을 수 있습니다. PXE는 목록을 다시 확인하고 처음과 같은 카드에만 찜을 누릅니다.

<a name="reading-level-2"></a>

## LEVEL 2 · 초급

| 상황 | 동작 |
| --- | --- |
| 늦게 표시된 목록에서 같은 카드와 테두리 하트를 확인 | 새 위치의 하트를 한 번 누름 |
| 카드가 가려지거나 구분할 수 있는 후보가 하나로 좁혀지지 않음 | 찜 입력 보류 |
| 이미 찜했거나 입력이 취소됨 | 찜 입력 생략 |

<a name="reading-level-3"></a>

## LEVEL 3 · 중급

**찜한 상품 건너뛰기**가 켜진 합성 목록에서 신규 상품의 매크로를 15회 실행했습니다. 복귀를 늦추고 카드의 열과 세로 위치를 바꾼 뒤 해당 하트 1회, 다른 상품 하트 0회를 확인했습니다. [계측 시험](source/app/src/androidTest/java/kr/yunseok/touchmacro/ListWishlist61Test.java)

<a name="reading-level-4"></a>

## LEVEL 4 · 고급

[MacroService](source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java)는 진입 전에 사진·가격·제목 영역의 픽셀과 하트 위치를 읽습니다. [Rust JNI](source/android-native/src/lib.rs)는 복귀 후 카드 픽셀을 현재 캡처에서 찾아 위치 차이를 계산합니다. 이 차이로 하트 영역을 옮긴 뒤 창과 가림 상태를 재확인합니다.

<a name="reading-level-5"></a>

## LEVEL 5 · 전문가

단위 검사 **138개**, Android 계측 **14개**, lint와 ARM64·x86_64 JNI, 기존 서명을 확인했습니다. 사용자 제공 화면의 정적 판정은 같은 기준에서 **5/9 → 9/9**였습니다. 실제 입력은 합성 에뮬레이터에서 확인했습니다. [검증 조건과 재시험](검증_결과.md)

[이전 공개 사본](https://github.com/PUVKID/PXE-Touch-Macro-Project/tree/943440ef61e75fd0686f0792b009bc1184e4c8c3/54%EC%B0%A8/source)의 글꼴을 같은 상대 경로에 두고 [빌드 안내](source/빌드방법.txt)를 따르세요.
