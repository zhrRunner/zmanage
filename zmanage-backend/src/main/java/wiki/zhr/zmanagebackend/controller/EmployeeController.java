package wiki.zhr.zmanagebackend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import wiki.zhr.zmanagebackend.dto.EmployeeSaveRequest;
import wiki.zhr.zmanagebackend.entity.Employee;
import wiki.zhr.zmanagebackend.service.EmployeeService;
import wiki.zhr.zmanagebackend.vo.ApiResponse;
import wiki.zhr.zmanagebackend.vo.EmployeeDetailVO;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {
    private final EmployeeService employeeService;

    @GetMapping
    public ApiResponse<List<Employee>> list(@RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) String status) {
        return ApiResponse.ok(employeeService.list(keyword, status));
    }

    @GetMapping("/{id}")
    public ApiResponse<EmployeeDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.ok(employeeService.detail(id));
    }

    @PostMapping
    public ApiResponse<Employee> save(@RequestBody EmployeeSaveRequest request) {
        return ApiResponse.ok(employeeService.save(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<Employee> update(@PathVariable Long id, @RequestBody EmployeeSaveRequest request) {
        request.setId(id);
        return ApiResponse.ok(employeeService.save(request));
    }

    @PostMapping("/{id}/dismiss")
    public ApiResponse<Boolean> dismiss(@PathVariable Long id) {
        employeeService.dismiss(id);
        return ApiResponse.ok(true);
    }

    @PostMapping("/{id}/restore")
    public ApiResponse<Boolean> restore(@PathVariable Long id) {
        employeeService.restore(id);
        return ApiResponse.ok(true);
    }
}
