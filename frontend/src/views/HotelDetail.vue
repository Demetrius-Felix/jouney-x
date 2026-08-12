<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getHotel } from '@/api/business'
import FavoriteButton from '@/components/FavoriteButton.vue'
import ReviewPanel from '@/components/ReviewPanel.vue'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const detail = ref(null)
const loading = ref(true)
const selectedRoom = ref(null)
const checkInDate = ref('')

const load = async () => {
  loading.value = true
  try {
    detail.value = await getHotel(route.params.id)
    selectedRoom.value = detail.value.roomTypes?.[0] || null
    checkInDate.value = new Date(Date.now() + 86400000).toISOString().slice(0, 10)
  } finally {
    loading.value = false
  }
}

const buy = () => {
  if (!userStore.isLogin) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  if (!selectedRoom.value) {
    return ElMessage.warning('请先选择房型')
  }
  if (!checkInDate.value) {
    return ElMessage.warning('请选择入住日期')
  }
  router.push({
    path: '/order/create',
    query: {
      type: 2,
      supplierId: detail.value.id,
      supplierName: detail.value.name,
      skuId: selectedRoom.value.id,
      skuName: selectedRoom.value.name,
      price: selectedRoom.value.price,
      useDate: checkInDate.value,
    },
  })
}

onMounted(load)
</script>

<template>
  <div class="jx-page detail-page" v-loading="loading">
    <div class="breadcrumb" v-if="detail">
      <router-link to="/">首页</router-link> /
      <router-link to="/">酒店</router-link> /
      <span>{{ detail.name }}</span>
    </div>

    <template v-if="detail">
      <div class="detail-layout">
        <div class="detail-main">
          <div class="gallery jx-img">
            <img v-if="detail.coverImage" :src="detail.coverImage" :alt="detail.name" @error="(e) => (e.target.closest('.jx-img').className += ' hidden')" />
            <template v-else>{{ detail.name?.charAt(0) }}</template>
          </div>

          <div class="jx-card intro-card">
            <div class="intro-head">
              <h1>{{ detail.name }}</h1>
              <span class="jx-tag jx-tag-orange">{{ '★'.repeat(detail.starLevel) }} {{ detail.starLevel }}星级</span>
            </div>
            <div class="intro-meta">
              <span class="score-block">
                <span class="score-num">{{ detail.score }}</span>
                <span class="score-text">{{ detail.reviewCount }} 条评价</span>
              </span>
              <span class="meta-item">📍 {{ detail.city }} {{ detail.district }} {{ detail.address }}</span>
              <span class="meta-item" v-if="detail.phone">☎ {{ detail.phone }}</span>
            </div>
            <div class="facilities" v-if="detail.facilities">
              <span v-for="f in detail.facilities.split(',')" :key="f" class="jx-tag">{{ f }}</span>
            </div>
            <p class="intro-summary">{{ detail.description }}</p>
          </div>

          <div class="jx-card section-card">
            <div class="section-title">房型与入住</div>
            <div class="room-select">
              <span class="select-label">入住日期</span>
              <el-date-picker
                v-model="checkInDate"
                type="date"
                value-format="YYYY-MM-DD"
                :disabled-date="(d) => d.getTime() < Date.now()"
              />
            </div>
            <div class="room-grid">
              <div
                v-for="room in detail.roomTypes"
                :key="room.id"
                class="room-item"
                :class="{ selected: selectedRoom?.id === room.id }"
                @click="selectedRoom = room"
              >
                <div class="room-name">{{ room.name }}</div>
                <div class="room-meta">{{ room.bedType }} · {{ room.area }}㎡ · 可住{{ room.capacity }}人 · {{ room.breakfast }}</div>
                <div class="room-price-row">
                  <span class="room-price"><span class="jx-price"><span class="unit">¥</span>{{ Number(room.price).toFixed(2) }}</span><span class="night">/晚</span></span>
                  <span class="room-stock">余{{ room.stock }}间</span>
                </div>
              </div>
            </div>
          </div>

          <div class="jx-card section-card">
            <div class="section-title">用户评价</div>
            <ReviewPanel :target-type="2" :target-id="detail.id" :target-name="detail.name" />
          </div>
        </div>

        <div class="detail-side">
          <div class="jx-card booking-card">
            <div class="booking-price" v-if="selectedRoom">
              <span class="jx-price"><span class="unit">¥</span>{{ Number(selectedRoom.price).toFixed(2) }}</span>
              <span class="from">/晚 起</span>
            </div>
            <div class="booking-score">
              评分 <span class="jx-score">{{ detail.score }}</span> · {{ detail.reviewCount }} 评价
            </div>
            <div class="booking-row">
              <span class="row-label">房型</span>
              <span class="row-value">{{ selectedRoom?.name || '请选择' }}</span>
            </div>
            <div class="booking-row">
              <span class="row-label">入住</span>
              <span class="row-value">{{ checkInDate || '-' }}</span>
            </div>
            <button class="booking-btn" @click="buy">立即预订</button>
            <FavoriteButton
              :target-type="2"
              :target-id="detail.id"
              :target-name="detail.name"
              :cover-image="detail.coverImage"
              class="booking-fav"
            />
            <div class="booking-tip">未支付订单 30 分钟自动取消并释放房间</div>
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

.gallery {
  width: 100%;
  height: 320px;
  border-radius: var(--jx-radius);
  margin-bottom: 16px;
}

.intro-card {
  padding: 20px 24px;
  margin-bottom: 16px;
}

.intro-head {
  display: flex;
  align-items: center;
  gap: 12px;
}

.intro-head h1 {
  margin: 0;
  font-size: 24px;
  font-weight: 800;
}

.intro-meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 20px;
  margin-top: 12px;
}

.score-block {
  display: flex;
  align-items: baseline;
  gap: 6px;
}

.score-num {
  font-size: 26px;
  font-weight: 800;
  color: var(--jx-price);
}

.score-text {
  color: var(--jx-text-muted);
  font-size: 13px;
}

.meta-item {
  color: var(--jx-text-sub);
  font-size: 13px;
}

.facilities {
  margin-top: 12px;
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.intro-summary {
  color: var(--jx-text-sub);
  line-height: 1.8;
  margin: 14px 0 0;
}

.section-card {
  padding: 20px 24px;
  margin-bottom: 16px;
}

.section-title {
  font-size: 18px;
  font-weight: 700;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--jx-border);
  margin-bottom: 16px;
}

.room-select {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}

.select-label {
  color: var(--jx-text-sub);
}

.room-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 12px;
}

.room-item {
  border: 1px solid var(--jx-border);
  border-radius: var(--jx-radius-sm);
  padding: 14px 16px;
  cursor: pointer;
  transition: all 0.2s;
}

.room-item:hover {
  border-color: var(--jx-primary);
}

.room-item.selected {
  border-color: var(--jx-primary);
  background: var(--el-color-primary-light-9);
  box-shadow: 0 0 0 1px var(--jx-primary) inset;
}

.room-name {
  font-weight: 700;
  font-size: 15px;
}

.room-meta {
  color: var(--jx-text-muted);
  font-size: 12px;
  margin: 6px 0;
}

.room-price-row {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-top: 4px;
}

.room-price {
  font-size: 18px;
}

.night {
  color: var(--jx-text-muted);
  font-size: 12px;
  margin-left: 2px;
}

.room-stock {
  color: var(--jx-text-muted);
  font-size: 12px;
}

/* 预订卡 */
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
}

.booking-score {
  color: var(--jx-text-sub);
  font-size: 13px;
  margin: 8px 0 14px;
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

.booking-fav {
  width: 100%;
  margin-top: 10px;
}

.booking-fav :deep(.el-button) {
  width: 100%;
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
}
</style>
