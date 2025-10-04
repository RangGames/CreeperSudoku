package wiki.creeper.creeperSudoku.game.event;

import java.util.UUID;
import wiki.creeper.creeperSudoku.domain.board.Move;

public record SudokuMoveEvent(UUID sessionId, UUID playerId, Move move, boolean success) {
}
