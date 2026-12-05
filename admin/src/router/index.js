import { createRouter, createWebHistory } from "vue-router"

const routes = [
  {
    path: "/login",
    name: "Login",
    component: () => import("../views/Login.vue"),
  },
  {
    path: "/",
    component: () => import("../views/Layout.vue"),
    redirect: "/dashboard",
    children: [
      {
        path: "dashboard",
        name: "Dashboard",
        component: () => import("../views/Dashboard.vue"),
        meta: { title: "仪表盘" },
      },
      {
        path: "users",
        name: "Users",
        component: () => import("../views/Users.vue"),
        meta: { title: "用户管理" },
      },
      {
        path: "posts",
        name: "Posts",
        component: () => import("../views/Posts.vue"),
        meta: { title: "动态管理" },
      },
      {
        path: "comments",
        name: "Comments",
        component: () => import("../views/Comments.vue"),
        meta: { title: "评论管理" },
      },
      {
        path: "categories",
        name: "Categories",
        component: () => import("../views/Categories.vue"),
        meta: { title: "板块管理" },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem("token")
  if (to.name !== "Login" && !token) {
    next({ name: "Login" })
  } else {
    next()
  }
})

export default router
