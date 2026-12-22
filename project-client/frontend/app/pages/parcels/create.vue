<script setup>
import { useAuthStore } from "~/stores/auth-store.js";
import { ORDER_STATUSES } from "~/utils/status.js";

definePageMeta({
  middleware: "role",
  roles: ["Manager", "MANAGER"],
});

const config = useRuntimeConfig();
const api = config.public.apiBase;
const router = useRouter();
const { token } = storeToRefs(useAuthStore());

const clients = ref([]);
const loadingClients = ref(false);

const form = reactive({
  status: "Em processamento",
  expeditionDate: "",
  clientName: "",
});

const loading = ref(false);
const errorMessage = ref("");

onMounted(async () => {
  loadingClients.value = true;
  try {
    const data = await $fetch(`${api}/users`, {
      headers: {
        Accept: "application/json",
        Authorization: `Bearer ${token.value}`,
      },
    });
    clients.value = data.filter(
      (u) => u.role?.toLowerCase() === "client",
    );
  } catch (e) {
    errorMessage.value = e?.data || "Erro ao carregar a lista de clientes.";
  } finally {
    loadingClients.value = false;
  }
});

async function createParcel() {
  loading.value = true;
  errorMessage.value = "";
  try {
    const created = await $fetch(`${api}/parcels`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token.value}`,
      },
      body: {
        status: form.status,
        expeditionDate: form.expeditionDate,
        clientName: form.clientName,
      },
    });
    if (created?.id) {
      await router.push(`/parcels/${created.id}`);
    } else {
      await router.push("/parcels");
    }
  } catch (e) {
    errorMessage.value = e?.data || "Erro ao criar a encomenda.";
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <div
    class="mx-auto max-w-lg rounded-2xl border border-slate-200 bg-white p-6 shadow-sm"
  >
    <h1 class="text-2xl font-bold tracking-tight text-slate-900">
      Nova Encomenda
    </h1>
    <p class="mt-1 text-sm text-slate-500">
      Regista uma nova parcela no sistema.
    </p>

    <div
      v-if="errorMessage"
      class="mt-4 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700"
    >
      {{ errorMessage }}
    </div>

    <form @submit.prevent="createParcel" class="mt-6 space-y-4">
      <div>
        <label class="mb-1.5 block text-sm font-semibold text-slate-700">
          Cliente
        </label>
        <select
          v-model="form.clientName"
          required
          :disabled="loadingClients"
          class="w-full rounded-lg border border-slate-300 bg-white px-3.5 py-2 text-sm outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-500/20 disabled:opacity-50"
        >
          <option value="" disabled>
            {{ loadingClients ? "A carregar clientes..." : "Seleciona um cliente" }}
          </option>
          <option
            v-for="client in clients"
            :key="client.username"
            :value="client.username"
          >
            {{ client.name }} ({{ client.username }})
          </option>
        </select>
      </div>

      <div>
        <label class="mb-1.5 block text-sm font-semibold text-slate-700">
          Data de Expedição
        </label>
        <input
          v-model="form.expeditionDate"
          type="date"
          required
          class="w-full rounded-lg border border-slate-300 px-3.5 py-2 text-sm outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-500/20"
        />
      </div>

      <div>
        <label class="mb-1.5 block text-sm font-semibold text-slate-700">
          Estado Inicial
        </label>
        <select
          v-model="form.status"
          required
          class="w-full rounded-lg border border-slate-300 bg-white px-3.5 py-2 text-sm outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-500/20"
        >
          <option v-for="s in ORDER_STATUSES" :key="s" :value="s">
            {{ s }}
          </option>
        </select>
      </div>

      <div class="flex gap-3 pt-2">
        <button
          type="submit"
          :disabled="loading || loadingClients"
          class="flex-1 rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-blue-700 disabled:opacity-50"
        >
          {{ loading ? "A criar..." : "Criar Encomenda" }}
        </button>
        <nuxt-link
          to="/parcels"
          class="rounded-lg border border-slate-200 px-4 py-2.5 text-sm font-semibold text-slate-700 hover:bg-slate-50"
        >
          Cancelar
        </nuxt-link>
      </div>
    </form>
  </div>
</template>