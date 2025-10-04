package wiki.creeper.creeperSudoku.ranking;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.IsoFields;
import wiki.creeper.creeperSudoku.config.ConfigService;

public class SeasonService {

    private final int seasonLengthDays;

    public SeasonService(ConfigService configService) {
        this.seasonLengthDays = configService.settings().leaderboard().seasonLengthDays();
    }

    public String dailyKey() {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        return "daily-" + today;
    }

    public String weeklyKey() {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        return "weekly-" + today.get(IsoFields.WEEK_BASED_YEAR) + '-' + today.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
    }

    public String seasonKey() {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        int epochDays = (int) today.toEpochDay();
        int seasonIndex = seasonLengthDays <= 0 ? 0 : epochDays / seasonLengthDays;
        return "season-" + seasonIndex;
    }

    public String globalKey() {
        return "global";
    }
}
