<script setup>
import { useAuthStore } from '~/stores/auth-store.js'

definePageMeta({
  middleware: 'role',
  roles: ['MANAGER']
})

const config = useRuntimeConfig()
const api = config.public.apiBase
const authStore = useAuthStore()
const { token } = storeToRefs(authStore)

const users = ref([])
const loading = ref(false)
const errorMessage = ref('')
const usingMock = ref(false)

async function fetchUsers() {
  loading.value = true
  errorMessage.value = ''
  usingMock.value = false

  try {
    const data = await $fetch(`${api}/users`, {
      method: 'GET',
      headers: {
        Accept: 'application/json',
        Authorization: `Bearer ${token.value}`,
      },
    })
    users.value = Array.isArray(data) ? data : []
  } catch (e) {
    users.value = []
    errorMessage.value =
      e?.statusCode === 404
        ? 'Endpoint GET /api/users ainda não existe no backend.'
        : e?.data || 'Erro ao carregar a lista de utilizadores.'
  } finally {
    loading.value = false
  }
}

function loadMockUsers() {
  usingMock.value = true
  errorMessage.value = ''
  users.value = [
    { username: 'admin', name: 'Administrador', email: 'admin@dae.pt', role: 'MANAGER' },
    { username: 'prof1', name: 'João Silva', email: 'joao@dae.pt', role: 'TEACHER' },
    { username: 'ana', name: 'Ana Costa', email: 'ana@dae.pt', role: 'STUDENT' },
  ]
}

onMounted(() => {
  fetchUsers()
})
</script>

<template>
  <div class="space-y-6">
    <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
      <div class="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 class="text-2xl font-bold tracking-tight text-slate-900">Painel de Administração</h1>
          <p class="mt-1 text-sm text-slate-500">
            Área restrita a managers — lista de utilizadores.
          </p>
        </div>

        <div class="flex flex-wrap gap-2">
          <button
            @click="fetchUsers"
            :disabled="loading"
            class="rounded-lg bg-blue-600 px-4 py-2 text-sm font-semibold text-white shadow-sm transition hover:bg-blue-700 disabled:opacity-50"
          >
            {{ loading ? 'A carregar...' : 'Atualizar' }}
          </button>
          <button
            @click="loadMockUsers"
            class="rounded-lg border border-slate-200 bg-white px-4 py-2 text-sm font-semibold text-slate-700 transition hover:bg-slate-50"
          >
            Carregar Mock
          </button>
        </div>
      </div>

      <div
        v-if="errorMessage"
        class="mt-5 rounded-xl border border-amber-200 bg-amber-50 px-4 py-3 text-sm font-medium text-amber-800"
      >
        {{ errorMessage }}
      </div>

      <div
        v-if="usingMock"
        class="mt-5 rounded-xl border border-blue-200 bg-blue-50 px-4 py-3 text-sm font-medium text-blue-700"
      >
        A mostrar dados de exemplo (mock) apenas para teste visual.
      </div>

      <div class="mt-6 overflow-x-auto rounded-xl border border-slate-200">
        <table class="w-full text-left text-sm">
          <thead class="border-b border-slate-200 bg-slate-50 text-xs font-semibold uppercase tracking-wider text-slate-500">
            <tr>
              <th class="px-4 py-3">Username</th>
              <th class="px-4 py-3">Nome</th>
              <th class="px-4 py-3">Email</th>
              <th class="px-4 py-3">Role</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-slate-200 bg-white">
            <tr v-if="users.length === 0">
              <td colspan="4" class="px-4 py-8 text-center text-slate-400">
                Sem utilizadores para mostrar.
              </td>
            </tr>
            <tr v-for="u in users" :key="u.username" class="hover:bg-slate-50">
              <td class="px-4 py-3 font-medium text-slate-900">{{ u.username }}</td>
              <td class="px-4 py-3 text-slate-700">{{ u.name }}</td>
              <td class="px-4 py-3 text-slate-600">{{ u.email }}</td>
              <td class="px-4 py-3">
                <span class="rounded-full bg-slate-100 px-2.5 py-0.5 text-xs font-semibold text-slate-700">
                  {{ u.role }}
                </span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>