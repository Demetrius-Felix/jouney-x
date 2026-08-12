<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  adminPageTransports, adminCreateTransport, adminUpdateTransport, adminUpdateTransportStatus,
  adminListSeats, adminAddSeat, adminUpdateSeat, adminUpdateSeatStatus,
} from '@/api/admin'

const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const typeFilter = ref('')
const loading = ref(false)

const dialogVisible = ref(false)
const editing = ref(null)
const form = reactive({
  type: 1, code: '', fromCity: '', toCity: '', fromStation: '', toStation: '',
  departTime: '', arriveTime: '', carrier: '',
})

const seatDialog = ref(false)
const transportTarget = ref(null)
const seatForm = reactive({ seatType: '', price: 0, totalStock: 0 })
const seats = ref([])

const load = async () => {
  loading.value = true
  try {
    const res = await adminPageTransports({
      page: page.value, pageSize, type: typeFilter.value || undefined,
    })
    list.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

const openEdit = (row) => {
  editing.value = row || null
  Object.assign(form, row || {
    type: 1, code: '', fromCity: '', toCity: '', fromStation: '', toStation: '',
    departTime: '', arriveTime: '', carrier: '',
  })
  dialogVisible.value = true
}

const save = async () => {
  if (!form.code || !form.fromCity || !form.toCity || !form.departTime || !form.arriveTime) {
    return ElMessage.warning('请填写完整的班次信息')
  }
  const payload = {
    type: form.type, code: form.code, fromCity: form.fromCity, toCity: form.toCity,
    fromStation: form.fromStation || null, toStation: form.toStation || null,
    departTime: form.departTime, arriveTime: form.arriveTime, carrier: form.carrier || null,
  }
  if (editing.value) {
    await adminUpdateTransport(editing.value.id, payload)
    ElMessage.success('已保存')
  } else {
    await adminCreateTransport(payload)
    ElMessage.success('已创建')
  }
  dialogVisible.value = false
  load()
}

const toggleStatus = async (row) => {
  const next = row.status === 1 ? 0 : 1
  await adminUpdateTransportStatus(row.id, next)
  ElMessage.success(next === 1 ? '已上架' : '已停售')
  load()
}

const openSeat = (row) => {
  transportTarget.value = row
  Object.assign(seatForm, { seatType: '', price: 0, totalStock: 0 })
  seatDialog.value = true
}

const addSeat = async () => {
  if (!seatForm.seatType || seatForm.price <= 0) {
    return ElMessage.warning('请填写舱位名称与价格')
  }
  await adminAddSeat(transportTarget.value.id, { ...seatForm })
  ElMessage.success('舱位已添加')
  seatDialog.value = false
}

const loadSeats = async (row) => {
  seats.value = (await adminListSeats(row.id)) || []
}

const editSeat = async (seat) => {
  const { value } = await ElMessageBox.prompt('修改票价', '编辑舱位', { inputValue: String(seat.price) })
  if (value != null) {
    await adminUpdateSeat(seat.id, {
      seatType: seat.seatType, price: Number(value), totalStock: seat.totalStock,
    })
    ElMessage.success('已更新')
  }
}

const toggleSeatStatus = async (seat) => {
  const next = seat.status === 1 ? 0 : 1
  await adminUpdateSeatStatus(seat.id, next)
  ElMessage.success(next === 1 ? '已上架' : '已停售')
}

onMounted(load)
</script>

<template>
  <div class="admin-section">
    <div class="toolbar">
      <el-radio-group v-model="typeFilter" @change="page = 1; load()">
        <el-radio-button value="">全部</el-radio-button>
        <el-radio-button value="1">航班</el-radio-button>
        <el-radio-button value="2">火车</el-radio-button>
      </el-radio-group>
      <el-button type="primary" @click="openEdit(null)">+ 新增班次</el-button>
    </div>

    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="班次" min-width="180">
        <template #default="{ row }">
          <div class="cell-title">{{ row.code }} {{ row.typeDesc }}</div>
          <div class="cell-sub">{{ row.carrier || '-' }}</div>
        </template>
      </el-table-column>
      <el-table-column label="行程" min-width="150">
        <template #default="{ row }">
          {{ row.fromCity }} → {{ row.toCity }}
        </template>
      </el-table-column>
      <el-table-column label="出发/到达" min-width="200">
        <template #default="{ row }">
          <div class="cell-sub">{{ row.departTime }}</div>
          <div class="cell-sub">{{ row.arriveTime }}</div>
        </template>
      </el-table-column>
      <el-table-column prop="minPrice" label="最低价" width="90">
        <template #default="{ row }">¥{{ row.minPrice ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '在售' : '停售' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="primary" @click="openSeat(row)">加舱位</el-button>
          <el-button link type="warning" @click="toggleStatus(row)">{{ row.status === 1 ? '停售' : '在售' }}</el-button>
          <el-popover trigger="click" width="360" @show="loadSeats(row)">
            <template #reference>
              <el-button link type="info">舱位</el-button>
            </template>
            <div class="pop">
              <div v-for="seat in seats" :key="seat.id" class="pop-row">
                <div>
                  <div class="pop-name">{{ seat.seatType }}</div>
                  <div class="pop-sub">余票 {{ seat.remainStock }} / {{ seat.totalStock }}</div>
                </div>
                <div class="pop-ops">
                  <span class="pop-price">¥{{ seat.price }}</span>
                  <el-button link type="primary" @click="editSeat(seat)">改价</el-button>
                  <el-button link :type="seat.status === 1 ? 'warning' : 'success'" @click="toggleSeatStatus(seat)">
                    {{ seat.status === 1 ? '下架' : '上架' }}
                  </el-button>
                </div>
              </div>
              <el-empty v-if="!seats.length" description="暂无舱位" :image-size="60" />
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

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑班次' : '新增班次'" width="560px">
      <el-form label-width="90px">
        <el-form-item label="类型">
          <el-radio-group v-model="form.type">
            <el-radio :value="1">航班</el-radio>
            <el-radio :value="2">火车</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="班次号"><el-input v-model="form.code" placeholder="如 CA1234 / G102" style="width: 220px" /></el-form-item>
        <el-form-item label="出发城市"><el-input v-model="form.fromCity" style="width: 200px" /></el-form-item>
        <el-form-item label="到达城市"><el-input v-model="form.toCity" style="width: 200px" /></el-form-item>
        <el-form-item label="出发站"><el-input v-model="form.fromStation" placeholder="机场/车站" /></el-form-item>
        <el-form-item label="到达站"><el-input v-model="form.toStation" placeholder="机场/车站" /></el-form-item>
        <el-form-item label="出发时间">
          <el-date-picker v-model="form.departTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item label="到达时间">
          <el-date-picker v-model="form.arriveTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item label="承运方"><el-input v-model="form.carrier" placeholder="航司/铁路局" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="seatDialog" :title="`为「${transportTarget?.code}」添加舱位`" width="440px">
      <el-form label-width="90px">
        <el-form-item label="舱位名称"><el-input v-model="seatForm.seatType" placeholder="如：经济舱 / 二等座" /></el-form-item>
        <el-form-item label="价格"><el-input-number v-model="seatForm.price" :min="0.01" :precision="2" /></el-form-item>
        <el-form-item label="总库存"><el-input-number v-model="seatForm.totalStock" :min="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="seatDialog = false">取消</el-button>
        <el-button type="primary" @click="addSeat">添加</el-button>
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
