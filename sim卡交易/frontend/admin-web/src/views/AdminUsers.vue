<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getUsers, updateUserStatus, reviewKyc as reviewKycApi, type AdminUser } from '@/api/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const users = ref<AdminUser[]>([])
const total = ref(0)
const page = ref(1)
const loading = ref(false)
const keyword = ref('')

onMounted(() => fetchUsers())

async function fetchUsers() {
  loading.value = true
  try {
    const res = await getUsers({ page: page.value, size: 10, keyword: keyword.value || undefined })
    users.value = res.data.data.items
    total.value = res.data.data.total
  } finally { loading.value = false }
}

function toggleStatus(user: AdminUser) {
  const newStatus = user.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
  const action = newStatus === 'ACTIVE' ? '启用' : '禁用'
  ElMessageBox.confirm(`确定要${action}用户 ${user.phone} 吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await updateUserStatus(user.id, newStatus)
      ElMessage.success(`${action}成功`)
      fetchUsers()
    }).catch(() => {})
}

function handleKycReview(user: AdminUser, decision: string) {
  const label = decision === 'APPROVED' ? '通过' : '驳回'
  ElMessageBox.confirm(`确定${label}该用户的实名认证吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await reviewKycApi(user.id, decision)
      ElMessage.success(`实名认证已${label}`)
      fetchUsers()
    }).catch(() => {})
}

function formatKycStatus(status: string) {
  const map: Record<string, string> = {
    UNVERIFIED: '未认证', PENDING: '审核中', VERIFIED: '已认证', REJECTED: '已驳回'
  }
  return map[status] || status
}

function search() {
  page.value = 1
  fetchUsers()
}
</script>

<template>
  <div class="users-page">
    <h2>用户管理</h2>
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索手机号" style="width: 200px" clearable @clear="search()" @keyup.enter="search" />
      <el-button type="primary" @click="search">搜索</el-button>
    </div>
    <el-table v-loading="loading" :data="users" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="phone" label="手机号" width="140" />
      <el-table-column prop="realName" label="昵称" />
      <el-table-column label="实名状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.kycStatus === 'VERIFIED' ? 'success' : row.kycStatus === 'PENDING' ? 'warning' : 'info'" size="small">
            {{ formatKycStatus(row.kycStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'danger'" size="small">
            {{ row.status === 'ACTIVE' ? '正常' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="注册时间" width="180">
        <template #default="{ row }">{{ new Date(row.createdAt).toLocaleString('zh-CN') }}</template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button size="small" :type="row.status === 'ACTIVE' ? 'danger' : 'success'" @click="toggleStatus(row)">
            {{ row.status === 'ACTIVE' ? '禁用' : '启用' }}
          </el-button>
          <template v-if="row.kycStatus === 'PENDING'">
            <el-button size="small" type="success" @click="handleKycReview(row, 'APPROVED')">通过</el-button>
            <el-button size="small" type="danger" @click="handleKycReview(row, 'REJECTED')">驳回</el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      v-if="total > 10"
      v-model:current-page="page" :total="total" :page-size="10"
      layout="prev, pager, next" @current-change="fetchUsers"
      style="justify-content: center; margin-top: 20px"
    />
  </div>
</template>

<style scoped>
.users-page h2 { margin-bottom: 16px; }
.toolbar { display: flex; gap: 10px; margin-bottom: 16px; }
</style>
