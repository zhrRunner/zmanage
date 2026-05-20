import axios from "axios";
import type {
  ApiResponse,
  Banquet,
  BanquetDetail,
  Dashboard,
  Employee,
  EmployeeDetail,
  SalaryRecord,
  Stats,
} from "@/types/business";

async function unwrap<T>(
  promise: Promise<{ data: ApiResponse<T> }>
): Promise<T> {
  const response = await promise;
  if (response.data.code !== 0) {
    throw new Error(response.data.message || "请求失败");
  }
  return response.data.data;
}

export const api = {
  login: (username: string, password: string) =>
    unwrap(axios.post("/api/auth/login", { username, password })),
  logout: () => unwrap<boolean>(axios.post("/api/auth/logout")),
  dashboard: () => unwrap<Dashboard>(axios.get("/api/stats/dashboard")),
  stats: (startDate: string, endDate: string) =>
    unwrap<Stats>(axios.get("/api/stats", { params: { startDate, endDate } })),
  listEmployees: (params?: Record<string, string>) =>
    unwrap<Employee[]>(axios.get("/api/employees", { params })),
  saveEmployee: (employee: Employee) => {
    if (employee.id)
      return unwrap<Employee>(
        axios.put(`/api/employees/${employee.id}`, employee)
      );
    return unwrap<Employee>(axios.post("/api/employees", employee));
  },
  dismissEmployee: (id: number) =>
    unwrap<boolean>(axios.post(`/api/employees/${id}/dismiss`)),
  restoreEmployee: (id: number) =>
    unwrap<boolean>(axios.post(`/api/employees/${id}/restore`)),
  employeeDetail: (id: number) =>
    unwrap<EmployeeDetail>(axios.get(`/api/employees/${id}`)),
  listBanquets: (params?: Record<string, string>) =>
    unwrap<Banquet[]>(axios.get("/api/banquets", { params })),
  banquetDetail: (id: number) =>
    unwrap<BanquetDetail>(axios.get(`/api/banquets/${id}`)),
  saveBanquet: (
    payload: { id?: number; attendances: unknown[] } & Partial<Banquet>
  ) => {
    if (payload.id)
      return unwrap<BanquetDetail>(
        axios.put(`/api/banquets/${payload.id}`, payload)
      );
    return unwrap<BanquetDetail>(axios.post("/api/banquets", payload));
  },
  deleteBanquet: (id: number) =>
    unwrap<boolean>(axios.delete(`/api/banquets/${id}`)),
  unsettledSalaries: (params?: Record<string, string | number | undefined>) =>
    unwrap<SalaryRecord[]>(axios.get("/api/salaries/unsettled", { params })),
  settleOne: (id: number) =>
    unwrap<boolean>(axios.post(`/api/salaries/${id}/settle`)),
  settleByBanquet: (id: number) =>
    unwrap<boolean>(axios.post(`/api/salaries/settle/banquet/${id}`)),
  settleByEmployee: (id: number) =>
    unwrap<boolean>(axios.post(`/api/salaries/settle/employee/${id}`)),
  settleByDateRange: (startDate: string, endDate: string) =>
    unwrap<boolean>(
      axios.post("/api/salaries/settle/date-range", null, {
        params: { startDate, endDate },
      })
    ),
};
