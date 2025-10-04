package wiki.creeper.creeperSudoku.ranking;

import java.util.UUID;
import java.util.logging.Logger;
import wiki.creeper.creeperSudoku.config.ConfigService;
import wiki.creeper.creeperSudoku.domain.scoring.Difficulty;

public class AntiCheatService {

    private final Logger logger;
    private final ConfigService configService;

    public AntiCheatService(Logger logger, ConfigService configService) {
        this.logger = logger;
        this.configService = configService;
    }

    public boolean isSuspect(UUID playerId, Difficulty difficulty, long timeMs, int hintsUsed) {
        long threshold = switch (difficulty) {
            case EASY -> 30_000L;
            case NORMAL -> 60_000L;
            case HARD -> 90_000L;
            case EXPERT -> 120_000L;
        };
        boolean suspicious = hintsUsed == 0 && timeMs < threshold;
        if (suspicious) {
            logger.warning("Potential anomaly detected for player " + playerId + " difficulty=" + difficulty
                    + " timeMs=" + timeMs);
        }
        return suspicious;
    }
}
