package wiki.creeper.creeperSudoku.ui.input;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import wiki.creeper.creeperSudoku.CreeperSudoku;
import wiki.creeper.creeperSudoku.config.MessageService;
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
    private final MessageService messageService;

    public ChatInputListener(CreeperSudoku plugin, SessionManager sessionManager, InputParser parser,
                             MapRendererService mapRendererService, HudService hudService, MessageService messageService) {
        this.plugin = plugin;
        this.sessionManager = sessionManager;
        this.parser = parser;
        this.mapRendererService = mapRendererService;
        this.hudService = hudService;
        this.messageService = messageService;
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
                }, () -> messageService.send(player, "messages.session.no_active"));
            });
        });
    }

    private void handleMove(Player player, Session session, InputParser.ParseResult parseResult) {
        if (parseResult.row() >= session.boardState().size() || parseResult.column() >= session.boardState().size()) {
            messageService.send(player, "messages.session.input.invalid", "OUT_OF_RANGE");
            return;
        }
        int index = parseResult.toIndex(session.boardState().size());
        boolean noteMode = session.noteMode(player.getUniqueId());
        if (noteMode && parseResult.value() == 0) {
            messageService.send(player, "messages.session.input.note_zero");
            return;
        }
        Move move = new Move(index, parseResult.value(), noteMode);
        ConstraintResult result = sessionManager.handleMove(session, player, move);
        if (result.success()) {
            session.setSelection(player.getUniqueId(), index);
            mapRendererService.redrawBoard(session);
            hudService.update(player, session);
            String coordinate = formatCoordinate(session, index);
            if (noteMode) {
                messageService.send(player, "messages.session.input.note", coordinate, parseResult.value());
            } else if (parseResult.value() == 0) {
                messageService.send(player, "messages.session.input.clear", coordinate);
            } else {
                messageService.send(player, "messages.session.input.place", coordinate, parseResult.value());
            }
        } else {
            String reason = result.violations().isEmpty() ? "INVALID" : result.violations().get(0).reason();
            messageService.send(player, "messages.session.input.invalid", reason);
        }
    }
    private String formatCoordinate(Session session, int index) {
        int row = index / session.boardState().size();
        int column = index % session.boardState().size();
        return String.format("%c%d", 'A' + column, row + 1);
    }
}
