<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  pageMyItineraries, createItinerary, deleteItinerary, publishItinerary,
  pageSharedItineraries,
} from '@/api/order'

const router = useRouter()

const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const statusFilter = ref('')
const loading = ref(false)
const showShared = ref(false)

const dialogVisible = ref(false)
const form = reactive({ title: '', city: '', startDate: '', endDate: '', coverImage: '', shared: 0 })
const dateRange = ref([])

const load = async () => {
  loading.value = true
  try {
    const res = showShared.value
      ? await pageSharedItineraries({ page: page.value, pageSize })
      : await pageMyItineraries({ page: page.value, pageSize, status: statusFilter.value || undefined })
    list.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

const openCreate = () => {
  Object.assign(form, { title: '', city: '', startDate: '', endDate: '', coverImage: '', shared: 0 })
  dateRange.value = []
  dialogVisible.value = true
}

const submit = async () => {
  if (!form.title) {
    return ElMessage.warning('请填写行程标题')
  }
  if (!dateRange.value?.length) {
    return ElMessage.warning('请选择出行日期')
  }
  form.startDate = dateRange.value[0]
  form.endDate = dateRange.value[1]
  await createItinerary({ ...form, city: form.city || undefined, coverImage: form.coverImage || undefined })
  ElMessage.success('创建成功')
  dialogVisible.value = false
  showShared.value = false
  load()
}

const doPublish = async (it) => {
  await publishItinerary(it.id)
  ElMessage.success('已发布')
  load()
}

const doDelete = async (it) => {
  await ElMessageBox.confirm('确认删除该行程？行程项将一并删除。', '提示', { type: 'warning' })
  await deleteItinerary(it.id)
  ElMessage.success('已删除')
  load()
}

const toggleTab = (v) => {
  showShared.value = v
  page.value = 1
  load()
}

onMounted(load)
</script>

<template>
  <div class="jx-page">
    <div class="jx-page-head">
      <h2>我的行程</h2>
      <div class="head-actions">
        <el-radio-group :model-value="showShared ? 'shared' : 'mine'" @change="toggleTab">
          <el-radio-button value="mine">我的行程</el-radio-button>
          <el-radio-button value="shared">公开分享</el-radio-button>
        </el-radio-group>
        <el-button type="primary" @click="openCreate">+ 新建行程</el-button>
        <el-button type="success" plain @click="router.push('/ai-plan')">AI 行程助手</el-button>
      </div>
    </div>

    <el-card v-loading="loading" shadow="never">
      <el-empty v-if="!list.length" :description="showShared ? '暂无公开行程' : '还没有行程，点击新建或使用 AI 行程助手～'" />
      <div v-for="it in list" :key="it.id" class="it-item" @click="router.push(`/itineraries/${it.id}`)">
        <div class="cover">
          <img v-if="it.coverImage" :src="it.coverImage" :alt="it.title" @error="(e) => e.target.style.display = 'none'" />
          <div v-else class="placeholder">{{ it.title?.charAt(0) }}</div>
        </div>
        <div class="info">
          <div class="title">
            {{ it.title }}
            <el-tag v-if="it.status === 1" size="small" type="info">草稿</el-tag>
            <el-tag v-else size="small" type="success">已发布</el-tag>
            <el-tag v-if="it.shared === 1" size="small" type="warning">公开</el-tag>
          </div>
          <div class="meta">
            {{ it.city || '未定目的地' }} · {{ it.startDate }} ~ {{ it.endDate }} · {{ it.days }}天
          </div>
        </div>
        <div class="actions" @click.stop>
          <el-button v-if="it.status === 1" size="small" @click="doPublish(it)">发布</el-button>
          <el-button v-if="it.status === 1" size="small" type="danger" plain @click="doDelete(it)">删除</el-button>
        </div>
      </div>

      <div class="pager" v-if="total > pageSize">
        <el-pagination
          v-model:current-page="page"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          @current-change="load"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" title="新建行程" width="520px">
      <el-form label-width="90px">
        <el-form-item label="标题"><el-input v-model="form.title" placeholder="如：北京经典三日游" /></el-form-item>
        <el-form-item label="目的地"><el-input v-model="form.city" placeholder="城市" /></el-form-item>
        <el-form-item label="出行日期">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="封面图"><el-input v-model="form.coverImage" placeholder="图片URL（选填）" /></el-form-item>
        <el-form-item label="公开分享">
          <el-switch v-model="form.shared" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.itinerary-page {
  max-width: 960px;
  margin: 0 auto;
  padding: 24px 16px;
}
.page-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  flex-wrap: wrap;
  gap: 12px;
}
.page-head h2 {
  margin: 0;
}
.head-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}
.it-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px;
  border-bottom: 1px solid #f0f2f5;
  cursor: pointer;
}
.it-item:hover {
  background: #f5f7fa;
}
.cover {
  width: 120px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
  background: #f0f2f5;
}
.cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: #c0c4cc;
}
.info {
  flex: 1;
}
.title {
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
}
.meta {
  color: #909399;
  font-size: 13px;
  margin-top: 4px;
}
.actions {
  display: flex;
  gap: 6px;
}
.pager {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>
