package wiki.creeper.creeperSudoku.persistence.model;

import java.time.Instant;
import java.util.UUID;

public record PlayerStatsRecord(UUID playerId, int clears, long avgTimeMs, long bestTimeMs,
                                Instant lastActive, int mmr) {
}
