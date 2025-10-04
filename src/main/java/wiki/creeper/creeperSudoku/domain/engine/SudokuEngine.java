package wiki.creeper.creeperSudoku.domain.engine;

import java.util.ArrayList;
import java.util.List;
import wiki.creeper.creeperSudoku.domain.board.BoardState;
import wiki.creeper.creeperSudoku.domain.board.Move;
import wiki.creeper.creeperSudoku.domain.constraint.ConstraintResult;
import wiki.creeper.creeperSudoku.domain.constraint.ConstraintSet;

public class SudokuEngine {

    private final ConstraintSet constraintSet;

    public SudokuEngine(ConstraintSet constraintSet) {
        this.constraintSet = constraintSet;
    }

    public ConstraintResult applyMove(BoardState board, Move move) {
        if (move.index() < 0 || move.index() >= board.cellCount()) {
            return ConstraintResult.fail(move.index(), "INDEX_OUT_OF_RANGE");
        }

        if (move.noteMode()) {
            if (move.value() < 1 || move.value() > board.symbols()) {
                return ConstraintResult.fail(move.index(), "NOTE_OUT_OF_RANGE");
            }
            board.toggleNote(move.index(), move.value());
            return ConstraintResult.ok();
        }

        if (board.isGiven(move.index())) {
            return ConstraintResult.fail(move.index(), "CELL_IMMUTABLE");
        }

        if (move.value() < 0 || move.value() > board.symbols()) {
            return ConstraintResult.fail(move.index(), "VALUE_OUT_OF_RANGE");
        }

        int previous = board.getValue(move.index());
        board.setValue(move.index(), move.value());

        if (move.value() == 0) {
            board.clearNotes(move.index());
            return ConstraintResult.ok();
        }

        ConstraintResult validation = constraintSet.validate(board, move);
        if (!validation.success()) {
            board.setValue(move.index(), previous);
            return validation;
        }

        board.clearNotes(move.index());
        return ConstraintResult.ok();
    }

    public boolean isComplete(BoardState board) {
        for (int index = 0; index < board.cellCount(); index++) {
            if (board.getValue(index) <= 0) {
                return false;
            }
            Move virtualMove = new Move(index, board.getValue(index), false);
            ConstraintResult validation = constraintSet.validate(board, virtualMove);
            if (!validation.success()) {
                return false;
            }
        }
        return true;
    }

    public List<Integer> filledCells(BoardState board) {
        List<Integer> filled = new ArrayList<>();
        for (int index = 0; index < board.cellCount(); index++) {
            if (board.getValue(index) > 0) {
                filled.add(index);
            }
        }
        return filled;
    }

    public ConstraintSet constraints() {
        return constraintSet;
    }
}
