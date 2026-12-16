package controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import database.DBConnection;
import model.StudySession;

public class StudyScheduleCtrl {

    public Map<String, Integer> getSubjects() throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT subject_id, subject_name FROM subjects WHERE is_deleted=FALSE ORDER BY subject_name";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) map.put(rs.getString(2), rs.getInt(1));
        }
        return map;
    }

    public void add(StudySession s) throws SQLException {
        save("INSERT INTO study_sessions (subject_id, study_date, start_time, end_time, "
           + "description, is_deleted) VALUES (?,?,?,?,?,FALSE)", s, false);
    }

    public void update(StudySession s) throws SQLException {
        save("UPDATE study_sessions SET subject_id=?, study_date=?, start_time=?, end_time=?, "
           + "description=? WHERE session_id=?", s, true);
    }

    private void save(String sql, StudySession s, boolean hasId) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, s.getSubjectId());
            ps.setDate(2, java.sql.Date.valueOf(s.getStudyDate()));
            ps.setTime(3, Time.valueOf(s.getStartTime()));
            ps.setTime(4, Time.valueOf(s.getEndTime()));
            ps.setString(5, s.getDescription());
            if (hasId) ps.setInt(6, s.getSessionId());
            ps.executeUpdate();
        }
    }

    public void softDelete(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE study_sessions SET is_deleted=TRUE WHERE session_id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // An empty keyword returns every active record (View)
    public List<StudySession> search(String keyword) throws SQLException {
        List<StudySession> list = new ArrayList<>();
        String sql = "SELECT s.*, sub.subject_name FROM study_sessions s "
            + "JOIN subjects sub ON s.subject_id = sub.subject_id "
            + "WHERE s.is_deleted=FALSE AND (sub.subject_name LIKE ? "
            + "OR s.description LIKE ? OR s.study_date LIKE ?) "
            + "ORDER BY s.study_date, s.start_time";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 1; i <= 3; i++) ps.setString(i, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StudySession s = new StudySession(rs.getInt("session_id"),
                        rs.getInt("subject_id"), rs.getDate("study_date").toLocalDate(),
                        rs.getTime("start_time").toLocalTime(),
                        rs.getTime("end_time").toLocalTime(), rs.getString("description"));
                    s.setSubjectName(rs.getString("subject_name"));
                    list.add(s);
                }
            }
        }
        return list;
    }
}