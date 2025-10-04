package wiki.creeper.creeperSudoku.game.session;

public record SessionMove(int index, int previousValue, int newValue, boolean noteMode, int noteValue) {
}
