export interface ApiResponse<T> {
  code: number;
  message: string;
  data: T;
}

export interface Employee {
  id?: number;
  name: string;
  gender: string;
  phone?: string;
  address?: string;
  position: string;
  referenceSalary: number;
  status: string;
  hireDate?: string;
  dismissDate?: string;
  remark?: string;
}

export interface AttendanceRecord {
  id?: number;
  banquetId?: number;
  employeeId?: number;
  employeeName: string;
  position: string;
  dailySalary: number;
  isSettled: boolean;
  settledAt?: string;
  remark?: string;
}

export interface Banquet {
  id?: number;
  banquetDate: string;
  startTime?: string;
  hostName: string;
  phone?: string;
  address?: string;
  category: string;
  tableCount: number;
  pricePerTable: number;
  totalIncome: number;
  paymentStatus: string;
  otherExpense: number;
  status: string;
  remark?: string;
}

export interface BanquetDetail {
  banquet: Banquet;
  attendances: AttendanceRecord[];
  wageExpense: number;
  netIncome: number;
}

export interface SalaryRecord extends AttendanceRecord {
  banquetDate: string;
  startTime?: string;
  hostName: string;
  category: string;
}

export interface EmployeeDetail {
  employee: Employee;
  attendanceCount: number;
  totalWage: number;
  settledWage: number;
  unsettledWage: number;
  records: SalaryRecord[];
}

export interface Stats {
  banquetCount: number;
  dispatchCount: number;
  tableCount: number;
  totalIncome: number;
  wageExpense: number;
  otherExpense: number;
  netIncome: number;
  unsettledWage: number;
}

export interface Dashboard {
  todayBanquetCount: number;
  todayTableCount: number;
  todayTotalIncome: number;
  todayWageExpense: number;
  todayNetIncome: number;
  monthTotalIncome: number;
  monthWageExpense: number;
  monthNetIncome: number;
  monthDispatchCount: number;
  unsettledWageTotal: number;
}
