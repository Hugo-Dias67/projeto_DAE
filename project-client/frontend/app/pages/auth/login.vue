<script setup>
import { useAuthStore } from '~/stores/auth-store.js'

const config = useRuntimeConfig()
const api = config.public.apiBase
const router = useRouter()

const authStore = useAuthStore()
const { token, user } = storeToRefs(authStore)

const loginFormData = reactive({
  username: null,
  password: null,
})

const loading = ref(false)
const errorMessage = ref('')

const usernameError = computed(() => {
  if (loginFormData.username === null) return null
  if (!loginFormData.username.trim()) return 'O username é obrigatório.'
  return null
})

const passwordError = computed(() => {
  if (loginFormData.password === null) return null
  if (!loginFormData.password) return 'A password é obrigatória.'
  return null
})

const isFormInvalid = computed(() => {
  return (
    !loginFormData.username?.trim() ||
    !loginFormData.password ||
    !!usernameError.value ||
    !!passwordError.value
  )
})

function reset() {
  loginFormData.username = null
  loginFormData.password = null
  errorMessage.value = ''
}

async function login() {
  errorMessage.value = ''
  loading.value = true

  try {
    const jwt = await $fetch(`${api}/auth/login`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Accept: 'text/plain',
      },
      body: {
        username: loginFormData.username,
        password: loginFormData.password,
      },
    })

    token.value = jwt

    const userData = await $fetch(`${api}/auth/user`, {
      method: 'GET',
      headers: {
        Accept: 'application/json',
        Authorization: `Bearer ${jwt}`,
      },
    })

    user.value = userData
    await router.push('/')
  } catch (e) {
    token.value = null
    user.value = null
    errorMessage.value =
      e?.data || 'Credenciais inválidas ou erro ao comunicar com o servidor.'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="mx-auto mt-6 max-w-md rounded-2xl border border-slate-200 bg-white p-6 shadow-sm sm:p-8">
    <h1 class="text-2xl font-bold tracking-tight text-slate-900">Iniciar Sessão</h1>
    <p class="mt-1 text-sm text-slate-500">Introduz as tuas credenciais para aceder à plataforma.</p>

    <div
      v-if="errorMessage"
      class="mt-5 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm font-medium text-red-700"
    >
      {{ errorMessage }}
    </div>

    <form @submit.prevent="login" class="mt-6 space-y-4">
      <div>
        <label for="username" class="mb-1.5 block text-sm font-semibold text-slate-700">
          Username
        </label>
        <input
          id="username"
          v-model="loginFormData.username"
          type="text"
          placeholder="ex.: admin"
          autocomplete="username"
          class="w-full rounded-lg border border-slate-300 px-3.5 py-2 text-sm text-slate-900 outline-none transition focus:border-blue-500 focus:ring-2 focus:ring-blue-500/20"
        />
        <span v-if="usernameError" class="mt-1 block text-xs font-medium text-red-600">
          {{ usernameError }}
        </span>
      </div>

      <div>
        <label for="password" class="mb-1.5 block text-sm font-semibold text-slate-700">
          Password
        </label>
        <input
          id="password"
          v-model="loginFormData.password"
          type="password"
          placeholder="••••••••"
          autocomplete="current-password"
          class="w-full rounded-lg border border-slate-300 px-3.5 py-2 text-sm text-slate-900 outline-none transition focus:border-blue-500 focus:ring-2 focus:ring-blue-500/20"
        />
        <span v-if="passwordError" class="mt-1 block text-xs font-medium text-red-600">
          {{ passwordError }}
        </span>
      </div>

      <div class="flex gap-3 pt-2">
        <button
          type="submit"
          :disabled="loading || isFormInvalid"
          class="flex-1 rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-semibold text-white shadow-sm transition hover:bg-blue-700 disabled:cursor-not-allowed disabled:opacity-50"
        >
          {{ loading ? 'A entrar...' : 'Entrar' }}
        </button>
        <button
          type="button"
          @click="reset"
          :disabled="loading"
          class="rounded-lg border border-slate-200 bg-white px-4 py-2.5 text-sm font-semibold text-slate-700 transition hover:bg-slate-50 disabled:opacity-50"
        >
          Limpar
        </button>
      </div>
    </form>
  </div>
</template>