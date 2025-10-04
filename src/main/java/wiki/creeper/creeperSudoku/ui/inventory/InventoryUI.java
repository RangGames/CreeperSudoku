package wiki.creeper.creeperSudoku.ui.inventory;

import java.util.List;
import java.util.Optional;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import wiki.creeper.creeperSudoku.config.MessageService;
import wiki.creeper.creeperSudoku.game.session.Session;

public class InventoryUI {

    public static final String TITLE = "Sudoku Pad";

    private final MessageService messageService;

    public InventoryUI(MessageService messageService) {
        this.messageService = messageService;
    }

    public void openNumberPad(Player player, Session session, boolean noteMode, Optional<Integer> selection) {
        Inventory inventory = Bukkit.createInventory(player, 27, TITLE);
        fillFiller(inventory);
        for (int value = 1; value <= 9; value++) {
            int slot = 9 + (value - 1);
            inventory.setItem(slot, numberButton(value));
        }
        inventory.setItem(4, noteToggleButton(noteMode));
        inventory.setItem(22, clearButton());
        inventory.setItem(26, closeButton());
        inventory.setItem(13, selectionButton(session, selection));
        player.openInventory(inventory);
    }

    private void fillFiller(Inventory inventory) {
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = filler.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(" ");
            filler.setItemMeta(meta);
        }
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            inventory.setItem(slot, filler);
        }
    }

    private ItemStack numberButton(int value) {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(messageService.message("messages.gui.number", value));
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack noteToggleButton(boolean noteMode) {
        ItemStack item = new ItemStack(Material.FEATHER);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(messageService.message(noteMode ? "messages.gui.note.on" : "messages.gui.note.off"));
            meta.setLore(List.of(messageService.message("messages.gui.note.hint")));
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack clearButton() {
        ItemStack item = new ItemStack(Material.BARRIER);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(messageService.message("messages.gui.clear"));
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack closeButton() {
        ItemStack item = new ItemStack(Material.ARROW);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(messageService.message("messages.gui.close"));
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack selectionButton(Session session, Optional<Integer> selection) {
        ItemStack item = new ItemStack(Material.MAP);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            String title = selection.map(index -> messageService.message("messages.gui.selection", formatCoordinate(session, index)))
                    .orElseGet(() -> messageService.message("messages.session.select.none"));
            meta.setDisplayName(title);
            item.setItemMeta(meta);
        }
        return item;
    }

    private String formatCoordinate(Session session, int index) {
        int row = index / session.boardState().size();
        int column = index % session.boardState().size();
        return String.format("%c%d", 'A' + column, row + 1);
    }
}
