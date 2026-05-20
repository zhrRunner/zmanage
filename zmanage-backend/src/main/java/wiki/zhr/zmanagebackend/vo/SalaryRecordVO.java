package wiki.zhr.zmanagebackend.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class SalaryRecordVO {
    private Long id;
    private Long banquetId;
    private Long employeeId;
    private String employeeName;
    private String position;
    private BigDecimal dailySalary;
    private Boolean isSettled;
    private LocalDateTime settledAt;
    private String remark;
    private LocalDate banquetDate;
    private LocalTime startTime;
    private String hostName;
    private String category;
}
