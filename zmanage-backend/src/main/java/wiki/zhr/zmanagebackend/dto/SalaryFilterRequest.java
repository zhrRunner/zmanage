package wiki.zhr.zmanagebackend.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class SalaryFilterRequest {
    private Long employeeId;
    private String category;
    private LocalDate startDate;
    private LocalDate endDate;
}
