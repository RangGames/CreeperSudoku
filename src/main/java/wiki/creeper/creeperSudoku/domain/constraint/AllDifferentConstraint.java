package wiki.creeper.creeperSudoku.domain.constraint;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import wiki.creeper.creeperSudoku.domain.board.BoardState;
import wiki.creeper.creeperSudoku.domain.board.Move;

public class AllDifferentConstraint implements SudokuConstraint {

    private final String label;
    private final int[] cells;

    public AllDifferentConstraint(String label, int[] cells) {
        this.label = label;
        this.cells = Arrays.copyOf(cells, cells.length);
    }

    @Override
    public int[] cells() {
        return Arrays.copyOf(cells, cells.length);
    }

    @Override
    public ConstraintResult validate(BoardState board, Move move) {
        if (!contains(cells, move.index())) {
            return ConstraintResult.ok();
        }
        Map<Integer, Integer> valueToIndex = new HashMap<>();
        List<ConstraintResult.Violation> violations = new ArrayList<>();
        for (int cell : cells) {
            int value = board.getValue(cell);
            if (value <= 0) {
                continue;
            }
            Integer previous = valueToIndex.putIfAbsent(value, cell);
            if (previous != null) {
                violations.add(new ConstraintResult.Violation(cell, label + "_DUPLICATE"));
                violations.add(new ConstraintResult.Violation(previous, label + "_DUPLICATE"));
            }
        }
        if (violations.isEmpty()) {
            return ConstraintResult.ok();
        }
        return ConstraintResult.fail(violations);
    }

    private boolean contains(int[] array, int value) {
        for (int cell : array) {
            if (cell == value) {
                return true;
            }
        }
        return false;
    }
}
