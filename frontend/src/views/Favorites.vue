<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageFavorites, removeFavorite } from '@/api/order'

const router = useRouter()
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = 12
const loading = ref(false)
const filter = ref('')

const typeMap = { 1: '景点', 2: '酒店' }

const load = async () => {
  loading.value = true
  try {
    const res = await pageFavorites({ page: page.value, pageSize, targetType: filter.value || undefined })
    list.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

const go = (f) => {
  router.push(f.targetType === 1 ? `/attractions/${f.targetId}` : `/hotels/${f.targetId}`)
}

const remove = async (f) => {
  await ElMessageBox.confirm('确认取消收藏？', '提示', { type: 'warning' })
  await removeFavorite(f.targetType, f.targetId)
  ElMessage.success('已取消收藏')
  load()
}

onMounted(load)
</script>

<template>
  <div class="jx-page">
    <div class="jx-page-head">
      <h2>我的收藏</h2>
      <el-radio-group v-model="filter" @change="page = 1; load()">
        <el-radio-button value="">全部</el-radio-button>
        <el-radio-button value="1">景点</el-radio-button>
        <el-radio-button value="2">酒店</el-radio-button>
      </el-radio-group>
    </div>

    <div v-loading="loading" class="fav-grid">
      <el-card v-for="f in list" :key="f.id" shadow="hover" class="fav-card" @click="go(f)">
        <div class="cover">
          <img v-if="f.coverImage" :src="f.coverImage" :alt="f.targetName" @error="(e) => e.target.style.display = 'none'" />
          <div v-else class="placeholder">{{ f.targetName?.charAt(0) }}</div>
          <el-tag size="small" class="type-tag">{{ typeMap[f.targetType] }}</el-tag>
        </div>
        <div class="info">
          <div class="name">{{ f.targetName }}</div>
          <div class="time">{{ f.createTime }}</div>
        </div>
        <el-button
          class="remove-btn"
          size="small"
          type="danger"
          plain
          @click.stop="remove(f)"
        >取消收藏</el-button>
      </el-card>
      <el-empty v-if="!loading && !list.length" class="empty" description="还没有收藏，去首页发现精彩吧～" />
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
  </div>
</template>

<style scoped>
.fav-page {
  max-width: 1100px;
  margin: 0 auto;
  padding: 24px 16px;
}
.page-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
.page-head h2 {
  margin: 0;
}
.fav-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 16px;
  min-height: 200px;
}
.fav-card {
  cursor: pointer;
  overflow: hidden;
  padding: 0;
}
.cover {
  height: 140px;
  position: relative;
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
  font-size: 44px;
  color: #c0c4cc;
  background: linear-gradient(135deg, #e6f4ff, #f6ffed);
}
.type-tag {
  position: absolute;
  top: 8px;
  left: 8px;
}
.info {
  padding: 10px 12px 4px;
}
.name {
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.time {
  color: #c0c4cc;
  font-size: 12px;
  margin-top: 2px;
}
.remove-btn {
  margin: 8px 12px 12px;
}
.empty {
  grid-column: 1 / -1;
}
.pager {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
