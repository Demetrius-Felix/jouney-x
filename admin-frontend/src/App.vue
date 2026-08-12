<script setup>
import { useRoute } from 'vue-router'
import { computed } from 'vue'

const route = useRoute()
const showLayout = computed(() => route.meta?.layout !== 'blank')
</script>

<template>
  <router-view v-if="!showLayout" />
  <router-view v-else />
</template>
