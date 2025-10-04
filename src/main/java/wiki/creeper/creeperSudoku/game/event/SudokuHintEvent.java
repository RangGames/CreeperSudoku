package wiki.creeper.creeperSudoku.game.event;

import java.util.UUID;
import wiki.creeper.creeperSudoku.domain.hint.Hint;

public record SudokuHintEvent(UUID sessionId, UUID playerId, Hint hint) {
}
