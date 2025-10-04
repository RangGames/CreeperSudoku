package wiki.creeper.creeperSudoku.domain.constraint;

import java.util.ArrayList;
import java.util.List;

public final class StandardConstraintFactory {

    private StandardConstraintFactory() {
    }

    public static ConstraintSet standard9x9() {
        ConstraintSet set = new ConstraintSet();
        int size = 9;
        int box = 3;

        for (int row = 0; row < size; row++) {
            set.add(new AllDifferentConstraint("ROW" + row, rowIndices(row, size)));
        }

        for (int col = 0; col < size; col++) {
            set.add(new AllDifferentConstraint("COL" + col, columnIndices(col, size)));
        }

        for (int boxRow = 0; boxRow < box; boxRow++) {
            for (int boxCol = 0; boxCol < box; boxCol++) {
                set.add(new AllDifferentConstraint("BOX" + boxRow + boxCol, boxIndices(boxRow, boxCol, size, box)));
            }
        }

        return set;
    }

    private static int[] rowIndices(int row, int size) {
        int[] result = new int[size];
        for (int col = 0; col < size; col++) {
            result[col] = row * size + col;
        }
        return result;
    }

    private static int[] columnIndices(int column, int size) {
        int[] result = new int[size];
        for (int row = 0; row < size; row++) {
            result[row] = row * size + column;
        }
        return result;
    }

    private static int[] boxIndices(int boxRow, int boxCol, int size, int boxSize) {
        List<Integer> indices = new ArrayList<>(size);
        int startRow = boxRow * boxSize;
        int startCol = boxCol * boxSize;
        for (int r = 0; r < boxSize; r++) {
            for (int c = 0; c < boxSize; c++) {
                indices.add((startRow + r) * size + (startCol + c));
            }
        }
        return indices.stream().mapToInt(Integer::intValue).toArray();
    }
}
