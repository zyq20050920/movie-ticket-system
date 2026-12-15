<script setup>
import { Film } from '@element-plus/icons-vue'

import '@/styles/auth.css'
</script>

<template>
  <div class="auth-shell">
    <section class="auth-showcase" aria-label="平台介绍">
      <router-link class="auth-brand" :to="{ name: 'login' }" aria-label="电影票务管理系统">
        <span class="auth-brand__mark">
          <el-icon :size="22"><Film /></el-icon>
        </span>
        <span class="auth-brand__text">
          <strong>电影票务管理系统</strong>
          <small>MOVIE TICKET SYSTEM</small>
        </span>
      </router-link>

      <div class="auth-showcase__main">
        <p class="auth-eyebrow"><span></span> MEMBER ACCESS</p>
        <h1>让每一场好电影，<br /><em>都有好座位。</em></h1>
        <p class="auth-showcase__lead">
          登录你的票务账号，管理观影行程，在光影之间找到属于自己的位置。
        </p>

        <div class="auth-feature-row" aria-label="账号与安全特性">
          <span class="auth-feature-chip">安全登录</span>
          <span class="auth-feature-chip">JWT 会话</span>
          <span class="auth-feature-chip">角色权限</span>
        </div>

        <div class="member-pass" aria-hidden="true">
          <div class="member-pass__head">
            <span>SCREEN 03</span>
            <span>19:30</span>
          </div>
          <div class="member-pass__screen"></div>
          <div class="member-pass__seats">
            <span
              v-for="seat in 36"
              :key="seat"
              :class="{ 'is-picked': seat === 11 || seat === 19 || seat === 26 }"
            ></span>
          </div>
          <div class="member-pass__tear"></div>
          <div class="member-pass__foot">
            <span>ADMIT ONE</span>
            <span>MEMBER PASS · 2026</span>
          </div>
        </div>
      </div>

      <p class="auth-showcase__foot">电影票务管理系统 · 账号认证与权限</p>
    </section>

    <section class="auth-panel">
      <router-link
        class="auth-brand auth-mobile-brand"
        :to="{ name: 'login' }"
        aria-label="电影票务管理系统"
      >
        <span class="auth-brand__mark">
          <el-icon :size="22"><Film /></el-icon>
        </span>
        <span class="auth-brand__text">
          <strong>电影票务管理系统</strong>
          <small>MOVIE TICKET SYSTEM</small>
        </span>
      </router-link>

      <div class="auth-card">
        <slot />
      </div>

      <p class="auth-panel__foot">© 2026 电影票务管理系统 · 课程项目</p>
    </section>
  </div>
</template>
