
package dao;

import database.DatabaseConnection;
import model.PrivateMessage;
import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PrivateChatDAO {

    private static final int MESSAGE_PAGE_SIZE = 30;

    // Получить последние сообщения переписки
    public List<PrivateMessage> getLatestMessages(int conversationId, int limit) {
        List<PrivateMessage> messages = new ArrayList<>();

        String sql = """
            SELECT pm.id,
                   pm.conversation_id,
                   pm.sender_id,
                   pm.recipient_id,
                   u.username AS sender_name,
                   pm.message,
                   pm.created_at,
                   pm.is_read
            FROM private_messages pm
            JOIN users u ON pm.sender_id = u.id
            WHERE pm.conversation_id = ?
            ORDER BY pm.id DESC
            LIMIT ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, conversationId);
            ps.setInt(2, limit);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    messages.add(mapMessage(rs));
                }
            }

            // Возвращаем сообщения в хронологическом порядке
            Collections.reverse(messages);

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return messages;
    }

    // Получить предыдущую страницу сообщений
    public List<PrivateMessage> getOlderMessages(
            int conversationId,
            int oldestMessageId,
            int limit) {

        List<PrivateMessage> messages = new ArrayList<>();

        String sql = """
            SELECT pm.id,
                   pm.conversation_id,
                   pm.sender_id,
                   pm.recipient_id,
                   u.username AS sender_name,
                   pm.message,
                   pm.created_at,
                   pm.is_read
            FROM private_messages pm
            JOIN users u ON pm.sender_id = u.id
            WHERE pm.conversation_id = ?
              AND pm.id < ?
            ORDER BY pm.id DESC
            LIMIT ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, conversationId);
            ps.setInt(2, oldestMessageId);
            ps.setInt(3, limit);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    messages.add(mapMessage(rs));
                }
            }

            Collections.reverse(messages);

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return messages;
    }

    // Получить новые сообщения после указанного ID
    public List<PrivateMessage> getNewMessages(
            int conversationId,
            int lastMessageId) {

        List<PrivateMessage> messages = new ArrayList<>();

        String sql = """
            SELECT pm.id,
                   pm.conversation_id,
                   pm.sender_id,
                   pm.recipient_id,
                   u.username AS sender_name,
                   pm.message,
                   pm.created_at,
                   pm.is_read
            FROM private_messages pm
            JOIN users u ON pm.sender_id = u.id
            WHERE pm.conversation_id = ?
              AND pm.id > ?
            ORDER BY pm.id ASC
            LIMIT ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, conversationId);
            ps.setInt(2, lastMessageId);
            ps.setInt(3, MESSAGE_PAGE_SIZE);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    messages.add(mapMessage(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return messages;
    }

    // Создать или получить ID переписки
    public int getOrCreateConversation(int user1Id, int user2Id) {

        String sql = """
        INSERT INTO private_conversations (user1_id, user2_id)
        VALUES (?, ?)
        ON DUPLICATE KEY UPDATE id = LAST_INSERT_ID(id)
        """;

        try (Connection conn = DatabaseConnection.getConnection()) {

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, Math.min(user1Id, user2Id));
                ps.setInt(2, Math.max(user1Id, user2Id));

                ps.executeUpdate();
            }

            try (PreparedStatement ps =
                         conn.prepareStatement("SELECT LAST_INSERT_ID()");
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    // Отправить сообщение
    public boolean sendMessage(
            int conversationId,
            int senderId,
            int recipientId,
            String message) {

        String sql = """
            INSERT INTO private_messages
                (conversation_id, sender_id, recipient_id, message, created_at, is_read)
            VALUES (?, ?, ?, ?, NOW(), FALSE)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, conversationId);
            ps.setInt(2, senderId);
            ps.setInt(3, recipientId);
            ps.setString(4, message);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Отметить сообщения как прочитанные
    public void markMessagesAsRead(int conversationId, int userId) {
        String sql = """
            UPDATE private_messages
            SET is_read = TRUE
            WHERE conversation_id = ?
              AND recipient_id = ?
              AND is_read = FALSE
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, conversationId);
            ps.setInt(2, userId);
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Получить количество непрочитанных сообщений
    public int getUnreadCount(int userId, int conversationId) {
        String sql = """
            SELECT COUNT(*)
            FROM private_messages
            WHERE conversation_id = ?
              AND recipient_id = ?
              AND is_read = FALSE
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, conversationId);
            ps.setInt(2, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    // Удалить сообщение
    public boolean deleteMessage(int messageId, int userId) {
        String sql = """
            DELETE FROM private_messages
            WHERE id = ?
              AND sender_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, messageId);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Получить непрочитанные сообщения по всем перепискам
    public java.util.Map<Integer, Integer> getUnreadCounts(int userId) {
        java.util.Map<Integer, Integer> counts = new java.util.HashMap<>();

        String sql = """
            SELECT sender_id, COUNT(*) AS unread_count
            FROM private_messages
            WHERE recipient_id = ?
              AND is_read = FALSE
            GROUP BY sender_id
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    counts.put(
                            rs.getInt("sender_id"),
                            rs.getInt("unread_count")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return counts;
    }

    // Преобразовать ResultSet в PrivateMessage
    private PrivateMessage mapMessage(ResultSet rs) throws SQLException {

        Timestamp timestamp = rs.getTimestamp("created_at");

        return new PrivateMessage(
                rs.getInt("id"),
                rs.getInt("conversation_id"),
                rs.getInt("sender_id"),
                rs.getInt("recipient_id"),
                rs.getString("sender_name"),
                rs.getString("message"),
                timestamp == null ? null : Timestamp.valueOf(timestamp.toLocalDateTime()),
                rs.getBoolean("is_read")
        );
    }
}
