package wiki.creeper.creeperSudoku.domain.generator;

import java.util.UUID;
import wiki.creeper.creeperSudoku.domain.board.BoardState;
import wiki.creeper.creeperSudoku.domain.scoring.Difficulty;

public class SudokuGenerator {

    private static final String DEFAULT_PUZZLE =
            "530070000600195000098000060800060003400803001700020006060000280000419005000080079";

    public GeneratedPuzzle generate(Difficulty difficulty) {
        BoardState board = new BoardState(9);
        for (int index = 0; index < DEFAULT_PUZZLE.length(); index++) {
            int raw = DEFAULT_PUZZLE.charAt(index) - '0';
            if (raw > 0) {
                board.setValue(index, raw);
                board.setGiven(index, true);
            }
        }
        return new GeneratedPuzzle(UUID.randomUUID().toString(), difficulty, board);
    }

    public record GeneratedPuzzle(String puzzleId, Difficulty difficulty, BoardState boardState) {
    }
}
