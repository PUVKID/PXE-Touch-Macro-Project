<!-- ky-reader:start -->
<p align="center"><a href="../README.md"><img src="../assets/ky/mark.svg" alt="Home" width="24"/></a> &nbsp; <a href="README.md">한국어</a> &nbsp; · &nbsp; <a href="../en/README.md">English overview</a> &nbsp; · &nbsp; <a href="https://puvkid.github.io/PUVKID/?lang=ko#project=PXE-Touch-Macro-Project&amp;view=doc&amp;file=32%EC%B0%A8%2FREADME.md"><strong>웹에서 보기 ↗</strong></a></p>
<p align="center"><a href="../docs/%EC%9D%BD%EA%B8%B0%EC%95%88%EB%82%B4/%EB%A0%88%EB%B2%A81.md"><img src="../assets/ky/l1.svg" alt="Level 1 · Beginner" width="16%"/></a> <a href="../docs/%EC%9D%BD%EA%B8%B0%EC%95%88%EB%82%B4/%EB%A0%88%EB%B2%A82.md"><img src="../assets/ky/l2.svg" alt="Level 2 · Explorer" width="16%"/></a> <a href="../docs/%EC%9D%BD%EA%B8%B0%EC%95%88%EB%82%B4/%EB%A0%88%EB%B2%A83.md"><img src="../assets/ky/l3.svg" alt="Level 3 · Practitioner" width="16%"/></a> <a href="../docs/%EC%9D%BD%EA%B8%B0%EC%95%88%EB%82%B4/%EB%A0%88%EB%B2%A84.md"><img src="../assets/ky/l4.svg" alt="Level 4 · Advanced" width="16%"/></a> <a href="../docs/%EC%9D%BD%EA%B8%B0%EC%95%88%EB%82%B4/%EB%A0%88%EB%B2%A85.md"><img src="../assets/ky/l5.svg" alt="Level 5 · Expert" width="16%"/></a></p>
<p align="center"><img src="../assets/ky/rule.svg" alt="" width="560"/></p>
<!-- ky-reader:end -->

# PXE 32차 · 3.2.0

<img src="../assets/ky/section.svg" width="46" height="5" alt=""/>


**32차는 입력한 글자를 문구 안에서 찾는 방식으로 수정하고 네이비·옐로우 화면을 정리합니다.**

로고를 누르면 실행 중 컨트롤도 모두 접힙니다.

| 부분 | 32차 동작 | 확인 문서 |
| :---: | :--- | :---: |
| **글자 검색** | 배치 공백·줄바꿈·대소문자를 정규화한 포함 검색, 번역 없음 | [사용 안내](사용안내.md) |
| **실제 터치** | 해당 글자 구간의 OCR 좌표 선택 | [검증 결과](검증_결과.md) |
| **내부 화면** | 균일한 여러 줄 단축키와 설정 박스, 불필요한 선·안내 제거 | [변경 기록](변경기록.md) |
| **제어·복귀** | 작은 버튼, 전체 접기, 탭·스크롤 복원 | [현재 설명](상세설명.md) |
| **인식 기반** | 한 번의 캡처·Korean ML Kit 인식과 작은 글자 확대 유지 | [소스](source) |

[검증 결과](검증_결과.md) · [파일 정보](파일정보.json) · [빌드 방법](source/빌드방법.txt)

| 읽기 수준 | 내용 |
| :--- | :--- |
| **[LEVEL 1 - Beginner](상세설명.md#reading-level-1)** | 앱을 설정하고 실행하기 |
| **[LEVEL 2 - Explorer](상세설명.md#reading-level-2)** | 글자 포함 검색과 제어 방식 |
| **[LEVEL 3 - Practitioner](상세설명.md#reading-level-3)** | 설정 유지와 실제 검사 범위 |
| **[LEVEL 4 - Advanced](상세설명.md#reading-level-4)** | 정규화·좌표·화면 복원 구현 |
| **[LEVEL 5 - Expert](상세설명.md#reading-level-5)** | 실행 경계와 재현 한계 |

공용 APK: PXE_32차_v3.2.0_공용.apk · 설치 묶음: PXE_32차_v3.2.0_공용.zip · 전체 소스: PXE_32차_전체소스.zip

기존 패키지·서명으로 업데이트하며 31차 원본은 보존합니다. 납품 바이너리는 로컬에 제공하고 공개 자료에는 소스·설명·파일 지문을 제공합니다. AI 행동 모델은 포함하지 않습니다.

수년 무중단이나 모든 이미지의 완전한 인식은 보장하지 않습니다.
