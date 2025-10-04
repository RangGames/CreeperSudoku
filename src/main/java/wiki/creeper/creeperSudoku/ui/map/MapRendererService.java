package wiki.creeper.creeperSudoku.ui.map;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.MapMeta;
import org.bukkit.map.MapView;
import wiki.creeper.creeperSudoku.CreeperSudoku;
import wiki.creeper.creeperSudoku.config.MessageService;
import wiki.creeper.creeperSudoku.game.session.Session;

public class MapRendererService {

    private final CreeperSudoku plugin;
    private final MessageService messageService;
    private final Map<UUID, MapView> sessionViews = new ConcurrentHashMap<>();
    private final Map<Integer, SudokuMapRenderer> renderers = new ConcurrentHashMap<>();

    public MapRendererService(CreeperSudoku plugin, MessageService messageService) {
        this.plugin = plugin;
        this.messageService = messageService;
    }

    public MapView ensureBoardView(Session session) {
        return sessionViews.computeIfAbsent(session.id(), id -> {
            if (plugin.getServer().getWorlds().isEmpty()) {
                throw new IllegalStateException(messageService.message("messages.error.no_world"));
            }
            MapView mapView = Bukkit.createMap(plugin.getServer().getWorlds().get(0));
            mapView.getRenderers().forEach(mapView::removeRenderer);
            SudokuMapRenderer renderer = new SudokuMapRenderer(session);
            mapView.addRenderer(renderer);
            renderers.put(mapView.getId(), renderer);
            return mapView;
        });
    }

    public void giveBoardMap(Session session, Player player) {
        MapView mapView = ensureBoardView(session);
        ItemStack mapItem = new ItemStack(Material.FILLED_MAP);
        MapMeta meta = (MapMeta) mapItem.getItemMeta();
        if (meta != null) {
            meta.setMapView(mapView);
            meta.setDisplayName("Sudoku Board " + session.puzzleId());
            mapItem.setItemMeta(meta);
        }
        player.getInventory().addItem(mapItem);
    }

    public void redrawBoard(Session session) {
        MapView mapView = sessionViews.get(session.id());
        if (mapView == null) {
            return;
        }
        SudokuMapRenderer renderer = renderers.get(mapView.getId());
        if (renderer != null) {
            renderer.markDirty();
        }
    }

    public void release(Session session) {
        MapView view = sessionViews.remove(session.id());
        if (view != null) {
            view.getRenderers().clear();
            renderers.remove(view.getId());
        }
    }
}
