<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getUserMe, updateUserMe,
  listAddresses, addAddress, updateAddress, deleteAddress, setDefaultAddress,
  listTravelers, addTraveler, updateTraveler, deleteTraveler,
} from '@/api/auth'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

// ---------- 资料 ----------
const profile = ref({})
const saveProfile = async () => {
  await updateUserMe(profile.value)
  ElMessage.success('保存成功')
  userStore.userInfo = { ...userStore.userInfo, ...profile.value }
}

// ---------- 地址 ----------
const addresses = ref([])
const addressDialog = ref(false)
const editingAddress = ref(null)
const addressForm = reactive({ receiver: '', phone: '', province: '', city: '', district: '', detail: '', isDefault: 0 })

const openAddress = (a) => {
  editingAddress.value = a
  Object.assign(addressForm, a || { receiver: '', phone: '', province: '', city: '', district: '', detail: '', isDefault: 0 })
  addressDialog.value = true
}

const saveAddress = async () => {
  if (editingAddress.value) {
    await updateAddress(editingAddress.value.id, { ...addressForm })
  } else {
    await addAddress({ ...addressForm })
  }
  ElMessage.success('保存成功')
  addressDialog.value = false
  loadAddresses()
}

const delAddress = async (a) => {
  await ElMessageBox.confirm('确认删除该地址？', '提示', { type: 'warning' })
  await deleteAddress(a.id)
  loadAddresses()
}

const loadAddresses = async () => {
  addresses.value = await listAddresses()
}

// ---------- 旅客 ----------
const travelers = ref([])
const travelerDialog = ref(false)
const editingTraveler = ref(null)
const travelerForm = reactive({ name: '', idCardType: 0, idCard: '', phone: '', isDefault: 0 })

const openTraveler = (t) => {
  editingTraveler.value = t
  Object.assign(travelerForm, t || { name: '', idCardType: 0, idCard: '', phone: '', isDefault: 0 })
  travelerDialog.value = true
}

const saveTraveler = async () => {
  if (editingTraveler.value) {
    await updateTraveler(editingTraveler.value.id, { ...travelerForm })
  } else {
    await addTraveler({ ...travelerForm })
  }
  ElMessage.success('保存成功')
  travelerDialog.value = false
  loadTravelers()
}

const delTraveler = async (t) => {
  await ElMessageBox.confirm('确认删除该旅客？', '提示', { type: 'warning' })
  await deleteTraveler(t.id)
  loadTravelers()
}

const loadTravelers = async () => {
  travelers.value = await listTravelers()
}

onMounted(async () => {
  profile.value = await getUserMe()
  loadAddresses()
  loadTravelers()
})
</script>

<template>
  <div class="jx-page">
    <el-card shadow="never" class="profile-head">
      <el-avatar :size="72" :src="profile.avatar">{{ profile.nickname?.charAt(0) }}</el-avatar>
      <div class="profile-info">
        <div class="name">
          {{ profile.nickname }}
          <el-tag size="small" type="warning">Lv.{{ profile.level }}</el-tag>
        </div>
        <div class="meta">
          {{ profile.city || '未设置城市' }} · {{ profile.points }} 积分 · ID: {{ profile.id }}
        </div>
      </div>
    </el-card>

    <el-tabs class="profile-tabs">
      <el-tab-pane label="基本资料">
        <el-form label-width="80px" class="form">
          <el-form-item label="昵称">
            <el-input v-model="profile.nickname" style="width: 300px" />
          </el-form-item>
          <el-form-item label="头像">
            <el-input v-model="profile.avatar" placeholder="头像URL" style="width: 300px" />
          </el-form-item>
          <el-form-item label="性别">
            <el-radio-group v-model="profile.gender">
              <el-radio :value="1">男</el-radio>
              <el-radio :value="2">女</el-radio>
              <el-radio :value="0">保密</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="生日">
            <el-date-picker v-model="profile.birthday" type="date" value-format="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="城市">
            <el-input v-model="profile.city" placeholder="所在城市" style="width: 300px" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="saveProfile">保存</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>

      <el-tab-pane label="收货地址">
        <div class="addr-list">
          <el-card v-for="a in addresses" :key="a.id" shadow="never" class="addr-card">
            <div class="addr-main">
              <span class="receiver">{{ a.receiver }}</span>
              <el-tag v-if="a.isDefault === 1" size="small" type="primary">默认</el-tag>
              <span class="phone">{{ a.phone }}</span>
              <div class="addr-text">{{ a.province }}{{ a.city }}{{ a.district }} {{ a.detail }}</div>
            </div>
            <div class="addr-actions">
              <el-button size="small" @click="openAddress(a)">编辑</el-button>
              <el-button size="small" @click="delAddress(a)">删除</el-button>
              <el-button v-if="a.isDefault !== 1" size="small" type="primary" plain @click="setDefaultAddress(a.id); loadAddresses()">设为默认</el-button>
            </div>
          </el-card>
          <el-button type="primary" plain @click="openAddress(null)">+ 新增地址</el-button>
        </div>
      </el-tab-pane>

      <el-tab-pane label="常用旅客">
        <div class="addr-list">
          <el-card v-for="t in travelers" :key="t.id" shadow="never" class="addr-card">
            <div class="addr-main">
              <span class="receiver">{{ t.name }}</span>
              <el-tag v-if="t.isDefault === 1" size="small" type="primary">常用</el-tag>
              <span class="phone">{{ t.idCardType === 0 ? '身份证' : '护照' }}：{{ t.idCard }}</span>
              <div class="addr-text">{{ t.phone || '' }}</div>
            </div>
            <div class="addr-actions">
              <el-button size="small" @click="openTraveler(t)">编辑</el-button>
              <el-button size="small" @click="delTraveler(t)">删除</el-button>
            </div>
          </el-card>
          <el-button type="primary" plain @click="openTraveler(null)">+ 新增旅客</el-button>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 地址弹窗 -->
    <el-dialog v-model="addressDialog" :title="editingAddress ? '编辑地址' : '新增地址'" width="480px">
      <el-form label-width="80px">
        <el-form-item label="收货人"><el-input v-model="addressForm.receiver" /></el-form-item>
        <el-form-item label="电话"><el-input v-model="addressForm.phone" /></el-form-item>
        <el-form-item label="省市区">
          <div class="three">
            <el-input v-model="addressForm.province" placeholder="省" />
            <el-input v-model="addressForm.city" placeholder="市" />
            <el-input v-model="addressForm.district" placeholder="区县" />
          </div>
        </el-form-item>
        <el-form-item label="详细地址"><el-input v-model="addressForm.detail" /></el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="addressForm.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addressDialog = false">取消</el-button>
        <el-button type="primary" @click="saveAddress">保存</el-button>
      </template>
    </el-dialog>

    <!-- 旅客弹窗 -->
    <el-dialog v-model="travelerDialog" :title="editingTraveler ? '编辑旅客' : '新增旅客'" width="480px">
      <el-form label-width="80px">
        <el-form-item label="姓名"><el-input v-model="travelerForm.name" /></el-form-item>
        <el-form-item label="证件类型">
          <el-radio-group v-model="travelerForm.idCardType">
            <el-radio :value="0">身份证</el-radio>
            <el-radio :value="1">护照</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="证件号"><el-input v-model="travelerForm.idCard" /></el-form-item>
        <el-form-item label="电话"><el-input v-model="travelerForm.phone" /></el-form-item>
        <el-form-item label="设为常用">
          <el-switch v-model="travelerForm.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="travelerDialog = false">取消</el-button>
        <el-button type="primary" @click="saveTraveler">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.profile-page {
  max-width: 860px;
  margin: 0 auto;
  padding: 24px 16px;
}
.profile-head {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 16px;
}
.name {
  font-size: 22px;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 10px;
}
.meta {
  color: #909399;
  margin-top: 6px;
}
.profile-tabs {
  background: #fff;
  border-radius: 8px;
  padding: 0 20px 20px;
}
.form {
  margin-top: 12px;
}
.addr-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 12px;
}
.addr-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.receiver {
  font-weight: 600;
  margin-right: 10px;
}
.phone {
  color: #606266;
  margin-left: 10px;
}
.addr-text {
  color: #909399;
  font-size: 13px;
  margin-top: 4px;
}
.addr-actions {
  display: flex;
  gap: 4px;
}
.three {
  display: flex;
  gap: 8px;
  width: 100%;
}
</style>
