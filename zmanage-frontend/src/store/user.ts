import { StoreOptions } from "vuex";

export default {
  namespaced: true,
  state: () => ({
    loginUser: {
      userName: "未登录",
    },
  }),
  actions: {
    async getLoginUser() {
      return null;
    },
  },
  mutations: {
    updateUser(state, payload: unknown) {
      state.loginUser = payload;
    },
  },
} as StoreOptions<{ loginUser: unknown }>;
