# CreeperSudoku Development Notes

## 모듈 개요
- `config`: 설정/메시지 로딩 (`ConfigService`, `MessageService`)
- `domain`: 스도쿠 엔진, 제약, 퍼즐 생성/난이도/스코어링
- `game`: 세션 관리, 이벤트 허브, 결과 집계
- `ui`: 맵 렌더러, HUD, 채팅/인벤토리 입력 채널
- `persistence`: JDBC 기반 저장소 + 스키마 마이그레이션
- `ranking`: 리더보드, 시즌 키 계산, 안티치트 훅

## 런타임 플로우
- 채팅 및 인벤토리 입력은 플레이어별 선택/메모 상태를 SessionManager가 추적합니다.
1. `CreeperSudoku#onEnable`에서 서비스 구성 → DB 마이그레이션 → 리스너/커맨드 등록
2. `/sudoku start|daily` → `SessionManager` 가 세션 생성, 맵/HUD 업데이트
3. 입력(채팅/GUI)은 `SessionManager.handleMove`로 위임되어 `SudokuEngine` 검증
4. 완료 시 `SudokuEventHub` → `GameResultService` 가 점수 저장·리더보드 캐시 갱신

## TODO
- 맵 렌더링 최적화(Dirty Rect per-player 하이라이트)
- Versus 모드 MMR 로직 고도화
- PuzzleGenerator 고급 난이도 로직/제약 주입
- 퍼시스턴스 계층에 Flyway 통합 고려
- AntiCheatService 임계치 튜닝 → 테스트 로그 기반으로 조정
- 랭킹 캐시 warm-up cron (현재 10분 주기 스케줄러에 통합 가능)
