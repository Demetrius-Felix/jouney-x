<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  adminPageHotels, adminCreateHotel, adminUpdateHotel, adminUpdateHotelStatus,
  adminListRoomTypes, adminAddRoomType, adminUpdateRoomType, adminUpdateRoomTypeStatus,
} from '@/api/admin'

const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const keyword = ref('')
const loading = ref(false)

const dialogVisible = ref(false)
const editing = ref(null)
const form = reactive({
  name: '', city: '', district: '', address: '', starLevel: 4, phone: '',
  coverImage: '', description: '', facilities: '',
})

const roomDialog = ref(false)
const hotelTarget = ref(null)
const roomForm = reactive({
  name: '', bedType: '', area: 25, capacity: 2, price: 0, breakfast: '', stock: 20,
})
const roomTypes = ref([])

const load = async () => {
  loading.value = true
  try {
    const res = await adminPageHotels({ page: page.value, pageSize, keyword: keyword.value || undefined })
    list.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

const openEdit = (row) => {
  editing.value = row || null
  Object.assign(form, row || {
    name: '', city: '', district: '', address: '', starLevel: 4, phone: '',
    coverImage: '', description: '', facilities: '',
  })
  dialogVisible.value = true
}

const save = async () => {
  const payload = {
    name: form.name, city: form.city, district: form.district, address: form.address,
    starLevel: form.starLevel, phone: form.phone, coverImage: form.coverImage,
    description: form.description, facilities: form.facilities,
  }
  if (editing.value) {
    await adminUpdateHotel(editing.value.id, payload)
    ElMessage.success('已保存')
  } else {
    await adminCreateHotel(payload)
    ElMessage.success('已创建')
  }
  dialogVisible.value = false
  load()
}

const toggleStatus = async (row) => {
  const next = row.status === 1 ? 0 : 1
  await adminUpdateHotelStatus(row.id, next)
  ElMessage.success(next === 1 ? '已恢复营业' : '已停业')
  load()
}

const openRoom = (row) => {
  hotelTarget.value = row
  Object.assign(roomForm, { name: '', bedType: '', area: 25, capacity: 2, price: 0, breakfast: '', stock: 20 })
  roomDialog.value = true
}

const addRoom = async () => {
  if (!roomForm.name || roomForm.price <= 0) {
    return ElMessage.warning('请填写房型名称与价格')
  }
  await adminAddRoomType(hotelTarget.value.id, { ...roomForm })
  ElMessage.success('房型已添加')
  roomDialog.value = false
}

const loadRoomTypes = async (row) => {
  roomTypes.value = (await adminListRoomTypes(row.id)) || []
}

const editRoom = async (room) => {
  const { value } = await ElMessageBox.prompt('修改挂牌价', '编辑房型', { inputValue: String(room.price) })
  if (value != null) {
    await adminUpdateRoomType(room.id, {
      name: room.name, bedType: room.bedType, area: room.area, capacity: room.capacity,
      price: Number(value), breakfast: room.breakfast, stock: room.stock,
    })
    ElMessage.success('已更新')
  }
}

const toggleRoomStatus = async (room) => {
  const next = room.status === 1 ? 0 : 1
  await adminUpdateRoomTypeStatus(room.id, next)
  ElMessage.success(next === 1 ? '已上架' : '已下架')
}

onMounted(load)
</script>

<template>
  <div class="admin-section">
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索酒店名称" clearable style="width: 240px" @keyup.enter="page = 1; load()" />
      <el-button @click="page = 1; load()">查询</el-button>
      <el-button type="primary" @click="openEdit(null)">+ 新增酒店</el-button>
    </div>

    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="酒店" min-width="180">
        <template #default="{ row }">
          <div class="cell-title">{{ row.name }}</div>
          <div class="cell-sub">{{ row.city }} {{ row.district }} · {{ '★'.repeat(row.starLevel) }}</div>
        </template>
      </el-table-column>
      <el-table-column prop="score" label="评分" width="80" />
      <el-table-column prop="minPrice" label="最低价" width="90">
        <template #default="{ row }">¥{{ row.minPrice ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '营业' : '停业' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="260" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="primary" @click="openRoom(row)">加房型</el-button>
          <el-button link type="warning" @click="toggleStatus(row)">{{ row.status === 1 ? '停业' : '营业' }}</el-button>
          <el-popover trigger="click" width="360" @show="loadRoomTypes(row)">
            <template #reference>
              <el-button link type="info">房型</el-button>
            </template>
            <div class="pop">
              <div v-for="room in roomTypes" :key="room.id" class="pop-row">
                <div>
                  <div class="pop-name">{{ room.name }}</div>
                  <div class="pop-sub">{{ room.bedType }} · {{ room.area }}㎡ · 库存{{ room.stock }}</div>
                </div>
                <div class="pop-ops">
                  <span class="pop-price">¥{{ room.price }}</span>
                  <el-button link type="primary" @click="editRoom(room)">改价</el-button>
                  <el-button link :type="room.status === 1 ? 'warning' : 'success'" @click="toggleRoomStatus(room)">
                    {{ room.status === 1 ? '下架' : '上架' }}
                  </el-button>
                </div>
              </div>
              <el-empty v-if="!roomTypes.length" description="暂无房型" :image-size="60" />
            </div>
          </el-popover>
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

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑酒店' : '新增酒店'" width="560px">
      <el-form label-width="90px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="城市"><el-input v-model="form.city" style="width: 200px" /></el-form-item>
        <el-form-item label="区县"><el-input v-model="form.district" style="width: 200px" /></el-form-item>
        <el-form-item label="地址"><el-input v-model="form.address" /></el-form-item>
        <el-form-item label="星级">
          <el-rate v-model="form.starLevel" :max="5" />
        </el-form-item>
        <el-form-item label="电话"><el-input v-model="form.phone" style="width: 240px" /></el-form-item>
        <el-form-item label="封面图"><el-input v-model="form.coverImage" placeholder="URL" /></el-form-item>
        <el-form-item label="简介"><el-input v-model="form.description" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="设施"><el-input v-model="form.facilities" placeholder="逗号分隔" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="roomDialog" :title="`为「${hotelTarget?.name}」添加房型`" width="440px">
      <el-form label-width="90px">
        <el-form-item label="房型名称"><el-input v-model="roomForm.name" placeholder="如：豪华大床房" /></el-form-item>
        <el-form-item label="床型"><el-input v-model="roomForm.bedType" placeholder="大床/双床" /></el-form-item>
        <el-form-item label="面积">
          <el-input-number v-model="roomForm.area" :min="5" /> ㎡
        </el-form-item>
        <el-form-item label="可住人数"><el-input-number v-model="roomForm.capacity" :min="1" :max="8" /></el-form-item>
        <el-form-item label="价格"><el-input-number v-model="roomForm.price" :min="0.01" :precision="2" /></el-form-item>
        <el-form-item label="早餐"><el-input v-model="roomForm.breakfast" placeholder="含早/无早" /></el-form-item>
        <el-form-item label="房间数"><el-input-number v-model="roomForm.stock" :min="1" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roomDialog = false">取消</el-button>
        <el-button type="primary" @click="addRoom">添加</el-button>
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
.pop {
  max-height: 320px;
  overflow-y: auto;
}
.pop-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 4px;
  border-bottom: 1px solid #f0f2f5;
}
.pop-name {
  font-weight: 600;
}
.pop-sub {
  font-size: 12px;
  color: #909399;
}
.pop-ops {
  display: flex;
  align-items: center;
  gap: 4px;
}
.pop-price {
  color: #f56c6c;
  font-weight: 600;
  margin-right: 6px;
}
</style>
