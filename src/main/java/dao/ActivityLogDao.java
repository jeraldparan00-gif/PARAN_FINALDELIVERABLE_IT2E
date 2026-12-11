package dao;

import model.ActivityLog;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** Saves and reads the activity log. Every query uses PreparedStatement. */
public class ActivityLogDao {

    /** Records an action. Never throws: a logging problem must not break the app. */
    public void log(Integer userId, String username, String action, String details) {
        String sql = "INSERT INTO activity_logs (user_id, username, action, details) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (userId == null) ps.setNull(1, Types.INTEGER);
            else ps.setInt(1, userId);
            ps.setString(2, username);
            ps.setString(3, action);
            ps.setString(4, details);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Log error: " + e.getMessage());
        }
    }

    /** Returns the newest {@code limit} entries (newest first). */
    public List<ActivityLog> findRecent(int limit) {
        List<ActivityLog> logs = new ArrayList<>();
        String sql = "SELECT id, user_id, username, action, details, created_at "
                + "FROM activity_logs ORDER BY id DESC LIMIT ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int uid = rs.getInt("user_id");
                    Integer userId = rs.wasNull() ? null : uid;
                    logs.add(new ActivityLog(rs.getInt("id"), userId, rs.getString("username"),
                            rs.getString("action"), rs.getString("details"), rs.getString("created_at")));
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return logs;
    }
}
