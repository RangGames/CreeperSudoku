package wiki.creeper.creeperSudoku.domain.constraint;

import wiki.creeper.creeperSudoku.domain.board.BoardState;
import wiki.creeper.creeperSudoku.domain.board.Move;

public interface SudokuConstraint {

    int[] cells();

    ConstraintResult validate(BoardState board, Move move);
}
