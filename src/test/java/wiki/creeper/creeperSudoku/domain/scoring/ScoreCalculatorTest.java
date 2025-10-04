package wiki.creeper.creeperSudoku.domain.scoring;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import wiki.creeper.creeperSudoku.config.ConfigService;

class ScoreCalculatorTest {

    private ScoreCalculator calculator;

    @BeforeEach
    void setUp() {
        ConfigService.ScoringSettings scoringSettings = new ConfigService.ScoringSettings(
                Map.of("easy", 500, "normal", 800, "hard", 1200, "expert", 1600),
                900_000L,
                1_000L,
                10,
                20
        );
        calculator = new ScoreCalculator(scoringSettings);
    }

    @Test
    void appliesTimeBonusAndPenalties() {
        int score = calculator.calculate(Difficulty.EASY, 600_000L, 2, 1);
        assertEquals(500 + 300 - (2 * 10 + 1 * 20), score);
    }
}
