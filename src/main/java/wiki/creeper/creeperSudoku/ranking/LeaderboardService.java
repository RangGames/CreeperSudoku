package wiki.creeper.creeperSudoku.ranking;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import wiki.creeper.creeperSudoku.config.ConfigService;
import wiki.creeper.creeperSudoku.persistence.model.ScoreRecord;
import wiki.creeper.creeperSudoku.persistence.repo.ScoreRepo;

public class LeaderboardService {

    private final ScoreRepo scoreRepo;
    private final int topN;
    private final Map<String, List<LeaderboardEntry>> cache = new ConcurrentHashMap<>();

    public LeaderboardService(ConfigService configService, ScoreRepo scoreRepo) {
        this.scoreRepo = scoreRepo;
        this.topN = configService.settings().leaderboard().topN();
    }

    public List<LeaderboardEntry> topEntries(String scope) {
        return cache.computeIfAbsent(scope, this::loadScope);
    }

    public void recordScore(ScoreRecord scoreRecord) {
        cache.compute(scoreRecord.seasonKey(), (scope, current) -> {
            if (current == null) {
                return loadScope(scoreRecord.seasonKey());
            }
            List<LeaderboardEntry> mutable = new ArrayList<>(current);
            mutable.add(new LeaderboardEntry(scoreRecord.playerId(), scoreRecord.score(), scoreRecord.timeMs(),
                    Instant.now()));
            mutable.sort((a, b) -> {
                int cmp = Integer.compare(b.score(), a.score());
                if (cmp == 0) {
                    return Long.compare(a.timeMs(), b.timeMs());
                }
                return cmp;
            });
            if (mutable.size() > topN) {
                mutable = mutable.subList(0, topN);
            }
            List<LeaderboardEntry> ranked = new ArrayList<>();
            for (int i = 0; i < mutable.size(); i++) {
                LeaderboardEntry entry = mutable.get(i);
                ranked.add(new LeaderboardEntry(entry.playerId(), entry.score(), entry.timeMs(), entry.recordedAt(), i + 1));
            }
            return Collections.unmodifiableList(ranked);
        });
    }

    public void refreshCaches() {
        cache.replaceAll((scope, ignored) -> loadScope(scope));
    }

    private List<LeaderboardEntry> loadScope(String scope) {
        List<ScoreRecord> records = scoreRepo.topScores(scope, topN);
        List<LeaderboardEntry> entries = new ArrayList<>(records.size());
        int rank = 1;
        for (ScoreRecord record : records) {
            entries.add(new LeaderboardEntry(record.playerId(), record.score(), record.timeMs(), record.finishedAt(), rank++));
        }
        return Collections.unmodifiableList(entries);
    }

    public record LeaderboardEntry(UUID playerId, int score, long timeMs, Instant recordedAt, int rank) {
        public LeaderboardEntry(UUID playerId, int score, long timeMs, Instant recordedAt) {
            this(playerId, score, timeMs, recordedAt, 0);
        }
    }
}
