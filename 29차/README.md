<!-- ky-reader:start -->
<p align="center"><a href="../README.md"><img src="../assets/ky/mark.svg" alt="Home" width="24"/></a> &nbsp; <a href="README.md">한국어</a> &nbsp; · &nbsp; <a href="../en/README.md">English overview</a> &nbsp; · &nbsp; <a href="https://puvkid.github.io/PUVKID/?lang=ko#project=PXE-Touch-Macro-Project&amp;view=doc&amp;file=29%EC%B0%A8%2FREADME.md"><strong>웹에서 보기 ↗</strong></a></p>
<p align="center"><a href="../docs/%EC%9D%BD%EA%B8%B0%EC%95%88%EB%82%B4/%EB%A0%88%EB%B2%A81.md"><img src="../assets/ky/l1.svg" alt="Level 1 · Beginner" width="16%"/></a> <a href="../docs/%EC%9D%BD%EA%B8%B0%EC%95%88%EB%82%B4/%EB%A0%88%EB%B2%A82.md"><img src="../assets/ky/l2.svg" alt="Level 2 · Explorer" width="16%"/></a> <a href="../docs/%EC%9D%BD%EA%B8%B0%EC%95%88%EB%82%B4/%EB%A0%88%EB%B2%A83.md"><img src="../assets/ky/l3.svg" alt="Level 3 · Practitioner" width="16%"/></a> <a href="../docs/%EC%9D%BD%EA%B8%B0%EC%95%88%EB%82%B4/%EB%A0%88%EB%B2%A84.md"><img src="../assets/ky/l4.svg" alt="Level 4 · Advanced" width="16%"/></a> <a href="../docs/%EC%9D%BD%EA%B8%B0%EC%95%88%EB%82%B4/%EB%A0%88%EB%B2%A85.md"><img src="../assets/ky/l5.svg" alt="Level 5 · Expert" width="16%"/></a></p>
<p align="center"><img src="../assets/ky/rule.svg" alt="" width="560"/></p>
<!-- ky-reader:end -->

# PXE 29차 · 2.9.0

**29차 2.9.0은 28차 2.8.6의 인식·매크로·디자인을 유지해 새 차수로 분리하고, 새로 빌드한 APK에서 회귀 검사를 다시 수행한 버전입니다.**

실행 알고리즘이나 모델을 추가로 바꾸지 않았습니다.

| 항목 | 이번 결과 | 범위 |
| :---: | :--- | :--- |
| **앱** | versionCode29 / versionName2.9.0 | 기존 앱ID·서명으로 업데이트 |
| **실행 코드** | 28차2.8.6과 동일 | 추가 OCR·AI·동작 변경 없음 |
| **재검증** | 단위112·린트0·고유기기55방법·4환경 UI | 29차 APK에서 새로 실행 |
| **보존** | 28차 원본 보존 | 차수별 결과·파일을 혼합하지 않음 |

[사용 안내](사용안내.md) · [검증 결과](검증_결과.md) · [변경 기록](변경기록.md) · [공개 소스](source) · [파일 지문](파일정보.json)

| 읽기 수준 | 설명 |
| :--- | :--- |
| **[LEVEL 1 - Beginner](상세설명.md#user-content-reading-level-1)** | 처음 설치하고 실행하기 |
| **[LEVEL 2 - Explorer](상세설명.md#user-content-reading-level-2)** | 인식과 매크로의 연결 |
| **[LEVEL 3 - Practitioner](상세설명.md#user-content-reading-level-3)** | 설정·실행·오류 확인 |
| **[LEVEL 4 - Advanced](상세설명.md#user-content-reading-level-4)** | 구현과 상태 경계 |
| **[LEVEL 5 - Expert](상세설명.md#user-content-reading-level-5)** | 재현 조건과 검증 해석 |


<img src="../assets/ky/section.svg" width="46" height="5" alt=""/>

## 설치 파일

공용APK는 `PXE_29차_v2.9_공용.apk`, 설치ZIP은 `PXE_29차_v2.9_공용.zip`, 전체소스는 `PXE_29차_전체소스.zip`입니다. 로컬29차 폴더에서 제공합니다. 공개 저장소에는 소스·설명·해시를 저장합니다. Android11 이상, ARM64/x86_64 공용입니다. 소스로 빌드할 때는 이름이 `29차`인 폴더 안에 ZIP을 풀어 `29차/source` 구조를 유지하고, 실제 SDK·JDK·Gradle·서명 경로를 [빌드 안내](source/빌드방법.txt)에 맞춥니다. 임의 폴더에서 자동 실행되는 구성은 아닙니다.

한글·영문·숫자·기호의 원문 비교를 유지합니다. Adobe와 어도비를 같은 글자로 바꾸지 않습니다. 그림 이모지·모든 글꼴·수년 무중단은 보장하지 않습니다. 학습형 행동 AI는 포함하지 않습니다.
