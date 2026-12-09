import { api, REFRESH_KEY } from './client'

export type LoginPayload = { username: string; password: string }
export type RegisterPayload = LoginPayload & { email: string }

export const authApi = {
  async login(payload: LoginPayload) {
    const { data } = await api.post<{ token: string; refreshToken: string }>('/auth/login', payload)
    sessionStorage.setItem(REFRESH_KEY, data.refreshToken)
    return data
  },
  async register(payload: RegisterPayload) {
    const { data } = await api.post<{ id: number; username: string; email: string }>('/auth/register', payload)
    return data
  },
}
