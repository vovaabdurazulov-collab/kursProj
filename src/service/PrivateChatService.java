package service;

import dao.PrivateChatDAO;
import dao.UserDAO;
import model.PrivateMessage;
import model.User;

import java.sql.SQLException;
import java.util.List;

public class PrivateChatService {

    private final PrivateChatDAO dao =
            new PrivateChatDAO();

    private final UserDAO userDAO =
            new UserDAO();

    public List<User> getContacts(User currentUser)
            throws SQLException {

        List<User> users = userDAO.getAllUsers();

        users.removeIf(u ->
                u.getId() == currentUser.getId()
                        || !u.isActive()
        );

        return users;
    }

    public int getConversationId(
            User currentUser,
            User contact
    ) throws SQLException {

        if (currentUser == null || contact == null
                || currentUser.getId() == contact.getId()) {
            throw new IllegalArgumentException(
                    "Некорректные участники диалога"
            );
        }

        return dao.getOrCreateConversation(
                currentUser.getId(),
                contact.getId()
        );
    }

    public boolean sendMessage(
            User sender,
            User receiver,
            String message
    ) throws SQLException {

        if (sender == null || receiver == null
                || sender.getId() == receiver.getId()) {
            return false;
        }

        if (message == null || message.trim().isEmpty()
                || message.length() > 2000) {
            return false;
        }

        int conversationId = getConversationId(
                sender,
                receiver
        );

        return dao.sendMessage(
                conversationId,
                sender.getId(),
                receiver.getId(),
                message.trim()
        );
    }

    public List<PrivateMessage> getConversation(
            User user,
            User contact
    ) throws SQLException {

        int conversationId = getConversationId(user, contact);

        return dao.getConversation(conversationId);
    }

    public void markAsRead(
            User user,
            User contact
    ) throws SQLException {

        int conversationId = getConversationId(user, contact);

        dao.markMessagesAsRead(
                conversationId,
                user.getId()
        );
    }

    public int getUnreadCount(
            User user,
            User contact
    ) throws SQLException {

        int conversationId = getConversationId(user, contact);

        return dao.getUnreadCount(
                user.getId(),
                conversationId
        );
    }

    // Удаление сообщения
    public boolean deleteMessage(
            User user,
            PrivateMessage message
    ) throws SQLException {

        if (user == null || message == null) {
            return false;
        }

        // Можно удалять только собственные сообщения
        if (message.getSenderId() != user.getId()) {
            return false;
        }

        return dao.deleteMessage(
                message.getId(),
                user.getId()
        );
    }




}