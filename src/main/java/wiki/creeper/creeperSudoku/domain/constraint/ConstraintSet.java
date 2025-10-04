package wiki.creeper.creeperSudoku.domain.constraint;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import wiki.creeper.creeperSudoku.domain.board.BoardState;
import wiki.creeper.creeperSudoku.domain.board.Move;

public class ConstraintSet {

    private final List<SudokuConstraint> constraints = new ArrayList<>();
    private final Map<Integer, List<SudokuConstraint>> byCell = new HashMap<>();

    public void add(SudokuConstraint constraint) {
        constraints.add(constraint);
        for (int cell : constraint.cells()) {
            byCell.computeIfAbsent(cell, key -> new ArrayList<>()).add(constraint);
        }
    }

    public ConstraintResult validate(BoardState board, Move move) {
        List<SudokuConstraint> relevant = byCell.get(move.index());
        if (relevant == null) {
            relevant = constraints;
        }
        List<ConstraintResult.Violation> violations = new ArrayList<>();
        for (SudokuConstraint constraint : relevant) {
            ConstraintResult result = constraint.validate(board, move);
            if (!result.success()) {
                violations.addAll(result.violations());
            }
        }
        if (violations.isEmpty()) {
            return ConstraintResult.ok();
        }
        return ConstraintResult.fail(violations);
    }
}
