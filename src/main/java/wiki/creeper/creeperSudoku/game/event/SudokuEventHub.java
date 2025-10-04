package wiki.creeper.creeperSudoku.game.event;

public class SudokuEventHub {

    private final SudokuEventBus<SudokuStartEvent> startBus = new SudokuEventBus<>();
    private final SudokuEventBus<SudokuMoveEvent> moveBus = new SudokuEventBus<>();
    private final SudokuEventBus<SudokuCompleteEvent> completeBus = new SudokuEventBus<>();
    private final SudokuEventBus<SudokuHintEvent> hintBus = new SudokuEventBus<>();
    private final SudokuEventBus<SudokuAbortEvent> abortBus = new SudokuEventBus<>();

    public SudokuEventBus<SudokuStartEvent> startBus() {
        return startBus;
    }

    public SudokuEventBus<SudokuMoveEvent> moveBus() {
        return moveBus;
    }

    public SudokuEventBus<SudokuCompleteEvent> completeBus() {
        return completeBus;
    }

    public SudokuEventBus<SudokuHintEvent> hintBus() {
        return hintBus;
    }

    public SudokuEventBus<SudokuAbortEvent> abortBus() {
        return abortBus;
    }
}
