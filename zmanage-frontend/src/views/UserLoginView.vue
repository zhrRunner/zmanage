<template>
  <div class="login-page">
    <form class="login-card" @submit.prevent="handleSubmit">
      <div class="login-logo">宴</div>
      <h1>zManage 员工管理系统</h1>
      <p>管理员登录</p>
      <label>账号</label>
      <input
        v-model.trim="form.username"
        autocomplete="username"
        placeholder="请输入管理员账号"
      />
      <label>密码</label>
      <input
        v-model="form.password"
        type="password"
        autocomplete="current-password"
        placeholder="请输入密码"
      />
      <button type="submit" :disabled="loading">
        {{ loading ? "登录中..." : "登录进入系统" }}
      </button>
      <div class="hint">默认账号：admin，密码：admin123</div>
      <div v-if="error" class="error">{{ error }}</div>
    </form>
  </div>
</template>

<script setup lang="ts">
import { reactive } from "vue";
import { ref } from "vue";
import { useRouter } from "vue-router";
import { api } from "@/services/api";

const form = reactive({
  username: "admin",
  password: "admin123",
});
const router = useRouter();
const loading = ref(false);
const error = ref("");

const handleSubmit = async () => {
  if (!form.username || !form.password) {
    error.value = "请输入账号和密码";
    return;
  }
  loading.value = true;
  error.value = "";
  try {
    const user = await api.login(form.username, form.password);
    localStorage.setItem("zmanage_user", JSON.stringify(user));
    await router.replace("/");
  } catch (e) {
    error.value = e instanceof Error ? e.message : "登录失败";
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 24px;
  background: linear-gradient(135deg, #eef6ff, #f8fbff 52%, #eef8f1);
}

.login-card {
  width: min(460px, 100%);
  padding: 32px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #ffffff;
  box-shadow: 0 18px 48px rgba(15, 23, 42, 0.1);
}

.login-logo {
  width: 64px;
  height: 64px;
  display: grid;
  place-items: center;
  margin-bottom: 18px;
  border-radius: 8px;
  background: #1677ff;
  color: #ffffff;
  font-size: 30px;
  font-weight: 700;
}

h1 {
  margin: 0;
  font-size: 30px;
}

p {
  margin: 8px 0 24px;
  color: #667085;
}

label {
  display: block;
  margin: 14px 0 6px;
  color: #475467;
}

button {
  width: 100%;
  margin-top: 22px;
}

.hint,
.error {
  margin-top: 14px;
  font-size: 15px;
}

.hint {
  color: #667085;
}

.error {
  color: #d92d20;
}
</style>
