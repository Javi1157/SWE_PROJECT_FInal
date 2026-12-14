package LaundryTracker.repository;

import LaundryTracker.Machine;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MachineRepository {

    private final JdbcTemplate jdbcTemplate;

    public MachineRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Machine> findAll() {
        String sql = """
            SELECT m.machine_id, m.machine_type,
            CASE
                WHEN m.status = 'maintenance' THEN 'maintenance'
                WHEN EXISTS (
                    SELECT 1 FROM bookings b
                    WHERE b.machine_id = m.machine_id
                    AND b.status = 'active'
                    AND NOW() >= b.start_time
                    AND NOW() < b.end_time
                ) THEN 'booked'
                ELSE 'available'
            END AS status
            FROM machines m
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
            new Machine(
                rs.getInt("machine_id"),
                rs.getString("machine_type"),
                rs.getString("status")
            )
        );
    }

}
