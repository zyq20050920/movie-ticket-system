<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElInput, ElOption, ElPagination, ElSelect } from 'element-plus'
import { ArrowRight, Clock, Film, Monitor, Refresh, Search, Tickets } from '@element-plus/icons-vue'

import PosterImage from '@/components/PosterImage.vue'
import { fetchMovieGenres, fetchMovies } from '@/api/movies'
import { resolveErrorMessage } from '@/utils/error'
import { formatDuration, movieStatusClass } from '@/utils/format'
import { unwrapData } from '@/utils/response'

const PAGE_SIZE = 6
const statusOptions = ['热映', '即将上映', '已下架']

const route = useRoute()
const router = useRouter()

const filters = reactive({
  keyword: '',
  genre: '',
  status: '',
})
const genres = ref([])
const movies = ref([])
const total = ref(0)
const catalogSize = ref(null)
const page = ref(1)
const loading = ref(true)
const errorMessage = ref('')

let requestSequence = 0

function readQuery() {
  filters.keyword = typeof route.query.keyword === 'string' ? route.query.keyword.trim() : ''
  filters.genre = typeof route.query.genre === 'string' ? route.query.genre : ''
  filters.status =
    typeof route.query.status === 'string' && statusOptions.includes(route.query.status)
      ? route.query.status
      : ''
  const queryPage = Number(route.query.page)
  page.value = Number.isInteger(queryPage) && queryPage > 0 ? queryPage : 1
}

function buildQuery() {
  const query = {}
  const keyword = filters.keyword.trim()
  if (keyword) query.keyword = keyword
  if (filters.genre) query.genre = filters.genre
  if (filters.status) query.status = filters.status
  if (page.value > 1) query.page = String(page.value)
  return query
}

function normalizeQuery(query) {
  return Object.entries(query)
    .filter(([, value]) => value !== undefined && value !== null && value !== '')
    .map(([key, value]) => [key, Array.isArray(value) ? value.join(',') : String(value)])
    .sort(([left], [right]) => left.localeCompare(right))
}

function sameQuery(left, right) {
  return JSON.stringify(normalizeQuery(left)) === JSON.stringify(normalizeQuery(right))
}

async function loadMovies() {
  const sequence = ++requestSequence
  loading.value = true
  errorMessage.value = ''

  try {
    const params = {
      page: page.value,
      pageSize: PAGE_SIZE,
    }
    if (filters.keyword) params.keyword = filters.keyword
    if (filters.genre) params.genre = filters.genre
    if (filters.status) params.status = filters.status

    const data = unwrapData(await fetchMovies(params), '电影列表加载失败')
    if (sequence !== requestSequence) {
      return
    }

    movies.value = data.items || []
    total.value = data.total || 0

    if (data.totalPages > 0 && page.value > data.totalPages) {
      const nextQuery = buildQuery()
      delete nextQuery.page
      if (data.totalPages > 1) {
        nextQuery.page = String(data.totalPages)
      }
      await router.replace({ name: 'home', query: nextQuery })
    }
  } catch (error) {
    if (sequence !== requestSequence) {
      return
    }
    movies.value = []
    total.value = 0
    errorMessage.value = resolveErrorMessage(error, '电影列表加载失败')
  } finally {
    if (sequence === requestSequence) {
      loading.value = false
    }
  }
}

async function loadGenres() {
  try {
    const data = unwrapData(await fetchMovieGenres(), '类型加载失败')
    genres.value = Array.isArray(data) ? data : []
  } catch {
    genres.value = []
  }
}

async function loadCatalogSize() {
  try {
    const data = unwrapData(await fetchMovies({ page: 1, pageSize: 1 }), '电影总数加载失败')
    catalogSize.value = Number.isFinite(Number(data.total)) ? Number(data.total) : null
  } catch {
    catalogSize.value = null
  }
}

function movieGenreList(genre) {
  return String(genre || '')
    .split('/')
    .map((item) => item.trim())
    .filter(Boolean)
}

function applyFilters() {
  const target = {}
  const keyword = filters.keyword.trim()
  if (keyword) target.keyword = keyword
  if (filters.genre) target.genre = filters.genre
  if (filters.status) target.status = filters.status

  filters.keyword = keyword
  if (sameQuery(route.query, target)) {
    loadMovies()
    return
  }
  router.replace({ name: 'home', query: target })
}

function handleKeywordClear() {
  filters.keyword = ''
  applyFilters()
}

function handleReset() {
  filters.keyword = ''
  filters.genre = ''
  filters.status = ''
  page.value = 1
  if (Object.keys(route.query).length === 0) {
    loadMovies()
    return
  }
  router.replace({ name: 'home', query: {} })
}

function handlePageChange(nextPage) {
  const nextQuery = { ...route.query }
  delete nextQuery.page
  if (nextPage > 1) {
    nextQuery.page = String(nextPage)
  }
  router.replace({ name: 'home', query: nextQuery })
}

watch(
  () => route.query,
  () => {
    readQuery()
    loadMovies()
  },
  { immediate: true },
)

onMounted(() => {
  loadGenres()
  loadCatalogSize()
})
</script>

<template>
  <div class="plaza-page">
    <div class="plaza-content">
      <section class="plaza-hero" aria-labelledby="plaza-hero-title">
        <div class="plaza-hero__copy">
          <p class="eyebrow"><span></span> CINEMA SELECTION</p>
          <h1 id="plaza-hero-title">电影广场</h1>
          <p class="plaza-hero__slogan">把今晚，交给一场好电影。</p>
          <p class="plaza-hero__description">
            从科幻、动画到悬疑、爱情，精选真实电影海报与未来场次。在线选座，模拟支付，轻松出票。
          </p>
          <div class="plaza-hero__chips">
            <span>
              <el-icon><Film /></el-icon>
              <template v-if="catalogSize !== null">{{ catalogSize }} 部精选影片</template>
              <template v-else>多类型精选影片</template>
            </span>
            <span>
              <el-icon><Monitor /></el-icon>
              IMAX · 杜比 · 普通厅
            </span>
            <span>
              <el-icon><Tickets /></el-icon>
              在线选座 · 模拟出票
            </span>
          </div>
        </div>

        <div class="plaza-hero__posters" aria-hidden="true">
          <figure class="hero-poster hero-poster--left">
            <PosterImage
              src="/posters/the-wandering-earth-2.jpg"
              alt="流浪地球2 海报"
              title="流浪地球2"
            />
          </figure>
          <figure class="hero-poster hero-poster--center">
            <PosterImage src="/posters/ne-zha-2.jpg" alt="哪吒之魔童闹海 海报" title="哪吒之魔童闹海" />
          </figure>
          <figure class="hero-poster hero-poster--right">
            <PosterImage
              src="/posters/creation-of-the-gods.jpg"
              alt="封神第一部 海报"
              title="封神第一部"
            />
          </figure>
        </div>
      </section>

      <header class="plaza-header">
        <div>
          <p class="eyebrow"><span></span> NOW SHOWING</p>
          <h2 class="plaza-section-title">本周片单</h2>
          <p class="plaza-subtitle">
            按片名、类型或上映状态筛选，找到属于你的下一场电影。
          </p>
        </div>
        <div class="plaza-total" aria-live="polite">
          <strong>{{ total }}</strong>
          <span>部影片</span>
        </div>
      </header>

      <section class="plaza-filters" aria-label="电影搜索与筛选">
        <div class="filter-field filter-field--keyword">
          <span class="filter-label">片名搜索</span>
          <el-input
            v-model="filters.keyword"
            :prefix-icon="Search"
            placeholder="输入片名关键字"
            clearable
            maxlength="100"
            size="large"
            @keyup.enter="applyFilters"
            @clear="handleKeywordClear"
          />
        </div>

        <div class="filter-field">
          <span class="filter-label">影片类型</span>
          <el-select
            v-model="filters.genre"
            placeholder="全部类型"
            size="large"
            @change="applyFilters"
          >
            <el-option label="全部类型" value="" />
            <el-option v-for="item in genres" :key="item" :label="item" :value="item" />
          </el-select>
        </div>

        <div class="filter-field">
          <span class="filter-label">上映状态</span>
          <el-select
            v-model="filters.status"
            placeholder="全部状态"
            size="large"
            @change="applyFilters"
          >
            <el-option label="全部状态" value="" />
            <el-option v-for="item in statusOptions" :key="item" :label="item" :value="item" />
          </el-select>
        </div>

        <div class="filter-actions">
          <el-button type="primary" size="large" :icon="Search" @click="applyFilters">
            搜索
          </el-button>
          <el-button size="large" :icon="Refresh" @click="handleReset">重置</el-button>
        </div>
      </section>

      <div v-if="loading" class="plaza-state" role="status">
        <span class="plaza-spinner"></span>
        <p>正在加载影片…</p>
      </div>

      <div v-else-if="errorMessage" class="plaza-state plaza-state--error" role="alert">
        <p>{{ errorMessage }}</p>
        <el-button type="primary" @click="loadMovies">重新加载</el-button>
      </div>

      <div v-else-if="!movies.length" class="plaza-state">
        <el-icon :size="32"><Film /></el-icon>
        <p>没有找到符合条件的电影，换个关键词或筛选条件试试。</p>
        <el-button @click="handleReset">清空筛选</el-button>
      </div>

      <template v-else>
        <div class="movie-grid">
          <router-link
            v-for="movie in movies"
            :key="movie.id"
            class="movie-card"
            :to="{ name: 'movie-detail', params: { id: movie.id } }"
          >
            <div class="movie-card__poster">
              <PosterImage :src="movie.posterUrl" :alt="`${movie.title} 海报`" :title="movie.title" />
              <span class="movie-status movie-card__status" :class="movieStatusClass(movie.status)">
                {{ movie.status }}
              </span>
              <span class="movie-card__rating">
                <span aria-hidden="true">★</span>
                {{ Number(movie.rating).toFixed(1) }}
              </span>
            </div>
            <div class="movie-card__body">
              <h2>{{ movie.title }}</h2>
              <p class="movie-card__director">导演 · {{ movie.director }}</p>
              <div class="movie-card__genres">
                <span v-for="genre in movieGenreList(movie.genre)" :key="genre">{{ genre }}</span>
              </div>
              <div class="movie-card__meta">
                <span>
                  <el-icon><Clock /></el-icon>
                  {{ formatDuration(movie.durationMinutes) }}
                </span>
                <span class="movie-card__more">
                  查看详情
                  <el-icon><ArrowRight /></el-icon>
                </span>
              </div>
            </div>
          </router-link>
        </div>

        <div class="plaza-pagination">
          <el-pagination
            background
            layout="prev, pager, next"
            :total="total"
            :page-size="PAGE_SIZE"
            :current-page="page"
            @current-change="handlePageChange"
          />
        </div>
      </template>
    </div>
  </div>
</template>

<style scoped>
.plaza-page {
  position: relative;
  min-height: 100vh;
  padding: 0 clamp(20px, 5vw, 48px) 64px;
  overflow: hidden;
  color: #f2ece0;
  background:
    radial-gradient(circle at 86% 2%, rgba(229, 173, 75, 0.14), transparent 28rem),
    radial-gradient(circle at 4% 36%, rgba(150, 40, 52, 0.14), transparent 26rem),
    linear-gradient(180deg, #080b12 0%, #0b0f18 46%, #080b12 100%);
}

.plaza-page::before {
  position: absolute;
  inset: 0;
  pointer-events: none;
  content: '';
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.024) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.024) 1px, transparent 1px);
  background-size: 72px 72px;
  -webkit-mask-image: linear-gradient(180deg, rgba(0, 0, 0, 0.55), transparent 58%);
  mask-image: linear-gradient(180deg, rgba(0, 0, 0, 0.55), transparent 58%);
}

.plaza-content {
  position: relative;
  z-index: 1;
  max-width: 1260px;
  padding-top: clamp(34px, 5vw, 64px);
  margin: 0 auto;
}

.plaza-hero {
  position: relative;
  display: grid;
  grid-template-columns: minmax(0, 1.15fr) minmax(340px, 0.85fr);
  gap: clamp(20px, 4vw, 48px);
  align-items: center;
  min-height: 390px;
  padding: clamp(28px, 4vw, 48px);
  margin-bottom: 34px;
  overflow: hidden;
  background:
    radial-gradient(circle at 84% 18%, rgba(240, 195, 106, 0.16), transparent 17rem),
    radial-gradient(circle at 4% 92%, rgba(150, 40, 52, 0.18), transparent 20rem),
    linear-gradient(135deg, rgba(22, 28, 41, 0.97), rgba(8, 11, 18, 0.99));
  border: 1px solid rgba(255, 255, 255, 0.09);
  border-radius: 28px;
  box-shadow: 0 28px 85px rgba(0, 0, 0, 0.34);
  isolation: isolate;
}

.plaza-hero::before {
  position: absolute;
  inset: 0;
  pointer-events: none;
  content: '';
  background:
    linear-gradient(115deg, rgba(255, 255, 255, 0.04), transparent 38%),
    repeating-linear-gradient(
      90deg,
      rgba(255, 255, 255, 0.018) 0,
      rgba(255, 255, 255, 0.018) 1px,
      transparent 1px,
      transparent 74px
    );
  -webkit-mask-image: linear-gradient(90deg, rgba(0, 0, 0, 0.8), transparent 72%);
  mask-image: linear-gradient(90deg, rgba(0, 0, 0, 0.8), transparent 72%);
}

.plaza-hero__copy {
  position: relative;
  z-index: 2;
}

.plaza-hero h1 {
  margin: 0;
  font-family: var(--font-serif);
  font-size: clamp(48px, 5.3vw, 74px);
  font-weight: 700;
  line-height: 1.08;
  letter-spacing: -0.02em;
  color: #f9f4e9;
}

.plaza-hero__slogan {
  margin: 8px 0 0;
  font-family: var(--font-serif);
  font-size: clamp(22px, 2.4vw, 32px);
  font-weight: 600;
  line-height: 1.4;
  color: #f0d19a;
}

.plaza-hero__description {
  max-width: 570px;
  margin: 16px 0 0;
  font-size: 14px;
  line-height: 1.9;
  color: var(--muted);
}

.plaza-hero__chips {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 22px;
}

.plaza-hero__chips > span {
  display: inline-flex;
  gap: 7px;
  align-items: center;
  padding: 7px 11px;
  font-size: 11px;
  color: #ced7e3;
  background: rgba(255, 255, 255, 0.035);
  border: 1px solid rgba(255, 255, 255, 0.09);
  border-radius: 999px;
}

.plaza-hero__chips .el-icon {
  color: var(--gold);
}

.plaza-hero__posters {
  position: relative;
  z-index: 1;
  height: 330px;
  min-width: 0;
}

.hero-poster {
  position: absolute;
  top: 50%;
  aspect-ratio: 2 / 3;
  margin: 0;
  overflow: hidden;
  background: #0b111a;
  border: 1px solid rgba(255, 255, 255, 0.16);
  border-radius: 14px;
  box-shadow: 0 22px 50px rgba(0, 0, 0, 0.45);
}

.hero-poster--left {
  left: 1%;
  width: 43%;
  transform: translateY(-50%) rotate(-9deg);
}

.hero-poster--center {
  top: 47%;
  left: 27%;
  z-index: 1;
  width: 47%;
  border-color: rgba(240, 195, 106, 0.36);
  box-shadow:
    0 26px 65px rgba(0, 0, 0, 0.55),
    0 0 0 1px rgba(240, 195, 106, 0.16);
  transform: translateY(-50%) rotate(2deg);
}

.hero-poster--right {
  right: 0;
  width: 43%;
  transform: translateY(-50%) rotate(9deg);
}

.plaza-header {
  display: flex;
  flex-wrap: wrap;
  gap: 20px 32px;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 28px;
}

.eyebrow {
  display: flex;
  gap: 10px;
  align-items: center;
  margin: 0 0 12px;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.2em;
  color: var(--gold);
}

.eyebrow span {
  width: 26px;
  height: 1px;
  background: currentColor;
  opacity: 0.75;
}

.plaza-section-title {
  margin: 0;
  font-family: var(--font-serif);
  font-size: clamp(32px, 3.1vw, 44px);
  font-weight: 700;
  line-height: 1.15;
  letter-spacing: -0.02em;
  color: #f9f4e9;
}

.plaza-subtitle {
  max-width: 560px;
  margin: 14px 0 0;
  font-size: 15px;
  line-height: 1.8;
  color: var(--muted);
}

.plaza-total {
  display: flex;
  gap: 8px;
  align-items: baseline;
  padding-bottom: 4px;
  color: var(--faint);
}

.plaza-total strong {
  font-family: Georgia, serif;
  font-size: 42px;
  font-weight: 400;
  line-height: 1;
  color: var(--gold);
}

.plaza-total span {
  font-size: 13px;
}

.plaza-filters {
  display: grid;
  grid-template-columns: minmax(220px, 1.4fr) minmax(150px, 0.8fr) minmax(150px, 0.8fr) auto;
  gap: 14px;
  align-items: end;
  padding: 20px;
  margin-bottom: 28px;
  background: linear-gradient(160deg, rgba(24, 30, 43, 0.92), rgba(11, 15, 23, 0.96));
  border: 1px solid rgba(255, 255, 255, 0.09);
  border-radius: 18px;
  box-shadow: 0 18px 50px rgba(0, 0, 0, 0.2);
}

.filter-field {
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 0;
}

.filter-label {
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.04em;
  color: #98a3b5;
}

.filter-field :deep(.el-select) {
  width: 100%;
}

.filter-actions {
  display: flex;
  gap: 8px;
  align-items: center;
  padding-bottom: 1px;
}

.filter-actions .el-button + .el-button {
  margin-left: 0;
}

.plaza-state {
  display: flex;
  flex-direction: column;
  gap: 14px;
  align-items: center;
  justify-content: center;
  min-height: 320px;
  padding: 40px 24px;
  color: var(--muted);
  text-align: center;
  background: rgba(255, 255, 255, 0.025);
  border: 1px dashed rgba(255, 255, 255, 0.12);
  border-radius: 20px;
}

.plaza-state p {
  max-width: 440px;
  margin: 0;
  font-size: 14px;
  line-height: 1.8;
}

.plaza-state--error {
  border-color: rgba(232, 127, 114, 0.28);
}

.plaza-spinner {
  width: 30px;
  height: 30px;
  border: 2px solid rgba(255, 255, 255, 0.14);
  border-top-color: var(--gold);
  border-radius: 50%;
  animation: plaza-spin 0.8s linear infinite;
}

.movie-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 26px;
}

.movie-card {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  color: inherit;
  background: linear-gradient(165deg, rgba(24, 30, 43, 0.95), rgba(11, 15, 23, 0.98));
  border: 1px solid rgba(255, 255, 255, 0.09);
  border-radius: 20px;
  box-shadow: 0 18px 50px rgba(0, 0, 0, 0.24);
  transition:
    transform 0.25s ease,
    border-color 0.25s ease,
    box-shadow 0.25s ease;
}

.movie-card:hover {
  border-color: rgba(240, 195, 106, 0.44);
  box-shadow: 0 30px 82px rgba(0, 0, 0, 0.4);
  transform: translateY(-8px);
}

.movie-card:focus-visible {
  outline: 2px solid var(--gold);
  outline-offset: 3px;
}

.movie-card__poster {
  position: relative;
  aspect-ratio: 2 / 3;
  overflow: hidden;
  background: #0b111a;
}

.movie-card__poster::after {
  position: absolute;
  inset: 0;
  pointer-events: none;
  content: '';
  background: linear-gradient(180deg, rgba(3, 6, 12, 0.28) 0%, transparent 26%, transparent 68%, rgba(3, 6, 12, 0.55) 100%);
}

.movie-card__poster :deep(img) {
  transition: transform 0.45s ease;
}

.movie-card:hover .movie-card__poster :deep(img) {
  transform: scale(1.055);
}

.movie-card__status {
  position: absolute;
  top: 14px;
  left: 14px;
  z-index: 1;
  background: rgba(8, 11, 18, 0.78);
  border-color: rgba(255, 255, 255, 0.16);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.25);
  backdrop-filter: blur(8px);
}

.movie-card__rating {
  position: absolute;
  top: 14px;
  right: 14px;
  z-index: 1;
  display: inline-flex;
  gap: 4px;
  align-items: center;
  padding: 6px 9px;
  font-size: 13px;
  font-weight: 700;
  line-height: 1;
  color: #ffd58a;
  background: rgba(8, 11, 18, 0.78);
  border: 1px solid rgba(255, 255, 255, 0.14);
  border-radius: 999px;
  backdrop-filter: blur(8px);
}

.movie-card__rating span {
  font-size: 12px;
}

.movie-card__body {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 20px 22px 22px;
}

.movie-card__body h2 {
  margin: 0;
  overflow-wrap: anywhere;
  font-family: var(--font-serif);
  font-size: 23px;
  font-weight: 700;
  line-height: 1.35;
  color: #f7f0e3;
}

.movie-card__director {
  margin: 0;
  overflow-wrap: anywhere;
  font-size: 12px;
  color: var(--faint);
}

.movie-card__genres {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin: 2px 0 0;
}

.movie-card__genres span {
  padding: 4px 8px;
  font-size: 11px;
  line-height: 1.2;
  color: #dbc08d;
  background: rgba(240, 195, 106, 0.07);
  border: 1px solid rgba(240, 195, 106, 0.18);
  border-radius: 999px;
}

.movie-card__meta {
  display: flex;
  gap: 10px;
  align-items: center;
  justify-content: space-between;
  margin-top: 8px;
  font-size: 12px;
  color: var(--faint);
}

.movie-card__meta > span:first-child,
.movie-card__more {
  display: inline-flex;
  gap: 5px;
  align-items: center;
}

.movie-card__more {
  font-weight: 600;
  color: #cfb37a;
}

.plaza-pagination {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

@keyframes plaza-spin {
  to {
    transform: rotate(360deg);
  }
}

@media (max-width: 1080px) {
  .plaza-filters {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .filter-field--keyword {
    grid-column: span 2;
  }

  .filter-actions {
    grid-column: span 2;
    justify-content: flex-end;
  }

  .movie-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 980px) {
  .plaza-hero {
    grid-template-columns: 1fr;
    gap: 26px;
    padding: clamp(24px, 5vw, 36px);
  }

  .plaza-hero__posters {
    width: 100%;
    max-width: 430px;
    height: 300px;
    margin: 0 auto;
  }
}

@media (max-width: 680px) {
  .plaza-page {
    padding: 0 18px 48px;
  }

  .plaza-header {
    align-items: flex-start;
  }

  .plaza-hero {
    padding: 24px 20px;
    margin-bottom: 28px;
    border-radius: 22px;
  }

  .plaza-hero h1 {
    font-size: 48px;
  }

  .plaza-hero__slogan {
    font-size: 22px;
  }

  .plaza-hero__description {
    font-size: 13px;
  }

  .plaza-hero__posters {
    height: 220px;
  }

  .plaza-filters {
    grid-template-columns: 1fr;
    padding: 16px;
  }

  .filter-field--keyword,
  .filter-actions {
    grid-column: auto;
  }

  .filter-actions {
    width: 100%;
  }

  .filter-actions .el-button {
    flex: 1;
  }

  .movie-grid {
    grid-template-columns: 1fr;
    gap: 18px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .plaza-page *,
  .plaza-page *::before,
  .plaza-page *::after {
    animation-duration: 0.01ms !important;
    transition-duration: 0.01ms !important;
  }
}
</style>
