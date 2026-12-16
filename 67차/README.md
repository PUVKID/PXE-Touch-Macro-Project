# PXE 67차 · 6.7.0

[English](../en/docs/pxe67.md) · [소스](source/) · [검증 결과](검증_결과.md)

| 읽기 수준 | 내용 |
| --- | --- |
| [LEVEL 1 · 입문](#user-content-reading-level-1) | 1~6순위 탐지 |
| [LEVEL 2 · 초급](#user-content-reading-level-2) | 이미 찜한 상품의 처리 |
| [LEVEL 3 · 중급](#user-content-reading-level-3) | 66차와 67차의 순회 차이 |
| [LEVEL 4 · 고급](#user-content-reading-level-4) | 작은 글자·사진 재탐지 |
| [LEVEL 5 · 전문가](#user-content-reading-level-5) | 검증 범위 |

<a name="reading-level-1"></a>

## LEVEL 1 · 입문

탐지 영역에 최대 6개를 지정할 수 있습니다. 글자 인식 미리보기에서 확인할 순위를 고릅니다. 여러 글자를 등록한 경우 미리보기는 첫 글자를 사용하고, 실제 탐지는 등록한 글자를 모두 확인합니다.

<a name="reading-level-2"></a>

## LEVEL 2 · 초급

| 목록 상황 | 동작 |
| --- | --- |
| 이미 찜한 상품 | 하트 상태를 유지하고 다음 후보로 이동 |
| 미찜 상품의 매크로 완료 | 뒤로 돌아가 동일한 카드를 찾아 빈 하트에 한 번 입력 |
| 같은 목록에 다음 후보가 있음 | 대기로 들어가기 전에 지정 순위를 다시 확인 |
| 모든 지정 순위를 확인함 | 기존에 설정한 새로고침 간격과 완료 후 대기를 적용 |

<a name="reading-level-3"></a>

## LEVEL 3 · 중급

66차는 ‘글자만’ 모드에서 첫 상품을 처리하면 설정된 새로고침 대기에 들어갔습니다. 67차는 찜 건너뛰기와 여러 영역이 설정된 경우 다음 후보를 확인하고, 처리할 후보가 남아 있는 동안 목록 순회를 계속합니다.

<a name="reading-level-4"></a>

## LEVEL 4 · 고급

| 경로 | 처리 |
| --- | --- |
| [글자 탐지](source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java) | 앞 순위가 건너뛰어지거나 주기적 새로고침이 일어나도 작은 글자 재탐색 프로필을 진행 |
| [OCR 입력 배치](source/android-native/src/atlas.rs) | 2~6개 영역의 배율과 열 배치를 Rust에서 계산. Java 경로와 같은 픽셀 한도와 순서 사용 |
| [사진 탐지](source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java) | 캡처가 오래되면 현재 순위에서 새 캡처로 다시 확인 |

<a name="reading-level-5"></a>

## LEVEL 5 · 전문가

[검증 결과](검증_결과.md)에 기기 환경, 시험 수, 성능 관측, 남은 범위를 기록했습니다. 동일 화면에 시각적으로 구별할 수 없는 두 카드가 있을 때는 안전한 찜 대상을 확정할 수 없습니다. 공개 소스 빌드 시 [이전 공개 사본](https://github.com/PUVKID/PXE-Touch-Macro-Project/tree/943440ef61e75fd0686f0792b009bc1184e4c8c3/54%EC%B0%A8/source)의 필수 글꼴을 같은 위치에 두고 [빌드 안내](source/빌드방법.txt)를 따릅니다.
