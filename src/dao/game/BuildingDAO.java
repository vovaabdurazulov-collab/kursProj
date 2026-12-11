
package dao.game;

import database.DatabaseConnection;
import model.game.GameBuilding;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BuildingDAO {

    // Создание здания
    public GameBuilding createBuilding(
            int playerId,
            String buildingType,
            int positionX,
            int positionY
    ) throws SQLException {

        String sql =
                "INSERT INTO game_buildings " +
                        "(player_id, building_type, position_x, position_y) " +
                        "VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, playerId);
            ps.setString(2, buildingType);
            ps.setInt(3, positionX);
            ps.setInt(4, positionY);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    return findById(rs.getInt(1));
                }
            }
        }

        return null;
    }

    // Получение здания по ID
    public GameBuilding findById(int buildingId)
            throws SQLException {

        String sql =
                "SELECT * FROM game_buildings WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, buildingId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapBuilding(rs);
                }
            }
        }

        return null;
    }

    // Получение всех зданий игрока
    public List<GameBuilding> findByPlayerId(int playerId)
            throws SQLException {

        List<GameBuilding> buildings = new ArrayList<>();

        String sql =
                "SELECT * FROM game_buildings " +
                        "WHERE player_id = ? ORDER BY id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, playerId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    buildings.add(mapBuilding(rs));
                }
            }
        }

        return buildings;
    }

    // Проверка занятости координат
    public boolean positionOccupied(
            int playerId,
            int positionX,
            int positionY
    ) throws SQLException {

        String sql =
                "SELECT id FROM game_buildings " +
                        "WHERE player_id = ? " +
                        "AND position_x = ? AND position_y = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, playerId);
            ps.setInt(2, positionX);
            ps.setInt(3, positionY);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Начало улучшения здания
    public boolean startUpgrade(
            int buildingId,
            int playerId,
            Timestamp finishedAt
    ) throws SQLException {

        String sql =
                "UPDATE game_buildings SET " +
                        "is_upgrading = TRUE, " +
                        "upgrade_finished_at = ? " +
                        "WHERE id = ? AND player_id = ? " +
                        "AND is_upgrading = FALSE";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setTimestamp(1, finishedAt);
            ps.setInt(2, buildingId);
            ps.setInt(3, playerId);

            return ps.executeUpdate() == 1;
        }
    }

    // Завершение улучшения
    public boolean finishUpgrade(
            int buildingId,
            int playerId
    ) throws SQLException {

        String sql =
                "UPDATE game_buildings SET " +
                        "level = level + 1, " +
                        "is_upgrading = FALSE, " +
                        "upgrade_finished_at = NULL " +
                        "WHERE id = ? AND player_id = ? " +
                        "AND is_upgrading = TRUE " +
                        "AND upgrade_finished_at <= CURRENT_TIMESTAMP";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, buildingId);
            ps.setInt(2, playerId);

            return ps.executeUpdate() == 1;
        }
    }

    // Преобразование ResultSet в GameBuilding
    private GameBuilding mapBuilding(ResultSet rs)
            throws SQLException {

        return new GameBuilding(
                rs.getInt("id"),
                rs.getInt("player_id"),
                rs.getString("building_type"),
                rs.getInt("level"),
                rs.getInt("position_x"),
                rs.getInt("position_y"),
                rs.getBoolean("is_upgrading"),
                rs.getTimestamp("upgrade_finished_at")
        );
    }

    public GameBuilding createBuildingWithCost(
            int playerId,
            String buildingType,
            int positionX,
            int positionY,
            long energy,
            long dataPoints,
            long metal
    ) throws SQLException {

        String resourceSQL =
                "UPDATE game_resources SET " +
                        "energy = energy - ?, " +
                        "data_points = data_points - ?, " +
                        "metal = metal - ? " +
                        "WHERE player_id = ? " +
                        "AND energy >= ? " +
                        "AND data_points >= ? " +
                        "AND metal >= ?";

        String buildingSQL =
                "INSERT INTO game_buildings " +
                        "(player_id, building_type, position_x, position_y) " +
                        "VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                // Списание ресурсов
                try (PreparedStatement ps =
                             con.prepareStatement(resourceSQL)) {

                    ps.setLong(1, energy);
                    ps.setLong(2, dataPoints);
                    ps.setLong(3, metal);
                    ps.setInt(4, playerId);

                    ps.setLong(5, energy);
                    ps.setLong(6, dataPoints);
                    ps.setLong(7, metal);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return null;
                    }
                }

                int buildingId;

                // Создание здания
                try (PreparedStatement ps =
                             con.prepareStatement(
                                     buildingSQL,
                                     Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, playerId);
                    ps.setString(2, buildingType);
                    ps.setInt(3, positionX);
                    ps.setInt(4, positionY);

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "Building ID was not generated"
                            );
                        }

                        buildingId = rs.getInt(1);
                    }
                }

                con.commit();

                return findById(buildingId);

            } catch (SQLException e) {

                con.rollback();
                throw e;

            } finally {

                con.setAutoCommit(true);
            }
        }
    }


    public boolean startUpgradeWithCost(
            int buildingId,
            int playerId,
            int expectedLevel,
            Timestamp finishedAt,
            long energy,
            long dataPoints,
            long metal
    ) throws SQLException {

        String resourceSQL =
                "UPDATE game_resources SET " +
                        "energy = energy - ?, " +
                        "data_points = data_points - ?, " +
                        "metal = metal - ? " +
                        "WHERE player_id = ? " +
                        "AND energy >= ? " +
                        "AND data_points >= ? " +
                        "AND metal >= ?";

        String buildingSQL =
                "UPDATE game_buildings SET " +
                        "is_upgrading = TRUE, " +
                        "upgrade_finished_at = ? " +
                        "WHERE id = ? " +
                        "AND player_id = ? " +
                        "AND level = ? " +
                        "AND is_upgrading = FALSE";

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                // Списание ресурсов
                try (PreparedStatement ps =
                             con.prepareStatement(resourceSQL)) {

                    ps.setLong(1, energy);
                    ps.setLong(2, dataPoints);
                    ps.setLong(3, metal);
                    ps.setInt(4, playerId);

                    ps.setLong(5, energy);
                    ps.setLong(6, dataPoints);
                    ps.setLong(7, metal);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                // Запуск улучшения
                try (PreparedStatement ps =
                             con.prepareStatement(buildingSQL)) {

                    ps.setTimestamp(1, finishedAt);
                    ps.setInt(2, buildingId);
                    ps.setInt(3, playerId);
                    ps.setInt(4, expectedLevel);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                con.commit();
                return true;

            } catch (SQLException e) {

                con.rollback();
                throw e;

            } finally {

                con.setAutoCommit(true);
            }
        }
    }

}
