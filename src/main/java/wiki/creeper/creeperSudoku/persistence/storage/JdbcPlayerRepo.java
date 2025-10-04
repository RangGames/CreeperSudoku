package wiki.creeper.creeperSudoku.persistence.storage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import wiki.creeper.creeperSudoku.persistence.model.PlayerStatsRecord;
import wiki.creeper.creeperSudoku.persistence.repo.PlayerRepo;

public class JdbcPlayerRepo implements PlayerRepo {

    private final DatabaseProvider provider;
    private final boolean sqlite;

    public JdbcPlayerRepo(DatabaseProvider provider, boolean sqlite) {
        this.provider = provider;
        this.sqlite = sqlite;
    }

    @Override
    public Optional<PlayerStatsRecord> find(UUID playerId) {
        String sql = "SELECT * FROM player_stats WHERE player_uuid = ?";
        try (Connection connection = provider.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, playerId.toString());
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to load player stats", ex);
        }
        return Optional.empty();
    }

    @Override
    public void upsert(PlayerStatsRecord record) {
        String sql;
        if (sqlite) {
            sql = "INSERT INTO player_stats (player_uuid, clears, avg_time_ms, best_time_ms, last_active, mmr) " +
                    "VALUES (?, ?, ?, ?, ?, ?) " +
                    "ON CONFLICT(player_uuid) DO UPDATE SET clears = excluded.clears, avg_time_ms = excluded.avg_time_ms, " +
                    "best_time_ms = excluded.best_time_ms, last_active = excluded.last_active, mmr = excluded.mmr";
        } else {
            sql = "INSERT INTO player_stats (player_uuid, clears, avg_time_ms, best_time_ms, last_active, mmr) VALUES (?, ?, ?, ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE clears=VALUES(clears), avg_time_ms=VALUES(avg_time_ms), best_time_ms=VALUES(best_time_ms), " +
                    "last_active=VALUES(last_active), mmr=VALUES(mmr)";
        }
        try (Connection connection = provider.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, record.playerId().toString());
            statement.setInt(2, record.clears());
            statement.setLong(3, record.avgTimeMs());
            statement.setLong(4, record.bestTimeMs());
            statement.setLong(5, record.lastActive().toEpochMilli());
            statement.setInt(6, record.mmr());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to upsert player stats", ex);
        }
    }

    private PlayerStatsRecord mapRow(ResultSet rs) throws SQLException {
        return new PlayerStatsRecord(
                UUID.fromString(rs.getString("player_uuid")),
                rs.getInt("clears"),
                rs.getLong("avg_time_ms"),
                rs.getLong("best_time_ms"),
                Instant.ofEpochMilli(rs.getLong("last_active")),
                rs.getInt("mmr"));
    }
}
