<!-- ky-reader:start -->
<p align="center"><a href="../README.md"><img src="../assets/ky/mark.svg" alt="Home" width="24"/></a> &nbsp; <a href="README.md">한국어</a> &nbsp; · &nbsp; <a href="../en/README.md">English overview</a> &nbsp; · &nbsp; <a href="https://puvkid.github.io/PUVKID/?lang=ko#project=PXE-Touch-Macro-Project&amp;view=doc&amp;file=31%EC%B0%A8%2FREADME.md"><strong>웹에서 보기 ↗</strong></a></p>
<p align="center"><a href="../docs/%EC%9D%BD%EA%B8%B0%EC%95%88%EB%82%B4/%EB%A0%88%EB%B2%A81.md"><img src="../assets/ky/l1.svg" alt="Level 1 · Beginner" width="16%"/></a> <a href="../docs/%EC%9D%BD%EA%B8%B0%EC%95%88%EB%82%B4/%EB%A0%88%EB%B2%A82.md"><img src="../assets/ky/l2.svg" alt="Level 2 · Explorer" width="16%"/></a> <a href="../docs/%EC%9D%BD%EA%B8%B0%EC%95%88%EB%82%B4/%EB%A0%88%EB%B2%A83.md"><img src="../assets/ky/l3.svg" alt="Level 3 · Practitioner" width="16%"/></a> <a href="../docs/%EC%9D%BD%EA%B8%B0%EC%95%88%EB%82%B4/%EB%A0%88%EB%B2%A84.md"><img src="../assets/ky/l4.svg" alt="Level 4 · Advanced" width="16%"/></a> <a href="../docs/%EC%9D%BD%EA%B8%B0%EC%95%88%EB%82%B4/%EB%A0%88%EB%B2%A85.md"><img src="../assets/ky/l5.svg" alt="Level 5 · Expert" width="16%"/></a></p>
<p align="center"><img src="../assets/ky/rule.svg" alt="" width="560"/></p>
<!-- ky-reader:end -->

# PXE 31차 · 3.1.0

<img src="../assets/ky/section.svg" width="46" height="5" alt=""/>


31차 3.1.0은 작은 글자의 입력 영역·확대·어두운 배경 명암을 보정하고 인식 좌표를 원래 화면으로 복원합니다. 30차 디자인·매크로 기능·저장 형식과 기존 OCR 모델은 유지합니다.

| 항목 | 현재 동작 | 확인 | 한계 |
| :---: | :--- | :--- | :--- |
| **작은 글자** | 탐지 영역+주변 문맥을 최대 2배 확대 | 한 번의 캡처와 한 번의 OCR | 추가 모델/서버/재추론 없음 |
| **어두운 배경** | 64개 표본의 중앙 밝기가 96 미만이면 RGB 반전 | 확대와 같은 Canvas 출력에서 처리·알파 보존 | 화면 자체 색은 변경하지 않음 |
| **좌표·원문** | 실제 화면 좌표 역변환·정확 원문 | Adobe≠어도비≠ADOBE | 붙어 있는 AdobePro의 일부 선택 거절 |
| **우선영역** | 지정 영역 합집합으로 1회 캡처·1회 추론 | 순번·1~6 우선 영역 유지 | 영역 밖을 글자 없음으로 단정하지 않음 |
| **메모리·제어** | 확대 목표 4M 픽셀·최대 2배 | 할당 거절 시 같은 원본을 사용하는 1회 경로 | 실제 OS 메모리 압박·추론 OOM 보장 아님 |
| **현재검사** | 단위 112·린트 0·장치 72개 고유 검사 | 작은 글자 전체/좁은 영역 각 18건·실제 터치 6건 | 60회 순차 인식은 장기 운용 보장이 아님 |

[사용 안내](사용안내.md) · [현재 검사](검증_결과.md) · [직전 비교](변경기록.md) · [전체 소스](source) · [파일 지문](파일정보.json)

| 읽기 수준 | 설명 |
| :--- | :--- |
| **[LEVEL 1 - Beginner](상세설명.md#user-content-reading-level-1)** | 작은 글자를 찾는 순서 |
| **[LEVEL 2 - Explorer](상세설명.md#user-content-reading-level-2)** | 작은 글자와 명암을 한 번에 보정 |
| **[LEVEL 3 - Practitioner](상세설명.md#user-content-reading-level-3)** | 속도 설정과 실행 경계 |
| **[LEVEL 4 - Advanced](상세설명.md#user-content-reading-level-4)** | 입력 소유권과 부분 화면의 증거 |
| **[LEVEL 5 - Expert](상세설명.md#user-content-reading-level-5)** | 재현 결과와 속도·안정성 해석 |

공용 APK는 PXE_31차_v3.1.0_공용.apk, 설치 ZIP은 PXE_31차_v3.1.0_공용.zip, 전체 소스는 PXE_31차_전체소스.zip입니다.

Android 11 이상 ARM64/x86_64, 기존 패키지·동일 서명 업데이트입니다. 납품 3개 파일은 로컬에 제공하고 공개 저장소에는 소스·빌드 방법·지문·설명을 제공합니다. 30차 원본은 보존합니다.
