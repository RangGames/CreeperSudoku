package wiki.creeper.creeperSudoku.game.session;

import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.entity.Player;
import wiki.creeper.creeperSudoku.domain.board.Move;
import wiki.creeper.creeperSudoku.domain.constraint.ConstraintResult;
import wiki.creeper.creeperSudoku.domain.engine.SudokuEngine;
import wiki.creeper.creeperSudoku.domain.generator.SudokuGenerator;
import wiki.creeper.creeperSudoku.domain.generator.SudokuGenerator.GeneratedPuzzle;
import wiki.creeper.creeperSudoku.persistence.model.PuzzleRecord;
import wiki.creeper.creeperSudoku.persistence.repo.PuzzleRepo;
import wiki.creeper.creeperSudoku.domain.hint.Hint;
import wiki.creeper.creeperSudoku.domain.hint.SudokuSolver;
import wiki.creeper.creeperSudoku.domain.scoring.Difficulty;
import wiki.creeper.creeperSudoku.domain.scoring.ScoreCalculator;
import wiki.creeper.creeperSudoku.game.event.SudokuAbortEvent;
import wiki.creeper.creeperSudoku.game.event.SudokuCompleteEvent;
import wiki.creeper.creeperSudoku.game.event.SudokuEventHub;
import wiki.creeper.creeperSudoku.game.event.SudokuHintEvent;
import wiki.creeper.creeperSudoku.game.event.SudokuMoveEvent;
import wiki.creeper.creeperSudoku.game.event.SudokuStartEvent;

public class SessionManager {

    private final SudokuEngine engine;
    private final SudokuGenerator generator;
    private final SudokuSolver solver;
    private final SudokuEventHub events;
    private final ScoreCalculator scoreCalculator;
    private final PuzzleRepo puzzleRepo;
    private final Map<UUID, Session> sessions = new ConcurrentHashMap<>();
    private final Map<UUID, UUID> playerIndex = new ConcurrentHashMap<>();

    public SessionManager(SudokuEngine engine, SudokuGenerator generator, SudokuSolver solver,
                          SudokuEventHub events, ScoreCalculator scoreCalculator, PuzzleRepo puzzleRepo) {
        this.engine = engine;
        this.generator = generator;
        this.solver = solver;
        this.events = events;
        this.scoreCalculator = scoreCalculator;
        this.puzzleRepo = puzzleRepo;
    }

    public Session create(SessionMode mode, Difficulty difficulty) {
        GeneratedPuzzle puzzle = generator.generate(difficulty);
        UUID id = UUID.randomUUID();
        persistPuzzle(puzzle, difficulty);
        Session session = new Session(id, mode, puzzle);
        sessions.put(id, session);
        return session;
    }

    public Session create(SessionMode mode) {
        return create(mode, Difficulty.EASY);
    }

    public Session createFromRecord(SessionMode mode, PuzzleRecord record) {
        GeneratedPuzzle generated = generator.fromRecord(record);
        Session session = new Session(UUID.randomUUID(), mode, generated);
        sessions.put(session.id(), session);
        return session;
    }

    public Optional<Session> session(UUID id) {
        return Optional.ofNullable(sessions.get(id));
    }

    public Optional<Session> sessionByPlayer(Player player) {
        UUID sessionId = playerIndex.get(player.getUniqueId());
        return sessionId == null ? Optional.empty() : session(sessionId);
    }

    public boolean toggleNoteMode(Session session, Player player) {
        return session.toggleNoteMode(player.getUniqueId());
    }

    public void select(Session session, Player player, int index) {
        session.setSelection(player.getUniqueId(), index);
    }

    public void join(Session session, Player player) {
        boolean wasWaiting = session.status() == SessionStatus.WAITING;
        session.addPlayer(player);
        playerIndex.put(player.getUniqueId(), session.id());
        if (wasWaiting) {
            session.status(SessionStatus.RUNNING);
            events.startBus().emit(new SudokuStartEvent(
                    session.id(),
                    session.mode(),
                    session.difficulty(),
                    List.copyOf(session.players()),
                    session.puzzleId()
            ));
        }
    }

    public void leave(Player player) {
        UUID sessionId = playerIndex.remove(player.getUniqueId());
        if (sessionId == null) {
            return;
        }
        Session session = sessions.get(sessionId);
        if (session != null) {
            session.removePlayer(player);
            if (session.players().isEmpty()) {
                session.status(SessionStatus.ABORTED);
                sessions.remove(sessionId);
                events.abortBus().emit(new SudokuAbortEvent(sessionId, session.status(), "ALL_PLAYERS_LEFT"));
            }
        }
    }

    public ConstraintResult handleMove(Session session, Player player, Move move) {
        var board = session.boardState();
        int previousValue = board.getValue(move.index());
        boolean hadNote = move.noteMode() && move.value() >= 1 && move.value() <= board.symbols()
                && board.hasNote(move.index(), move.value());

        ConstraintResult result = engine.applyMove(board, move);
        boolean success = result.success();

        if (success) {
            session.setSelection(player.getUniqueId(), move.index());
            if (move.noteMode()) {
                boolean hasNote = board.hasNote(move.index(), move.value());
                session.recordMove(new SessionMove(move.index(), hadNote ? 1 : 0, hasNote ? 1 : 0, true, move.value()));
            } else {
                session.recordMove(new SessionMove(move.index(), previousValue, move.value(), false, 0));
                if (engine.isComplete(board)) {
                    session.status(SessionStatus.COMPLETED);
                    long duration = session.startedAt()
                            .map(start -> Duration.between(start, Instant.now()).toMillis())
                            .orElse(0L);
                    int score = scoreCalculator.calculate(session.difficulty(), duration, session.errors(), session.hintsUsed());
                    events.completeBus().emit(new SudokuCompleteEvent(
                            session.id(),
                            session.mode(),
                            List.copyOf(session.players()),
                            duration,
                            session.errors(),
                            session.hintsUsed(),
                            score,
                            Instant.now(),
                            session.puzzleUuid(),
                            session.difficulty()
                    ));
                }
            }
        } else {
            session.incrementErrors();
        }
        events.moveBus().emit(new SudokuMoveEvent(session.id(), player.getUniqueId(), move, success));
        return result;
    }

    public Optional<SessionMove> undo(Session session) {
        Optional<SessionMove> snapshot = session.popUndo();
        snapshot.ifPresent(move -> {
            if (move.noteMode()) {
                session.boardState().setNote(move.index(), move.noteValue(), move.previousValue() == 1);
            } else {
                session.boardState().setValue(move.index(), move.previousValue());
            }
            session.pushRedo(move);
        });
        return snapshot;
    }

    public Optional<SessionMove> redo(Session session) {
        Optional<SessionMove> snapshot = session.popRedo();
        snapshot.ifPresent(move -> {
            if (move.noteMode()) {
                session.boardState().setNote(move.index(), move.noteValue(), move.newValue() == 1);
            } else {
                session.boardState().setValue(move.index(), move.newValue());
            }
            session.recordMove(move, false);
        });
        return snapshot;
    }

    public Optional<Hint> hint(Session session, Player player) {
        Optional<Hint> hint = solver.nextHint(session.boardState());
        hint.ifPresent(h -> {
            session.incrementHints();
            events.hintBus().emit(new SudokuHintEvent(session.id(), player.getUniqueId(), h));
        });
        return hint;
    }

    public void remove(Session session) {
        sessions.remove(session.id());
        playerIndex.entrySet().removeIf(entry -> entry.getValue().equals(session.id()));
    }

    public Collection<Session> all() {
        return sessions.values();
    }

    public SudokuEngine engine() {
        return engine;
    }

    private void persistPuzzle(GeneratedPuzzle puzzle, Difficulty difficulty) {
        try {
            PuzzleRecord record = new PuzzleRecord(UUID.fromString(puzzle.puzzleId()),
                    "classic",
                    puzzle.boardState().size(),
                    serializeBoard(puzzle.boardState()),
                    "{}",
                    difficulty,
                    0,
                    Instant.now());
            puzzleRepo.save(record);
        } catch (Exception ignored) {
            // persistence best-effort to avoid gameplay disruption
        }
    }

    private String serializeBoard(BoardState board) {
        StringBuilder builder = new StringBuilder(board.cellCount());
        for (int i = 0; i < board.cellCount(); i++) {
            builder.append(board.getValue(i));
        }
        return builder.toString();
    }
}
