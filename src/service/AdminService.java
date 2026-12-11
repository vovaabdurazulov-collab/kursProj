package service;

import dao.UserDAO;
import model.User;

import java.sql.SQLException;

public class AdminService {

    private final UserDAO userDAO = new UserDAO();
    private final AuthService authService = new AuthService();

    private void checkAdmin(User actor) {

        if (actor == null ||
                !"ADMIN".equals(actor.getRole()) ||
                !actor.isActive()) {

            throw new SecurityException(
                    "Недостаточно прав доступа!"
            );
        }
    }

    public java.util.List<User> getAllUsers(User actor)
            throws SQLException {

        checkAdmin(actor);

        return userDAO.getAllUsers();
    }

    public boolean createUser(User actor,
                              String username,
                              String login,
                              String password)
            throws SQLException {

        checkAdmin(actor);

        return authService.register(
                username, login, password
        );
    }

    public boolean changeRole(User actor,
                              int targetId,
                              String role)
            throws SQLException {

        checkAdmin(actor);

        if (!role.equals("ADMIN") &&
                !role.equals("EDITOR") &&
                !role.equals("USER")) {
            throw new IllegalArgumentException(
                    "Недопустимая роль!"
            );
        }

        if (actor.getId() == targetId) {
            throw new IllegalArgumentException(
                    "Нельзя изменять собственную роль!"
            );
        }

        if (isLastAdmin(targetId, role, !role.equals("ADMIN"))) {
            throw new IllegalStateException(
                    "Нельзя лишить систему последнего администратора!"
            );
        }

        return userDAO.updateRole(targetId, role);
    }

    public boolean changeStatus(User actor,
                                int targetId,
                                boolean active)
            throws SQLException {

        checkAdmin(actor);

        if (actor.getId() == targetId && !active) {
            throw new IllegalArgumentException(
                    "Нельзя заблокировать собственный аккаунт!"
            );
        }

        if (isLastAdmin(targetId, null, !active)) {
            throw new IllegalStateException(
                    "Нельзя заблокировать последнего администратора!"
            );
        }

        return userDAO.setActive(targetId, active);
    }

    public boolean deleteUser(User actor, int targetId)
            throws SQLException {

        checkAdmin(actor);

        if (actor.getId() == targetId) {
            throw new IllegalArgumentException(
                    "Нельзя удалить собственный аккаунт!"
            );
        }

        if (isLastAdmin(targetId, null, true)) {
            throw new IllegalStateException(
                    "Нельзя удалить последнего администратора!"
            );
        }

        return userDAO.deleteUser(targetId);
    }

    private boolean isLastAdmin(int targetId,
                                String newRole,
                                boolean removingAccess)
            throws SQLException {

        java.util.List<User> users = userDAO.getAllUsers();

        for (User target : users) {

            if (target.getId() == targetId &&
                    target.getRole().equals("ADMIN") &&
                    target.isActive() &&
                    removingAccess) {

                return userDAO.countActiveAdmins() <= 1;
            }
        }

        return false;
    }
}