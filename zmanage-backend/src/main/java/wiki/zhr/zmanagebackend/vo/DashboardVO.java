package wiki.zhr.zmanagebackend.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class DashboardVO {
    private Integer todayBanquetCount = 0;
    private Integer todayTableCount = 0;
    private BigDecimal todayTotalIncome = BigDecimal.ZERO;
    private BigDecimal todayWageExpense = BigDecimal.ZERO;
    private BigDecimal todayNetIncome = BigDecimal.ZERO;
    private BigDecimal monthTotalIncome = BigDecimal.ZERO;
    private BigDecimal monthWageExpense = BigDecimal.ZERO;
    private BigDecimal monthNetIncome = BigDecimal.ZERO;
    private Integer monthDispatchCount = 0;
    private BigDecimal unsettledWageTotal = BigDecimal.ZERO;
}
