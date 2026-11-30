<template>
  <section>
    <h1>Funding rounds</h1>
    <p class="hint">Pagination: start / limit / ORDERNAME / ORDER</p>
    <button :disabled="loading" @click="load">刷新</button>
    <p v-if="error" class="err">{{ error }}</p>
    <table v-if="rows.length">
      <thead>
        <tr>
          <th>ID</th>
          <th>Code</th>
          <th>Name</th>
          <th>Status</th>
          <th>Pool</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="r in rows" :key="r.id">
          <td>{{ r.id }}</td>
          <td>{{ r.roundCode }}</td>
          <td>{{ r.roundName }}</td>
          <td>{{ r.status }}</td>
          <td>{{ r.matchingPool }} {{ r.currency }}</td>
        </tr>
      </tbody>
    </table>
    <p v-else-if="!loading">暂无数据</p>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { listRounds } from '../api/http'

const rows = ref([])
const loading = ref(false)
const error = ref('')

async function load() {
  loading.value = true
  error.value = ''
  try {
    const res = await listRounds()
    const data = res?.data
    rows.value = data?.rows || data?.result || []
  } catch (e) {
    error.value = e?.message || String(e)
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
h1 { margin: 0 0 0.5rem; font-size: 1.6rem; }
.hint { color: #8b98a5; margin-top: 0; }
button {
  background: #3d9a6a;
  color: #04140c;
  border: 0;
  padding: 0.45rem 0.9rem;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 600;
}
table { width: 100%; border-collapse: collapse; margin-top: 1rem; }
th, td { text-align: left; padding: 0.55rem 0.4rem; border-bottom: 1px solid #243039; }
.err { color: #f07178; }
</style>
