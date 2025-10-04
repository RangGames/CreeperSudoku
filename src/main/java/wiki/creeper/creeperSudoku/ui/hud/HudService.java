package wiki.creeper.creeperSudoku.ui.hud;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import wiki.creeper.creeperSudoku.CreeperSudoku;
import wiki.creeper.creeperSudoku.domain.engine.SudokuEngine;
import wiki.creeper.creeperSudoku.game.session.Session;

public class HudService implements AutoCloseable {

    private final CreeperSudoku plugin;
    private final SudokuEngine engine;
    private final Map<UUID, BossBar> bossBars = new ConcurrentHashMap<>();
    private BukkitTask ticker;

    public HudService(CreeperSudoku plugin, SudokuEngine engine) {
        this.plugin = plugin;
        this.engine = engine;
        startTicker();
    }

    private void startTicker() {
        ticker = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            bossBars.forEach((playerId, bossBar) -> {
                Player player = Bukkit.getPlayer(playerId);
                if (player == null) {
                    bossBar.removeAll();
                    bossBars.remove(playerId);
                    return;
                }
            });
        }, 20L, 20L);
    }

    public void update(Player player, Session session) {
        bossBars.computeIfAbsent(player.getUniqueId(), id -> createBar(player));
        BossBar bar = bossBars.get(player.getUniqueId());
        int filled = engine.filledCells(session.boardState()).size();
        int total = session.boardState().cellCount();
        double progress = total == 0 ? 0 : (double) filled / total;
        bar.setProgress(Math.min(1.0, progress));
        bar.setTitle(ChatColor.YELLOW + "Sudoku Progress: " + filled + "/" + total);
        if (!bar.getPlayers().contains(player)) {
            bar.addPlayer(player);
        }
    }

    private BossBar createBar(Player player) {
        BossBar bar = Bukkit.createBossBar("Sudoku", BarColor.BLUE, BarStyle.SOLID);
        bar.addPlayer(player);
        return bar;
    }

    public void clear(Player player) {
        BossBar bar = bossBars.remove(player.getUniqueId());
        if (bar != null) {
            bar.removeAll();
        }
    }

    @Override
    public void close() {
        if (ticker != null) {
            ticker.cancel();
        }
        bossBars.values().forEach(BossBar::removeAll);
        bossBars.clear();
    }
}
