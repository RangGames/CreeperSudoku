package wiki.creeper.creeperSudoku.ui.input;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Player;
import wiki.creeper.creeperSudoku.config.MessageService;

public class ChatUI {

    private final MessageService messageService;

    public ChatUI(MessageService messageService) {
        this.messageService = messageService;
    }

    public void sendNumberPad(Player player) {
        Component header = Component.text(messageService.message("messages.command.gui.open"), NamedTextColor.GREEN);
        player.sendMessage(header);
        Component rowButtons = Component.empty();
        for (char column = 'A'; column <= 'I'; column++) {
            rowButtons = rowButtons.append(buildButton(String.valueOf(column), "/sudoku chat " + column));
        }
        player.sendMessage(rowButtons);

        Component numberButtons = Component.empty();
        for (int value = 1; value <= 9; value++) {
            numberButtons = numberButtons.append(buildButton(String.valueOf(value), "/sudoku chat_value " + value));
        }
        player.sendMessage(numberButtons);
    }

    private Component buildButton(String label, String command) {
        return Component.text("[" + label + "]", NamedTextColor.AQUA)
                .decorate(TextDecoration.BOLD)
                .hoverEvent(HoverEvent.showText(Component.text("클릭하여 입력")))
                .clickEvent(ClickEvent.suggestCommand(command))
                .append(Component.space());
    }
}
