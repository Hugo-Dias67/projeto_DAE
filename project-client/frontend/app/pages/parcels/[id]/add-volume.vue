<script setup>
import { useAuthStore } from '~/stores/auth-store.js'
import { ORDER_STATUSES } from '~/utils/status.js'

definePageMeta({
  middleware: 'role',
  roles: ['Manager', 'MANAGER'],
})

const route = useRoute()
const router = useRouter()
const config = useRuntimeConfig()
const api = config.public.apiBase
const { token } = storeToRefs(useAuthStore())

const products = ref([])
const selectedProducts = ref([])
const sensors = ref([])
const selectedSensors = ref([])

const form = reactive({
  number: null,
  packagingType: 'BOX',
  status: 'Em processamento',
})

const loading = ref(false)
const errorMessage = ref('')

const numberError = computed(() => {
  if (form.number === null || form.number === '') return null
  if (!Number.isInteger(Number(form.number)) || Number(form.number) <= 0) {
    return 'O número do volume deve ser um inteiro positivo.'
  }
  return null
})

onMounted(async () => {
  try {
    const [productsData, sensorsData] = await Promise.all([
      $fetch(`${api}/products`, {
        headers: {
          Accept: 'application/json',
          Authorization: `Bearer ${token.value}`,
        },
      }),
      $fetch(`${api}/sensors`, {
        headers: {
          Accept: 'application/json',
          Authorization: `Bearer ${token.value}`,
        },
      }),
    ])
    products.value = productsData.sort((a, b) => a.id - b.id)
    // Mostra apenas sensores que ainda não têm volume associado
    sensors.value = sensorsData.filter((s) => !s.volumeId)
  } catch (e) {
    errorMessage.value = e?.data || 'Erro ao carregar produtos ou sensores.'
  }
})

async function createVolume() {
  loading.value = true
  errorMessage.value = ''
  try {
    await $fetch(`${api}/parcels/${route.params.id}/volumes`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token.value}`,
      },
      body: {
        number: Number(form.number),
        parcelId: Number(route.params.id),
        packagingType: form.packagingType,
        status: form.status,
        products: selectedProducts.value,
        sensors: selectedSensors.value,
      },
    })
    await router.push(`/parcels/${route.params.id}`)
  } catch (e) {
    if (e?.statusCode === 409) {
      errorMessage.value = `Já existe um Volume #${form.number} nesta encomenda.`
    } else {
      errorMessage.value = e?.data || 'Erro ao criar volume.'
    }
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="mx-auto max-w-2xl rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
    <h1 class="text-2xl font-bold tracking-tight text-slate-900">
      Novo Volume — Encomenda #{{ route.params.id }}
    </h1>
    <p class="mt-1 text-sm text-slate-500">
      Define o número, a embalagem e associa os produtos e sensores a este volume.
    </p>

    <div v-if="errorMessage" class="mt-4 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">
      {{ errorMessage }}
    </div>

    <form @submit.prevent="createVolume" class="mt-6 space-y-5">
      <div class="grid grid-cols-1 gap-4 sm:grid-cols-3">
        <div>
          <label class="mb-1.5 block text-sm font-semibold text-slate-700">Nº do Volume</label>
          <input
            v-model="form.number"
            type="number"
            min="1"
            required
            placeholder="ex.: 1"
            class="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none focus:border-blue-500"
          />
          <span v-if="numberError" class="mt-1 block text-xs font-medium text-red-600">{{ numberError }}</span>
        </div>

        <div>
          <label class="mb-1.5 block text-sm font-semibold text-slate-700">Embalagem</label>
          <input
            v-model="form.packagingType"
            type="text"
            required
            class="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none focus:border-blue-500"
          />
        </div>

        <div>
          <label class="mb-1.5 block text-sm font-semibold text-slate-700">Estado</label>
          <select
            v-model="form.status"
            required
            class="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm outline-none focus:border-blue-500"
          >
            <option v-for="s in ORDER_STATUSES" :key="s" :value="s">{{ s }}</option>
          </select>
        </div>
      </div>

      <div>
        <label class="mb-2 block text-sm font-semibold text-slate-700">Produtos a associar</label>
        <div v-if="products.length === 0" class="rounded-lg border border-dashed border-slate-300 p-4 text-sm text-slate-400">
          Nenhum produto disponível.
        </div>
        <div v-else class="grid grid-cols-1 gap-2 sm:grid-cols-2">
          <label
            v-for="p in products"
            :key="p.id"
            class="flex cursor-pointer items-center gap-3 rounded-lg border border-slate-200 p-3 text-sm hover:bg-slate-50"
          >
            <input
              type="checkbox"
              :value="p"
              v-model="selectedProducts"
              class="h-4 w-4 rounded border-slate-300 text-blue-600"
            />
            <div>
              <div class="font-medium text-slate-900">{{ p.name || `Produto #${p.id}` }}</div>
              <div class="text-xs text-slate-500">ID: {{ p.id }}</div>
            </div>
          </label>
        </div>
      </div>

      <div>
        <label class="mb-2 block text-sm font-semibold text-slate-700">Sensores a associar</label>
        <div v-if="sensors.length === 0" class="rounded-lg border border-dashed border-slate-300 p-4 text-sm text-slate-400">
          Nenhum sensor disponível.
        </div>
        <div v-else class="grid grid-cols-1 gap-2 sm:grid-cols-2">
          <label
            v-for="s in sensors"
            :key="s.id"
            class="flex cursor-pointer items-center gap-3 rounded-lg border border-slate-200 p-3 text-sm hover:bg-slate-50"
          >
            <input
              type="checkbox"
              :value="s"
              v-model="selectedSensors"
              class="h-4 w-4 rounded border-slate-300 text-blue-600"
            />
            <div>
              <div class="font-medium text-slate-900">{{ s.id }}</div>
              <div class="text-xs text-slate-500">
                {{ s.type || 'Sensor' }} · {{ s.status ? 'Ativo' : 'Inativo' }}
              </div>
            </div>
          </label>
        </div>
      </div>

      <div class="flex gap-3 pt-2">
        <button
          type="submit"
          :disabled="loading || !!numberError"
          class="flex-1 rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-blue-700 disabled:opacity-50"
        >
          {{ loading ? 'A criar...' : 'Criar Volume' }}
        </button>
        <nuxt-link
          :to="`/parcels/${route.params.id}`"
          class="rounded-lg border border-slate-200 px-4 py-2.5 text-sm font-semibold text-slate-700 hover:bg-slate-50"
        >
          Cancelar
        </nuxt-link>
      </div>
    </form>
  </div>
</template>