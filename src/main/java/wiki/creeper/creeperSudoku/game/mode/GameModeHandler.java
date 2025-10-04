package wiki.creeper.creeperSudoku.game.mode;

import org.bukkit.entity.Player;
import wiki.creeper.creeperSudoku.game.session.Session;
import wiki.creeper.creeperSudoku.game.session.SessionManager;

public interface GameModeHandler {

    void onJoin(SessionManager manager, Session session, Player player);

    void onLeave(SessionManager manager, Session session, Player player);
}
