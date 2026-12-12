<!-- ky-reader:start -->
<p align="center"><a href="../README.md"><img src="../assets/ky/mark.svg" alt="Home" width="24"/></a> &nbsp; <a href="README.md">한국어</a> &nbsp; · &nbsp; <a href="../en/README.md">English overview</a> &nbsp; · &nbsp; <a href="https://puvkid.github.io/PUVKID/?lang=ko#project=PXE-Touch-Macro-Project&amp;view=doc&amp;file=30%EC%B0%A8%2FREADME.md"><strong>웹에서 보기 ↗</strong></a></p>
<p align="center"><a href="../docs/%EC%9D%BD%EA%B8%B0%EC%95%88%EB%82%B4/%EB%A0%88%EB%B2%A81.md"><img src="../assets/ky/l1.svg" alt="Level 1 · Beginner" width="16%"/></a> <a href="../docs/%EC%9D%BD%EA%B8%B0%EC%95%88%EB%82%B4/%EB%A0%88%EB%B2%A82.md"><img src="../assets/ky/l2.svg" alt="Level 2 · Explorer" width="16%"/></a> <a href="../docs/%EC%9D%BD%EA%B8%B0%EC%95%88%EB%82%B4/%EB%A0%88%EB%B2%A83.md"><img src="../assets/ky/l3.svg" alt="Level 3 · Practitioner" width="16%"/></a> <a href="../docs/%EC%9D%BD%EA%B8%B0%EC%95%88%EB%82%B4/%EB%A0%88%EB%B2%A84.md"><img src="../assets/ky/l4.svg" alt="Level 4 · Advanced" width="16%"/></a> <a href="../docs/%EC%9D%BD%EA%B8%B0%EC%95%88%EB%82%B4/%EB%A0%88%EB%B2%A85.md"><img src="../assets/ky/l5.svg" alt="Level 5 · Expert" width="16%"/></a></p>
<p align="center"><img src="../assets/ky/rule.svg" alt="" width="560"/></p>
<!-- ky-reader:end -->

# PXE 30차 · 3.0.0

<img src="../assets/ky/section.svg" width="46" height="5" alt=""/>


**30차 3.0.0은 앱 내부 글자의 줄 간격·상하 여백·제목과 설명 배치를 정리한 버전입니다.**

기존 색감과 나눔고딕700, OCR·매크로 동작과 저장 형식은 유지합니다.

| 항목 | 이번 결과 | 범위 |
| :---: | :--- | :--- |
| **줄 간격·자간** | 고정 dp 덧셈 제거, 글자 크기의 1.2배·자간0 | 균형 줄바꿈·반복 스타일 적용에도 같은 높이 |
| **레이블·입력** | 레이블 내부 상하 padding0, 입력과8dp | 필드 사이 바깥 여백과 내용 여백을 구분 |
| **동작 카드** | 제목과 설명을 한 세로열에 묶고 더보기는 오른쪽 | 최소88dp, 짧은 문구에 두 줄 예약 없음 |
| **제목·더보기** | 헤더는 세로 중심 정렬·버튼 자연 너비 | 큰 글씨에서 버튼 문구에 맞춰 너비 증가 |
| **안내 입력·버튼** | 고정 높이 대신 최소높이와 자연 높이 | 분/초는 좁은 화면·큰 글씨에서 세로 배치 |
| **위젯·기능** | 작은 숫자·이동·펼침·글자 변경·단축키 유지 | 하단 pause/stop 없음, 인식 핵심 동일 |
| **실제 검사** | 단위112·린트0·고유기기61방법 | 5구성·두 테마·22편집창·font2.0 포함 |
| **한계** | 표본의 실제 기하·잉크·사진 확인 | 모든 해상도·모든 글리프·장기 무중단 보장은 아님 |

[사용 안내](사용안내.md) · [검사 결과](검증_결과.md) · [직전 비교](변경기록.md) · [실제 화면](화면_확인/README.md) · [공개 소스](source) · [파일 지문](파일정보.json)

| 읽기 수준 | 설명 |
| :--- | :--- |
| **[LEVEL 1 - Beginner](상세설명.md#user-content-reading-level-1)** | 보이는 간격과 사용 순서 |
| **[LEVEL 2 - Explorer](상세설명.md#user-content-reading-level-2)** | 글자와 칸 사이의 규칙 |
| **[LEVEL 3 - Practitioner](상세설명.md#user-content-reading-level-3)** | 큰 글씨·설정·실행 확인 |
| **[LEVEL 4 - Advanced](상세설명.md#user-content-reading-level-4)** | 공통 스타일과 변경 경계 |
| **[LEVEL 5 - Expert](상세설명.md#user-content-reading-level-5)** | 재현·검사·해석 |

공용 APK는 PXE_30차_v3.0_공용.apk, 설치 ZIP은 PXE_30차_v3.0_공용.zip, 전체 소스는 PXE_30차_전체소스.zip입니다. Android11 이상 ARM64/x86_64 공용이며 같은 패키지와 서명으로 업데이트합니다. 소스 ZIP은30차/source 구조로 풀고 [빌드 안내](source/빌드방법.txt)의 실제 도구·서명 경로를 지정합니다. 이전29차 파일은 보존합니다.
