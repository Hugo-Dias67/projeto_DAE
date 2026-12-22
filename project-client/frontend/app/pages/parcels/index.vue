<script setup>
import { useAuthStore } from '~/stores/auth-store.js'

definePageMeta({
  middleware: 'role',
  roles: ['Manager', 'MANAGER'],
})

const config = useRuntimeConfig()
const api = config.public.apiBase
const { token } = storeToRefs(useAuthStore())

const parcels = ref([])
const loading = ref(false)
const errorMessage = ref('')

async function fetchParcels() {
  loading.value = true
  errorMessage.value = ''
  try {
    parcels.value = await $fetch(`${api}/parcels`, {
      headers: {
        Accept: 'application/json',
        Authorization: `Bearer ${token.value}`,
      },
    })
  } catch (e) {
    errorMessage.value = e?.data || 'Erro ao carregar encomendas.'
  } finally {
    loading.value = false
  }
}

onMounted(fetchParcels)
</script>

<template>
  <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
    <div class="flex flex-wrap items-center justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold tracking-tight text-slate-900">Encomendas</h1>
        <p class="mt-1 text-sm text-slate-500">Gestão e acompanhamento de encomendas (parcels).</p>
      </div>
      <div class="flex gap-2">
        <button
          @click="fetchParcels"
          :disabled="loading"
          class="rounded-lg border border-slate-200 bg-white px-4 py-2 text-sm font-semibold text-slate-700 transition hover:bg-slate-50 disabled:opacity-50"
        >
          Atualizar
        </button>
        <nuxt-link
          to="/parcels/create"
          class="rounded-lg bg-blue-600 px-4 py-2 text-sm font-semibold text-white shadow-sm transition hover:bg-blue-700"
        >
          + Nova Encomenda
        </nuxt-link>
      </div>
    </div>

    <div v-if="errorMessage" class="mt-4 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">
      {{ errorMessage }}
    </div>

    <div class="mt-6 overflow-x-auto rounded-xl border border-slate-200">
      <table class="w-full text-left text-sm">
        <thead class="border-b border-slate-200 bg-slate-50 text-xs font-semibold uppercase tracking-wider text-slate-500">
          <tr>
            <th class="px-4 py-3">ID</th>
            <th class="px-4 py-3">Cliente</th>
            <th class="px-4 py-3">Data Expedição</th>
            <th class="px-4 py-3">Estado</th>
            <th class="px-4 py-3 text-right">Ações</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-slate-200 bg-white">
          <tr v-if="!loading && parcels.length === 0">
            <td colspan="5" class="px-4 py-8 text-center text-slate-400">Sem encomendas registadas.</td>
          </tr>
          <tr v-for="parcel in parcels" :key="parcel.id" class="hover:bg-slate-50">
            <td class="px-4 py-3 font-semibold text-slate-900">#{{ parcel.id }}</td>
            <td class="px-4 py-3 text-slate-700">{{ parcel.clientName }}</td>
            <td class="px-4 py-3 text-slate-600">{{ parcel.expeditionDate || '—' }}</td>
            <td class="px-4 py-3">
              <span class="rounded-full bg-blue-50 px-2.5 py-0.5 text-xs font-semibold text-blue-700">
                {{ parcel.status }}
              </span>
            </td>
            <td class="px-4 py-3 text-right">
              <nuxt-link
                :to="`/parcels/${parcel.id}`"
                class="text-sm font-semibold text-blue-600 hover:text-blue-800"
              >
                Ver Detalhes →
              </nuxt-link>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>