<script setup>
import { useAuthStore } from '~/stores/auth-store.js'

definePageMeta({
  middleware: 'auth',
})

const route = useRoute()
const config = useRuntimeConfig()
const api = config.public.apiBase
const { token, user } = storeToRefs(useAuthStore())

const isManager = computed(() => user.value?.role === 'Manager' || user.value?.role === 'MANAGER')

const volume = ref(null)
const newStatus = ref('')
const errorMessage = ref('')
const statusSuccess = ref('')

async function fetchVolume() {
  errorMessage.value = ''
  try {
    const data = await $fetch(`${api}/volumes/${route.params.id}`, {
      headers: {
        Accept: 'application/json',
        Authorization: `Bearer ${token.value}`,
      },
    })
    volume.value = data
    newStatus.value = data.status
  } catch (e) {
    errorMessage.value = e?.data || 'Erro ao carregar volume.'
  }
}

async function updateStatus() {
  statusSuccess.value = ''
  errorMessage.value = ''
  try {
    await $fetch(`${api}/volumes/${route.params.id}/status`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token.value}`,
      },
      body: { status: newStatus.value },
    })
    volume.value.status = newStatus.value
    statusSuccess.value = 'Estado do volume atualizado.'
  } catch (e) {
    errorMessage.value = e?.data || 'Erro ao atualizar estado.'
  }
}

onMounted(fetchVolume)
</script>

<template>
  <div class="space-y-6">
    <div v-if="errorMessage" class="rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">
      {{ errorMessage }}
    </div>
    <div v-if="statusSuccess" class="rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-700">
      {{ statusSuccess }}
    </div>

    <div v-if="volume" class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
      <div class="flex flex-wrap items-start justify-between gap-4">
        <div>
          <nuxt-link :to="`/parcels/${volume.parcelId}`" class="text-xs font-semibold text-blue-600 hover:underline">
            ← Voltar à Encomenda #{{ volume.parcelId }}
          </nuxt-link>
          <h1 class="mt-1 text-2xl font-bold tracking-tight text-slate-900">Volume #{{ volume.id }}</h1>
          <p class="mt-1 text-sm text-slate-500">Embalagem: {{ volume.packagingType || '—' }}</p>
        </div>
        <span class="rounded-full bg-blue-50 px-3 py-1 text-xs font-bold uppercase text-blue-700">
          {{ volume.status }}
        </span>
      </div>

      <form v-if="isManager" @submit.prevent="updateStatus" class="mt-5 flex flex-wrap items-center gap-2 rounded-xl border border-slate-200 bg-slate-50 p-3">
        <label class="text-xs font-semibold uppercase tracking-wider text-slate-500">Alterar estado:</label>
        <input v-model="newStatus" required class="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-sm outline-none focus:border-blue-500" />
        <button type="submit" class="rounded-lg bg-blue-600 px-3.5 py-1.5 text-sm font-semibold text-white hover:bg-blue-700">
          Guardar
        </button>
      </form>
    </div>

    <div v-if="volume" class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
      <h2 class="text-lg font-bold text-slate-900">Produtos neste Volume</h2>
      <div v-if="!volume.products || volume.products.length === 0" class="mt-3 text-sm text-slate-400">
        Sem produtos associados.
      </div>
      <ul v-else class="mt-3 divide-y divide-slate-200 rounded-xl border border-slate-200">
        <li v-for="p in volume.products" :key="p.id" class="flex items-center justify-between px-4 py-3 text-sm">
          <span class="font-medium text-slate-900">{{ p.name || `Produto #${p.id}` }}</span>
          <span class="text-xs text-slate-500">ID #{{ p.id }}</span>
        </li>
      </ul>
    </div>

    <div v-if="volume" class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
      <h2 class="text-lg font-bold text-slate-900">Sensores & Leituras</h2>
      <p v-if="!volume.sensors || volume.sensors.length === 0" class="mt-2 text-sm text-slate-400">
        Nenhum sensor associado a este volume ainda.
      </p>
      <div v-else class="mt-3 space-y-2">
        <pre class="overflow-x-auto rounded-xl bg-slate-900 p-4 font-mono text-xs text-slate-100">{{ JSON.stringify(volume.sensors, null, 2) }}</pre>
      </div>
    </div>
  </div>
</template>