package wiki.creeper.creeperSudoku.game.result;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import wiki.creeper.creeperSudoku.domain.scoring.Difficulty;
import wiki.creeper.creeperSudoku.game.event.SudokuCompleteEvent;
import wiki.creeper.creeperSudoku.game.event.SudokuEventHub;
import wiki.creeper.creeperSudoku.game.session.SessionMode;
import wiki.creeper.creeperSudoku.persistence.model.PlayerStatsRecord;
import wiki.creeper.creeperSudoku.persistence.model.ScoreRecord;
import wiki.creeper.creeperSudoku.persistence.repo.PlayerRepo;
import wiki.creeper.creeperSudoku.persistence.repo.ScoreRepo;
import wiki.creeper.creeperSudoku.ranking.AntiCheatService;
import wiki.creeper.creeperSudoku.ranking.LeaderboardService;
import wiki.creeper.creeperSudoku.ranking.SeasonService;

public class GameResultService {

    private final ScoreRepo scoreRepo;
    private final PlayerRepo playerRepo;
    private final LeaderboardService leaderboardService;
    private final AntiCheatService antiCheatService;
    private final SeasonService seasonService;

    public GameResultService(SudokuEventHub eventHub, ScoreRepo scoreRepo, PlayerRepo playerRepo,
                             LeaderboardService leaderboardService, AntiCheatService antiCheatService,
                             SeasonService seasonService) {
        this.scoreRepo = scoreRepo;
        this.playerRepo = playerRepo;
        this.leaderboardService = leaderboardService;
        this.antiCheatService = antiCheatService;
        this.seasonService = seasonService;
        eventHub.completeBus().register(this::handleComplete);
    }

    private void handleComplete(SudokuCompleteEvent event) {
        List<UUID> players = event.players();
        if (players.isEmpty()) {
            return;
        }
        Difficulty difficulty = event.difficulty();
        long time = event.durationMs();
        int hints = event.hintsUsed();
        Instant finishedAt = event.completedAt();
        SessionMode mode = event.mode();
        String[] scopes = {seasonService.globalKey(), seasonService.seasonKey(), seasonService.weeklyKey(), seasonService.dailyKey()};

        for (UUID playerId : players) {
            boolean suspect = antiCheatService.isSuspect(playerId, difficulty, time, hints);
            if (suspect) {
                continue;
            }
            for (String scope : scopes) {
                ScoreRecord record = new ScoreRecord(UUID.randomUUID(), playerId, event.puzzleId(), mode, time,
                        event.errors(), hints, event.score(), finishedAt, scope);
                scoreRepo.save(record);
                leaderboardService.recordScore(record);
            }
            updatePlayerStats(playerId, time, finishedAt, mode);
        }
    }

    private void updatePlayerStats(UUID playerId, long time, Instant finishedAt, SessionMode mode) {
        PlayerStatsRecord existing = playerRepo.find(playerId)
                .orElse(new PlayerStatsRecord(playerId, 0, 0, Long.MAX_VALUE, Instant.EPOCH, 1500));
        int clears = existing.clears() + 1;
        long average = existing.clears() == 0 ? time :
                (existing.avgTimeMs() * existing.clears() + time) / clears;
        long best = Math.min(existing.bestTimeMs(), time);
        int mmr = existing.mmr();
        if (mode == SessionMode.VERSUS) {
            mmr = mmr + 10; // placeholder adjustment
        }
        PlayerStatsRecord updated = new PlayerStatsRecord(playerId, clears, average, best, finishedAt, mmr);
        playerRepo.upsert(updated);
    }
}
