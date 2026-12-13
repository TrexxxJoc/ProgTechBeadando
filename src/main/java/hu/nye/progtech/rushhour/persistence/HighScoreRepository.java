package hu.nye.progtech.rushhour.persistence;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * JDBC alapu High Score tarolas beagyazott H2 adatbazisban.
 */
public class HighScoreRepository {
    private static final Logger LOGGER = LoggerFactory.getLogger(HighScoreRepository.class);
    private final String jdbcUrl;

    public HighScoreRepository() {
        this("jdbc:h2:./rushhour_scores;AUTO_SERVER=TRUE");
    }

    public HighScoreRepository(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
        initDatabase();
    }

    private void initDatabase() {
        String sql = "CREATE TABLE IF NOT EXISTS high_scores ("
                + "player_name VARCHAR(100) PRIMARY KEY, "
                + "wins INT NOT NULL DEFAULT 0)";
        try (Connection conn = DriverManager.getConnection(jdbcUrl, "sa", "");
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            LOGGER.error("Hiba az adatbazis inicializalasakor", e);
        }
    }

    public void recordWin(String playerName) {
        if (playerName == null || playerName.isBlank()) {
            return;
        }
        String selectSql = "SELECT wins FROM high_scores WHERE player_name = ?";
        String insertSql = "INSERT INTO high_scores (player_name, wins) VALUES (?, 1)";
        String updateSql = "UPDATE high_scores SET wins = wins + 1 WHERE player_name = ?";

        try (Connection conn = DriverManager.getConnection(jdbcUrl, "sa", "");
             PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
            selectStmt.setString(1, playerName.trim());
            try (ResultSet rs = selectStmt.executeQuery()) {
                if (rs.next()) {
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                        updateStmt.setString(1, playerName.trim());
                        updateStmt.executeUpdate();
                    }
                } else {
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                        insertStmt.setString(1, playerName.trim());
                        insertStmt.executeUpdate();
                    }
                }
            }
        } catch (SQLException e) {
            LOGGER.error("Nem sikerult a gyozelem mentese az adatbazisba: {}", playerName, e);
        }
    }

    public Map<String, Integer> getTopScores() {
        Map<String, Integer> scores = new LinkedHashMap<>();
        String sql = "SELECT player_name, wins FROM high_scores ORDER BY wins DESC, player_name ASC";
        try (Connection conn = DriverManager.getConnection(jdbcUrl, "sa", "");
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                scores.put(rs.getString("player_name"), rs.getInt("wins"));
            }
        } catch (SQLException e) {
            LOGGER.error("Nem sikerult a high score lekerdezese", e);
        }
        return scores;
    }
}
