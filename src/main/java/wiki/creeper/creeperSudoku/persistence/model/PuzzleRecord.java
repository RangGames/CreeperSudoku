package wiki.creeper.creeperSudoku.persistence.model;

import java.time.Instant;
import java.util.UUID;
import wiki.creeper.creeperSudoku.domain.scoring.Difficulty;

public record PuzzleRecord(UUID id, String variant, int size, String givens, String constraints,
                           Difficulty difficulty, int rating, Instant createdAt) {
}
