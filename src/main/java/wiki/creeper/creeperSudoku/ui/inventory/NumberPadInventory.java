package wiki.creeper.creeperSudoku.ui.inventory;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import wiki.creeper.creeperSudoku.domain.board.BoardState;
import wiki.creeper.creeperSudoku.ui.input.InputParser;

public class NumberPadInventory {

    public Inventory create(Player player, BoardState boardState) {
        Inventory inventory = Bukkit.createInventory(player, 27, "Sudoku Pad");
        for (int value = 1; value <= 9; value++) {
            ItemStack item = new ItemStack(Material.PAPER);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.setDisplayName("Place " + value);
                item.setItemMeta(meta);
            }
            inventory.setItem((value - 1) + 9, item);
        }
        return inventory;
    }
}
