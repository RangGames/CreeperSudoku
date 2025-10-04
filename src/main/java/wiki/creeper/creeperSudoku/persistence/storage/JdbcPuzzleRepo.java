package wiki.creeper.creeperSudoku.persistence.storage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import wiki.creeper.creeperSudoku.config.ConfigService;
import wiki.creeper.creeperSudoku.domain.scoring.Difficulty;
import wiki.creeper.creeperSudoku.persistence.model.PuzzleRecord;
import wiki.creeper.creeperSudoku.persistence.repo.PuzzleRepo;

public class JdbcPuzzleRepo implements PuzzleRepo {

    private final DatabaseProvider provider;
    private final boolean sqlite;

    public JdbcPuzzleRepo(DatabaseProvider provider, ConfigService configService) {
        this.provider = provider;
        this.sqlite = configService.settings().database().type() == ConfigService.DatabaseType.SQLITE;
    }

    @Override
    public Optional<PuzzleRecord> findById(UUID id) {
        try (Connection connection = provider.getConnection(); PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT * FROM puzzles WHERE id = ?")) {
            preparedStatement.setString(1, id.toString());
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to fetch puzzle", ex);
        }
        return Optional.empty();
    }

    @Override
    public Optional<PuzzleRecord> findRandom(Difficulty difficulty, String variant) {
        String randomFunction = sqlite ? "RANDOM()" : "RAND()";
        String sql = "SELECT * FROM puzzles WHERE difficulty = ? AND variant = ? ORDER BY " + randomFunction + " LIMIT 1";
        try (Connection connection = provider.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, difficulty.name());
            statement.setString(2, variant);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to fetch random puzzle", ex);
        }
        return Optional.empty();
    }

    @Override
    public void save(PuzzleRecord record) {
        String sql = "INSERT OR REPLACE INTO puzzles (id, variant, size, givens, constraints, difficulty, rating, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        if (!sqlite) {
            sql = sql.replace("INSERT OR REPLACE", "REPLACE");
        }
        try (Connection connection = provider.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, record.id().toString());
            statement.setString(2, record.variant());
            statement.setInt(3, record.size());
            statement.setString(4, record.givens());
            statement.setString(5, record.constraints());
            statement.setString(6, record.difficulty().name());
            statement.setInt(7, record.rating());
            statement.setLong(8, record.createdAt().toEpochMilli());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to persist puzzle", ex);
        }
    }

    @Override
    public List<PuzzleRecord> listRecent(int limit) {
        String sql = "SELECT * FROM puzzles ORDER BY created_at DESC LIMIT ?";
        List<PuzzleRecord> list = new ArrayList<>();
        try (Connection connection = provider.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    list.add(mapRow(resultSet));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to list recent puzzles", ex);
        }
        return list;
    }

    private PuzzleRecord mapRow(ResultSet rs) throws SQLException {
        return new PuzzleRecord(
                UUID.fromString(rs.getString("id")),
                rs.getString("variant"),
                rs.getInt("size"),
                rs.getString("givens"),
                rs.getString("constraints"),
                Difficulty.valueOf(rs.getString("difficulty")),
                rs.getInt("rating"),
                Instant.ofEpochMilli(rs.getLong("created_at"))
        );
    }
}
