package service;

import dao.ChatDAO;
import model.ChatMessage;
import model.User;

import java.util.List;

public class ChatService {

    private final ChatDAO dao = new ChatDAO();

    public List<ChatMessage> getRecentMessages(User user) {

        checkUser(user);

        return dao.getRecentMessages(100);
    }

    public List<ChatMessage> getMessagesAfter(
            User user,
            int lastId
    ) {
        checkUser(user);

        return dao.getMessagesAfter(lastId);
    }

    public boolean sendMessage(User user, String message) {

        checkUser(user);

        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Сообщение не может быть пустым!"
            );
        }

        message = message.trim();

        if (message.length() > 2000) {
            throw new IllegalArgumentException(
                    "Сообщение не должно превышать 2000 символов!"
            );
        }

        return dao.addMessage(user.getId(), message);
    }

    private void checkUser(User user) {

        if (user == null || !user.isActive()) {
            throw new SecurityException(
                    "Нет доступа к чату!"
            );
        }
    }
    public boolean deleteMessage(User user, int messageId) {

        checkUser(user);
        checkAdmin(user);

        if (messageId <= 0) {
            throw new IllegalArgumentException(
                    "Некорректный ID сообщения!"
            );
        }

        return dao.deleteMessage(messageId);
    }

    private void checkAdmin(User user) {

        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new SecurityException(
                    "Только администратор может удалять сообщения!"
            );
        }
    }

}