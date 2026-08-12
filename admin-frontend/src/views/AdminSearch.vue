<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminSyncSearch } from '@/api/admin'

const loading = ref(false)
const lastSync = ref('')

const sync = async (type) => {
  loading.value = true
  try {
    await adminSyncSearch(type)
    ElMessage.success(type ? `类型${type}索引同步完成` : '全量索引同步完成')
    lastSync.value = new Date().toLocaleString()
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="admin-section">
    <el-alert
      title="搜索索引说明"
      description="搜索服务自建索引表（search_doc），数据来源为景点/酒店/交通服务。可手动触发同步（全量或按类型），系统每日凌晨3点也会自动全量同步。"
      type="info"
      show-icon
      :closable="false"
    />
    <div class="sync-actions">
      <el-button type="primary" :loading="loading" @click="sync(null)">全量同步</el-button>
      <el-button :loading="loading" @click="sync(1)">同步景点</el-button>
      <el-button :loading="loading" @click="sync(2)">同步酒店</el-button>
      <el-button :loading="loading" @click="sync(3)">同步交通</el-button>
    </div>
    <div v-if="lastSync" class="last-time">上次手动同步：{{ lastSync }}</div>
  </div>
</template>

<style scoped>
.admin-section {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
}
.sync-actions {
  margin-top: 16px;
  display: flex;
  gap: 10px;
}
.last-time {
  margin-top: 12px;
  color: #909399;
  font-size: 13px;
}
</style>
