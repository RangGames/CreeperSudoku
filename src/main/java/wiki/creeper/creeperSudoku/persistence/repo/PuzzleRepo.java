package wiki.creeper.creeperSudoku.persistence.repo;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import wiki.creeper.creeperSudoku.domain.scoring.Difficulty;
import wiki.creeper.creeperSudoku.persistence.model.PuzzleRecord;

public interface PuzzleRepo {

    Optional<PuzzleRecord> findById(UUID id);

    Optional<PuzzleRecord> findRandom(Difficulty difficulty, String variant);

    void save(PuzzleRecord record);

    List<PuzzleRecord> listRecent(int limit);
}
