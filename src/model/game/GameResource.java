
package model.game;

public class GameResource {

    private int id;
    private int playerId;

    private long energy;
    private long dataPoints;
    private long metal;

    public GameResource() {
    }

    public GameResource(int id, int playerId,
                        long energy, long dataPoints,
                        long metal) {

        this.id = id;
        this.playerId = playerId;
        this.energy = energy;
        this.dataPoints = dataPoints;
        this.metal = metal;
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

    public long getEnergy() {
        return energy;
    }

    public void setEnergy(long energy) {
        this.energy = energy;
    }

    public long getDataPoints() {
        return dataPoints;
    }

    public void setDataPoints(long dataPoints) {
        this.dataPoints = dataPoints;
    }

    public long getMetal() {
        return metal;
    }

    public void setMetal(long metal) {
        this.metal = metal;
    }
}
