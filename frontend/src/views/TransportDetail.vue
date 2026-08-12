<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getTransport } from '@/api/business'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const detail = ref(null)
const loading = ref(true)
const selectedSeat = ref(null)

const load = async () => {
  loading.value = true
  try {
    detail.value = await getTransport(route.params.id)
    selectedSeat.value = detail.value.seats?.[0] || null
  } finally {
    loading.value = false
  }
}

const buy = () => {
  if (!userStore.isLogin) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  if (!selectedSeat.value) {
    return ElMessage.warning('请先选择舱位')
  }
  router.push({
    path: '/order/create',
    query: {
      type: 3,
      supplierId: detail.value.id,
      supplierName: `${detail.value.code} ${detail.value.fromCity}→${detail.value.toCity}`,
      skuId: selectedSeat.value.id,
      skuName: selectedSeat.value.seatType,
      price: selectedSeat.value.price,
    },
  })
}

onMounted(load)
</script>

<template>
  <div class="jx-page detail-page" v-loading="loading">
    <div class="breadcrumb" v-if="detail">
      <router-link to="/">首页</router-link> /
      <router-link to="/">交通出行</router-link> /
      <span>{{ detail.code }}</span>
    </div>

    <template v-if="detail">
      <div class="detail-layout">
        <div class="detail-main">
          <div class="jx-card trip-card">
            <div class="route">
              <div class="end">
                <div class="end-time">{{ detail.departTime?.slice(11, 16) }}</div>
                <div class="end-city">{{ detail.fromCity }}</div>
                <div class="end-station">{{ detail.fromStation }}</div>
              </div>
              <div class="middle">
                <div class="code">{{ detail.code }} · {{ detail.typeDesc }}</div>
                <div class="line">
                  <span class="dot"></span><span class="track"></span><span class="dot filled"></span>
                </div>
                <div class="duration">
                  全程 {{ Math.floor(detail.durationMin / 60) }}小时{{ detail.durationMin % 60 }}分
                </div>
              </div>
              <div class="end right">
                <div class="end-time">{{ detail.arriveTime?.slice(11, 16) }}</div>
                <div class="end-city">{{ detail.toCity }}</div>
                <div class="end-station">{{ detail.toStation }}</div>
              </div>
            </div>
            <div class="carrier">承运：{{ detail.carrier }}</div>
          </div>

          <div class="jx-card section-card">
            <div class="section-title">选择舱位</div>
            <div class="seat-grid">
              <div
                v-for="seat in detail.seats"
                :key="seat.id"
                class="seat-item"
                :class="{ selected: selectedSeat?.id === seat.id }"
                @click="selectedSeat = seat"
              >
                <div class="seat-type">{{ seat.seatType }}</div>
                <div class="seat-price"><span class="jx-price"><span class="unit">¥</span>{{ Number(seat.price).toFixed(2) }}</span></div>
                <div class="seat-stock" :class="{ low: seat.remainStock < 20 }">
                  {{ seat.remainStock > 0 ? `余票 ${seat.remainStock}` : '已售罄' }}
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="detail-side">
          <div class="jx-card booking-card">
            <div class="booking-price" v-if="selectedSeat">
              <span class="jx-price"><span class="unit">¥</span>{{ Number(selectedSeat.price).toFixed(2) }}</span>
              <span class="from">/ 人 起</span>
            </div>
            <div class="booking-row">
              <span class="row-label">班次</span>
              <span class="row-value">{{ detail.code }} {{ detail.fromCity }}→{{ detail.toCity }}</span>
            </div>
            <div class="booking-row">
              <span class="row-label">出发</span>
              <span class="row-value">{{ detail.departTime }}</span>
            </div>
            <div class="booking-row">
              <span class="row-label">舱位</span>
              <span class="row-value">{{ selectedSeat?.seatType || '请选择' }}</span>
            </div>
            <button class="booking-btn" @click="buy">立即预订</button>
            <div class="booking-tip">出行人信息将在下单时填写</div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<style scoped>
.breadcrumb {
  color: var(--jx-text-muted);
  font-size: 13px;
  margin-bottom: 12px;
}

.breadcrumb a {
  color: var(--jx-text-muted);
}

.breadcrumb a:hover {
  color: var(--jx-primary);
}

.detail-layout {
  display: flex;
  gap: 16px;
  align-items: flex-start;
}

.detail-main {
  flex: 1;
  min-width: 0;
}

.trip-card {
  padding: 28px 24px 20px;
  margin-bottom: 16px;
}

.route {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 40px;
}

.end {
  text-align: left;
  min-width: 140px;
}

.end.right {
  text-align: right;
}

.end-time {
  font-size: 30px;
  font-weight: 800;
}

.end-city {
  font-size: 18px;
  font-weight: 600;
  margin-top: 4px;
}

.end-station {
  color: var(--jx-text-muted);
  font-size: 12px;
  margin-top: 2px;
}

.middle {
  flex: 1;
  text-align: center;
  padding: 0 20px;
}

.code {
  color: var(--jx-primary);
  font-weight: 700;
  font-size: 14px;
}

.line {
  display: flex;
  align-items: center;
  margin: 10px 0;
}

.track {
  flex: 1;
  height: 2px;
  background: var(--jx-primary);
  opacity: 0.4;
  position: relative;
}

.track::before,
.track::after {
  content: '';
  position: absolute;
  top: -2px;
  width: 6px;
  height: 6px;
  background: var(--jx-primary);
  border-radius: 50%;
}

.track::before {
  left: 0;
}

.track::after {
  right: 0;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--jx-border);
}

.dot.filled {
  background: var(--jx-primary);
}

.duration {
  color: var(--jx-text-muted);
  font-size: 13px;
}

.carrier {
  text-align: center;
  color: var(--jx-text-muted);
  font-size: 13px;
  margin-top: 16px;
  padding-top: 14px;
  border-top: 1px dashed var(--jx-border);
}

.section-card {
  padding: 20px 24px;
}

.section-title {
  font-size: 18px;
  font-weight: 700;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--jx-border);
  margin-bottom: 16px;
}

.seat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 12px;
}

.seat-item {
  border: 1px solid var(--jx-border);
  border-radius: var(--jx-radius-sm);
  padding: 14px 16px;
  cursor: pointer;
  transition: all 0.2s;
}

.seat-item:hover {
  border-color: var(--jx-primary);
}

.seat-item.selected {
  border-color: var(--jx-primary);
  background: var(--el-color-primary-light-9);
  box-shadow: 0 0 0 1px var(--jx-primary) inset;
}

.seat-type {
  font-weight: 700;
  font-size: 15px;
}

.seat-price {
  font-size: 18px;
  margin: 6px 0;
}

.seat-stock {
  color: var(--jx-text-muted);
  font-size: 12px;
}

.seat-stock.low {
  color: var(--jx-price);
}

.detail-side {
  width: 300px;
  flex-shrink: 0;
  position: sticky;
  top: 76px;
}

.booking-card {
  padding: 20px;
  border: 1px solid var(--jx-border);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.booking-price {
  font-size: 28px;
  margin-bottom: 10px;
}

.booking-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-top: 1px dashed var(--jx-border);
  font-size: 14px;
}

.row-label {
  color: var(--jx-text-muted);
}

.row-value {
  color: var(--jx-text);
  font-weight: 600;
  max-width: 170px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.booking-btn {
  width: 100%;
  height: 46px;
  margin-top: 14px;
  background: var(--jx-price);
  border: none;
  border-radius: 6px;
  color: #fff;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  transition: background 0.2s;
}

.booking-btn:hover {
  background: var(--jx-price-hover);
}

.booking-tip {
  margin-top: 12px;
  color: var(--jx-text-muted);
  font-size: 12px;
  text-align: center;
}

@media (max-width: 900px) {
  .detail-layout {
    flex-direction: column;
  }
  .detail-side {
    width: 100%;
    position: static;
  }
  .route {
    padding: 0;
  }
}
</style>
