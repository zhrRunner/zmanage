<template>
  <section>
    <div class="page-header">
      <h1>员工管理</h1>
      <button @click="openCreate">新增员工</button>
    </div>

    <div class="panel toolbar">
      <div class="field">
        <label>姓名或电话</label>
        <input
          v-model="filter.keyword"
          placeholder="输入姓名或电话"
          @keyup.enter="load"
        />
      </div>
      <div class="field">
        <label>状态</label>
        <select v-model="filter.status">
          <option value="">全部</option>
          <option value="在职">在职</option>
          <option value="已辞退">已辞退</option>
        </select>
      </div>
      <button @click="load">查询</button>
    </div>

    <div class="panel table-wrap">
      <table>
        <thead>
          <tr>
            <th>姓名</th>
            <th>性别</th>
            <th>电话</th>
            <th>职位</th>
            <th>参考薪资</th>
            <th>状态</th>
            <th>入职日期</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in employees" :key="item.id">
            <td>{{ item.name }}</td>
            <td>{{ item.gender }}</td>
            <td>{{ item.phone || "-" }}</td>
            <td>{{ item.position }}</td>
            <td>{{ money(item.referenceSalary) }}</td>
            <td>
              <span
                class="badge"
                :class="{
                  green: item.status === '在职',
                  red: item.status === '已辞退',
                }"
                >{{ item.status }}</span
              >
            </td>
            <td>{{ item.hireDate || "-" }}</td>
            <td class="actions">
              <button class="secondary" @click="openEdit(item)">编辑</button>
              <button class="secondary" @click="openDetail(item)">详情</button>
              <button
                v-if="item.status === '在职'"
                class="danger"
                @click="dismiss(item)"
              >
                辞退
              </button>
              <button v-else class="success" @click="restore(item)">
                恢复
              </button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-if="employees.length === 0" class="empty">暂无员工</div>
    </div>

    <div v-if="showForm" class="modal-mask">
      <form class="modal" @submit.prevent="save">
        <h2>{{ form.id ? "编辑员工" : "新增员工" }}</h2>
        <div class="form-grid">
          <div class="field">
            <label>姓名</label><input v-model.trim="form.name" required />
          </div>
          <div class="field">
            <label>性别</label
            ><select v-model="form.gender">
              <option>男</option>
              <option>女</option>
            </select>
          </div>
          <div class="field">
            <label>电话</label><input v-model.trim="form.phone" />
          </div>
          <div class="field">
            <label>住址</label><input v-model.trim="form.address" />
          </div>
          <div class="field">
            <label>职位</label
            ><select v-model="form.position">
              <option>大工</option>
              <option>小工</option>
              <option>拖车</option>
            </select>
          </div>
          <div class="field">
            <label>参考薪资</label
            ><input
              v-model.number="form.referenceSalary"
              type="number"
              min="0"
            />
          </div>
          <div class="field">
            <label>状态</label
            ><select v-model="form.status">
              <option>在职</option>
              <option>已辞退</option>
            </select>
          </div>
          <div class="field">
            <label>入职日期</label><input v-model="form.hireDate" type="date" />
          </div>
          <div class="field">
            <label>辞退日期</label
            ><input v-model="form.dismissDate" type="date" />
          </div>
          <div class="field" style="grid-column: 1 / -1">
            <label>备注</label><textarea v-model.trim="form.remark" />
          </div>
        </div>
        <div class="actions" style="margin-top: 18px">
          <button type="submit">保存员工</button>
          <button type="button" class="secondary" @click="showForm = false">
            取消
          </button>
        </div>
      </form>
    </div>

    <div v-if="detail" class="modal-mask">
      <div class="modal">
        <div class="page-header">
          <h2>{{ detail.employee.name }} 出勤详情</h2>
          <button class="secondary" @click="detail = null">关闭</button>
        </div>
        <div class="stats-grid">
          <div class="card stat-card">
            <span>总出勤次数</span><strong>{{ detail.attendanceCount }}</strong>
          </div>
          <div class="card stat-card">
            <span>总工资</span><strong>{{ money(detail.totalWage) }}</strong>
          </div>
          <div class="card stat-card">
            <span>已结算工资</span
            ><strong>{{ money(detail.settledWage) }}</strong>
          </div>
          <div class="card stat-card">
            <span>未结算工资</span
            ><strong>{{ money(detail.unsettledWage) }}</strong>
          </div>
        </div>
        <div class="table-wrap" style="margin-top: 16px">
          <table>
            <thead>
              <tr>
                <th>日期</th>
                <th>东家</th>
                <th>类别</th>
                <th>职位</th>
                <th>工资</th>
                <th>状态</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="record in detail.records" :key="record.id">
                <td>{{ record.banquetDate }}</td>
                <td>{{ record.hostName }}</td>
                <td>{{ record.category }}</td>
                <td>{{ record.position }}</td>
                <td>{{ money(record.dailySalary) }}</td>
                <td>{{ record.isSettled ? "已结算" : "未结算" }}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { api } from "@/services/api";
import type { Employee, EmployeeDetail } from "@/types/business";

const employees = ref<Employee[]>([]);
const showForm = ref(false);
const detail = ref<EmployeeDetail | null>(null);
const filter = reactive({ keyword: "", status: "" });
const blank = (): Employee => ({
  name: "",
  gender: "男",
  phone: "",
  address: "",
  position: "小工",
  referenceSalary: 0,
  status: "在职",
  hireDate: new Date().toISOString().slice(0, 10),
  dismissDate: "",
  remark: "",
});
const form = reactive<Employee>(blank());

const money = (value: number) => `¥${Number(value || 0).toFixed(2)}`;
const load = async () => {
  employees.value = await api.listEmployees(filter);
};
const openCreate = () => {
  Object.assign(form, blank());
  showForm.value = true;
};
const openEdit = (employee: Employee) => {
  Object.assign(form, employee);
  showForm.value = true;
};
const save = async () => {
  await api.saveEmployee(form);
  showForm.value = false;
  await load();
};
const dismiss = async (employee: Employee) => {
  if (!employee.id || !confirm(`确定辞退员工「${employee.name}」吗？`)) return;
  await api.dismissEmployee(employee.id);
  await load();
};
const restore = async (employee: Employee) => {
  if (!employee.id || !confirm(`确定恢复聘用「${employee.name}」吗？`)) return;
  await api.restoreEmployee(employee.id);
  await load();
};
const openDetail = async (employee: Employee) => {
  if (employee.id) detail.value = await api.employeeDetail(employee.id);
};

onMounted(load);
</script>
