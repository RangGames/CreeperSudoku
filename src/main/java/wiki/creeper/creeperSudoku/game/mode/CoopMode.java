package wiki.creeper.creeperSudoku.game.mode;

import org.bukkit.entity.Player;
import wiki.creeper.creeperSudoku.game.session.Session;
import wiki.creeper.creeperSudoku.game.session.SessionManager;

public class CoopMode implements GameModeHandler {

    @Override
    public void onJoin(SessionManager manager, Session session, Player player) {
        manager.join(session, player);
    }

    @Override
    public void onLeave(SessionManager manager, Session session, Player player) {
        manager.leave(player);
    }
}
