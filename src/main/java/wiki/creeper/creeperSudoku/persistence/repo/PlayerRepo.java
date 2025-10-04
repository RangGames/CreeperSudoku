package wiki.creeper.creeperSudoku.persistence.repo;

import java.util.Optional;
import java.util.UUID;
import wiki.creeper.creeperSudoku.persistence.model.PlayerStatsRecord;

public interface PlayerRepo {

    Optional<PlayerStatsRecord> find(UUID playerId);

    void upsert(PlayerStatsRecord record);
}
