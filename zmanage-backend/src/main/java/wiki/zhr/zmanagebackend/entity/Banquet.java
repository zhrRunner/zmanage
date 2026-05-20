package wiki.zhr.zmanagebackend.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class Banquet {
    private Long id;
    private LocalDate banquetDate;
    private LocalTime startTime;
    private String hostName;
    private String phone;
    private String address;
    private String category;
    private Integer tableCount;
    private BigDecimal pricePerTable;
    private BigDecimal totalIncome;
    private String paymentStatus;
    private BigDecimal otherExpense;
    private String status;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
