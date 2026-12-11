
package service;

import database.DatabaseConnection;

import java.sql.*;
import java.util.*;

public class ChatReactionService {

    // Добавление или удаление реакции
    public boolean toggleReaction(
            int messageId,
            int userId,
            String emoji
    ) {

        String checkSql =
                "SELECT id FROM chat_reactions " +
                        "WHERE message_id = ? " +
                        "AND user_id = ? AND emoji = ?";

        String insertSql =
                "INSERT INTO chat_reactions " +
                        "(message_id, user_id, emoji) " +
                        "VALUES (?, ?, ?)";

        String deleteSql =
                "DELETE FROM chat_reactions " +
                        "WHERE message_id = ? " +
                        "AND user_id = ? AND emoji = ?";

        try (Connection con = DatabaseConnection.getConnection()) {

            try (PreparedStatement check =
                         con.prepareStatement(checkSql)) {

                check.setInt(1, messageId);
                check.setInt(2, userId);
                check.setString(3, emoji);

                ResultSet rs = check.executeQuery();

                if (rs.next()) {

                    try (PreparedStatement delete =
                                 con.prepareStatement(deleteSql)) {

                        delete.setInt(1, messageId);
                        delete.setInt(2, userId);
                        delete.setString(3, emoji);

                        delete.executeUpdate();
                    }

                } else {

                    try (PreparedStatement insert =
                                 con.prepareStatement(insertSql)) {

                        insert.setInt(1, messageId);
                        insert.setInt(2, userId);
                        insert.setString(3, emoji);

                        insert.executeUpdate();
                    }
                }

                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Получение количества реакций
    public Map<String, Integer> getReactions(int messageId) {

        Map<String, Integer> reactions = new LinkedHashMap<>();

        String sql =
                "SELECT emoji, COUNT(*) AS total " +
                        "FROM chat_reactions " +
                        "WHERE message_id = ? " +
                        "GROUP BY emoji";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, messageId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                reactions.put(
                        rs.getString("emoji"),
                        rs.getInt("total")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return reactions;
    }
}
