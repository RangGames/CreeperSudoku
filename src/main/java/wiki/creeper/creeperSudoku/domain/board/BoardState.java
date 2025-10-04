package wiki.creeper.creeperSudoku.domain.board;

import java.util.Arrays;

public class BoardState {

    private final int size;
    private final int symbols;
    private final int[] values;
    private final boolean[] given;
    private final boolean[][] notes;
    private final String variantKey;

    public BoardState(int size) {
        this(size, size, "classic-9x9");
    }

    public BoardState(int size, int symbols, String variantKey) {
        this.size = size;
        this.symbols = symbols;
        this.variantKey = variantKey;
        this.values = new int[size * size];
        this.given = new boolean[size * size];
        this.notes = new boolean[size * size][symbols + 1];
    }

    public int size() {
        return size;
    }

    public int symbols() {
        return symbols;
    }

    public int cellCount() {
        return values.length;
    }

    public String variantKey() {
        return variantKey;
    }

    public int index(int row, int column) {
        return row * size + column;
    }

    public int row(int index) {
        return index / size;
    }

    public int column(int index) {
        return index % size;
    }

    public int getValue(int index) {
        return values[index];
    }

    public void setValue(int index, int value) {
        values[index] = value;
    }

    public boolean isGiven(int index) {
        return given[index];
    }

    public void setGiven(int index, boolean state) {
        given[index] = state;
    }

    public boolean toggleNote(int index, int value) {
        if (value < 1 || value > symbols) {
            throw new IllegalArgumentException("Value out of note range: " + value);
        }
        notes[index][value] = !notes[index][value];
        return notes[index][value];
    }

    public boolean[] notes(int index) {
        return Arrays.copyOf(notes[index], notes[index].length);
    }

    public boolean hasNote(int index, int value) {
        if (value < 1 || value > symbols) {
            return false;
        }
        return notes[index][value];
    }

    public void setNote(int index, int value, boolean state) {
        if (value < 1 || value > symbols) {
            throw new IllegalArgumentException("Value out of note range: " + value);
        }
        notes[index][value] = state;
    }

    public void clearNotes(int index) {
        Arrays.fill(notes[index], false);
    }

    public void reset() {
        Arrays.fill(values, 0);
        Arrays.fill(given, false);
        for (boolean[] noteRow : notes) {
            Arrays.fill(noteRow, false);
        }
    }

    public BoardState copy() {
        BoardState copy = new BoardState(size, symbols, variantKey);
        System.arraycopy(values, 0, copy.values, 0, values.length);
        System.arraycopy(given, 0, copy.given, 0, given.length);
        for (int i = 0; i < notes.length; i++) {
            System.arraycopy(notes[i], 0, copy.notes[i], 0, notes[i].length);
        }
        return copy;
    }
}
