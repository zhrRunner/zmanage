package wiki.zhr.zmanagebackend.vo;

import lombok.Data;
import wiki.zhr.zmanagebackend.entity.AttendanceRecord;
import wiki.zhr.zmanagebackend.entity.Banquet;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class BanquetDetailVO {
    private Banquet banquet;
    private List<AttendanceRecord> attendances = new ArrayList<>();
    private BigDecimal wageExpense = BigDecimal.ZERO;
    private BigDecimal netIncome = BigDecimal.ZERO;
}
