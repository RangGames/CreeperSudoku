package wiki.creeper.creeperSudoku.command;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import wiki.creeper.creeperSudoku.domain.scoring.Difficulty;
import wiki.creeper.creeperSudoku.game.session.Session;
import wiki.creeper.creeperSudoku.game.session.SessionManager;
import wiki.creeper.creeperSudoku.game.session.SessionMode;
import wiki.creeper.creeperSudoku.ui.hud.HudService;
import wiki.creeper.creeperSudoku.ui.inventory.InventoryUI;
import wiki.creeper.creeperSudoku.ui.map.MapRendererService;

public class SudokuCommand implements CommandExecutor, TabCompleter {

    private final SessionManager sessionManager;
    private final MapRendererService mapRendererService;
    private final HudService hudService;
    private final InventoryUI inventoryUI;

    public SudokuCommand(SessionManager sessionManager, MapRendererService mapRendererService,
                         HudService hudService, InventoryUI inventoryUI) {
        this.sessionManager = sessionManager;
        this.mapRendererService = mapRendererService;
        this.hudService = hudService;
        this.inventoryUI = inventoryUI;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Players only");
            return true;
        }

        if (args.length == 0) {
            startSolo(player, Difficulty.EASY);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "start" -> {
                Difficulty difficulty = parseDifficulty(args.length > 1 ? args[1] : null);
                startSolo(player, difficulty);
            }
            case "leave" -> {
                sessionManager.leave(player);
                hudService.clear(player);
                player.sendMessage(ChatColor.YELLOW + "Left the current Sudoku session.");
            }
            case "undo" -> sessionManager.sessionByPlayer(player).ifPresentOrElse(session -> {
                sessionManager.undo(session);
                mapRendererService.redrawBoard(session);
                hudService.update(player, session);
                player.sendMessage(ChatColor.GREEN + "Undid last move.");
            }, () -> player.sendMessage(ChatColor.RED + "No active session."));
            case "redo" -> sessionManager.sessionByPlayer(player).ifPresentOrElse(session -> {
                sessionManager.redo(session);
                mapRendererService.redrawBoard(session);
                hudService.update(player, session);
                player.sendMessage(ChatColor.GREEN + "Redid move.");
            }, () -> player.sendMessage(ChatColor.RED + "No active session."));
            case "hint" -> sessionManager.sessionByPlayer(player).ifPresentOrElse(session -> {
                sessionManager.hint(session, player).ifPresentOrElse(hint -> {
                            player.sendMessage(ChatColor.AQUA + "Hint: cell "
                                    + (char) ('A' + hint.index() % session.boardState().size())
                                    + (hint.index() / session.boardState().size() + 1)
                                    + " -> " + hint.value());
                            hudService.update(player, session);
                        },
                        () -> player.sendMessage(ChatColor.RED + "No deterministic hint found."));
            }, () -> player.sendMessage(ChatColor.RED + "No active session."));
            case "gui" -> sessionManager.sessionByPlayer(player).ifPresentOrElse(session -> {
                inventoryUI.openNumberPad(player, session.boardState());
            }, () -> player.sendMessage(ChatColor.RED + "No active session."));
            default -> player.sendMessage(ChatColor.RED + "Unknown subcommand. Use /" + label + " start|leave|undo|redo|hint|gui");
        }
        return true;
    }

    private void startSolo(Player player, Difficulty difficulty) {
        sessionManager.sessionByPlayer(player).ifPresent(session -> {
            sessionManager.leave(player);
        });
        Session session = sessionManager.create(SessionMode.SOLO, difficulty);
        sessionManager.join(session, player);
        mapRendererService.giveBoardMap(session, player);
        mapRendererService.redrawBoard(session);
        hudService.update(player, session);
        player.sendMessage(ChatColor.GREEN + "Started a " + difficulty.name().toLowerCase(Locale.ROOT) + " Sudoku session.");
    }

    private Difficulty parseDifficulty(String raw) {
        if (raw == null) {
            return Difficulty.EASY;
        }
        try {
            return Difficulty.valueOf(raw.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return Difficulty.EASY;
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("start", "leave", "undo", "redo", "hint", "gui");
        }
        if (args.length == 2 && "start".equalsIgnoreCase(args[0])) {
            return Arrays.stream(Difficulty.values()).map(Enum::name).toList();
        }
        return List.of();
    }
}
