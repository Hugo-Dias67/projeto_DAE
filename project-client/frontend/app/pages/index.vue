<script setup>
import { useAuthStore } from '~/stores/auth-store.js'

const authStore = useAuthStore()
const { user } = storeToRefs(authStore)
</script>

<template>
  <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm sm:p-8">
    <h1 class="text-2xl font-bold tracking-tight text-slate-900">Bem-vindo ao DAE Project</h1>
    <p class="mt-1.5 text-sm text-slate-500">
      Painel inicial ligado à API Jakarta EE para gestão e teste de autenticação JWT.
    </p>

    <div v-if="user" class="mt-6">
      <div class="flex items-center gap-2 rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm font-medium text-emerald-700">
        <span>Sessão iniciada com sucesso.</span>
      </div>

      <div class="mt-5 grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <div class="rounded-xl border border-slate-200 bg-slate-50 p-4">
          <div class="text-xs font-semibold uppercase tracking-wider text-slate-400">Username</div>
          <div class="mt-1 break-words font-semibold text-slate-800">{{ user.username }}</div>
        </div>
        <div v-if="user.name" class="rounded-xl border border-slate-200 bg-slate-50 p-4">
          <div class="text-xs font-semibold uppercase tracking-wider text-slate-400">Nome</div>
          <div class="mt-1 break-words font-semibold text-slate-800">{{ user.name }}</div>
        </div>
        <div v-if="user.email" class="rounded-xl border border-slate-200 bg-slate-50 p-4">
          <div class="text-xs font-semibold uppercase tracking-wider text-slate-400">Email</div>
          <div class="mt-1 break-all font-semibold text-slate-800">{{ user.email }}</div>
        </div>
        <div v-if="user.role" class="rounded-xl border border-slate-200 bg-slate-50 p-4">
          <div class="text-xs font-semibold uppercase tracking-wider text-slate-400">Role</div>
          <div class="mt-1 font-semibold text-slate-800">{{ user.role }}</div>
        </div>
      </div>

      <div class="mt-6 flex flex-wrap gap-3">
        <nuxt-link
          to="/auth-test"
          class="rounded-lg bg-blue-600 px-4 py-2 text-sm font-semibold text-white shadow-sm transition hover:bg-blue-700"
        >
          Abrir API Tester
        </nuxt-link>
        <button
          @click="authStore.logout()"
          class="rounded-lg border border-red-200 bg-red-50 px-4 py-2 text-sm font-semibold text-red-600 transition hover:bg-red-100"
        >
          Terminar Sessão
        </button>
      </div>
    </div>

    <div v-else class="mt-6">
      <div class="rounded-xl border border-amber-200 bg-amber-50 px-4 py-3 text-sm font-medium text-amber-800">
        Não tens sessão iniciada neste momento.
      </div>

      <div class="mt-5 flex flex-wrap gap-3">
        <nuxt-link
          to="/auth/login"
          class="rounded-lg bg-blue-600 px-4 py-2 text-sm font-semibold text-white shadow-sm transition hover:bg-blue-700"
        >
          Fazer Login
        </nuxt-link>
        <nuxt-link
          to="/auth-test"
          class="rounded-lg border border-slate-200 bg-white px-4 py-2 text-sm font-semibold text-slate-700 transition hover:bg-slate-50"
        >
          Testar Endpoints
        </nuxt-link>
      </div>
    </div>
  </div>
</template>