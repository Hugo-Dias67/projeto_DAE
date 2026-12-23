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
const products = ref([]);
const sensors = ref([]);
const selectedProducts = ref([]); // guarda os IDs dos produtos selecionados
const productQuantities = reactive({}); // ex.: { 1: 2, 3: 1 }
const selectedSensors = ref([]);

const loadingData = ref(false);
const loading = ref(false);
const errorMessage = ref("");

const form = reactive({
  status: "Em processamento",
  expeditionDate: "",
  clientName: "",
});

const volumeForm = reactive({
  number: 1,
  packagingType: "BOX",
  status: "Em processamento",
});

const numberError = computed(() => {
  if (volumeForm.number === null || volumeForm.number === "") return null;
  if (
    !Number.isInteger(Number(volumeForm.number)) ||
    Number(volumeForm.number) <= 0
  ) {
    return "O número do volume deve ser um inteiro positivo.";
  }
  return null;
});

const productStockErrors = computed(() => {
  const errors = {};
  for (const id of selectedProducts.value) {
    const product = products.value.find((p) => p.id === id);
    if (!product) continue;
    const qty = Number(productQuantities[id]);
    const available = Number(product.quantity ?? 0);

    if (!Number.isInteger(qty) || qty <= 0) {
      errors[id] = "A quantidade deve ser pelo menos 1.";
    } else if (qty > available) {
      errors[id] = `Stock insuficiente (disponível: ${available}).`;
    }
  }
  return errors;
});

const hasProductErrors = computed(
  () => Object.keys(productStockErrors.value).length > 0,
);

function buildProductsPayload() {
  return selectedProducts.value.map((id) => {
    const product = products.value.find((p) => p.id === id);
    return {
      id: product.id,
      name: product.name,
      quantity: Number(productQuantities[id]),
    };
  });
}

onMounted(async () => {
  loadingData.value = true;
  try {
    const [usersData, productsData, sensorsData] = await Promise.all([
      $fetch(`${api}/users`, {
        headers: {
          Accept: "application/json",
          Authorization: `Bearer ${token.value}`,
        },
      }),
      $fetch(`${api}/products`, {
        headers: {
          Accept: "application/json",
          Authorization: `Bearer ${token.value}`,
        },
      }),
      $fetch(`${api}/sensors`, {
        headers: {
          Accept: "application/json",
          Authorization: `Bearer ${token.value}`,
        },
      }),
    ]);

    clients.value = usersData.filter(
      (u) => u.role?.toLowerCase() === "client",
    );
    products.value = productsData.sort((a, b) => a.id - b.id);
    for (const p of products.value) {
      if (!productQuantities[p.id]) {
        productQuantities[p.id] = 1;
      }
    }
    // Mostra apenas sensores que ainda não têm volume associado
    sensors.value = sensorsData.filter((s) => !s.volumeId);
  } catch (e) {
    errorMessage.value =
      e?.data || "Erro ao carregar clientes, produtos ou sensores.";
  } finally {
    loadingData.value = false;
  }
});

async function createParcel() {
  if (hasProductErrors.value) {
    errorMessage.value = "Verifica as quantidades dos produtos selecionados.";
    return;
  }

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
        volumes: [
          {
            number: Number(volumeForm.number),
            packagingType: volumeForm.packagingType,
            status: volumeForm.status,
            products: buildProductsPayload(),
            sensors: selectedSensors.value,
          },
        ],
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
    class="mx-auto max-w-2xl rounded-2xl border border-slate-200 bg-white p-6 shadow-sm"
  >
    <h1 class="text-2xl font-bold tracking-tight text-slate-900">
      Nova Encomenda
    </h1>
    <p class="mt-1 text-sm text-slate-500">
      Regista uma nova parcela e o seu primeiro volume no sistema.
    </p>

    <div
      v-if="errorMessage"
      class="mt-4 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700"
    >
      {{ errorMessage }}
    </div>

    <form @submit.prevent="createParcel" class="mt-6 space-y-6">
      <!-- Dados da Encomenda -->
      <div class="space-y-4">
        <h2 class="text-sm font-bold uppercase tracking-wider text-slate-500">
          Dados da Encomenda
        </h2>

        <div>
          <label class="mb-1.5 block text-sm font-semibold text-slate-700">
            Cliente
          </label>
          <select
            v-model="form.clientName"
            required
            :disabled="loadingData"
            class="w-full rounded-lg border border-slate-300 bg-white px-3.5 py-2 text-sm outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-500/20 disabled:opacity-50"
          >
            <option value="" disabled>
              {{
                loadingData
                  ? "A carregar clientes..."
                  : "Seleciona um cliente"
              }}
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

        <div class="grid grid-cols-1 gap-4 sm:grid-cols-2">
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
        </div>
      </div>

      <!-- Primeiro Volume -->
      <div class="space-y-4 border-t border-slate-200 pt-5">
        <h2 class="text-sm font-bold uppercase tracking-wider text-slate-500">
          Primeiro Volume
        </h2>

        <div class="grid grid-cols-1 gap-4 sm:grid-cols-3">
          <div>
            <label class="mb-1.5 block text-sm font-semibold text-slate-700">
              Nº do Volume
            </label>
            <input
              v-model="volumeForm.number"
              type="number"
              min="1"
              required
              placeholder="ex.: 1"
              class="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none focus:border-blue-500"
            />
            <span
              v-if="numberError"
              class="mt-1 block text-xs font-medium text-red-600"
            >
              {{ numberError }}
            </span>
          </div>

          <div>
            <label class="mb-1.5 block text-sm font-semibold text-slate-700">
              Embalagem
            </label>
            <input
              v-model="volumeForm.packagingType"
              type="text"
              required
              class="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none focus:border-blue-500"
            />
          </div>

          <div>
            <label class="mb-1.5 block text-sm font-semibold text-slate-700">
              Estado do Volume
            </label>
            <select
              v-model="volumeForm.status"
              required
              class="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm outline-none focus:border-blue-500"
            >
              <option v-for="s in ORDER_STATUSES" :key="s" :value="s">
                {{ s }}
              </option>
            </select>
          </div>
        </div>

        <div>
          <label class="mb-2 block text-sm font-semibold text-slate-700">
            Produtos a associar
          </label>
          <div
            v-if="products.length === 0"
            class="rounded-lg border border-dashed border-slate-300 p-4 text-sm text-slate-400"
          >
            Nenhum produto disponível.
          </div>
          <div v-else class="grid grid-cols-1 gap-2 sm:grid-cols-2">
            <div
              v-for="p in products"
              :key="p.id"
              :class="[
                'rounded-lg border p-3 text-sm transition',
                (p.quantity ?? 0) <= 0
                  ? 'border-slate-200 bg-slate-50 opacity-60'
                  : 'border-slate-200 hover:bg-slate-50',
              ]"
            >
              <label
                :class="[
                  'flex items-center gap-3',
                  (p.quantity ?? 0) <= 0
                    ? 'cursor-not-allowed'
                    : 'cursor-pointer',
                ]"
              >
                <input
                  type="checkbox"
                  :value="p.id"
                  v-model="selectedProducts"
                  :disabled="(p.quantity ?? 0) <= 0"
                  class="h-4 w-4 rounded border-slate-300 text-blue-600"
                />
                <div class="flex-1">
                  <div class="font-medium text-slate-900">
                    {{ p.name || `Produto #${p.id}` }}
                  </div>
                  <div class="flex items-center gap-2 text-xs text-slate-500">
                    <span>ID: {{ p.id }}</span>
                    <span>·</span>
                    <span
                      :class="[
                        'font-semibold',
                        (p.quantity ?? 0) > 0
                          ? 'text-emerald-700'
                          : 'text-red-600',
                      ]"
                    >
                      {{
                        (p.quantity ?? 0) > 0
                          ? `Disponível: ${p.quantity}`
                          : "Esgotado"
                      }}
                    </span>
                  </div>
                </div>
              </label>

              <div
                v-if="selectedProducts.includes(p.id)"
                class="mt-2.5 flex items-center justify-between gap-2 border-t border-slate-100 pt-2"
              >
                <label class="text-xs font-medium text-slate-600">
                  Quantidade:
                </label>
                <input
                  v-model.number="productQuantities[p.id]"
                  type="number"
                  min="1"
                  :max="p.quantity"
                  class="w-20 rounded-md border border-slate-300 bg-white px-2 py-1 text-right text-xs font-semibold outline-none focus:border-blue-500"
                />
              </div>

              <p
                v-if="productStockErrors[p.id]"
                class="mt-1 text-xs font-medium text-red-600"
              >
                {{ productStockErrors[p.id] }}
              </p>
            </div>
          </div>
        </div>

        <div>
          <label class="mb-2 block text-sm font-semibold text-slate-700">
            Sensores a associar
          </label>
          <div
            v-if="sensors.length === 0"
            class="rounded-lg border border-dashed border-slate-300 p-4 text-sm text-slate-400"
          >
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
                  {{ s.type || "Sensor" }} · {{ s.status ? "Ativo" : "Inativo" }}
                </div>
              </div>
            </label>
          </div>
        </div>
      </div>

      <div class="flex gap-3 pt-2">
        <button
          type="submit"
          :disabled="loading || loadingData || !!numberError || hasProductErrors"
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