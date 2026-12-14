package LaundryTracker.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.sql.Timestamp;

import LaundryTracker.Booking;

@Repository
public class BookingRepository {

    private JdbcTemplate jdbcTemplate;

    public BookingRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean isMachineBooked(int machineId, LocalDateTime startTime, LocalDateTime endTime) {

        String sql = "SELECT COUNT(*) FROM bookings " +
                     "WHERE machine_id = ? " +
                     "AND status = 'active' " +
                     "AND start_time < ? AND end_time > ?";

        int count = jdbcTemplate.queryForObject(
            sql,
            Integer.class,
            machineId,
            Timestamp.valueOf(endTime),
            Timestamp.valueOf(startTime)
        );

        return count > 0;
    }

    public void addBooking(int userId, int machineId, LocalDateTime startTime, LocalDateTime endTime) {

        String sql = "INSERT INTO bookings " +
                     "(user_id, machine_id, start_time, end_time) " +
                     "VALUES (?, ?, ?, ?)";

        jdbcTemplate.update(
            sql,
            userId,
            machineId,
            Timestamp.valueOf(startTime),
            Timestamp.valueOf(endTime)
        );
    }

    public boolean isMachineUnderMaintenance(int machineId) {
        String sql = "SELECT COUNT(*) FROM machines " +
                    "WHERE machine_id = ? AND status = 'maintenance'";

        int count = jdbcTemplate.queryForObject(sql, Integer.class, machineId);

        return count > 0;
    }

    public int countActiveBookings(int userId) {
        String sql = "SELECT COUNT(*) FROM bookings " +
                    "WHERE user_id = ? AND status = 'active'";

        return jdbcTemplate.queryForObject(sql, Integer.class, userId);
    }

    public boolean machineExists(int machineId) {
        String sql = "SELECT COUNT(*) FROM machines WHERE machine_id = ?";

        int count = jdbcTemplate.queryForObject(sql, Integer.class, machineId);

        return count > 0;
    }

    public java.util.List<Booking> getUserBookings(int userId) {

        String sql = "SELECT * FROM bookings WHERE user_id = ?";

        return jdbcTemplate.query(sql, (rs, rowNum) ->
            new Booking(
                rs.getInt("booking_id"),
                rs.getInt("user_id"),
                rs.getInt("machine_id"),
                rs.getTimestamp("start_time").toLocalDateTime(),
                rs.getTimestamp("end_time").toLocalDateTime(),
                rs.getString("status")
            ),
            userId
        );
    }

    public void cancelBooking(int bookingId, int userId) {
        String sql = "UPDATE bookings SET status = 'cancelled' " +
                    "WHERE booking_id = ? AND user_id = ? AND status = 'active'";

        jdbcTemplate.update(sql, bookingId, userId);
    }

    public boolean bookingExists(int bookingId, int userId) {

        String sql = "SELECT COUNT(*) FROM bookings " +
                    "WHERE booking_id = ? AND user_id = ? " +
                    "AND status = 'active'";

        int count = jdbcTemplate.queryForObject(
            sql, Integer.class, bookingId, userId
        );

        return count > 0;
    }

    public int countOtherActiveBookings(int userId, int bookingId) {

        String sql = "SELECT COUNT(*) FROM bookings " +
                    "WHERE user_id = ? AND status = 'active' " +
                    "AND booking_id != ?";

        return jdbcTemplate.queryForObject(
            sql, Integer.class, userId, bookingId
        );
    }

    public boolean isMachineBookedForUpdate(
            int machineId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            int bookingId) {

        String sql = "SELECT COUNT(*) FROM bookings " +
                    "WHERE machine_id = ? AND status = 'active' " +
                    "AND booking_id != ? " +
                    "AND start_time < ? AND end_time > ?";

        int count = jdbcTemplate.queryForObject(
            sql,
            Integer.class,
            machineId,
            bookingId,
            Timestamp.valueOf(endTime),
            Timestamp.valueOf(startTime)
        );

        return count > 0;
    }

    public void updateBooking(
            int bookingId,
            int userId,
            int machineId,
            LocalDateTime startTime,
            LocalDateTime endTime) {

        String sql = "UPDATE bookings SET machine_id = ?, " +
                    "start_time = ?, end_time = ? " +
                    "WHERE booking_id = ? AND user_id = ? " +
                    "AND status = 'active'";

        jdbcTemplate.update(
            sql,
            machineId,
            Timestamp.valueOf(startTime),
            Timestamp.valueOf(endTime),
            bookingId,
            userId
        );
    }

    // Find bookings that have finished
    public java.util.List<java.util.Map<String, Object>> getFinishedBookings() {

        String sql = "SELECT booking_id, user_id, machine_id FROM bookings " +
                     "WHERE status = 'active' AND end_time <= NOW()";

        return jdbcTemplate.queryForList(sql);
    }

    // Mark a booking as completed
    public int completeBooking(int bookingId) {

        String sql = "UPDATE bookings SET status = 'completed' " +
                     "WHERE booking_id = ? AND status = 'active'";

        return jdbcTemplate.update(sql, bookingId);
    }
}
