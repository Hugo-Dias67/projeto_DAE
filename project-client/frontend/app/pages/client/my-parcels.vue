<script setup>
import { useAuthStore } from "~/stores/auth-store.js";
import { getStatusBadgeClass } from "~/utils/status.js";

definePageMeta({
  middleware: "role",
  roles: ["Client", "CLIENT"],
});

const config = useRuntimeConfig();
const api = config.public.apiBase;
const { token, user } = storeToRefs(useAuthStore());

const parcels = ref([]);
const loading = ref(false);
const errorMessage = ref("");

function formatDate(raw) {
  if (!raw) return "—";
  const d = new Date(raw);
  if (isNaN(d.getTime())) return raw;
  return d.toLocaleDateString("pt-PT", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
  });
}

async function fetchMyParcels() {
  const username = user.value?.username;
  if (!username) {
    errorMessage.value =
      "Não foi possível identificar o utilizador autenticado.";
    return;
  }

  loading.value = true;
  errorMessage.value = "";
  try {
    const data = await $fetch(`${api}/parcels/`, {
      headers: {
        Accept: "application/json",
        Authorization: `Bearer ${token.value}`,
      },
    });
    // Suporta tanto uma lista (List<ParcelDTO>) como um objeto único (ParcelDTO)
    if (!data) {
      parcels.value = [];
    } else {
      parcels.value = Array.isArray(data) ? data : [data];
    }
  } catch (e) {
    if (e?.statusCode === 404) {
      parcels.value = [];
    } else {
      errorMessage.value = e?.data || "Erro ao carregar as tuas encomendas.";
    }
  } finally {
    loading.value = false;
  }
}

onMounted(fetchMyParcels);
</script>

<template>
  <div class="space-y-6">
    <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
      <h1 class="text-2xl font-bold tracking-tight text-slate-900">
        As Minhas Encomendas
      </h1>
      <p class="mt-1 text-sm text-slate-500">
        Olá, {{ user?.name || user?.username }}. Aqui podes acompanhar o estado
        das tuas encomendas e volumes.
      </p>
    </div>

    <div
      v-if="errorMessage"
      class="rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700"
    >
      {{ errorMessage }}
    </div>

    <div
      v-if="loading"
      class="rounded-2xl border border-slate-200 bg-white p-8 text-center text-sm text-slate-500 shadow-sm"
    >
      A carregar as tuas encomendas...
    </div>

    <div
      v-else-if="parcels.length === 0"
      class="rounded-2xl border border-dashed border-slate-300 bg-white p-8 text-center text-sm text-slate-500"
    >
      Ainda não tens encomendas registadas.
    </div>

    <div v-else class="grid grid-cols-1 gap-4 md:grid-cols-2">
      <div
        v-for="parcel in parcels"
        :key="parcel.id"
        class="flex flex-col justify-between rounded-2xl border border-slate-200 bg-white p-5 shadow-sm transition hover:border-blue-300"
      >
        <div class="flex items-start justify-between gap-3">
          <div>
            <h2 class="text-lg font-bold text-slate-900">
              Encomenda #{{ parcel.id }}
            </h2>
            <p class="mt-1 text-sm text-slate-500">
              Data de expedição: {{ formatDate(parcel.expeditionDate) }}
            </p>
          </div>
          <span
            :class="[
              'rounded-full px-3 py-1 text-xs font-bold uppercase',
              getStatusBadgeClass(parcel.status),
            ]"
          >
            {{ parcel.status }}
          </span>
        </div>

        <div
          class="mt-4 flex items-center justify-between border-t border-slate-100 pt-3"
        >
          <span class="text-xs font-medium text-slate-500">
            {{
              parcel.numberOfVolumes ?? parcel.volumes?.length ?? 0
            }}
            volume(s)
          </span>
          <nuxt-link
            :to="`/parcels/${parcel.id}`"
            class="text-sm font-semibold text-blue-600 hover:underline"
          >
            Ver detalhes →
          </nuxt-link>
        </div>
      </div>
    </div>
  </div>
</template>
