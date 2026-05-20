package wiki.zhr.zmanagebackend.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class BanquetSaveRequest {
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
    private List<AttendanceSaveRequest> attendances = new ArrayList<>();
}
