<script setup>
import { ref, reactive, computed, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createItinerary, addItineraryItem } from '@/api/order'

const router = useRouter()

/* ---------------- 表单配置 ---------------- */

const cities = [
  '北京', '上海', '杭州', '成都', '广州', '深圳', '西安', '重庆',
  '长沙', '厦门', '青岛', '三亚', '大理', '张家界', '佛山', '南京',
]

const travelers = ['独自出行', '情侣出行', '亲子出行', '家庭出行', '朋友结伴', '公司团建']

const styleOptions = [
  '美食', '自然风光', '城市景观', '历史文化', '博物馆',
  '网红打卡', '摄影', '购物', '夜景', '休闲度假',
]

const hotelOptions = ['经济型', '舒适型', '高档', '精品民宿', '海景房', '温泉酒店']

const transportOptions = ['高铁', '飞机', '自驾', '火车', '大巴', '公共交通']

const specialOptions = [
  '节奏宽松', '偏早出', '夜生活', '避开人群', '亲子友好', '必须看日出', '喜欢吃辣',
]

const months = Array.from({ length: 12 }, (_, i) => `${i + 1}月`)

const form = reactive({
  destination: '',
  origin: '',
  days: 2,
  month: '',
  travelers: '',
  travel_styles: [],
  hotel_preference: '',
  budget: null,
  transportation: '',
  special_requirements: [],
})

/* ---------------- 状态 ---------------- */

const phase = ref('form') // form | generating | result | error
const loading = ref(false)
const elapsed = ref(0)
let timer = null

/** 实时进度步骤（SSE 推送） */
const liveSteps = ref([]) // [{ node, label, state: 'done' | 'active' }]

const result = ref(null) // { response, requirement, review, iteration }
const errorMsg = ref('')
const saving = ref(false)

/* ---------------- 生成（SSE 流式） ---------------- */

const canSubmit = computed(() => {
  return form.destination.trim() !== '' && !loading.value
})

const startGenerating = () => {
  phase.value = 'generating'
  elapsed.value = 0
  liveSteps.value = []
  timer = setInterval(() => {
    elapsed.value += 1
  }, 1000)
}

const stopGenerating = () => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

const formatElapsed = (s) => {
  const m = Math.floor(s / 60)
  const rest = s % 60
  return m > 0 ? `${m}分${rest}秒` : `${rest}秒`
}

const stepDescription = (step) => {
  if (step.detail) return step.detail
  const descriptions = {
    start: '已收到需求，开始为你安排一趟更顺路的旅行。',
    requirement: '正在理解出发地、目的地、时间和旅行偏好。',
    rag: '正在查阅目的地旅行知识和实用注意事项。',
    poi: '正在搜索景点、酒店、美食和城市体验。',
    weather: '正在核对出行日期的天气情况。',
    route: '正在比较城市间和景点间的交通线路。',
    planner: '正在把候选资源组合成每日行程。',
    image_fetch: '正在为重点景点匹配可展示的图片。',
    image_apply: '正在整理时间、地点和行程卡片。',
    optimizer: '正在检查路线、节奏和预算，并进行优化。',
    critic: '正在审核行程是否合理、完整、可执行。',
    responder: '正在整理旅行建议和最终方案。',
  }
  return descriptions[step.node] || '正在处理你的旅行计划。'
}

/** 解析 SSE 数据块，返回 { event, data }[] */
const parseSSE = (buffer) => {
  const events = []
  let idx
  while ((idx = buffer.indexOf('\n\n')) !== -1) {
    const block = buffer.slice(0, idx)
    buffer = buffer.slice(idx + 2)
    let event = 'message'
    let dataStr = ''
    for (const line of block.split('\n')) {
      if (line.startsWith('event:')) event = line.slice(6).trim()
      else if (line.startsWith('data:')) dataStr += line.slice(5).trim()
    }
    if (!dataStr) continue
    try {
      events.push({ event, data: JSON.parse(dataStr) })
    } catch (e) {
      // 忽略解析失败的分帧
    }
  }
  return { events, buffer }
}

const generate = async () => {
  if (!form.destination.trim()) {
    return ElMessage.warning('请先填写目的地城市')
  }
  loading.value = true
  errorMsg.value = ''
  startGenerating()
  try {
    const token = localStorage.getItem('jx_token') || ''
    const resp = await fetch('/api/agent/plan/stream', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: token ? `Bearer ${token}` : '',
      },
      body: JSON.stringify({
        destination: form.destination.trim(),
        origin: form.origin.trim() || null,
        days: form.days,
        month: form.month || null,
        travelers: form.travelers || null,
        travel_styles: form.travel_styles,
        hotel_preference: form.hotel_preference || null,
        budget: form.budget || null,
        transportation: form.transportation || null,
        special_requirements: form.special_requirements,
      }),
    })

    if (resp.status === 401) {
      location.href = '/login'
      throw new Error('登录已过期，请重新登录')
    }
    if (!resp.ok || !resp.body) {
      throw new Error('无法连接规划服务，请稍后重试')
    }

    const reader = resp.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''
    let finalData = null
    let streamError = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      buffer += decoder.decode(value, { stream: true })
      const { events, buffer: rest } = parseSSE(buffer)
      buffer = rest
      for (const { event, data } of events) {
        if (event === 'status') {
          liveSteps.value.forEach((s) => { if (s.state === 'active') s.state = 'done' })
          liveSteps.value.push({ node: data.node, label: data.label, detail: data.detail, state: 'active' })
        } else if (event === 'done') {
          finalData = data
        } else if (event === 'error') {
          streamError = data.detail || '生成失败，请稍后重试'
        }
      }
    }

    if (streamError) throw new Error(streamError)
    if (!finalData) throw new Error('生成中断，请稍后重试')

    result.value = finalData
    phase.value = 'result'
  } catch (e) {
    errorMsg.value = e?.message || '生成失败，请稍后重试'
    phase.value = 'error'
  } finally {
    stopGenerating()
    loading.value = false
  }
}

const reset = () => {
  phase.value = 'form'
  result.value = null
  errorMsg.value = ''
  liveSteps.value = []
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

/* ---------------- 结果渲染辅助 ---------------- */

const requirement = computed(() => result.value?.requirement || {})

const review = computed(() => result.value?.review || null)

const response = computed(() => result.value?.response || null)

const CATEGORY_MAP = {
  景点: { type: 1, color: '#1a66ff', bg: '#eaf1ff' },
  酒店: { type: 2, color: '#722ed1', bg: '#f4ecff' },
  交通: { type: 3, color: '#00b578', bg: '#e6f7f1' },
  餐厅: { type: 4, color: '#ff6600', bg: '#fff3e8' },
  购物: { type: 1, color: '#eb2f96', bg: '#fdeef7' },
  娱乐: { type: 1, color: '#fa8c16', bg: '#fff7e6' },
  活动: { type: 1, color: '#909399', bg: '#f2f3f5' },
}

const categoryStyle = (category) => CATEGORY_MAP[category] || { type: 1, color: '#909399', bg: '#f2f3f5' }

const isActivityItem = (item) => !item.poi || !item.poi.id || item.poi.id === 'none'

/** 名称兜底修正分类（修复 AI/POI 数据分类不准，如酒店被标成景点） */
const guessCategory = (item) => {
  const name = item.poi?.name || item.activity || ''
  if (/酒店|公寓|民宿|旅馆|客栈|宾馆|度假村/.test(name)) return '酒店'
  if (/餐|早餐|午餐|晚餐|咖啡|火锅|美食|小吃|甜品|点心|茶餐厅|海鲜|烧烤/.test(name)) return '餐厅'
  if (/出发|返程|高铁|动车|飞机|机场|车站|码头|自驾|大巴|火车|地铁|公交|交通/.test(name)) return '交通'
  if (isActivityItem(item)) return '活动'
  if (/购物|商场|商圈|步行街|免税|奥特莱斯/.test(name)) return '购物'
  if (/酒吧|KTV|夜店|演出|剧场|影院/.test(name)) return '娱乐'
  const cat = item.poi?.category || ''
  if (['景点', '酒店', '餐厅', '交通', '购物', '娱乐'].includes(cat)) return cat
  if (/园|山|湖|岛|寺|馆|塔|湾|街|古镇|景区|博物馆|海滩|海岸|广场|庙/.test(name)) return '景点'
  return cat || '景点'
}

const categoryLabel = (item) => guessCategory(item)

const weekdayText = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  if (isNaN(date.getTime())) return ''
  return `周${'日一二三四五六'[date.getDay()]}`
}

const formatDuration = (minutes) => {
  if (!minutes || minutes <= 0) return ''
  if (minutes >= 60) {
    return `约${Math.round((minutes / 60) * 10) / 10}小时`
  }
  return `约${minutes}分钟`
}

const formatBudget = (v) => {
  if (!v) return ''
  return Number(v).toLocaleString()
}

const toggleTag = (list, tag) => {
  const idx = list.indexOf(tag)
  if (idx >= 0) {
    list.splice(idx, 1)
  } else {
    list.push(tag)
  }
}

/* ---------------- 保存为行程 ---------------- */

const mapItemType = (item) => {
  const cat = guessCategory(item)
  if (cat === '餐厅') return 4
  if (cat === '交通') return 3
  if (cat === '酒店') return 2
  return 1
}

const saveAsItinerary = async () => {
  if (!result.value) return
  const resp = result.value.response
  saving.value = true
  try {
    const firstDay = resp.itinerary.days?.[0]
    const startDate = firstDay?.date || new Date().toISOString().slice(0, 10)
    const endDate = resp.itinerary.days?.length
      ? new Date(new Date(startDate).getTime() + (resp.itinerary.days.length - 1) * 86400000).toISOString().slice(0, 10)
      : startDate

    const it = await createItinerary({
      title: resp.title || `${requirement.value.destination || ''}${resp.itinerary.days?.length || 0}日游（AI规划）`,
      city: requirement.value.destination || '',
      startDate,
      endDate,
      shared: 0,
    })

    for (const day of resp.itinerary.days || []) {
      for (const item of day.items || []) {
        const category = item.poi?.category || '景点'
        const name = item.poi?.id && item.poi.id !== 'none' ? item.poi.name : (item.poi?.name || item.activity || '')
        const coverImage = null
        const durationMin = item.duration || item.poi?.duration || null
        await addItineraryItem(it.id, {
          dayNo: day.day,
          itemType: mapItemType(item),
          refId: null,
          name,
          address: item.poi?.address || null,
          coverImage,
          startTime: item.time || null,
          durationMin: durationMin || null,
          remark: item.activity || category,
        })
      }
    }
    ElMessage.success('AI 行程已保存为我的行程')
    router.push(`/itineraries/${it.id}`)
  } catch (e) {
    ElMessage.error(e?.message || '保存失败')
  } finally {
    saving.value = false
  }
}

onBeforeUnmount(stopGenerating)
</script>

<template>
  <div class="ai-plan-page">
    <!-- 顶部 Hero -->
    <section class="hero">
      <div class="hero-inner">
        <div class="hero-badge">AI PLANNER</div>
        <h1 class="hero-title">AI 行程规划助手</h1>
        <p class="hero-sub">填写出行需求，AI 为您定制专属旅行方案 · 景点 / 酒店 / 交通 / 费用一站规划</p>
      </div>
      <div class="hero-deco deco-1"></div>
      <div class="hero-deco deco-2"></div>
      <div class="hero-deco deco-3"></div>
    </section>

    <div class="ai-plan-body">
      <!-- 表单 -->
      <section v-if="phase === 'form'" class="form-card">
        <div class="form-section">
          <div class="form-section-title"><span class="num">1</span> 基础信息</div>
          <div class="form-grid">
            <div class="field">
              <label class="field-label">目的地 <em>*</em></label>
              <el-select v-model="form.destination" filterable allow-create default-first-option placeholder="如：深圳" size="large" style="width: 100%">
                <el-option v-for="c in cities" :key="c" :label="c" :value="c" />
              </el-select>
            </div>
            <div class="field">
              <label class="field-label">出发地</label>
              <el-select v-model="form.origin" filterable allow-create default-first-option clearable placeholder="如：佛山" size="large" style="width: 100%">
                <el-option v-for="c in cities" :key="`o-${c}`" :label="c" :value="c" />
              </el-select>
            </div>
            <div class="field">
              <label class="field-label">游玩天数</label>
              <el-input-number v-model="form.days" :min="1" :max="30" size="large" style="width: 100%" />
            </div>
            <div class="field">
              <label class="field-label">出行月份</label>
              <el-select v-model="form.month" clearable placeholder="不限" size="large" style="width: 100%">
                <el-option v-for="m in months" :key="m" :label="m" :value="m" />
              </el-select>
            </div>
          </div>
        </div>

        <div class="form-section">
          <div class="form-section-title"><span class="num">2</span> 行程偏好</div>
          <div class="form-grid">
            <div class="field">
              <label class="field-label">出行人员</label>
              <el-select v-model="form.travelers" clearable placeholder="不限" size="large" style="width: 100%">
                <el-option v-for="t in travelers" :key="t" :label="t" :value="t" />
              </el-select>
            </div>
            <div class="field">
              <label class="field-label">住宿偏好</label>
              <el-select v-model="form.hotel_preference" clearable placeholder="不限" size="large" style="width: 100%">
                <el-option v-for="h in hotelOptions" :key="h" :label="h" :value="h" />
              </el-select>
            </div>
            <div class="field">
              <label class="field-label">大交通</label>
              <el-select v-model="form.transportation" clearable placeholder="不限" size="large" style="width: 100%">
                <el-option v-for="t in transportOptions" :key="t" :label="t" :value="t" />
              </el-select>
            </div>
            <div class="field">
              <label class="field-label">预算（元）</label>
              <el-input-number v-model="form.budget" :min="100" :step="500" :controls="false" clearable placeholder="不限" size="large" style="width: 100%" />
            </div>
          </div>

          <div class="field full">
            <label class="field-label">旅行主题（可多选）</label>
            <div class="tag-picker">
              <button
                v-for="s in styleOptions"
                :key="s"
                type="button"
                class="tag-btn"
                :class="{ active: form.travel_styles.includes(s) }"
                @click="toggleTag(form.travel_styles, s)"
              >{{ s }}</button>
            </div>
          </div>

          <div class="field full">
            <label class="field-label">特殊需求（可多选）</label>
            <div class="tag-picker">
              <button
                v-for="s in specialOptions"
                :key="s"
                type="button"
                class="tag-btn"
                :class="{ active: form.special_requirements.includes(s) }"
                @click="toggleTag(form.special_requirements, s)"
              >{{ s }}</button>
            </div>
          </div>
        </div>

        <div class="form-actions">
          <el-button
            type="primary"
            size="large"
            class="generate-btn"
            :loading="loading"
            :disabled="!canSubmit"
            @click="generate"
          >生成我的专属行程</el-button>
          <p class="generate-hint">AI 将结合实时天气、交通与景点数据生成行程，约需 1-2 分钟</p>
        </div>
      </section>

      <!-- 生成中：左侧实时会话，右侧行程预览 -->
      <section v-if="phase === 'generating'" class="workspace generating-workspace">
        <aside class="assistant-panel">
          <div class="assistant-head">
            <div class="assistant-title"><span class="assistant-spark">✦</span> AI 助手</div>
            <span class="assistant-live"><i></i>实时规划中</span>
          </div>
          <div class="assistant-stream">
            <div class="assistant-intro">我会根据你的偏好，逐步整理一份可执行的旅行方案。</div>
            <div v-for="(step, i) in liveSteps" :key="`${step.node}-${i}`" class="stream-entry" :class="step.state">
              <div class="stream-entry-mark">{{ step.state === 'done' ? '✓' : '·' }}</div>
              <div class="stream-entry-copy">
                <strong>{{ step.label }}</strong>
                <p>{{ stepDescription(step) }}</p>
              </div>
            </div>
            <div v-if="!liveSteps.length" class="stream-waiting">
              <span class="typing-dot"></span><span class="typing-dot"></span><span class="typing-dot"></span>
              <span>正在准备规划任务</span>
            </div>
          </div>
          <div class="assistant-foot">
            <span>已用时 {{ formatElapsed(elapsed) }}</span>
            <span>实时连接中</span>
          </div>
        </aside>
        <div class="plan-preview-panel">
          <div class="preview-head">
            <span>行程详情</span><span class="preview-muted">方案生成后展示</span>
          </div>
          <div class="preview-tabs"><span class="selected">总览</span><span>待安排</span><span>每日行程</span></div>
          <div class="preview-skeleton large"></div>
          <div class="preview-skeleton"></div>
          <div class="preview-skeleton short"></div>
          <div class="preview-note">AI 正在把检索到的信息编排成行程卡片</div>
        </div>
      </section>

      <!-- 失败 -->
      <section v-if="phase === 'error'" class="error-card">
        <div class="error-icon">!</div>
        <h3>生成失败</h3>
        <p class="error-msg">{{ errorMsg }}</p>
        <el-button type="primary" size="large" @click="reset">返回修改</el-button>
      </section>

      <!-- 结果 -->
      <section v-if="phase === 'result' && response" class="result-area">
        <aside class="assistant-panel result-assistant-panel">
          <div class="assistant-head">
            <div class="assistant-title"><span class="assistant-spark">✦</span> AI 助手</div>
            <span class="assistant-live complete"><i></i>规划完成</span>
          </div>
          <div class="assistant-stream">
            <div class="assistant-intro">方案已经整理好了，右侧可以查看完整行程详情。</div>
            <div v-for="(step, i) in liveSteps" :key="`${step.node}-${i}`" class="stream-entry done">
              <div class="stream-entry-mark">✓</div>
              <div class="stream-entry-copy">
                <strong>{{ step.label }}</strong>
                <p>{{ stepDescription(step) }}</p>
              </div>
            </div>
            <div class="assistant-summary-note">
              <span class="summary-note-mark">✓</span>
              <span>已为你生成 {{ response.itinerary.days.length }} 天行程，共 {{ response.itinerary.days.reduce((total, day) => total + (day.items?.length || 0), 0) }} 个安排</span>
            </div>
          </div>
          <div class="assistant-foot"><span>规划用时 {{ formatElapsed(elapsed) }}</span><span>共 {{ liveSteps.length }} 个步骤</span></div>
        </aside>
        <!-- 摘要卡 -->
        <div class="result-head">
          <div class="result-head-main">
            <div class="result-title-row">
              <h2 class="result-title">{{ response.title }}</h2>
              <el-tag v-if="review" :type="review.passed ? 'success' : 'warning'" effect="light" round class="review-tag">
                {{ review.passed ? `AI 审核通过 · ${review.score}分` : `已尽力优化 · ${review.score}分` }}
              </el-tag>
            </div>
            <p class="result-summary">{{ response.summary }}</p>
            <div class="result-chips">
              <span v-if="requirement.origin" class="chip">出发地 · {{ requirement.origin }}</span>
              <span v-if="requirement.destination" class="chip">目的地 · {{ requirement.destination }}</span>
              <span class="chip">{{ requirement.days || response.itinerary.days.length }}天行程</span>
              <span v-if="requirement.month || requirement.start_date" class="chip">{{ requirement.start_date || '日期待定' }}</span>
              <span v-if="requirement.travelers" class="chip">{{ requirement.travelers }}</span>
              <span v-for="s in requirement.travel_styles" :key="s" class="chip chip-style">{{ s }}</span>
              <span v-if="requirement.hotel_preference" class="chip">{{ requirement.hotel_preference }}住宿</span>
              <span v-if="requirement.transportation" class="chip">{{ requirement.transportation }}出行</span>
            </div>
          </div>
          <div class="result-cost">
            <div class="cost-label">预估总费用</div>
            <div class="cost-value"><span class="unit">¥</span>{{ formatBudget(response.itinerary.estimated_cost) }}</div>
            <div class="cost-note">交通 + 住宿 + 门票 + 餐饮</div>
          </div>
        </div>

        <!-- 每日行程 -->
        <div v-for="day in response.itinerary.days" :key="day.day" class="day-card">
          <div class="day-head">
            <div class="day-no">第 {{ day.day }} 天</div>
            <div class="day-date" v-if="day.date">{{ day.date }} · {{ weekdayText(day.date) }}</div>
          </div>
          <div class="day-timeline">
            <div
              v-for="(item, idx) in day.items"
              :key="idx"
              class="timeline-item"
              :class="{ activity: isActivityItem(item) }"
            >
              <div class="tl-time">{{ item.time }}</div>
              <div class="tl-rail">
                <span class="tl-dot" :style="{ background: categoryStyle(guessCategory(item)).color }"></span>
                <span v-if="idx < day.items.length - 1" class="tl-line"></span>
              </div>
              <div class="tl-body">
                <div class="tl-info">
                  <template v-if="!isActivityItem(item)">
                    <div class="tl-name-row">
                      <span class="tl-name">{{ item.poi.name }}</span>
                      <span class="tl-cat" :style="{ color: categoryStyle(categoryLabel(item)).color, background: categoryStyle(categoryLabel(item)).bg }">{{ categoryLabel(item) }}</span>
                      <span v-if="item.poi.rating" class="tl-rating">★ {{ item.poi.rating }}</span>
                    </div>
                    <div class="tl-meta">
                      <span v-if="formatDuration(item.duration || item.poi.duration)" class="tl-meta-item">建议游玩 {{ formatDuration(item.duration || item.poi.duration) }}</span>
                      <span v-if="item.poi.address" class="tl-meta-item">{{ item.poi.address }}</span>
                    </div>
                  </template>
                  <template v-else>
                    <div class="tl-name-row">
                      <span class="tl-name activity-name">{{ item.poi?.name || item.activity }}</span>
                      <span class="tl-cat" :style="{ color: categoryStyle(categoryLabel(item)).color, background: categoryStyle(categoryLabel(item)).bg }">{{ categoryLabel(item) }}</span>
                    </div>
                    <div v-if="item.activity && item.activity !== item.poi?.name" class="tl-meta">
                      <span class="tl-meta-item">{{ item.activity }}</span>
                    </div>
                  </template>
                  <div v-if="item.activity && !isActivityItem(item)" class="tl-desc">{{ item.activity }}</div>
                </div>
                <img
                  v-if="!isActivityItem(item) && item.poi?.image"
                  :src="item.poi.image"
                  class="tl-img"
                  alt=""
                  loading="lazy"
                  @error="(e) => (e.target.style.display = 'none')"
                />
              </div>
            </div>
          </div>
        </div>

        <!-- 出行提示 -->
        <div v-if="response.tips && response.tips.length" class="tips-card">
          <div class="tips-title">出行提示</div>
          <ul class="tips-list">
            <li v-for="(tip, i) in response.tips" :key="i" class="tip-item">
              <span class="tip-num">{{ i + 1 }}</span>
              <span class="tip-text">{{ tip }}</span>
            </li>
          </ul>
        </div>

        <!-- 操作 -->
        <div class="result-actions">
          <el-button type="primary" size="large" class="save-btn" :loading="saving" @click="saveAsItinerary">
            保存为我的行程
          </el-button>
          <el-button size="large" @click="reset">修改需求重新生成</el-button>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.ai-plan-page {
  min-height: 100vh;
  background: var(--jx-bg);
}

/* ---------- Hero ---------- */
.hero {
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #0d3bb8 0%, #1a66ff 45%, #4d8bff 100%);
  padding: 56px 16px 88px;
  text-align: center;
  color: #fff;
}

.hero-badge {
  display: inline-block;
  padding: 4px 14px;
  border: 1px solid rgba(255, 255, 255, 0.5);
  border-radius: 999px;
  font-size: 12px;
  letter-spacing: 3px;
  margin-bottom: 16px;
  background: rgba(255, 255, 255, 0.12);
}

.hero-title {
  margin: 0 0 12px;
  font-size: 40px;
  font-weight: 800;
  letter-spacing: 2px;
}

.hero-sub {
  margin: 0;
  font-size: 15px;
  opacity: 0.88;
}

.hero-deco {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.08);
}

.deco-1 { width: 260px; height: 260px; top: -90px; left: -60px; }
.deco-2 { width: 180px; height: 180px; bottom: -70px; right: 8%; }
.deco-3 { width: 90px; height: 90px; top: 30px; right: 26%; background: rgba(255, 255, 255, 0.12); }

/* ---------- 主体 ---------- */
.ai-plan-body {
  max-width: 1400px;
  margin: -56px auto 60px;
  padding: 0 16px;
}

/* ---------- 表单 ---------- */
.form-card {
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 8px 30px rgba(26, 102, 255, 0.12);
  padding: 28px 32px 32px;
}

.form-section + .form-section {
  margin-top: 26px;
  padding-top: 24px;
  border-top: 1px dashed var(--jx-border);
}

.form-section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 16px;
}

.form-section-title .num {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  background: var(--jx-primary);
  color: #fff;
  font-size: 13px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

@media (max-width: 768px) {
  .form-grid { grid-template-columns: repeat(2, 1fr); }
}

.field-label {
  display: block;
  font-size: 13px;
  color: var(--jx-text-sub);
  margin-bottom: 6px;
}

.field-label em {
  color: var(--jx-price);
  font-style: normal;
}

.field.full {
  margin-top: 16px;
}

.tag-picker {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.tag-btn {
  padding: 7px 16px;
  border: 1px solid var(--jx-border);
  border-radius: 999px;
  background: #fff;
  color: var(--jx-text-sub);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
  font-family: inherit;
}

.tag-btn:hover {
  border-color: var(--jx-primary);
  color: var(--jx-primary);
}

.tag-btn.active {
  border-color: var(--jx-primary);
  background: var(--jx-primary);
  color: #fff;
  font-weight: 600;
}

.form-actions {
  margin-top: 30px;
  text-align: center;
}

.generate-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 2px;
  border-radius: 10px;
  background: linear-gradient(135deg, #1a66ff 0%, #4d8bff 100%);
  border: none;
}

.generate-hint {
  margin: 10px 0 0;
  font-size: 12px;
  color: var(--jx-text-muted);
}

/* ---------- 生成中 ---------- */
.workspace {
  display: grid;
  grid-template-columns: minmax(280px, 0.82fr) minmax(0, 1.18fr);
  gap: 0;
  min-height: 650px;
  background: #fff;
  border: 1px solid #e7ebf3;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 12px 36px rgba(31, 67, 125, 0.12);
}

.assistant-panel {
  min-width: 0;
  display: flex;
  flex-direction: column;
  background: #f5f7fb;
  border-right: 1px solid #e5e9f1;
}

.assistant-head {
  height: 72px;
  padding: 0 22px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #e5e9f1;
  background: rgba(255, 255, 255, 0.78);
}

.assistant-title {
  font-size: 21px;
  font-weight: 800;
  color: #101b34;
}

.assistant-spark {
  display: inline-flex;
  margin-right: 8px;
  color: #1a66ff;
  font-size: 28px;
  transform: translateY(2px);
}

.assistant-live {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: #1a66ff;
  font-size: 12px;
}

.assistant-live i {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #1a66ff;
  box-shadow: 0 0 0 4px rgba(26, 102, 255, 0.12);
  animation: livePulse 1.4s ease-in-out infinite;
}

.assistant-live.complete { color: #00a870; }
.assistant-live.complete i { background: #00a870; box-shadow: 0 0 0 4px rgba(0, 168, 112, 0.12); animation: none; }

@keyframes livePulse {
  0%, 100% { opacity: 0.45; transform: scale(0.85); }
  50% { opacity: 1; transform: scale(1.1); }
}

.assistant-stream {
  flex: 1;
  overflow-y: auto;
  padding: 22px 20px 28px;
}

.assistant-intro {
  margin-bottom: 18px;
  padding: 13px 15px;
  border-radius: 4px 14px 14px 14px;
  background: #fff;
  color: #516078;
  font-size: 13px;
  line-height: 1.7;
  box-shadow: 0 3px 12px rgba(31, 67, 125, 0.06);
}

.stream-entry {
  display: flex;
  gap: 10px;
  padding: 11px 0;
  color: #748198;
}

.stream-entry-mark {
  width: 21px;
  height: 21px;
  flex: 0 0 21px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: #e7ebf2;
  color: #99a4b5;
  font-size: 12px;
  font-weight: 800;
}

.stream-entry-copy { min-width: 0; }
.stream-entry-copy strong { display: block; color: #253149; font-size: 14px; font-weight: 700; }
.stream-entry-copy p { margin: 4px 0 0; color: #8792a5; font-size: 12px; line-height: 1.55; }
.stream-entry.active .stream-entry-mark { background: #e4efff; color: #1a66ff; animation: dotPulse 1.2s ease-in-out infinite; }
.stream-entry.active .stream-entry-copy strong { color: #1a66ff; }

.stream-waiting {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #8792a5;
  font-size: 13px;
}

.typing-dot {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: #1a66ff;
  animation: typing 1.2s infinite;
}

.typing-dot:nth-child(2) { animation-delay: 0.15s; }
.typing-dot:nth-child(3) { animation-delay: 0.3s; }

@keyframes typing {
  0%, 60%, 100% { opacity: 0.25; transform: translateY(0); }
  30% { opacity: 1; transform: translateY(-3px); }
}

.assistant-summary-note {
  display: flex;
  gap: 9px;
  align-items: center;
  margin-top: 16px;
  padding: 12px;
  border: 1px solid #bdebdc;
  border-radius: 10px;
  background: #effbf6;
  color: #087d58;
  font-size: 12px;
  line-height: 1.5;
}

.summary-note-mark { font-weight: 800; font-size: 16px; }

.assistant-foot {
  display: flex;
  justify-content: space-between;
  padding: 13px 22px;
  border-top: 1px solid #e5e9f1;
  color: #9aa5b6;
  font-size: 11px;
}

.plan-preview-panel {
  padding: 0 28px;
  background: #fff;
}

.preview-head {
  height: 72px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #e9edf3;
  color: #18233a;
  font-size: 24px;
  font-weight: 800;
}

.preview-muted { color: #a1aabb; font-size: 12px; font-weight: 500; }
.preview-tabs { display: flex; gap: 24px; padding: 18px 0; border-bottom: 1px solid #eef1f5; color: #8d98a9; font-size: 14px; }
.preview-tabs .selected { color: #101b34; font-weight: 800; border-bottom: 3px solid #1a66ff; padding-bottom: 15px; margin-bottom: -19px; }
.preview-skeleton { height: 112px; margin-top: 20px; border: 1px solid #eef1f5; border-radius: 12px; background: linear-gradient(90deg, #f5f7fa 25%, #fff 50%, #f5f7fa 75%); background-size: 200% 100%; animation: skeletonMove 1.6s infinite; }
.preview-skeleton.large { height: 150px; }
.preview-skeleton.short { width: 72%; }
.preview-note { margin-top: 28px; text-align: center; color: #a1aabb; font-size: 13px; }

@keyframes skeletonMove { from { background-position: 200% 0; } to { background-position: -200% 0; } }

.generating-card {
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 8px 30px rgba(26, 102, 255, 0.12);
  padding: 48px 40px 36px;
  text-align: center;
}

.ai-orb {
  position: relative;
  width: 96px;
  height: 96px;
  margin: 0 auto 28px;
}

.ai-orb-core {
  position: absolute;
  inset: 0;
  border-radius: 50%;
  background: linear-gradient(135deg, #1a66ff, #4d8bff);
  color: #fff;
  font-weight: 800;
  font-size: 22px;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2;
  box-shadow: 0 6px 20px rgba(26, 102, 255, 0.4);
}

.ai-orb-ring {
  position: absolute;
  inset: 0;
  border-radius: 50%;
  border: 2px solid rgba(26, 102, 255, 0.35);
  animation: ringPulse 2s ease-out infinite;
}

.ring-2 { animation-delay: 0.5s; }
.ring-3 { animation-delay: 1s; }

@keyframes ringPulse {
  0% { transform: scale(1); opacity: 0.9; }
  100% { transform: scale(1.9); opacity: 0; }
}

.gen-steps {
  display: flex;
  flex-direction: column;
  gap: 14px;
  align-items: center;
  margin-bottom: 26px;
}

.gen-step {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: var(--jx-text-muted);
  transition: all 0.3s;
}

.gen-step.done { color: #67c23a; }
.gen-step.active { color: var(--jx-primary); font-weight: 700; font-size: 15px; }

.gen-step-dot {
  width: 18px;
  height: 18px;
  border-radius: 50%;
  border: 2px solid var(--jx-border);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
}

.gen-step.done .gen-step-dot {
  border-color: #67c23a;
  background: #67c23a;
  color: #fff;
}

.gen-step.active .gen-step-dot {
  border-color: var(--jx-primary);
  position: relative;
}

.gen-step.active .gen-step-dot .pulse {
  position: absolute;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--jx-primary);
  animation: dotPulse 1.2s ease-in-out infinite;
}

@keyframes dotPulse {
  0%, 100% { opacity: 0.3; transform: scale(0.7); }
  50% { opacity: 1; transform: scale(1); }
}

.gen-timer {
  font-size: 13px;
  color: var(--jx-text-muted);
  margin-bottom: 12px;
}

.gen-hint {
  margin: 14px 0 0;
  font-size: 12px;
  color: var(--jx-text-muted);
}

/* ---------- 失败 ---------- */
.error-card {
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 8px 30px rgba(26, 102, 255, 0.12);
  padding: 48px 32px;
  text-align: center;
}

.error-icon {
  width: 64px;
  height: 64px;
  margin: 0 auto 16px;
  border-radius: 50%;
  background: #fef0f0;
  color: var(--el-color-danger);
  font-size: 34px;
  font-weight: 800;
  display: flex;
  align-items: center;
  justify-content: center;
}

.error-card h3 { margin: 0 0 8px; }
.error-msg { color: var(--jx-text-muted); margin: 0 0 20px; }

/* ---------- 结果 ---------- */
.result-area {
  display: grid;
  grid-template-columns: minmax(280px, 0.82fr) minmax(0, 1.18fr);
  align-items: start;
  gap: 18px;
}

.result-area > :not(.assistant-panel) { grid-column: 2; }
.result-assistant-panel { position: sticky; top: 80px; max-height: calc(100vh - 110px); border-radius: 14px; overflow: hidden; }

.result-head {
  display: flex;
  justify-content: space-between;
  gap: 20px;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 8px 30px rgba(26, 102, 255, 0.1);
  padding: 26px 28px;
}

.result-title-row {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.result-title {
  margin: 0;
  font-size: 22px;
  font-weight: 800;
}

.review-tag {
  flex-shrink: 0;
}

.result-summary {
  margin: 10px 0 12px;
  color: var(--jx-text-sub);
  font-size: 14px;
  line-height: 1.7;
}

.result-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.chip {
  display: inline-block;
  padding: 3px 10px;
  font-size: 12px;
  border-radius: 999px;
  background: #f2f5ff;
  color: var(--jx-primary);
}

.chip-style {
  background: #e6f7f1;
  color: #00b578;
}

.result-cost {
  flex-shrink: 0;
  text-align: right;
  min-width: 160px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.cost-label {
  font-size: 12px;
  color: var(--jx-text-muted);
  margin-bottom: 4px;
}

.cost-value {
  font-size: 34px;
  font-weight: 800;
  color: var(--jx-price);
  line-height: 1.1;
}

.cost-value .unit {
  font-size: 16px;
  font-weight: 700;
  margin-right: 2px;
}

.cost-note {
  font-size: 11px;
  color: var(--jx-text-muted);
  margin-top: 4px;
}

@media (max-width: 700px) {
  .result-head { flex-direction: column; }
  .result-cost { text-align: left; }
}

/* 每日行程 */
.day-card {
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
  padding: 22px 26px 14px;
}

.day-head {
  display: flex;
  align-items: baseline;
  gap: 12px;
  padding-bottom: 12px;
  border-bottom: 2px solid var(--jx-primary);
  margin-bottom: 6px;
}

.day-no {
  font-size: 18px;
  font-weight: 800;
  color: var(--jx-primary);
}

.day-date {
  font-size: 13px;
  color: var(--jx-text-muted);
}

.day-timeline {
  padding-top: 8px;
}

.timeline-item {
  display: flex;
  gap: 14px;
  padding: 10px 0;
}

.tl-time {
  width: 44px;
  flex-shrink: 0;
  font-size: 13px;
  font-weight: 700;
  color: var(--jx-text);
  padding-top: 2px;
  text-align: right;
}

.tl-rail {
  position: relative;
  width: 14px;
  flex-shrink: 0;
  display: flex;
  justify-content: center;
}

.tl-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: var(--jx-border);
  margin-top: 5px;
  z-index: 1;
  flex-shrink: 0;
}

.timeline-item.activity .tl-dot {
  background: var(--jx-border);
}

.tl-line {
  position: absolute;
  top: 18px;
  bottom: -14px;
  width: 2px;
  background: #eceff5;
}

.tl-body {
  flex: 1;
  padding-bottom: 8px;
  display: flex;
  gap: 14px;
  align-items: flex-start;
}

.tl-info {
  flex: 1;
  min-width: 0;
}

.tl-img {
  width: 92px;
  height: 64px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.timeline-item:last-child .tl-body {
  padding-bottom: 0;
}

.tl-name-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.tl-name {
  font-size: 15px;
  font-weight: 700;
}

.activity-name {
  color: var(--jx-text-sub);
  font-weight: 600;
}

.tl-cat {
  padding: 1px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.tl-rating {
  font-size: 12px;
  color: var(--jx-price);
  font-weight: 700;
}

.tl-meta {
  margin-top: 3px;
  font-size: 12px;
  color: var(--jx-text-muted);
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.tl-desc {
  margin-top: 4px;
  font-size: 13px;
  color: var(--jx-text-sub);
  line-height: 1.6;
}

/* 出行提示 */
.tips-card {
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
  padding: 22px 26px;
}

.tips-title {
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 12px;
  color: var(--jx-price);
}

.tips-list {
  margin: 0;
  padding: 0;
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.tip-item {
  display: flex;
  gap: 10px;
  align-items: flex-start;
  font-size: 13px;
  color: var(--jx-text-sub);
  line-height: 1.6;
}

.tip-num {
  flex-shrink: 0;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: #fff3e8;
  color: var(--jx-price);
  font-size: 12px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 1px;
}

.tip-text {
  flex: 1;
}

/* 操作 */
.result-actions {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin-top: 6px;
}

.save-btn {
  min-width: 200px;
  height: 44px;
  font-size: 15px;
  font-weight: 700;
  border-radius: 10px;
  background: linear-gradient(135deg, #ff6600 0%, #ff8533 100%);
  border: none;
}

@media (max-width: 860px) {
  .workspace,
  .result-area {
    grid-template-columns: 1fr;
  }

  .assistant-panel,
  .result-area > :not(.assistant-panel) {
    grid-column: 1;
  }

  .assistant-panel,
  .result-assistant-panel {
    position: static;
    max-height: none;
    border-right: none;
    border-bottom: 1px solid #e5e9f1;
  }

  .assistant-stream { max-height: 390px; }
  .plan-preview-panel { min-height: 420px; }
}

@media (max-width: 560px) {
  .ai-plan-body { padding: 0 8px 30px; }
  .hero { padding: 38px 16px 70px; }
  .hero-title { font-size: 30px; }
  .hero-sub { font-size: 13px; line-height: 1.6; }
  .assistant-head { padding: 0 16px; }
  .assistant-stream { padding: 18px 15px 22px; }
  .plan-preview-panel { padding: 0 18px; }
  .preview-head { font-size: 20px; }
  .result-head, .day-card, .tips-card { padding-left: 18px; padding-right: 18px; }
  .result-actions { flex-direction: column; }
  .save-btn { width: 100%; }
}
</style>
