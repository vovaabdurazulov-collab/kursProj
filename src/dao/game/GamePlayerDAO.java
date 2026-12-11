
package dao.game;

import database.DatabaseConnection;
import model.game.GamePlayer;
import model.game.GameResource;

import java.sql.*;

public class GamePlayerDAO {

    // Создание игрового профиля
    public GamePlayer createPlayer(int userId)
            throws SQLException {

        String playerSQL =
                "INSERT INTO game_players (user_id) VALUES (?)";

        String resourceSQL =
                "INSERT INTO game_resources (player_id) VALUES (?)";

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int playerId;

                // Создаём профиль
                try (PreparedStatement ps =
                             con.prepareStatement(
                                     playerSQL,
                                     Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, userId);
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "Failed to create game player ID"
                            );
                        }

                        playerId = rs.getInt(1);
                    }
                }

                // Создаём начальные ресурсы
                try (PreparedStatement ps =
                             con.prepareStatement(resourceSQL)) {

                    ps.setInt(1, playerId);
                    ps.executeUpdate();
                }

                con.commit();

                return findById(con, playerId);

            } catch (SQLException e) {

                con.rollback();
                throw e;

            } finally {

                con.setAutoCommit(true);
            }
        }
    }

    // Получение игрового профиля по ID пользователя
    public GamePlayer findByUserId(int userId)
            throws SQLException {

        String sql =
                "SELECT id, user_id, level, experience, rating " +
                        "FROM game_players WHERE user_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    GamePlayer player = new GamePlayer(
                            rs.getInt("id"),
                            rs.getInt("user_id"),
                            rs.getInt("level"),
                            rs.getLong("experience"),
                            rs.getInt("rating")
                    );

                    player.setResources(
                            findResources(con, player.getId())
                    );

                    return player;
                }
            }
        }

        return null;
    }

    // Получение профиля по игровому ID
    public GamePlayer findById(int playerId)
            throws SQLException {

        try (Connection con = DatabaseConnection.getConnection()) {
            return findById(con, playerId);
        }
    }

    // Внутреннее получение профиля через существующее соединение
    private GamePlayer findById(Connection con, int playerId)
            throws SQLException {

        String sql =
                "SELECT id, user_id, level, experience, rating " +
                        "FROM game_players WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, playerId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    GamePlayer player = new GamePlayer(
                            rs.getInt("id"),
                            rs.getInt("user_id"),
                            rs.getInt("level"),
                            rs.getLong("experience"),
                            rs.getInt("rating")
                    );

                    player.setResources(
                            findResources(con, playerId)
                    );

                    return player;
                }
            }
        }

        return null;
    }

    // Получение ресурсов игрока
    public GameResource findResources(Connection con, int playerId)
            throws SQLException {

        String sql =
                "SELECT id, player_id, energy, data_points, metal " +
                        "FROM game_resources WHERE player_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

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

    // Проверка наличия игрового профиля
    public boolean exists(int userId)
            throws SQLException {

        String sql =
                "SELECT id FROM game_players WHERE user_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
