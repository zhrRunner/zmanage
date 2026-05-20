package wiki.zhr.zmanagebackend.vo;

import lombok.Data;
import wiki.zhr.zmanagebackend.entity.Employee;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class EmployeeDetailVO {
    private Employee employee;
    private Integer attendanceCount = 0;
    private BigDecimal totalWage = BigDecimal.ZERO;
    private BigDecimal settledWage = BigDecimal.ZERO;
    private BigDecimal unsettledWage = BigDecimal.ZERO;
    private List<SalaryRecordVO> records = new ArrayList<>();
}
