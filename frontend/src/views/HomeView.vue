<script setup>
import { computed, onMounted } from 'vue'
import { storeToRefs } from 'pinia'
import {
  ArrowRight,
  CircleCheckFilled,
  CircleCloseFilled,
  Connection,
  CreditCard,
  Film,
  Loading,
  Lock,
  Monitor,
  Refresh,
  Tickets,
} from '@element-plus/icons-vue'

import { useHealthStore } from '@/stores/health'

const healthStore = useHealthStore()
const { status, code, message, checkedAt } = storeToRefs(healthStore)

const isChecking = computed(() => status.value === 'loading')
const isOnline = computed(() => status.value === 'online')

const statusLabel = computed(() => {
  if (status.value === 'online') return '服务正常'
  if (status.value === 'offline') return '暂未连接'
  if (status.value === 'loading') return '检测中'
  return '等待检测'
})

const statusType = computed(() => {
  if (status.value === 'online') return 'success'
  if (status.value === 'offline') return 'danger'
  return 'info'
})

const statusIcon = computed(() => {
  if (status.value === 'online') return CircleCheckFilled
  if (status.value === 'offline') return CircleCloseFilled
  if (status.value === 'loading') return Loading
  return Connection
})

const checkedAtText = computed(() => {
  if (!checkedAt.value) return '尚未检测'
  return checkedAt.value.toLocaleTimeString('zh-CN', { hour12: false })
})

const healthSummary = computed(() => {
  if (status.value === 'loading') return '正在请求 /api/health'
  if (message.value) return message.value
  return status.value === 'idle' ? '等待发起健康检查' : '未获取到响应信息'
})

const readyItems = [
  {
    icon: Monitor,
    title: '后端 API 骨架',
    description: 'Spring Boot 4.1.1 + Java 21，健康检查接口 /api/health 已就绪。',
  },
  {
    icon: Film,
    title: '前端首页骨架',
    description: 'Vue 3 + Vite + Element Plus，路由、状态管理与 Axios 封装已接入。',
  },
  {
    icon: Connection,
    title: '工程化基础',
    description: 'Git 版本管理、忽略规则、启动说明与项目规则一并建立。',
  },
]

const roadmapItems = [
  {
    icon: Film,
    title: '影片与影院',
    description: '维护影片资料、影院信息与每日排片，让每一部好电影准时开场。',
  },
  {
    icon: Tickets,
    title: '在线选座',
    description: '可视化座位图、实时锁座与订单确认，选中心仪的位置。',
  },
  {
    icon: CreditCard,
    title: '订单与票券',
    description: '下单、支付、出票与核验的完整流程，订单状态清晰可追踪。',
  },
  {
    icon: Lock,
    title: '用户与权限',
    description: '注册登录、JWT 鉴权与角色权限，区分观众、影院与管理员。',
  },
]

function scrollToStatus() {
  document.querySelector('#system-status')?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

onMounted(() => {
  healthStore.check()
})
</script>

<template>
  <div class="home-page">
    <div class="backdrop backdrop--one" aria-hidden="true"></div>
    <div class="backdrop backdrop--two" aria-hidden="true"></div>

    <header class="site-header">
      <a class="brand" href="/" aria-label="电影票务管理系统首页">
        <span class="brand__mark">
          <el-icon :size="22"><Film /></el-icon>
        </span>
        <span class="brand__text">
          <strong>电影票务管理系统</strong>
          <small>MOVIE TICKET SYSTEM</small>
        </span>
      </a>

      <div class="header-status">
        <span class="phase-pill">课程项目 · 第一阶段</span>
        <el-tag :type="statusType" effect="dark" round class="status-tag">
          <span class="status-dot" :class="`is-${status}`"></span>
          {{ statusLabel }}
        </el-tag>
      </div>
    </header>

    <main>
      <section class="hero" aria-labelledby="hero-title">
        <div class="hero__copy">
          <p class="eyebrow"><span></span> CINEMA, SIMPLIFIED</p>
          <h1 id="hero-title">让每一场好电影，<br /><em>都有好座位。</em></h1>
          <p class="hero__lead">
            从影片浏览到选座出票，用清晰、流畅的票务体验，连接每一位观众和每一部好电影。
          </p>
          <div class="hero__actions">
            <el-button
              class="gold-button"
              type="primary"
              size="large"
              :icon="ArrowRight"
              @click="scrollToStatus"
            >
              查看系统状态
            </el-button>
            <el-button class="ghost-button" size="large" :icon="Tickets" disabled>
              在线选座 · 即将开放
            </el-button>
          </div>
          <ul class="hero__points" aria-label="项目特点">
            <li>
              <el-icon><CircleCheckFilled /></el-icon>
              前后端分离
            </li>
            <li>
              <el-icon><CircleCheckFilled /></el-icon>
              RESTful API
            </li>
            <li>
              <el-icon><CircleCheckFilled /></el-icon>
              工程化起步
            </li>
          </ul>
        </div>

        <div class="hero__visual" aria-hidden="true">
          <div class="ticket-art">
            <div class="ticket-art__glow"></div>
            <div class="ticket-art__head">
              <span>NOW SHOWING</span>
              <span>NO. 001</span>
            </div>
            <p class="ticket-art__kicker">A FILM BY YOU</p>
            <h2>光影之间</h2>
            <p class="ticket-art__sub">ONE SEAT · ONE STORY</p>

            <div class="cinema-screen"><span></span></div>
            <div class="seat-grid">
              <span
                v-for="seat in 36"
                :key="seat"
                :class="{ 'is-picked': seat === 11 || seat === 19 || seat === 26 }"
              ></span>
            </div>

            <div class="ticket-art__tear">
              <i></i>
              <span>ADMIT ONE</span>
              <i></i>
            </div>

            <div class="ticket-art__foot">
              <div>
                <small>SCREEN</small>
                <strong>03 厅 · 19:30</strong>
              </div>
              <div class="barcode">
                <i v-for="bar in 18" :key="bar"></i>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section id="system-status" class="status-section" aria-labelledby="status-title">
        <div class="section-heading section-heading--compact">
          <div>
            <p class="eyebrow"><span></span> SYSTEM CHECK</p>
            <h2 id="status-title">系统状态，一目了然</h2>
          </div>
          <p>
            首页通过 Axios 请求 <code>/api/health</code>，在开发环境由 Vite
            代理到后端 8080 端口。
          </p>
        </div>

        <div class="status-layout">
          <article class="health-card">
            <div class="health-card__top">
              <div class="health-card__title">
                <span class="icon-tile">
                  <el-icon><Connection /></el-icon>
                </span>
                <div>
                  <small>BACKEND HEALTH</small>
                  <h3>后端健康检查</h3>
                </div>
              </div>
              <code>GET /api/health</code>
            </div>

            <div class="health-indicator" role="status" aria-live="polite">
              <span class="health-indicator__icon" :class="`is-${status}`">
                <el-icon :size="30"><component :is="statusIcon" /></el-icon>
              </span>
              <div>
                <strong>
                  {{
                    isChecking
                      ? '正在连接后端服务…'
                      : isOnline
                        ? '后端服务运行正常'
                        : status === 'offline'
                          ? '暂时无法连接后端服务'
                          : '等待检测'
                  }}
                </strong>
                <p>{{ healthSummary }}</p>
              </div>
            </div>

            <dl class="health-meta">
              <div>
                <dt>响应 code</dt>
                <dd>{{ code === null ? '—' : code }}</dd>
              </div>
              <div>
                <dt>响应 message</dt>
                <dd>{{ message || '—' }}</dd>
              </div>
              <div>
                <dt>最近检测</dt>
                <dd>{{ checkedAtText }}</dd>
              </div>
            </dl>

            <div class="health-card__actions">
              <el-button
                :icon="Refresh"
                :loading="isChecking"
                :disabled="isChecking"
                @click="healthStore.check()"
              >
                重新检测
              </el-button>
              <span>请先启动后端服务（<code>mvn spring-boot:run</code>）</span>
            </div>
          </article>

          <aside class="endpoint-card" aria-label="服务地址">
            <p class="eyebrow">ENDPOINTS</p>
            <h3>本阶段服务地址</h3>
            <ul>
              <li>
                <span class="endpoint-card__icon">
                  <el-icon><Monitor /></el-icon>
                </span>
                <div>
                  <small>后端 API</small>
                  <a href="http://localhost:8080/api/health" target="_blank" rel="noreferrer">
                    http://localhost:8080
                  </a>
                </div>
              </li>
              <li>
                <span class="endpoint-card__icon">
                  <el-icon><Film /></el-icon>
                </span>
                <div>
                  <small>前端开发服务器</small>
                  <a href="http://localhost:5173" target="_blank" rel="noreferrer">
                    http://localhost:5173
                  </a>
                </div>
              </li>
              <li>
                <span class="endpoint-card__icon">
                  <el-icon><Lock /></el-icon>
                </span>
                <div>
                  <small>当前开放范围</small>
                  <span>健康检查 + 首页骨架</span>
                </div>
              </li>
            </ul>
            <p class="endpoint-card__note">
              数据库、Flyway 迁移、JWT 登录与票务业务将在后续阶段接入。
            </p>
          </aside>
        </div>
      </section>

      <section class="foundation-section" aria-labelledby="foundation-title">
        <div class="section-heading">
          <div>
            <p class="eyebrow"><span></span> WHAT'S READY</p>
            <h2 id="foundation-title">骨架已就位，好戏待开场</h2>
          </div>
          <p>
            第一阶段只搭建工程基础：不连接数据库、不包含业务接口，也不提前实现登录鉴权。
          </p>
        </div>

        <div class="ready-grid">
          <article v-for="(item, index) in readyItems" :key="item.title" class="ready-card">
            <div class="ready-card__top">
              <span class="icon-tile">
                <el-icon><component :is="item.icon" /></el-icon>
              </span>
              <span class="ready-card__index">0{{ index + 1 }}</span>
            </div>
            <h3>{{ item.title }}</h3>
            <p>{{ item.description }}</p>
          </article>
        </div>
      </section>

      <section class="roadmap-section" aria-labelledby="roadmap-title">
        <div class="section-heading">
          <div>
            <p class="eyebrow"><span></span> NEXT ACT</p>
            <h2 id="roadmap-title">下一幕，值得期待</h2>
          </div>
          <p>以下为后续阶段的规划方向，当前版本尚未实现对应业务功能。</p>
        </div>

        <div class="roadmap-grid">
          <article v-for="item in roadmapItems" :key="item.title" class="roadmap-card">
            <span class="roadmap-card__icon">
              <el-icon><component :is="item.icon" /></el-icon>
            </span>
            <div>
              <span class="soon-label">即将开放</span>
              <h3>{{ item.title }}</h3>
              <p>{{ item.description }}</p>
            </div>
          </article>
        </div>
      </section>
    </main>

    <footer class="site-footer">
      <span>电影票务管理系统 · 课程项目</span>
      <span>Spring Boot 4.1.1 · Vue 3 · Element Plus</span>
    </footer>
  </div>
</template>

<style scoped>
.home-page {
  position: relative;
  min-height: 100vh;
  padding: 0 clamp(20px, 5vw, 72px);
  overflow: hidden;
  color: #f2ece0;
  background:
    radial-gradient(circle at 78% 4%, rgba(229, 173, 75, 0.18), transparent 30rem),
    radial-gradient(circle at 10% 28%, rgba(166, 47, 57, 0.16), transparent 28rem),
    linear-gradient(180deg, #080b12 0%, #0b0f18 45%, #080b12 100%);
}

.backdrop {
  position: absolute;
  z-index: 0;
  border-radius: 999px;
  pointer-events: none;
  opacity: 0.28;
  filter: blur(90px);
}

.backdrop--one {
  top: -160px;
  right: -100px;
  width: 430px;
  height: 430px;
  background: #c8892c;
}

.backdrop--two {
  top: 420px;
  left: -200px;
  width: 360px;
  height: 360px;
  background: #7b2535;
}

.site-header,
main,
.site-footer {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 1240px;
  margin-right: auto;
  margin-left: auto;
}

.site-header {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 16px 24px;
  padding: 28px 0;
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 12px;
}

.brand__mark {
  display: grid;
  flex: 0 0 auto;
  width: 42px;
  height: 42px;
  color: #1a1307;
  background: linear-gradient(145deg, #f6d48e, #d8a247);
  border-radius: 13px;
  box-shadow: 0 10px 30px rgba(240, 195, 106, 0.18);
  place-items: center;
}

.brand__text {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.brand__text strong {
  font-family: var(--font-serif);
  font-size: 18px;
  letter-spacing: 0.04em;
  color: #f7f0e3;
}

.brand__text small {
  font-size: 9px;
  font-weight: 700;
  letter-spacing: 0.18em;
  color: var(--faint);
}

.header-status {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
}

.phase-pill {
  padding: 7px 12px;
  font-size: 12px;
  color: #bdb5a5;
  background: rgba(255, 255, 255, 0.035);
  border: 1px solid var(--line);
  border-radius: 999px;
}

.status-tag.el-tag {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  height: 32px;
  padding: 0 12px;
  font-weight: 600;
  border: 1px solid transparent;
  background: rgba(255, 255, 255, 0.06);
}

.status-dot {
  display: inline-block;
  width: 7px;
  height: 7px;
  background: #9aa3b2;
  border-radius: 50%;
}

.status-dot.is-online {
  background: #6fd49b;
  box-shadow: 0 0 0 3px rgba(111, 212, 155, 0.14);
}

.status-dot.is-offline {
  background: #ef8175;
  box-shadow: 0 0 0 3px rgba(239, 129, 117, 0.14);
}

.status-dot.is-loading {
  background: #f0c36a;
  animation: pulse 1.3s ease-in-out infinite;
}

.hero {
  display: grid;
  grid-template-columns: minmax(0, 1.08fr) minmax(320px, 0.92fr);
  gap: clamp(32px, 6vw, 80px);
  align-items: center;
  padding: clamp(44px, 7vw, 84px) 0 clamp(56px, 7vw, 86px);
}

.eyebrow {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0 0 16px;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.2em;
  color: var(--gold);
}

.eyebrow span {
  display: inline-block;
  width: 26px;
  height: 1px;
  background: currentColor;
  opacity: 0.75;
}

.hero h1 {
  margin: 0;
  font-family: var(--font-serif);
  font-size: clamp(42px, 5.5vw, 76px);
  font-weight: 700;
  line-height: 1.14;
  letter-spacing: -0.02em;
  color: #f9f4e9;
}

.hero h1 em {
  font-style: normal;
  color: var(--gold);
}

.hero__lead {
  max-width: 560px;
  margin: 24px 0 0;
  font-size: clamp(15px, 1.4vw, 17px);
  line-height: 1.9;
  color: var(--muted);
}

.hero__actions {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  margin-top: 34px;
}

.hero__actions .el-button + .el-button {
  margin-left: 0;
}

.gold-button.el-button {
  --el-button-text-color: #1a1307;
  --el-button-bg-color: #f0c36a;
  --el-button-border-color: #f0c36a;
  --el-button-hover-text-color: #1a1307;
  --el-button-hover-bg-color: #ffd68a;
  --el-button-hover-border-color: #ffd68a;
  --el-button-active-text-color: #1a1307;
  --el-button-active-bg-color: #dba94d;
  --el-button-active-border-color: #dba94d;
  height: 48px;
  padding: 0 24px;
  font-weight: 700;
  letter-spacing: 0.02em;
  border-radius: 10px;
}

.ghost-button.el-button {
  --el-button-text-color: #e9e4da;
  --el-button-bg-color: rgba(255, 255, 255, 0.03);
  --el-button-border-color: rgba(255, 255, 255, 0.18);
  --el-button-hover-text-color: #f6d48e;
  --el-button-hover-bg-color: rgba(255, 255, 255, 0.06);
  --el-button-hover-border-color: rgba(240, 195, 106, 0.4);
  --el-button-disabled-text-color: #8992a1;
  --el-button-disabled-bg-color: rgba(255, 255, 255, 0.025);
  --el-button-disabled-border-color: rgba(255, 255, 255, 0.1);
  height: 48px;
  padding: 0 22px;
  border-radius: 10px;
}

.hero__points {
  display: flex;
  flex-wrap: wrap;
  gap: 12px 24px;
  padding: 0;
  margin: 32px 0 0;
  font-size: 13px;
  color: #c4c9d2;
  list-style: none;
}

.hero__points li {
  display: inline-flex;
  align-items: center;
  gap: 7px;
}

.hero__points .el-icon {
  color: var(--gold);
}

.hero__visual {
  display: flex;
  justify-content: center;
  perspective: 1200px;
}

.ticket-art {
  position: relative;
  width: min(100%, 390px);
  padding: 26px 26px 24px;
  overflow: hidden;
  background: linear-gradient(160deg, #212731 0%, #121822 52%, #0c1119 100%);
  border: 1px solid rgba(255, 255, 255, 0.13);
  border-radius: 24px;
  box-shadow:
    0 32px 80px rgba(0, 0, 0, 0.5),
    inset 0 1px 0 rgba(255, 255, 255, 0.08);
  transform: rotate(2.5deg);
  animation: ticket-float 8s ease-in-out infinite;
}

.ticket-art__glow {
  position: absolute;
  top: -90px;
  right: -70px;
  width: 220px;
  height: 220px;
  pointer-events: none;
  background: rgba(240, 195, 106, 0.16);
  border-radius: 50%;
  filter: blur(50px);
}

.ticket-art__head {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.16em;
  color: rgba(240, 195, 106, 0.8);
}

.ticket-art__kicker {
  margin: 34px 0 6px;
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 0.2em;
  color: var(--faint);
}

.ticket-art h2 {
  margin: 0;
  font-family: var(--font-serif);
  font-size: clamp(38px, 4.2vw, 52px);
  font-weight: 700;
  line-height: 1.15;
  letter-spacing: 0.08em;
  color: #f7e7c5;
}

.ticket-art__sub {
  margin: 9px 0 0;
  font-size: 10px;
  letter-spacing: 0.18em;
  color: rgba(255, 255, 255, 0.38);
}

.cinema-screen {
  position: relative;
  height: 10px;
  margin: 30px 8px 0;
  overflow: visible;
  background: linear-gradient(180deg, rgba(246, 212, 142, 0.86), rgba(246, 212, 142, 0.16));
  border-radius: 60% 60% 2px 2px / 100% 100% 2px 2px;
  clip-path: polygon(6% 0, 94% 0, 100% 100%, 0 100%);
}

.cinema-screen span {
  position: absolute;
  top: -18px;
  right: -18px;
  left: -18px;
  height: 48px;
  background: rgba(240, 195, 106, 0.2);
  filter: blur(22px);
}

.seat-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 8px;
  max-width: 250px;
  margin: 22px auto 6px;
}

.seat-grid span {
  height: 15px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.07);
  border-radius: 5px 5px 3px 3px;
}

.seat-grid span.is-picked {
  background: linear-gradient(180deg, #f6d48e, #c99336);
  border-color: transparent;
  box-shadow: 0 0 16px rgba(243, 197, 106, 0.4);
}

.ticket-art__tear {
  position: relative;
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 24px -26px 18px;
  font-size: 9px;
  letter-spacing: 0.16em;
  color: rgba(240, 195, 106, 0.66);
}

.ticket-art__tear::before,
.ticket-art__tear::after {
  position: absolute;
  top: 50%;
  width: 22px;
  height: 22px;
  content: '';
  background: #080b12;
  border-radius: 50%;
  transform: translateY(-50%);
}

.ticket-art__tear::before {
  left: -11px;
}

.ticket-art__tear::after {
  right: -11px;
}

.ticket-art__tear i {
  flex: 1;
  border-top: 1px dashed rgba(255, 255, 255, 0.18);
}

.ticket-art__tear span {
  white-space: nowrap;
}

.ticket-art__foot {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 18px;
}

.ticket-art__foot small {
  display: block;
  margin-bottom: 5px;
  font-size: 9px;
  letter-spacing: 0.16em;
  color: var(--faint);
}

.ticket-art__foot strong {
  font-size: 14px;
  font-weight: 600;
  letter-spacing: 0.04em;
  color: #ece5d8;
}

.barcode {
  display: flex;
  align-items: stretch;
  gap: 3px;
  height: 34px;
}

.barcode i {
  width: 2px;
  background: rgba(255, 255, 255, 0.55);
}

.barcode i:nth-child(3n) {
  width: 4px;
}

.barcode i:nth-child(4n + 1) {
  background: rgba(240, 195, 106, 0.72);
}

.status-section,
.foundation-section,
.roadmap-section {
  scroll-margin-top: 20px;
}

.status-section {
  padding-top: clamp(12px, 2vw, 24px);
}

.foundation-section {
  padding-top: clamp(58px, 7vw, 96px);
}

.roadmap-section {
  padding-top: clamp(58px, 7vw, 96px);
}

.section-heading {
  display: flex;
  flex-wrap: wrap;
  gap: 16px 32px;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 26px;
}

.section-heading .eyebrow {
  margin-bottom: 8px;
}

.section-heading h2 {
  margin: 0;
  font-family: var(--font-serif);
  font-size: clamp(28px, 3.4vw, 42px);
  font-weight: 700;
  line-height: 1.25;
  letter-spacing: -0.01em;
  color: #f5efe3;
}

.section-heading > p {
  max-width: 460px;
  margin: 0;
  font-size: 14px;
  line-height: 1.8;
  color: var(--muted);
}

.section-heading code,
.health-card code {
  font-family: 'Cascadia Code', 'JetBrains Mono', Consolas, monospace;
  font-size: 0.92em;
  color: #ddd0b7;
}

.status-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.5fr) minmax(280px, 0.8fr);
  gap: 20px;
}

.health-card,
.endpoint-card {
  padding: clamp(22px, 3vw, 32px);
  background: linear-gradient(160deg, rgba(24, 30, 42, 0.92), rgba(14, 19, 28, 0.9));
  border: 1px solid var(--line);
  border-radius: 22px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.22);
}

.health-card {
  position: relative;
  overflow: hidden;
}

.health-card::after {
  position: absolute;
  top: 0;
  right: 10%;
  left: 10%;
  height: 1px;
  content: '';
  background: linear-gradient(90deg, transparent, rgba(240, 195, 106, 0.55), transparent);
}

.health-card__top {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  align-items: flex-start;
  justify-content: space-between;
}

.health-card__title {
  display: flex;
  gap: 13px;
  align-items: center;
}

.icon-tile {
  display: grid;
  flex: 0 0 auto;
  width: 42px;
  height: 42px;
  color: var(--gold);
  background: rgba(240, 195, 106, 0.09);
  border: 1px solid rgba(240, 195, 106, 0.2);
  border-radius: 12px;
  place-items: center;
}

.health-card__title small {
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.14em;
  color: var(--faint);
}

.health-card__title h3 {
  margin: 3px 0 0;
  font-size: 17px;
  font-weight: 600;
  color: #f4efe5;
}

.health-card__top > code {
  padding: 7px 10px;
  font-size: 12px;
  color: #c8c0b0;
  white-space: nowrap;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid var(--line);
  border-radius: 8px;
}

.health-indicator {
  display: flex;
  gap: 16px;
  align-items: center;
  padding: 18px;
  margin-top: 26px;
  background: rgba(7, 10, 16, 0.5);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 16px;
}

.health-indicator__icon {
  display: grid;
  flex: 0 0 auto;
  width: 56px;
  height: 56px;
  color: #a3adbd;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  place-items: center;
}

.health-indicator__icon.is-online {
  color: #79d6a4;
  background: rgba(68, 190, 124, 0.1);
}

.health-indicator__icon.is-offline {
  color: #f08a7e;
  background: rgba(232, 96, 80, 0.1);
}

.health-indicator__icon.is-loading .el-icon {
  animation: spin 1.2s linear infinite;
}

.health-indicator strong {
  display: block;
  font-size: 16px;
  font-weight: 600;
  color: #f4efe5;
}

.health-indicator p {
  margin: 7px 0 0;
  font-size: 13px;
  color: var(--muted);
  word-break: break-word;
}

.health-meta {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
  margin: 22px 0 0;
}

.health-meta div {
  min-width: 0;
  padding: 13px 14px;
  background: rgba(255, 255, 255, 0.028);
  border: 1px solid rgba(255, 255, 255, 0.055);
  border-radius: 12px;
}

.health-meta dt {
  font-size: 11px;
  color: var(--faint);
}

.health-meta dd {
  margin: 7px 0 0;
  overflow: hidden;
  font-size: 13px;
  color: #e8e2d8;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.health-card__actions {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  align-items: center;
  margin-top: 20px;
  font-size: 12px;
  color: var(--faint);
}

.health-card__actions .el-button {
  --el-button-text-color: #f0e9db;
  --el-button-bg-color: rgba(255, 255, 255, 0.05);
  --el-button-border-color: rgba(255, 255, 255, 0.14);
  --el-button-hover-text-color: #1a1307;
  --el-button-hover-bg-color: #f0c36a;
  --el-button-hover-border-color: #f0c36a;
  --el-button-active-text-color: #1a1307;
  --el-button-active-bg-color: #dba94d;
  --el-button-active-border-color: #dba94d;
  --el-button-disabled-text-color: #c7bdab;
  --el-button-disabled-bg-color: rgba(255, 255, 255, 0.05);
  --el-button-disabled-border-color: rgba(255, 255, 255, 0.1);
  border-radius: 9px;
}

.health-card__actions > span {
  flex: 1 1 200px;
  line-height: 1.7;
}

.endpoint-card .eyebrow {
  margin-bottom: 12px;
}

.endpoint-card h3 {
  margin: 0 0 16px;
  font-size: 18px;
  font-weight: 600;
  color: #f4efe5;
}

.endpoint-card ul {
  display: grid;
  gap: 4px;
  padding: 0;
  margin: 0;
  list-style: none;
}

.endpoint-card li {
  display: flex;
  gap: 12px;
  align-items: center;
  padding: 11px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.endpoint-card li:last-child {
  border-bottom: none;
}

.endpoint-card__icon {
  display: grid;
  flex: 0 0 auto;
  width: 34px;
  height: 34px;
  color: var(--gold);
  background: rgba(255, 255, 255, 0.04);
  border-radius: 10px;
  place-items: center;
}

.endpoint-card li div {
  display: flex;
  flex-direction: column;
  gap: 3px;
  min-width: 0;
}

.endpoint-card small {
  font-size: 11px;
  color: var(--faint);
}

.endpoint-card a,
.endpoint-card li div > span {
  font-size: 13px;
  color: #e3dccf;
  word-break: break-all;
}

.endpoint-card a:hover {
  color: var(--gold);
}

.endpoint-card__note {
  padding: 13px 14px;
  margin: 16px 0 0;
  font-size: 12px;
  line-height: 1.7;
  color: #bdb5a5;
  background: rgba(240, 195, 106, 0.06);
  border: 1px solid rgba(240, 195, 106, 0.1);
  border-radius: 12px;
}

.ready-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.ready-card {
  position: relative;
  padding: 26px;
  background: rgba(255, 255, 255, 0.035);
  border: 1px solid var(--line);
  border-radius: 20px;
  transition:
    transform 0.25s ease,
    border-color 0.25s ease,
    background 0.25s ease;
}

.ready-card:hover {
  background: rgba(255, 255, 255, 0.045);
  border-color: rgba(240, 195, 106, 0.28);
  transform: translateY(-4px);
}

.ready-card__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.ready-card__index {
  font-family: Georgia, serif;
  font-size: 14px;
  letter-spacing: 0.08em;
  color: rgba(255, 255, 255, 0.22);
}

.ready-card h3 {
  margin: 22px 0 10px;
  font-size: 18px;
  font-weight: 600;
  color: #f0eadd;
}

.ready-card p {
  margin: 0;
  font-size: 13px;
  line-height: 1.85;
  color: var(--muted);
}

.roadmap-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.roadmap-card {
  display: flex;
  gap: 16px;
  align-items: flex-start;
  padding: 22px 24px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.035), rgba(255, 255, 255, 0.015));
  border: 1px solid rgba(255, 255, 255, 0.07);
  border-radius: 18px;
}

.roadmap-card__icon {
  display: grid;
  flex: 0 0 auto;
  width: 42px;
  height: 42px;
  color: #ddbc83;
  background: rgba(240, 195, 106, 0.07);
  border: 1px solid rgba(240, 195, 106, 0.13);
  border-radius: 12px;
  place-items: center;
}

.soon-label {
  display: inline-block;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.08em;
  color: var(--gold);
}

.roadmap-card h3 {
  margin: 6px 0 8px;
  font-size: 17px;
  font-weight: 600;
  color: #eee8dc;
}

.roadmap-card p {
  margin: 0;
  font-size: 13px;
  line-height: 1.8;
  color: var(--muted);
}

.site-footer {
  display: flex;
  flex-wrap: wrap;
  gap: 10px 24px;
  justify-content: space-between;
  padding: 24px 0 32px;
  margin-top: clamp(56px, 7vw, 88px);
  font-size: 12px;
  letter-spacing: 0.02em;
  color: var(--faint);
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

@keyframes ticket-float {
  0%,
  100% {
    transform: rotate(2.5deg) translateY(0);
  }

  50% {
    transform: rotate(1.5deg) translateY(-10px);
  }
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

@keyframes pulse {
  0%,
  100% {
    opacity: 1;
  }

  50% {
    opacity: 0.4;
  }
}

@media (max-width: 980px) {
  .hero {
    grid-template-columns: 1fr;
    padding-top: 36px;
  }

  .hero__visual {
    margin-top: 8px;
  }

  .status-layout {
    grid-template-columns: 1fr;
  }

  .ready-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 680px) {
  .site-header {
    align-items: flex-start;
    padding-top: 20px;
  }

  .header-status {
    width: 100%;
    justify-content: space-between;
  }

  .hero {
    padding-top: 28px;
  }

  .hero__actions {
    align-items: stretch;
  }

  .hero__actions .el-button {
    width: 100%;
  }

  .roadmap-grid {
    grid-template-columns: 1fr;
  }

  .health-meta {
    grid-template-columns: 1fr;
  }

  .ticket-art {
    animation: none;
    transform: none;
  }
}

@media (prefers-reduced-motion: reduce) {
  *,
  *::before,
  *::after {
    scroll-behavior: auto !important;
    animation-duration: 0.01ms !important;
    animation-iteration-count: 1 !important;
    transition-duration: 0.01ms !important;
  }
}
</style>
