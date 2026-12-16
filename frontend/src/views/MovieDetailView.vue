<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, ArrowRight, Tickets } from '@element-plus/icons-vue'

import PosterImage from '@/components/PosterImage.vue'
import { fetchMovieDetail } from '@/api/movies'
import { resolveErrorMessage } from '@/utils/error'
import {
  formatDuration,
  formatMonthDay,
  formatPrice,
  formatTime,
  formatWeekday,
  hallTypeTagType,
  movieStatusClass,
  showtimeStatusLabel,
  showtimeStatusTagType,
} from '@/utils/format'
import { unwrapData } from '@/utils/response'

const route = useRoute()
const router = useRouter()

const movie = ref(null)
const loading = ref(true)
const errorMessage = ref('')

let requestSequence = 0

const showtimeGroups = computed(() => {
  const groups = []
  for (const showtime of movie.value?.showtimes || []) {
    const key = String(showtime.startTime).slice(0, 10)
    let group = groups.find((item) => item.key === key)
    if (!group) {
      group = {
        key,
        label: formatMonthDay(showtime.startTime),
        weekday: formatWeekday(showtime.startTime),
        items: [],
      }
      groups.push(group)
    }
    group.items.push(showtime)
  }
  return groups
})

function movieGenreList(genre) {
  return String(genre || '')
    .split('/')
    .map((item) => item.trim())
    .filter(Boolean)
}

async function loadMovie() {
  const sequence = ++requestSequence
  loading.value = true
  errorMessage.value = ''
  movie.value = null

  try {
    const data = unwrapData(await fetchMovieDetail(route.params.id), '电影详情加载失败')
    if (sequence !== requestSequence) {
      return
    }
    movie.value = data
  } catch (error) {
    if (sequence !== requestSequence) {
      return
    }
    errorMessage.value = resolveErrorMessage(error, '电影详情加载失败')
  } finally {
    if (sequence === requestSequence) {
      loading.value = false
    }
  }
}

function handleChooseShowtime(showtime) {
  if (showtime.status !== 'ON_SALE') {
    ElMessage.warning('该场次暂不可选')
    return
  }
  router.push({ name: 'seat-selection', params: { showtimeId: showtime.id } })
}

watch(
  () => route.params.id,
  () => {
    loadMovie()
  },
  { immediate: true },
)
</script>

<template>
  <div class="detail-page">
    <div class="detail-content">
      <router-link class="back-link" :to="{ name: 'home' }">
        <el-icon><ArrowLeft /></el-icon>
        返回电影广场
      </router-link>

      <div v-if="loading" class="detail-state" role="status">
        <span class="detail-spinner"></span>
        <p>正在加载电影详情…</p>
      </div>

      <div v-else-if="errorMessage" class="detail-state detail-state--error" role="alert">
        <p>{{ errorMessage }}</p>
        <el-button type="primary" @click="loadMovie">重新加载</el-button>
      </div>

      <template v-else-if="movie">
        <section class="movie-hero" aria-labelledby="movie-title">
          <div class="movie-poster">
            <PosterImage :src="movie.posterUrl" :alt="`${movie.title} 海报`" :title="movie.title" />
          </div>

          <div class="movie-info">
            <div class="movie-info__top">
              <span class="movie-status" :class="movieStatusClass(movie.status)">
                {{ movie.status }}
              </span>
              <span class="movie-info__score">
                <span aria-hidden="true">★</span>
                {{ Number(movie.rating).toFixed(1) }}
              </span>
              <div class="movie-info__genres">
                <span v-for="genre in movieGenreList(movie.genre)" :key="genre">{{ genre }}</span>
              </div>
            </div>

            <h1 id="movie-title">{{ movie.title }}</h1>

            <dl class="movie-facts">
              <div>
                <dt>导演</dt>
                <dd>{{ movie.director }}</dd>
              </div>
              <div>
                <dt>类型</dt>
                <dd>{{ movie.genre }}</dd>
              </div>
              <div class="movie-facts__wide">
                <dt>主演</dt>
                <dd>{{ movie.actors }}</dd>
              </div>
              <div>
                <dt>时长</dt>
                <dd>{{ formatDuration(movie.durationMinutes) }}</dd>
              </div>
              <div>
                <dt>上映日期</dt>
                <dd>{{ movie.releaseDate }}</dd>
              </div>
              <div class="movie-facts__wide">
                <dt>评分</dt>
                <dd class="movie-rating">
                  <span aria-hidden="true">★</span>
                  {{ Number(movie.rating).toFixed(1) }}
                </dd>
              </div>
            </dl>

            <div class="movie-synopsis">
              <h2>剧情简介</h2>
              <p>{{ movie.description }}</p>
            </div>
          </div>
        </section>

        <section class="showtimes-section" aria-labelledby="showtimes-title">
          <div class="section-heading">
            <div>
              <p class="eyebrow">SHOWTIMES</p>
              <h2 id="showtimes-title">未来场次</h2>
            </div>
            <p class="showtimes-note">
              <template v-if="movie.showtimes?.length">
                共 {{ movie.showtimes.length }} 场未来场次，
              </template>
              选择场次后进入选座页面，座位状态实时同步。
            </p>
          </div>

          <div v-if="showtimeGroups.length" class="showtime-days">
            <section v-for="group in showtimeGroups" :key="group.key" class="showtime-day">
              <header class="showtime-day__head">
                <span class="showtime-day__date">{{ group.label }}</span>
                <span class="showtime-day__weekday">{{ group.weekday }}</span>
                <span class="showtime-day__count">{{ group.items.length }} 场</span>
              </header>

              <div class="showtime-list">
                <article v-for="showtime in group.items" :key="showtime.id" class="showtime-row">
                  <div class="showtime-row__when">
                    <strong>
                      {{ formatTime(showtime.startTime) }} - {{ formatTime(showtime.endTime) }}
                    </strong>
                    <span class="showtime-row__caption">放映时间</span>
                  </div>

                  <div class="showtime-row__hall">
                    <span class="showtime-row__hall-name">{{ showtime.hallName }}</span>
                    <el-tag
                      :type="hallTypeTagType(showtime.hallType)"
                      effect="dark"
                      round
                      size="small"
                    >
                      {{ showtime.hallType }}
                    </el-tag>
                  </div>

                  <div class="showtime-row__status">
                    <el-tag
                      :type="showtimeStatusTagType(showtime.status)"
                      effect="dark"
                      round
                      size="small"
                    >
                      {{ showtimeStatusLabel(showtime.status) }}
                    </el-tag>
                  </div>

                  <div class="showtime-row__price">{{ formatPrice(showtime.price) }}</div>

                  <el-button
                    class="showtime-row__action"
                    type="primary"
                    :disabled="showtime.status !== 'ON_SALE'"
                    @click="handleChooseShowtime(showtime)"
                  >
                    选择场次
                    <el-icon class="el-icon--right"><ArrowRight /></el-icon>
                  </el-button>
                </article>
              </div>
            </section>
          </div>

          <div v-else class="detail-state detail-state--small">
            <el-icon :size="28"><Tickets /></el-icon>
            <p>该影片暂无未来场次，敬请期待后续排片。</p>
          </div>
        </section>
      </template>
    </div>
  </div>
</template>

<style scoped>
.detail-page {
  position: relative;
  min-height: 100vh;
  padding: 0 clamp(20px, 5vw, 48px) 72px;
  overflow: hidden;
  color: #f2ece0;
  background:
    radial-gradient(circle at 85% 2%, rgba(229, 173, 75, 0.13), transparent 26rem),
    radial-gradient(circle at 5% 58%, rgba(150, 40, 52, 0.15), transparent 26rem),
    linear-gradient(180deg, #080b12 0%, #0b0f18 46%, #080b12 100%);
}

.detail-page::before {
  position: absolute;
  inset: 0;
  pointer-events: none;
  content: '';
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.024) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.024) 1px, transparent 1px);
  background-size: 72px 72px;
  -webkit-mask-image: linear-gradient(180deg, rgba(0, 0, 0, 0.55), transparent 55%);
  mask-image: linear-gradient(180deg, rgba(0, 0, 0, 0.55), transparent 55%);
}

.detail-content {
  position: relative;
  z-index: 1;
  max-width: 1200px;
  padding-top: clamp(26px, 4vw, 44px);
  margin: 0 auto;
}

.back-link {
  display: inline-flex;
  gap: 7px;
  align-items: center;
  margin-bottom: 22px;
  font-size: 13px;
  font-weight: 600;
  color: var(--muted);
  transition: color 0.2s ease;
}

.back-link:hover {
  color: var(--gold);
}

.detail-state {
  display: flex;
  flex-direction: column;
  gap: 14px;
  align-items: center;
  justify-content: center;
  min-height: 280px;
  padding: 36px 24px;
  color: var(--muted);
  text-align: center;
  background: rgba(255, 255, 255, 0.025);
  border: 1px dashed rgba(255, 255, 255, 0.12);
  border-radius: 20px;
}

.detail-state p {
  max-width: 460px;
  margin: 0;
  font-size: 14px;
  line-height: 1.8;
}

.detail-state--error {
  border-color: rgba(232, 127, 114, 0.28);
}

.detail-state--small {
  min-height: 180px;
  padding: 28px 20px;
}

.detail-spinner {
  width: 30px;
  height: 30px;
  border: 2px solid rgba(255, 255, 255, 0.14);
  border-top-color: var(--gold);
  border-radius: 50%;
  animation: detail-spin 0.8s linear infinite;
}

.movie-hero {
  display: grid;
  grid-template-columns: minmax(220px, 300px) minmax(0, 1fr);
  gap: clamp(24px, 4vw, 44px);
  align-items: start;
  padding: clamp(22px, 3.4vw, 34px);
  background: linear-gradient(160deg, rgba(24, 30, 43, 0.94), rgba(11, 15, 23, 0.97));
  border: 1px solid rgba(255, 255, 255, 0.09);
  border-radius: 24px;
  box-shadow: 0 24px 70px rgba(0, 0, 0, 0.28);
}

.movie-poster {
  aspect-ratio: 2 / 3;
  overflow: hidden;
  background: #0b111a;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.4);
}

.movie-info__top {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.movie-info__score {
  display: inline-flex;
  gap: 4px;
  align-items: center;
  padding: 5px 9px;
  font-family: Georgia, serif;
  font-size: 14px;
  font-weight: 600;
  line-height: 1;
  color: #ffd58a;
  background: rgba(240, 195, 106, 0.08);
  border: 1px solid rgba(240, 195, 106, 0.22);
  border-radius: 999px;
}

.movie-info__score span {
  font-size: 12px;
}

.movie-info__genres {
  display: flex;
  flex: 1 0 100%;
  flex-wrap: wrap;
  gap: 6px;
}

.movie-info__genres span {
  padding: 4px 9px;
  font-size: 11px;
  color: #dbc08d;
  background: rgba(240, 195, 106, 0.06);
  border: 1px solid rgba(240, 195, 106, 0.18);
  border-radius: 999px;
}

.movie-info h1 {
  margin: 18px 0 22px;
  font-family: var(--font-serif);
  font-size: clamp(34px, 4vw, 54px);
  font-weight: 700;
  line-height: 1.2;
  letter-spacing: -0.01em;
  color: #f9f4e9;
  overflow-wrap: anywhere;
}

.movie-facts {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px 28px;
  padding: 20px 0 0;
  margin: 0;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.movie-facts > div {
  min-width: 0;
}

.movie-facts__wide {
  grid-column: span 2;
}

.movie-facts dt {
  margin-bottom: 5px;
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.08em;
  color: var(--faint);
}

.movie-facts dd {
  margin: 0;
  font-size: 14px;
  line-height: 1.75;
  color: #dde2ea;
  overflow-wrap: anywhere;
}

.movie-rating {
  display: inline-flex;
  gap: 5px;
  align-items: center;
  font-family: Georgia, serif;
  font-size: 22px !important;
  font-weight: 600;
  color: #ffd58a !important;
}

.movie-rating span {
  font-size: 16px;
}

.movie-synopsis {
  padding-top: 22px;
  margin-top: 22px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.movie-synopsis h2 {
  margin: 0 0 10px;
  font-family: var(--font-serif);
  font-size: 19px;
  font-weight: 600;
  color: #f1eadc;
}

.movie-synopsis p {
  margin: 0;
  font-size: 14px;
  line-height: 1.95;
  color: #aeb7c6;
}

.showtimes-section {
  margin-top: clamp(34px, 5vw, 48px);
}

.section-heading {
  display: flex;
  flex-wrap: wrap;
  gap: 14px 28px;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 20px;
}

.eyebrow {
  margin: 0 0 8px;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.2em;
  color: var(--gold);
}

.section-heading h2 {
  margin: 0;
  font-family: var(--font-serif);
  font-size: clamp(26px, 3vw, 36px);
  font-weight: 700;
  color: #f5efe3;
}

.showtimes-note {
  max-width: 420px;
  margin: 0;
  font-size: 12px;
  line-height: 1.8;
  color: var(--faint);
}

.showtime-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.showtime-days {
  display: flex;
  flex-direction: column;
  gap: 26px;
}

.showtime-day__head {
  display: flex;
  gap: 10px;
  align-items: baseline;
  padding-bottom: 9px;
  margin-bottom: 12px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.showtime-day__date {
  font-family: var(--font-serif);
  font-size: 22px;
  font-weight: 700;
  color: #f0d7a6;
}

.showtime-day__weekday {
  font-size: 12px;
  color: var(--muted);
}

.showtime-day__count {
  margin-left: auto;
  font-size: 11px;
  letter-spacing: 0.04em;
  color: var(--faint);
}

.showtime-row {
  display: grid;
  grid-template-columns: minmax(150px, 0.9fr) minmax(170px, 1fr) auto auto auto;
  gap: 16px;
  align-items: center;
  padding: 16px 20px;
  background: linear-gradient(160deg, rgba(24, 30, 43, 0.86), rgba(11, 15, 23, 0.94));
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  transition:
    border-color 0.2s ease,
    background 0.2s ease;
}

.showtime-row:hover {
  background: linear-gradient(160deg, rgba(29, 36, 51, 0.92), rgba(13, 18, 27, 0.96));
  border-color: rgba(240, 195, 106, 0.25);
}

.showtime-row__when {
  display: flex;
  flex-direction: column;
  gap: 5px;
  min-width: 0;
}

.showtime-row__when strong {
  font-family: var(--font-serif);
  font-size: 18px;
  font-weight: 700;
  color: #f4eee2;
}

.showtime-row__caption {
  font-size: 11px;
  letter-spacing: 0.06em;
  color: var(--faint);
}

.showtime-row__hall {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
  min-width: 0;
}

.showtime-row__hall-name {
  font-size: 14px;
  color: #e1e6ee;
}

.showtime-row__status {
  display: flex;
  justify-content: flex-start;
}

.showtime-row__price {
  font-family: Georgia, serif;
  font-size: 22px;
  font-weight: 600;
  color: #ffd58a;
  white-space: nowrap;
}

.showtime-row__action {
  min-width: 118px;
  font-weight: 700;
  border-radius: 10px;
}

@keyframes detail-spin {
  to {
    transform: rotate(360deg);
  }
}

@media (max-width: 960px) {
  .movie-hero {
    grid-template-columns: minmax(180px, 240px) minmax(0, 1fr);
  }

  .showtime-row {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .showtime-row__status {
    justify-content: flex-start;
  }

  .showtime-row__price {
    justify-self: end;
  }

  .showtime-row__action {
    grid-column: span 2;
    width: 100%;
  }
}

@media (max-width: 640px) {
  .detail-page {
    padding: 0 18px 48px;
  }

  .movie-hero {
    grid-template-columns: 1fr;
    padding: 20px;
    border-radius: 20px;
  }

  .movie-poster {
    width: min(100%, 220px);
    margin: 0 auto;
  }

  .movie-facts {
    grid-template-columns: 1fr;
  }

  .movie-facts__wide {
    grid-column: auto;
  }

  .showtime-row {
    grid-template-columns: 1fr;
    gap: 12px;
    padding: 16px;
  }

  .showtime-row__price {
    justify-self: start;
  }

  .showtime-row__action {
    grid-column: auto;
  }
}

@media (prefers-reduced-motion: reduce) {
  .detail-page *,
  .detail-page *::before,
  .detail-page *::after {
    animation-duration: 0.01ms !important;
    transition-duration: 0.01ms !important;
  }
}
</style>
