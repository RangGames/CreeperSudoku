package wiki.creeper.creeperSudoku.game.event;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class SudokuEventBus<T> {

    private final List<Consumer<T>> listeners = new ArrayList<>();

    public void register(Consumer<T> listener) {
        listeners.add(listener);
    }

    public void emit(T event) {
        for (Consumer<T> listener : listeners) {
            listener.accept(event);
        }
    }

    public void clear() {
        listeners.clear();
    }
}
