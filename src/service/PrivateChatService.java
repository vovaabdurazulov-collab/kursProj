
package service;

import dao.PrivateChatDAO;
import dao.UserDAO;
import model.PrivateMessage;
import model.User;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class PrivateChatService {

    private static final int MESSAGE_PAGE_SIZE = 30;

    private final PrivateChatDAO dao = new PrivateChatDAO();
    private final UserDAO userDAO = new UserDAO();


    // Получение контактов
    public List<User> getContacts(User currentUser)
            throws SQLException {

        List<User> users = userDAO.getAllUsers();

        users.removeIf(u ->
                u.getId() == currentUser.getId()
                        || !u.isActive()
        );

        return users;
    }


    // Получение ID диалога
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


    // Отправка сообщения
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
                || message.trim().length() > 2000) {
            return false;
        }

        int conversationId =
                getConversationId(sender, receiver);

        return dao.sendMessage(
                conversationId,
                sender.getId(),
                receiver.getId(),
                message.trim()
        );
    }


    // Первоначальная загрузка последних 30 сообщений
    public List<PrivateMessage> getLatestMessages(
            int conversationId
    ) throws SQLException {

        return dao.getLatestMessages(
                conversationId,
                MESSAGE_PAGE_SIZE
        );
    }


    // Загрузка предыдущих 30 сообщений
    public List<PrivateMessage> getOlderMessages(
            int conversationId,
            int oldestMessageId
    ) throws SQLException {

        return dao.getOlderMessages(
                conversationId,
                oldestMessageId,
                MESSAGE_PAGE_SIZE
        );
    }
    // Загрузка новых сообщений после последнего загруженного ID
    public List<PrivateMessage> getNewMessages(
            int conversationId,
            int lastMessageId
    ) throws SQLException {

        return dao.getNewMessages(
                conversationId,
                lastMessageId
        );
    }

    // Отметить входящие сообщения как прочитанные
    public void markAsRead(
            int conversationId,
            int userId
    ) throws SQLException {

        dao.markMessagesAsRead(
                conversationId,
                userId
        );
    }


    // Количество непрочитанных сообщений
    public int getUnreadCount(
            int userId,
            int conversationId
    ) throws SQLException {

        return dao.getUnreadCount(
                userId,
                conversationId
        );
    }


    // Удаление собственного сообщения
    public boolean deleteMessage(
            User user,
            PrivateMessage message
    ) throws SQLException {

        if (user == null || message == null) {
            return false;
        }

        if (message.getSenderId() != user.getId()) {
            return false;
        }

        return dao.deleteMessage(
                message.getId(),
                user.getId()
        );
    }


    // Счётчики непрочитанных сообщений всех диалогов
    public Map<Integer, Integer> getUnreadCounts(User user)
            throws SQLException {

        if (user == null) {
            throw new IllegalArgumentException(
                    "Пользователь не указан"
            );
        }

        return dao.getUnreadCounts(user.getId());
    }
}
