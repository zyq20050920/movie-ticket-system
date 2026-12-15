<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Film, SwitchButton } from '@element-plus/icons-vue'

import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const nickname = computed(() => authStore.user?.nickname || '影迷')
const username = computed(() => authStore.user?.username || '')
const avatarLetter = computed(() => Array.from(nickname.value)[0]?.toUpperCase() || '影')
const roleLabel = computed(() => authStore.roleLabel)
const isAdmin = computed(() => authStore.isAdmin)

const navItems = computed(() => {
  const items = [
    {
      name: 'home',
      label: '电影广场',
      to: { name: 'home' },
      active:
        route.name === 'home' ||
        route.name === 'movie-detail' ||
        route.name === 'seat-selection',
    },
    {
      name: 'my-orders',
      label: '我的订单',
      to: { name: 'my-orders' },
      active: route.name === 'my-orders',
    },
  ]
  if (isAdmin.value) {
    items.push(
      {
        name: 'admin-movies',
        label: '电影管理',
        to: { name: 'admin-movies' },
        active: route.name === 'admin-movies',
      },
      {
        name: 'admin-halls',
        label: '影厅管理',
        to: { name: 'admin-halls' },
        active: route.name === 'admin-halls',
      },
      {
        name: 'admin-showtimes',
        label: '场次管理',
        to: { name: 'admin-showtimes' },
        active: route.name === 'admin-showtimes',
      },
      {
        name: 'admin-orders',
        label: '订单管理',
        to: { name: 'admin-orders' },
        active: route.name === 'admin-orders',
      },
    )
  }
  return items
})

onMounted(async () => {
  if (!authStore.token) {
    return
  }
  try {
    await authStore.fetchCurrentUser()
  } catch {
    // 401 会话失效由 Axios 响应拦截器统一清理并跳转登录页
  }
})

async function handleLogout() {
  authStore.logout()
  ElMessage.success('已退出登录')
  await router.replace({ name: 'login' })
}
</script>

<template>
  <div class="app-layout">
    <header class="app-topbar">
      <div class="app-topbar__inner">
        <router-link class="app-brand" :to="{ name: 'home' }" aria-label="电影票务管理系统首页">
          <span class="app-brand__mark">
            <el-icon :size="21"><Film /></el-icon>
          </span>
          <span class="app-brand__text">
            <strong>电影票务管理系统</strong>
            <small>MOVIE TICKET SYSTEM</small>
          </span>
        </router-link>

        <nav class="app-nav" aria-label="主导航">
          <router-link
            v-for="item in navItems"
            :key="item.name"
            class="app-nav__link"
            :class="{ 'is-active': item.active }"
            :to="item.to"
          >
            {{ item.label }}
          </router-link>
        </nav>

        <div class="app-user">
          <span class="app-avatar" aria-hidden="true">{{ avatarLetter }}</span>
          <div class="app-user__text">
            <strong>{{ nickname }}</strong>
            <small>{{ username }}</small>
          </div>
          <el-tag
            class="app-role"
            :type="isAdmin ? 'warning' : 'info'"
            effect="dark"
            round
            size="small"
          >
            {{ roleLabel }}
          </el-tag>
          <el-button class="app-logout" :icon="SwitchButton" @click="handleLogout">
            退出登录
          </el-button>
        </div>
      </div>
    </header>

    <div class="app-content">
      <router-view />
    </div>
  </div>
</template>

<style scoped>
.app-layout {
  min-height: 100vh;
  background: #080b12;
}

.app-topbar {
  position: sticky;
  top: 0;
  z-index: 30;
  background: rgba(8, 11, 18, 0.9);
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(16px);
}

.app-topbar__inner {
  display: flex;
  flex-wrap: wrap;
  gap: 14px 24px;
  align-items: center;
  width: 100%;
  max-width: 1320px;
  padding: 14px clamp(20px, 5vw, 48px);
  margin: 0 auto;
}

.app-brand {
  display: inline-flex;
  gap: 11px;
  align-items: center;
  flex: 0 0 auto;
}

.app-brand__mark {
  display: grid;
  width: 38px;
  height: 38px;
  color: #1a1307;
  background: linear-gradient(145deg, #f6d48e, #d8a247);
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(240, 195, 106, 0.16);
  place-items: center;
}

.app-brand__text {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.app-brand__text strong {
  font-family: var(--font-serif);
  font-size: 17px;
  letter-spacing: 0.04em;
  color: #f7f0e3;
}

.app-brand__text small {
  font-size: 8px;
  font-weight: 700;
  letter-spacing: 0.18em;
  color: var(--faint);
}

.app-nav {
  display: flex;
  gap: 22px;
  align-items: center;
  padding-left: 22px;
  border-left: 1px solid rgba(255, 255, 255, 0.09);
}

.app-nav__link {
  position: relative;
  padding: 6px 0;
  font-size: 13px;
  font-weight: 600;
  color: #d9d2c6;
  white-space: nowrap;
  transition: color 0.2s ease;
}

.app-nav__link:hover,
.app-nav__link.is-active {
  color: var(--gold);
}

.app-nav__link.is-active::after {
  position: absolute;
  right: 0;
  bottom: 0;
  left: 0;
  height: 2px;
  content: '';
  background: var(--gold);
  border-radius: 2px;
}

.app-user {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-left: auto;
}

.app-avatar {
  display: grid;
  flex: 0 0 auto;
  width: 36px;
  height: 36px;
  font-family: var(--font-serif);
  font-size: 16px;
  font-weight: 700;
  color: #f4d89a;
  background: rgba(240, 195, 106, 0.1);
  border: 1px solid rgba(240, 195, 106, 0.28);
  border-radius: 50%;
  place-items: center;
}

.app-user__text {
  display: flex;
  flex-direction: column;
  gap: 1px;
  min-width: 0;
  margin-right: 4px;
}

.app-user__text strong {
  max-width: 140px;
  overflow: hidden;
  font-size: 13px;
  font-weight: 600;
  color: #f1ebdf;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.app-user__text small {
  font-size: 11px;
  color: var(--faint);
}

.app-role.el-tag {
  height: 25px;
  padding: 0 10px;
  font-weight: 600;
  border: 1px solid rgba(255, 255, 255, 0.08);
  background: rgba(255, 255, 255, 0.05);
}

.app-logout.el-button {
  --el-button-text-color: #d9d2c6;
  --el-button-bg-color: rgba(255, 255, 255, 0.04);
  --el-button-border-color: rgba(255, 255, 255, 0.13);
  --el-button-hover-text-color: #1a1307;
  --el-button-hover-bg-color: #f0c36a;
  --el-button-hover-border-color: #f0c36a;
  --el-button-active-text-color: #1a1307;
  --el-button-active-bg-color: #dba94d;
  --el-button-active-border-color: #dba94d;
  height: 34px;
  padding: 0 12px;
  font-size: 12px;
  border-radius: 9px;
}

.app-content {
  min-height: calc(100vh - 67px);
}

@media (max-width: 760px) {
  .app-topbar__inner {
    gap: 10px 12px;
    padding: 12px 18px;
  }

  .app-brand__text strong {
    font-size: 15px;
  }

  .app-brand__text small {
    display: none;
  }

  .app-brand {
    order: 1;
  }

  .app-nav {
    order: 3;
    width: 100%;
    padding: 10px 0 0;
    overflow-x: auto;
    border-top: 1px solid rgba(255, 255, 255, 0.07);
    border-left: none;
  }

  .app-user {
    order: 2;
    width: 100%;
    padding-top: 10px;
    margin-left: 0;
    border-top: 1px solid rgba(255, 255, 255, 0.07);
  }

  .app-user__text {
    margin-right: auto;
  }

  .app-user__text small {
    display: none;
  }
}

@media (max-width: 380px) {
  .app-logout.el-button {
    padding: 0 9px;
    font-size: 0;
  }

  .app-logout.el-button :deep(.el-icon) {
    margin: 0;
    font-size: 14px;
  }
}
</style>
