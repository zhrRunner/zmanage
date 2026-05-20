package wiki.zhr.zmanagebackend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import wiki.zhr.zmanagebackend.mapper.StatsMapper;
import wiki.zhr.zmanagebackend.vo.DashboardVO;
import wiki.zhr.zmanagebackend.vo.StatsVO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

@Service
@RequiredArgsConstructor
public class StatsService {
    private final StatsMapper statsMapper;

    public DashboardVO dashboard() {
        LocalDate today = LocalDate.now();
        YearMonth month = YearMonth.from(today);
        StatsVO todayStats = stats(today, today);
        StatsVO monthStats = stats(month.atDay(1), month.atEndOfMonth());
        DashboardVO vo = new DashboardVO();
        vo.setTodayBanquetCount(todayStats.getBanquetCount());
        vo.setTodayTableCount(todayStats.getTableCount());
        vo.setTodayTotalIncome(todayStats.getTotalIncome());
        vo.setTodayWageExpense(todayStats.getWageExpense());
        vo.setTodayNetIncome(todayStats.getNetIncome());
        vo.setMonthTotalIncome(monthStats.getTotalIncome());
        vo.setMonthWageExpense(monthStats.getWageExpense());
        vo.setMonthNetIncome(monthStats.getNetIncome());
        vo.setMonthDispatchCount(monthStats.getDispatchCount());
        vo.setUnsettledWageTotal(statsMapper.unsettledWageTotal());
        return vo;
    }

    public StatsVO stats(LocalDate startDate, LocalDate endDate) {
        StatsVO vo = statsMapper.rangeStats(startDate, endDate);
        if (vo == null) vo = new StatsVO();
        vo.setNetIncome(nvl(vo.getTotalIncome()).subtract(nvl(vo.getWageExpense())).subtract(nvl(vo.getOtherExpense())));
        return vo;
    }

    private BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
