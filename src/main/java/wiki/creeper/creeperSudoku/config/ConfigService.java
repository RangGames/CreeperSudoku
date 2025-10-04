package wiki.creeper.creeperSudoku.config;

import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import wiki.creeper.creeperSudoku.CreeperSudoku;

public final class ConfigService {

    private final CreeperSudoku plugin;
    private final Settings settings;

    public ConfigService(CreeperSudoku plugin) {
        this.plugin = plugin;
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();
        this.settings = read(config);
    }

    private Settings read(FileConfiguration config) {
        DatabaseSettings db = new DatabaseSettings(
                DatabaseType.valueOf(config.getString("database.type", "sqlite").toUpperCase(Locale.ROOT)),
                new MysqlSettings(
                        config.getString("database.mysql.host", "localhost"),
                        config.getInt("database.mysql.port", 3306),
                        config.getString("database.mysql.user", "sudoku"),
                        config.getString("database.mysql.pass", "secret"),
                        config.getString("database.mysql.database", "sudoku")
                )
        );

        RenderSettings render = new RenderSettings(
                config.getInt("render.cellSize", 12),
                config.getInt("render.thin", 1),
                config.getInt("render.thick", 2),
                config.getInt("render.margin", 5),
                config.getBoolean("render.highlightRowCol", true),
                config.getBoolean("render.highlightBox", true),
                config.getBoolean("render.useBossBar", true),
                config.getString("render.palette", "default")
        );

        ChatInput chat = new ChatInput(
                config.getBoolean("input.chat.enabled", true),
                config.getBoolean("input.chat.requirePrefix", false),
                config.getString("input.chat.prefix", "#sd")
        );

        InputSettings input = new InputSettings(
                chat,
                config.getBoolean("input.clickChat", true),
                config.getBoolean("input.inventoryGui", true)
        );

        PuzzleSettings puzzle = new PuzzleSettings(
                config.getInt("puzzle.preloadPerDifficulty", 10),
                config.getInt("puzzle.generationThreads", 2),
                config.getInt("puzzle.uniqueCheckMaxMs", 50)
        );

        DifficultyBuckets difficultyBuckets = loadDifficultyBuckets(config.getConfigurationSection("difficulty.buckets"));

        ScoringSettings scoring = new ScoringSettings(
                config.getConfigurationSection("scoring.base").getValues(false).entrySet().stream()
                        .collect(Collectors.toMap(Map.Entry::getKey, entry -> ((Number) entry.getValue()).intValue())),
                config.getLong("scoring.timeRefMs", 900_000L),
                config.getLong("scoring.timeStepMs", 1_000L),
                config.getInt("scoring.errorPenalty", 10),
                config.getInt("scoring.hintPenalty", 20)
        );

        LeaderboardSettings leaderboard = new LeaderboardSettings(
                config.getInt("leaderboard.topN", 100),
                config.getInt("leaderboard.seasonLengthDays", 90)
        );

        VersusSettings versus = new VersusSettings(
                config.getInt("modes.versus.mmr.kFactor", 24),
                config.getInt("modes.versus.mmr.default", 1500)
        );

        VariantSettings variants = new VariantSettings(
                config.getBoolean("variants.enableHyper", true),
                config.getBoolean("variants.enableJigsaw", true),
                config.getBoolean("variants.enableKiller", true),
                config.getBoolean("variants.enable16x16", true),
                config.getBoolean("variants.mapMosaic16x16", true)
        );

        LocaleSettings locale = new LocaleSettings(
                config.getString("locale.default", "ko_kr"),
                config.getString("locale.fallback", "en_us")
        );

        boolean enableDebug = config.getBoolean("logging.enableDebug", false);

        return new Settings(db, render, input, puzzle, difficultyBuckets, scoring, leaderboard, versus, variants, locale,
                enableDebug);
    }

    private DifficultyBuckets loadDifficultyBuckets(ConfigurationSection section) {
        if (section == null) {
            return new DifficultyBuckets(Map.of());
        }
        Map<String, DifficultyRange> ranges = section.getValues(false).entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> {
                    if (entry.getValue() instanceof ConfigurationSection rangeSection) {
                        int min = rangeSection.getInt("min");
                        int max = rangeSection.getInt("max");
                        return new DifficultyRange(min, max);
                    }
                    return new DifficultyRange(0, 0);
                }));
        return new DifficultyBuckets(ranges);
    }

    public Settings settings() {
        return settings;
    }

    public CreeperSudoku plugin() {
        return plugin;
    }

    public String describe() {
        return settings.database().type().name() + "/palette=" + settings.render().palette();
    }

    public record Settings(
            DatabaseSettings database,
            RenderSettings render,
            InputSettings input,
            PuzzleSettings puzzle,
            DifficultyBuckets difficulty,
            ScoringSettings scoring,
            LeaderboardSettings leaderboard,
            VersusSettings versus,
            VariantSettings variants,
            LocaleSettings locale,
            boolean debugLogging
    ) {
    }

    public record DatabaseSettings(DatabaseType type, MysqlSettings mysql) {
    }

    public enum DatabaseType {
        SQLITE,
        MYSQL
    }

    public record MysqlSettings(String host, int port, String user, String password, String database) {
    }

    public record RenderSettings(int cellSize, int thinLine, int thickLine, int margin, boolean highlightRowCol,
                                 boolean highlightBox, boolean bossBar, String palette) {
    }

    public record ChatInput(boolean enabled, boolean requirePrefix, String prefix) {
    }

    public record InputSettings(ChatInput chat, boolean clickChat, boolean inventoryGui) {
    }

    public record PuzzleSettings(int preloadPerDifficulty, int generationThreads, int uniqueCheckMaxMs) {
    }

    public record DifficultyBuckets(Map<String, DifficultyRange> ranges) {
        public DifficultyRange get(String key) {
            return ranges.get(key);
        }
    }

    public record DifficultyRange(int min, int max) {
    }

    public record ScoringSettings(Map<String, Integer> baseScores, long timeReferenceMs, long timeStepMs,
                                  int errorPenalty, int hintPenalty) {
    }

    public record LeaderboardSettings(int topN, int seasonLengthDays) {
    }

    public record VersusSettings(int kFactor, int defaultMmr) {
    }

    public record VariantSettings(boolean hyper, boolean jigsaw, boolean killer, boolean hexadoku,
                                  boolean mosaic16x16) {
    }

    public record LocaleSettings(String defaultLocale, String fallbackLocale) {
    }
}
