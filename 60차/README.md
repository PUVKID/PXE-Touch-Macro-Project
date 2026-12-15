# PXE 60차 · 6.0.0

[English](../en/docs/pxe60.md) · [검증 결과](검증_결과.md) · [59차와 비교](직전비교.md) · [소스](source/)

**이미 찜한 상품은 건너뛰고, 새 상품은 반복을 끝낸 뒤 한 번 찜**합니다. 상품 상세 화면의 하트를 확인하는 선택 기능입니다.

| 읽기 수준 | 내용 |
| --- | --- |
| [LEVEL 1](#user-content-reading-level-1) | 빨간 하트와 테두리 하트 |
| [LEVEL 2](#user-content-reading-level-2) | 상태별 동작 |
| [LEVEL 3](#user-content-reading-level-3) | 설정과 합성 시험 |
| [LEVEL 4](#user-content-reading-level-4) | OCR 경계와 입력 직전 재검증 |
| [LEVEL 5](#user-content-reading-level-5) | 검증 수치와 한계 |

<a name="reading-level-1"></a>

## LEVEL 1 · 입문

같은 제목이 목록에 두 번 나와도 상세 화면의 찜 상태로 구별합니다. 이미 빨간 하트인 상품에서는 목록으로 돌아갑니다.

<a name="reading-level-2"></a>

## LEVEL 2 · 초급

| 상세 화면 상태 | 동작 |
| --- | --- |
| 빨간 하트 | 현재 후보를 건너뜀 |
| 테두리 하트 | 설정된 반복 완료 후 다시 확인해 테두리 상태일 때만 한 번 터치 |
| 상태를 판별할 수 없음 | 하트 터치를 보류하고 이유를 표시 |

<a name="reading-level-3"></a>

## LEVEL 3 · 중급

**탐지 설정 → 세부 설정 → 찜한 상품 건너뛰기**를 켭니다. 이 모드는 글자를 눌러 상세 화면에 들어가는 설정이 필요하며 링크 기반 중복 방지와는 한 번에 하나만 사용할 수 있습니다. 합성 시험 앱에서 빨간 하트를 먼저 건너뛰고, 테두리 하트인 후보에서 15회 터치 후 한 번만 찜했습니다. 탐지를 다시 시작했을 때 두 후보를 모두 건너뛰었습니다. [합성 계측 시험](source/app/src/androidTest/java/kr/yunseok/touchmacro/Wishlist60Test.java)

<a name="reading-level-4"></a>

## LEVEL 4 · 고급

[MacroService](source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java)가 접근성 정보에서 **찜** 글자를 찾고, 확인하지 못하면 OCR로 대체합니다. 하트는 글자 왼쪽 영역에서 판별합니다. [OcrNative](source/app/src/main/java/kr/yunseok/touchmacro/OcrNative.java)는 [Rust JNI](source/android-native/src/lib.rs)로 테두리 하트와 붉은 채움을 구분합니다. 합성 시험에서는 빈 영역과 빨간 사각형을 하트로 판정하지 않았습니다. 터치 전 같은 창과 하트 상태를 다시 확인하고, 터치 뒤 빨간 채움을 확인합니다.

<a name="reading-level-5"></a>

## LEVEL 5 · 전문가

격리된 Android 12 에뮬레이터의 기록에서 단위 검사 **138개**, Android 계측 **11개**, lint, 서명과 두 ABI의 JNI를 확인했습니다. 접근성 버튼 정보가 없는 같은 화면에서 15회 터치와 뒤로가기까지 세 번씩 측정한 원자료는 [직전 비교](직전비교.md)에 있습니다. 실제 상품 앱과 실기기 터치는 시험 범위 밖입니다.

빌드에 필요한 글꼴은 [이전 공개 소스](https://github.com/PUVKID/PXE-Touch-Macro-Project/tree/943440ef61e75fd0686f0792b009bc1184e4c8c3/54%EC%B0%A8/source)에서 가져와 같은 경로에 두고 [빌드 안내](source/빌드방법.txt)를 따르세요.
