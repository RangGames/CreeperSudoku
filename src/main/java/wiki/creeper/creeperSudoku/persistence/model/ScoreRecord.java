package wiki.creeper.creeperSudoku.persistence.model;

import java.time.Instant;
import java.util.UUID;
import wiki.creeper.creeperSudoku.game.session.SessionMode;

public record ScoreRecord(UUID id, UUID playerId, UUID puzzleId, SessionMode mode, long timeMs,
                          int errors, int hintsUsed, int score, Instant finishedAt, String seasonKey) {
}
