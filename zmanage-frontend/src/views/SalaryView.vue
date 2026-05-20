<template>
  <section>
    <div class="page-header">
      <h1>工资结算</h1>
      <div class="actions">
        <button class="success" @click="settleEmployee">按员工一键结算</button>
        <button class="success" @click="settleRange">按日期范围一键结算</button>
      </div>
    </div>

    <div class="panel toolbar">
      <div class="field">
        <label>员工</label>
        <select v-model="filter.employeeId">
          <option value="">全部员工</option>
          <option
            v-for="employee in employees"
            :key="employee.id"
            :value="employee.id"
          >
            {{ employee.name }}
          </option>
        </select>
      </div>
      <div class="field">
        <label>开始日期</label><input v-model="filter.startDate" type="date" />
      </div>
      <div class="field">
        <label>结束日期</label><input v-model="filter.endDate" type="date" />
      </div>
      <div class="field">
        <label>家宴类别</label
        ><select v-model="filter.category">
          <option value="">全部</option>
          <option v-for="c in categories" :key="c">{{ c }}</option>
        </select>
      </div>
      <button @click="load">查询未结算工资</button>
    </div>

    <div class="stats-grid" style="margin-bottom: 18px">
      <div class="card stat-card">
        <span>未结算条数</span><strong>{{ records.length }}</strong>
      </div>
      <div class="card stat-card">
        <span>未结算总额</span><strong>{{ money(total) }}</strong>
      </div>
    </div>

    <div class="panel table-wrap">
      <table>
        <thead>
          <tr>
            <th>日期</th>
            <th>东家</th>
            <th>类别</th>
            <th>员工</th>
            <th>职位</th>
            <th>工资</th>
            <th>备注</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in records" :key="item.id">
            <td>{{ item.banquetDate }}</td>
            <td>{{ item.hostName }}</td>
            <td>{{ item.category }}</td>
            <td>{{ item.employeeName }}</td>
            <td>{{ item.position }}</td>
            <td>{{ money(item.dailySalary) }}</td>
            <td>{{ item.remark || "-" }}</td>
            <td class="actions">
              <button class="success" @click="settleOne(item)">单条结算</button>
              <button class="secondary" @click="settleBanquet(item)">
                按本场结算
              </button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-if="records.length === 0" class="empty">暂无未结算工资</div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import { api } from "@/services/api";
import type { Employee, SalaryRecord } from "@/types/business";

const categories = ["结婚", "喜酒", "满月", "生日", "乔迁", "白事", "其他"];
const employees = ref<Employee[]>([]);
const records = ref<SalaryRecord[]>([]);
const filter = reactive<{
  employeeId: string | number;
  startDate: string;
  endDate: string;
  category: string;
}>({
  employeeId: "",
  startDate: "",
  endDate: "",
  category: "",
});
const total = computed(() =>
  records.value.reduce((sum, item) => sum + Number(item.dailySalary || 0), 0)
);

const money = (value: number) => `¥${Number(value || 0).toFixed(2)}`;
const load = async () => {
  records.value = await api.unsettledSalaries({
    employeeId: filter.employeeId || undefined,
    startDate: filter.startDate || undefined,
    endDate: filter.endDate || undefined,
    category: filter.category || undefined,
  });
};
const settleOne = async (record: SalaryRecord) => {
  if (!record.id || !confirm(`确定结算 ${record.employeeName} 的这条工资吗？`))
    return;
  await api.settleOne(record.id);
  await load();
};
const settleBanquet = async (record: SalaryRecord) => {
  if (
    !record.banquetId ||
    !confirm(`确定结算「${record.hostName}」这场家宴的所有未结算工资吗？`)
  )
    return;
  await api.settleByBanquet(record.banquetId);
  await load();
};
const settleEmployee = async () => {
  if (!filter.employeeId) {
    alert("请先选择员工");
    return;
  }
  if (!confirm("确定结算该员工所有未结算工资吗？")) return;
  await api.settleByEmployee(Number(filter.employeeId));
  await load();
};
const settleRange = async () => {
  if (!filter.startDate || !filter.endDate) {
    alert("请先选择开始和结束日期");
    return;
  }
  if (
    !confirm(
      `确定结算 ${filter.startDate} 至 ${filter.endDate} 的所有未结算工资吗？`
    )
  )
    return;
  await api.settleByDateRange(filter.startDate, filter.endDate);
  await load();
};

onMounted(async () => {
  employees.value = await api.listEmployees({ status: "在职" });
  await load();
});
</script>
