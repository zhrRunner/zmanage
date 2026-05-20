import { RouteRecordRaw } from "vue-router";
import HomeView from "@/views/HomeView.vue";
import UserLoginView from "@/views/UserLoginView.vue";
import BanquetView from "@/views/BanquetView.vue";
import EmployeeView from "@/views/EmployeeView.vue";
import SalaryView from "@/views/SalaryView.vue";
import ReportView from "@/views/ReportView.vue";

export const routes: Array<RouteRecordRaw> = [
  {
    path: "/login",
    name: "登录",
    component: UserLoginView,
  },
  {
    path: "/",
    name: "首页",
    component: HomeView,
  },
  {
    path: "/banquets",
    name: "家宴管理",
    component: BanquetView,
  },
  {
    path: "/employees",
    name: "员工管理",
    component: EmployeeView,
  },
  {
    path: "/salaries",
    name: "工资结算",
    component: SalaryView,
  },
  {
    path: "/reports",
    name: "统计报表",
    component: ReportView,
  },
];
