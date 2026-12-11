package dao.game;

import database.DatabaseConnection;
import model.game.GameResearch;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ResearchDAO {

    // Получить исследования игрока
    public List<GameResearch> findByPlayerId(int playerId) throws SQLException {
        List<GameResearch> researches = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection()) {

            // Создаём записи прогресса для новых технологий
            String insertSql =
                    "INSERT IGNORE INTO game_player_research (player_id, research_id) " +
                            "SELECT ?, id FROM game_research";

            try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                ps.setInt(1, playerId);
                ps.executeUpdate();
            }

            // Автоматически завершаем исследования, время которых истекло
            String finishSql =
                    "UPDATE game_player_research " +
                            "SET level = level + 1, " +
                            "is_researching = FALSE, " +
                            "research_finished_at = NULL " +
                            "WHERE player_id = ? " +
                            "AND is_researching = TRUE " +
                            "AND research_finished_at <= CURRENT_TIMESTAMP";

            try (PreparedStatement ps = con.prepareStatement(finishSql)) {
                ps.setInt(1, playerId);
                ps.executeUpdate();
            }

            String sql =
                    "SELECT " +
                            "pr.id AS player_research_id, " +
                            "pr.player_id, " +
                            "pr.research_id, " +
                            "pr.level, " +
                            "pr.is_researching, " +
                            "pr.research_finished_at, " +
                            "r.research_type, " +
                            "r.name, " +
                            "r.description, " +
                            "r.max_level, " +
                            "r.energy_cost, " +
                            "r.data_points_cost, " +
                            "r.metal_cost, " +
                            "r.research_time_seconds " +
                            "FROM game_player_research pr " +
                            "JOIN game_research r ON r.id = pr.research_id " +
                            "WHERE pr.player_id = ? " +
                            "ORDER BY r.id";

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, playerId);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        GameResearch research = new GameResearch();

                        research.setId(rs.getInt("player_research_id"));
                        research.setPlayerId(rs.getInt("player_id"));
                        research.setResearchId(rs.getInt("research_id"));

                        research.setLevel(rs.getInt("level"));
                        research.setResearching(
                                rs.getBoolean("is_researching")
                        );
                        research.setResearchFinishedAt(
                                rs.getTimestamp("research_finished_at")
                        );

                        research.setResearchType(rs.getString("research_type"));
                        research.setName(rs.getString("name"));
                        research.setDescription(rs.getString("description"));

                        research.setMaxLevel(rs.getInt("max_level"));
                        research.setEnergyCost(rs.getLong("energy_cost"));
                        research.setDataPointsCost(
                                rs.getLong("data_points_cost")
                        );
                        research.setMetalCost(rs.getLong("metal_cost"));

                        research.setResearchTimeSeconds(
                                rs.getInt("research_time_seconds")
                        );

                        researches.add(research);
                    }
                }
            }
        }

        return researches;
    }

    // Запустить исследование
    public boolean startResearch(int playerId, int researchId)
            throws SQLException {

        if (playerId <= 0 || researchId <= 0) {
            return false;
        }

        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                // Блокируем ресурсы игрока
                String lockResources =
                        "SELECT id FROM game_resources " +
                                "WHERE player_id = ? FOR UPDATE";

                try (PreparedStatement ps = con.prepareStatement(lockResources)) {
                    ps.setInt(1, playerId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }
                    }
                }

                // Получаем и блокируем прогресс исследования
                String selectSql =
                        "SELECT pr.level, pr.is_researching, " +
                                "r.max_level, r.energy_cost, " +
                                "r.data_points_cost, r.metal_cost, " +
                                "r.research_time_seconds " +
                                "FROM game_player_research pr " +
                                "JOIN game_research r ON r.id = pr.research_id " +
                                "WHERE pr.player_id = ? AND pr.research_id = ? " +
                                "FOR UPDATE";

                int level;
                int maxLevel;
                long energyCost;
                long dataCost;
                long metalCost;
                int duration;

                try (PreparedStatement ps = con.prepareStatement(selectSql)) {
                    ps.setInt(1, playerId);
                    ps.setInt(2, researchId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        level = rs.getInt("level");
                        maxLevel = rs.getInt("max_level");

                        if (rs.getBoolean("is_researching")
                                || level >= maxLevel) {
                            con.rollback();
                            return false;
                        }

                        long multiplier = (long) level + 1;

                        energyCost = Math.multiplyExact(
                                rs.getLong("energy_cost"), multiplier
                        );

                        dataCost = Math.multiplyExact(
                                rs.getLong("data_points_cost"), multiplier
                        );

                        metalCost = Math.multiplyExact(
                                rs.getLong("metal_cost"), multiplier
                        );

                        duration = Math.multiplyExact(
                                rs.getInt("research_time_seconds"),
                                (int) multiplier
                        );
                    }
                }

                // Списываем ресурсы только при достаточном балансе
                String spendSql =
                        "UPDATE game_resources SET " +
                                "energy = energy - ?, " +
                                "data_points = data_points - ?, " +
                                "metal = metal - ? " +
                                "WHERE player_id = ? " +
                                "AND energy >= ? " +
                                "AND data_points >= ? " +
                                "AND metal >= ?";

                try (PreparedStatement ps = con.prepareStatement(spendSql)) {
                    ps.setLong(1, energyCost);
                    ps.setLong(2, dataCost);
                    ps.setLong(3, metalCost);
                    ps.setInt(4, playerId);
                    ps.setLong(5, energyCost);
                    ps.setLong(6, dataCost);
                    ps.setLong(7, metalCost);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                // Запускаем таймер исследования по времени MySQL
                String updateSql =
                        "UPDATE game_player_research SET " +
                                "is_researching = TRUE, " +
                                "research_finished_at = " +
                                "DATE_ADD(CURRENT_TIMESTAMP, INTERVAL ? SECOND) " +
                                "WHERE player_id = ? AND research_id = ? " +
                                "AND is_researching = FALSE";

                try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                    ps.setInt(1, duration);
                    ps.setInt(2, playerId);
                    ps.setInt(3, researchId);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                con.commit();
                return true;

            } catch (Exception e) {
                con.rollback();

                if (e instanceof SQLException) {
                    throw (SQLException) e;
                }

                throw new SQLException("Ошибка запуска исследования", e);

            } finally {
                con.setAutoCommit(true);
            }
        }
    }
}