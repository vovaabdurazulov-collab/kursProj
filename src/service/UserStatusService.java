package service;

import dao.UserStatusDAO;
import model.User;

public class UserStatusService {

    private final UserStatusDAO dao = new UserStatusDAO();

    public void setOnline(User user) {
        dao.setOnline(user.getId());
    }

    public void updateActivity(User user) {
        dao.updateActivity(user.getId());
    }

    public void setOffline(User user) {
        dao.setOffline(user.getId());
    }

    public boolean isOnline(int userId) {
        return dao.isOnline(userId);
    }
}