import api from './api'

export const assistantService = {
  async chat(message, history) {
    const { data } = await api.post('/assistant/chat', { message, history })
    return data
  },
}
