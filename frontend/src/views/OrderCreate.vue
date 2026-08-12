<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createOrder } from '@/api/order'
import { listAddresses } from '@/api/auth'

const route = useRoute()
const router = useRouter()

const q = route.query
const type = Number(q.type || 1)
const typeDesc = { 1: '门票', 2: '酒店', 3: '交通' }[type]
const supplierName = q.supplierName || ''
const skuName = q.skuName || ''
const price = Number(q.price || 0)
const defaultUseDate = q.useDate || ''

const form = reactive({
  quantity: 1,
  useDate: defaultUseDate,
  contactName: '',
  contactPhone: '',
  remark: '',
})

const addresses = ref([])
const submitting = ref(false)

const total = computed(() => price * form.quantity)

const loadAddresses = async () => {
  try {
    addresses.value = await listAddresses()
    const def = addresses.value.find((a) => a.isDefault === 1) || addresses.value[0]
    if (def) {
      form.contactName = def.receiver
      form.contactPhone = def.phone
    }
  } catch (e) {
    // 无地址时手动填写
  }
}

const useAddress = (a) => {
  form.contactName = a.receiver
  form.contactPhone = a.phone
}

const submit = async () => {
  if (!form.contactName || !/^1\d{10}$/.test(form.contactPhone || '')) {
    return ElMessage.warning('请填写正确的联系人姓名与手机号')
  }
  if (type === 2 && !form.useDate) {
    return ElMessage.warning('酒店订单必须选择入住日期')
  }
  submitting.value = true
  try {
    const order = await createOrder({
      type,
      supplierId: Number(q.supplierId),
      contactName: form.contactName,
      contactPhone: form.contactPhone,
      remark: form.remark || undefined,
      items: [{
        skuId: Number(q.skuId),
        quantity: form.quantity,
        useDate: type === 2 ? form.useDate : undefined,
      }],
    })
    ElMessage.success('下单成功，请尽快完成支付')
    router.push({ path: '/orders', query: { pay: order.id } })
  } finally {
    submitting.value = false
  }
}

onMounted(loadAddresses)
</script>

<template>
  <div class="jx-page">
    <div class="jx-page-head">
      <h2>确认订单</h2>
      <span class="step-tip">提交订单后 30 分钟内完成支付</span>
    </div>

    <div class="order-layout">
      <!-- 左栏：联系人信息 -->
      <div class="order-main">
        <div class="jx-card form-card">
          <div class="section-title">联系人信息</div>
          <div class="addr-row" v-if="addresses.length">
            <div
              v-for="a in addresses"
              :key="a.id"
              class="addr-chip"
              :class="{ active: form.contactPhone === a.phone }"
              @click="useAddress(a)"
            >
              <div class="addr-name">{{ a.receiver }} {{ a.phone }}</div>
              <div class="addr-text">{{ a.city }}{{ a.district }} {{ a.detail }}</div>
            </div>
          </div>
          <el-form label-width="90px" class="contact-form">
            <el-form-item label="联系人">
              <el-input v-model="form.contactName" placeholder="联系人姓名" />
            </el-form-item>
            <el-form-item label="联系电话">
              <el-input v-model="form.contactPhone" placeholder="手机号" />
            </el-form-item>
            <el-form-item v-if="type === 2" label="入住日期">
              <el-date-picker
                v-model="form.useDate"
                type="date"
                value-format="YYYY-MM-DD"
                :disabled-date="(d) => d.getTime() < Date.now()"
              />
            </el-form-item>
            <el-form-item label="购买数量">
              <el-input-number v-model="form.quantity" :min="1" :max="10" />
            </el-form-item>
            <el-form-item label="备注">
              <el-input v-model="form.remark" placeholder="选填" />
            </el-form-item>
          </el-form>
        </div>
      </div>

      <!-- 右栏：订单摘要 -->
      <div class="order-side">
        <div class="jx-card summary-card">
          <div class="section-title">订单摘要</div>
          <div class="summary-row">
            <span class="label">类型</span>
            <span class="value"><span class="jx-tag">{{ typeDesc }}</span></span>
          </div>
          <div class="summary-row">
            <span class="label">供应商</span>
            <span class="value ellipsis">{{ supplierName }}</span>
          </div>
          <div class="summary-row">
            <span class="label">商品</span>
            <span class="value ellipsis">{{ skuName }}</span>
          </div>
          <div class="summary-row">
            <span class="label">单价</span>
            <span class="value"><span class="jx-price">¥{{ price.toFixed(2) }}</span></span>
          </div>
          <div class="summary-row" v-if="type === 2">
            <span class="label">入住日期</span>
            <span class="value">{{ form.useDate || '-' }}</span>
          </div>
          <div class="summary-total">
            <span>应付总额</span>
            <span class="total"><span class="jx-price"><span class="unit">¥</span>{{ total.toFixed(2) }}</span></span>
          </div>
          <button class="submit-btn" :disabled="submitting" @click="submit">
            {{ submitting ? '提交中…' : '提交订单' }}
          </button>
          <div class="tip">支付为演示模式（模拟支付网关）</div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.step-tip {
  color: var(--jx-text-muted);
  font-size: 13px;
}

.order-layout {
  display: flex;
  gap: 16px;
  align-items: flex-start;
}

.order-main {
  flex: 1;
  min-width: 0;
}

.form-card {
  padding: 20px 24px;
}

.section-title {
  font-size: 17px;
  font-weight: 700;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--jx-border);
  margin-bottom: 16px;
}

.addr-row {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 14px;
}

.addr-chip {
  border: 1px solid var(--jx-border);
  border-radius: var(--jx-radius-sm);
  padding: 8px 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.addr-chip:hover {
  border-color: var(--jx-primary);
}

.addr-chip.active {
  border-color: var(--jx-primary);
  background: var(--el-color-primary-light-9);
}

.addr-name {
  font-weight: 600;
  font-size: 13px;
}

.addr-text {
  color: var(--jx-text-muted);
  font-size: 12px;
  margin-top: 2px;
}

.contact-form {
  max-width: 460px;
}

/* 摘要 */
.order-side {
  width: 320px;
  flex-shrink: 0;
  position: sticky;
  top: 76px;
}

.summary-card {
  padding: 20px;
  border: 1px solid var(--jx-border);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.summary-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  font-size: 14px;
}

.label {
  color: var(--jx-text-muted);
}

.value {
  max-width: 190px;
  text-align: right;
}

.ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.summary-total {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-top: 1px dashed var(--jx-border);
  margin-top: 6px;
  font-weight: 600;
}

.total {
  font-size: 22px;
}

.submit-btn {
  width: 100%;
  height: 46px;
  background: var(--jx-price);
  border: none;
  border-radius: 6px;
  color: #fff;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  transition: background 0.2s;
}

.submit-btn:hover:not(:disabled) {
  background: var(--jx-price-hover);
}

.submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.tip {
  text-align: center;
  color: var(--jx-text-muted);
  font-size: 12px;
  margin-top: 10px;
}

@media (max-width: 900px) {
  .order-layout {
    flex-direction: column;
  }
  .order-side {
    width: 100%;
    position: static;
  }
}
</style>
