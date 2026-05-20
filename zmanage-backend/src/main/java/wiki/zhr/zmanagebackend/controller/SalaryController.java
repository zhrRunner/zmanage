package wiki.zhr.zmanagebackend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import wiki.zhr.zmanagebackend.dto.SalaryFilterRequest;
import wiki.zhr.zmanagebackend.service.SalaryService;
import wiki.zhr.zmanagebackend.vo.ApiResponse;
import wiki.zhr.zmanagebackend.vo.SalaryRecordVO;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/salaries")
@RequiredArgsConstructor
public class SalaryController {
    private final SalaryService salaryService;

    @GetMapping("/unsettled")
    public ApiResponse<List<SalaryRecordVO>> unsettled(SalaryFilterRequest filter) {
        return ApiResponse.ok(salaryService.listUnsettled(filter));
    }

    @PostMapping("/{id}/settle")
    public ApiResponse<Boolean> settleOne(@PathVariable Long id) {
        salaryService.settleOne(id);
        return ApiResponse.ok(true);
    }

    @PostMapping("/settle/banquet/{banquetId}")
    public ApiResponse<Boolean> settleByBanquet(@PathVariable Long banquetId) {
        salaryService.settleByBanquet(banquetId);
        return ApiResponse.ok(true);
    }

    @PostMapping("/settle/employee/{employeeId}")
    public ApiResponse<Boolean> settleByEmployee(@PathVariable Long employeeId) {
        salaryService.settleByEmployee(employeeId);
        return ApiResponse.ok(true);
    }

    @PostMapping("/settle/date-range")
    public ApiResponse<Boolean> settleByDateRange(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        salaryService.settleByDateRange(startDate, endDate);
        return ApiResponse.ok(true);
    }
}
