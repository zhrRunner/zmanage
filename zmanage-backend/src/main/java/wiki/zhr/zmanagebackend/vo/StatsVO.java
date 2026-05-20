package wiki.zhr.zmanagebackend.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class StatsVO {
    private Integer banquetCount = 0;
    private Integer dispatchCount = 0;
    private Integer tableCount = 0;
    private BigDecimal totalIncome = BigDecimal.ZERO;
    private BigDecimal wageExpense = BigDecimal.ZERO;
    private BigDecimal otherExpense = BigDecimal.ZERO;
    private BigDecimal netIncome = BigDecimal.ZERO;
    private BigDecimal unsettledWage = BigDecimal.ZERO;
}
