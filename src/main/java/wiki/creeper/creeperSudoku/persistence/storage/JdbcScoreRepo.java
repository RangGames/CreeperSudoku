package wiki.creeper.creeperSudoku.persistence.storage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import wiki.creeper.creeperSudoku.game.session.SessionMode;
import wiki.creeper.creeperSudoku.persistence.model.ScoreRecord;
import wiki.creeper.creeperSudoku.persistence.repo.ScoreRepo;

public class JdbcScoreRepo implements ScoreRepo {

    private final DatabaseProvider provider;

    public JdbcScoreRepo(DatabaseProvider provider) {
        this.provider = provider;
    }

    @Override
    public void save(ScoreRecord record) {
        String sql = "INSERT INTO scores (id, player_uuid, puzzle_id, mode, time_ms, errors, hints_used, score, finished_at, season_key) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = provider.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, record.id().toString());
            statement.setString(2, record.playerId().toString());
            statement.setString(3, record.puzzleId().toString());
            statement.setString(4, record.mode().name());
            statement.setLong(5, record.timeMs());
            statement.setInt(6, record.errors());
            statement.setInt(7, record.hintsUsed());
            statement.setInt(8, record.score());
            statement.setLong(9, record.finishedAt().toEpochMilli());
            statement.setString(10, record.seasonKey());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to store score", ex);
        }
    }

    @Override
    public List<ScoreRecord> topScores(String scope, int limit) {
        String sql = "SELECT * FROM scores WHERE season_key = ? ORDER BY score DESC, time_ms ASC LIMIT ?";
        List<ScoreRecord> scores = new ArrayList<>();
        try (Connection connection = provider.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, scope);
            statement.setInt(2, limit);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    scores.add(mapRow(rs));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to fetch leaderboard", ex);
        }
        return scores;
    }

    @Override
    public List<ScoreRecord> scoresForPlayer(UUID playerId, int limit) {
        String sql = "SELECT * FROM scores WHERE player_uuid = ? ORDER BY finished_at DESC LIMIT ?";
        List<ScoreRecord> scores = new ArrayList<>();
        try (Connection connection = provider.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, playerId.toString());
            statement.setInt(2, limit);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    scores.add(mapRow(rs));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to fetch recent scores", ex);
        }
        return scores;
    }

    private ScoreRecord mapRow(ResultSet rs) throws SQLException {
        return new ScoreRecord(
                UUID.fromString(rs.getString("id")),
                UUID.fromString(rs.getString("player_uuid")),
                UUID.fromString(rs.getString("puzzle_id")),
                SessionMode.valueOf(rs.getString("mode")),
                rs.getLong("time_ms"),
                rs.getInt("errors"),
                rs.getInt("hints_used"),
                rs.getInt("score"),
                Instant.ofEpochMilli(rs.getLong("finished_at")),
                rs.getString("season_key")
        );
    }
}
