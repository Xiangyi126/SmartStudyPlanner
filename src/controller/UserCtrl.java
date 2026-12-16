
package controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import database.DBConnection;
import model.User;
import model.CurrentUser;

public class UserCtrl {

    // Register a new user
    public boolean registerUser(User user, String password) {

        if (user == null || password == null || password.isBlank()) {
            return false;
        }

        // Validate user information
        if (user.getFullName() == null || user.getFullName().isBlank()
                || user.getEmail() == null || user.getEmail().isBlank()
                || user.getUsername() == null || user.getUsername().isBlank()) {
            return false;
        }

        // Validate password length
        if (password.length() < 6) {
            return false;
        }

        // Validate weekly available hours
        double hours = user.getWeeklyAvailableHours();

        if (!Double.isFinite(hours) || hours <= 0 || hours > 168) {
            return false;
        }

        // Hash the password before storing it
        String hashedPassword = PasswordUtil.hash(password);

        String sql = "INSERT INTO users "
                + "(full_name, email, username, password_hash, weekly_available_hours) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getFullName().trim());
            ps.setString(2, user.getEmail().trim());
            ps.setString(3, user.getUsername().trim());
            ps.setString(4, hashedPassword);
            ps.setDouble(5, hours);

            int rowsInserted = ps.executeUpdate();

            return rowsInserted > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    // Login an existing user
    public boolean loginUser(String username, String password) {

        // Clear previous login session
        CurrentUser.clear();

        if (username == null || username.isBlank()
                || password == null || password.isEmpty()) {
            return false;
        }

        String sql = "SELECT user_id, password_hash FROM users "
                + "WHERE username = ? AND is_deleted = 0";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    int userId = rs.getInt("user_id");
                    String storedHash = rs.getString("password_hash");

                    // Verify the entered password
                    if (PasswordUtil.verify(password, storedHash)) {

                        CurrentUser.setUserId(userId);

                        return true;
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}
