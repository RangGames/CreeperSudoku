package wiki.creeper.creeperSudoku.game.event;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import wiki.creeper.creeperSudoku.game.session.Session;
import wiki.creeper.creeperSudoku.game.session.SessionManager;
import wiki.creeper.creeperSudoku.ui.hud.HudService;
import wiki.creeper.creeperSudoku.ui.map.MapRendererService;

public class SudokuEventBridge {

    private final SessionManager sessionManager;
    private final MapRendererService mapRendererService;
    private final HudService hudService;

    public SudokuEventBridge(SudokuEventHub hub, SessionManager sessionManager,
                             MapRendererService mapRendererService, HudService hudService) {
        this.sessionManager = sessionManager;
        this.mapRendererService = mapRendererService;
        this.hudService = hudService;
        hub.moveBus().register(this::onMove);
        hub.completeBus().register(this::onComplete);
        hub.abortBus().register(this::onAbort);
    }

    private void onMove(SudokuMoveEvent event) {
        sessionManager.session(event.sessionId()).ifPresent(session -> {
            mapRendererService.redrawBoard(session);
            session.players().forEach(playerId -> {
                Player player = Bukkit.getPlayer(playerId);
                if (player != null) {
                    hudService.update(player, session);
                }
            });
        });
    }

    private void onAbort(SudokuAbortEvent event) {
        sessionManager.session(event.sessionId()).ifPresent(session -> {
            session.players().forEach(playerId -> {
                Player player = Bukkit.getPlayer(playerId);
                if (player != null) {
                    player.sendMessage(ChatColor.RED + "Sudoku aborted: " + event.reason());
                    hudService.clear(player);
                }
            });
            mapRendererService.release(session);
        });
    }

    private void onComplete(SudokuCompleteEvent event) {
        sessionManager.session(event.sessionId()).ifPresent(session -> {
            session.players().forEach(playerId -> {
                Player player = Bukkit.getPlayer(playerId);
                if (player != null) {
                    player.sendMessage(ChatColor.GOLD + "Sudoku complete! Score: " + event.score());
                    hudService.clear(player);
                }
            });
            mapRendererService.release(session);
        });
    }
}
