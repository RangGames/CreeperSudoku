package wiki.creeper.creeperSudoku.game.event;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import wiki.creeper.creeperSudoku.domain.scoring.Difficulty;
import wiki.creeper.creeperSudoku.game.session.SessionMode;

public record SudokuCompleteEvent(UUID sessionId, SessionMode mode, List<UUID> players, long durationMs,
                                  int errors, int hintsUsed, int score, Instant completedAt, UUID puzzleId,
                                  Difficulty difficulty) {
}
