<script setup>
import { useAuthStore } from '~/stores/auth-store.js'
import { ORDER_STATUSES, getStatusBadgeClass } from '~/utils/status.js'

definePageMeta({
  middleware: 'auth',
})

const route = useRoute()
const config = useRuntimeConfig()
const api = config.public.apiBase
const { token, user } = storeToRefs(useAuthStore())

const isManager = computed(() => user.value?.role === 'Manager' || user.value?.role === 'MANAGER')

const parcel = ref(null)
const newStatus = ref('')
const loading = ref(false)
const errorMessage = ref('')
const statusSuccess = ref('')

const parcelAlerts = computed(() => {
  if (!parcel.value) return []

  // Caso a API devolva os alertas diretamente em parcel.alerts
  if (Array.isArray(parcel.value.alerts) && parcel.value.alerts.length > 0) {
    return parcel.value.alerts
  }

  // Caso contrário, agrega os alertas de todos os volumes da encomenda
  const list = []
  for (const vol of parcel.value.volumes || []) {
    if (!Array.isArray(vol.alerts)) continue
    for (const alert of vol.alerts) {
      list.push({
        ...alert,
        volumeId: vol.id,
        volumeNumber: vol.number,
      })
    }
  }

  // Ordena do mais recente para o mais antigo (quando houver timestamp)
  return list.sort((a, b) => {
    const tA = a.timestamp ? new Date(String(a.timestamp).replace(/(\.\d{3})\d+/, '$1')).getTime() : 0
    const tB = b.timestamp ? new Date(String(b.timestamp).replace(/(\.\d{3})\d+/, '$1')).getTime() : 0
    return tB - tA
  })
})

function formatAlertMessage(message) {
  if (!message) return ''
  return message
    .replace(/\s*(?:às|as|em)?\s*\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d+)?/gi, '')
    .trim()
}

function formatTimestamp(raw) {
  if (!raw) return '—'
  const normalized = String(raw).replace(/(\.\d{3})\d+/, '$1')
  const d = new Date(normalized)
  if (isNaN(d.getTime())) return raw

  return d.toLocaleString('pt-PT', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  })
}

async function fetchParcel() {
  loading.value = true
  errorMessage.value = ''
  try {
    const data = await $fetch(`${api}/parcels/${route.params.id}`, {
      headers: {
        Accept: 'application/json',
        Authorization: `Bearer ${token.value}`,
      },
    })
    parcel.value = data
    const match = ORDER_STATUSES.find(
      (s) => s.toLowerCase() === data.status?.toLowerCase()
    )
    newStatus.value = match || data.status
  } catch (e) {
    errorMessage.value = e?.data || 'Erro ao carregar encomenda.'
  } finally {
    loading.value = false
  }
}

async function updateStatus() {
  statusSuccess.value = ''
  errorMessage.value = ''
  try {
    await $fetch(`${api}/parcels/${route.params.id}/status`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token.value}`,
      },
      body: { status: newStatus.value },
    })
    parcel.value.status = newStatus.value
    statusSuccess.value = 'Estado atualizado com sucesso.'
  } catch (e) {
    errorMessage.value = e?.data || 'Erro ao atualizar estado.'
  }
}

onMounted(fetchParcel)
</script>

<template>
  <div class="space-y-6">
    <div v-if="errorMessage" class="rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">
      {{ errorMessage }}
    </div>
    <div v-if="statusSuccess" class="rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-700">
      {{ statusSuccess }}
    </div>

    <div v-if="parcel" class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
      <div class="flex flex-wrap items-start justify-between gap-4">
        <div>
          <h1 class="text-2xl font-bold tracking-tight text-slate-900">Encomenda #{{ parcel.id }}</h1>
          <p class="mt-1 text-sm text-slate-500">
            <span v-if="isManager">Cliente: <strong>{{ parcel.clientName }}</strong> · </span>
            Expedição: {{ parcel.expeditionDate || '—' }}
          </p>
        </div>
        <span :class="['rounded-full px-3 py-1 text-xs font-bold uppercase', getStatusBadgeClass(parcel.status)]">
          {{ parcel.status }}
        </span>
      </div>
    </div>

    <!-- Alertas da Encomenda -->
    <div v-if="parcel" class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
      <h2 class="text-lg font-bold text-slate-900">
        Alertas ({{ parcelAlerts.length }})
      </h2>
      <p
        v-if="parcelAlerts.length === 0"
        class="mt-2 text-sm text-slate-400"
      >
        Sem alertas registados para esta encomenda.
      </p>

      <ul v-else class="mt-4 space-y-2">
        <li
          v-for="(alert, index) in parcelAlerts"
          :key="index"
          class="flex flex-wrap items-start justify-between gap-3 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-800"
        >
          <div>
            <div class="font-semibold">
              {{
                formatAlertMessage(
                  isManager ? alert.managerMessage : alert.clientMessage
                )
              }}
            </div>
            <div class="mt-0.5 flex flex-wrap items-center gap-2 text-xs text-red-600">
              <nuxt-link
                v-if="alert.volumeId"
                :to="`/volumes/${alert.volumeId}`"
                class="font-semibold underline hover:text-red-800"
              >
                Volume #{{ alert.volumeNumber }}
              </nuxt-link>
              <span v-if="isManager && alert.clientName">
                · Cliente: {{ alert.clientName }}
              </span>
            </div>
          </div>

          <span
            v-if="alert.timestamp"
            class="shrink-0 rounded-lg bg-red-100 px-2.5 py-1 font-mono text-xs font-semibold text-red-900"
          >
            {{ formatTimestamp(alert.timestamp) }}
          </span>
        </li>
      </ul>
    </div>

    <div v-if="parcel" class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
      <div class="flex flex-wrap items-center justify-between gap-4">
        <h2 class="text-lg font-bold text-slate-900">Volumes ({{ parcel.volumes?.length || 0 }})</h2>
        <nuxt-link
          v-if="isManager"
          :to="`/parcels/${parcel.id}/add-volume`"
          class="rounded-lg bg-blue-600 px-4 py-2 text-sm font-semibold text-white hover:bg-blue-700"
        >
          + Adicionar Volume
        </nuxt-link>
      </div>

      <div v-if="!parcel.volumes || parcel.volumes.length === 0" class="mt-4 rounded-xl border border-dashed border-slate-300 p-6 text-center text-sm text-slate-400">
        Esta encomenda ainda não tem volumes associados.
      </div>

      <div v-else class="mt-4 grid grid-cols-1 gap-4 sm:grid-cols-2">
        <div
          v-for="vol in parcel.volumes"
          :key="vol.id"
          class="rounded-xl border border-slate-200 bg-slate-50 p-4 transition hover:border-blue-300"
        >
          <div class="flex items-center justify-between">
            <span class="font-bold text-slate-900">Volume #{{ vol.number }}</span>
            <span :class="['rounded-full px-2.5 py-0.5 text-xs font-semibold', getStatusBadgeClass(vol.status)]">
              {{ vol.status }}
            </span>
          </div>
          <p class="mt-1 text-xs text-slate-500">Embalagem: {{ vol.packagingType || '—' }}</p>

          <nuxt-link
            :to="`/volumes/${vol.id}`"
            class="mt-3 inline-block text-sm font-semibold text-blue-600 hover:text-blue-800"
          >
            Ver Volume →
          </nuxt-link>
        </div>
      </div>
    </div>
  </div>
</template>