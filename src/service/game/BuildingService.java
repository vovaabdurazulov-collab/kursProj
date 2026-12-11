
package service.game;

import dao.game.GamePlayerDAO;
import dao.game.BuildingDAO;
import model.game.GamePlayer;
import model.game.GameBuilding;

import java.sql.SQLException;
import java.util.List;
import java.sql.Timestamp;

public class BuildingService {

    private final BuildingDAO buildingDAO;
    private final GamePlayerDAO playerDAO;

    public BuildingService() {
        this.buildingDAO = new BuildingDAO();
        this.playerDAO = new GamePlayerDAO();
    }

    // Получение стоимости строительства
    private long[] getBuildingCost(String type) {

        switch (type) {

            case "ENERGY_STATION":
                return new long[]{100, 20, 150};

            case "DATA_CENTER":
                return new long[]{100, 100, 150};

            case "METAL_FACTORY":
                return new long[]{150, 30, 200};

            case "LABORATORY":
                return new long[]{200, 150, 250};

            case "DEFENSE_TOWER":
                return new long[]{100, 50, 300};

            case "MAIN_SERVER":
                return new long[]{300, 200, 500};

            default:
                return null;
        }
    }

    // Строительство здания
    public GameBuilding build(
            int userId,
            String buildingType,
            int positionX,
            int positionY
    ) throws SQLException {

        if (userId <= 0 || positionX < 0 || positionY < 0) {
            return null;
        }

        if (buildingType == null) {
            return null;
        }

        buildingType = buildingType.trim().toUpperCase();

        long[] cost = getBuildingCost(buildingType);

        if (cost == null) {
            return null;
        }

        GamePlayer player = playerDAO.findByUserId(userId);

        if (player == null) {
            return null;
        }

        return buildingDAO.createBuildingWithCost(
                player.getId(),
                buildingType,
                positionX,
                positionY,
                cost[0],
                cost[1],
                cost[2]
        );
    }

    // Получение зданий игрока
    public List<GameBuilding> getBuildings(int userId)
            throws SQLException {

        if (userId <= 0) {
            return null;
        }

        GamePlayer player = playerDAO.findByUserId(userId);

        if (player == null) {
            return null;
        }

        return buildingDAO.findByPlayerId(player.getId());
    }

    // Получение конкретного здания
    public GameBuilding getBuilding(int buildingId)
            throws SQLException {

        if (buildingId <= 0) {
            return null;
        }

        return buildingDAO.findById(buildingId);
    }

    // Начало улучшения
    public boolean upgrade(
            int userId,
            int buildingId
    ) throws SQLException {

        if (userId <= 0 || buildingId <= 0) {
            return false;
        }

        GamePlayer player = playerDAO.findByUserId(userId);

        if (player == null) {
            return false;
        }

        GameBuilding building = buildingDAO.findById(buildingId);

        if (building == null
                || building.getPlayerId() != player.getId()
                || building.isUpgrading()
                || building.getLevel() >= 100) {

            return false;
        }

        long[] baseCost = getBuildingCost(
                building.getBuildingType()
        );

        if (baseCost == null) {
            return false;
        }

        int level = building.getLevel();

        long energy = Math.multiplyExact(baseCost[0], level);
        long dataPoints = Math.multiplyExact(baseCost[1], level);
        long metal = Math.multiplyExact(baseCost[2], level);

        // Время улучшения: 60 секунд за каждый текущий уровень
        long duration = 60L * level * 1000L;

        Timestamp finishTime = new Timestamp(
                System.currentTimeMillis() + duration
        );

        return buildingDAO.startUpgradeWithCost(
                buildingId,
                player.getId(),
                level,
                finishTime,
                energy,
                dataPoints,
                metal
        );
    }

    // Завершение улучшения
    public boolean finishUpgrade(
            int userId,
            int buildingId
    ) throws SQLException {

        if (userId <= 0 || buildingId <= 0) {
            return false;
        }

        GamePlayer player = playerDAO.findByUserId(userId);

        if (player == null) {
            return false;
        }

        return buildingDAO.finishUpgrade(
                buildingId,
                player.getId()
        );
    }
}
