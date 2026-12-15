# PXE 61차 · 6.1.0

[English](../en/docs/pxe61.md) · [검증 결과](검증_결과.md) · [60차와 비교](직전비교.md) · [소스](source/)

**상품 상세의 제목과 오른쪽 원형 하트를 함께 확인**합니다. 이미 찜한 상품을 건너뛰고, 신규 상품은 설정한 반복을 끝낸 뒤 찜 상태를 다시 확인합니다.

| 읽기 수준 | 내용 |
| --- | --- |
| [LEVEL 1](#user-content-reading-level-1) | 상세 화면의 찜 상태 |
| [LEVEL 2](#user-content-reading-level-2) | 판별 결과별 동작 |
| [LEVEL 3](#user-content-reading-level-3) | 설정과 이전 프로필 |
| [LEVEL 4](#user-content-reading-level-4) | 원형 하트, 캡처, OCR 처리 |
| [LEVEL 5](#user-content-reading-level-5) | 시험 결과와 측정 범위 |

<a name="reading-level-1"></a>

## LEVEL 1 · 입문

같은 제목의 상품이 목록에 여럿 있어도 상세 화면에 들어가 찜 상태를 구별합니다. 목록의 썸네일 하트는 찜 입력 대상으로 쓰지 않습니다.

<a name="reading-level-2"></a>

## LEVEL 2 · 초급

| 상세 원형 하트 상태 | 동작 |
| --- | --- |
| 빨간 채움 확인 | 매크로를 시작하지 않고 다음 후보 확인 |
| 테두리 상태 확인 | 매크로를 끝낸 뒤에만 다시 확인해 여전히 테두리일 때 한 번 누름 |
| 위치나 상태 불명확 | 찜 입력 보류 |

<a name="reading-level-3"></a>

## LEVEL 3 · 중급

탐지 설정의 **찜한 상품 건너뛰기**를 사용합니다. 기존 링크 확인 사용 프로필은 찜 확인 모드로 이관됩니다. 반복 횟수, 대기 시간, 탐지 조건은 기존 설정에서 읽습니다. 61차의 중복 방지 흐름에서는 공유와 URL 복사 메뉴, 클립보드 읽기, 링크 저장 경로가 제거됐습니다. [검증 결과](검증_결과.md)

<a name="reading-level-4"></a>

## LEVEL 4 · 고급

[실행 흐름](source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java)은 현재 상세 화면의 제목과 오른쪽 원형 테두리를 우선 확인합니다. 원형 하트 조건이 성립하지 않을 때는 기존 찜 레이블 옆 하트도 확인할 수 있습니다. [Rust JNI](source/android-native/src/lib.rs)는 픽셀을 한 번 분류해 테두리와 채움을 판단합니다. OCR 입력에는 제한된 범위에서 기존 비트맵을 재사용합니다. 새 캡처의 마지막 터치 영역이 동일할 때만 추가 OCR 생략을 허용합니다. 이번 실제 반복 시험에서는 그 조건이 성립하지 않았습니다.

<a name="reading-level-5"></a>

## LEVEL 5 · 전문가

단위 검사 **138개**, Android 계측 **16개**, lint, 기존 서명과 ARM64·x86_64 JNI를 확인했습니다. 같은 격리 Android 12 OCR 시험의 시작부터 뒤로가기까지 중앙값은 **16.335초 → 13.360초**였습니다. 각 차수 3회 측정입니다. 실제 상품 앱과 실기기 운용은 시험 범위 밖입니다. [직전 비교](직전비교.md)

빌드에 필요한 글꼴은 [이전 공개 소스](https://github.com/PUVKID/PXE-Touch-Macro-Project/tree/943440ef61e75fd0686f0792b009bc1184e4c8c3/54%EC%B0%A8/source)에서 가져와 같은 경로에 두고 [빌드 안내](source/빌드방법.txt)를 따르세요.
