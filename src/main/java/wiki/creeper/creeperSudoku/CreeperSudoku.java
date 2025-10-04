package wiki.creeper.creeperSudoku;

import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import wiki.creeper.creeperSudoku.command.SudokuCommand;
import wiki.creeper.creeperSudoku.config.ConfigService;
import wiki.creeper.creeperSudoku.config.MessageService;
import wiki.creeper.creeperSudoku.domain.constraint.ConstraintSet;
import wiki.creeper.creeperSudoku.domain.constraint.StandardConstraintFactory;
import wiki.creeper.creeperSudoku.domain.engine.SudokuEngine;
import wiki.creeper.creeperSudoku.domain.generator.DailyPuzzleScheduler;
import wiki.creeper.creeperSudoku.domain.generator.DailyPuzzleService;
import wiki.creeper.creeperSudoku.domain.generator.SudokuGenerator;
import wiki.creeper.creeperSudoku.domain.hint.SudokuSolver;
import wiki.creeper.creeperSudoku.domain.scoring.ScoreCalculator;
import wiki.creeper.creeperSudoku.game.event.SudokuEventBridge;
import wiki.creeper.creeperSudoku.game.event.SudokuEventHub;
import wiki.creeper.creeperSudoku.game.result.GameResultService;
import wiki.creeper.creeperSudoku.game.session.SessionManager;
import wiki.creeper.creeperSudoku.persistence.repo.PlayerRepo;
import wiki.creeper.creeperSudoku.persistence.repo.PuzzleRepo;
import wiki.creeper.creeperSudoku.persistence.repo.ScoreRepo;
import wiki.creeper.creeperSudoku.persistence.storage.DatabaseProvider;
import wiki.creeper.creeperSudoku.persistence.storage.JdbcPlayerRepo;
import wiki.creeper.creeperSudoku.persistence.storage.JdbcPuzzleRepo;
import wiki.creeper.creeperSudoku.persistence.storage.JdbcScoreRepo;
import wiki.creeper.creeperSudoku.persistence.storage.SchemaManager;
import wiki.creeper.creeperSudoku.ranking.AntiCheatService;
import wiki.creeper.creeperSudoku.ranking.LeaderboardService;
import wiki.creeper.creeperSudoku.ranking.SeasonService;
import wiki.creeper.creeperSudoku.ui.hud.HudService;
import wiki.creeper.creeperSudoku.ui.input.ChatInputListener;
import wiki.creeper.creeperSudoku.ui.input.ChatUI;
import wiki.creeper.creeperSudoku.ui.input.InputParser;
import wiki.creeper.creeperSudoku.ui.inventory.InventoryInputListener;
import wiki.creeper.creeperSudoku.ui.inventory.InventoryUI;
import wiki.creeper.creeperSudoku.ui.map.MapRendererService;
import wiki.creeper.creeperSudoku.util.ServiceRegistry;

public final class CreeperSudoku extends JavaPlugin {

    private ServiceRegistry services;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        services = new ServiceRegistry();

        ConfigService configService = new ConfigService(this);
        services.register(ConfigService.class, configService);

        MessageService messageService = new MessageService(this, configService);
        services.register(MessageService.class, messageService);

        ConstraintSet constraintSet = StandardConstraintFactory.standard9x9();
        SudokuEngine engine = new SudokuEngine(constraintSet);
        services.register(SudokuEngine.class, engine);

        SudokuGenerator generator = new SudokuGenerator();
        services.register(SudokuGenerator.class, generator);

        SudokuSolver solver = new SudokuSolver(engine);
        services.register(SudokuSolver.class, solver);

        ScoreCalculator scoreCalculator = new ScoreCalculator(configService);
        services.register(ScoreCalculator.class, scoreCalculator);

        SudokuEventHub eventHub = new SudokuEventHub();
        services.register(SudokuEventHub.class, eventHub);

        MapRendererService mapRendererService = new MapRendererService(this, messageService);
        services.register(MapRendererService.class, mapRendererService);

        InventoryUI inventoryUI = new InventoryUI(messageService);
        services.register(InventoryUI.class, inventoryUI);

        ChatUI chatUI = new ChatUI(messageService);
        services.register(ChatUI.class, chatUI);

        InputParser inputParser = new InputParser();
        services.register(InputParser.class, inputParser);


        DatabaseProvider databaseProvider = new DatabaseProvider(configService);
        services.register(DatabaseProvider.class, databaseProvider);
        try {
            new SchemaManager(databaseProvider).migrate();
        } catch (Exception ex) {
            getLogger().severe("Failed to migrate database: " + ex.getMessage());
        }

        PuzzleRepo puzzleRepo = new JdbcPuzzleRepo(databaseProvider, configService);
        services.register(PuzzleRepo.class, puzzleRepo);

        ScoreRepo scoreRepo = new JdbcScoreRepo(databaseProvider);
        services.register(ScoreRepo.class, scoreRepo);

        boolean sqlite = configService.settings().database().type() == ConfigService.DatabaseType.SQLITE;
        PlayerRepo playerRepo = new JdbcPlayerRepo(databaseProvider, sqlite);
        services.register(PlayerRepo.class, playerRepo);

        SeasonService seasonService = new SeasonService(configService);
        services.register(SeasonService.class, seasonService);

        AntiCheatService antiCheatService = new AntiCheatService(getLogger(), configService);
        services.register(AntiCheatService.class, antiCheatService);

        LeaderboardService leaderboardService = new LeaderboardService(configService, scoreRepo);
        services.register(LeaderboardService.class, leaderboardService);

        SessionManager sessionManager = new SessionManager(engine, generator, solver, eventHub, scoreCalculator, puzzleRepo);
        services.register(SessionManager.class, sessionManager);

        DailyPuzzleService dailyPuzzleService = new DailyPuzzleService(puzzleRepo, generator);
        services.register(DailyPuzzleService.class, dailyPuzzleService);

        DailyPuzzleScheduler dailyScheduler = new DailyPuzzleScheduler(this, dailyPuzzleService);
        services.register(DailyPuzzleScheduler.class, dailyScheduler);

        GameResultService gameResultService = new GameResultService(eventHub, scoreRepo, playerRepo, leaderboardService, antiCheatService, seasonService);
        services.register(GameResultService.class, gameResultService);

        HudService hudService = new HudService(this, engine, sessionManager);
        services.register(HudService.class, hudService);

        SudokuEventBridge eventBridge = new SudokuEventBridge(eventHub, sessionManager, mapRendererService, hudService, messageService);
        services.register(SudokuEventBridge.class, eventBridge);

        registerCommands(sessionManager, mapRendererService, hudService, inventoryUI, chatUI, messageService, dailyPuzzleService, leaderboardService, seasonService, generator, puzzleRepo);
        registerListeners(sessionManager, inputParser, mapRendererService, hudService, messageService, inventoryUI);

        Bukkit.getLogger().info("CreeperSudoku loaded configuration profile: " + configService.describe());
    }

    private void registerCommands(SessionManager sessionManager, MapRendererService mapRendererService,
                                  HudService hudService, InventoryUI inventoryUI, ChatUI chatUI,
                                  MessageService messageService, DailyPuzzleService dailyPuzzleService,
                                  LeaderboardService leaderboardService, SeasonService seasonService,
                                  SudokuGenerator generator, PuzzleRepo puzzleRepo) {
        PluginCommand command = getCommand("sudoku");
        if (command != null) {
            SudokuCommand executor = new SudokuCommand(this, sessionManager, mapRendererService, hudService, inventoryUI, chatUI, messageService, dailyPuzzleService, leaderboardService, seasonService, generator, puzzleRepo);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        } else {
            getLogger().severe("/sudoku command is not defined in plugin.yml");
        }
    }

    private void registerListeners(SessionManager sessionManager, InputParser parser,
                                   MapRendererService mapRendererService, HudService hudService, MessageService messageService,
                                   InventoryUI inventoryUI) {
        ChatInputListener chatListener = new ChatInputListener(this, sessionManager, parser, mapRendererService, hudService, messageService);
        InventoryInputListener inventoryListener = new InventoryInputListener(this, sessionManager, inventoryUI, messageService, mapRendererService, hudService);
        getServer().getPluginManager().registerEvents(chatListener, this);
        getServer().getPluginManager().registerEvents(inventoryListener, this);
    }

    @Override
    public void onDisable() {
        if (services != null) {
            services.close();
        }
        services = null;
    }

    public <T> T service(Class<T> type) {
        if (services == null) {
            throw new IllegalStateException("Services not initialised yet");
        }
        return services.resolve(type);
    }
}
