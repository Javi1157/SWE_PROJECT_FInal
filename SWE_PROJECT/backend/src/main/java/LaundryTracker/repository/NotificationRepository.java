package LaundryTracker.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class NotificationRepository {

    private JdbcTemplate jdbcTemplate;

    public NotificationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Add a notification for a user
    public void addNotification(int userId, int bookingId, String message) {
        String sql = "INSERT INTO notifications (user_id, booking_id, message) " +
                     "VALUES (?, ?, ?)";

        jdbcTemplate.update(sql, userId, bookingId, message);
    }

    // Get all notifications for a user
    public java.util.List<java.util.Map<String, Object>> getUserNotifications(int userId) {
        String sql = "SELECT * FROM notifications " +
                     "WHERE user_id = ? " +
                     "ORDER BY created_at DESC";

        return jdbcTemplate.queryForList(sql, userId);
    }

    // Count unread notifications
    public int countUnreadNotifications(int userId) {
        String sql = "SELECT COUNT(*) FROM notifications " +
                     "WHERE user_id = ? AND is_read = 0";

        return jdbcTemplate.queryForObject(sql, Integer.class, userId);
    }

    // Mark all notifications as read
    public void markAllAsRead(int userId) {
        String sql = "UPDATE notifications SET is_read = 1 " +
                     "WHERE user_id = ? AND is_read = 0";

        jdbcTemplate.update(sql, userId);
    }

    // Find notifications that haven't been saved yet
    public java.util.List<java.util.Map<String, Object>> getMissingNotifications() {
        String sql = "SELECT b.booking_id, b.user_id " +
                     "FROM bookings b " +
                     "WHERE b.status = 'completed' " +
                     "AND NOT EXISTS (" +
                     "SELECT 1 FROM notifications n " +
                     "WHERE n.booking_id = b.booking_id)";

        return jdbcTemplate.queryForList(sql);
    }
}
