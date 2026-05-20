package wiki.zhr.zmanagebackend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import wiki.zhr.zmanagebackend.dto.EmployeeSaveRequest;
import wiki.zhr.zmanagebackend.entity.Employee;
import wiki.zhr.zmanagebackend.mapper.AttendanceMapper;
import wiki.zhr.zmanagebackend.mapper.EmployeeMapper;
import wiki.zhr.zmanagebackend.vo.EmployeeDetailVO;
import wiki.zhr.zmanagebackend.vo.SalaryRecordVO;
import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {
    private final EmployeeMapper employeeMapper;
    private final AttendanceMapper attendanceMapper;

    public List<Employee> list(String keyword, String status) {
        return employeeMapper.list(keyword, status);
    }

    public Employee save(EmployeeSaveRequest request) {
        Employee employee = toEntity(request);
        if (employee.getName() == null || employee.getName().isBlank()) {
            throw new IllegalArgumentException("请填写员工姓名");
        }
        if (employee.getPosition() == null || employee.getPosition().isBlank()) {
            throw new IllegalArgumentException("请选择职位");
        }
        if (employee.getGender() == null || employee.getGender().isBlank()) {
            employee.setGender("男");
        }
        if (employee.getStatus() == null || employee.getStatus().isBlank()) {
            employee.setStatus("在职");
        }
        if (employee.getReferenceSalary() == null) {
            employee.setReferenceSalary(BigDecimal.ZERO);
        }
        if (employee.getId() == null) {
            employeeMapper.insert(employee);
        } else {
            employeeMapper.update(employee);
        }
        return employeeMapper.findById(employee.getId());
    }

    public EmployeeDetailVO detail(Long id) {
        Employee employee = employeeMapper.findById(id);
        if (employee == null) {
            throw new IllegalArgumentException("员工不存在");
        }
        List<SalaryRecordVO> records = attendanceMapper.listSalaryRecords(false, id, null, null, null);
        EmployeeDetailVO vo = new EmployeeDetailVO();
        vo.setEmployee(employee);
        vo.setRecords(records);
        vo.setAttendanceCount(records.size());
        vo.setTotalWage(sum(records, null));
        vo.setSettledWage(sum(records, true));
        vo.setUnsettledWage(sum(records, false));
        return vo;
    }

    public void dismiss(Long id) {
        employeeMapper.dismiss(id);
    }

    public void restore(Long id) {
        employeeMapper.restore(id);
    }

    private BigDecimal sum(List<SalaryRecordVO> records, Boolean settled) {
        return records.stream()
                .filter(r -> settled == null || settled.equals(r.getIsSettled()))
                .map(SalaryRecordVO::getDailySalary)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Employee toEntity(EmployeeSaveRequest request) {
        Employee employee = new Employee();
        employee.setId(request.getId());
        employee.setName(request.getName());
        employee.setGender(request.getGender());
        employee.setPhone(request.getPhone());
        employee.setAddress(request.getAddress());
        employee.setPosition(request.getPosition());
        employee.setReferenceSalary(request.getReferenceSalary());
        employee.setStatus(request.getStatus());
        employee.setHireDate(request.getHireDate());
        employee.setDismissDate(request.getDismissDate());
        employee.setRemark(request.getRemark());
        return employee;
    }
}
