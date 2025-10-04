# CreeperSudoku Implementation Checklist

> 세부 체크리스트는 Paper/Spigot 기반 스도쿠 플러그인 전체 기능 달성을 목표로 구성했습니다.

## 1. 프로젝트 구조 및 기본 설정
- [x] Maven 의존성 및 플러그인 메타 확인
- [x] 기본 패키지 구조(`wiki.creeper.creeperSudoku`) 구성
- [x] `CreeperSudoku` 메인 플러그인 클래스 생성 및 onEnable/onDisable 훅 구현
- [x] `plugin.yml` 엔트리 검증

## 2. 구성/설정 로딩
- [x] `ConfigService` 스켈레톤 작성 및 기본 설정 로드
- [x] `config.yml` 기본값 정의
- [x] 다국어 메시지 리소스 구조 준비

## 3. 도메인/엔진
- [x] `BoardState` 데이터 구조 구현(값/고정/메모/변형 메타)
- [x] `Constraint` 인터페이스 및 표준 스도쿠 제약 구현
- [x] `SudokuEngine` 검증 로직 및 완료 판정 구현
- [x] `SudokuSolver` 논리 스텝 인터페이스(힌트) 구현
- [x] `SudokuGenerator` 스켈레톤 및 캐시 훅
- [x] 난이도/점수 모델용 enum 및 계산 서포트

## 4. 퍼즐/세션 관리
- [x] `SessionManager` 및 `Session` 모델 구현
- [x] 솔로/협동/대전 모드용 기본 클래스 뼈대 작성
- [x] Undo/Redo, 힌트 카운터 등 세션 상태 필드 정의
- [x] `SudokuEventBus` 또는 Bukkit 이벤트 브릿지 구성

## 5. UI/입력 시스템
- [x] `MapRendererService` 및 글리프 렌더링 버퍼 구조
- [x] 채팅 입력 파서(`InputParser`) 구현
- [x] 채팅 버튼/인벤토리 GUI 스켈레톤 작성
- [x] ActionBar/BossBar 업데이트 서비스 틀

## 6. 데이터 저장소/랭킹
- [x] 퍼시스턴스 레이어(`PuzzleRepo`, `ScoreRepo`, `PlayerRepo`) 인터페이스 정의
- [x] SQLite 기본 구현 스켈레톤
- [x] 리더보드 서비스 및 캐시 구조 초안 작성
- [x] 안티치트 포인트 로깅 구조
- [x] 일일 퍼즐/시즌 스케줄러 뼈대

## 7. 명령/이벤트/통합
- [x] `/sudoku` 명령 처리기 및 서브 커맨드 라우팅
- [x] Bukkit 이벤트 리스너 등록
- [x] 세션 시작/종료/완료 시나리오 연동
- [x] 관리자 명령 스켈레톤

## 8. 테스트/빌드/운영
- [x] 단위 테스트 기본 클래스 작성
- [x] 성능/부하 테스트 플래너 주석화
- [x] `pom.xml` 플러그인/셰이드 설정 확인
- [ ] 빌드(`mvn package`) 확인
- [ ] 초기 커밋 태그/버전 노트 준비

## 9. 문서/후속
- [x] 체크리스트 진행 상황 반영
- [x] README 또는 개발 노트 초안 작성(필요 시)
- [x] TODO/향후 작업 섹션 업데이트
- [x] Git 커밋 메시지 준비

진행 중 항목은 해당 단계 완료 시 `- [x]`로 갱신합니다.
