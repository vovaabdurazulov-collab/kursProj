package service.game;

import dao.game.GamePlayerDAO;
import dao.game.ResearchDAO;
import model.game.GamePlayer;
import model.game.GameResearch;
import model.game.GameResource;

import java.sql.SQLException;
import java.util.List;

public class ResearchService {

    private final ResearchDAO researchDAO;
    private final GamePlayerDAO playerDAO;

    public ResearchService() {
        this.researchDAO = new ResearchDAO();
        this.playerDAO = new GamePlayerDAO();
    }

    public List<GameResearch> getResearches(int userId)
            throws SQLException {

        if (userId <= 0) {
            throw new IllegalArgumentException("Некорректный userId");
        }

        GamePlayer player = playerDAO.findByUserId(userId);

        if (player == null) {
            throw new IllegalStateException("Игрок не зарегистрирован");
        }

        return researchDAO.findByPlayerId(player.getId());
    }

    public boolean startResearch(int userId, int researchId)
            throws SQLException {

        if (userId <= 0 || researchId <= 0) {
            return false;
        }

        GamePlayer player = playerDAO.findByUserId(userId);

        if (player == null) {
            return false;
        }

        return researchDAO.startResearch(
                player.getId(),
                researchId
        );
    }

    public GameResource getResources(int userId) throws SQLException {
        if (userId <= 0) {
            return null;
        }

        GamePlayer player = playerDAO.findByUserId(userId);

        if (player == null) {
            return null;
        }

        return player.getResources();
    }
}