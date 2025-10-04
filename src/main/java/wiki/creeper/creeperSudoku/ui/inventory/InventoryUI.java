package wiki.creeper.creeperSudoku.ui.inventory;

import org.bukkit.entity.Player;
import wiki.creeper.creeperSudoku.domain.board.BoardState;

public class InventoryUI {

    private final NumberPadInventory padInventory = new NumberPadInventory();

    public void openNumberPad(Player player, BoardState boardState) {
        player.openInventory(padInventory.create(player, boardState));
    }
}
