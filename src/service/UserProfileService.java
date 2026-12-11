
package service;

import dao.UserDAO;
import dao.ChatDAO;
import model.User;

import java.sql.SQLException;

public class UserProfileService {

    private final UserDAO userDAO = new UserDAO();
    private final ChatDAO chatDAO = new ChatDAO();
    private final UserStatusService statusService =
            new UserStatusService();

    public User getUser(int userId) throws SQLException {
        return userDAO.findById(userId);
    }

    public boolean isOnline(int userId) {
        return statusService.isOnline(userId);
    }

    public int getMessageCount(int userId) throws SQLException {
        return chatDAO.countUserMessages(userId);
    }
}
