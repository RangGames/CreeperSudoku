package wiki.creeper.creeperSudoku.persistence.storage;

import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import wiki.creeper.creeperSudoku.config.ConfigService;

public class DatabaseProvider implements AutoCloseable {

    private final ConfigService configService;
    private DataSource dataSource;

    public DatabaseProvider(ConfigService configService) {
        this.configService = configService;
        // TODO instantiate datasource based on configuration
    }

    public Connection getConnection() throws SQLException {
        if (dataSource == null) {
            throw new IllegalStateException("Database not initialised yet");
        }
        return dataSource.getConnection();
    }

    @Override
    public void close() {
        dataSource = null;
    }
}
