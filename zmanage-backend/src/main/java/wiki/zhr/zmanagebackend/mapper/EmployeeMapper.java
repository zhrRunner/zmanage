package wiki.zhr.zmanagebackend.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import wiki.zhr.zmanagebackend.entity.Employee;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class EmployeeMapper {
    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<Employee> mapper = (rs, rowNum) -> {
        Employee e = new Employee();
        e.setId(rs.getLong("id"));
        e.setName(rs.getString("name"));
        e.setGender(rs.getString("gender"));
        e.setPhone(rs.getString("phone"));
        e.setAddress(rs.getString("address"));
        e.setPosition(rs.getString("position"));
        e.setReferenceSalary(rs.getBigDecimal("reference_salary"));
        e.setStatus(rs.getString("status"));
        Date hireDate = rs.getDate("hire_date");
        Date dismissDate = rs.getDate("dismiss_date");
        e.setHireDate(hireDate == null ? null : hireDate.toLocalDate());
        e.setDismissDate(dismissDate == null ? null : dismissDate.toLocalDate());
        e.setRemark(rs.getString("remark"));
        e.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        e.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return e;
    };

    public List<Employee> list(String keyword, String status) {
        StringBuilder sql = new StringBuilder("SELECT * FROM employees WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (name LIKE ? OR phone LIKE ?)");
            args.add("%" + keyword + "%");
            args.add("%" + keyword + "%");
        }
        if (status != null && !status.isBlank()) {
            sql.append(" AND status = ?");
            args.add(status);
        }
        sql.append(" ORDER BY status ASC, id DESC");
        return jdbcTemplate.query(sql.toString(), mapper, args.toArray());
    }

    public Employee findById(Long id) {
        List<Employee> list = jdbcTemplate.query("SELECT * FROM employees WHERE id = ?", mapper, id);
        return list.isEmpty() ? null : list.get(0);
    }

    public int insert(Employee employee) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        int rows = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement("""
                    INSERT INTO employees(name, gender, phone, address, position, reference_salary, status, hire_date, dismiss_date, remark)
                    VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS);
            fill(ps, employee, false);
            return ps;
        }, keyHolder);
        if (keyHolder.getKey() != null) employee.setId(keyHolder.getKey().longValue());
        return rows;
    }

    public int update(Employee employee) {
        return jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement("""
                    UPDATE employees SET name=?, gender=?, phone=?, address=?, position=?, reference_salary=?, status=?,
                    hire_date=?, dismiss_date=?, remark=? WHERE id=?
                    """);
            fill(ps, employee, true);
            return ps;
        });
    }

    public int dismiss(Long id) {
        return jdbcTemplate.update("UPDATE employees SET status='已辞退', dismiss_date=CURDATE() WHERE id=?", id);
    }

    public int restore(Long id) {
        return jdbcTemplate.update("UPDATE employees SET status='在职', dismiss_date=NULL WHERE id=?", id);
    }

    private void fill(PreparedStatement ps, Employee e, boolean withId) throws java.sql.SQLException {
        ps.setString(1, e.getName());
        ps.setString(2, e.getGender());
        ps.setString(3, e.getPhone());
        ps.setString(4, e.getAddress());
        ps.setString(5, e.getPosition());
        ps.setBigDecimal(6, e.getReferenceSalary());
        ps.setString(7, e.getStatus());
        ps.setDate(8, e.getHireDate() == null ? null : Date.valueOf(e.getHireDate()));
        ps.setDate(9, e.getDismissDate() == null ? null : Date.valueOf(e.getDismissDate()));
        ps.setString(10, e.getRemark());
        if (withId) ps.setLong(11, e.getId());
    }
}
