
package model;

public class User {

    private int userId;
    private String fullName;
    private String email;
    private String username;
    private String passwordHash;
    private double weeklyAvailableHours;
    private boolean isDeleted;

    public User() {
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public double getWeeklyAvailableHours() { return weeklyAvailableHours; }
    public void setWeeklyAvailableHours(double hours) {
        this.weeklyAvailableHours = hours;
    }

    public boolean isDeleted() { return isDeleted; }
    public void setDeleted(boolean isDeleted) { this.isDeleted = isDeleted; }
}
