<template>
  <div>
    <h1>Login Form</h1>
    <form @submit.prevent="login">
      <div>Username: <input v-model="loginFormData.username" /></div>
      <div>Password: <input type="password" v-model="loginFormData.password" /></div>
      <button type="submit">LOGIN</button>
      <button type="button" @click="reset">RESET</button>
    </form>
  </div>

  <div v-if="token">
    <h2>API Request Form</h2>
    <div>Token: {{ token }}</div>
    <div>
      Endpoint: GET <code>{{ api }}</code>/<input v-model="apiFormData.path" />
    </div>
    <button @click="sendRequest">SEND REQUEST</button>
  </div>

  <div v-if="messages.length > 0">
    <h2>Messages</h2>
    <div v-for="(message, index) in messages" :key="index">
      <pre>{{ message }}</pre>
    </div>
  </div>
</template>

<script setup>
const config = useRuntimeConfig()
const api = config.public.apiBase

const loginFormData = reactive({
  username: null,
  password: null,
})

const apiFormData = reactive({
  path: 'auth/user',
})

const token = ref(null)
const messages = ref([])

async function login() {
  reset()
  try {
    await $fetch(`${api}/auth/login`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Accept: 'text/plain',
      },
      body: loginFormData,
      onResponse({ request, response, options }) {
        messages.value.unshift({
          endpoint: `${options.method} ${request}`,
          status: `${response.status} ${response.statusText}`,
          body: response._data,
        })
        if (response.status === 200) {
          token.value = response._data
        }
      },
    })
  } catch (e) {
    console.error('Login request failed: ', e)
  }
}

function reset() {
  token.value = null
  messages.value = []
}

async function sendRequest() {
  try {
    await $fetch(`${api}/${apiFormData.path}`, {
      method: 'GET',
      headers: {
        Accept: 'application/json',
        Authorization: `Bearer ${token.value}`,
      },
      onResponse({ request, response, options }) {
        messages.value.unshift({
          endpoint: `${options.method} ${request}`,
          status: `${response.status} ${response.statusText}`,
          body: response._data,
        })
      },
    })
  } catch (e) {
    console.error('API request failed: ', e)
  }
}
</script>