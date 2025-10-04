package wiki.creeper.creeperSudoku.domain.hint;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import wiki.creeper.creeperSudoku.domain.board.BoardState;
import wiki.creeper.creeperSudoku.domain.board.Move;
import wiki.creeper.creeperSudoku.domain.constraint.ConstraintResult;
import wiki.creeper.creeperSudoku.domain.engine.SudokuEngine;

public class SudokuSolver {

    private final SudokuEngine engine;

    public SudokuSolver(SudokuEngine engine) {
        this.engine = engine;
    }

    public Optional<Hint> nextHint(BoardState board) {
        return findNakedSingle(board);
    }

    private Optional<Hint> findNakedSingle(BoardState board) {
        for (int index = 0; index < board.cellCount(); index++) {
            if (board.getValue(index) != 0 || board.isGiven(index)) {
                continue;
            }
            List<Integer> candidates = new ArrayList<>();
            for (int value = 1; value <= board.symbols(); value++) {
                int previous = board.getValue(index);
                board.setValue(index, value);
                ConstraintResult result = engine.constraints().validate(board, new Move(index, value, false));
                board.setValue(index, previous);
                if (result.success()) {
                    candidates.add(value);
                }
            }
            if (candidates.size() == 1) {
                return Optional.of(new Hint(index, candidates.get(0), "NAKED_SINGLE"));
            }
        }
        return Optional.empty();
    }
}
