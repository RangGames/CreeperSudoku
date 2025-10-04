package wiki.creeper.creeperSudoku.persistence.storage;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class SchemaManager {

    private final DatabaseProvider provider;

    public SchemaManager(DatabaseProvider provider) {
        this.provider = provider;
    }

    public void migrate() throws SQLException {
        try (Connection connection = provider.getConnection(); Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS puzzles (" +
                    "id TEXT PRIMARY KEY," +
                    "variant TEXT NOT NULL," +
                    "size INTEGER NOT NULL," +
                    "givens TEXT NOT NULL," +
                    "constraints TEXT NOT NULL," +
                    "difficulty TEXT NOT NULL," +
                    "rating INTEGER NOT NULL," +
                    "created_at INTEGER NOT NULL" +
                    ")");

            statement.executeUpdate("CREATE TABLE IF NOT EXISTS scores (" +
                    "id TEXT PRIMARY KEY," +
                    "player_uuid TEXT NOT NULL," +
                    "puzzle_id TEXT NOT NULL," +
                    "mode TEXT NOT NULL," +
                    "time_ms INTEGER NOT NULL," +
                    "errors INTEGER NOT NULL," +
                    "hints_used INTEGER NOT NULL," +
                    "score INTEGER NOT NULL," +
                    "finished_at INTEGER NOT NULL," +
                    "season_key TEXT NOT NULL," +
                    "FOREIGN KEY(puzzle_id) REFERENCES puzzles(id)" +
                    ")");

            statement.executeUpdate("CREATE TABLE IF NOT EXISTS player_stats (" +
                    "player_uuid TEXT PRIMARY KEY," +
                    "clears INTEGER NOT NULL," +
                    "avg_time_ms INTEGER NOT NULL," +
                    "best_time_ms INTEGER NOT NULL," +
                    "last_active INTEGER NOT NULL," +
                    "mmr INTEGER NOT NULL" +
                    ")");

            statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_scores_puzzle ON scores(puzzle_id)");
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_scores_season ON scores(season_key)");
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_scores_player ON scores(player_uuid, finished_at DESC)");
        }
    }
}
