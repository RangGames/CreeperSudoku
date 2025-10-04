package wiki.creeper.creeperSudoku.config;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import wiki.creeper.creeperSudoku.CreeperSudoku;

public class MessageService {

    private final CreeperSudoku plugin;
    private final Map<String, String> cache = new ConcurrentHashMap<>();
    private Locale activeLocale;
    private Locale fallbackLocale;

    public MessageService(CreeperSudoku plugin, ConfigService configService) {
        this.plugin = plugin;
        ConfigService.LocaleSettings locale = configService.settings().locale();
        this.activeLocale = parseLocale(locale.defaultLocale());
        this.fallbackLocale = parseLocale(locale.fallbackLocale());
        loadBundles();
    }

    private void loadBundles() {
        cache.clear();
        loadLocale(fallbackLocale);
        loadLocale(activeLocale);
    }

    private void loadLocale(Locale locale) {
        String resourceName = "messages_" + locale.toString().toLowerCase(Locale.ROOT) + ".yml";
        try (InputStreamReader reader = new InputStreamReader(
                Objects.requireNonNull(plugin.getResource(resourceName), "missing bundle: " + resourceName),
                StandardCharsets.UTF_8)) {
            FileConfiguration configuration = YamlConfiguration.loadConfiguration(reader);
            for (String key : configuration.getKeys(true)) {
                if (!configuration.isString(key)) {
                    continue;
                }
                cache.putIfAbsent(key, configuration.getString(key));
            }
        } catch (Exception ex) {
            plugin.getLogger().log(Level.WARNING, "Failed to load messages for locale " + locale + ": " + ex.getMessage());
        }
    }

    public String message(String key, Object... args) {
        String template = cache.getOrDefault(key, key);
        if (args.length == 0) {
            return template;
        }
        return MessageFormat.format(template.replace("'", "''"), args);
    }

    public void send(org.bukkit.command.CommandSender sender, String key, Object... args) {
        String prefix = cache.getOrDefault("prefix", "");
        sender.sendMessage(prefix + message(key, args));
    }

    public void setLocale(Locale locale) {
        this.activeLocale = locale;
        loadBundles();
    }

    private Locale parseLocale(String raw) {
        if (raw == null || raw.isBlank()) {
            return Locale.KOREAN;
        }
        String[] parts = raw.split("[_-]");
        if (parts.length == 1) {
            return new Locale(parts[0]);
        }
        if (parts.length == 2) {
            return new Locale(parts[0], parts[1]);
        }
        return new Locale(parts[0], parts[1], parts[2]);
    }
}
