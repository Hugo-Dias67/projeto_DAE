import { useAuthStore } from '~/stores/auth-store.js'

export default defineNuxtRouteMiddleware((to) => {
  const authStore = useAuthStore()

  if (!authStore.token || !authStore.user) {
    return navigateTo('/auth/login')
  }

  const allowedRoles = to.meta.roles
  if (allowedRoles && !allowedRoles.includes(authStore.user.role)) {
    return navigateTo('/')
  }
})