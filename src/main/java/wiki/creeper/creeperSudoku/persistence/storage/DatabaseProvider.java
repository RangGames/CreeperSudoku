package wiki.creeper.creeperSudoku.persistence.storage;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import wiki.creeper.creeperSudoku.config.ConfigService;

public class DatabaseProvider implements AutoCloseable {

    private final ConfigService configService;
    private DataSource dataSource;

    public DatabaseProvider(ConfigService configService) {
        this.configService = configService;
        initialise();
    }

    private void initialise() {
        HikariConfig hikariConfig = new HikariConfig();
        ConfigService.DatabaseSettings database = configService.settings().database();
        if (database.type() == ConfigService.DatabaseType.SQLITE) {
            File dataFolder = configService.plugin().getDataFolder();
            if (!dataFolder.exists()) {
                dataFolder.mkdirs();
            }
            File dbFile = new File(dataFolder, "creeper-sudoku.db");
            hikariConfig.setJdbcUrl("jdbc:sqlite:" + dbFile.getAbsolutePath());
            hikariConfig.setDriverClassName("org.sqlite.JDBC");
            hikariConfig.setMaximumPoolSize(5);
        } else {
            ConfigService.MysqlSettings mysql = database.mysql();
            hikariConfig.setJdbcUrl("jdbc:mysql://" + mysql.host() + ":" + mysql.port() + "/" + mysql.database());
            hikariConfig.setUsername(mysql.user());
            hikariConfig.setPassword(mysql.password());
            hikariConfig.setMaximumPoolSize(10);
            hikariConfig.addDataSourceProperty("cachePrepStmts", "true");
            hikariConfig.addDataSourceProperty("prepStmtCacheSize", "250");
            hikariConfig.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        }
        hikariConfig.setPoolName("CreeperSudokuPool");
        this.dataSource = new HikariDataSource(hikariConfig);
    }

    public Connection getConnection() throws SQLException {
        if (dataSource == null) {
            throw new IllegalStateException("Database not initialised yet");
        }
        return dataSource.getConnection();
    }

    @Override
    public void close() {
        if (dataSource instanceof HikariDataSource hikari) {
            hikari.close();
        }
        dataSource = null;
    }
}
