import { createRouter, createWebHistory } from 'vue-router'
import RoundList from '../views/RoundList.vue'

export default createRouter({
  history: createWebHistory(),
  routes: [{ path: '/', component: RoundList }]
})
