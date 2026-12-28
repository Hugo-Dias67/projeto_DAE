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

const volume = ref(null);
const allowedStatuses = computed(() => {
  const current = volume.value?.status?.trim().toLowerCase();
  const idx = ORDER_STATUSES.findIndex((s) => s.toLowerCase() === current);
  return idx === -1 ? ORDER_STATUSES : ORDER_STATUSES.slice(idx);
});

const isFinalStatus = computed(
  () =>
    volume.value?.status?.trim().toLowerCase() ===
    ORDER_STATUSES[ORDER_STATUSES.length - 1].toLowerCase(),
);
const newStatus = ref("");
const errorMessage = ref("");
const statusSuccess = ref("");
const simulatingSensorId = ref(null);
const simulatingMode = ref(null); 
const expandedSensorId = ref(null);

function toggleSensorHistory(sensorId) {
  expandedSensorId.value =
    expandedSensorId.value === sensorId ? null : sensorId;
}

function getPreviousMeasurements(sensor) {
  const list = sensor.measurements;
  if (!Array.isArray(list) || list.length <= 1) return [];
  // Todas exceto a última, ordenadas da mais recente para a mais antiga
  return [...list.slice(0, -1)].reverse();
}

async function fetchVolume() {
  errorMessage.value = "";
  try {
    const data = await $fetch(`${api}/volumes/${route.params.id}`, {
      headers: {
        Accept: "application/json",
        Authorization: `Bearer ${token.value}`,
      },
    });
    volume.value = data;
    const match = ORDER_STATUSES.find(
      (s) => s.toLowerCase() === data.status?.toLowerCase(),
    );
    newStatus.value = match || data.status;
  } catch (e) {
    errorMessage.value = e?.data || "Erro ao carregar volume.";
  }
}

async function updateStatus() {
  statusSuccess.value = "";
  errorMessage.value = "";
  try {
    await $fetch(`${api}/volumes/${route.params.id}/status`, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token.value}`,
      },
      body: { status: newStatus.value },
    });
    volume.value.status = newStatus.value;
    statusSuccess.value = "Estado do volume atualizado.";
  } catch (e) {
    errorMessage.value = e?.data || "Erro ao atualizar estado.";
  }
}

function getLastMeasurement(sensor) {
  const list = sensor.measurements;
  if (!Array.isArray(list) || list.length === 0) return null;
  return list[list.length - 1];
}

function formatMeasurementValue(m) {
  if (!m) return "—";
  const val = m.value ?? m.reading ?? m.measurement;
  if (val === undefined || val === null) return JSON.stringify(m);
  return m.unit ? `${val} ${m.unit}` : `${val}`;
}

function formatAlertMessage(message) {
  if (!message) return "";
  return message
    .replace(
      /\s*(?:às|as|em)?\s*\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d+)?/gi,
      "",
    )
    .trim();
}

function formatTimestamp(raw) {
  if (!raw) return "—";
  const normalized = String(raw).replace(/(\.\d{3})\d+/, "$1");
  const d = new Date(normalized);
  if (isNaN(d.getTime())) return raw;

  return d.toLocaleString("pt-PT", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  });
}

function getSimulatedValue(type) {
  switch (type?.toLowerCase()) {
    case "temperatura":
      return `${(-20 + Math.random() * 25).toFixed(1)} ºC`;
    case "gps": {
      const lat = (39.7 + (Math.random() - 0.5) * 0.1).toFixed(4);
      const lng = (-8.8 + (Math.random() - 0.5) * 0.1).toFixed(4);
      return `${lat}, ${lng}`;
    }
    case "aceleracao":
      return `${Math.floor(5 + Math.random() * 25)} g`;
    default:
      return `${(Math.random() * 100).toFixed(1)}`;
  }
}

function getAlertValue(type) {
  switch (type?.toLowerCase()) {
    case "temperatura":
      return "52.0 ºC";
    case "aceleracao":
      return "51 g";
    default:
      return "1080";
  }
}

async function simulateSensor(sensor, forceAlert = false) {
  simulatingSensorId.value = sensor.id;
  simulatingMode.value = forceAlert ? "alert" : "normal";
  errorMessage.value = "";
  statusSuccess.value = "";

  const value = forceAlert
    ? getAlertValue(sensor.type)
    : getSimulatedValue(sensor.type);
  const d = new Date();
  const pad = (n) => String(n).padStart(2, "0");
  const timestamp = `${pad(d.getDate())}-${pad(d.getMonth() + 1)}-${d.getFullYear()} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;

  try {
    const res = await $fetch(`${api}/sensors`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token.value}`,
      },
      body: {
        sensorId: sensor.id,
        parcelId: volume.value.parcelId,
        volumeId: volume.value.id,
        sensorType: sensor.type,
        value,
        timestamp,
      },
    });
    if (sensor.type?.toLowerCase() === "gps") {
      statusSuccess.value = `Localização "${value}" registada no sensor ${sensor.id}.`;
    } else if (forceAlert) {
      statusSuccess.value =
        res?.message || `Alerta forçado com "${value}" no sensor ${sensor.id}.`;
    } else {
      statusSuccess.value =
        res?.message || `Valor "${value}" simulado no sensor ${sensor.id}.`;
    }
    await fetchVolume();
  } catch (e) {
    errorMessage.value =
      e?.data || `Erro ao simular evento no sensor ${sensor.id}.`;
  } finally {
    simulatingSensorId.value = null;
    simulatingMode.value = null;
  }
}

async function toggleSensorStatus(sensor) {
  errorMessage.value = "";
  statusSuccess.value = "";
  const nextStatus = !sensor.status;
  try {
    await $fetch(`${api}/sensors/${sensor.id}/status`, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token.value}`,
      },
      body: { status: nextStatus },
    });
    sensor.status = nextStatus;
    statusSuccess.value = `Sensor #${sensor.id} ${nextStatus ? "ativado" : "desativado"}.`;
  } catch (e) {
    errorMessage.value =
      e?.data || `Erro ao atualizar estado do sensor #${sensor.id}.`;
  }
}

onMounted(fetchVolume);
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
      v-if="volume"
      class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm"
    >
      <div class="flex flex-wrap items-start justify-between gap-4">
        <div>
          <nuxt-link
            :to="`/parcels/${volume.parcelId}`"
            class="text-xs font-semibold text-blue-600 hover:underline"
          >
            ← Voltar à Encomenda #{{ volume.parcelId }}
          </nuxt-link>
          <h1 class="mt-1 text-2xl font-bold tracking-tight text-slate-900">
            Volume #{{ volume.number }}
          </h1>
          <p class="mt-1 text-sm text-slate-500">
            Embalagem: {{ volume.packagingType || "—" }}
            <span v-if="isManager" class="ml-2 text-xs text-slate-400"
              >(ID interno: #{{ volume.id }})</span
            >
          </p>
        </div>
        <span
          :class="[
            'rounded-full px-3 py-1 text-xs font-bold uppercase',
            getStatusBadgeClass(volume.status),
          ]"
        >
          {{ volume.status }}
        </span>
      </div>

      <form
        v-if="isManager"
        @submit.prevent="updateStatus"
        class="mt-5 flex flex-wrap items-center gap-2 rounded-xl border border-slate-200 bg-slate-50 p-3"
      >
        <label
          class="text-xs font-semibold uppercase tracking-wider text-slate-500"
        >
          Alterar estado:
        </label>

        <span v-if="isFinalStatus" class="text-sm font-medium text-emerald-700">
          Entregue ao cliente (estado final)
        </span>

        <template v-else>
          <select
            v-model="newStatus"
            required
            class="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-sm outline-none focus:border-blue-500"
          >
            <option v-for="s in allowedStatuses" :key="s" :value="s">
              {{ s }}
            </option>
          </select>
          <button
            type="submit"
            :disabled="
              newStatus?.toLowerCase() === volume.status?.toLowerCase()
            "
            class="rounded-lg bg-blue-600 px-3.5 py-1.5 text-sm font-semibold text-white hover:bg-blue-700 disabled:opacity-50"
          >
            Guardar
          </button>
        </template>
      </form>
    </div>

    <div
      v-if="volume"
      class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm"
    >
      <h2 class="text-lg font-bold text-slate-900">Produtos neste Volume</h2>
      <div
        v-if="!volume.products || volume.products.length === 0"
        class="mt-3 text-sm text-slate-400"
      >
        Sem produtos associados.
      </div>
      <ul
        v-else
        class="mt-3 divide-y divide-slate-200 rounded-xl border border-slate-200"
      >
        <li
          v-for="p in volume.products"
          :key="p.id"
          class="flex items-center justify-between px-4 py-3 text-sm"
        >
          <span class="font-medium text-slate-900">{{
            p.name || `Produto #${p.id}`
          }}</span>
          <div class="flex items-center gap-3 text-xs text-slate-500">
            <span
              v-if="p.quantity !== undefined && p.quantity !== null"
              class="rounded-full bg-slate-100 px-2.5 py-0.5 font-semibold text-slate-700"
            >
              Qtd: {{ p.quantity }}
            </span>
            <span>ID #{{ p.id }}</span>
          </div>
        </li>
      </ul>
    </div>

    <div
      v-if="volume"
      class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm"
    >
      <h2 class="text-lg font-bold text-slate-900">
        Alertas ({{ volume.alerts?.length || 0 }})
      </h2>
      <p
        v-if="!volume.alerts || volume.alerts.length === 0"
        class="mt-2 text-sm text-slate-400"
      >
        Sem alertas registados para este volume.
      </p>

      <ul v-else class="mt-4 space-y-2">
        <li
          v-for="(alert, index) in volume.alerts"
          :key="index"
          class="flex flex-wrap items-start justify-between gap-3 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-800"
        >
          <div>
            <div class="font-semibold">
              {{
                formatAlertMessage(
                  isManager ? alert.managerMessage : alert.clientMessage,
                )
              }}
            </div>
            <div
              v-if="isManager && alert.clientName"
              class="mt-0.5 text-xs text-red-600"
            >
              Cliente: {{ alert.clientName }}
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

    <div
      v-if="volume"
      class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm"
    >
      <h2 class="text-lg font-bold text-slate-900">Sensores & Leituras</h2>
      <p
        v-if="!volume.sensors || volume.sensors.length === 0"
        class="mt-2 text-sm text-slate-400"
      >
        Nenhum sensor associado a este volume ainda.
      </p>

      <div
        v-else
        class="mt-4 overflow-x-auto rounded-xl border border-slate-200"
      >
        <table class="w-full text-left text-sm">
          <thead
            class="border-b border-slate-200 bg-slate-50 text-xs font-semibold uppercase tracking-wider text-slate-500"
          >
            <tr>
              <th class="px-4 py-3">Sensor ID</th>
              <th class="px-4 py-3">Tipo</th>
              <th class="px-4 py-3">Última Leitura</th>
              <th class="px-4 py-3">Data / Hora</th>
              <th class="px-4 py-3">Estado</th>
              <th v-if="isManager" class="px-4 py-3 text-right">Ações</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-slate-200 bg-white">
            <template v-for="sensor in volume.sensors" :key="sensor.id">
              <tr class="hover:bg-slate-50">
                <td class="px-4 py-3 font-semibold text-slate-900">
                  {{ sensor.id }}
                </td>
                <td class="px-4 py-3 text-slate-700">
                  {{ sensor.type || "—" }}
                </td>
                <td class="px-4 py-3">
                  <div class="inline-flex items-center gap-2">
                    <span
                      class="rounded-lg bg-slate-100 px-2.5 py-1 font-mono text-xs font-semibold text-slate-900"
                    >
                      {{ formatMeasurementValue(getLastMeasurement(sensor)) }}
                    </span>
                    <button
                      v-if="sensor.measurements?.length > 1"
                      @click="toggleSensorHistory(sensor.id)"
                      :title="
                        expandedSensorId === sensor.id
                          ? 'Ocultar leituras anteriores'
                          : `Ver mais ${sensor.measurements.length - 1} leitura(s)`
                      "
                      class="inline-flex h-6 w-6 items-center justify-center rounded-md border border-slate-200 bg-white text-slate-600 transition hover:bg-slate-100"
                    >
                      <svg
                        class="h-3.5 w-3.5 transition-transform duration-200"
                        :class="{
                          'rotate-180': expandedSensorId === sensor.id,
                        }"
                        fill="none"
                        viewBox="0 0 24 24"
                        stroke="currentColor"
                        stroke-width="2.5"
                      >
                        <path
                          stroke-linecap="round"
                          stroke-linejoin="round"
                          d="M19 9l-7 7-7-7"
                        />
                      </svg>
                    </button>
                  </div>
                </td>
                <td class="px-4 py-3 text-slate-600">
                  {{ formatTimestamp(getLastMeasurement(sensor)?.timestamp) }}
                </td>
                <td class="px-4 py-3">
                  <span
                    :class="[
                      'rounded-full px-2.5 py-0.5 text-xs font-semibold',
                      sensor.status
                        ? 'bg-emerald-50 text-emerald-700'
                        : 'bg-slate-100 text-slate-600',
                    ]"
                  >
                    {{ sensor.status ? "Ativo" : "Inativo" }}
                  </span>
                </td>
                <td v-if="isManager" class="px-4 py-3 text-right">
                  <div class="inline-flex items-center gap-2">
                    <button
                      @click="simulateSensor(sensor, false)"
                      :disabled="
                        !sensor.status || simulatingSensorId === sensor.id
                      "
                      class="rounded-lg border border-blue-200 bg-blue-50 px-3 py-1 text-xs font-semibold text-blue-700 transition hover:bg-blue-100 disabled:cursor-not-allowed disabled:opacity-50"
                    >
                      {{
                        simulatingSensorId === sensor.id &&
                        simulatingMode === "normal"
                          ? "A simular..."
                          : "Simular"
                      }}
                    </button>
                    <button
                      v-if="sensor.type?.toLowerCase() !== 'gps'"
                      @click="simulateSensor(sensor, true)"
                      :disabled="
                        !sensor.status || simulatingSensorId === sensor.id
                      "
                      class="rounded-lg border border-red-200 bg-red-50 px-3 py-1 text-xs font-semibold text-red-700 transition hover:bg-red-100 disabled:cursor-not-allowed disabled:opacity-50"
                    >
                      {{
                        simulatingSensorId === sensor.id &&
                        simulatingMode === "alert"
                          ? "A alertar..."
                          : "Forçar Alerta"
                      }}
                    </button>
                    <button
                      @click="toggleSensorStatus(sensor)"
                      class="rounded-lg border border-slate-200 bg-white px-3 py-1 text-xs font-semibold text-slate-700 transition hover:bg-slate-100"
                    >
                      {{ sensor.status ? "Desativar" : "Ativar" }}
                    </button>
                  </div>
                </td>
              </tr>

              <!-- Histórico de leituras anteriores -->
              <tr v-if="expandedSensorId === sensor.id" class="bg-slate-50/80">
                <td :colspan="isManager ? 6 : 5" class="px-4 py-3">
                  <div class="rounded-lg border border-slate-200 bg-white p-3">
                    <div
                      class="mb-2 text-xs font-semibold uppercase tracking-wider text-slate-500"
                    >
                      Leituras anteriores — {{ sensor.id }}
                    </div>
                    <ul class="divide-y divide-slate-100 text-xs">
                      <li
                        v-for="(m, idx) in getPreviousMeasurements(sensor)"
                        :key="m.id ?? idx"
                        class="flex items-center justify-between py-1.5"
                      >
                        <span
                          class="rounded bg-slate-100 px-2 py-0.5 font-mono font-semibold text-slate-800"
                        >
                          {{ formatMeasurementValue(m) }}
                        </span>
                        <span class="text-slate-500">
                          {{ formatTimestamp(m.timestamp) }}
                        </span>
                      </li>
                    </ul>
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
