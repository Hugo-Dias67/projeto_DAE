<script setup>
import { useAuthStore } from "~/stores/auth-store.js"

const router = useRouter()
const authStore = useAuthStore()
const { user } = storeToRefs(authStore)

function logout() {
  authStore.logout()
  router.push('/')
}
</script>

<template>
  <nav>
    <nuxt-link to="/">Home</nuxt-link>
    |
    <nuxt-link to="/auth-test">Test</nuxt-link>
    |
    <nuxt-link to="/auth/login">Login</nuxt-link>
    <template v-if="user">
      |
      <span>{{ user.name }} ({{ user.role }})</span>
      |
      <a href="#" @click.prevent="logout">Logout</a>
    </template>
  </nav>
  <hr />
  <div>
    <slot />
  </div>
</template>