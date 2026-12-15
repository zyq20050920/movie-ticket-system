<script setup>
import { computed, ref, watch } from 'vue'
import { Film } from '@element-plus/icons-vue'

const props = defineProps({
  src: {
    type: String,
    default: '',
  },
  alt: {
    type: String,
    default: '',
  },
  title: {
    type: String,
    default: '',
  },
})

const failed = ref(false)

const safeSrc = computed(() => props.src?.trim() || '')

watch(
  () => props.src,
  () => {
    failed.value = false
  },
)
</script>

<template>
  <div class="poster-image">
    <img
      v-if="safeSrc && !failed"
      :src="safeSrc"
      :alt="alt || title || '电影海报'"
      loading="lazy"
      @error="failed = true"
    />
    <div v-else class="poster-image__fallback" aria-label="暂无海报">
      <el-icon :size="28"><Film /></el-icon>
      <span>{{ title || '暂无海报' }}</span>
    </div>
  </div>
</template>

<style scoped>
.poster-image {
  width: 100%;
  height: 100%;
  overflow: hidden;
  background: linear-gradient(160deg, #1b2432, #0c111a);
}

.poster-image img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.poster-image__fallback {
  display: flex;
  flex-direction: column;
  gap: 10px;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  min-height: 140px;
  padding: 16px;
  font-size: 12px;
  line-height: 1.6;
  color: var(--faint);
  text-align: center;
}
</style>
