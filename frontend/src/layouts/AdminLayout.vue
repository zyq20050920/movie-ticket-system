<script setup>
import { useRoute } from 'vue-router'

const route = useRoute()

const adminLinks = [
  { name: 'admin-dashboard', label: '统计看板' },
  { name: 'admin-movies', label: '电影管理' },
  { name: 'admin-halls', label: '影厅管理' },
  { name: 'admin-showtimes', label: '场次管理' },
  { name: 'admin-orders', label: '订单监控' },
  { name: 'admin-users', label: '用户管理' },
]
</script>

<template>
  <div class="admin-shell">
    <div class="admin-subnav-wrap">
      <div class="admin-subnav">
        <span class="admin-subnav__label">
          <span class="admin-subnav__dot"></span>
          运营管理
        </span>
        <nav class="admin-subnav__links" aria-label="管理后台导航">
          <router-link
            v-for="item in adminLinks"
            :key="item.name"
            class="admin-subnav__link"
            :class="{ 'is-active': route.name === item.name }"
            :to="{ name: item.name }"
            :aria-current="route.name === item.name ? 'page' : undefined"
          >
            {{ item.label }}
          </router-link>
        </nav>
      </div>
    </div>
    <router-view />
  </div>
</template>

<style scoped>
.admin-shell {
  min-height: 100vh;
  background: #080b12;
}

.admin-subnav-wrap {
  position: sticky;
  top: 67px;
  z-index: 20;
  background: rgba(8, 11, 18, 0.94);
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.admin-subnav {
  display: flex;
  gap: 22px;
  align-items: center;
  width: 100%;
  max-width: 1320px;
  padding: 12px clamp(20px, 5vw, 48px);
  margin: 0 auto;
  overflow-x: auto;
}

.admin-subnav__label {
  display: inline-flex;
  flex: 0 0 auto;
  gap: 8px;
  align-items: center;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.16em;
  color: var(--gold);
  white-space: nowrap;
}

.admin-subnav__dot {
  width: 6px;
  height: 6px;
  background: var(--gold);
  border-radius: 50%;
  box-shadow: 0 0 12px rgba(240, 195, 106, 0.75);
}

.admin-subnav__links {
  display: flex;
  flex: 0 0 auto;
  gap: 6px;
  align-items: center;
}

.admin-subnav__link {
  padding: 7px 12px;
  font-size: 13px;
  font-weight: 600;
  color: #b7c1d1;
  white-space: nowrap;
  border-radius: 8px;
  transition:
    color 0.2s ease,
    background 0.2s ease;
}

.admin-subnav__link:hover {
  color: #f0d59d;
  background: rgba(255, 255, 255, 0.04);
}

.admin-subnav__link.is-active {
  font-weight: 700;
  color: #1a1307;
  background: linear-gradient(180deg, #f0c573, #d7a94f);
}

@media (max-width: 720px) {
  .admin-subnav {
    gap: 12px;
    padding: 10px 18px;
  }

  .admin-subnav-wrap {
    position: static;
  }

  .admin-subnav__label {
    display: none;
  }
}
</style>
