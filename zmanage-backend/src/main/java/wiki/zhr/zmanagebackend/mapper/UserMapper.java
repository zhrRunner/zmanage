package wiki.zhr.zmanagebackend.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import wiki.zhr.zmanagebackend.entity.User;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class UserMapper {
    private final JdbcTemplate jdbcTemplate;

    public User findByUsername(String username) {
        List<User> users = jdbcTemplate.query("SELECT * FROM users WHERE username = ? LIMIT 1", (rs, rowNum) -> {
            User user = new User();
            user.setId(rs.getLong("id"));
            user.setUsername(rs.getString("username"));
            user.setPassword(rs.getString("password"));
            user.setDisplayName(rs.getString("display_name"));
            user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            user.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
            return user;
        }, username);
        return users.isEmpty() ? null : users.get(0);
    }
}
