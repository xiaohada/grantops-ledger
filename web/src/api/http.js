import axios from 'axios'

const http = axios.create({
  baseURL: '/',
  timeout: 15000
})

export async function listRounds(params = {}) {
  const { data } = await http.get('/API/GfRound/list', {
    params: { start: 0, limit: 20, ...params }
  })
  return data
}

export default http
