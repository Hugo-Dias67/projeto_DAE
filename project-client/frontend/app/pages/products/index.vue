<script setup>
import { useAuthStore } from '~/stores/auth-store.js'

definePageMeta({
  middleware: 'role',
  roles: ['Manager', 'MANAGER'],
})

const config = useRuntimeConfig()
const api = config.public.apiBase
const { token } = storeToRefs(useAuthStore())

const products = ref([])
const errorMessage = ref('')

onMounted(async () => {
  try {
    const data = await $fetch(`${api}/products`, {
      headers: {
        Accept: 'application/json',
        Authorization: `Bearer ${token.value}`,
      },
    })
    products.value = data.sort((a, b) => a.id - b.id)
  } catch (e) {
    errorMessage.value = e?.data || 'Erro ao carregar produtos.'
  }
})
</script>

<template>
  <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
    <h1 class="text-2xl font-bold tracking-tight text-slate-900">Produtos</h1>
    <p class="mt-1 text-sm text-slate-500">Catálogo de produtos disponíveis para associar a volumes.</p>

    <div v-if="errorMessage" class="mt-4 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">
      {{ errorMessage }}
    </div>

    <div class="mt-6 overflow-x-auto rounded-xl border border-slate-200">
      <table class="w-full text-left text-sm">
        <thead class="border-b border-slate-200 bg-slate-50 text-xs font-semibold uppercase tracking-wider text-slate-500">
          <tr>
            <th class="px-4 py-3">ID</th>
            <th class="px-4 py-3">Nome / Descrição</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-slate-200 bg-white">
          <tr v-if="products.length === 0">
            <td colspan="2" class="px-4 py-8 text-center text-slate-400">Sem produtos registados.</td>
          </tr>
          <tr v-for="p in products" :key="p.id" class="hover:bg-slate-50">
            <td class="px-4 py-3 font-semibold text-slate-900">#{{ p.id }}</td>
            <td class="px-4 py-3 text-slate-700">{{ p.name || JSON.stringify(p) }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>