package wiki.creeper.creeperSudoku.game.event;

import java.util.List;
import java.util.UUID;
import wiki.creeper.creeperSudoku.domain.scoring.Difficulty;
import wiki.creeper.creeperSudoku.game.session.SessionMode;

public record SudokuStartEvent(UUID sessionId, SessionMode mode, Difficulty difficulty, List<UUID> players,
                               String puzzleId) {
}
