package model;

/** One row of the activity_logs table (who did what, and when). */
public record ActivityLog(int id, Integer userId, String username, String action, String details, String createdAt) {
}
