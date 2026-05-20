package wiki.zhr.zmanagebackend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import wiki.zhr.zmanagebackend.dto.SalaryFilterRequest;
import wiki.zhr.zmanagebackend.mapper.AttendanceMapper;
import wiki.zhr.zmanagebackend.vo.SalaryRecordVO;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SalaryService {
    private final AttendanceMapper attendanceMapper;

    public List<SalaryRecordVO> listUnsettled(SalaryFilterRequest filter) {
        return attendanceMapper.listSalaryRecords(true, filter.getEmployeeId(), filter.getCategory(), filter.getStartDate(), filter.getEndDate());
    }

    public void settleOne(Long id) {
        attendanceMapper.settleOne(id);
    }

    public void settleByBanquet(Long banquetId) {
        attendanceMapper.settleByBanquet(banquetId);
    }

    public void settleByEmployee(Long employeeId) {
        attendanceMapper.settleByEmployee(employeeId);
    }

    public void settleByDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("请选择开始和结束日期");
        }
        attendanceMapper.settleByDateRange(startDate, endDate);
    }
}
