package wiki.creeper.creeperSudoku.util;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Simple service registry for plugin-scoped singletons.
 */
public class ServiceRegistry implements AutoCloseable {

    private final Map<Class<?>, Object> services = new HashMap<>();

    public <T> void register(Class<T> type, T instance) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(instance, "instance");
        services.put(type, instance);
    }

    @SuppressWarnings("unchecked")
    public <T> T resolve(Class<T> type) {
        Objects.requireNonNull(type, "type");
        Object service = services.get(type);
        if (service == null) {
            throw new IllegalStateException("Missing service for type: " + type.getName());
        }
        return (T) service;
    }

    @Override
    public void close() {
        services.values().stream()
                .filter(AutoCloseable.class::isInstance)
                .map(AutoCloseable.class::cast)
                .forEach(closeable -> {
                    try {
                        closeable.close();
                    } catch (Exception ignored) {
                        // suppress during shutdown
                    }
                });
        services.clear();
    }
}
