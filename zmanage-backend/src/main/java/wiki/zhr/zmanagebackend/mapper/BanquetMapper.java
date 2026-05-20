package wiki.zhr.zmanagebackend.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import wiki.zhr.zmanagebackend.entity.Banquet;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class BanquetMapper {
    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<Banquet> mapper = (rs, rowNum) -> {
        Banquet b = new Banquet();
        b.setId(rs.getLong("id"));
        b.setBanquetDate(rs.getDate("banquet_date").toLocalDate());
        Time startTime = rs.getTime("start_time");
        b.setStartTime(startTime == null ? null : startTime.toLocalTime());
        b.setHostName(rs.getString("host_name"));
        b.setPhone(rs.getString("phone"));
        b.setAddress(rs.getString("address"));
        b.setCategory(rs.getString("category"));
        b.setTableCount(rs.getInt("table_count"));
        b.setPricePerTable(rs.getBigDecimal("price_per_table"));
        b.setTotalIncome(rs.getBigDecimal("total_income"));
        b.setPaymentStatus(rs.getString("payment_status"));
        b.setOtherExpense(rs.getBigDecimal("other_expense"));
        b.setStatus(rs.getString("status"));
        b.setRemark(rs.getString("remark"));
        b.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        b.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return b;
    };

    public List<Banquet> list(LocalDate startDate, LocalDate endDate, String category, String keyword) {
        StringBuilder sql = new StringBuilder("SELECT * FROM banquets WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (startDate != null) { sql.append(" AND banquet_date >= ?"); args.add(Date.valueOf(startDate)); }
        if (endDate != null) { sql.append(" AND banquet_date <= ?"); args.add(Date.valueOf(endDate)); }
        if (category != null && !category.isBlank()) { sql.append(" AND category = ?"); args.add(category); }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (host_name LIKE ? OR phone LIKE ? OR address LIKE ?)");
            args.add("%" + keyword + "%"); args.add("%" + keyword + "%"); args.add("%" + keyword + "%");
        }
        sql.append(" ORDER BY banquet_date DESC, start_time DESC, id DESC");
        return jdbcTemplate.query(sql.toString(), mapper, args.toArray());
    }

    public Banquet findById(Long id) {
        List<Banquet> list = jdbcTemplate.query("SELECT * FROM banquets WHERE id = ?", mapper, id);
        return list.isEmpty() ? null : list.get(0);
    }

    public int insert(Banquet banquet) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        int rows = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement("""
                    INSERT INTO banquets(banquet_date, start_time, host_name, phone, address, category, table_count, price_per_table,
                    total_income, payment_status, other_expense, status, remark)
                    VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS);
            fill(ps, banquet, false);
            return ps;
        }, keyHolder);
        if (keyHolder.getKey() != null) banquet.setId(keyHolder.getKey().longValue());
        return rows;
    }

    public int update(Banquet banquet) {
        return jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement("""
                    UPDATE banquets SET banquet_date=?, start_time=?, host_name=?, phone=?, address=?, category=?, table_count=?,
                    price_per_table=?, total_income=?, payment_status=?, other_expense=?, status=?, remark=? WHERE id=?
                    """);
            fill(ps, banquet, true);
            return ps;
        });
    }

    public int delete(Long id) {
        return jdbcTemplate.update("DELETE FROM banquets WHERE id=?", id);
    }

    private void fill(PreparedStatement ps, Banquet b, boolean withId) throws java.sql.SQLException {
        ps.setDate(1, Date.valueOf(b.getBanquetDate()));
        ps.setTime(2, b.getStartTime() == null ? null : Time.valueOf(b.getStartTime()));
        ps.setString(3, b.getHostName());
        ps.setString(4, b.getPhone());
        ps.setString(5, b.getAddress());
        ps.setString(6, b.getCategory());
        ps.setInt(7, b.getTableCount());
        ps.setBigDecimal(8, b.getPricePerTable());
        ps.setBigDecimal(9, b.getTotalIncome());
        ps.setString(10, b.getPaymentStatus());
        ps.setBigDecimal(11, b.getOtherExpense());
        ps.setString(12, b.getStatus());
        ps.setString(13, b.getRemark());
        if (withId) ps.setLong(14, b.getId());
    }
}
