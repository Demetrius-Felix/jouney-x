<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageMyOrders, payOrder, cancelOrder, refundOrder } from '@/api/order'

const route = useRoute()
const router = useRouter()

const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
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
    const res = await pageMyOrders({
      page: page.value,
      pageSize,
      status: statusFilter.value || undefined,
    })
    list.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

const doPay = async (order) => {
  await ElMessageBox.confirm('确认支付 ¥' + Number(order.payAmount).toFixed(2) + '？', '模拟支付', {
    type: 'warning',
  })
  await payOrder(order.id)
  ElMessage.success('支付成功')
  load()
}

const doCancel = async (order) => {
  await ElMessageBox.confirm('确认取消该订单？库存将自动释放。', '取消订单', { type: 'warning' })
  await cancelOrder(order.id)
  ElMessage.success('订单已取消')
  load()
}

const doRefund = async (order) => {
  await ElMessageBox.confirm('确认退款？', '申请退款', { type: 'warning' })
  await refundOrder(order.id)
  ElMessage.success('退款成功')
  load()
}

onMounted(() => {
  if (route.query.pay) {
    setTimeout(async () => {
      const order = list.value.find((o) => String(o.id) === String(route.query.pay))
      if (order && order.status === 1) {
        await ElMessageBox.confirm('订单已创建，确认立即支付 ¥' + Number(order.payAmount).toFixed(2) + '？', '模拟支付', { type: 'warning' })
        await payOrder(order.id)
        ElMessage.success('支付成功')
        load()
      }
    }, 300)
  }
  load()
})
</script>

<template>
  <div class="jx-page">
    <div class="jx-page-head">
      <h2>我的订单</h2>
      <el-radio-group v-model="statusFilter" @change="page = 1; load()">
        <el-radio-button value="">全部</el-radio-button>
        <el-radio-button value="1">待支付</el-radio-button>
        <el-radio-button value="2">已支付</el-radio-button>
        <el-radio-button value="4">已取消</el-radio-button>
      </el-radio-group>
    </div>

    <div v-loading="loading">
      <el-empty v-if="!list.length" description="暂无订单，去发现精彩目的地吧～">
        <el-button type="primary" @click="router.push('/')">去逛逛</el-button>
      </el-empty>

      <div v-for="order in list" :key="order.id" class="order-card jx-card">
        <div class="order-head">
          <span class="order-type">{{ typeMap[order.type] }}</span>
          <span class="order-no">订单号 {{ order.orderNo }}</span>
          <span class="order-time">{{ order.createTime }}</span>
          <el-tag :type="statusMap[order.status]?.type" effect="dark" class="status">{{ statusMap[order.status]?.text }}</el-tag>
        </div>
        <div class="order-body">
          <div class="order-info">
            <div class="order-title">{{ order.title }}</div>
            <div class="order-supplier">{{ order.supplierName }}</div>
            <div class="order-details">
              <span v-for="d in order.details" :key="d.id" class="detail-tag">
                {{ d.skuName }} ×{{ d.quantity }}{{ d.useDate ? ' · ' + d.useDate : '' }}
              </span>
            </div>
          </div>
          <div class="order-side">
            <div class="order-amount">
              <span class="jx-price"><span class="unit">¥</span>{{ Number(order.payAmount).toFixed(2) }}</span>
            </div>
            <div class="order-actions">
              <el-button v-if="order.status === 1" type="primary" size="small" @click="doPay(order)">去支付</el-button>
              <el-button v-if="order.status === 1" size="small" @click="doCancel(order)">取消</el-button>
              <el-button v-if="order.status === 2" size="small" @click="doRefund(order)">退款</el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="jx-pager" v-if="total > pageSize">
      <el-pagination
        v-model:current-page="page"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        @current-change="load"
      />
    </div>
  </div>
</template>

<style scoped>
.order-card {
  border: 1px solid var(--jx-border);
  margin-bottom: 12px;
  overflow: hidden;
  transition: box-shadow 0.2s;
}

.order-card:hover {
  box-shadow: var(--jx-shadow-hover);
}

.order-head {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 10px 18px;
  background: #fafbfc;
  border-bottom: 1px solid var(--jx-border);
  font-size: 13px;
}

.order-type {
  font-weight: 700;
  color: var(--jx-primary);
}

.order-no {
  color: var(--jx-text-sub);
}

.order-time {
  flex: 1;
  color: var(--jx-text-muted);
}

.order-body {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 18px;
  gap: 16px;
}

.order-info {
  flex: 1;
  min-width: 0;
}

.order-title {
  font-size: 16px;
  font-weight: 700;
}

.order-supplier {
  color: var(--jx-text-muted);
  font-size: 13px;
  margin-top: 2px;
}

.order-details {
  margin-top: 8px;
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.detail-tag {
  font-size: 12px;
  color: var(--jx-text-sub);
  background: var(--jx-bg);
  border-radius: 3px;
  padding: 2px 8px;
}

.order-side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 8px;
  flex-shrink: 0;
}

.order-amount {
  font-size: 20px;
}

.order-actions {
  display: flex;
  gap: 6px;
}
</style>
