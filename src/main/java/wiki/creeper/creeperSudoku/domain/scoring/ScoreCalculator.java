package wiki.creeper.creeperSudoku.domain.scoring;

import java.util.Locale;
import wiki.creeper.creeperSudoku.config.ConfigService;

public class ScoreCalculator {

    private final ConfigService.ScoringSettings scoringSettings;

    public ScoreCalculator(ConfigService configService) {
        this(configService.settings().scoring());
    }

    public ScoreCalculator(ConfigService.ScoringSettings scoringSettings) {
        this.scoringSettings = scoringSettings;
    }

    public int calculate(Difficulty difficulty, long timeMs, int errors, int hints) {
        ConfigService.ScoringSettings scoring = this.scoringSettings;
        int base = scoring.baseScores().getOrDefault(difficulty.name().toLowerCase(Locale.ROOT), 500);
        long timeRef = scoring.timeReferenceMs();
        long step = Math.max(1L, scoring.timeStepMs());
        long bonus = Math.max(0L, (timeRef - timeMs + step - 1) / step);
        long penalty = (long) scoring.errorPenalty() * errors + (long) scoring.hintPenalty() * hints;
        long finalScore = base + bonus - penalty;
        return (int) Math.max(0, finalScore);
    }
}
