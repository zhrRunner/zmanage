package wiki.zhr.zmanagebackend.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import wiki.zhr.zmanagebackend.vo.StatsVO;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;

@Repository
@RequiredArgsConstructor
public class StatsMapper {
    private final JdbcTemplate jdbcTemplate;

    public StatsVO rangeStats(LocalDate startDate, LocalDate endDate) {
        return jdbcTemplate.queryForObject("""
                SELECT
                  COUNT(*) banquet_count,
                  COUNT(*) dispatch_count,
                  COALESCE(SUM(table_count), 0) table_count,
                  COALESCE(SUM(total_income), 0) total_income,
                  COALESCE(SUM(other_expense), 0) other_expense,
                  COALESCE((SELECT SUM(ar.daily_salary) FROM attendance_records ar JOIN banquets bx ON bx.id = ar.banquet_id
                    WHERE bx.banquet_date BETWEEN ? AND ?), 0) wage_expense,
                  COALESCE((SELECT SUM(ar.daily_salary) FROM attendance_records ar JOIN banquets bx ON bx.id = ar.banquet_id
                    WHERE bx.banquet_date BETWEEN ? AND ? AND ar.is_settled = 0), 0) unsettled_wage
                FROM banquets WHERE banquet_date BETWEEN ? AND ?
                """, (rs, rowNum) -> {
            StatsVO vo = new StatsVO();
            vo.setBanquetCount(rs.getInt("banquet_count"));
            vo.setDispatchCount(rs.getInt("dispatch_count"));
            vo.setTableCount(rs.getInt("table_count"));
            vo.setTotalIncome(rs.getBigDecimal("total_income"));
            vo.setOtherExpense(rs.getBigDecimal("other_expense"));
            vo.setWageExpense(rs.getBigDecimal("wage_expense"));
            vo.setUnsettledWage(rs.getBigDecimal("unsettled_wage"));
            return vo;
        }, Date.valueOf(startDate), Date.valueOf(endDate), Date.valueOf(startDate), Date.valueOf(endDate), Date.valueOf(startDate), Date.valueOf(endDate));
    }

    public BigDecimal unsettledWageTotal() {
        BigDecimal value = jdbcTemplate.queryForObject("SELECT COALESCE(SUM(daily_salary), 0) FROM attendance_records WHERE is_settled = 0", BigDecimal.class);
        return value == null ? BigDecimal.ZERO : value;
    }
}
