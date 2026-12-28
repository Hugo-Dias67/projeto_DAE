<script setup>
import { useAuthStore } from '~/stores/auth-store.js'
import { getStatusBadgeClass } from '~/utils/status.js'

definePageMeta({
  middleware: 'role',
  roles: ['MANAGER'],
})

const config = useRuntimeConfig()
const api = config.public.apiBase
const authStore = useAuthStore()
const { token } = storeToRefs(authStore)

const users = ref([])
const loading = ref(false)
const errorMessage = ref('')
const usingMock = ref(false)

const expandedUsername = ref(null)
const clientParcels = reactive({}) // { [username]: ParcelDTO[] }
const loadingParcels = reactive({}) // { [username]: boolean }
const parcelsError = reactive({}) // { [username]: string }

function isClientRole(role) {
  return role?.toLowerCase() === 'client'
}

function formatDate(raw) {
  if (!raw) return '—'
  const d = new Date(raw)
  if (isNaN(d.getTime())) return raw
  return d.toLocaleDateString('pt-PT', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
  })
}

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

async function toggleClientParcels(username) {
  if (expandedUsername.value === username) {
    expandedUsername.value = null
    return
  }

  expandedUsername.value = username
  loadingParcels[username] = true
  parcelsError[username] = ''

  try {
    const data = await $fetch(
      `${api}/parcels/client/${encodeURIComponent(username)}`,
      {
        method: 'GET',
        headers: {
          Accept: 'application/json',
          Authorization: `Bearer ${token.value}`,
        },
      },
    )
    clientParcels[username] = !data ? [] : Array.isArray(data) ? data : [data]
  } catch (e) {
    clientParcels[username] = []
    if (e?.statusCode !== 404) {
      parcelsError[username] =
        e?.data || 'Erro ao carregar as encomendas deste cliente.'
    }
  } finally {
    loadingParcels[username] = false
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
              <th class="px-4 py-3 text-right">Encomendas</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-slate-200 bg-white">
            <tr v-if="users.length === 0">
              <td colspan="5" class="px-4 py-8 text-center text-slate-400">
                Sem utilizadores para mostrar.
              </td>
            </tr>

            <template v-for="u in users" :key="u.username">
              <tr class="hover:bg-slate-50">
                <td class="px-4 py-3 font-medium text-slate-900">{{ u.username }}</td>
                <td class="px-4 py-3 text-slate-700">{{ u.name }}</td>
                <td class="px-4 py-3 text-slate-600">{{ u.email }}</td>
                <td class="px-4 py-3">
                  <span class="rounded-full bg-slate-100 px-2.5 py-0.5 text-xs font-semibold text-slate-700">
                    {{ u.role }}
                  </span>
                </td>
                <td class="px-4 py-3 text-right">
                  <button
                    v-if="isClientRole(u.role)"
                    @click="toggleClientParcels(u.username)"
                    class="rounded-lg border border-blue-200 bg-blue-50 px-3 py-1 text-xs font-semibold text-blue-700 transition hover:bg-blue-100"
                  >
                    {{ expandedUsername === u.username ? 'Ocultar' : 'Ver encomendas' }}
                  </button>
                  <span v-else class="text-xs text-slate-400">—</span>
                </td>
              </tr>

              <!-- Linha expansível com as encomendas do cliente -->
              <tr v-if="expandedUsername === u.username" class="bg-slate-50/80">
                <td colspan="5" class="px-4 py-3">
                  <div class="rounded-xl border border-slate-200 bg-white p-4">
                    <div class="mb-2 flex items-center justify-between">
                      <span class="text-xs font-semibold uppercase tracking-wider text-slate-500">
                        Encomendas de {{ u.name || u.username }}
                      </span>
                    </div>

                    <p v-if="loadingParcels[u.username]" class="text-sm text-slate-500">
                      A carregar encomendas...
                    </p>

                    <p v-else-if="parcelsError[u.username]" class="text-sm text-red-600">
                      {{ parcelsError[u.username] }}
                    </p>

                    <p
                      v-else-if="!clientParcels[u.username]?.length"
                      class="text-sm text-slate-400"
                    >
                      Este cliente ainda não tem encomendas registadas.
                    </p>

                    <div v-else class="grid grid-cols-1 gap-2 sm:grid-cols-2">
                      <div
                        v-for="parcel in clientParcels[u.username]"
                        :key="parcel.id"
                        class="flex items-center justify-between gap-3 rounded-lg border border-slate-200 bg-slate-50 px-3.5 py-2.5 text-sm"
                      >
                        <div>
                          <div class="font-bold text-slate-900">
                            Encomenda #{{ parcel.id }}
                          </div>
                          <div class="text-xs text-slate-500">
                            {{ formatDate(parcel.expeditionDate) }} ·
                            {{ parcel.numberOfVolumes ?? parcel.volumes?.length ?? 0 }} volume(s)
                          </div>
                        </div>

                        <div class="flex items-center gap-2">
                          <span
                            :class="[
                              'rounded-full px-2.5 py-0.5 text-xs font-semibold',
                              getStatusBadgeClass(parcel.status),
                            ]"
                          >
                            {{ parcel.status }}
                          </span>
                          <nuxt-link
                            :to="`/parcels/${parcel.id}`"
                            class="text-xs font-semibold text-blue-600 hover:underline"
                          >
                            Abrir →
                          </nuxt-link>
                        </div>
                      </div>
                    </div>
                  </div>
                </td>
              </tr>
            </template>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>