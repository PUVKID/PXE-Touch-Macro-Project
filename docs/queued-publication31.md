# 31차 자동 게시 예약

제품은 30차로 유지하고, 검증된 31차 3.1.0 한 묶음만 예약합니다. 앱 재빌드나 새로운 제품 차수가 아닙니다.

| 항목 | 설정 | 한계 |
| :--- | :--- | :--- |
| 대상 | PXE 31차 · 검토 브랜치 review/31-small-text | APK·ZIP은 기존 로컬 납품 |
| 게시 | 2026-12-03 09:00 Asia/Seoul | GitHub 스케줄 지연 가능 |
| 재시도 | 같은 날 10:00 Asia/Seoul | 실패 원인을 숨기지 않음 |
| 실행 | GitHub Actions·저장된 Python 코드 | Codex·OpenAI 호출 없음 |
| 중복 | 성공 상태·같은 파일이면 빈 커밋 방지 | 변경 충돌 시 덮어쓰지 않음 |
| 범위 | 검토한 파일 해시·기존 파일 해시 확인 | 지났으면 날짜 재배정 필요 |

[계정 배정표](https://github.com/PUVKID/PUVKID/blob/main/.github/publication-calendar.json) · [검토한 31차](https://github.com/PUVKID/PXE-Touch-Macro-Project/tree/review/31-small-text/31차)

예약 등록과 예정일 실제 게시 성공은 구분합니다. GitHub의 스케줄 실행 시각을 정확히 보장하지 않으며, 예약 전 실제 제품 검증 결과를 다시 수행한 것처럼 합산하지 않습니다.

[공백·주석 포함 설정 전체 비교](queued-publication31-full.diff)
