package model.game;

import java.sql.Timestamp;

public class GameResearch {

    private int id;
    private int playerId;
    private int researchId;

    private String researchType;
    private String name;
    private String description;

    private int level;
    private int maxLevel;

    private long energyCost;
    private long dataPointsCost;
    private long metalCost;

    private int researchTimeSeconds;

    private boolean researching;
    private Timestamp researchFinishedAt;

    public GameResearch() {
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

    public int getResearchId() {
        return researchId;
    }

    public void setResearchId(int researchId) {
        this.researchId = researchId;
    }

    public String getResearchType() {
        return researchType;
    }

    public void setResearchType(String researchType) {
        this.researchType = researchType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getMaxLevel() {
        return maxLevel;
    }

    public void setMaxLevel(int maxLevel) {
        this.maxLevel = maxLevel;
    }

    public long getEnergyCost() {
        return energyCost;
    }

    public void setEnergyCost(long energyCost) {
        this.energyCost = energyCost;
    }

    public long getDataPointsCost() {
        return dataPointsCost;
    }

    public void setDataPointsCost(long dataPointsCost) {
        this.dataPointsCost = dataPointsCost;
    }

    public long getMetalCost() {
        return metalCost;
    }

    public void setMetalCost(long metalCost) {
        this.metalCost = metalCost;
    }

    public int getResearchTimeSeconds() {
        return researchTimeSeconds;
    }

    public void setResearchTimeSeconds(int researchTimeSeconds) {
        this.researchTimeSeconds = researchTimeSeconds;
    }

    public boolean isResearching() {
        return researching;
    }

    public void setResearching(boolean researching) {
        this.researching = researching;
    }

    public Timestamp getResearchFinishedAt() {
        return researchFinishedAt;
    }

    public void setResearchFinishedAt(Timestamp researchFinishedAt) {
        this.researchFinishedAt = researchFinishedAt;
    }
}