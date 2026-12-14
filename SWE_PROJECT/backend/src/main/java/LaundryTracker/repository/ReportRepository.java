package LaundryTracker.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ReportRepository {

    private JdbcTemplate jdbcTemplate;

    public ReportRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Save a new machine report
    public void addReport(int userId, int machineId, String issueType, String details) {

        String sql = "INSERT INTO reports (user_id, machine_id, issue_type, details) " +
                     "VALUES (?, ?, ?, ?)";

        jdbcTemplate.update(sql, userId, machineId, issueType, details);
    }

    // Get all submitted reports
    public java.util.List<java.util.Map<String, Object>> getAllReports() {

        String sql = "SELECT * FROM reports ORDER BY created_at DESC";

        return jdbcTemplate.queryForList(sql);
    }

    // Change a machine's status
    public void updateMachineStatus(int machineId, String status) {

        String sql = "UPDATE machines SET status = ? WHERE machine_id = ?";

        jdbcTemplate.update(sql, status, machineId);
    }

    // Mark a report as resolved
    public void resolveReport(int reportId) {

        String sql = "UPDATE reports SET status = 'resolved' WHERE report_id = ?";

        jdbcTemplate.update(sql, reportId);
    }

}

