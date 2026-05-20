import { createRouter, createWebHistory } from "vue-router";
import { routes } from "@/router/routes";

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes,
});

router.beforeEach((to) => {
  const user = localStorage.getItem("zmanage_user");
  if (to.path !== "/login" && !user) {
    return "/login";
  }
  if (to.path === "/login" && user) {
    return "/";
  }
  return true;
});

export default router;
