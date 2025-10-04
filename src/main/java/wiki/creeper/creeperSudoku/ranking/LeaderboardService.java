package wiki.creeper.creeperSudoku.ranking;

import java.util.Collections;
import java.util.List;
import wiki.creeper.creeperSudoku.config.ConfigService;

public class LeaderboardService {

    private final ConfigService configService;

    public LeaderboardService(ConfigService configService) {
        this.configService = configService;
    }

    public List<String> topEntries(String scope) {
        return Collections.emptyList();
    }

    public void refreshCaches() {
        // TODO connect to persistence layer
    }
}
