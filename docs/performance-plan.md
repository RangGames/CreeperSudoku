# CreeperSudoku Performance & Load Test Plan

## 목표
- 동시 20명 솔로/협동 플레이 상황에서 서버 TPS 유지
- 퍼즐 생성 캐시가 소모됐을 때 백그라운드 생성 시간 200ms 이하 유지
- 랭킹 조회/등록 시 DB 응답 시간 50ms 이하 확보

## 시나리오
1. **세션 폭주 테스트**: 20명의 가상 플레이어가 30초 간격으로 `/sudoku start hard` 실행 → Undo/Redo/Hint 혼합 사용.
2. **일일 퍼즐 피크**: 모든 플레이어가 동일한 `/sudoku daily` 수행, 완료 후 랭킹 갱신.
3. **퍼즐 배치 생성**: `/sudoku admin generate 50 hard` 명령으로 대량 생성하며 TPS 관찰.
4. **DB 회복력**: SQLite 파일을 잠시 잠금 상태로 두고(시뮬레이션) GameResultService가 큐잉/에러 처리 하는지 확인.

## 측정 지표
- `/spark tps` 또는 timings 기반 서버 TPS 그래프
- `GameResultService` 및 `SessionManager` 로그에서 move 처리 시간 측정
- HikariCP pool 사용량 및 대기 시간
- DB I/O (WRITE/READ) 시간: debug 로그에 ms 단위로 출력하도록 임시 instrumentation 추가

## 도구/자동화
- Paper 서버용 스크립트: `scripts/load-test.sh` (가상 커맨드 큐) – 추후 구현 예정
- JUnit + Mockito 기반 단위 벤치 (예정)
- Grafana/Prometheus 연동은 2차 단계에서 도입

## 후속 작업
- AntiCheatService 임계치 튜닝 → 테스트 로그 기반으로 조정
- 랭킹 캐시 warm-up cron (현재 10분 주기 스케줄러에 통합 가능)
