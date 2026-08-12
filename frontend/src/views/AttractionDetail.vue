<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getAttraction } from '@/api/business'
import FavoriteButton from '@/components/FavoriteButton.vue'
import ReviewPanel from '@/components/ReviewPanel.vue'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const detail = ref(null)
const loading = ref(true)
const selectedSku = ref(null)

const load = async () => {
  loading.value = true
  try {
    detail.value = await getAttraction(route.params.id)
    selectedSku.value = detail.value.skus?.[0] || null
  } finally {
    loading.value = false
  }
}

const buy = () => {
  if (!userStore.isLogin) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  if (!selectedSku.value) {
    return ElMessage.warning('请先选择票种')
  }
  router.push({
    path: '/order/create',
    query: {
      type: 1,
      supplierId: detail.value.id,
      supplierName: detail.value.name,
      skuId: selectedSku.value.id,
      skuName: selectedSku.value.name,
      price: selectedSku.value.price,
    },
  })
}

onMounted(load)
</script>

<template>
  <div class="jx-page detail-page" v-loading="loading">
    <!-- 面包屑 -->
    <div class="breadcrumb" v-if="detail">
      <router-link to="/">首页</router-link> /
      <router-link to="/">景点门票</router-link> /
      <span>{{ detail.name }}</span>
    </div>

    <template v-if="detail">
      <div class="detail-layout">
        <!-- 左栏 -->
        <div class="detail-main">
          <div class="gallery jx-img">
            <img v-if="detail.coverImage" :src="detail.coverImage" :alt="detail.name" @error="(e) => (e.target.closest('.jx-img').className += ' hidden')" />
            <template v-else>{{ detail.name?.charAt(0) }}</template>
          </div>

          <div class="jx-card intro-card">
            <div class="intro-head">
              <h1>{{ detail.name }}</h1>
              <div class="intro-tags">
                <span v-if="detail.level" class="jx-tag jx-tag-orange">{{ detail.level }}</span>
                <span v-if="detail.categoryName" class="jx-tag">{{ detail.categoryName }}</span>
              </div>
            </div>
            <div class="intro-meta">
              <span class="score-block">
                <span class="score-num">{{ detail.score }}</span>
                <span class="score-text">{{ detail.reviewCount }} 条评价</span>
              </span>
              <span class="meta-item">📍 {{ detail.city }} {{ detail.district }} {{ detail.address }}</span>
              <span class="meta-item" v-if="detail.openTime">🕐 {{ detail.openTime }} - {{ detail.closeTime }}</span>
              <span class="meta-item" v-if="detail.avgPlayHour">⏱ 建议游玩 {{ detail.avgPlayHour }} 小时</span>
            </div>
            <p class="intro-summary">{{ detail.summary }}</p>
          </div>

          <div class="jx-card section-card">
            <div class="section-title">门票信息</div>
            <el-radio-group v-model="selectedSku" class="sku-group">
              <el-radio v-for="sku in detail.skus" :key="sku.id" :value="sku" border class="sku-item">
                <div class="sku-name">{{ sku.name }}</div>
                <div class="sku-price"><span class="jx-price"><span class="unit">¥</span>{{ Number(sku.price).toFixed(2) }}</span></div>
                <div class="sku-stock">{{ sku.description || '票种说明' }} · 余票 {{ sku.stock }}</div>
              </el-radio>
            </el-radio-group>
          </div>

          <div class="jx-card section-card" v-if="detail.detail">
            <div class="section-title">景点介绍</div>
            <p class="detail-text">{{ detail.detail }}</p>
          </div>

          <div class="jx-card section-card">
            <div class="section-title">用户评价</div>
            <ReviewPanel :target-type="1" :target-id="detail.id" :target-name="detail.name" />
          </div>
        </div>

        <!-- 右栏：预订卡 -->
        <div class="detail-side">
          <div class="jx-card booking-card">
            <div class="booking-price" v-if="selectedSku">
              <span class="jx-price"><span class="unit">¥</span>{{ Number(selectedSku.price).toFixed(2) }}</span>
              <span class="from">/ 张 起</span>
            </div>
            <div class="booking-score">
              评分 <span class="jx-score">{{ detail.score }}</span> · {{ detail.reviewCount }} 评价
            </div>
            <div class="booking-row">
              <span class="row-label">票种</span>
              <span class="row-value">{{ selectedSku?.name || '请选择' }}</span>
            </div>
            <button class="booking-btn" @click="buy">立即预订</button>
            <FavoriteButton
              :target-type="1"
              :target-id="detail.id"
              :target-name="detail.name"
              :cover-image="detail.coverImage"
              class="booking-fav"
            />
            <div class="booking-tip">支付后自动出票 · 未支付 30 分钟自动取消</div>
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

/* 介绍卡 */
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

.intro-tags {
  display: flex;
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

.intro-summary {
  color: var(--jx-text-sub);
  line-height: 1.8;
  margin: 14px 0 0;
}

/* 区块卡 */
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

.sku-group {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.sku-item {
  width: 230px;
  height: 96px;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  justify-content: center;
  margin: 0 !important;
}

.sku-name {
  font-weight: 600;
}

.sku-price {
  margin: 4px 0;
  font-size: 18px;
}

.sku-stock {
  font-size: 12px;
  color: var(--jx-text-muted);
}

.detail-text {
  color: var(--jx-text-sub);
  line-height: 1.9;
  white-space: pre-wrap;
  margin: 0;
}

/* 右侧预订卡 */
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
