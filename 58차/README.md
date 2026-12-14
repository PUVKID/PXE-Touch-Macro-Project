# PXE 58차 · 5.8.0

[English](../en/docs/pxe58.md) · [검증 결과](검증_결과.md) · [57차와 비교](직전비교.md) · [소스](source/)

**검색어마다 전체 반복 횟수를 다르게 설정**할 수 있습니다. 같은 저장 매크로를 연결해도 검색어마다 지정한 횟수를 적용합니다.

| 읽기 수준 | 내용 |
| --- | --- |
| [LEVEL 1](#user-content-reading-level-1) | 같은 매크로를 다르게 반복 |
| [LEVEL 2](#user-content-reading-level-2) | 지정 횟수와 공통 기본값 |
| [LEVEL 3](#user-content-reading-level-3) | 설정과 실제 터치 확인 |
| [LEVEL 4](#user-content-reading-level-4) | 설정 저장과 Rust의 횟수 결정 |
| [LEVEL 5](#user-content-reading-level-5) | 검증 결과와 측정 범위 |

<a name="reading-level-1"></a>

## LEVEL 1 · 입문

공통 횟수를 2회로 설정한 뒤 검색어 A에는 3회를 지정하고 검색어 B는 빈칸으로 두면, 같은 매크로를 각각 세 번과 두 번 실행할 수 있습니다. 위젯은 각 실행의 완료 횟수를 **3/3**, **2/2**처럼 표시합니다.

<a name="reading-level-2"></a>

## LEVEL 2 · 초급

| 검색어별 반복 입력 | 실행 횟수 |
| --- | --- |
| 1~100,000 사이 정수 | 해당 검색어에 지정한 횟수 |
| 빈칸 | 탐지 설정의 공통 기본 횟수 |
| 이전 버전에서 저장한 프로필 | 검색어별 값이 없으면 공통 기본 횟수 |

검색어에 연결된 매크로의 동작 정의와 반복 횟수는 별도로 관리합니다.

<a name="reading-level-3"></a>

## LEVEL 3 · 중급

탐지 설정에서 **여러 글자 중 하나 찾기**를 켜고 검색어를 한 줄에 하나씩 입력합니다. **글자별 매크로 지정**을 열어 한 검색어에 3을 입력하고 다른 검색어는 빈칸으로 둡니다. 공통 기본 횟수를 2로 저장한 뒤 각 검색어가 나타나는 시험 화면에서 실제 터치 횟수와 위젯의 완료 숫자를 확인합니다. 설정 화면의 7회는 입력 예시입니다. [반복 횟수 입력 화면](화면/58_word_repeats.png)

<a name="reading-level-4"></a>

## LEVEL 4 · 고급

[WatchConfig](source/app/src/main/java/kr/yunseok/touchmacro/WatchConfig.java)가 정규화한 검색어에 반복 값을 연결합니다. [WatchStore](source/app/src/main/java/kr/yunseok/touchmacro/WatchStore.java)는 같은 저장 매크로의 정의를 재사용하면서 검색어별 실행 횟수를 별도 계획에 담습니다. [WatchRepetitions](source/app/src/main/java/kr/yunseok/touchmacro/WatchRepetitions.java)가 JNI로 [Rust](source/android-native/src/lib.rs)의 횟수 결정을 호출합니다. 내부 값 0은 미지정이며, Rust 라이브러리를 불러올 수 없으면 Java가 같은 규칙을 적용합니다.

<a name="reading-level-5"></a>

## LEVEL 5 · 전문가

원본 기록에서 단위 검사 **137개**, Android 12 에뮬레이터 계측 **46개**, OCR 터치 **15회**, 뒤로가기 1회, 위젯 누락 **0/913프레임**을 확인했습니다. 위젯 조작 첫 시험은 ML Kit 타이머 문제로 중단됐고 같은 APK로 재검해 통과했습니다. [검증 결과](검증_결과.md)

빌드에 필요한 글꼴은 [이전 공개 사본](https://github.com/PUVKID/PXE-Touch-Macro-Project/tree/943440ef61e75fd0686f0792b009bc1184e4c8c3/54%EC%B0%A8/source)의 `app/src/main/res/font/nanum_gothic_bold.ttf`입니다. 이 차수의 같은 상대 경로에 복사하고 [빌드 안내](source/빌드방법.txt)에 따라 `PXE_GRADLE`에 Gradle 8.13을 지정하세요.
