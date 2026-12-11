
package model.game;

import java.sql.Timestamp;

public class GameBuilding {

    private int id;
    private int playerId;

    private String buildingType;
    private int level;

    private int positionX;
    private int positionY;

    private boolean upgrading;
    private Timestamp upgradeFinishedAt;

    public GameBuilding() {
    }

    public GameBuilding(
            int id,
            int playerId,
            String buildingType,
            int level,
            int positionX,
            int positionY,
            boolean upgrading,
            Timestamp upgradeFinishedAt
    ) {

        this.id = id;
        this.playerId = playerId;
        this.buildingType = buildingType;
        this.level = level;
        this.positionX = positionX;
        this.positionY = positionY;
        this.upgrading = upgrading;
        this.upgradeFinishedAt = upgradeFinishedAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPlayerId() {
        return playerId;
    }

    public void setPlayerId(int playerId) {
        this.playerId = playerId;
    }

    public String getBuildingType() {
        return buildingType;
    }

    public void setBuildingType(String buildingType) {
        this.buildingType = buildingType;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getPositionX() {
        return positionX;
    }

    public void setPositionX(int positionX) {
        this.positionX = positionX;
    }

    public int getPositionY() {
        return positionY;
    }

    public void setPositionY(int positionY) {
        this.positionY = positionY;
    }

    public boolean isUpgrading() {
        return upgrading;
    }

    public void setUpgrading(boolean upgrading) {
        this.upgrading = upgrading;
    }

    public Timestamp getUpgradeFinishedAt() {
        return upgradeFinishedAt;
    }

    public void setUpgradeFinishedAt(Timestamp upgradeFinishedAt) {
        this.upgradeFinishedAt = upgradeFinishedAt;
    }
}
