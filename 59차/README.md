# PXE 59차 · 5.9.0

[English](../en/docs/pxe59.md) · [검증 결과](검증_결과.md) · [58차와 비교](직전비교.md) · [소스](source/)

**검색어가 같아도 상품 링크가 다르면 별도로 처리**합니다. 이미 완료한 링크를 만나면 목록으로 돌아가 다음 후보를 확인합니다. 탐지 설정에서 이 기능을 켜거나 끌 수 있습니다.

| 읽기 수준 | 내용 |
| --- | --- |
| [LEVEL 1](#user-content-reading-level-1) | 같은 이름의 상품 구분 |
| [LEVEL 2](#user-content-reading-level-2) | 링크 확인 결과별 동작 |
| [LEVEL 3](#user-content-reading-level-3) | 기능 설정과 시험 흐름 |
| [LEVEL 4](#user-content-reading-level-4) | 복사 확인, 후보 이동, 완료 기록 |
| [LEVEL 5](#user-content-reading-level-5) | 시험 결과와 검증 범위 |

<a name="reading-level-1"></a>

## LEVEL 1 · 입문

목록에서 같은 문구가 여러 번 나타나면 상세 화면에서 복사한 링크를 기준으로 구분합니다. 한 번 처리한 상품을 다시 만나도 다음 후보를 이어서 찾을 수 있습니다.

<a name="reading-level-2"></a>

## LEVEL 2 · 초급

| 링크 상태 | 동작 |
| --- | --- |
| 새 링크 확인 | 설정한 매크로 실행 |
| 완료 이력이 있는 링크 | 목록으로 돌아가 다음 후보 확인 |
| 복사 시간이 맞지 않거나 링크가 올바르지 않음 | 해당 상품의 매크로 시작 보류 |

<a name="reading-level-3"></a>

## LEVEL 3 · 중급

**탐지 설정 → 세부 설정 → 공유 후 링크 확인으로 중복 방지**를 켜고 저장합니다. 시험 화면에서는 상세 스크롤 → 공유 → 링크 복사를 실제로 수행했습니다. 같은 표시 문구에 서로 다른 두 합성 링크를 두어 각각 실행됐는지 확인했고, 탐지를 중지하고 다시 시작한 뒤 이미 완료한 후보를 만나면 다음 후보로 이동하는지 확인했습니다. [합성 상품 시험 화면](화면/59_product_fixture.png)

<a name="reading-level-4"></a>

## LEVEL 4 · 고급

[ProductClipboardActivity](source/app/src/main/java/kr/yunseok/touchmacro/ProductClipboardActivity.java)가 공유 후 새 복사의 타임스탬프를 확인합니다. [ProductLinks](source/app/src/main/java/kr/yunseok/touchmacro/ProductLinks.java)는 상품을 구별하는 경로와 쿼리를 유지하고 추적 파라미터(utm_*, gclid, fbclid)를 제거한 뒤 SHA-256을 계산합니다. 기기 SQLite에는 대상 앱의 패키지 이름과 정규화한 상품 링크의 SHA-256 해시를 별도 열에 저장합니다. 복사한 원문은 Android 클립보드에 남을 수 있습니다. [Rust 경로](source/android-native/src/lib.rs)는 복사 시각 검증과 다음 후보 결정에 연결됩니다.

<a name="reading-level-5"></a>

## LEVEL 5 · 전문가

단위 검사 **137개**, Android 12 계측 **49개**, lint와 서명 검증을 확인했습니다. 기존 OCR 시험은 터치 15회, 뒤로가기 1회, 위젯 누락 **0/929프레임**이었습니다. 합성 시험 앱을 사용했고 실기기와 사용자 상품 앱은 시험 범위 밖입니다. 이전 완료 이력을 새 기록에 소급 적용할 자료는 없습니다. [검증 결과](검증_결과.md)

빌드에 필요한 글꼴은 [이전 공개 소스](https://github.com/PUVKID/PXE-Touch-Macro-Project/tree/943440ef61e75fd0686f0792b009bc1184e4c8c3/54%EC%B0%A8/source)에서 가져와 같은 상대 경로에 두고 [빌드 안내](source/빌드방법.txt)를 따르세요.
