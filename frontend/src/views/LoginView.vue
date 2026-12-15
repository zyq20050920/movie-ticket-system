<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Lock, User } from '@element-plus/icons-vue'

import AuthLayout from '@/layouts/AuthLayout.vue'
import { useAuthStore } from '@/stores/auth'
import { resolveErrorMessage } from '@/utils/error'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const formRef = ref()
const form = reactive({
  username: '',
  password: '',
})
const submitting = ref(false)
const errorMessage = ref('')

const rules = {
  username: [{ required: true, whitespace: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

function clearError() {
  errorMessage.value = ''
}

function resolveRedirect(value) {
  if (typeof value !== 'string' || !value.startsWith('/') || value.startsWith('//')) {
    return '/'
  }
  if (
    value === '/login' ||
    value.startsWith('/login?') ||
    value === '/register' ||
    value.startsWith('/register?')
  ) {
    return '/'
  }
  return value
}

onMounted(() => {
  if (typeof route.query.username === 'string') {
    form.username = route.query.username
  }
})

async function handleSubmit() {
  if (submitting.value) {
    return
  }
  errorMessage.value = ''
  const valid = formRef.value ? await formRef.value.validate().catch(() => false) : false
  if (!valid) {
    return
  }

  submitting.value = true
  try {
    const user = await authStore.login({
      username: form.username.trim(),
      password: form.password,
    })
    ElMessage.success(`欢迎回来，${user.nickname}`)
    await router.replace(resolveRedirect(route.query.redirect))
  } catch (error) {
    errorMessage.value = resolveErrorMessage(error, '登录失败，请检查账号或密码')
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <AuthLayout>
    <div class="auth-heading">
      <p class="auth-kicker">WELCOME BACK</p>
      <h1 class="auth-title">欢迎回来</h1>
      <p class="auth-subtitle">登录你的票务账号，继续这一段光影旅程。</p>
    </div>

    <div v-if="errorMessage" class="auth-error" role="alert">{{ errorMessage }}</div>

    <el-form
      ref="formRef"
      class="auth-form"
      :model="form"
      :rules="rules"
      label-position="top"
      size="large"
      @submit.prevent
    >
      <el-form-item label="账号" prop="username">
        <el-input
          v-model="form.username"
          :prefix-icon="User"
          placeholder="请输入账号"
          autocomplete="username"
          maxlength="50"
          clearable
          @input="clearError"
        />
      </el-form-item>

      <el-form-item label="密码" prop="password">
        <el-input
          v-model="form.password"
          type="password"
          show-password
          :prefix-icon="Lock"
          placeholder="请输入密码"
          autocomplete="current-password"
          maxlength="32"
          @input="clearError"
          @keyup.enter="handleSubmit"
        />
      </el-form-item>

      <el-button
        class="auth-submit"
        type="primary"
        size="large"
        :loading="submitting"
        @click="handleSubmit"
      >
        {{ submitting ? '正在登录…' : '登录' }}
      </el-button>
    </el-form>

    <p class="auth-switch">
      还没有账号？
      <router-link :to="{ name: 'register' }">立即注册</router-link>
    </p>

    <div class="auth-demo" aria-label="课程演示账号">
      <span class="auth-demo__label">课程演示账号</span>
      <p>管理员：<code>admin01</code> / <code>Test@1234</code></p>
      <p>学生：<code>2024001</code> / <code>Test@1234</code></p>
    </div>
  </AuthLayout>
</template>
