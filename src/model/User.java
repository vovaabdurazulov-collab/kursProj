package model;

public class User {

    private int id;
    private String username;
    private String login;
    private String role;
    private boolean active;

    public User(int id, String username,
                String login, String role) {

        this(id, username, login, role, true);
    }

    public User(int id, String username,
                String login, String role,
                boolean active) {

        this.id = id;
        this.username = username;
        this.login = login;
        this.role = role;
        this.active = active;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getLogin() {
        return login;
    }

    public String getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setLogin(String login) {
        this.login = login;
    }
}