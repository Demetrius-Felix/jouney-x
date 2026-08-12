<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  adminPageAttractions, adminCreateAttraction, adminUpdateAttraction, adminUpdateAttractionStatus,
  adminAddSku, adminUpdateSku, adminUpdateSkuStatus,
  listCategories,
} from '@/api/admin'

const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const keyword = ref('')
const loading = ref(false)
const categories = ref([])

const dialogVisible = ref(false)
const editing = ref(null)
const form = reactive({
  name: '', city: '', district: '', address: '', categoryId: null, level: '',
  summary: '', coverImage: '', openTime: '08:30', closeTime: '17:00', avgPlayHour: 4,
})

const skuDialog = ref(false)
const skuTarget = ref(null)
const skuForm = reactive({ name: '', price: 0, stock: 0, description: '' })

const load = async () => {
  loading.value = true
  try {
    const res = await adminPageAttractions({ page: page.value, pageSize, keyword: keyword.value || undefined })
    list.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

const openEdit = (row) => {
  editing.value = row || null
  Object.assign(form, row || {
    name: '', city: '', district: '', address: '', categoryId: null, level: '',
    summary: '', coverImage: '', openTime: '08:30', closeTime: '17:00', avgPlayHour: 4,
  })
  dialogVisible.value = true
}

const save = async () => {
  const payload = {
    name: form.name, city: form.city, district: form.district, address: form.address,
    categoryId: form.categoryId, level: form.level, summary: form.summary,
    coverImage: form.coverImage, openTime: form.openTime, closeTime: form.closeTime,
    avgPlayHour: form.avgPlayHour,
  }
  if (editing.value) {
    await adminUpdateAttraction(editing.value.id, payload)
    ElMessage.success('已保存')
  } else {
    await adminCreateAttraction(payload)
    ElMessage.success('已创建')
  }
  dialogVisible.value = false
  load()
}

const toggleStatus = async (row) => {
  const next = row.status === 1 ? 0 : 1
  await adminUpdateAttractionStatus(row.id, next)
  ElMessage.success(next === 1 ? '已上架' : '已下架')
  load()
}

const openSku = (row) => {
  skuTarget.value = row
  Object.assign(skuForm, { name: '', price: 0, stock: 0, description: '' })
  skuDialog.value = true
}

const addSku = async () => {
  if (!skuForm.name || skuForm.price <= 0) {
    return ElMessage.warning('请填写票种名称与价格')
  }
  await adminAddSku(skuTarget.value.id, { ...skuForm })
  ElMessage.success('票种已添加')
  skuDialog.value = false
}

const updateSku = async (sku) => {
  const { value } = await ElMessageBox.prompt('修改库存', '编辑票种', { inputValue: String(sku.stock) })
  if (value != null) {
    await adminUpdateSku(sku.id, { name: sku.name, price: Number(sku.price), stock: Number(value), description: sku.description })
    ElMessage.success('已更新')
    load()
  }
}

onMounted(async () => {
  load()
  categories.value = (await listCategories()) || []
})
</script>

<template>
  <div class="admin-section">
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索景点名称" clearable style="width: 240px" @keyup.enter="page = 1; load()" />
      <el-button @click="page = 1; load()">查询</el-button>
      <el-button type="primary" @click="openEdit(null)">+ 新增景点</el-button>
    </div>

    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="景点" min-width="180">
        <template #default="{ row }">
          <div class="cell-title">{{ row.name }}</div>
          <div class="cell-sub">{{ row.city }} {{ row.district }} · {{ row.level || '-' }}</div>
        </template>
      </el-table-column>
      <el-table-column prop="score" label="评分" width="80" />
      <el-table-column prop="reviewCount" label="评价数" width="80" />
      <el-table-column prop="minPrice" label="最低价" width="90">
        <template #default="{ row }">¥{{ row.minPrice ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '上架' : '下架' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="260" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="primary" @click="openSku(row)">加票种</el-button>
          <el-button link type="warning" @click="toggleStatus(row)">{{ row.status === 1 ? '下架' : '上架' }}</el-button>
          <el-dropdown v-if="row.skus?.length" style="margin-left: 8px">
            <el-button link type="info">SKU({{ row.skus.length }})</el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item v-for="sku in row.skus" :key="sku.id" @click="updateSku(sku)">
                  {{ sku.name }} ¥{{ sku.price }} · 库存{{ sku.stock }}
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-model:current-page="page"
      :page-size="pageSize"
      :total="total"
      layout="prev, pager, next, total"
      class="pager"
      @current-change="load"
    />

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑景点' : '新增景点'" width="560px">
      <el-form label-width="90px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="城市"><el-input v-model="form.city" style="width: 200px" /></el-form-item>
        <el-form-item label="区县"><el-input v-model="form.district" style="width: 200px" /></el-form-item>
        <el-form-item label="地址"><el-input v-model="form.address" /></el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.categoryId" placeholder="选择分类" style="width: 200px">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="等级"><el-input v-model="form.level" placeholder="5A / 4A" style="width: 200px" /></el-form-item>
        <el-form-item label="简介"><el-input v-model="form.summary" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="封面图"><el-input v-model="form.coverImage" placeholder="URL" /></el-form-item>
        <el-form-item label="开放时间">
          <el-input v-model="form.openTime" style="width: 140px" />
          <span style="margin: 0 8px">~</span>
          <el-input v-model="form.closeTime" style="width: 140px" />
        </el-form-item>
        <el-form-item label="建议游玩">
          <el-input-number v-model="form.avgPlayHour" :min="0.5" :max="12" :step="0.5" /> 小时
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="skuDialog" :title="`为「${skuTarget?.name}」添加票种`" width="440px">
      <el-form label-width="90px">
        <el-form-item label="票种名称"><el-input v-model="skuForm.name" placeholder="如：成人票" /></el-form-item>
        <el-form-item label="价格"><el-input-number v-model="skuForm.price" :min="0.01" :precision="2" /></el-form-item>
        <el-form-item label="库存"><el-input-number v-model="skuForm.stock" :min="0" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="skuForm.description" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="skuDialog = false">取消</el-button>
        <el-button type="primary" @click="addSku">添加</el-button>
      </template>
    </el-dialog>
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
.cell-title {
  font-weight: 600;
}
.cell-sub {
  font-size: 12px;
  color: #909399;
}
.pager {
  margin-top: 14px;
  justify-content: flex-end;
}
</style>
