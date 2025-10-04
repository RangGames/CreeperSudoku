package wiki.creeper.creeperSudoku.game.mode;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.Player;
import wiki.creeper.creeperSudoku.game.session.Session;
import wiki.creeper.creeperSudoku.game.session.SessionManager;

public class VersusMode implements GameModeHandler {

    private final Map<UUID, Session> activeSessions = new HashMap<>();

    @Override
    public void onJoin(SessionManager manager, Session session, Player player) {
        manager.join(session, player);
        activeSessions.put(player.getUniqueId(), session);
    }

    @Override
    public void onLeave(SessionManager manager, Session session, Player player) {
        manager.leave(player);
        activeSessions.remove(player.getUniqueId());
    }
}
