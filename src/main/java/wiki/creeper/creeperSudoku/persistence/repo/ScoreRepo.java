package wiki.creeper.creeperSudoku.persistence.repo;

import java.util.List;
import java.util.UUID;
import wiki.creeper.creeperSudoku.persistence.model.ScoreRecord;

public interface ScoreRepo {

    void save(ScoreRecord record);

    List<ScoreRecord> topScores(String scope, int limit);

    List<ScoreRecord> scoresForPlayer(UUID playerId, int limit);
}
