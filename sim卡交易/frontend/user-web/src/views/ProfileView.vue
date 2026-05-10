<script setup lang="ts">
import { ref } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { updateProfile, submitKyc } from '@/api/auth'
import { ElMessage } from 'element-plus'

const auth = useAuthStore()
const user = auth.userInfo

const editing = ref(false)
const realName = ref(user?.realName || '')
const avatarUrl = ref(user?.avatarUrl || '')

const kycDialog = ref(false)
const kycRealName = ref('')
const kycIdCard = ref('')
const kycSubmitting = ref(false)

async function saveProfile() {
  try {
    const res = await updateProfile({ realName: realName.value, avatarUrl: avatarUrl.value || undefined })
    auth.userInfo = res.data.data
    localStorage.setItem('userInfo', JSON.stringify(res.data.data))
    editing.value = false
    ElMessage.success('保存成功')
  } catch {}
}

async function handleKycSubmit() {
  if (!kycRealName.value || !kycIdCard.value) {
    ElMessage.warning('请填写完整信息')
    return
  }
  kycSubmitting.value = true
  try {
    await submitKyc({ realName: kycRealName.value, idCardNumber: kycIdCard.value })
    ElMessage.success('实名认证提交成功，请等待审核')
    kycDialog.value = false
  } finally {
    kycSubmitting.value = false
  }
}
</script>

<template>
  <div class="profile-page">
    <h2>个人中心</h2>
    <div class="profile-card">
      <div class="avatar">
        <el-avatar :size="80" :src="user?.avatarUrl">
          {{ user?.realName?.charAt(0) || user?.phone?.slice(-4) }}
        </el-avatar>
      </div>
      <div class="info-list">
        <div class="info-item"><span>手机号</span><span>{{ user?.phone }}</span></div>
        <div class="info-item"><span>昵称</span><span>{{ user?.realName || '未设置' }}</span></div>
        <div class="info-item"><span>实名认证</span>
          <el-tag :type="user?.kycStatus === 'VERIFIED' ? 'success' : user?.kycStatus === 'PENDING' ? 'warning' : 'info'">
            {{ user?.kycStatus === 'VERIFIED' ? '已认证' : user?.kycStatus === 'PENDING' ? '审核中' : '未认证' }}
          </el-tag>
        </div>
        <div class="info-item"><span>注册时间</span><span>{{ user?.createdAt ? new Date(user.createdAt).toLocaleDateString('zh-CN') : '' }}</span></div>
      </div>
      <div class="actions">
        <el-button @click="editing = true">编辑资料</el-button>
        <el-button v-if="user?.kycStatus === 'UNVERIFIED'" type="primary" @click="kycDialog = true">实名认证</el-button>
        <el-button @click="auth.logout(); $router.push('/')">退出登录</el-button>
      </div>
    </div>

    <!-- Edit Dialog -->
    <el-dialog v-model="editing" title="编辑资料" width="400px">
      <el-form label-width="80px">
        <el-form-item label="昵称">
          <el-input v-model="realName" />
        </el-form-item>
        <el-form-item label="头像URL">
          <el-input v-model="avatarUrl" placeholder="可选，输入头像URL" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editing = false">取消</el-button>
        <el-button type="primary" @click="saveProfile">保存</el-button>
      </template>
    </el-dialog>

    <!-- KYC Dialog -->
    <el-dialog v-model="kycDialog" title="实名认证" width="420px">
      <el-form label-width="80px">
        <el-form-item label="真实姓名">
          <el-input v-model="kycRealName" placeholder="请输入身份证姓名" />
        </el-form-item>
        <el-form-item label="身份证号">
          <el-input v-model="kycIdCard" placeholder="请输入18位身份证号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="kycDialog = false">取消</el-button>
        <el-button type="primary" :loading="kycSubmitting" @click="handleKycSubmit">提交认证</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.profile-page { max-width: 600px; margin: 0 auto; padding: 20px; }
.profile-card { background: #fff; border-radius: 8px; border: 1px solid #eee; padding: 24px; }
.avatar { text-align: center; margin-bottom: 20px; }
.info-item { display: flex; justify-content: space-between; padding: 12px 0; border-bottom: 1px solid #f5f5f5; }
.info-item span:first-child { color: #999; }
.actions { margin-top: 20px; display: flex; gap: 10px; justify-content: center; }
</style>
