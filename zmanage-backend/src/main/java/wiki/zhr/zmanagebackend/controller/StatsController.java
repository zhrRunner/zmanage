package wiki.zhr.zmanagebackend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import wiki.zhr.zmanagebackend.service.StatsService;
import wiki.zhr.zmanagebackend.vo.ApiResponse;
import wiki.zhr.zmanagebackend.vo.DashboardVO;
import wiki.zhr.zmanagebackend.vo.StatsVO;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {
    private final StatsService statsService;

    @GetMapping("/dashboard")
    public ApiResponse<DashboardVO> dashboard() {
        return ApiResponse.ok(statsService.dashboard());
    }

    @GetMapping
    public ApiResponse<StatsVO> stats(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ApiResponse.ok(statsService.stats(startDate, endDate));
    }
}
