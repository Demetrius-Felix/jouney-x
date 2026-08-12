<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { pageReviews, reviewStats, createReview, toggleLike, deleteReview } from '@/api/order'
import { useUserStore } from '@/stores/user'

const props = defineProps({
  targetType: { type: Number, required: true },
  targetId: { type: [Number, String], required: true },
  targetName: { type: String, default: '' },
})

const router = useRouter()
const userStore = useUserStore()

const list = ref([])
const stats = ref({ avgRating: null, count: 0 })
const page = ref(1)
const total = ref(0)
const pageSize = 5
const loading = ref(false)

const dialogVisible = ref(false)
const reviewForm = ref({ rating: 5, content: '' })
const submitting = ref(false)

const load = async () => {
  loading.value = true
  try {
    const res = await pageReviews({
      page: page.value,
      pageSize,
      targetType: props.targetType,
      targetId: Number(props.targetId),
    })
    list.value = res.list
    total.value = res.total
    stats.value = await reviewStats(props.targetType, Number(props.targetId))
  } finally {
    loading.value = false
  }
}

const submitReview = async () => {
  if (!userStore.isLogin) {
    router.push({ path: '/login', query: { redirect: router.currentRoute.value.fullPath } })
    return
  }
  if (!reviewForm.value.content.trim()) {
    return ElMessage.warning('请填写评价内容')
  }
  submitting.value = true
  try {
    await createReview({
      targetType: props.targetType,
      targetId: Number(props.targetId),
      targetName: props.targetName,
      rating: reviewForm.value.rating,
      content: reviewForm.value.content.trim(),
    })
    ElMessage.success('评价成功')
    dialogVisible.value = false
    reviewForm.value = { rating: 5, content: '' }
    page.value = 1
    load()
  } finally {
    submitting.value = false
  }
}

const like = async (review) => {
  if (!userStore.isLogin) {
    router.push({ path: '/login', query: { redirect: router.currentRoute.value.fullPath } })
    return
  }
  review.liked = await toggleLike(review.id)
  review.likeCount += review.liked ? 1 : -1
}

const remove = async (review) => {
  await deleteReview(review.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>

<template>
  <div class="review-panel">
    <div class="review-header">
      <div class="summary">
        <span class="score">{{ stats.avgRating ?? '-' }}</span>
        <div class="summary-meta">
          <el-rate :model-value="stats.avgRating" disabled allow-half />
          <span class="count">共 {{ stats.count }} 条评价</span>
        </div>
      </div>
      <el-button type="primary" @click="dialogVisible = true">写评价</el-button>
    </div>

    <div v-loading="loading" class="review-list">
      <el-empty v-if="!list.length" description="暂无评价，快来抢沙发～" />
      <div v-for="review in list" :key="review.id" class="review-item">
        <el-avatar :size="36" :src="review.userAvatar">{{ review.userNickname?.charAt(0) }}</el-avatar>
        <div class="review-body">
          <div class="review-user">
            <span class="name">{{ review.userNickname }}</span>
            <el-rate :model-value="review.rating" disabled />
          </div>
          <div class="review-content">{{ review.content }}</div>
          <div class="review-images" v-if="review.images">
            <el-image
              v-for="(img, i) in review.images.split(',')"
              :key="i"
              :src="img"
              :preview-src-list="review.images.split(',')"
              fit="cover"
              class="review-img"
            />
          </div>
          <div class="review-actions">
            <span class="time">{{ review.createTime }}</span>
            <el-button link type="primary" @click="like(review)">
              👍 {{ review.likeCount }}{{ review.liked ? '（已赞）' : '' }}
            </el-button>
            <el-button
              v-if="userStore.userInfo?.userId === review.userId || userStore.isAdmin"
              link
              type="danger"
              @click="remove(review)"
            >删除</el-button>
          </div>
        </div>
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

    <el-dialog v-model="dialogVisible" title="发表评价" width="480px">
      <el-form label-position="top">
        <el-form-item label="评分">
          <el-rate v-model="reviewForm.rating" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input
            v-model="reviewForm.content"
            type="textarea"
            :rows="4"
            maxlength="2000"
            show-word-limit
            placeholder="分享你的体验…"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitReview">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.review-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
.summary {
  display: flex;
  align-items: center;
  gap: 12px;
}
.score {
  font-size: 32px;
  font-weight: 700;
  color: #f56c6c;
}
.summary-meta {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.count {
  font-size: 12px;
  color: #909399;
}
.review-item {
  display: flex;
  gap: 12px;
  padding: 14px 0;
  border-bottom: 1px solid #f0f2f5;
}
.review-body {
  flex: 1;
}
.review-user {
  display: flex;
  align-items: center;
  gap: 10px;
}
.name {
  font-weight: 600;
}
.review-content {
  margin: 6px 0;
  line-height: 1.6;
  white-space: pre-wrap;
}
.review-images {
  display: flex;
  gap: 8px;
  margin: 6px 0;
}
.review-img {
  width: 80px;
  height: 80px;
  border-radius: 6px;
}
.review-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 4px;
}
.time {
  font-size: 12px;
  color: #c0c4cc;
}
.pager {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>
