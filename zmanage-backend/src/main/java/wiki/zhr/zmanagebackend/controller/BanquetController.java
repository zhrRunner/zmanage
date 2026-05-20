package wiki.zhr.zmanagebackend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import wiki.zhr.zmanagebackend.dto.BanquetSaveRequest;
import wiki.zhr.zmanagebackend.entity.Banquet;
import wiki.zhr.zmanagebackend.service.BanquetService;
import wiki.zhr.zmanagebackend.vo.ApiResponse;
import wiki.zhr.zmanagebackend.vo.BanquetDetailVO;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/banquets")
@RequiredArgsConstructor
public class BanquetController {
    private final BanquetService banquetService;

    @GetMapping
    public ApiResponse<List<Banquet>> list(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                                           @RequestParam(required = false) String category,
                                           @RequestParam(required = false) String keyword) {
        return ApiResponse.ok(banquetService.list(startDate, endDate, category, keyword));
    }

    @GetMapping("/{id}")
    public ApiResponse<BanquetDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.ok(banquetService.detail(id));
    }

    @PostMapping
    public ApiResponse<BanquetDetailVO> create(@RequestBody BanquetSaveRequest request) {
        return ApiResponse.ok(banquetService.save(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<BanquetDetailVO> update(@PathVariable Long id, @RequestBody BanquetSaveRequest request) {
        request.setId(id);
        return ApiResponse.ok(banquetService.save(request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Long id) {
        banquetService.delete(id);
        return ApiResponse.ok(true);
    }
}
