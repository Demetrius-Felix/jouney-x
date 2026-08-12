<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getItinerary, updateItinerary, deleteItinerary, publishItinerary,
  addItineraryItem, updateItineraryItem, deleteItineraryItem,
} from '@/api/order'

const route = useRoute()
const router = useRouter()

const detail = ref(null)
const loading = ref(true)

const dialogVisible = ref(false)
const editingItem = ref(null)
const itemForm = reactive({
  dayNo: 1, itemType: 1, refId: null, name: '', address: '', coverImage: '',
  startTime: '', durationMin: null, remark: '',
})

const typeMap = { 1: '景点', 2: '酒店', 3: '交通', 4: '餐饮' }
const typeColors = { 1: '', 2: 'success', 3: 'warning', 4: 'danger' }

const days = ref([])

const load = async () => {
  loading.value = true
  try {
    detail.value = await getItinerary(route.params.id)
    days.value = Array.from({ length: detail.value.days }, (_, i) => i + 1)
  } finally {
    loading.value = false
  }
}

const openItem = (item) => {
  editingItem.value = item || null
  Object.assign(itemForm, item || {
    dayNo: 1, itemType: 1, refId: null, name: '', address: '', coverImage: '',
    startTime: '', durationMin: null, remark: '',
  })
  dialogVisible.value = true
}

const saveItem = async () => {
  if (!itemForm.name) {
    return ElMessage.warning('请填写项目名称')
  }
  const payload = {
    dayNo: itemForm.dayNo,
    itemType: itemForm.itemType,
    refId: itemForm.refId || null,
    name: itemForm.name,
    address: itemForm.address || null,
    coverImage: itemForm.coverImage || null,
    startTime: itemForm.startTime || null,
    durationMin: itemForm.durationMin || null,
    remark: itemForm.remark || null,
  }
  if (editingItem.value) {
    await updateItineraryItem(detail.value.id, editingItem.value.id, payload)
    ElMessage.success('已更新')
  } else {
    await addItineraryItem(detail.value.id, payload)
    ElMessage.success('已添加')
  }
  dialogVisible.value = false
  load()
}

const removeItem = async (item) => {
  await ElMessageBox.confirm(`确认删除「${item.name}」？`, '提示', { type: 'warning' })
  await deleteItineraryItem(detail.value.id, item.id)
  ElMessage.success('已删除')
  load()
}

const editBase = async () => {
  const { value } = await ElMessageBox.prompt('修改行程标题', '编辑', {
    inputValue: detail.value.title,
    confirmButtonText: '保存',
    cancelButtonText: '取消',
  })
  if (value && value !== detail.value.title) {
    await updateItinerary(detail.value.id, { ...detail.value, title: value })
    ElMessage.success('已保存')
    load()
  }
}

const doPublish = async () => {
  await publishItinerary(detail.value.id)
  ElMessage.success('已发布')
  load()
}

const doDelete = async () => {
  await ElMessageBox.confirm('确认删除该行程？', '提示', { type: 'warning' })
  await deleteItinerary(detail.value.id)
  ElMessage.success('已删除')
  router.push('/itineraries')
}

onMounted(load)
</script>

<template>
  <div class="itinerary-detail" v-loading="loading">
    <el-card v-if="detail" shadow="never">
      <div class="head">
        <div>
          <h2 style="display: inline-block; margin-right: 12px">{{ detail.title }}</h2>
          <el-tag v-if="detail.status === 1" size="small" type="info">草稿</el-tag>
          <el-tag v-else size="small" type="success">已发布</el-tag>
          <el-tag v-if="detail.shared === 1" size="small" type="warning">公开</el-tag>
        </div>
        <div class="head-actions">
          <el-button size="small" @click="editBase">编辑标题</el-button>
          <el-button v-if="detail.status === 1" size="small" type="primary" @click="doPublish">发布</el-button>
          <el-button size="small" type="danger" plain @click="doDelete">删除</el-button>
        </div>
      </div>
      <div class="meta">
        {{ detail.city || '未定目的地' }} · {{ detail.startDate }} ~ {{ detail.endDate }} · 共 {{ detail.days }} 天
      </div>

      <div v-for="day in days" :key="day" class="day-section">
        <div class="day-title">第 {{ day }} 天</div>
        <div class="item-list">
          <div v-for="item in detail.items?.filter((i) => i.dayNo === day)" :key="item.id" class="item-row">
            <el-tag :type="typeColors[item.itemType]" size="small" class="type-tag">{{ typeMap[item.itemType] }}</el-tag>
            <div class="item-info">
              <div class="item-name">
                {{ item.name }}
                <span v-if="item.startTime" class="time">{{ item.startTime }}</span>
              </div>
              <div v-if="item.address" class="item-address">{{ item.address }}</div>
              <div v-if="item.remark" class="item-remark">{{ item.remark }}</div>
            </div>
            <div class="item-actions">
              <el-button link type="primary" @click="openItem(item)">编辑</el-button>
              <el-button link type="danger" @click="removeItem(item)">删除</el-button>
            </div>
          </div>
          <el-button size="small" type="primary" plain @click="openItem(null); itemForm.dayNo = day">
            + 添加项目（第{{ day }}天）
          </el-button>
        </div>
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editingItem ? '编辑行程项' : '添加行程项'" width="520px">
      <el-form label-width="90px">
        <el-form-item label="第几天">
          <el-select v-model="itemForm.dayNo">
            <el-option v-for="d in days" :key="d" :label="`第 ${d} 天`" :value="d" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="itemForm.itemType">
            <el-option v-for="(name, key) in typeMap" :key="key" :label="name" :value="Number(key)" />
          </el-select>
        </el-form-item>
        <el-form-item label="名称"><el-input v-model="itemForm.name" /></el-form-item>
        <el-form-item label="地址"><el-input v-model="itemForm.address" /></el-form-item>
        <el-form-item label="封面图"><el-input v-model="itemForm.coverImage" placeholder="URL（选填）" /></el-form-item>
        <el-form-item label="开始时间"><el-input v-model="itemForm.startTime" placeholder="如 09:00" /></el-form-item>
        <el-form-item label="预计耗时">
          <el-input-number v-model="itemForm.durationMin" :min="0" :step="30" /><span style="margin-left: 8px">分钟</span>
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="itemForm.remark" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveItem">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.itinerary-detail {
  max-width: 900px;
  margin: 0 auto;
  padding: 24px 16px;
}
.head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.head h2 {
  margin: 0;
}
.head-actions {
  display: flex;
  gap: 6px;
}
.meta {
  color: #909399;
  margin: 10px 0 6px;
}
.day-section {
  margin-top: 20px;
}
.day-title {
  font-weight: 700;
  padding: 6px 0;
  border-bottom: 2px solid #409eff;
  color: #409eff;
}
.item-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 12px 0 4px;
}
.item-row {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  background: #f5f7fa;
  border-radius: 8px;
  padding: 10px 12px;
}
.type-tag {
  flex-shrink: 0;
  margin-top: 2px;
}
.item-info {
  flex: 1;
}
.item-name {
  font-weight: 600;
}
.time {
  color: #e6a23c;
  font-size: 12px;
  margin-left: 8px;
}
.item-address {
  color: #909399;
  font-size: 12px;
  margin-top: 2px;
}
.item-remark {
  color: #909399;
  font-size: 12px;
  margin-top: 2px;
}
.item-actions {
  flex-shrink: 0;
}
</style>
