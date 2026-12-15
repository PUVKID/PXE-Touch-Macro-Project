# PXE 62차 · 6.2.0

[English](../en/docs/pxe62.md) · [검증 결과](검증_결과.md) · [61차와 비교](직전비교.md) · [소스](source/)

**목록에서 찜 상태를 먼저 확인하고, 반복을 마친 뒤 같은 목록 카드에만 찜을 남깁니다.** 이미 빨간 하트인 카드는 상세로 들어가기 전에 건너뜁니다.

| 읽기 수준 | 내용 |
| --- | --- |
| [LEVEL 1](#user-content-reading-level-1) | 목록에서 시작해 목록으로 복귀 |
| [LEVEL 2](#user-content-reading-level-2) | 카드 상태에 따른 동작 |
| [LEVEL 3](#user-content-reading-level-3) | 설정과 합성 시험 |
| [LEVEL 4](#user-content-reading-level-4) | 카드 일치 확인과 복귀 처리 |
| [LEVEL 5](#user-content-reading-level-5) | 검증 결과와 적용 범위 |

<a name="reading-level-1"></a>

## LEVEL 1 · 입문

테두리 하트인 상품에 들어가 설정한 반복을 실행합니다. 목록으로 돌아온 뒤 같은 카드가 다시 확인되면 그 카드의 하트를 한 번 누릅니다.

<a name="reading-level-2"></a>

## LEVEL 2 · 초급

| 상황 | 동작 |
| --- | --- |
| 목록 카드의 하트가 빨간색 | 상세에 들어가기 전에 건너뜀 |
| 테두리 하트의 반복이 모두 끝남 | 목록에서 같은 카드를 재확인하고 한 번 찜 |
| 카드가 바뀌거나 가려짐, 또는 입력 취소 | 찜 입력을 생략하고 탐지를 이어감 |
| 매크로 마지막 동작에서 이미 목록으로 복귀 | 추가 뒤로가기 입력을 보내지 않음 |

<a name="reading-level-3"></a>

## LEVEL 3 · 중급

탐지 설정에서 **찜한 상품 건너뛰기**를 켭니다. 설정한 반복 횟수는 유지됩니다. Android 12 합성 3열 목록에서는 빨간 하트 후보를 건너뛰고, 테두리 하트 후보에 15회 입력한 뒤 목록에서 한 번 찜했습니다. [합성 계측 시험](source/app/src/androidTest/java/kr/yunseok/touchmacro/ListWishlist61Test.java)

<a name="reading-level-4"></a>

## LEVEL 4 · 고급

[MacroService](source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java)가 진입 전 카드의 이미지·가격·제목 영역과 하트 위치를 확보합니다. 복귀 뒤 [Rust JNI](source/android-native/src/lib.rs)의 영역 픽셀 비교와 하트 판별을 사용하고, 가림과 창 변경도 확인합니다. 같은 카드가 확정되면 한 번만 누릅니다. 이후 빨간 하트 확인이 실패해도 입력을 반복하지 않습니다.

<a name="reading-level-5"></a>

## LEVEL 5 · 전문가

원본 기록에서 단위 검사 **138개**, Android 계측 **7개**, lint, 기존 서명과 두 ABI의 JNI를 확인했습니다. 사용자 제공 사진은 로컬에서 정적 픽셀만 대조했고 실제 터치는 합성 화면에서 확인했습니다. 실제 상품 계정에서의 입력과 실기기 운용은 미검증입니다. [검증 결과](검증_결과.md)

필수 글꼴은 [이전 공개 사본](https://github.com/PUVKID/PXE-Touch-Macro-Project/tree/943440ef61e75fd0686f0792b009bc1184e4c8c3/54%EC%B0%A8/source)에서 받아 같은 상대 경로에 두고 [빌드 안내](source/빌드방법.txt)를 따르세요.
