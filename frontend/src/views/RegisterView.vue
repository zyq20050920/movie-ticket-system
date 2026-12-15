<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Lock, User, UserFilled } from '@element-plus/icons-vue'

import AuthLayout from '@/layouts/AuthLayout.vue'
import { useAuthStore } from '@/stores/auth'
import { resolveErrorMessage } from '@/utils/error'

const router = useRouter()
const authStore = useAuthStore()

const formRef = ref()
const form = reactive({
  username: '',
  nickname: '',
  password: '',
  confirmPassword: '',
})
const submitting = ref(false)
const errorMessage = ref('')

function validateConfirmPassword(_rule, value, callback) {
  if (!value) {
    callback(new Error('请再次输入密码'))
    return
  }
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
    return
  }
  callback()
}

const rules = {
  username: [
    { required: true, whitespace: true, message: '请输入账号', trigger: 'blur' },
    {
      pattern: /^[A-Za-z0-9_]{4,20}$/,
      message: '账号需为 4-20 位字母、数字或下划线',
      trigger: 'blur',
    },
  ],
  nickname: [
    { required: true, whitespace: true, message: '请输入昵称', trigger: 'blur' },
    { min: 2, max: 20, message: '昵称长度需为 2-20 个字符', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度需为 6-32 位', trigger: 'blur' },
    { pattern: /^\S+$/, message: '密码不能包含空格', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' },
  ],
}

function clearError() {
  errorMessage.value = ''
}

function handlePasswordInput() {
  clearError()
  if (form.confirmPassword) {
    formRef.value?.validateField('confirmPassword').catch(() => {})
  }
}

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
    await authStore.register({
      username: form.username.trim(),
      nickname: form.nickname.trim(),
      password: form.password,
      confirmPassword: form.confirmPassword,
    })
    ElMessage.success('注册成功，请登录')
    await router.replace({
      name: 'login',
      query: { username: form.username.trim() },
    })
  } catch (error) {
    errorMessage.value = resolveErrorMessage(error, '注册失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <AuthLayout>
    <div class="auth-heading">
      <p class="auth-kicker">JOIN US</p>
      <h1 class="auth-title">创建账号</h1>
      <p class="auth-subtitle">注册一个票务账号，开启属于你的观影旅程。</p>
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
          placeholder="4-20 位字母、数字或下划线"
          autocomplete="username"
          maxlength="20"
          clearable
          @input="clearError"
        />
      </el-form-item>

      <el-form-item label="昵称" prop="nickname">
        <el-input
          v-model="form.nickname"
          :prefix-icon="UserFilled"
          placeholder="请输入昵称"
          autocomplete="nickname"
          maxlength="20"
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
          placeholder="6-32 位，建议同时包含字母和数字"
          autocomplete="new-password"
          maxlength="32"
          @input="handlePasswordInput"
        />
      </el-form-item>

      <el-form-item label="确认密码" prop="confirmPassword">
        <el-input
          v-model="form.confirmPassword"
          type="password"
          show-password
          :prefix-icon="Lock"
          placeholder="请再次输入密码"
          autocomplete="new-password"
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
        {{ submitting ? '正在注册…' : '注册账号' }}
      </el-button>
    </el-form>

    <p class="auth-switch">
      已有账号？
      <router-link :to="{ name: 'login' }">返回登录</router-link>
    </p>
  </AuthLayout>
</template>
