package wiki.zhr.zmanagebackend.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import wiki.zhr.zmanagebackend.entity.AttendanceRecord;
import wiki.zhr.zmanagebackend.vo.SalaryRecordVO;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Time;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class AttendanceMapper {
    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<AttendanceRecord> recordMapper = (rs, rowNum) -> {
        AttendanceRecord r = new AttendanceRecord();
        r.setId(rs.getLong("id"));
        r.setBanquetId(rs.getLong("banquet_id"));
        long employeeId = rs.getLong("employee_id");
        r.setEmployeeId(rs.wasNull() ? null : employeeId);
        r.setEmployeeName(rs.getString("employee_name"));
        r.setPosition(rs.getString("position"));
        r.setDailySalary(rs.getBigDecimal("daily_salary"));
        r.setIsSettled(rs.getBoolean("is_settled"));
        Timestamp settledAt = rs.getTimestamp("settled_at");
        r.setSettledAt(settledAt == null ? null : settledAt.toLocalDateTime());
        r.setRemark(rs.getString("remark"));
        r.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        r.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return r;
    };

    public List<AttendanceRecord> findByBanquetId(Long banquetId) {
        return jdbcTemplate.query("SELECT * FROM attendance_records WHERE banquet_id = ? ORDER BY id ASC", recordMapper, banquetId);
    }

    public int deleteByBanquetId(Long banquetId) {
        return jdbcTemplate.update("DELETE FROM attendance_records WHERE banquet_id = ?", banquetId);
    }

    public int insert(AttendanceRecord record) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        int rows = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement("""
                    INSERT INTO attendance_records(banquet_id, employee_id, employee_name, position, daily_salary, is_settled, remark, settled_at)
                    VALUES(?, ?, ?, ?, ?, ?, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, record.getBanquetId());
            if (record.getEmployeeId() == null) ps.setObject(2, null); else ps.setLong(2, record.getEmployeeId());
            ps.setString(3, record.getEmployeeName());
            ps.setString(4, record.getPosition());
            ps.setBigDecimal(5, record.getDailySalary());
            ps.setBoolean(6, Boolean.TRUE.equals(record.getIsSettled()));
            ps.setString(7, record.getRemark());
            ps.setTimestamp(8, record.getSettledAt() == null ? null : Timestamp.valueOf(record.getSettledAt()));
            return ps;
        }, keyHolder);
        if (keyHolder.getKey() != null) record.setId(keyHolder.getKey().longValue());
        return rows;
    }

    public List<SalaryRecordVO> listSalaryRecords(boolean onlyUnsettled, Long employeeId, String category, LocalDate startDate, LocalDate endDate) {
        StringBuilder sql = new StringBuilder("""
                SELECT ar.*, b.banquet_date, b.start_time, b.host_name, b.category
                FROM attendance_records ar JOIN banquets b ON b.id = ar.banquet_id WHERE 1=1
                """);
        List<Object> args = new ArrayList<>();
        if (onlyUnsettled) sql.append(" AND ar.is_settled = 0");
        if (employeeId != null) { sql.append(" AND ar.employee_id = ?"); args.add(employeeId); }
        if (category != null && !category.isBlank()) { sql.append(" AND b.category = ?"); args.add(category); }
        if (startDate != null) { sql.append(" AND b.banquet_date >= ?"); args.add(Date.valueOf(startDate)); }
        if (endDate != null) { sql.append(" AND b.banquet_date <= ?"); args.add(Date.valueOf(endDate)); }
        sql.append(" ORDER BY b.banquet_date DESC, ar.id DESC");
        return jdbcTemplate.query(sql.toString(), salaryMapper(), args.toArray());
    }

    public int settleOne(Long id) {
        return jdbcTemplate.update("UPDATE attendance_records SET is_settled = 1, settled_at = NOW() WHERE id = ?", id);
    }

    public int settleByBanquet(Long banquetId) {
        return jdbcTemplate.update("UPDATE attendance_records SET is_settled = 1, settled_at = NOW() WHERE banquet_id = ? AND is_settled = 0", banquetId);
    }

    public int settleByEmployee(Long employeeId) {
        return jdbcTemplate.update("UPDATE attendance_records SET is_settled = 1, settled_at = NOW() WHERE employee_id = ? AND is_settled = 0", employeeId);
    }

    public int settleByDateRange(LocalDate startDate, LocalDate endDate) {
        return jdbcTemplate.update("""
                UPDATE attendance_records ar JOIN banquets b ON b.id = ar.banquet_id
                SET ar.is_settled = 1, ar.settled_at = NOW()
                WHERE ar.is_settled = 0 AND b.banquet_date BETWEEN ? AND ?
                """, Date.valueOf(startDate), Date.valueOf(endDate));
    }

    private RowMapper<SalaryRecordVO> salaryMapper() {
        return (rs, rowNum) -> {
            SalaryRecordVO r = new SalaryRecordVO();
            r.setId(rs.getLong("id"));
            r.setBanquetId(rs.getLong("banquet_id"));
            long employeeId = rs.getLong("employee_id");
            r.setEmployeeId(rs.wasNull() ? null : employeeId);
            r.setEmployeeName(rs.getString("employee_name"));
            r.setPosition(rs.getString("position"));
            r.setDailySalary(rs.getBigDecimal("daily_salary"));
            r.setIsSettled(rs.getBoolean("is_settled"));
            Timestamp settledAt = rs.getTimestamp("settled_at");
            r.setSettledAt(settledAt == null ? null : settledAt.toLocalDateTime());
            r.setRemark(rs.getString("remark"));
            r.setBanquetDate(rs.getDate("banquet_date").toLocalDate());
            Time startTime = rs.getTime("start_time");
            r.setStartTime(startTime == null ? null : startTime.toLocalTime());
            r.setHostName(rs.getString("host_name"));
            r.setCategory(rs.getString("category"));
            return r;
        };
    }
}
