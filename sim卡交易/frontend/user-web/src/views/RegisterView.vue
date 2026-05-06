<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()

const phone = ref('')
const smsCode = ref('')
const password = ref('')
const password2 = ref('')
const loading = ref(false)
const sending = ref(false)
const countdown = ref(0)

async function handleSendSms() {
  if (!/^1[3-9]\d{9}$/.test(phone.value)) {
    ElMessage.warning('请输入正确的手机号')
    return
  }
  sending.value = true
  try {
    await authStore.sendSms(phone.value)
    ElMessage.success('验证码已发送')
    countdown.value = 60
    const timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(timer)
      }
    }, 1000)
  } catch {
    // handled by interceptor
  } finally {
    sending.value = false
  }
}

async function handleRegister() {
  if (!phone.value || !smsCode.value || !password.value) {
    ElMessage.warning('请填写完整信息')
    return
  }
  if (password.value.length < 6) {
    ElMessage.warning('密码长度至少6位')
    return
  }
  if (password.value !== password2.value) {
    ElMessage.warning('两次密码输入不一致')
    return
  }
  loading.value = true
  try {
    await authStore.register(phone.value, password.value, smsCode.value)
    ElMessage.success('注册成功')
    router.push('/')
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="register-container">
    <el-card class="register-card">
      <h2 class="title">创建账号</h2>
      <p class="subtitle">注册SIM卡交易平台</p>
      <el-form @submit.prevent="handleRegister">
        <el-form-item>
          <el-input v-model="phone" placeholder="请输入手机号" size="large" maxlength="11" />
        </el-form-item>
        <el-form-item>
          <div class="sms-row">
            <el-input v-model="smsCode" placeholder="验证码" size="large" style="flex: 1" />
            <el-button :disabled="countdown > 0" :loading="sending" @click="handleSendSms" style="margin-left: 12px; min-width: 120px">
              {{ countdown > 0 ? `${countdown}秒后重试` : '发送验证码' }}
            </el-button>
          </div>
        </el-form-item>
        <el-form-item>
          <el-input v-model="password" type="password" placeholder="设置密码（至少6位）" size="large" show-password />
        </el-form-item>
        <el-form-item>
          <el-input v-model="password2" type="password" placeholder="确认密码" size="large" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" :loading="loading" native-type="submit" style="width: 100%">
            注册
          </el-button>
        </el-form-item>
      </el-form>
      <div class="links">
        <router-link to="/login">已有账号？立即登录</router-link>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 80vh;
}
.register-card {
  width: 420px;
}
.title {
  text-align: center;
  color: #409eff;
  margin-bottom: 4px;
}
.subtitle {
  text-align: center;
  color: #999;
  margin-bottom: 24px;
  font-size: 14px;
}
.sms-row {
  display: flex;
  width: 100%;
}
.links {
  text-align: center;
}
.links a {
  color: #409eff;
  text-decoration: none;
  font-size: 14px;
}
</style>
