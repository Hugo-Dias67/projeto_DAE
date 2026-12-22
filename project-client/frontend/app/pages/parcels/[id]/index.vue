<script setup>
import { useAuthStore } from "~/stores/auth-store.js";
import { ORDER_STATUSES, getStatusBadgeClass } from "~/utils/status.js";

definePageMeta({
  middleware: "auth",
});

const route = useRoute();
const config = useRuntimeConfig();
const api = config.public.apiBase;
const { token, user } = storeToRefs(useAuthStore());

const isManager = computed(
  () => user.value?.role === "Manager" || user.value?.role === "MANAGER",
);

const parcel = ref(null);
const newStatus = ref("");
const loading = ref(false);
const errorMessage = ref("");
const statusSuccess = ref("");

async function fetchParcel() {
  loading.value = true;
  errorMessage.value = "";
  try {
    const data = await $fetch(`${api}/parcels/${route.params.id}`, {
      headers: {
        Accept: "application/json",
        Authorization: `Bearer ${token.value}`,
      },
    });
    parcel.value = data;
    const match = ORDER_STATUSES.find(
      (s) => s.toLowerCase() === data.status?.toLowerCase(),
    );
    newStatus.value = match || data.status;
  } catch (e) {
    errorMessage.value = e?.data || "Erro ao carregar encomenda.";
  } finally {
    loading.value = false;
  }
}

async function updateStatus() {
  statusSuccess.value = "";
  errorMessage.value = "";
  try {
    await $fetch(`${api}/parcels/${route.params.id}/status`, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token.value}`,
      },
      body: { status: newStatus.value },
    });
    parcel.value.status = newStatus.value;
    statusSuccess.value = "Estado atualizado com sucesso.";
  } catch (e) {
    errorMessage.value = e?.data || "Erro ao atualizar estado.";
  }
}

onMounted(fetchParcel);
</script>

<template>
  <div class="space-y-6">
    <div
      v-if="errorMessage"
      class="rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700"
    >
      {{ errorMessage }}
    </div>
    <div
      v-if="statusSuccess"
      class="rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-700"
    >
      {{ statusSuccess }}
    </div>

    <div
      v-if="parcel"
      class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm"
    >
      <div class="flex flex-wrap items-start justify-between gap-4">
        <div>
          <h1 class="text-2xl font-bold tracking-tight text-slate-900">
            Encomenda #{{ parcel.id }}
          </h1>
          <p class="mt-1 text-sm text-slate-500">
            <span v-if="isManager"
              >Cliente: <strong>{{ parcel.clientName }}</strong> ·
            </span>
            Expedição: {{ parcel.expeditionDate || "—" }}
          </p>
        </div>
        <span
          class="rounded-full bg-blue-50 px-3 py-1 text-xs font-bold uppercase text-blue-700"
        >
          {{ parcel.status }}
        </span>
      </div>

      <form
        v-if="isManager"
        @submit.prevent="updateStatus"
        class="mt-5 flex flex-wrap items-center gap-2 rounded-xl border border-slate-200 bg-slate-50 p-3"
      >
        <label
          class="text-xs font-semibold uppercase tracking-wider text-slate-500"
          >Alterar estado:</label
        >
        <select
          v-model="newStatus"
          required
          class="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-sm outline-none focus:border-blue-500"
        >
          <option v-for="s in ORDER_STATUSES" :key="s" :value="s">
            {{ s }}
          </option>
        </select>
        <button
          type="submit"
          class="rounded-lg bg-blue-600 px-3.5 py-1.5 text-sm font-semibold text-white hover:bg-blue-700"
        >
          Guardar
        </button>
      </form>
    </div>

    <div
      v-if="parcel"
      class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm"
    >
      <div class="flex flex-wrap items-center justify-between gap-4">
        <h2 class="text-lg font-bold text-slate-900">
          Volumes ({{ parcel.volumes?.length || 0 }})
        </h2>
        <nuxt-link
          v-if="isManager"
          :to="`/parcels/${parcel.id}/add-volume`"
          class="rounded-lg bg-blue-600 px-4 py-2 text-sm font-semibold text-white hover:bg-blue-700"
        >
          + Adicionar Volume
        </nuxt-link>
      </div>

      <div
        v-if="!parcel.volumes || parcel.volumes.length === 0"
        class="mt-4 rounded-xl border border-dashed border-slate-300 p-6 text-center text-sm text-slate-400"
      >
        Esta encomenda ainda não tem volumes associados.
      </div>

      <div v-else class="mt-4 grid grid-cols-1 gap-4 sm:grid-cols-2">
        <div
          v-for="vol in parcel.volumes"
          :key="vol.id"
          class="rounded-xl border border-slate-200 bg-slate-50 p-4 transition hover:border-blue-300"
        >
          <div class="flex items-center justify-between">
            <span class="font-bold text-slate-900">Volume #{{ vol.id }}</span>
            <span
              class="rounded-full bg-white px-2.5 py-0.5 text-xs font-semibold text-slate-700 ring-1 ring-slate-200"
            >
              {{ vol.status }}
            </span>
          </div>
          <p class="mt-1 text-xs text-slate-500">
            Embalagem: {{ vol.packagingType || "—" }}
          </p>
          <p class="mt-1 text-xs text-slate-500">
            Produtos associados: {{ vol.products?.length || 0 }}
          </p>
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
