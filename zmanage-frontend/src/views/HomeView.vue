<template>
  <section>
    <div class="page-header">
      <div>
        <h1>首页数据看板</h1>
        <p>今天和本月的家宴经营情况</p>
      </div>
      <div class="actions">
        <button @click="$router.push('/banquets')">新增家宴</button>
        <button class="secondary" @click="$router.push('/employees')">
          新增员工
        </button>
        <button class="success" @click="$router.push('/salaries')">
          查看未结算工资
        </button>
      </div>
    </div>

    <div class="stats-grid">
      <div class="card stat-card">
        <span>今日家宴数量</span><strong>{{ data.todayBanquetCount }}</strong>
      </div>
      <div class="card stat-card">
        <span>今日总桌数</span><strong>{{ data.todayTableCount }}</strong>
      </div>
      <div class="card stat-card">
        <span>今日总收入</span
        ><strong>{{ money(data.todayTotalIncome) }}</strong>
      </div>
      <div class="card stat-card">
        <span>今日工资支出</span
        ><strong>{{ money(data.todayWageExpense) }}</strong>
      </div>
      <div class="card stat-card">
        <span>今日净收入</span><strong>{{ money(data.todayNetIncome) }}</strong>
      </div>
      <div class="card stat-card">
        <span>本月总收入</span
        ><strong>{{ money(data.monthTotalIncome) }}</strong>
      </div>
      <div class="card stat-card">
        <span>本月工资支出</span
        ><strong>{{ money(data.monthWageExpense) }}</strong>
      </div>
      <div class="card stat-card">
        <span>本月净收入</span><strong>{{ money(data.monthNetIncome) }}</strong>
      </div>
      <div class="card stat-card">
        <span>本月派遣次数</span><strong>{{ data.monthDispatchCount }}</strong>
      </div>
      <div class="card stat-card">
        <span>未结算工资总额</span
        ><strong>{{ money(data.unsettledWageTotal) }}</strong>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive } from "vue";
import { api } from "@/services/api";
import type { Dashboard } from "@/types/business";

const data = reactive<Dashboard>({
  todayBanquetCount: 0,
  todayTableCount: 0,
  todayTotalIncome: 0,
  todayWageExpense: 0,
  todayNetIncome: 0,
  monthTotalIncome: 0,
  monthWageExpense: 0,
  monthNetIncome: 0,
  monthDispatchCount: 0,
  unsettledWageTotal: 0,
});

const money = (value: number) => `¥${Number(value || 0).toFixed(2)}`;

onMounted(async () => {
  Object.assign(data, await api.dashboard());
});
</script>
