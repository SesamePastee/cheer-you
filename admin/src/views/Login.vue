<template>
  <div class="login-container">
    <div class="login-bg">
      <div class="circle c1"></div>
      <div class="circle c2"></div>
      <div class="circle c3"></div>
    </div>
    <div class="login-left">
      <div class="brand">
        <div class="brand-icon"></div>
        <h1 class="brand-title">青柚校园</h1>
        <p class="brand-desc">Cheer You，为你喝彩</p>
      </div>
      <div class="brand-features">
        <div class="feature-item">
          <span class="feature-dot"></span>
          <span>这里是属于大学生的自由天地：聊心事、晒日常、找搭子、吐真言。</span>
        </div>
        <div class="feature-item">
          <span class="feature-dot"></span>
          <span>不用很完美，不用很大声。</span>
        </div>
        <div class="feature-item">
          <span class="feature-dot"></span>
          <span>你的每一份热爱与迷茫，都值得被听见。</span>
        </div>
      </div>
    </div>
    <el-card class="login-card" shadow="never">
      <div class="login-header">
        <h2>管理员登录</h2>
        <p class="login-subtitle">请输入您的管理员账号</p>
      </div>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="0px" class="login-form">
        <el-form-item prop="phone">
          <el-input v-model="form.phone" placeholder="管理员手机号" size="large" class="login-input">
            <template #prefix><el-icon><User /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" size="large" class="login-input" show-password>
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleLogin" class="login-btn" size="large" :loading="loading">
            {{ loading ? '登录中...' : '登录 ' }}
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from "vue"
import { useRouter } from "vue-router"
import { ElMessage } from "element-plus"
import { User, Lock } from "@element-plus/icons-vue"
import { login } from "../api/admin"

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const form = reactive({ phone: "", password: "" })
const rules = {
  phone: [{ required: true, message: "请输入手机号", trigger: "blur" }],
  password: [{ required: true, message: "请输入密码", trigger: "blur" }],
}

const handleLogin = async () => {
  const valid = await formRef.value.validate().catch(() => {})
  if (!valid) return
  loading.value = true
  const res = await login(form)
  loading.value = false
  if (res.code === 200) {
    localStorage.setItem("token", res.data.token)
    localStorage.setItem("userInfo", JSON.stringify(res.data))
    ElMessage.success("登录成功")
    router.push("/dashboard")
  }
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f6fa 0%, #eef0f7 100%);
  position: relative;
  overflow: hidden;
  gap: 80px;
  padding: 40px;
}
.login-bg { position: absolute; inset: 0; pointer-events: none; }
.circle {
  position: absolute;
  border-radius: 50%;
}
.c1 {
  width: 500px; height: 500px;
  background: radial-gradient(circle, rgba(0,184,148,0.08), transparent 70%);
  top: -150px; right: -100px;
}
.c2 {
  width: 400px; height: 400px;
  background: radial-gradient(circle, rgba(85,239,196,0.06), transparent 70%);
  bottom: -100px; left: -80px;
}
.c3 {
  width: 200px; height: 200px;
  background: radial-gradient(circle, rgba(0,184,148,0.04), transparent 70%);
  bottom: 30%; right: 20%;
}

.login-left { position: relative; z-index: 1; }
.brand { margin-bottom: 48px; }
.brand-icon { font-size: 72px; margin-bottom: 16px; }

.brand-title {
  font-size: 36px;
  font-weight: 800;
  color: #222;
  margin: 0 0 8px;
  letter-spacing: 1px;
}
.brand-desc {
  color: #525252;
  font-size: 20px;
  margin: 0;
}
.brand-features { display: flex; flex-direction: column; gap: 20px; }
.feature-item {
  display: flex;
  align-items: center;
  gap: 14px;
  color: #555;
  font-size: 15px;
}
.feature-dot {
  width: 8px; height: 8px;
  border-radius: 50%;
  background: linear-gradient(135deg, #00b894, #55efc4);
  flex-shrink: 0;
}

.login-card {
  width: 400px;
  border-radius: 16px;
  position: relative;
  z-index: 1;
  padding: 16px 0;
}
.login-header { text-align: center; margin-bottom: 32px; }
.login-header h2 {
  margin: 0;
  font-size: 22px;
  color: #222;
  font-weight: 700;
}
.login-subtitle {
  margin: 6px 0 0;
  color: #bbb;
  font-size: 14px;
}
.login-form { padding: 0 8px; }
.login-input { border-radius: 10px; }
.login-input :deep(.el-input__wrapper) {
  border-radius: 10px;
  padding: 4px 16px;
  box-shadow: 0 0 0 1px #eee inset;
}
.login-input :deep(.el-input__wrapper):hover {
  box-shadow: 0 0 0 1px #55efc4 inset;
}
.login-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px rgba(0,184,148,0.2) inset;
}
.login-input :deep(.el-input__prefix) { color: #ccc; }
.login-btn {
  width: 100%;
  height: 48px;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 2px;
  background: linear-gradient(135deg, #00b894, #55efc4);
  border: none;
  margin-top: 8px;
}
.login-btn:hover { background: linear-gradient(135deg, #00a381, #44dbb5); }
.login-btn:active { transform: scale(0.98); }
</style>