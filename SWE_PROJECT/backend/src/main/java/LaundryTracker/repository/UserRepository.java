package LaundryTracker.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {

    private JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean emailExists(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";

        int count = jdbcTemplate.queryForObject(sql, Integer.class, email);

        return count > 0;
    }

    public void addUser(String name, String email, String passwordHash) {
        String sql = "INSERT INTO users (name, email, password_hash) VALUES (?, ?, ?)";

        jdbcTemplate.update(sql, name, email, passwordHash);
    }

    public String getPasswordHash(String email) {
        String sql = "SELECT password_hash FROM users WHERE email = ?";

        java.util.List<String> results =
            jdbcTemplate.queryForList(sql, String.class, email);

        if (results.isEmpty()) {
            return null;
        }

        return results.get(0);
    }

    public int getUserId(String email) {
        String sql = "SELECT user_id FROM users WHERE email = ?";

        return jdbcTemplate.queryForObject(sql, Integer.class, email);
    }
}
