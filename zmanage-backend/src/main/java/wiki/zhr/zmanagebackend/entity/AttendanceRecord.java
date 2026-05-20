package wiki.zhr.zmanagebackend.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AttendanceRecord {
    private Long id;
    private Long banquetId;
    private Long employeeId;
    private String employeeName;
    private String position;
    private BigDecimal dailySalary;
    private Boolean isSettled;
    private LocalDateTime settledAt;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
