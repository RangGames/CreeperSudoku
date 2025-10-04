package wiki.creeper.creeperSudoku.ui.inventory;

import java.util.Optional;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import wiki.creeper.creeperSudoku.CreeperSudoku;
import wiki.creeper.creeperSudoku.config.MessageService;
import wiki.creeper.creeperSudoku.domain.board.Move;
import wiki.creeper.creeperSudoku.domain.constraint.ConstraintResult;
import wiki.creeper.creeperSudoku.game.session.Session;
import wiki.creeper.creeperSudoku.game.session.SessionManager;
import wiki.creeper.creeperSudoku.ui.hud.HudService;
import wiki.creeper.creeperSudoku.ui.map.MapRendererService;

public class InventoryInputListener implements Listener {

    private final CreeperSudoku plugin;
    private final SessionManager sessionManager;
    private final InventoryUI inventoryUI;
    private final MessageService messageService;
    private final MapRendererService mapRendererService;
    private final HudService hudService;

    public InventoryInputListener(CreeperSudoku plugin, SessionManager sessionManager, InventoryUI inventoryUI,
                                  MessageService messageService, MapRendererService mapRendererService,
                                  HudService hudService) {
        this.plugin = plugin;
        this.sessionManager = sessionManager;
        this.inventoryUI = inventoryUI;
        this.messageService = messageService;
        this.mapRendererService = mapRendererService;
        this.hudService = hudService;
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onInventoryClick(InventoryClickEvent event) {
        InventoryView view = event.getView();
        Inventory topInventory = view.getTopInventory();
        if (topInventory == null || !InventoryUI.TITLE.equals(view.getTitle())) {
            return;
        }
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        sessionManager.sessionByPlayer(player).ifPresentOrElse(session -> handleClick(event.getRawSlot(), player, session),
                () -> {
                    messageService.send(player, "messages.session.no_active");
                    player.closeInventory();
                });
    }

    private void handleClick(int slot, Player player, Session session) {
        if (slot == 4) {
            boolean enabled = sessionManager.toggleNoteMode(session, player);
            mapRendererService.redrawBoard(session);
            messageService.send(player, enabled ? "messages.session.note.enabled" : "messages.session.note.disabled");
            reopen(player, session);
            return;
        }
        if (slot >= 9 && slot <= 17) {
            int value = slot - 9 + 1;
            applyValue(player, session, value);
            return;
        }
        if (slot == 22) {
            applyValue(player, session, 0);
            return;
        }
        if (slot == 26) {
            player.closeInventory();
        }
    }

    private void applyValue(Player player, Session session, int value) {
        Optional<Integer> selection = session.selection(player.getUniqueId());
        if (selection.isEmpty()) {
            messageService.send(player, "messages.session.select.none");
            return;
        }
        boolean noteMode = session.noteMode(player.getUniqueId());
        if (noteMode && value == 0) {
            messageService.send(player, "messages.session.input.note_zero");
            return;
        }
        Move move = new Move(selection.get(), value, noteMode);
        ConstraintResult result = sessionManager.handleMove(session, player, move);
        if (!result.success()) {
            String reason = result.violations().isEmpty() ? "INVALID" : result.violations().get(0).reason();
            messageService.send(player, "messages.session.input.invalid", reason);
            return;
        }
        session.setSelection(player.getUniqueId(), selection.get());
        mapRendererService.redrawBoard(session);
        hudService.update(player, session);
        if (noteMode) {
            messageService.send(player, "messages.session.input.note", formatCoordinate(selection.get(), session), value);
        } else if (value == 0) {
            messageService.send(player, "messages.session.input.clear", formatCoordinate(selection.get(), session));
        } else {
            messageService.send(player, "messages.session.input.place", formatCoordinate(selection.get(), session), value);
        }
        reopen(player, session);
    }

    private void reopen(Player player, Session session) {
        Bukkit.getScheduler().runTask(plugin, () -> inventoryUI.openNumberPad(player, session,
                session.noteMode(player.getUniqueId()), session.selection(player.getUniqueId())));
    }

    private String formatCoordinate(int index, Session session) {
        int row = index / session.boardState().size();
        int column = index % session.boardState().size();
        return String.format("%c%d", 'A' + column, row + 1);
    }
}
