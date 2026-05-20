<template>
  <div id="app" :class="{ 'login-shell': route.path === '/login' }">
    <template v-if="route.path === '/login'">
      <router-view />
    </template>
    <template v-else>
      <aside class="side-menu">
        <div class="brand">
          <div class="brand-mark">宴</div>
          <div>
            <strong>zManage</strong>
            <span>家宴员工管理</span>
          </div>
        </div>
        <nav>
          <router-link to="/">首页</router-link>
          <router-link to="/banquets">家宴管理</router-link>
          <router-link to="/employees">员工管理</router-link>
          <router-link to="/salaries">工资结算</router-link>
          <router-link to="/reports">统计报表</router-link>
        </nav>
        <button class="logout" @click="logout">退出登录</button>
      </aside>
      <main class="main-content">
        <router-view />
      </main>
      <nav class="bottom-menu">
        <router-link to="/">首页</router-link>
        <router-link to="/banquets">家宴</router-link>
        <router-link to="/employees">员工</router-link>
        <router-link to="/salaries">工资</router-link>
        <router-link to="/reports">报表</router-link>
      </nav>
    </template>
  </div>
</template>

<script setup lang="ts">
import { useRoute } from "vue-router";
import { api } from "@/services/api";

const route = useRoute();

const logout = async () => {
  try {
    await api.logout();
  } finally {
    localStorage.removeItem("zmanage_user");
    location.href = "/login";
  }
};
</script>
