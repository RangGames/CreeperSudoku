package wiki.creeper.creeperSudoku.domain.generator;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import wiki.creeper.creeperSudoku.domain.generator.SudokuGenerator.GeneratedPuzzle;
import wiki.creeper.creeperSudoku.domain.scoring.Difficulty;
import wiki.creeper.creeperSudoku.persistence.model.PuzzleRecord;
import wiki.creeper.creeperSudoku.persistence.repo.PuzzleRepo;

public class DailyPuzzleService {

    private final PuzzleRepo puzzleRepo;
    private final SudokuGenerator generator;

    public DailyPuzzleService(PuzzleRepo puzzleRepo, SudokuGenerator generator) {
        this.puzzleRepo = puzzleRepo;
        this.generator = generator;
    }

    public PuzzleRecord ensureDailyPuzzle(Difficulty difficulty) {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        String variantKey = "daily-" + today;
        Optional<PuzzleRecord> existing = puzzleRepo.findRandom(difficulty, variantKey);
        if (existing.isPresent()) {
            return existing.get();
        }
        GeneratedPuzzle generated = generator.generate(difficulty);
        PuzzleRecord record = new PuzzleRecord(UUID.fromString(generated.puzzleId()), variantKey,
                generated.boardState().size(), serializeBoard(generated.boardState()), "{}", difficulty, 0,
                Instant.now());
        puzzleRepo.save(record);
        return record;
    }

    private String serializeBoard(wiki.creeper.creeperSudoku.domain.board.BoardState board) {
        StringBuilder builder = new StringBuilder(board.cellCount());
        for (int i = 0; i < board.cellCount(); i++) {
            builder.append(board.getValue(i));
        }
        return builder.toString();
    }
}
