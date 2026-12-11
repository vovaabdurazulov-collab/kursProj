
package model.game;

public class GamePlayer {

    private int id;
    private int userId;

    private int level;
    private long experience;
    private int rating;

    private GameResource resources;

    public GamePlayer() {
    }

    public GamePlayer(int id, int userId,
                      int level, long experience,
                      int rating) {

        this.id = id;
        this.userId = userId;
        this.level = level;
        this.experience = experience;
        this.rating = rating;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public long getExperience() {
        return experience;
    }

    public void setExperience(long experience) {
        this.experience = experience;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public GameResource getResources() {
        return resources;
    }

    public void setResources(GameResource resources) {
        this.resources = resources;
    }
}
