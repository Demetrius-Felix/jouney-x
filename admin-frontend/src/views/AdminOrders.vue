<script setup>
import { ref, onMounted } from 'vue'
import { adminPageOrders } from '@/api/admin'

const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const typeFilter = ref('')
const statusFilter = ref('')
const loading = ref(false)

const statusMap = {
  1: { text: '待支付', type: 'warning' },
  2: { text: '已支付', type: 'success' },
  3: { text: '已完成', type: 'info' },
  4: { text: '已取消', type: 'info' },
  5: { text: '已退款', type: 'danger' },
}
const typeMap = { 1: '门票', 2: '酒店', 3: '交通' }

const load = async () => {
  loading.value = true
  try {
    const res = await adminPageOrders({
      page: page.value,
      pageSize,
      type: typeFilter.value || undefined,
      status: statusFilter.value || undefined,
    })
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
      <el-select v-model="typeFilter" placeholder="订单类型" clearable style="width: 140px" @change="page = 1; load()">
        <el-option v-for="(name, key) in typeMap" :key="key" :label="name" :value="Number(key)" />
      </el-select>
      <el-select v-model="statusFilter" placeholder="订单状态" clearable style="width: 140px" @change="page = 1; load()">
        <el-option v-for="(v, key) in statusMap" :key="key" :label="v.text" :value="Number(key)" />
      </el-select>
    </div>

    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="orderNo" label="订单号" width="200" />
      <el-table-column label="用户ID" prop="userId" width="80" />
      <el-table-column label="类型" width="70">
        <template #default="{ row }">{{ typeMap[row.type] }}</template>
      </el-table-column>
      <el-table-column prop="title" label="商品" min-width="200" />
      <el-table-column prop="payAmount" label="金额" width="100">
        <template #default="{ row }">¥{{ Number(row.payAmount).toFixed(2) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="statusMap[row.status]?.type">{{ statusMap[row.status]?.text }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="contactName" label="联系人" width="100" />
      <el-table-column prop="contactPhone" label="电话" width="130" />
      <el-table-column prop="createTime" label="下单时间" width="170" />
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
.pager {
  margin-top: 14px;
  justify-content: flex-end;
}
</style>
