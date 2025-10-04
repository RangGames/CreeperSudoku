package wiki.creeper.creeperSudoku.game.event;

import java.util.UUID;
import wiki.creeper.creeperSudoku.game.session.SessionStatus;

public record SudokuAbortEvent(UUID sessionId, SessionStatus status, String reason) {
}
