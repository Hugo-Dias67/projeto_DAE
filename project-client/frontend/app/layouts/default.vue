<script setup>
import { useAuthStore } from "~/stores/auth-store.js";

const router = useRouter();
const authStore = useAuthStore();
const { user } = storeToRefs(authStore);

function logout() {
  authStore.logout();
  router.push("/");
}
</script>

<template>
  <div class="min-h-screen bg-slate-50 text-slate-800">
    <header
      class="sticky top-0 z-10 border-b border-slate-200 bg-white/90 backdrop-blur"
    >
      <div
        class="mx-auto flex max-w-5xl flex-wrap items-center justify-between gap-4 px-5 py-3.5"
      >
        <nuxt-link
          to="/"
          class="text-lg font-bold tracking-tight text-slate-900"
        >
          DAE Project
        </nuxt-link>

        <nav class="flex flex-wrap items-center gap-2 sm:gap-3">
          <nuxt-link
            to="/"
            class="rounded-lg px-3 py-1.5 text-sm font-medium text-slate-600 transition hover:bg-slate-100 hover:text-slate-900"
            active-class="bg-blue-50 text-blue-700"
          >
            Início
          </nuxt-link>
          <nuxt-link
            to="/auth-test"
            class="rounded-lg px-3 py-1.5 text-sm font-medium text-slate-600 transition hover:bg-slate-100 hover:text-slate-900"
            active-class="bg-blue-50 text-blue-700"
          >
            API Tester
          </nuxt-link>
          <nuxt-link
            v-if="user?.role === 'Manager' || user?.role === 'MANAGER'"
            to="/manager"
            class="rounded-lg px-3 py-1.5 text-sm font-medium text-slate-600 transition hover:bg-slate-100 hover:text-slate-900"
            active-class="bg-blue-50 text-blue-700"
          >
            Manager
          </nuxt-link>
          <nuxt-link
            v-if="user?.role === 'Manager' || user?.role === 'MANAGER'"
            to="/parcels"
            class="rounded-lg px-3 py-1.5 text-sm font-medium text-slate-600 transition hover:bg-slate-100 hover:text-slate-900"
            active-class="bg-blue-50 text-blue-700"
          >
            Encomendas
          </nuxt-link>
          <nuxt-link
            v-if="user?.role === 'Manager' || user?.role === 'MANAGER'"
            to="/products"
            class="rounded-lg px-3 py-1.5 text-sm font-medium text-slate-600 transition hover:bg-slate-100 hover:text-slate-900"
            active-class="bg-blue-50 text-blue-700"
          >
            Produtos
          </nuxt-link>
          <nuxt-link
            v-if="user?.role === 'Client' || user?.role === 'CLIENT'"
            to="/client/my-parcels"
            class="text-sm font-semibold text-slate-700 hover:text-blue-600"
            active-class="bg-blue-50 text-blue-700"
          >
            As Minhas Encomendas
          </nuxt-link>
          <nuxt-link
            v-if="!user"
            to="/auth/login"
            class="rounded-lg bg-blue-600 px-4 py-1.5 text-sm font-semibold text-white shadow-sm transition hover:bg-blue-700"
          >
            Login
          </nuxt-link>

          <template v-else>
            <div
              class="flex items-center gap-2 rounded-full border border-slate-200 bg-slate-100 px-3 py-1 text-sm font-medium text-slate-700"
            >
              <span>{{ user.name || user.username }}</span>
              <span
                v-if="user.role"
                class="rounded-full bg-blue-600 px-2 py-0.5 text-[10px] font-bold uppercase tracking-wider text-white"
              >
                {{ user.role }}
              </span>
            </div>
            <button
              @click="logout"
              class="rounded-lg border border-red-200 bg-red-50 px-3.5 py-1.5 text-sm font-semibold text-red-600 transition hover:bg-red-100"
            >
              Logout
            </button>
          </template>
        </nav>
      </div>
    </header>

    <main class="mx-auto max-w-5xl px-5 py-8">
      <slot />
    </main>
  </div>
</template>
