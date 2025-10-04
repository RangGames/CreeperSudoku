package wiki.creeper.creeperSudoku.game.session;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.bukkit.entity.Player;
import wiki.creeper.creeperSudoku.domain.board.BoardState;
import wiki.creeper.creeperSudoku.domain.generator.SudokuGenerator;
import wiki.creeper.creeperSudoku.domain.scoring.Difficulty;

public class Session {

    private final UUID id;
    private final SessionMode mode;
    private final SudokuGenerator.GeneratedPuzzle puzzle;
    private final BoardState boardState;
    private final Set<UUID> players = new HashSet<>();
    private final Map<UUID, Boolean> noteModes = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> selections = new ConcurrentHashMap<>();
    private final Deque<SessionMove> undoStack = new ArrayDeque<>();
    private final Deque<SessionMove> redoStack = new ArrayDeque<>();
    private SessionStatus status;
    private final Instant createdAt = Instant.now();
    private Instant startedAt;
    private Instant completedAt;
    private int hintsUsed;
    private int errors;

    public Session(UUID id, SessionMode mode, SudokuGenerator.GeneratedPuzzle puzzle) {
        this.id = id;
        this.mode = mode;
        this.puzzle = puzzle;
        this.boardState = puzzle.boardState().copy();
        this.status = SessionStatus.WAITING;
    }

    public UUID id() {
        return id;
    }

    public SessionMode mode() {
        return mode;
    }

    public SessionStatus status() {
        return status;
    }

    public void status(SessionStatus status) {
        this.status = status;
        if (status == SessionStatus.RUNNING) {
            this.startedAt = Instant.now();
        } else if (status == SessionStatus.COMPLETED || status == SessionStatus.ABORTED) {
            this.completedAt = Instant.now();
        }
    }

    public BoardState boardState() {
        return boardState;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Optional<Instant> startedAt() {
        return Optional.ofNullable(startedAt);
    }

    public Optional<Instant> completedAt() {
        return Optional.ofNullable(completedAt);
    }

    public Difficulty difficulty() {
        return puzzle.difficulty();
    }

    public String puzzleId() {
        return puzzle.puzzleId();
    }

    public UUID puzzleUuid() {
        return UUID.fromString(puzzle.puzzleId());
    }

    public void addPlayer(Player player) {
        players.add(player.getUniqueId());
    }

    public void removePlayer(Player player) {
        UUID playerId = player.getUniqueId();
        players.remove(playerId);
        noteModes.remove(playerId);
        selections.remove(playerId);
    }

    public Set<UUID> players() {
        return Set.copyOf(players);
    }

    public void recordMove(SessionMove move) {
        recordMove(move, true);
    }

    public void recordMove(SessionMove move, boolean clearRedo) {
        undoStack.push(move);
        if (clearRedo) {
            redoStack.clear();
        }
    }

    public Optional<SessionMove> popUndo() {
        return undoStack.isEmpty() ? Optional.empty() : Optional.of(undoStack.pop());
    }

    public void pushRedo(SessionMove move) {
        redoStack.push(move);
    }

    public Optional<SessionMove> popRedo() {
        return redoStack.isEmpty() ? Optional.empty() : Optional.of(redoStack.pop());
    }

    public int hintsUsed() {
        return hintsUsed;
    }

    public void incrementHints() {
        hintsUsed++;
    }

    public int errors() {
        return errors;
    }

    public void incrementErrors() {
        errors++;
    }

    public boolean toggleNoteMode(UUID playerId) {
        boolean enabled = !noteModes.getOrDefault(playerId, false);
        noteModes.put(playerId, enabled);
        return enabled;
    }

    public boolean noteMode(UUID playerId) {
        return noteModes.getOrDefault(playerId, false);
    }

    public void setSelection(UUID playerId, int index) {
        selections.put(playerId, index);
    }

    public void clearSelection(UUID playerId) {
        selections.remove(playerId);
    }

    public Optional<Integer> selection(UUID playerId) {
        return Optional.ofNullable(selections.get(playerId));
    }
}
