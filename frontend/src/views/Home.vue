<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { searchAll, hotWords, suggestSearch, pageAttractions, pageHotels, pageTransports } from '@/api/business'

const router = useRouter()

const keyword = ref('')
const activeType = ref(1)
const city = ref('')
const cities = ['北京', '上海', '杭州', '成都', '广州', '西安', '张家界']
const page = ref(1)
const pageSize = 10
const total = ref(0)
const list = ref([])
const loading = ref(false)
const hotList = ref([])
const suggestions = ref([])

const typeTabs = [
  { key: 1, label: '景点门票', icon: '🏞' },
  { key: 2, label: '酒店', icon: '🏨' },
  { key: 3, label: '交通出行', icon: '✈' },
]

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      page: page.value,
      pageSize,
      city: city.value || undefined,
    }
    if (keyword.value) {
      params.q = keyword.value
      params.type = activeType.value
      const res = await searchAll(params)
      total.value = res.total
      list.value = res.list
    } else if (activeType.value === 1) {
      const res = await pageAttractions({ ...params, sortBy: 'score' })
      total.value = res.total
      list.value = res.list.map((a) => ({
        id: a.id, refId: a.id, title: a.name,
        subTitle: `${a.city} ${a.district || ''} · ${a.level || ''} · ${a.summary || ''}`,
        coverImage: a.coverImage, price: a.minPrice, score: a.score,
        reviewCount: a.reviewCount, tags: [a.level, a.categoryName].filter(Boolean),
        location: `${a.city} ${a.district || ''}`,
      }))
    } else if (activeType.value === 2) {
      const res = await pageHotels({ ...params, sortBy: 'score' })
      total.value = res.total
      list.value = res.list.map((h) => ({
        id: h.id, refId: h.id, title: h.name,
        subTitle: `${h.city} ${h.district || ''} · ${h.starLevel}星 · ${h.description || ''}`,
        coverImage: h.coverImage, price: h.minPrice, score: h.score,
        reviewCount: h.reviewCount, tags: [`${h.starLevel}星`],
        location: `${h.city} ${h.district || ''}`,
      }))
    } else {
      const res = await pageTransports({ ...params, sortBy: 'departTime' })
      total.value = res.total
      list.value = res.list.map((t) => ({
        id: t.id, refId: t.id,
        title: `${t.code} ${t.fromCity} → ${t.toCity}`,
        subTitle: `${t.carrier || ''} · ${t.departTime?.slice(5, 16)} 出发 · ${t.fromStation || ''} → ${t.toStation || ''}`,
        coverImage: null, price: t.minPrice, score: 0, reviewCount: 0,
        tags: [t.typeDesc], location: `${t.fromCity} → ${t.toCity}`,
      }))
    }
  } finally {
    loading.value = false
  }
}

const goDetail = (item) => {
  const map = { 1: '/attractions/', 2: '/hotels/', 3: '/transports/' }
  router.push(`${map[activeType.value]}${item.refId ?? item.id}`)
}

const doSuggest = async () => {
  if (!keyword.value) {
    suggestions.value = []
    return
  }
  const res = await suggestSearch(keyword.value, 8)
  suggestions.value = res || []
}

const pickSuggestion = (word) => {
  keyword.value = word
  suggestions.value = []
  page.value = 1
  loadData()
}

const selectType = (type) => {
  activeType.value = type
  page.value = 1
  loadData()
}

const switchCity = (c) => {
  city.value = c === city.value ? '' : c
  page.value = 1
  loadData()
}

const doSearch = () => {
  suggestions.value = []
  page.value = 1
  loadData()
}

watch(keyword, doSuggest)

onMounted(async () => {
  loadData()
  hotList.value = (await hotWords()) || []
})
</script>

<template>
  <div class="home">
    <!-- Hero 搜索区 -->
    <div class="hero">
      <div class="hero-inner">
        <div class="hero-slogan">
          <h1>发现世界的下一站</h1>
          <p>门票 · 酒店 · 交通 · 行程规划，一站式智能出行服务</p>
        </div>
        <div class="search-card">
          <div class="search-tabs">
            <div
              v-for="t in typeTabs"
              :key="t.key"
              class="search-tab"
              :class="{ active: activeType === t.key }"
              @click="selectType(t.key)"
            >
              <span class="tab-icon">{{ t.icon }}</span>
              {{ t.label }}
            </div>
          </div>
          <div class="search-body">
            <el-autocomplete
              v-model="keyword"
              :fetch-suggestions="() => suggestions.map((s) => ({ value: s }))"
              placeholder="搜索景点、酒店、航班 / 车次…"
              clearable
              class="search-input"
              @select="(item) => pickSuggestion(item.value)"
              @keyup.enter="doSearch"
            />
            <el-select v-model="city" placeholder="全部城市" clearable class="search-city">
              <el-option v-for="c in cities" :key="c" :label="c" :value="c" />
            </el-select>
            <button class="search-btn" @click="doSearch">
              <el-icon><Search /></el-icon> 搜索
            </button>
          </div>
          <div class="hot-words" v-if="hotList.length">
            <span class="hot-label">热门搜索</span>
            <a
              v-for="w in hotList.slice(0, 8)"
              :key="w.word"
              class="hot-word"
              @click="pickSuggestion(w.word)"
            >{{ w.word }}</a>
          </div>
        </div>
      </div>
    </div>

    <!-- 内容区 -->
    <div class="jx-page">
      <div class="filter-bar">
        <div class="city-chips">
          <span class="filter-label">目的地</span>
          <a
            v-for="c in cities"
            :key="c"
            class="city-chip"
            :class="{ active: city === c }"
            @click="switchCity(c)"
          >{{ c }}</a>
          <a class="city-chip all" :class="{ active: !city }" @click="switchCity(city)">全部</a>
        </div>
      </div>

      <!-- 结果列表：携程式横向行 -->
      <div v-loading="loading" class="result-list">
        <el-empty v-if="!loading && !list.length" description="没有找到相关内容，换个关键词试试" />
        <div v-for="item in list" :key="item.id" class="result-row" @click="goDetail(item)">
          <div class="row-img jx-img">
            <img v-if="item.coverImage" :src="item.coverImage" :alt="item.title" @error="(e) => (e.target.closest('.jx-img').className += ' hidden')" />
            <template v-else>{{ item.title?.charAt(0) }}</template>
          </div>
          <div class="row-info">
            <div class="row-title">
              {{ item.title }}
              <span v-for="tag in item.tags" :key="tag" class="jx-tag">{{ tag }}</span>
            </div>
            <div class="row-location">📍 {{ item.location || '目的地' }}</div>
            <div class="row-sub">{{ item.subTitle }}</div>
          </div>
          <div class="row-side">
            <div class="row-score" v-if="item.score > 0">
              <span class="jx-score">{{ item.score }}</span>
              <span class="review">· {{ item.reviewCount }} 条评价</span>
            </div>
            <div class="row-price" v-if="item.price != null">
              <span class="jx-price"><span class="unit">¥</span>{{ Number(item.price).toFixed(2) }}<span class="from">起</span></span>
            </div>
            <button class="row-btn">查看详情</button>
          </div>
        </div>
      </div>

      <div class="jx-pager" v-if="total > pageSize">
        <el-pagination
          v-model:current-page="page"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          @current-change="loadData"
        />
      </div>
    </div>
  </div>
</template>

<style scoped>
/* ---------- Hero ---------- */
.hero {
  background: linear-gradient(135deg, #0a4ad0 0%, #1a66ff 55%, #4d8bff 100%);
  padding: 48px 16px 84px;
  position: relative;
}

.hero-inner {
  max-width: 1000px;
  margin: 0 auto;
}

.hero-slogan {
  color: #fff;
  margin-bottom: 24px;
}

.hero-slogan h1 {
  margin: 0 0 8px;
  font-size: 30px;
  font-weight: 800;
  letter-spacing: 1px;
}

.hero-slogan p {
  margin: 0;
  opacity: 0.85;
  font-size: 14px;
}

/* 悬浮搜索卡 */
.search-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.18);
  padding: 0 24px 16px;
}

.search-tabs {
  display: flex;
  gap: 4px;
  padding-top: 8px;
}

.search-tab {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 12px 18px;
  cursor: pointer;
  color: var(--jx-text-sub);
  font-size: 15px;
  border-bottom: 3px solid transparent;
  transition: all 0.2s;
}

.search-tab:hover {
  color: var(--jx-primary);
}

.search-tab.active {
  color: var(--jx-primary);
  font-weight: 700;
  border-bottom-color: var(--jx-primary);
}

.tab-icon {
  font-size: 16px;
}

.search-body {
  display: flex;
  gap: 10px;
  align-items: center;
  padding: 12px 0;
}

.search-input {
  flex: 1;
}

.search-input :deep(.el-input__wrapper) {
  height: 44px;
  border-radius: 6px;
  box-shadow: 0 0 0 1px var(--jx-border) inset;
}

.search-city {
  width: 150px;
}

.search-city :deep(.el-select__wrapper) {
  height: 44px;
  border-radius: 6px;
  box-shadow: 0 0 0 1px var(--jx-border) inset;
}

.search-btn {
  height: 44px;
  padding: 0 28px;
  background: var(--jx-price);
  border: none;
  border-radius: 6px;
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  transition: background 0.2s;
}

.search-btn:hover {
  background: var(--jx-price-hover);
}

.hot-words {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px 14px;
  padding-top: 8px;
  border-top: 1px dashed var(--jx-border);
}

.hot-label {
  color: var(--jx-text-muted);
  font-size: 12px;
}

.hot-word {
  color: var(--jx-text-sub);
  font-size: 13px;
  cursor: pointer;
}

.hot-word:hover {
  color: var(--jx-primary);
}

/* ---------- 筛选 ---------- */
.filter-bar {
  margin-bottom: 16px;
}

.city-chips {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
}

.filter-label {
  color: var(--jx-text-muted);
  margin-right: 8px;
}

.city-chip {
  padding: 5px 14px;
  border-radius: 16px;
  border: 1px solid var(--jx-border);
  background: #fff;
  color: var(--jx-text-sub);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.city-chip:hover {
  color: var(--jx-primary);
  border-color: var(--jx-primary);
}

.city-chip.active {
  background: var(--jx-primary);
  border-color: var(--jx-primary);
  color: #fff;
  font-weight: 600;
}

/* ---------- 结果列表 ---------- */
.result-list {
  min-height: 200px;
}

.result-row {
  display: flex;
  gap: 16px;
  background: #fff;
  border: 1px solid var(--jx-border);
  border-radius: var(--jx-radius);
  padding: 12px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.result-row:hover {
  border-color: var(--jx-primary);
  box-shadow: var(--jx-shadow-hover);
  transform: translateY(-1px);
}

.row-img {
  width: 200px;
  height: 132px;
  border-radius: 6px;
  flex-shrink: 0;
}

.row-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.row-title {
  font-size: 17px;
  font-weight: 700;
  color: var(--jx-text);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.row-title .jx-tag {
  vertical-align: 2px;
}

.row-location {
  color: var(--jx-text-sub);
  font-size: 13px;
  margin-top: 6px;
}

.row-sub {
  color: var(--jx-text-muted);
  font-size: 13px;
  margin-top: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.row-side {
  width: 130px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  justify-content: center;
  gap: 6px;
  border-left: 1px dashed var(--jx-border);
  padding-left: 14px;
}

.row-score {
  font-size: 13px;
  color: var(--jx-text-muted);
}

.row-score .jx-score {
  font-size: 18px;
}

.review {
  font-size: 12px;
}

.row-price {
  font-size: 20px;
}

.row-btn {
  margin-top: 4px;
  padding: 6px 20px;
  background: var(--jx-price);
  border: none;
  border-radius: 4px;
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.2s;
}

.row-btn:hover {
  background: var(--jx-price-hover);
}

@media (max-width: 720px) {
  .row-img {
    width: 120px;
    height: 90px;
  }
  .row-side {
    width: 100px;
  }
  .search-body {
    flex-direction: column;
  }
  .search-city {
    width: 100%;
  }
}
</style>
