
package service.game;

import dao.game.GamePlayerDAO;
import model.game.GamePlayer;
import model.game.GameResource;
import dao.game.GameResourceDAO;

import java.sql.SQLException;

public class GameService {

    private final GamePlayerDAO playerDAO;
    private GameResourceDAO resourceDAO;

    public GameService() {
        this.playerDAO = new GamePlayerDAO();
        this.resourceDAO = new GameResourceDAO();
    }

    // Регистрация пользователя в игре
    public GamePlayer registerPlayer(int userId)
            throws SQLException {
        this.resourceDAO = new GameResourceDAO();
        if (userId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid user ID"
            );
        }

        // Проверяем существование профиля
        GamePlayer existing = playerDAO.findByUserId(userId);

        if (existing != null) {
            return existing;
        }

        // Создаём новый профиль
        return playerDAO.createPlayer(userId);
    }

    // Получение игрового профиля
    public GamePlayer getPlayer(int userId)
            throws SQLException {

        if (userId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid user ID"
            );
        }

        return playerDAO.findByUserId(userId);
    }

    // Проверка наличия игрового профиля
    public boolean hasPlayer(int userId)
            throws SQLException {

        if (userId <= 0) {
            return false;
        }

        return playerDAO.exists(userId);
    }

    // Получение ресурсов игрока
    public GameResource getResources(int userId)
            throws SQLException {

        GamePlayer player = getPlayer(userId);

        if (player == null) {
            return null;
        }

        return player.getResources();
    }

    // Начисление ресурсов
    public boolean addResources(
            int userId,
            long energy,
            long dataPoints,
            long metal
    ) throws SQLException {

        GamePlayer player = getPlayer(userId);

        if (player == null) {
            return false;
        }

        return resourceDAO.addResources(
                player.getId(),
                energy,
                dataPoints,
                metal
        );
    }

    // Списание ресурсов
    public boolean spendResources(
            int userId,
            long energy,
            long dataPoints,
            long metal
    ) throws SQLException {

        GamePlayer player = getPlayer(userId);

        if (player == null) {
            return false;
        }

        return resourceDAO.spendResources(
                player.getId(),
                energy,
                dataPoints,
                metal
        );
    }

    // Проверка достаточности ресурсов
    public boolean hasEnoughResources(
            int userId,
            long energy,
            long dataPoints,
            long metal
    ) throws SQLException {

        GamePlayer player = getPlayer(userId);

        if (player == null) {
            return false;
        }

        return resourceDAO.hasEnoughResources(
                player.getId(),
                energy,
                dataPoints,
                metal
        );
    }

    // Обновление игрового состояния и получение ресурсов
    public GameResource collectResources(int userId)
            throws SQLException {

        if (userId <= 0) {
            return null;
        }

        GamePlayer player = playerDAO.findByUserId(userId);

        if (player == null) {
            return null;
        }

        return resourceDAO.collectProduction(player.getId());
    }
}
