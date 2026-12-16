# PXE 66차 · 6.6.0

[English](../en/docs/pxe66.md) · [검증 결과](검증_결과.md) · [65차와 비교](직전비교.md) · [소스](source/)

**상품명과 등록 사진으로 목록을 탐색합니다. 같은 화면에 남은 미찜 상품은 새로고침 없이 이어서 처리합니다.**

| 읽기 수준 | 내용 |
| --- | --- |
| [LEVEL 1 · 입문](#user-content-reading-level-1) | 사진 등록과 탐지 방식 |
| [LEVEL 2 · 초급](#user-content-reading-level-2) | 순위와 반복 설정이 적용되는 순서 |
| [LEVEL 3 · 중급](#user-content-reading-level-3) | 두 상품을 이어서 처리한 시험 |
| [LEVEL 4 · 고급](#user-content-reading-level-4) | 사진 비교, 작은 글자, 캡처 간격 |
| [LEVEL 5 · 전문가](#user-content-reading-level-5) | 수치와 검증 범위 |

<a name="reading-level-1"></a>

## LEVEL 1 · 입문

‘상품 사진’에서 기기에 있는 사진을 최대 **6장** 등록할 수 있습니다. 처음 등록하면 ‘글자 또는 사진’ 모드가 켜집니다. 등록 사진은 앱 내부에 저장합니다.

| 모드 | 목록에서 찾는 대상 |
| --- | --- |
| 글자만 | 설정한 검색어와 일치하는 상품명 |
| 글자 또는 사진 | 상품명 또는 등록 사진과 일치하는 썸네일 |
| 사진만 | 등록 사진과 일치하는 썸네일 |

<a name="reading-level-2"></a>

## LEVEL 2 · 초급

같은 우선순위에 글자 후보와 사진 후보가 있으면 글자를 먼저 확인합니다. 사진으로 찾은 상품에는 **기본 매크로와 기본 반복 횟수**를 적용합니다.

| 화면 상황 | 처리 |
| --- | --- |
| 이미 찜한 카드가 보임 | 하트를 그대로 두고 다음 순위를 확인 |
| 미찜 상품에서 반복 실행을 마침 | 목록으로 돌아와 같은 카드와 빈 하트를 확인한 뒤 한 번 입력 |
| 글자 또는 사진 모드에서 찜 기능이 켜져 있고 같은 화면에 미찜 후보가 남음 | 1순위부터 다시 찾아 다음 상품을 실행 |
| 현재 화면에 처리할 후보가 없음 | 설정된 새로고침 대기를 적용 |

<a name="reading-level-3"></a>

## LEVEL 3 · 중급

| 시험 장면 | 확인한 결과 |
| --- | --- |
| 글자로 찾은 카드와 사진으로 찾은 카드가 같은 화면에 있음 | 각각 15회 실행한 뒤 두 카드를 찜하고 중간 새로고침은 0회 |
| 복귀할 때 대상 카드의 위치가 바뀜 | 같은 카드를 다시 확인해 대상 하트만 입력 |
| 썸네일이 작거나 다른 사진이 함께 보임 | 작은 대상 썸네일을 찾아 다른 사진은 건너뜀 |

[합성 사진 시험](source/app/src/androidTest/java/kr/yunseok/touchmacro/ProductPhoto66Test.java) · [환경별 결과](검증_결과.md)

<a name="reading-level-4"></a>

## LEVEL 4 · 고급

| 구현 | 확인하는 조건 |
| --- | --- |
| [사진 등록](source/app/src/main/java/kr/yunseok/touchmacro/ProductPhotos.java) · [Rust 사진 비교](source/android-native/src/photo.rs) | 등록 사진을 앱 내부 PNG로 저장하고 캡처의 썸네일 후보와 비교 |
| [OCR 검색](source/app/src/main/java/kr/yunseok/touchmacro/OcrSearchIndex.java) · [입력 전처리](source/app/src/main/java/kr/yunseok/touchmacro/OcrInput.java) | 작은 영역에서 놓친 글자를 다른 확대·보간 설정으로 재인식하고 정렬된 두 줄을 대조 |
| [목록 실행](source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java) · [Rust 하트 판정](source/android-native/src/lib.rs) | 복귀 카드의 이미지·텍스트를 확인하고 하트 판정 영역의 화면 경계와 위젯 겹침을 검사 |
| [캡처 조절](source/app/src/main/java/kr/yunseok/touchmacro/CapturePacer.java) | Android 11 기본 간격 1,040ms. 거부 시 대기를 두 배로 늘리고 응답 기준 1,100ms 하한 적용 |

<a name="reading-level-5"></a>

## LEVEL 5 · 전문가

Android 11의 동일 720×1280 합성 목록에서 6순위 진입부터 15회 실행·복귀·찜까지 걸린 시간의 중앙값은 64차 **21.79초**, 65차 **22.29초**, 66차 **20.52초**였습니다. 작은 글자 130건은 Android 11과 12에서 각각 **128건**을 인식했고, 누락은 8px 표본에 한정됐습니다. 갤럭시 실기기와 블루스택의 판매 앱은 미검증입니다. [검증 조건과 분모](검증_결과.md)

[이전 공개 사본](https://github.com/PUVKID/PXE-Touch-Macro-Project/tree/943440ef61e75fd0686f0792b009bc1184e4c8c3/54%EC%B0%A8/source)의 필수 글꼴을 같은 위치에 두고 [빌드 안내](source/빌드방법.txt)를 따르세요.
