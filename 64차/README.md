# PXE 64차 · 6.4.0

[English](../en/docs/pxe64.md) · [검증 결과](검증_결과.md) · [63차와 비교](직전비교.md) · [소스](source/)

**1~6순위의 작은 글자를 따로 읽고, 재확인에서도 높은 순위와 대상 창을 다시 확인합니다.**

| Level | 읽을 내용 |
| --- | --- |
| [LEVEL 1](#user-content-reading-level-1) | 작은 글자와 우선순위 |
| [LEVEL 2](#user-content-reading-level-2) | 다시 확인하는 조건 |
| [LEVEL 3](#user-content-reading-level-3) | 작은 글자와 창 전환 시험 |
| [LEVEL 4](#user-content-reading-level-4) | 타일 배치와 Rust 판정 |
| [LEVEL 5](#user-content-reading-level-5) | 검증 기록과 시간 비교 |

<a name="reading-level-1"></a>

## LEVEL 1 · 입문

가까이 있는 여러 탐지 박스에서 글자를 찾아도 설정한 순위대로 후보를 선택합니다. **인식 후 대상 창이 바뀌면 이전 좌표의 터치를 보류**합니다.

<a name="reading-level-2"></a>

## LEVEL 2 · 초급

| 상황 | 동작 |
| --- | --- |
| 즉시 입력을 끈 상태에서 후보 발견 | 새 캡처에서 1순위부터 그 후보까지 다시 확인 |
| 후보가 없는 탐지 | 다음 탐지에서 타일 순서를 뒤집고 이후 합집합 영역 사용 |
| 글자 획이나 더 높은 순위의 화면 증거 변경 | OCR 재확인 유지 |
| 대상 창 변경 또는 취소 | 기존 좌표의 입력 보류 |

<a name="reading-level-3"></a>

## LEVEL 3 · 중급

밝고 어두운 배경에 한글·영어·숫자·기호를 8~14px로 배치한 60건을 각 Android 환경에서 확인했습니다. 1~6순위 선택, 재확인 중 상위 후보 등장, 같은 앱의 새 창을 합성 화면에서 점검했습니다. [작은 글자와 우선순위 시험](source/app/src/androidTest/java/kr/yunseok/touchmacro/PriorityTiny64Test.java)

<a name="reading-level-4"></a>

## LEVEL 4 · 고급

[OcrInput](source/app/src/main/java/kr/yunseok/touchmacro/OcrInput.java)은 타일 결과를 원래 탐지 박스에 귀속시킵니다. 작은 박스는 기본 배율 4를 우선하고, Android 11의 밝은 22px 이하 박스는 최대 3.25배로 조정합니다. [MacroService](source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java)는 인식 시점의 창 ID·세대를 터치 단계까지 보존합니다. [Rust JNI](source/android-native/src/lib.rs)는 새 캡처의 획과 앞선 순위 증거를 대조합니다. 같은 카드의 찜 상태를 확인할 때 최신 탐지 캡처가 유효하면 별도 캡처를 줄입니다.

<a name="reading-level-5"></a>

## LEVEL 5 · 전문가

단위 검사 **138개**, Android 11·12 계측 **34개**, lint, 기존 서명과 ARM64·x86_64 JNI를 확인했습니다. 버튼 정보 없는 합성 OCR 15회와 뒤로가기 시험의 중앙값은 **26.318초 → 18.706초**, OCR 호출 중앙값은 **31회 → 18회**였습니다. 실제 계정과 실기기는 시험 범위 밖입니다. [측정 조건](직전비교.md)

[이전 공개 사본](https://github.com/PUVKID/PXE-Touch-Macro-Project/tree/943440ef61e75fd0686f0792b009bc1184e4c8c3/54%EC%B0%A8/source)의 필수 글꼴을 같은 경로에 두고 [빌드 안내](source/빌드방법.txt)를 따르세요.
