<script setup>
import { ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Star, StarFilled } from '@element-plus/icons-vue'
import { checkFavorite, addFavorite, removeFavorite } from '@/api/order'
import { useUserStore } from '@/stores/user'

const props = defineProps({
  targetType: { type: Number, required: true }, // 1景点 2酒店
  targetId: { type: [Number, String], required: true },
  targetName: { type: String, default: '' },
  coverImage: { type: String, default: '' },
})

const router = useRouter()
const userStore = useUserStore()
const liked = ref(false)
const loading = ref(false)

const load = async () => {
  if (!userStore.isLogin) return
  try {
    liked.value = await checkFavorite(props.targetType, Number(props.targetId))
  } catch (e) {
    // 未登录等场景忽略
  }
}

watch(() => props.targetId, load, { immediate: true })

const toggle = async () => {
  if (!userStore.isLogin) {
    router.push({ path: '/login', query: { redirect: router.currentRoute.value.fullPath } })
    return
  }
  loading.value = true
  try {
    if (liked.value) {
      await removeFavorite(props.targetType, Number(props.targetId))
      liked.value = false
      ElMessage.success('已取消收藏')
    } else {
      await addFavorite({
        targetType: props.targetType,
        targetId: Number(props.targetId),
        targetName: props.targetName,
        coverImage: props.coverImage,
      })
      liked.value = true
      ElMessage.success('收藏成功')
    }
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <el-button :type="liked ? 'warning' : 'default'" :loading="loading" @click="toggle">
    <el-icon style="margin-right: 4px">
      <StarFilled v-if="liked" />
      <Star v-else />
    </el-icon>
    {{ liked ? '已收藏' : '收藏' }}
  </el-button>
</template>
