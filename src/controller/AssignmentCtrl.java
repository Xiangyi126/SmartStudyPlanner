package controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import database.DBConnection;
import model.Assignment;

public class AssignmentCtrl {

    public Map<String, Integer> getSubjects() throws SQLException {
        return new StudyScheduleCtrl().getSubjects();
    }

    public void add(Assignment a) throws SQLException {
        save("INSERT INTO assignments (subject_id, title, description, due_date, status, "
           + "estimated_hours, is_deleted) VALUES (?,?,?,?,?,?,FALSE)", a, false);
    }

    public void update(Assignment a) throws SQLException {
        save("UPDATE assignments SET subject_id=?, title=?, description=?, due_date=?, "
           + "status=?, estimated_hours=? WHERE assignment_id=?", a, true);
    }

    private void save(String sql, Assignment a, boolean hasId) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, a.getSubjectId());
            ps.setString(2, a.getTitle());
            ps.setString(3, a.getDescription());
            ps.setDate(4, java.sql.Date.valueOf(a.getDueDate()));
            ps.setString(5, a.getStatus());
            ps.setDouble(6, a.getEstimatedHours());
            if (hasId) ps.setInt(7, a.getAssignmentId());
            ps.executeUpdate();
        }
    }

    public void softDelete(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE assignments SET is_deleted=TRUE WHERE assignment_id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Assignment> search(String keyword) throws SQLException {
        List<Assignment> list = new ArrayList<>();
        String sql = "SELECT a.*, sub.subject_name FROM assignments a "
            + "JOIN subjects sub ON a.subject_id = sub.subject_id "
            + "WHERE a.is_deleted=FALSE AND (a.title LIKE ? OR sub.subject_name LIKE ? "
            + "OR a.status LIKE ?) ORDER BY a.due_date";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 1; i <= 3; i++) ps.setString(i, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Assignment a = new Assignment(rs.getInt("assignment_id"),
                        rs.getInt("subject_id"), rs.getString("title"),
                        rs.getString("description"),
                        rs.getDate("due_date").toLocalDate(), rs.getString("status"));
                    a.setSubjectName(rs.getString("subject_name"));
                    a.setEstimatedHours(rs.getDouble("estimated_hours"));
                    list.add(a);
                }
            }
        }
        return list;
    }
}