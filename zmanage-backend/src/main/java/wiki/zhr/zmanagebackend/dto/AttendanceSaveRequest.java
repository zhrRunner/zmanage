package wiki.zhr.zmanagebackend.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class AttendanceSaveRequest {
    private Long id;
    private Long employeeId;
    private String employeeName;
    private String position;
    private BigDecimal dailySalary;
    private Boolean isSettled;
    private String remark;
}
