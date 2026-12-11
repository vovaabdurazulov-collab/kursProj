
package dao.game;

import database.DatabaseConnection;
import model.game.GameResource;
import java.math.BigDecimal;
import java.math.RoundingMode;

import java.sql.*;

public class GameResourceDAO {

    // Получение ресурсов игрока
    public GameResource findByPlayerId(int playerId)
            throws SQLException {

        String sql =
                "SELECT id, player_id, energy, data_points, metal " +
                        "FROM game_resources WHERE player_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, playerId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new GameResource(
                            rs.getInt("id"),
                            rs.getInt("player_id"),
                            rs.getLong("energy"),
                            rs.getLong("data_points"),
                            rs.getLong("metal")
                    );
                }
            }
        }

        return null;
    }

    // Начисление ресурсов
    public boolean addResources(
            int playerId,
            long energy,
            long dataPoints,
            long metal
    ) throws SQLException {

        if (!validAmounts(energy, dataPoints, metal)) {
            return false;
        }

        String sql =
                "UPDATE game_resources SET " +
                        "energy = energy + ?, " +
                        "data_points = data_points + ?, " +
                        "metal = metal + ? " +
                        "WHERE player_id = ? " +
                        "AND energy <= 9223372036854775807 - ? " +
                        "AND data_points <= 9223372036854775807 - ? " +
                        "AND metal <= 9223372036854775807 - ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, energy);
            ps.setLong(2, dataPoints);
            ps.setLong(3, metal);
            ps.setInt(4, playerId);

            ps.setLong(5, energy);
            ps.setLong(6, dataPoints);
            ps.setLong(7, metal);

            return ps.executeUpdate() == 1;
        }
    }

    // Списание ресурсов
    public boolean spendResources(
            int playerId,
            long energy,
            long dataPoints,
            long metal
    ) throws SQLException {

        if (!validAmounts(energy, dataPoints, metal)) {
            return false;
        }

        String sql =
                "UPDATE game_resources SET " +
                        "energy = energy - ?, " +
                        "data_points = data_points - ?, " +
                        "metal = metal - ? " +
                        "WHERE player_id = ? " +
                        "AND energy >= ? " +
                        "AND data_points >= ? " +
                        "AND metal >= ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, energy);
            ps.setLong(2, dataPoints);
            ps.setLong(3, metal);
            ps.setInt(4, playerId);

            ps.setLong(5, energy);
            ps.setLong(6, dataPoints);
            ps.setLong(7, metal);

            return ps.executeUpdate() == 1;
        }
    }

    // Проверка достаточности ресурсов
    public boolean hasEnoughResources(
            int playerId,
            long energy,
            long dataPoints,
            long metal
    ) throws SQLException {

        if (!validAmounts(energy, dataPoints, metal)) {
            return false;
        }

        String sql =
                "SELECT id FROM game_resources " +
                        "WHERE player_id = ? " +
                        "AND energy >= ? " +
                        "AND data_points >= ? " +
                        "AND metal >= ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, playerId);
            ps.setLong(2, energy);
            ps.setLong(3, dataPoints);
            ps.setLong(4, metal);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Проверка корректности количества ресурсов
    private boolean validAmounts(
            long energy,
            long dataPoints,
            long metal
    ) {

        return energy >= 0
                && dataPoints >= 0
                && metal >= 0;
    }


    // Сбор произведённых ресурсов и завершение улучшений
    public GameResource collectProduction(int playerId)
            throws SQLException {

        String lockSQL =
                "SELECT id, energy, data_points, metal, " +
                        "last_production_at, CURRENT_TIMESTAMP AS db_now " +
                        "FROM game_resources " +
                        "WHERE player_id = ? FOR UPDATE";

        String buildingsSQL =
                "SELECT id, building_type, level, " +
                        "is_upgrading, upgrade_finished_at " +
                        "FROM game_buildings WHERE player_id = ?";

        String finishSQL =
                "UPDATE game_buildings SET " +
                        "level = level + 1, " +
                        "is_upgrading = FALSE, " +
                        "upgrade_finished_at = NULL " +
                        "WHERE id = ? AND is_upgrading = TRUE " +
                        "AND upgrade_finished_at <= CURRENT_TIMESTAMP";

        String updateResourcesSQL =
                "UPDATE game_resources SET " +
                        "energy = ?, data_points = ?, metal = ?, " +
                        "last_production_at = ? " +
                        "WHERE player_id = ?";

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                long energy;
                long dataPoints;
                long metal;
                long elapsedSeconds;

                Timestamp lastProduction;
                Timestamp now;

                // Блокируем ресурсы игрока
                try (PreparedStatement ps =
                             con.prepareStatement(lockSQL)) {

                    ps.setInt(1, playerId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return null;
                        }

                        energy = rs.getLong("energy");
                        dataPoints = rs.getLong("data_points");
                        metal = rs.getLong("metal");

                        lastProduction =
                                rs.getTimestamp("last_production_at");

                        now = rs.getTimestamp("db_now");

                        elapsedSeconds =
                                Math.max(
                                        0,
                                        (now.getTime() -
                                                lastProduction.getTime()) / 1000
                                );
                    }
                }

                // Получаем здания и рассчитываем производство
                BigDecimal energyProduction = BigDecimal.ZERO;
                BigDecimal dataProduction = BigDecimal.ZERO;
                BigDecimal metalProduction = BigDecimal.ZERO;

                try (PreparedStatement ps =
                             con.prepareStatement(buildingsSQL)) {

                    ps.setInt(1, playerId);

                    try (ResultSet rs = ps.executeQuery()) {

                        while (rs.next()) {

                            int buildingId = rs.getInt("id");
                            String type = rs.getString("building_type");
                            int level = rs.getInt("level");

                            boolean upgrading =
                                    rs.getBoolean("is_upgrading");

                            Timestamp finishAt =
                                    rs.getTimestamp("upgrade_finished_at");

                            int effectiveLevel = level;

                            // Проверяем завершение улучшения
                            if (upgrading && finishAt != null
                                    && !finishAt.after(now)) {

                                try (PreparedStatement finish =
                                             con.prepareStatement(finishSQL)) {

                                    finish.setInt(1, buildingId);

                                    if (finish.executeUpdate() == 1) {
                                        effectiveLevel++;
                                    }
                                }
                            }

                            long rate = 0;

                            switch (type) {

                                case "ENERGY_STATION":
                                    rate = 100;
                                    break;

                                case "DATA_CENTER":
                                    rate = 50;
                                    break;

                                case "METAL_FACTORY":
                                    rate = 75;
                                    break;
                            }

                            BigDecimal production =
                                    BigDecimal.valueOf(rate)
                                            .multiply(BigDecimal.valueOf(
                                                    effectiveLevel))
                                            .multiply(BigDecimal.valueOf(
                                                    elapsedSeconds))
                                            .divide(
                                                    BigDecimal.valueOf(3600),
                                                    0,
                                                    RoundingMode.DOWN
                                            );

                            switch (type) {

                                case "ENERGY_STATION":
                                    energyProduction =
                                            energyProduction.add(production);
                                    break;

                                case "DATA_CENTER":
                                    dataProduction =
                                            dataProduction.add(production);
                                    break;

                                case "METAL_FACTORY":
                                    metalProduction =
                                            metalProduction.add(production);
                                    break;
                            }
                        }
                    }
                }

                // Начисляем ресурсы с проверкой переполнения
                long newEnergy = energyProduction
                        .add(BigDecimal.valueOf(energy))
                        .longValueExact();

                long newDataPoints = dataProduction
                        .add(BigDecimal.valueOf(dataPoints))
                        .longValueExact();

                long newMetal = metalProduction
                        .add(BigDecimal.valueOf(metal))
                        .longValueExact();

                // Сохраняем ресурсы и время последнего расчёта
                try (PreparedStatement ps =
                             con.prepareStatement(updateResourcesSQL)) {

                    ps.setLong(1, newEnergy);
                    ps.setLong(2, newDataPoints);
                    ps.setLong(3, newMetal);
                    ps.setTimestamp(4, now);
                    ps.setInt(5, playerId);

                    ps.executeUpdate();
                }

                con.commit();

                return findByPlayerId(playerId);

            } catch (Exception e) {

                con.rollback();

                if (e instanceof SQLException) {
                    throw (SQLException) e;
                }

                throw new SQLException(
                        "Failed to calculate player production", e
                );

            } finally {

                con.setAutoCommit(true);
            }
        }
    }

}
