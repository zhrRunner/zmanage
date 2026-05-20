package wiki.zhr.zmanagebackend.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class EmployeeSaveRequest {
    private Long id;
    private String name;
    private String gender;
    private String phone;
    private String address;
    private String position;
    private BigDecimal referenceSalary;
    private String status;
    private LocalDate hireDate;
    private LocalDate dismissDate;
    private String remark;
}
