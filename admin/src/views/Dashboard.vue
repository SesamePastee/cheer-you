<template>
  <div class="dashboard">
    <div class="welcome-card">
      <div class="welcome-left">
        <div class="welcome-icon">🍊</div>
        <div class="welcome-text">
          <h2>欢迎回来！</h2>
          <p>欢迎回来！CheerYou青柚校园管理系统</p>
        </div>
      </div>
      <div class="welcome-time">{{ currentTime }}</div>
    </div>
    <el-row :gutter="20" class="stats-row">
      <el-col :span="8" v-for="item in stats" :key="item.label">
        <el-card class="stat-card" shadow="never" body-style="padding:0">
          <div class="stat-body">
            <div class="stat-icon-wrap">
              <img :src="iconSrc(item.iconComp)" class="stat-icon-img" />
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ item.value }}</div>
              <div class="stat-label">{{ item.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from "vue"

const iconSrc = (name) => {
  const map = { User: "/static/用户.png", Document: "/static/动态.png", ChatDotSquare: "/static/评论.png" }
  return map[name] || ""
}
import { getDashboard } from "../api/admin"

const stats = ref([
  { label: "用户总数", value: 0, iconComp: "User", color: "#00b894", bg: "#e8f8f5" },
  { label: "动态总数", value: 0, iconComp: "Document", color: "#67c23a", bg: "#e8f8f5" },
  { label: "评论总数", value: 0, iconComp: "ChatDotSquare", color: "#e6a23c", bg: "#fef5e8" },
])

const currentTime = ref("")
const updateTime = () => {
  const now = new Date()
  const pad = n => String(n).padStart(2, "0")
  currentTime.value = `${now.getFullYear()}/${pad(now.getMonth()+1)}/${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`
}
let timer = null

onMounted(async () => {
  const res = await getDashboard()
  if (res.code === 200) {
    stats.value[0].value = res.data.userCount
    stats.value[1].value = res.data.postCount
    stats.value[2].value = res.data.commentCount
  }
  updateTime()
  timer = setInterval(updateTime, 1000)
})
onUnmounted(() => { if (timer) clearInterval(timer) })
</script>

<style scoped>
.welcome-card {
  background: linear-gradient(135deg, #00b894, #55efc4);
  border-radius: 16px;
  padding: 28px 36px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  color: #fff;
  box-shadow: 0 6px 24px rgba(0,184,148,0.2);
}
.welcome-left { display: flex; align-items: center; gap: 20px; }
.welcome-icon { font-size: 48px; filter: drop-shadow(0 2px 8px rgba(0,0,0,0.1)); }
.welcome-text h2 {
  margin: 0 0 4px;
  font-size: 20px;
  font-weight: 600;
}
.welcome-text p { margin: 0; opacity: 0.85; font-size: 13px; }
.welcome-time { font-size: 14px; opacity: 0.8; font-variant-numeric: tabular-nums; }

.stats-row { margin-top: 4px; }
.stat-card {
  border-radius: 14px;
  border: 1px solid #f0f0f0;
  transition: all 0.3s;
  cursor: default;
}
.stat-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.06);
}
.stat-body {
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 24px;
}
.stat-icon-wrap {
  width: 52px;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.stat-icon-img { width: 40px; height: 40px; object-fit: contain; }
.stat-info { }
.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #222;
  line-height: 1.2;
}
.stat-label {
  font-size: 13px;
  color: #aaa;
  margin-top: 4px;
}
</style>