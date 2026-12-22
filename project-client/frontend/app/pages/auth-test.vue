<script setup>
definePageMeta({
  middleware: 'auth'
})
const config = useRuntimeConfig()
const api = config.public.apiBase

const loginFormData = reactive({
  username: '',
  password: '',
})

const apiFormData = reactive({
  path: 'auth/user',
})

const token = ref(null)
const messages = ref([])
const copied = ref(false)
const loadingLogin = ref(false)
const loadingReq = ref(false)

async function login() {
  loadingLogin.value = true
  token.value = null
  try {
    await $fetch(`${api}/auth/login`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Accept: 'text/plain',
      },
      body: loginFormData,
      onResponse({ request, response, options }) {
        messages.value.unshift({
          endpoint: `${options.method} ${request}`,
          status: `${response.status} ${response.statusText}`,
          ok: response.ok,
          body: response._data,
        })
        if (response.status === 200) {
          token.value = response._data
        }
      },
    })
  } catch (e) {
    console.error('Login request failed:', e)
  } finally {
    loadingLogin.value = false
  }
}

async function sendRequest() {
  loadingReq.value = true
  try {
    await $fetch(`${api}/${apiFormData.path}`, {
      method: 'GET',
      headers: {
        Accept: 'application/json',
        Authorization: `Bearer ${token.value}`,
      },
      onResponse({ request, response, options }) {
        messages.value.unshift({
          endpoint: `${options.method} ${request}`,
          status: `${response.status} ${response.statusText}`,
          ok: response.ok,
          body: response._data,
        })
      },
    })
  } catch (e) {
    console.error('API request failed:', e)
  } finally {
    loadingReq.value = false
  }
}

async function copyToken() {
  if (!token.value) return
  await navigator.clipboard.writeText(token.value)
  copied.value = true
  setTimeout(() => (copied.value = false), 1500)
}

function reset() {
  token.value = null
  messages.value = []
}
</script>

<template>
  <div class="space-y-6">
    <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
      <h1 class="text-2xl font-bold tracking-tight text-slate-900">API Tester</h1>
      <p class="mt-1 text-sm text-slate-500">Testa a obtenção de token JWT e chamadas GET protegidas.</p>

      <form @submit.prevent="login" class="mt-5">
        <div class="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <div>
            <label for="test-username" class="mb-1.5 block text-sm font-semibold text-slate-700">
              Username
            </label>
            <input
              id="test-username"
              v-model="loginFormData.username"
              required
              class="w-full rounded-lg border border-slate-300 px-3.5 py-2 text-sm text-slate-900 outline-none transition focus:border-blue-500 focus:ring-2 focus:ring-blue-500/20"
            />
          </div>
          <div>
            <label for="test-password" class="mb-1.5 block text-sm font-semibold text-slate-700">
              Password
            </label>
            <input
              id="test-password"
              v-model="loginFormData.password"
              type="password"
              required
              class="w-full rounded-lg border border-slate-300 px-3.5 py-2 text-sm text-slate-900 outline-none transition focus:border-blue-500 focus:ring-2 focus:ring-blue-500/20"
            />
          </div>
        </div>

        <div class="mt-5 flex flex-wrap gap-3">
          <button
            type="submit"
            :disabled="loadingLogin"
            class="rounded-lg bg-blue-600 px-4 py-2 text-sm font-semibold text-white shadow-sm transition hover:bg-blue-700 disabled:opacity-50"
          >
            {{ loadingLogin ? 'A autenticar...' : 'Obter Token' }}
          </button>
          <button
            type="button"
            @click="reset"
            class="rounded-lg border border-slate-200 bg-white px-4 py-2 text-sm font-semibold text-slate-700 transition hover:bg-slate-50"
          >
            Limpar Tudo
          </button>
        </div>
      </form>
    </div>

    <div v-if="token" class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
      <div class="flex flex-wrap items-center justify-between gap-3">
        <h2 class="text-lg font-bold text-slate-900">Token JWT</h2>
        <button
          @click="copyToken"
          class="rounded-lg border border-slate-200 bg-slate-50 px-3 py-1.5 text-xs font-semibold text-slate-700 transition hover:bg-slate-100"
        >
          {{ copied ? 'Copiado!' : 'Copiar Token' }}
        </button>
      </div>
      <pre class="mt-3 overflow-x-auto whitespace-pre-wrap break-all rounded-xl bg-slate-900 p-4 font-mono text-xs text-slate-100">{{ token }}</pre>

      <h2 class="mt-6 text-lg font-bold text-slate-900">Enviar Pedido Autenticado</h2>
      <div class="mt-3 flex flex-wrap items-center gap-2 rounded-xl border border-slate-200 bg-slate-50 p-2.5">
        <span class="rounded bg-blue-100 px-2 py-1 text-xs font-bold text-blue-700">GET</span>
        <span class="text-xs text-slate-500 sm:text-sm">{{ api }}/</span>
        <input
          v-model="apiFormData.path"
          placeholder="auth/user"
          class="min-w-[160px] flex-1 rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-sm text-slate-900 outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-500/20"
        />
        <button
          @click="sendRequest"
          :disabled="loadingReq"
          class="rounded-lg bg-blue-600 px-4 py-1.5 text-sm font-semibold text-white transition hover:bg-blue-700 disabled:opacity-50"
        >
          {{ loadingReq ? 'A enviar...' : 'Enviar' }}
        </button>
      </div>
    </div>

    <div v-if="messages.length > 0" class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
      <h2 class="text-lg font-bold text-slate-900">Histórico de Respostas</h2>
      <div class="mt-4 space-y-4">
        <div v-for="(message, index) in messages" :key="index">
          <div
            :class="[
              'rounded-lg border px-3.5 py-2 text-xs font-medium sm:text-sm',
              message.ok
                ? 'border-emerald-200 bg-emerald-50 text-emerald-700'
                : 'border-red-200 bg-red-50 text-red-700',
            ]"
          >
            <strong>{{ message.status }}</strong> — {{ message.endpoint }}
          </div>
          <pre class="mt-2 overflow-x-auto whitespace-pre-wrap break-all rounded-xl bg-slate-900 p-4 font-mono text-xs text-slate-100">{{ typeof message.body === 'object' ? JSON.stringify(message.body, null, 2) : message.body }}</pre>
        </div>
      </div>
    </div>
  </div>
</template>