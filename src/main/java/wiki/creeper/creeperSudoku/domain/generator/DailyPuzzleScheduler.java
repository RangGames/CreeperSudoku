package wiki.creeper.creeperSudoku.domain.generator;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.EnumMap;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;
import wiki.creeper.creeperSudoku.CreeperSudoku;
import wiki.creeper.creeperSudoku.domain.scoring.Difficulty;

public class DailyPuzzleScheduler implements AutoCloseable {

    private final CreeperSudoku plugin;
    private final DailyPuzzleService service;
    private final Map<Difficulty, String> cachedDates = new EnumMap<>(Difficulty.class);
    private BukkitTask task;

    public DailyPuzzleScheduler(CreeperSudoku plugin, DailyPuzzleService service) {
        this.plugin = plugin;
        this.service = service;
        schedule();
    }

    private void schedule() {
        long intervalTicks = Duration.ofMinutes(10).toSeconds() * 20; // refresh every 10 minutes
        task = Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, this::refresh, 20L, intervalTicks);
    }

    private void refresh() {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        for (Difficulty difficulty : Difficulty.values()) {
            String key = difficulty.name() + today;
            if (!key.equals(cachedDates.get(difficulty))) {
                service.ensureDailyPuzzle(difficulty);
                cachedDates.put(difficulty, key);
            }
        }
    }

    @Override
    public void close() {
        if (task != null) {
            task.cancel();
        }
    }
}
