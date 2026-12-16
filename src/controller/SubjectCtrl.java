
package controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import database.DBConnection;
import model.CurrentUser;
import model.Subject;

public class SubjectCtrl {

    // Add a new subject for the logged-in user
    public boolean addSubject(Subject subject) {

        if (subject == null || CurrentUser.getUserId() <= 0) {
            return false;
        }

        String checkSql = "SELECT subject_id FROM subjects "
                + "WHERE user_id = ? AND subject_code = ? AND is_deleted = 0";

        String insertSql = "INSERT INTO subjects "
                + "(user_id, subject_code, subject_name, credit_hour) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {

            // Check duplicate subject code
            try (PreparedStatement check = conn.prepareStatement(checkSql)) {

                check.setInt(1, CurrentUser.getUserId());
                check.setString(2, subject.getSubjectCode());

                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        return false;
                    }
                }
            }

            // Insert new subject
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {

                ps.setInt(1, CurrentUser.getUserId());
                ps.setString(2, subject.getSubjectCode());
                ps.setString(3, subject.getSubjectName());
                ps.setInt(4, subject.getCreditHour());

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // View all active subjects
    public List<Subject> getAllSubjects() {

        return searchSubjects("");
    }

    // Search subjects by code or name
    public List<Subject> searchSubjects(String keyword) {

        List<Subject> list = new ArrayList<>();

        if (CurrentUser.getUserId() <= 0 || keyword == null) {
            return list;
        }

        String sql = "SELECT subject_id, user_id, subject_code, "
                + "subject_name, credit_hour FROM subjects "
                + "WHERE user_id = ? AND is_deleted = 0 "
                + "AND (subject_code LIKE ? OR subject_name LIKE ?) "
                + "ORDER BY subject_code";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword.trim() + "%";

            ps.setInt(1, CurrentUser.getUserId());
            ps.setString(2, pattern);
            ps.setString(3, pattern);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Subject s = new Subject();

                    s.setSubjectId(rs.getInt("subject_id"));
                    s.setUserId(rs.getInt("user_id"));
                    s.setSubjectCode(rs.getString("subject_code"));
                    s.setSubjectName(rs.getString("subject_name"));
                    s.setCreditHour(rs.getInt("credit_hour"));

                    list.add(s);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // Update an existing subject
    public boolean updateSubject(Subject subject) {

    if (subject == null || CurrentUser.getUserId() <= 0) {
        return false;
    }

    // Check whether the subject code is already used
    // by another active subject of the same user.
    String checkSql = "SELECT subject_id FROM subjects "
            + "WHERE user_id = ? AND subject_code = ? "
            + "AND is_deleted = 0 AND subject_id != ?";

    String updateSql = "UPDATE subjects SET subject_code = ?, "
            + "subject_name = ?, credit_hour = ? "
            + "WHERE subject_id = ? AND user_id = ? AND is_deleted = 0";

    try (Connection conn = DBConnection.getConnection()) {

        // Check duplicate subject code
        try (PreparedStatement check = conn.prepareStatement(checkSql)) {

            check.setInt(1, CurrentUser.getUserId());
            check.setString(2, subject.getSubjectCode());
            check.setInt(3, subject.getSubjectId());

            try (ResultSet rs = check.executeQuery()) {

                if (rs.next()) {
                    return false;
                }
            }
        }

        // Update subject
        try (PreparedStatement ps = conn.prepareStatement(updateSql)) {

            ps.setString(1, subject.getSubjectCode());
            ps.setString(2, subject.getSubjectName());
            ps.setInt(3, subject.getCreditHour());
            ps.setInt(4, subject.getSubjectId());
            ps.setInt(5, CurrentUser.getUserId());

            return ps.executeUpdate() > 0;
        }
        
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
        }
    }


    // Soft delete a subject
    public boolean softDeleteSubject(int subjectId) {

        if (CurrentUser.getUserId() <= 0) {
            return false;
        }

        String sql = "UPDATE subjects SET is_deleted = 1 "
                + "WHERE subject_id = ? AND user_id = ? AND is_deleted = 0";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, subjectId);
            ps.setInt(2, CurrentUser.getUserId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

}
