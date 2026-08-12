<script setup>
import { ref, onMounted } from 'vue'
import { adminPageUsers } from '@/api/admin'

const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const keyword = ref('')
const loading = ref(false)

const load = async () => {
  loading.value = true
  try {
    const res = await adminPageUsers({ page: page.value, pageSize, keyword: keyword.value || undefined })
    list.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<template>
  <div class="admin-section">
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索昵称" clearable style="width: 220px" @keyup.enter="page = 1; load()" />
      <el-button @click="page = 1; load()">查询</el-button>
    </div>

    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="用户" min-width="160">
        <template #default="{ row }">
          <div class="cell-title">{{ row.nickname }}</div>
          <div class="cell-sub">{{ row.city || '-' }}</div>
        </template>
      </el-table-column>
      <el-table-column prop="gender" label="性别" width="70">
        <template #default="{ row }">{{ ['未知', '男', '女'][row.gender] || '未知' }}</template>
      </el-table-column>
      <el-table-column prop="level" label="会员等级" width="90">
        <template #default="{ row }">
          <el-tag size="small" type="warning">Lv.{{ row.level }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="points" label="积分" width="90" />
      <el-table-column prop="createTime" label="注册时间" width="170" />
    </el-table>

    <el-pagination
      v-model:current-page="page"
      :page-size="pageSize"
      :total="total"
      layout="prev, pager, next, total"
      class="pager"
      @current-change="load"
    />
  </div>
</template>

<style scoped>
.admin-section {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
}
.toolbar {
  display: flex;
  gap: 10px;
  margin-bottom: 14px;
}
.cell-title {
  font-weight: 600;
}
.cell-sub {
  font-size: 12px;
  color: #909399;
}
.pager {
  margin-top: 14px;
  justify-content: flex-end;
}
</style>
