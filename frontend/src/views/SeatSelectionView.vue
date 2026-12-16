<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Lock } from '@element-plus/icons-vue'

import PosterImage from '@/components/PosterImage.vue'
import { createOrder, fetchSeatMap } from '@/api/orders'
import { resolveErrorMessage } from '@/utils/error'
import {
  formatDateTime,
  formatPrice,
  formatSeatLabel,
  formatTime,
  hallTypeTagType,
} from '@/utils/format'
import { unwrapData } from '@/utils/response'

const route = useRoute()
const router = useRouter()

const seatMap = ref(null)
const loading = ref(true)
const errorMessage = ref('')
const selectedSeats = ref([])
const submitting = ref(false)

let requestSequence = 0

const selectedCount = computed(() => selectedSeats.value.length)
const totalAmount = computed(() => {
  if (!seatMap.value) {
    return 0
  }
  return Number(seatMap.value.price) * selectedSeats.value.length
})
const canSubmit = computed(
  () =>
    Boolean(seatMap.value?.saleOpen) &&
    selectedSeats.value.length > 0 &&
    !submitting.value &&
    !loading.value,
)
const rowGroups = computed(() => {
  const data = seatMap.value
  if (!data || !Array.isArray(data.seats)) {
    return []
  }
  const rows = []
  for (let rowNo = 1; rowNo <= data.rowCount; rowNo += 1) {
    rows.push({
      rowNo,
      seats: data.seats
        .filter((seat) => seat.rowNo === rowNo)
        .sort((left, right) => left.colNo - right.colNo),
    })
  }
  return rows
})
const seatCounts = computed(() => {
  const seats = seatMap.value?.seats || []
  return {
    available: seats.filter((seat) => seat.status === 'AVAILABLE').length,
    locked: seats.filter((seat) => seat.status === 'LOCKED').length,
    sold: seats.filter((seat) => seat.status === 'SOLD').length,
  }
})
const backTarget = computed(() =>
  seatMap.value?.movieId
    ? { name: 'movie-detail', params: { id: seatMap.value.movieId } }
    : { name: 'home' },
)
const backLabel = computed(() => (seatMap.value?.movieId ? '返回电影详情' : '返回电影广场'))

function seatId(seat) {
  return `${seat.rowNo}:${seat.colNo}`
}

function isSelected(seat) {
  return selectedSeats.value.some(
    (selected) => selected.rowNo === seat.rowNo && selected.colNo === seat.colNo,
  )
}

function seatStatusLabel(status) {
  if (status === 'LOCKED') {
    return '已锁定'
  }
  if (status === 'SOLD') {
    return '已售出'
  }
  return '可选'
}

function seatAriaLabel(seat) {
  if (isSelected(seat)) {
    return `${formatSeatLabel(seat.rowNo, seat.colNo)} 已选`
  }
  return `${formatSeatLabel(seat.rowNo, seat.colNo)} ${seatStatusLabel(seat.status)}`
}

async function loadSeatMap({ silent = false } = {}) {
  const sequence = ++requestSequence
  if (!silent) {
    loading.value = true
    errorMessage.value = ''
    seatMap.value = null
    selectedSeats.value = []
  }

  try {
    const data = unwrapData(await fetchSeatMap(route.params.showtimeId), '座位图加载失败')
    if (sequence !== requestSequence) {
      return null
    }
    seatMap.value = data
    return data
  } catch (error) {
    if (sequence !== requestSequence) {
      return null
    }
    if (silent) {
      ElMessage.error(resolveErrorMessage(error, '座位图刷新失败'))
    } else {
      errorMessage.value = resolveErrorMessage(error, '座位图加载失败')
    }
    return null
  } finally {
    if (!silent) {
      loading.value = false
    }
  }
}

function toggleSeat(seat) {
  if (!seatMap.value?.saleOpen || submitting.value || seat.status !== 'AVAILABLE') {
    return
  }
  const exists = selectedSeats.value.some(
    (selected) => selected.rowNo === seat.rowNo && selected.colNo === seat.colNo,
  )
  if (exists) {
    selectedSeats.value = selectedSeats.value.filter(
      (selected) => !(selected.rowNo === seat.rowNo && selected.colNo === seat.colNo),
    )
    return
  }
  selectedSeats.value = [
    ...selectedSeats.value,
    { rowNo: seat.rowNo, colNo: seat.colNo },
  ].sort((left, right) => left.rowNo - right.rowNo || left.colNo - right.colNo)
}

async function handleSubmit() {
  if (!canSubmit.value || submitting.value) {
    return
  }
  submitting.value = true
  try {
    unwrapData(
      await createOrder({
        showtimeId: Number(route.params.showtimeId),
        seats: selectedSeats.value.map((seat) => ({
          rowNo: seat.rowNo,
          colNo: seat.colNo,
        })),
      }),
      '下单失败',
    )
    ElMessage.success('下单成功，座位已锁定')
    await router.push({ name: 'my-orders', query: { status: 'PENDING_PAYMENT' } })
  } catch (error) {
    ElMessage.error(resolveErrorMessage(error, '下单失败'))
    if (error?.response?.status === 409) {
      const previous = [...selectedSeats.value]
      const refreshed = await loadSeatMap({ silent: true })
      if (refreshed) {
        const availableKeys = new Set(
          refreshed.seats
            .filter((seat) => seat.status === 'AVAILABLE')
            .map((seat) => seatId(seat)),
        )
        selectedSeats.value = previous.filter((seat) => availableKeys.has(seatId(seat)))
        if (selectedSeats.value.length !== previous.length) {
          ElMessage.warning('部分座位状态已变化，已保留仍可选的座位，请重新确认')
        }
      }
    }
  } finally {
    submitting.value = false
  }
}

watch(
  () => route.params.showtimeId,
  () => {
    loadSeatMap()
  },
  { immediate: true },
)
</script>

<template>
  <div class="seat-page">
    <div class="seat-content">
      <router-link class="back-link" :to="backTarget">
        <el-icon><ArrowLeft /></el-icon>
        {{ backLabel }}
      </router-link>

      <div v-if="loading" class="seat-state" role="status">
        <span class="seat-spinner"></span>
        <p>正在加载座位图…</p>
      </div>

      <div v-else-if="errorMessage" class="seat-state seat-state--error" role="alert">
        <p>{{ errorMessage }}</p>
        <el-button type="primary" @click="loadSeatMap()">重新加载</el-button>
      </div>

      <template v-else-if="seatMap">
        <header class="seat-hero">
          <div>
            <p class="eyebrow">SEAT SELECTION</p>
            <h1>选择座位</h1>
            <p class="seat-hero__sub">{{ seatMap.movieTitle }}</p>
          </div>
          <div class="seat-hero__meta">
            <span class="seat-meta-chip">{{ seatMap.hallName }}</span>
            <el-tag :type="hallTypeTagType(seatMap.hallType)" effect="dark" round size="small">
              {{ seatMap.hallType }}
            </el-tag>
            <span class="seat-meta-chip">
              {{ formatDateTime(seatMap.startTime) }} - {{ formatTime(seatMap.endTime) }}
            </span>
          </div>
        </header>

        <div class="seat-layout">
          <section class="seat-panel" aria-label="座位图">
            <div class="screen-wrap">
              <div class="screen"></div>
              <span class="screen-label">银幕 · SCREEN</span>
            </div>

            <div class="seat-map-scroll">
              <div class="seat-map">
                <div v-for="row in rowGroups" :key="row.rowNo" class="seat-row">
                  <span class="seat-row__label">{{ row.rowNo }}排</span>
                  <div
                    class="seat-row__seats"
                    :style="{ gridTemplateColumns: `repeat(${seatMap.columnCount}, var(--seat-size))` }"
                  >
                    <button
                      v-for="seat in row.seats"
                      :key="seat.colNo"
                      type="button"
                      class="seat-button"
                      :class="[
                        `is-${seat.status.toLowerCase()}`,
                        { 'is-selected': isSelected(seat) },
                      ]"
                      :disabled="!seatMap.saleOpen || submitting || seat.status !== 'AVAILABLE'"
                      :aria-label="seatAriaLabel(seat)"
                      :title="seatAriaLabel(seat)"
                      @click="toggleSeat(seat)"
                    >
                      <template v-if="seat.status === 'AVAILABLE'">{{ seat.colNo }}</template>
                      <template v-else-if="seat.status === 'LOCKED'">
                        <el-icon :size="14"><Lock /></el-icon>
                      </template>
                      <template v-else>×</template>
                    </button>
                  </div>
                </div>
              </div>
            </div>

            <div class="seat-legend" aria-label="座位图例">
              <span class="legend-item">
                <i class="legend-seat legend-seat--available"></i>
                可选
                <em class="legend-count">{{ seatCounts.available }}</em>
              </span>
              <span class="legend-item">
                <i class="legend-seat legend-seat--selected"></i>
                已选
                <em class="legend-count">{{ selectedCount }}</em>
              </span>
              <span class="legend-item">
                <i class="legend-seat legend-seat--locked"></i>
                已锁定
                <em class="legend-count">{{ seatCounts.locked }}</em>
              </span>
              <span class="legend-item">
                <i class="legend-seat legend-seat--sold"></i>
                已售出
                <em class="legend-count">{{ seatCounts.sold }}</em>
              </span>
            </div>

            <p v-if="!seatMap.saleOpen" class="seat-closed-note">
              该场次已停止售票或已经开场，暂时无法下单。
            </p>
          </section>

          <aside class="seat-summary" aria-label="订单摘要">
            <p class="summary-eyebrow">ORDER SUMMARY</p>
            <h2>订单摘要</h2>

            <div class="summary-movie">
              <div class="summary-poster">
                <PosterImage
                  :src="seatMap.moviePosterUrl"
                  :alt="`${seatMap.movieTitle} 海报`"
                  :title="seatMap.movieTitle"
                />
              </div>
              <div class="summary-movie__info">
                <strong>{{ seatMap.movieTitle }}</strong>
                <span>{{ seatMap.hallName }} · {{ seatMap.hallType }}</span>
                <span>{{ formatDateTime(seatMap.startTime) }}</span>
              </div>
            </div>

            <div class="summary-divider"></div>

            <div class="summary-line">
              <span>票价</span>
              <strong>{{ formatPrice(seatMap.price) }} / 张</strong>
            </div>
            <div class="summary-line">
              <span>已选座位</span>
              <strong>{{ selectedCount }} 个</strong>
            </div>

            <div class="summary-seats">
              <template v-if="selectedSeats.length">
                <span
                  v-for="seat in selectedSeats"
                  :key="seatId(seat)"
                  class="order-seat-chip"
                >
                  {{ formatSeatLabel(seat.rowNo, seat.colNo) }}
                </span>
              </template>
              <span v-else class="summary-empty">请选择你看中的座位</span>
            </div>

            <div class="summary-total">
              <span>合计</span>
              <strong>{{ formatPrice(totalAmount) }}</strong>
            </div>

            <el-button
              type="primary"
              class="summary-submit"
              :loading="submitting"
              :disabled="!canSubmit"
              @click="handleSubmit"
            >
              确认下单
            </el-button>
            <p class="summary-hint">
              下单后座位将被锁定，请前往“我的订单”完成模拟支付。
            </p>
          </aside>
        </div>
      </template>
    </div>
  </div>
</template>

<style scoped>
.seat-page {
  position: relative;
  min-height: 100vh;
  padding: 0 clamp(20px, 5vw, 48px) 72px;
  overflow: hidden;
  color: #f2ece0;
  background:
    radial-gradient(circle at 86% 2%, rgba(229, 173, 75, 0.13), transparent 28rem),
    radial-gradient(circle at 4% 46%, rgba(150, 40, 52, 0.15), transparent 28rem),
    linear-gradient(180deg, #080b12 0%, #0b0f18 46%, #080b12 100%);
}

.seat-page::before {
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

.seat-content {
  position: relative;
  z-index: 1;
  max-width: 1180px;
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

.seat-state {
  display: flex;
  flex-direction: column;
  gap: 14px;
  align-items: center;
  justify-content: center;
  min-height: 360px;
  padding: 40px 24px;
  color: var(--muted);
  text-align: center;
  background: rgba(255, 255, 255, 0.025);
  border: 1px dashed rgba(255, 255, 255, 0.12);
  border-radius: 20px;
}

.seat-state p {
  max-width: 460px;
  margin: 0;
  font-size: 14px;
  line-height: 1.8;
}

.seat-state--error {
  border-color: rgba(232, 127, 114, 0.28);
}

.seat-spinner {
  width: 30px;
  height: 30px;
  border: 2px solid rgba(255, 255, 255, 0.14);
  border-top-color: var(--gold);
  border-radius: 50%;
  animation: seat-spin 0.8s linear infinite;
}

.seat-hero {
  display: flex;
  flex-wrap: wrap;
  gap: 18px 28px;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 24px;
}

.eyebrow {
  margin: 0 0 10px;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.2em;
  color: var(--gold);
}

.seat-hero h1 {
  margin: 0;
  font-family: var(--font-serif);
  font-size: clamp(34px, 4vw, 50px);
  font-weight: 700;
  line-height: 1.16;
  color: #f9f4e9;
}

.seat-hero__sub {
  margin: 12px 0 0;
  font-size: 15px;
  color: var(--muted);
}

.seat-hero__meta {
  display: flex;
  flex-wrap: wrap;
  gap: 9px;
  align-items: center;
  padding-bottom: 4px;
}

.seat-meta-chip {
  display: inline-flex;
  align-items: center;
  padding: 5px 10px;
  font-size: 12px;
  color: #cbd4e1;
  background: rgba(255, 255, 255, 0.045);
  border: 1px solid rgba(255, 255, 255, 0.09);
  border-radius: 999px;
}

.seat-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(300px, 340px);
  gap: 22px;
  align-items: start;
}

.seat-panel {
  padding: 22px clamp(16px, 3vw, 30px) 26px;
  background: linear-gradient(160deg, rgba(24, 30, 43, 0.94), rgba(11, 15, 23, 0.97));
  border: 1px solid rgba(255, 255, 255, 0.09);
  border-radius: 22px;
  box-shadow: 0 24px 70px rgba(0, 0, 0, 0.26);
}

.screen-wrap {
  padding: 4px 0 22px;
  text-align: center;
}

.screen {
  width: min(72%, 520px);
  height: 26px;
  margin: 0 auto;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.22), rgba(126, 168, 215, 0.16));
  border-radius: 4px;
  box-shadow: 0 14px 40px rgba(123, 163, 214, 0.18);
  clip-path: polygon(4% 0, 96% 0, 100% 100%, 0 100%);
}

.screen-label {
  display: block;
  margin-top: 9px;
  font-size: 10px;
  letter-spacing: 0.26em;
  color: var(--faint);
}

.seat-map-scroll {
  padding: 6px 2px 20px;
  overflow-x: auto;
}

.seat-map {
  display: flex;
  flex-direction: column;
  gap: 10px;
  align-items: center;
  width: max-content;
  min-width: 100%;
}

.seat-row {
  --seat-size: 36px;
  display: flex;
  gap: 12px;
  align-items: center;
  width: max-content;
}

.seat-row__label {
  width: 32px;
  font-size: 11px;
  color: var(--faint);
  text-align: right;
}

.seat-row__seats {
  display: grid;
  gap: 8px;
  align-items: center;
}

.seat-button {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: var(--seat-size);
  height: var(--seat-size);
  padding: 0;
  font-family: inherit;
  font-size: 11px;
  font-weight: 700;
  line-height: 1;
  color: #c7d7ea;
  cursor: pointer;
  background: rgba(73, 113, 160, 0.18);
  border: 1px solid rgba(122, 167, 214, 0.32);
  border-radius: 9px 9px 6px 6px;
  transition:
    transform 0.16s ease,
    background 0.16s ease,
    border-color 0.16s ease,
    box-shadow 0.16s ease;
}

.seat-button::after {
  position: absolute;
  bottom: -4px;
  left: 50%;
  width: 60%;
  height: 4px;
  content: '';
  background: rgba(122, 167, 214, 0.24);
  border-radius: 0 0 4px 4px;
  transform: translateX(-50%);
}

.seat-button:hover:not(:disabled) {
  background: rgba(105, 154, 211, 0.28);
  border-color: var(--gold);
  transform: translateY(-2px);
}

.seat-button:focus-visible {
  outline: 2px solid var(--gold);
  outline-offset: 2px;
}

.seat-button.is-selected {
  color: #1a1307;
  background: linear-gradient(180deg, #f7d791, #e3b457);
  border-color: #f7d791;
  box-shadow:
    0 0 0 4px rgba(240, 195, 106, 0.22),
    0 10px 22px rgba(240, 195, 106, 0.24);
  transform: translateY(-3px) scale(1.05);
}

.seat-button.is-selected::after {
  background: rgba(240, 195, 106, 0.6);
}

.seat-button.is-locked {
  color: #d2a65a;
  cursor: not-allowed;
  background: rgba(255, 193, 90, 0.1);
  border-color: rgba(255, 193, 90, 0.28);
  opacity: 0.85;
}

.seat-button.is-locked::after {
  background: rgba(255, 193, 90, 0.25);
}

.seat-button.is-sold {
  color: #6d7788;
  cursor: not-allowed;
  background: rgba(255, 255, 255, 0.04);
  border-color: rgba(255, 255, 255, 0.08);
  opacity: 0.58;
}

.seat-button.is-sold::after {
  background: rgba(255, 255, 255, 0.08);
}

.seat-button:disabled {
  transform: none;
}

.seat-legend {
  display: flex;
  flex-wrap: wrap;
  gap: 14px 22px;
  align-items: center;
  justify-content: center;
  padding-top: 18px;
  margin-top: 2px;
  border-top: 1px solid rgba(255, 255, 255, 0.07);
}

.legend-item {
  display: inline-flex;
  gap: 7px;
  align-items: center;
  font-size: 12px;
  color: var(--muted);
}

.legend-count {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 22px;
  height: 18px;
  padding: 0 5px;
  margin-left: 1px;
  font-family: Georgia, serif;
  font-size: 11px;
  font-style: normal;
  font-weight: 600;
  line-height: 1;
  color: #d3dce8;
  background: rgba(255, 255, 255, 0.055);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 999px;
}

.legend-seat {
  display: inline-block;
  width: 16px;
  height: 16px;
  border: 1px solid transparent;
  border-radius: 5px 5px 3px 3px;
}

.legend-seat--available {
  background: rgba(73, 113, 160, 0.18);
  border-color: rgba(122, 167, 214, 0.32);
}

.legend-seat--selected {
  background: linear-gradient(180deg, #f7d791, #e3b457);
  border-color: #f7d791;
}

.legend-seat--locked {
  background: rgba(255, 193, 90, 0.1);
  border-color: rgba(255, 193, 90, 0.28);
}

.legend-seat--sold {
  background: rgba(255, 255, 255, 0.04);
  border-color: rgba(255, 255, 255, 0.08);
}

.seat-closed-note {
  margin: 16px 0 0;
  font-size: 13px;
  color: #d7a861;
  text-align: center;
}

.seat-summary {
  position: sticky;
  top: 90px;
  padding: 24px;
  background: linear-gradient(165deg, rgba(25, 31, 45, 0.97), rgba(10, 14, 22, 0.98));
  border: 1px solid rgba(240, 195, 106, 0.18);
  border-radius: 22px;
  box-shadow: 0 24px 70px rgba(0, 0, 0, 0.3);
}

.summary-eyebrow {
  margin: 0 0 8px;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.2em;
  color: var(--gold);
}

.seat-summary h2 {
  margin: 0 0 18px;
  font-family: var(--font-serif);
  font-size: 26px;
  font-weight: 700;
  color: #f6f0e4;
}

.summary-movie {
  display: flex;
  gap: 14px;
  align-items: center;
}

.summary-poster {
  flex: 0 0 auto;
  width: 74px;
  height: 108px;
  overflow: hidden;
  background: #0b111a;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 9px;
}

.summary-movie__info {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 0;
}

.summary-movie__info strong {
  font-family: var(--font-serif);
  font-size: 18px;
  font-weight: 700;
  line-height: 1.35;
  color: #f2ebdf;
  overflow-wrap: anywhere;
}

.summary-movie__info span {
  font-size: 12px;
  line-height: 1.6;
  color: var(--muted);
}

.summary-divider {
  height: 1px;
  margin: 18px 0 4px;
  background: rgba(255, 255, 255, 0.08);
}

.summary-line {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 14px;
  font-size: 13px;
  color: var(--muted);
}

.summary-line strong {
  font-size: 13px;
  font-weight: 600;
  color: #dfe4ec;
}

.summary-seats {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
  min-height: 28px;
  margin-top: 12px;
}

.summary-empty {
  font-size: 12px;
  color: var(--faint);
}

.summary-total {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  padding-top: 18px;
  margin-top: 18px;
  border-top: 1px dashed rgba(255, 255, 255, 0.12);
}

.summary-total span {
  font-size: 13px;
  color: var(--muted);
}

.summary-total strong {
  font-family: Georgia, serif;
  font-size: 32px;
  font-weight: 600;
  color: #ffd58a;
}

.summary-submit {
  width: 100%;
  height: 44px;
  margin-top: 18px;
  font-size: 14px;
  font-weight: 700;
  border-radius: 11px;
}

.summary-hint {
  margin: 12px 0 0;
  font-size: 12px;
  line-height: 1.75;
  color: var(--faint);
}

@keyframes seat-spin {
  to {
    transform: rotate(360deg);
  }
}

@media (max-width: 1000px) {
  .seat-layout {
    grid-template-columns: 1fr;
  }

  .seat-summary {
    position: static;
  }
}

@media (max-width: 640px) {
  .seat-page {
    padding: 0 18px 48px;
  }

  .seat-panel {
    padding: 18px 14px 22px;
    border-radius: 18px;
  }

  .seat-row {
    --seat-size: 30px;
    gap: 8px;
  }

  .seat-row__seats {
    gap: 6px;
  }

  .seat-row__label {
    width: 28px;
    font-size: 10px;
  }

  .seat-summary {
    padding: 20px;
    border-radius: 18px;
  }

  .seat-hero__meta {
    align-items: flex-start;
  }
}

@media (prefers-reduced-motion: reduce) {
  .seat-page *,
  .seat-page *::before,
  .seat-page *::after {
    animation-duration: 0.01ms !important;
    transition-duration: 0.01ms !important;
  }
}
</style>
