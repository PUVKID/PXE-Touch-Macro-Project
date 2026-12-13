# PXE 57차 · 5.7.0

[English](../en/docs/pxe57.md) · [검증 결과](검증_결과.md) · [56차와 비교](직전비교.md) · [소스](source/)

**검색어마다 저장한 매크로를 연결**할 수 있습니다. 같은 설정에서 하나는 지정한 매크로를 실행하고, 다른 하나는 기본 매크로를 실행할 수 있습니다.

| 읽기 수준 | 내용 |
| --- | --- |
| [LEVEL 1](#user-content-reading-level-1) | 검색어별 동작 |
| [LEVEL 2](#user-content-reading-level-2) | 매크로 선택 규칙 |
| [LEVEL 3](#user-content-reading-level-3) | 설정·저장·실행 확인 |
| [LEVEL 4](#user-content-reading-level-4) | 검색 결과와 매크로 연결, 위젯 표시 |
| [LEVEL 5](#user-content-reading-level-5) | 호환성과 검증 결과 |

<a name="reading-level-1"></a>

## LEVEL 1 · 입문

여러 검색어를 감시할 때 각각 다른 버튼을 누르게 할 수 있습니다. 별도로 지정하지 않은 검색어는 탐지 설정의 기본 매크로를 사용합니다. [글자별 지정 화면](화면/57_word_macros.png)

<a name="reading-level-2"></a>

## LEVEL 2 · 초급

| 상황 | 동작 |
| --- | --- |
| 저장 매크로 연결 | 해당 검색어가 선택되면 연결된 매크로 실행 |
| 연결 없이 저장 | 기본 매크로 실행 |
| 연결된 매크로가 삭제됨 | 실행 전 연결할 매크로를 다시 선택하라는 안내 표시 |
| 여러 검색어가 감지됨 | 기존 영역·검색어 우선순위와 중복 방지 적용 |

매크로 선택이 달라져도 탐지 설정에 지정한 반복 횟수를 사용합니다.

<a name="reading-level-3"></a>

## LEVEL 3 · 중급

탐지 설정에서 **여러 글자 중 하나 찾기**를 켜고 검색어를 한 줄에 하나씩 입력합니다. **글자별 매크로 지정**을 열어 일부 검색어에 저장된 매크로를 연결하고 나머지는 기본값으로 둔 뒤 저장합니다. 각 검색어가 나타나는 시험 화면에서 두 매크로가 서로 다른 버튼을 누르는지 확인할 수 있습니다.

| 정상 실행 | 성공 완료 | 오류 | 반복 숫자 |
| :---: | :---: | :---: | :---: |
| [청록→보라 진행 바](화면/57_progress_run.png) | [완료 테두리](화면/57_progress_completed.png) | [붉은 진행 바와 테두리](화면/57_progress_error.png) | [1/2 정렬](화면/57_1of2_compact.png) |

<a name="reading-level-4"></a>

## LEVEL 4 · 고급

[WatchConfig](source/app/src/main/java/kr/yunseok/touchmacro/WatchConfig.java)는 검색어별 연결을 설정에 저장합니다. [WatchStore](source/app/src/main/java/kr/yunseok/touchmacro/WatchStore.java)는 실행 전에 각 검색어의 매크로를 찾고, 같은 이름은 한 번 준비해 재사용합니다. [MacroService](source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java)는 기존 탐지 순서에서 선택한 검색어에 대응하는 매크로를 실행합니다.

[RepeatProgress](source/app/src/main/java/kr/yunseok/touchmacro/RepeatProgress.java)는 정상 진행과 오류에 다른 그라데이션을 씁니다. Android 애니메이션이 켜져 있을 때 성공 종료의 테두리 점멸을 유지합니다. 테두리의 색은 [Rust](source/android-native/src/lib.rs)로 보간하며, 네이티브 라이브러리를 읽을 수 없으면 Java에서 계산합니다. [RepeatCounter](source/app/src/main/java/kr/yunseok/touchmacro/RepeatCounter.java)는 각 숫자의 실제로 그려지는 폭과 좌우 여백을 고려해 중앙 슬래시 양쪽에 배치합니다.

<a name="reading-level-5"></a>

## LEVEL 5 · 전문가

기존 프로필 불러오기, 연결 저장·해제, 검색어 순서 변경과 삭제를 확인했습니다. 단위 **137개**, Android 12 에뮬레이터 계측 **44개**, lint와 APK 서명을 확인했습니다. OCR 반복에서는 **15회 터치, 뒤로가기 1회, 위젯 누락 0/927프레임**을 기록했습니다. [검증 결과](검증_결과.md)

빌드에 필요한 글꼴은 [기존 공개 사본](https://github.com/PUVKID/PXE-Touch-Macro-Project/tree/943440ef61e75fd0686f0792b009bc1184e4c8c3/54%EC%B0%A8/source)의 `app/src/main/res/font/nanum_gothic_bold.ttf`입니다. 이 차수 소스의 같은 경로에 복사하고 [빌드 안내](source/빌드방법.txt)에 따라 `PXE_GRADLE`에 Gradle 8.13을 지정하세요.
