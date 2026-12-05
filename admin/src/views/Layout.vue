<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="layout-aside">
      <div class="aside-header">
        <span class="aside-logo" v-if="!isCollapse">🍊 青柚校园</span>
        <span class="aside-logo" v-else>🍊</span>
      </div>
      <el-menu
        :default-active="route.path"
        router
        :collapse="isCollapse"
        class="aside-menu"
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>仪表盘</span>
        </el-menu-item>
        <el-menu-item index="/users">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/posts">
          <el-icon><Document /></el-icon>
          <span>动态管理</span>
        </el-menu-item>
        <el-menu-item index="/comments">
          <el-icon><ChatDotSquare /></el-icon>
          <span>评论管理</span>
        </el-menu-item>
        <el-menu-item index="/categories">
          <el-icon><Collection /></el-icon>
          <span>板块管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="layout-header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse" size="18">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="›">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" icon="user" class="user-avatar" />
              <span class="user-name">{{ userInfo.nickname || "仪表盘" }}</span>
              <el-icon style="margin-left:4px;font-size:12px"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from "vue"
import { useRoute, useRouter } from "vue-router"
import {
  DataAnalysis, User, Document, ChatDotSquare, Collection,
  Fold, Expand, ArrowDown
} from "@element-plus/icons-vue"

const route = useRoute()
const router = useRouter()
const isCollapse = ref(false)
const userInfo = computed(() => JSON.parse(localStorage.getItem("userInfo") || "{}"))
const handleCommand = (cmd) => {
  if (cmd === "logout") {
    localStorage.removeItem("token")
    localStorage.removeItem("userInfo")
    router.push("/login")
  }
}
</script>

<style scoped>
.layout-container { height: 100vh; }
.layout-aside {
  background: #fff;
  transition: width 0.3s;
  overflow: hidden;
  border-right: 1px solid #f0f0f0;
  box-shadow: 2px 0 12px rgba(0,0,0,0.03);
}
.aside-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #00b894;
  font-size: 17px;
  font-weight: 700;
  border-bottom: 1px solid #f5f5f5;
  letter-spacing: 0.5px;
}
.aside-logo { white-space: nowrap; }

.aside-menu { border-right: none; }
.aside-menu:not(.el-menu--collapse) { width: 220px; }
.aside-menu .el-menu-item {
  margin: 4px 10px;
  border-radius: 8px;
  height: 42px;
  line-height: 42px;
  color: #555;
}
.aside-menu .el-menu-item:hover {
  background: #e8f8f5;
  color: #00b894;
}
.aside-menu .el-menu-item.is-active {
  background: linear-gradient(135deg, #00b894, #55efc4);
  color: #fff !important;
  font-weight: 500;
  box-shadow: 0 4px 12px rgba(0,184,148,0.25);
}
.aside-menu .el-menu-item.is-active .el-icon { color: #fff !important; }
.aside-menu .el-menu-item .el-icon { color: #999; }
.aside-menu .el-menu-item.is-active:hover { background: linear-gradient(135deg, #00b894, #55efc4); }

.layout-header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  border-bottom: 1px solid #f0f0f0;
  height: 60px;
}
.header-left { display: flex; align-items: center; gap: 16px; }
.collapse-btn {
  cursor: pointer;
  color: #999;
  padding: 4px;
  border-radius: 6px;
  transition: all 0.2s;
}
.collapse-btn:hover { color: #00b894; background: #e8f8f5; }
.header-right { display: flex; align-items: center; }
.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 4px 12px 4px 4px;
  border-radius: 20px;
  transition: background 0.2s;
}
.user-info:hover { background: #f5f5f5; }
.user-avatar { background: linear-gradient(135deg, #00b894, #55efc4); border: none; }
.user-name { color: #333; font-size: 14px; margin-left: 8px; }
.layout-main {
  background: #f5f6fa;
  padding: 24px;
  overflow-y: auto;
}

:deep(.el-breadcrumb) { font-size: 13px; }
:deep(.el-breadcrumb__inner) { color: #999; }
:deep(.el-breadcrumb__inner.is-link) { color: #555; }
:deep(.el-breadcrumb__inner.is-link:hover) { color: #00b894; }
:deep(.el-breadcrumb__separator) { color: #ddd; font-weight: 300; }
</style>