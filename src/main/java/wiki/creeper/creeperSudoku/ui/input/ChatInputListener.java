package wiki.creeper.creeperSudoku.ui.input;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import wiki.creeper.creeperSudoku.CreeperSudoku;
import wiki.creeper.creeperSudoku.domain.board.Move;
import wiki.creeper.creeperSudoku.domain.constraint.ConstraintResult;
import wiki.creeper.creeperSudoku.game.session.Session;
import wiki.creeper.creeperSudoku.game.session.SessionManager;
import wiki.creeper.creeperSudoku.ui.hud.HudService;
import wiki.creeper.creeperSudoku.ui.map.MapRendererService;

public class ChatInputListener implements Listener {

    private final CreeperSudoku plugin;
    private final SessionManager sessionManager;
    private final InputParser parser;
    private final MapRendererService mapRendererService;
    private final HudService hudService;

    public ChatInputListener(CreeperSudoku plugin, SessionManager sessionManager, InputParser parser,
                             MapRendererService mapRendererService, HudService hudService) {
        this.plugin = plugin;
        this.sessionManager = sessionManager;
        this.parser = parser;
        this.mapRendererService = mapRendererService;
        this.hudService = hudService;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        if (parser.parse(event.getMessage()).isEmpty()) {
            return;
        }
        event.setCancelled(true);
        parser.parse(event.getMessage()).ifPresent(result -> {
            Bukkit.getScheduler().runTask(plugin, () -> {
                sessionManager.sessionByPlayer(player).ifPresentOrElse(session -> {
                    handleMove(player, session, result);
                }, () -> player.sendMessage(ChatColor.RED + "No active Sudoku session."));
            });
        });
    }

    private void handleMove(Player player, Session session, InputParser.ParseResult parseResult) {
        if (parseResult.row() >= session.boardState().size() || parseResult.column() >= session.boardState().size()) {
            player.sendMessage(ChatColor.RED + "Input outside of board range.");
            return;
        }
        int index = parseResult.toIndex(session.boardState().size());
        Move move = new Move(index, parseResult.value(), false);
        ConstraintResult result = sessionManager.handleMove(session, player, move);
        if (result.success()) {
            mapRendererService.redrawBoard(session);
            hudService.update(player, session);
            player.sendMessage(ChatColor.GREEN + "Placed " + parseResult.value() + " at "
                    + (char) ('A' + parseResult.column()) + (parseResult.row() + 1));
        } else {
            String reason = result.violations().isEmpty() ? "INVALID" : result.violations().get(0).reason();
            player.sendMessage(ChatColor.RED + "Move rejected: " + reason);
        }
    }
}
