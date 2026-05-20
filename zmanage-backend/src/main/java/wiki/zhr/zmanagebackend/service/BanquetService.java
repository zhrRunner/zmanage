package wiki.zhr.zmanagebackend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import wiki.zhr.zmanagebackend.dto.AttendanceSaveRequest;
import wiki.zhr.zmanagebackend.dto.BanquetSaveRequest;
import wiki.zhr.zmanagebackend.entity.AttendanceRecord;
import wiki.zhr.zmanagebackend.entity.Banquet;
import wiki.zhr.zmanagebackend.entity.Employee;
import wiki.zhr.zmanagebackend.mapper.AttendanceMapper;
import wiki.zhr.zmanagebackend.mapper.BanquetMapper;
import wiki.zhr.zmanagebackend.mapper.EmployeeMapper;
import wiki.zhr.zmanagebackend.vo.BanquetDetailVO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BanquetService {
    private final BanquetMapper banquetMapper;
    private final AttendanceMapper attendanceMapper;
    private final EmployeeMapper employeeMapper;

    public List<Banquet> list(LocalDate startDate, LocalDate endDate, String category, String keyword) {
        return banquetMapper.list(startDate, endDate, category, keyword);
    }

    public BanquetDetailVO detail(Long id) {
        Banquet banquet = banquetMapper.findById(id);
        if (banquet == null) {
            throw new IllegalArgumentException("家宴不存在");
        }
        BanquetDetailVO vo = new BanquetDetailVO();
        vo.setBanquet(banquet);
        List<AttendanceRecord> records = attendanceMapper.findByBanquetId(id);
        vo.setAttendances(records);
        BigDecimal wage = records.stream().map(AttendanceRecord::getDailySalary).reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setWageExpense(wage);
        vo.setNetIncome(nvl(banquet.getTotalIncome()).subtract(wage).subtract(nvl(banquet.getOtherExpense())));
        return vo;
    }

    @Transactional
    public BanquetDetailVO save(BanquetSaveRequest request) {
        Banquet banquet = toEntity(request);
        if (banquet.getBanquetDate() == null) {
            throw new IllegalArgumentException("请选择家宴日期");
        }
        if (banquet.getHostName() == null || banquet.getHostName().isBlank()) {
            throw new IllegalArgumentException("请填写东家姓名");
        }
        normalizeMoney(banquet);
        if (banquet.getTotalIncome().compareTo(BigDecimal.ZERO) == 0) {
            banquet.setTotalIncome(banquet.getPricePerTable().multiply(BigDecimal.valueOf(banquet.getTableCount())));
        }
        if (banquet.getId() == null) {
            banquetMapper.insert(banquet);
        } else {
            banquetMapper.update(banquet);
            attendanceMapper.deleteByBanquetId(banquet.getId());
        }
        for (AttendanceSaveRequest item : request.getAttendances()) {
            saveAttendance(banquet.getId(), item);
        }
        return detail(banquet.getId());
    }

    @Transactional
    public void delete(Long id) {
        banquetMapper.delete(id);
    }

    private void saveAttendance(Long banquetId, AttendanceSaveRequest item) {
        AttendanceRecord record = new AttendanceRecord();
        record.setBanquetId(banquetId);
        record.setEmployeeId(item.getEmployeeId());
        if (item.getEmployeeId() != null) {
            Employee employee = employeeMapper.findById(item.getEmployeeId());
            if (employee != null) {
                record.setEmployeeName(employee.getName());
                record.setPosition(employee.getPosition());
                if (item.getDailySalary() == null) {
                    record.setDailySalary(employee.getReferenceSalary());
                }
            }
        }
        if (item.getEmployeeName() != null && !item.getEmployeeName().isBlank()) {
            record.setEmployeeName(item.getEmployeeName());
        }
        if (item.getPosition() != null && !item.getPosition().isBlank()) {
            record.setPosition(item.getPosition());
        }
        record.setDailySalary(item.getDailySalary() == null ? nvl(record.getDailySalary()) : item.getDailySalary());
        record.setIsSettled(Boolean.TRUE.equals(item.getIsSettled()));
        if (Boolean.TRUE.equals(record.getIsSettled())) {
            record.setSettledAt(LocalDateTime.now());
        }
        record.setRemark(item.getRemark());
        if (record.getEmployeeName() == null || record.getEmployeeName().isBlank()) {
            throw new IllegalArgumentException("出勤员工姓名不能为空");
        }
        attendanceMapper.insert(record);
    }

    private Banquet toEntity(BanquetSaveRequest request) {
        Banquet banquet = new Banquet();
        banquet.setId(request.getId());
        banquet.setBanquetDate(request.getBanquetDate());
        banquet.setStartTime(request.getStartTime());
        banquet.setHostName(request.getHostName());
        banquet.setPhone(request.getPhone());
        banquet.setAddress(request.getAddress());
        banquet.setCategory(request.getCategory());
        banquet.setTableCount(request.getTableCount());
        banquet.setPricePerTable(request.getPricePerTable());
        banquet.setTotalIncome(request.getTotalIncome());
        banquet.setPaymentStatus(request.getPaymentStatus());
        banquet.setOtherExpense(request.getOtherExpense());
        banquet.setStatus(request.getStatus());
        banquet.setRemark(request.getRemark());
        return banquet;
    }

    private void normalizeMoney(Banquet banquet) {
        if (banquet.getCategory() == null || banquet.getCategory().isBlank()) banquet.setCategory("其他");
        if (banquet.getPaymentStatus() == null || banquet.getPaymentStatus().isBlank()) banquet.setPaymentStatus("未收款");
        if (banquet.getStatus() == null || banquet.getStatus().isBlank()) banquet.setStatus("未开始");
        if (banquet.getTableCount() == null) banquet.setTableCount(0);
        if (banquet.getPricePerTable() == null) banquet.setPricePerTable(BigDecimal.ZERO);
        if (banquet.getTotalIncome() == null) banquet.setTotalIncome(BigDecimal.ZERO);
        if (banquet.getOtherExpense() == null) banquet.setOtherExpense(BigDecimal.ZERO);
    }

    private BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
