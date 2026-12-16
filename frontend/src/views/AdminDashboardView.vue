<script setup>
import { computed, onMounted, ref } from 'vue'
import {
  CircleCheck,
  Film,
  Money,
  OfficeBuilding,
  Refresh,
  Tickets,
  VideoPlay,
} from '@element-plus/icons-vue'

import '@/styles/admin.css'
import { fetchAdminStats } from '@/api/admin'
import { resolveErrorMessage } from '@/utils/error'
import { formatPrice } from '@/utils/format'
import { unwrapData } from '@/utils/response'

const stats = ref(null)
const loading = ref(true)
const errorMessage = ref('')
const lastUpdated = ref('')

function formatCount(value) {
  return Number(value || 0).toLocaleString('zh-CN')
}

function barWidth(value, max, minimum = 0) {
  const numeric = Number(value)
  if (!Number.isFinite(numeric) || numeric <= 0 || !Number.isFinite(max) || max <= 0) {
    return '0%'
  }
  return `${Math.max(minimum, Math.round((numeric / max) * 100))}%`
}

async function loadStats() {
  loading.value = true
  errorMessage.value = ''
  try {
    stats.value = unwrapData(await fetchAdminStats(), '统计看板加载失败')
    lastUpdated.value = new Date().toLocaleString('zh-CN', { hour12: false })
  } catch (error) {
    errorMessage.value = resolveErrorMessage(error, '统计看板加载失败')
  } finally {
    loading.value = false
  }
}

const statCards = computed(() => {
  if (!stats.value) {
    return []
  }
  return [
    {
      key: 'movies',
      label: '电影总数',
      value: formatCount(stats.value.movieCount),
      hint: '影片档案总数',
      icon: Film,
    },
    {
      key: 'halls',
      label: '影厅总数',
      value: formatCount(stats.value.hallCount),
      hint: '可排片放映厅',
      icon: OfficeBuilding,
    },
    {
      key: 'showtimes',
      label: '场次数',
      value: formatCount(stats.value.showtimeCount),
      hint: '全部排片场次',
      icon: VideoPlay,
    },
    {
      key: 'tickets',
      label: '已出票张数',
      value: formatCount(stats.value.issuedTicketCount),
      hint: '当前有效已支付座位',
      icon: Tickets,
    },
    {
      key: 'orders',
      label: '已支付/已出票订单',
      value: formatCount(stats.value.paidOrderCount),
      hint: '当前有效出票订单',
      icon: CircleCheck,
    },
    {
      key: 'revenue',
      label: '票房收入',
      value: formatPrice(stats.value.boxOfficeRevenue),
      hint: '当前有效已支付金额',
      icon: Money,
    },
  ]
})

const movieBoxOffice = computed(() => stats.value?.movieBoxOffice || [])
const maxMovieRevenue = computed(() =>
  Math.max(...movieBoxOffice.value.map((item) => Number(item.revenue) || 0), 0),
)

const statusDistribution = computed(() => [
  {
    key: 'PENDING_PAYMENT',
    label: '待支付',
    count: stats.value?.pendingPaymentOrderCount || 0,
    tone: 'pending',
  },
  {
    key: 'PAID',
    label: '已支付 · 已出票',
    count: stats.value?.paidOrderCount || 0,
    tone: 'paid',
  },
  {
    key: 'CANCELLED',
    label: '已取消',
    count: stats.value?.cancelledOrderCount || 0,
    tone: 'cancelled',
  },
  {
    key: 'REFUNDED',
    label: '已退款',
    count: stats.value?.refundedOrderCount || 0,
    tone: 'refunded',
  },
])
const totalOrders = computed(() =>
  statusDistribution.value.reduce((sum, item) => sum + item.count, 0),
)
const statusColors = {
  pending: '#f0c36d',
  paid: '#7ed6a5',
  cancelled: '#7f8b9e',
  refunded: '#69b7e8',
}
const statusDonutStyle = computed(() => {
  const total = totalOrders.value
  if (!total) {
    return {}
  }
  let cursor = 0
  const stops = []
  for (const item of statusDistribution.value) {
    if (!item.count) {
      continue
    }
    const start = (cursor / total) * 100
    cursor += item.count
    const end = (cursor / total) * 100
    stops.push(`${statusColors[item.tone]} ${start}% ${end}%`)
  }
  return { background: `conic-gradient(${stops.join(', ')})` }
})

function statusPercent(item) {
  return totalOrders.value
    ? ((item.count / totalOrders.value) * 100).toFixed(1).replace(/\.0$/, '')
    : '0'
}

onMounted(loadStats)
</script>

<template>
  <div class="admin-page">
    <div class="admin-content">
      <header class="admin-hero">
        <div>
          <p class="admin-eyebrow"><span></span> ADMIN · DASHBOARD</p>
          <h1 class="admin-title">统计看板</h1>
          <p class="admin-subtitle">
            汇总影片、影厅、场次与交易数据，快速了解当前影院运营情况。
          </p>
        </div>
        <el-button :icon="Refresh" :loading="loading" @click="loadStats">刷新数据</el-button>
      </header>

      <div v-if="loading" class="dashboard-state" role="status">
        <span class="dashboard-spinner"></span>
        <p>正在汇总运营数据…</p>
      </div>

      <div v-else-if="errorMessage" class="dashboard-state dashboard-state--error" role="alert">
        <p>{{ errorMessage }}</p>
        <el-button type="primary" @click="loadStats">重新加载</el-button>
      </div>

      <template v-else-if="stats">
        <section class="stats-grid" aria-label="核心运营指标">
          <article v-for="card in statCards" :key="card.key" class="stat-card">
            <span class="stat-card__icon">
              <el-icon :size="20"><component :is="card.icon" /></el-icon>
            </span>
            <p class="stat-card__label">{{ card.label }}</p>
            <strong class="stat-card__value">{{ card.value }}</strong>
            <span class="stat-card__hint">{{ card.hint }}</span>
          </article>
        </section>

        <div class="dashboard-grid">
          <section class="dashboard-panel" aria-labelledby="box-office-title">
            <header class="panel-header">
              <div>
                <p class="panel-eyebrow">BOX OFFICE</p>
                <h2 id="box-office-title">电影票房排行</h2>
              </div>
              <span class="panel-note">按当前有效已支付订单统计</span>
            </header>

            <div v-if="movieBoxOffice.length" class="chart-list">
              <div
                v-for="(item, index) in movieBoxOffice"
                :key="item.movieId"
                class="chart-row"
              >
                <div class="chart-row__head">
                  <span class="chart-rank">{{ String(index + 1).padStart(2, '0') }}</span>
                  <span class="chart-row__title" :title="item.movieTitle">{{ item.movieTitle }}</span>
                  <span class="chart-meta">
                    {{ formatCount(item.orderCount) }} 单 · {{ formatCount(item.ticketCount) }} 张
                  </span>
                  <strong class="chart-value">{{ formatPrice(item.revenue) }}</strong>
                </div>
                <div class="chart-track">
                  <span
                    class="chart-fill"
                    :style="{ width: barWidth(item.revenue, maxMovieRevenue, 6) }"
                  ></span>
                </div>
              </div>
            </div>

            <div v-else class="dashboard-empty">
              <el-icon :size="32"><Money /></el-icon>
              <p>暂无已支付订单，完成一笔模拟支付后可在这里查看影片票房。</p>
            </div>
          </section>

          <section class="dashboard-panel" aria-labelledby="order-status-title">
            <header class="panel-header">
              <div>
                <p class="panel-eyebrow">ORDER STATUS</p>
                <h2 id="order-status-title">订单状态占比</h2>
              </div>
              <span class="panel-note">共 {{ formatCount(totalOrders) }} 笔订单</span>
            </header>

            <div v-if="totalOrders > 0" class="status-chart">
              <div class="status-donut" :style="statusDonutStyle" role="img" aria-label="订单状态占比">
                <div class="status-donut__center">
                  <strong>{{ formatCount(totalOrders) }}</strong>
                  <span>订单总数</span>
                </div>
              </div>
              <div class="status-legend">
                <div v-for="item in statusDistribution" :key="item.key" class="status-legend__row">
                  <span class="status-legend__dot" :class="`is-${item.tone}`"></span>
                  <span class="status-legend__label">{{ item.label }}</span>
                  <strong>{{ formatCount(item.count) }} 笔</strong>
                  <em>{{ statusPercent(item) }}%</em>
                </div>
              </div>
            </div>

            <div v-else class="dashboard-empty">
              <el-icon :size="32"><Tickets /></el-icon>
              <p>暂无订单数据，用户下单后这里会显示各状态的订单数量。</p>
            </div>
          </section>
        </div>

        <p class="dashboard-footnote">
          统计口径：已出票张数、已支付/已出票订单数与票房收入按当前状态为“已支付 · 已出票”的订单统计，取消与已退款订单不计入。
          数据更新时间：{{ lastUpdated }}
        </p>
      </template>
    </div>
  </div>
</template>

<style scoped>
.dashboard-state {
  display: flex;
  flex-direction: column;
  gap: 14px;
  align-items: center;
  justify-content: center;
  min-height: 300px;
  padding: 40px 24px;
  color: var(--muted);
  text-align: center;
  background: rgba(255, 255, 255, 0.025);
  border: 1px dashed rgba(255, 255, 255, 0.12);
  border-radius: 20px;
}

.dashboard-state p {
  max-width: 480px;
  margin: 0;
  font-size: 14px;
  line-height: 1.8;
}

.dashboard-state--error {
  border-color: rgba(232, 127, 114, 0.28);
}

.dashboard-spinner {
  width: 30px;
  height: 30px;
  border: 2px solid rgba(255, 255, 255, 0.14);
  border-top-color: var(--gold);
  border-radius: 50%;
  animation: dashboard-spin 0.8s linear infinite;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.stat-card {
  position: relative;
  padding: 20px 22px 18px;
  overflow: hidden;
  background:
    radial-gradient(circle at 100% 0%, rgba(240, 195, 106, 0.08), transparent 9rem),
    linear-gradient(160deg, rgba(24, 30, 43, 0.94), rgba(11, 15, 23, 0.97));
  border: 1px solid rgba(255, 255, 255, 0.09);
  border-radius: 18px;
  box-shadow: 0 16px 45px rgba(0, 0, 0, 0.2);
  transition:
    border-color 0.2s ease,
    transform 0.2s ease;
}

.stat-card:hover {
  border-color: rgba(240, 195, 106, 0.26);
  transform: translateY(-2px);
}

.stat-card__icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 38px;
  height: 38px;
  color: #f1cf8c;
  background: rgba(240, 195, 106, 0.1);
  border: 1px solid rgba(240, 195, 106, 0.18);
  border-radius: 11px;
}

.stat-card__label {
  margin: 16px 0 4px;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.04em;
  color: var(--muted);
}

.stat-card__value {
  display: block;
  font-family: Georgia, var(--font-serif), serif;
  font-size: clamp(28px, 2.3vw, 38px);
  font-weight: 500;
  line-height: 1.2;
  color: #f7efdf;
  overflow-wrap: anywhere;
}

.stat-card__hint {
  display: block;
  margin-top: 8px;
  font-size: 11px;
  color: var(--faint);
}

.dashboard-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.18fr) minmax(0, 0.82fr);
  gap: 18px;
  margin-top: 18px;
}

.dashboard-panel {
  padding: 22px;
  background: linear-gradient(160deg, rgba(24, 30, 43, 0.92), rgba(11, 15, 23, 0.96));
  border: 1px solid rgba(255, 255, 255, 0.09);
  border-radius: 18px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.22);
}

.panel-header {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 16px;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 20px;
}

.panel-eyebrow {
  margin: 0 0 7px;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.2em;
  color: var(--gold);
}

.panel-header h2 {
  margin: 0;
  font-family: var(--font-serif);
  font-size: 24px;
  font-weight: 700;
  color: #f4eddf;
}

.panel-note {
  font-size: 11px;
  color: var(--faint);
}

.chart-list {
  display: flex;
  flex-direction: column;
  gap: 17px;
}

.chart-row__head {
  display: grid;
  grid-template-columns: 22px minmax(0, 1fr) auto auto;
  gap: 10px;
  align-items: center;
  font-size: 13px;
}

.chart-rank {
  font-family: Georgia, serif;
  font-size: 12px;
  color: #a18a5d;
}

.chart-row__title {
  overflow: hidden;
  font-weight: 600;
  color: #e9e2d6;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.chart-meta {
  font-size: 11px;
  color: var(--faint);
  white-space: nowrap;
}

.chart-value {
  font-family: Georgia, serif;
  font-size: 15px;
  font-weight: 600;
  color: #ffd58a;
  white-space: nowrap;
}

.chart-track {
  height: 8px;
  margin-top: 8px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.06);
  border-radius: 999px;
}

.chart-fill {
  display: block;
  height: 100%;
  background: linear-gradient(90deg, #b88a3c, #f1cf8c);
  border-radius: inherit;
  transition: width 0.45s ease;
}

.status-chart {
  display: flex;
  flex-wrap: wrap;
  gap: 24px;
  align-items: center;
}

.status-donut {
  position: relative;
  flex: 0 0 auto;
  width: 158px;
  height: 158px;
  border-radius: 50%;
  box-shadow:
    0 0 0 1px rgba(255, 255, 255, 0.08),
    0 16px 40px rgba(0, 0, 0, 0.25);
}

.status-donut::after {
  position: absolute;
  inset: 27px;
  content: '';
  background: linear-gradient(160deg, #18202d, #0c1119);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 50%;
}

.status-donut__center {
  position: absolute;
  inset: 0;
  z-index: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
  align-items: center;
  justify-content: center;
}

.status-donut__center strong {
  font-family: Georgia, serif;
  font-size: 38px;
  font-weight: 500;
  line-height: 1;
  color: #f7efdf;
}

.status-donut__center span {
  font-size: 11px;
  letter-spacing: 0.08em;
  color: var(--faint);
}

.status-legend {
  display: flex;
  flex: 1 1 210px;
  flex-direction: column;
  gap: 14px;
  min-width: 0;
}

.status-legend__row {
  display: grid;
  grid-template-columns: 10px minmax(0, 1fr) auto 44px;
  gap: 10px;
  align-items: center;
  font-size: 13px;
}

.status-legend__dot {
  display: block;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  box-shadow: 0 0 10px currentColor;
}

.status-legend__dot.is-pending {
  color: rgba(240, 195, 106, 0.35);
  background: #f0c36d;
}

.status-legend__dot.is-paid {
  color: rgba(126, 214, 165, 0.35);
  background: #7ed6a5;
}

.status-legend__dot.is-cancelled {
  color: rgba(127, 139, 158, 0.35);
  background: #7f8b9e;
}

.status-legend__dot.is-refunded {
  color: rgba(105, 183, 232, 0.35);
  background: #69b7e8;
}

.status-legend__label {
  color: #dfe6ef;
}

.status-legend__row strong {
  font-size: 13px;
  font-weight: 600;
  color: #f1e7d4;
  white-space: nowrap;
}

.status-legend__row em {
  font-family: Georgia, serif;
  font-size: 13px;
  font-style: normal;
  color: #ffd58a;
  text-align: right;
  white-space: nowrap;
}

.dashboard-empty {
  display: flex;
  flex-direction: column;
  gap: 12px;
  align-items: center;
  justify-content: center;
  min-height: 220px;
  padding: 20px;
  color: var(--faint);
  text-align: center;
  border: 1px dashed rgba(255, 255, 255, 0.09);
  border-radius: 14px;
}

.dashboard-empty p {
  max-width: 360px;
  margin: 0;
  font-size: 13px;
  line-height: 1.8;
}

.dashboard-footnote {
  margin: 16px 2px 0;
  font-size: 12px;
  line-height: 1.8;
  color: var(--faint);
}

@keyframes dashboard-spin {
  to {
    transform: rotate(360deg);
  }
}

@media (max-width: 1100px) {
  .dashboard-grid {
    grid-template-columns: 1fr;
  }

  .stats-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 620px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }

  .chart-row__head {
    grid-template-columns: 20px minmax(0, 1fr) auto;
  }

  .chart-meta {
    display: none;
  }

  .status-chart {
    align-items: flex-start;
  }

  .status-donut {
    margin: 0 auto;
  }
}

@media (prefers-reduced-motion: reduce) {
  .admin-page *,
  .admin-page *::before,
  .admin-page *::after {
    animation-duration: 0.01ms !important;
    transition-duration: 0.01ms !important;
  }
}
</style>
