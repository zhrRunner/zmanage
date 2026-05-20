<template>
  <section>
    <div class="page-header">
      <h1>家宴管理</h1>
      <button @click="openCreate">新增家宴</button>
    </div>

    <div class="panel toolbar">
      <div class="field">
        <label>开始日期</label><input v-model="filter.startDate" type="date" />
      </div>
      <div class="field">
        <label>结束日期</label><input v-model="filter.endDate" type="date" />
      </div>
      <div class="field">
        <label>类别</label
        ><select v-model="filter.category">
          <option value="">全部</option>
          <option v-for="c in categories" :key="c">{{ c }}</option>
        </select>
      </div>
      <div class="field">
        <label>东家/电话/地址</label
        ><input v-model.trim="filter.keyword" @keyup.enter="load" />
      </div>
      <button @click="load">查询</button>
    </div>

    <div class="panel table-wrap">
      <table>
        <thead>
          <tr>
            <th>日期</th>
            <th>开席</th>
            <th>东家</th>
            <th>类别</th>
            <th>桌数</th>
            <th>总收入</th>
            <th>收款</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in banquets" :key="item.id">
            <td>{{ item.banquetDate }}</td>
            <td>{{ item.startTime || "-" }}</td>
            <td>{{ item.hostName }}</td>
            <td>{{ item.category }}</td>
            <td>{{ item.tableCount }}</td>
            <td>{{ money(item.totalIncome) }}</td>
            <td>{{ item.paymentStatus }}</td>
            <td>{{ item.status }}</td>
            <td class="actions">
              <button class="secondary" @click="openEdit(item)">
                编辑/查看
              </button>
              <button class="success" @click="settleBanquet(item)">
                一键结算
              </button>
              <button class="danger" @click="remove(item)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-if="banquets.length === 0" class="empty">暂无家宴记录</div>
    </div>

    <div v-if="showForm" class="modal-mask">
      <form class="modal" @submit.prevent="save">
        <div class="page-header">
          <h2>{{ form.id ? "编辑家宴" : "新增家宴" }}</h2>
          <button type="button" class="secondary" @click="showForm = false">
            关闭
          </button>
        </div>
        <h3 class="section-title">家宴信息</h3>
        <div class="form-grid">
          <div class="field">
            <label>家宴日期</label
            ><input v-model="form.banquetDate" type="date" required />
          </div>
          <div class="field">
            <label>开席时间</label
            ><input v-model="form.startTime" type="time" />
          </div>
          <div class="field">
            <label>东家姓名</label
            ><input v-model.trim="form.hostName" required />
          </div>
          <div class="field">
            <label>联系电话</label><input v-model.trim="form.phone" />
          </div>
          <div class="field">
            <label>东家地址</label><input v-model.trim="form.address" />
          </div>
          <div class="field">
            <label>家宴类别</label
            ><select v-model="form.category">
              <option v-for="c in categories" :key="c">{{ c }}</option>
            </select>
          </div>
          <div class="field">
            <label>订购桌数</label
            ><input
              v-model.number="form.tableCount"
              type="number"
              min="0"
              @input="calcIncome"
            />
          </div>
          <div class="field">
            <label>每桌价格</label
            ><input
              v-model.number="form.pricePerTable"
              type="number"
              min="0"
              @input="calcIncome"
            />
          </div>
          <div class="field">
            <label>总收入</label
            ><input v-model.number="form.totalIncome" type="number" min="0" />
          </div>
          <div class="field">
            <label>收款状态</label
            ><select v-model="form.paymentStatus">
              <option>未收款</option>
              <option>部分收款</option>
              <option>已收款</option>
            </select>
          </div>
          <div class="field">
            <label>其他支出</label
            ><input v-model.number="form.otherExpense" type="number" min="0" />
          </div>
          <div class="field">
            <label>家宴状态</label
            ><select v-model="form.status">
              <option>未开始</option>
              <option>进行中</option>
              <option>已完成</option>
              <option>已取消</option>
            </select>
          </div>
          <div class="field" style="grid-column: 1 / -1">
            <label>备注</label><textarea v-model.trim="form.remark" />
          </div>
        </div>

        <div class="page-header" style="margin-top: 22px">
          <h3 class="section-title">出勤员工</h3>
          <button type="button" class="secondary" @click="addAttendance">
            添加出勤员工
          </button>
        </div>
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>员工</th>
                <th>职位</th>
                <th>当天工资</th>
                <th>是否结算</th>
                <th>备注</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(record, index) in attendances" :key="index">
                <td>
                  <select
                    v-model.number="record.employeeId"
                    @change="chooseEmployee(record)"
                  >
                    <option :value="undefined">请选择</option>
                    <option
                      v-for="employee in activeEmployees"
                      :key="employee.id"
                      :value="employee.id"
                    >
                      {{ employee.name }}
                    </option>
                  </select>
                </td>
                <td><input v-model.trim="record.position" /></td>
                <td>
                  <input
                    v-model.number="record.dailySalary"
                    type="number"
                    min="0"
                  />
                </td>
                <td>
                  <select v-model="record.isSettled">
                    <option :value="false">未结算</option>
                    <option :value="true">已结算</option>
                  </select>
                </td>
                <td><input v-model.trim="record.remark" /></td>
                <td>
                  <button
                    type="button"
                    class="danger"
                    @click="attendances.splice(index, 1)"
                  >
                    删除
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
          <div v-if="attendances.length === 0" class="empty">
            还没有选择出勤员工
          </div>
        </div>

        <div class="panel" style="margin-top: 16px">
          <strong>工资支出：{{ money(wageExpense) }}</strong>
          <strong style="margin-left: 24px"
            >预计净收入：{{
              money(
                Number(form.totalIncome || 0) -
                  wageExpense -
                  Number(form.otherExpense || 0)
              )
            }}</strong
          >
        </div>
        <div class="actions">
          <button type="submit">保存家宴</button>
          <button type="button" class="secondary" @click="showForm = false">
            取消
          </button>
        </div>
      </form>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import { api } from "@/services/api";
import type { AttendanceRecord, Banquet, Employee } from "@/types/business";

const categories = ["结婚", "喜酒", "满月", "生日", "乔迁", "白事", "其他"];
const banquets = ref<Banquet[]>([]);
const employees = ref<Employee[]>([]);
const showForm = ref(false);
const filter = reactive({
  startDate: "",
  endDate: "",
  category: "",
  keyword: "",
});
const blankBanquet = (): Banquet => ({
  banquetDate: new Date().toISOString().slice(0, 10),
  startTime: "",
  hostName: "",
  phone: "",
  address: "",
  category: "喜酒",
  tableCount: 0,
  pricePerTable: 0,
  totalIncome: 0,
  paymentStatus: "未收款",
  otherExpense: 0,
  status: "未开始",
  remark: "",
});
const form = reactive<Banquet>(blankBanquet());
const attendances = ref<AttendanceRecord[]>([]);
const activeEmployees = computed(() =>
  employees.value.filter((item) => item.status === "在职")
);
const wageExpense = computed(() =>
  attendances.value.reduce(
    (sum, item) => sum + Number(item.dailySalary || 0),
    0
  )
);

const money = (value: number) => `¥${Number(value || 0).toFixed(2)}`;
const load = async () => {
  banquets.value = await api.listBanquets(filter);
};
const loadEmployees = async () => {
  employees.value = await api.listEmployees();
};
const openCreate = () => {
  Object.assign(form, blankBanquet());
  attendances.value = [];
  showForm.value = true;
};
const openEdit = async (banquet: Banquet) => {
  const detail = await api.banquetDetail(banquet.id as number);
  Object.assign(form, detail.banquet);
  attendances.value = detail.attendances.map((item) => ({ ...item }));
  showForm.value = true;
};
const calcIncome = () => {
  form.totalIncome =
    Number(form.tableCount || 0) * Number(form.pricePerTable || 0);
};
const addAttendance = () => {
  attendances.value.push({
    employeeName: "",
    employeeId: undefined,
    position: "",
    dailySalary: 0,
    isSettled: false,
    remark: "",
  });
};
const chooseEmployee = (record: AttendanceRecord) => {
  const employee = employees.value.find(
    (item) => item.id === Number(record.employeeId)
  );
  if (!employee) return;
  record.employeeName = employee.name;
  record.position = employee.position;
  record.dailySalary = Number(employee.referenceSalary || 0);
};
const save = async () => {
  await api.saveBanquet({ ...form, attendances: attendances.value });
  showForm.value = false;
  await load();
};
const remove = async (banquet: Banquet) => {
  if (
    !banquet.id ||
    !confirm(
      `确定删除「${banquet.hostName}」这场家宴吗？删除后出勤记录也会删除。`
    )
  )
    return;
  await api.deleteBanquet(banquet.id);
  await load();
};
const settleBanquet = async (banquet: Banquet) => {
  if (
    !banquet.id ||
    !confirm(`确定一键结算「${banquet.hostName}」这场家宴的所有未结算工资吗？`)
  )
    return;
  await api.settleByBanquet(banquet.id);
  alert("已结算");
};

onMounted(async () => {
  await Promise.all([load(), loadEmployees()]);
});
</script>
