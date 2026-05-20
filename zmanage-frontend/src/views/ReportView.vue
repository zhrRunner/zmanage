<template>
  <section>
    <div class="page-header">
      <h1>统计报表</h1>
      <div class="actions">
        <button class="secondary" @click="setToday">看日统计</button>
        <button class="secondary" @click="setMonth">看月统计</button>
        <button @click="load">查询</button>
      </div>
    </div>

    <div class="panel toolbar">
      <div class="field">
        <label>开始日期</label>
        <input v-model="filter.startDate" type="date" />
      </div>
      <div class="field">
        <label>结束日期</label>
        <input v-model="filter.endDate" type="date" />
      </div>
    </div>

    <div class="stats-grid">
      <div class="card stat-card">
        <span>家宴数量</span><strong>{{ stats.banquetCount }}</strong>
      </div>
      <div class="card stat-card">
        <span>派遣次数</span><strong>{{ stats.dispatchCount }}</strong>
      </div>
      <div class="card stat-card">
        <span>总桌数</span><strong>{{ stats.tableCount }}</strong>
      </div>
      <div class="card stat-card">
        <span>总收入</span><strong>{{ money(stats.totalIncome) }}</strong>
      </div>
      <div class="card stat-card">
        <span>工资支出</span><strong>{{ money(stats.wageExpense) }}</strong>
      </div>
      <div class="card stat-card">
        <span>其他支出</span><strong>{{ money(stats.otherExpense) }}</strong>
      </div>
      <div class="card stat-card">
        <span>净收入</span><strong>{{ money(stats.netIncome) }}</strong>
      </div>
      <div class="card stat-card">
        <span>未结算工资</span><strong>{{ money(stats.unsettledWage) }}</strong>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive } from "vue";
import { api } from "@/services/api";
import type { Stats } from "@/types/business";

const today = new Date().toISOString().slice(0, 10);
const filter = reactive({ startDate: today, endDate: today });
const stats = reactive<Stats>({
  banquetCount: 0,
  dispatchCount: 0,
  tableCount: 0,
  totalIncome: 0,
  wageExpense: 0,
  otherExpense: 0,
  netIncome: 0,
  unsettledWage: 0,
});

const money = (value: number) => `¥${Number(value || 0).toFixed(2)}`;
const load = async () =>
  Object.assign(stats, await api.stats(filter.startDate, filter.endDate));
const setToday = () => {
  filter.startDate = today;
  filter.endDate = today;
  load();
};
const setMonth = () => {
  const date = new Date();
  filter.startDate = `${date.getFullYear()}-${String(
    date.getMonth() + 1
  ).padStart(2, "0")}-01`;
  filter.endDate = new Date(date.getFullYear(), date.getMonth() + 1, 0)
    .toISOString()
    .slice(0, 10);
  load();
};

onMounted(load);
</script>
