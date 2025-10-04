package wiki.creeper.creeperSudoku;

import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import wiki.creeper.creeperSudoku.command.SudokuCommand;
import wiki.creeper.creeperSudoku.config.ConfigService;
import wiki.creeper.creeperSudoku.domain.constraint.ConstraintSet;
import wiki.creeper.creeperSudoku.domain.constraint.StandardConstraintFactory;
import wiki.creeper.creeperSudoku.domain.engine.SudokuEngine;
import wiki.creeper.creeperSudoku.domain.generator.SudokuGenerator;
import wiki.creeper.creeperSudoku.domain.hint.SudokuSolver;
import wiki.creeper.creeperSudoku.domain.scoring.ScoreCalculator;
import wiki.creeper.creeperSudoku.game.event.SudokuEventBridge;
import wiki.creeper.creeperSudoku.game.event.SudokuEventHub;
import wiki.creeper.creeperSudoku.game.session.SessionManager;
import wiki.creeper.creeperSudoku.persistence.storage.DatabaseProvider;
import wiki.creeper.creeperSudoku.ranking.LeaderboardService;
import wiki.creeper.creeperSudoku.ui.hud.HudService;
import wiki.creeper.creeperSudoku.ui.input.ChatInputListener;
import wiki.creeper.creeperSudoku.ui.input.InputParser;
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

        MapRendererService mapRendererService = new MapRendererService(this);
        services.register(MapRendererService.class, mapRendererService);

        HudService hudService = new HudService(this, engine);
        services.register(HudService.class, hudService);

        InventoryUI inventoryUI = new InventoryUI();
        services.register(InventoryUI.class, inventoryUI);

        InputParser inputParser = new InputParser();
        services.register(InputParser.class, inputParser);

        SessionManager sessionManager = new SessionManager(engine, generator, solver, eventHub, scoreCalculator);
        services.register(SessionManager.class, sessionManager);

        SudokuEventBridge eventBridge = new SudokuEventBridge(eventHub, sessionManager, mapRendererService, hudService);
        services.register(SudokuEventBridge.class, eventBridge);

        DatabaseProvider databaseProvider = new DatabaseProvider(configService);
        services.register(DatabaseProvider.class, databaseProvider);

        LeaderboardService leaderboardService = new LeaderboardService(configService);
        services.register(LeaderboardService.class, leaderboardService);

        registerCommands(sessionManager, mapRendererService, hudService, inventoryUI);
        registerListeners(sessionManager, inputParser, mapRendererService, hudService);

        Bukkit.getLogger().info("CreeperSudoku loaded configuration profile: " + configService.describe());
    }

    private void registerCommands(SessionManager sessionManager, MapRendererService mapRendererService,
                                  HudService hudService, InventoryUI inventoryUI) {
        PluginCommand command = getCommand("sudoku");
        if (command != null) {
            SudokuCommand executor = new SudokuCommand(sessionManager, mapRendererService, hudService, inventoryUI);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        } else {
            getLogger().severe("/sudoku command is not defined in plugin.yml");
        }
    }

    private void registerListeners(SessionManager sessionManager, InputParser parser,
                                   MapRendererService mapRendererService, HudService hudService) {
        ChatInputListener chatListener = new ChatInputListener(this, sessionManager, parser, mapRendererService, hudService);
        getServer().getPluginManager().registerEvents(chatListener, this);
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
