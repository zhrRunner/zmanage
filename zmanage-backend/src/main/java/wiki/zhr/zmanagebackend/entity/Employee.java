package wiki.zhr.zmanagebackend.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Employee {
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
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
