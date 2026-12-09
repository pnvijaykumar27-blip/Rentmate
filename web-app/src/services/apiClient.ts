import axios, { AxiosError, InternalAxiosRequestConfig } from 'axios'
import { ENV } from '../config/env'
import type { ApiResponse } from '../types/api'

const TOKEN_STORAGE_KEY = 'rentmate_auth_token'

export const tokenStorage = {
  get(): string | null {
    try {
      return localStorage.getItem(TOKEN_STORAGE_KEY)
    } catch {
      return null
    }
  },
  set(token: string): void {
    try {
      localStorage.setItem(TOKEN_STORAGE_KEY, token)
    } catch {
      // Ignore storage errors in restricted browsing contexts
    }
  },
  clear(): void {
    try {
      localStorage.removeItem(TOKEN_STORAGE_KEY)
    } catch {
      // Ignore
    }
  }
}

export const apiClient = axios.create({
  baseURL: ENV.API_BASE_URL,
  timeout: 20000,
  headers: {
    Accept: 'application/json'
  }
})

apiClient.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  const token = tokenStorage.get()?.trim()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
    config.headers['X-Authorization'] = `Bearer ${token}`
    config.headers['X-Bearer-Token'] = token
  }
  return config
})

apiClient.interceptors.response.use(
  (response) => response,
  (error: AxiosError<ApiResponse>) => {
    if (error.response?.status === 401) {
      window.dispatchEvent(new CustomEvent('rentmate:unauthorized'))
    }
    return Promise.reject(error)
  }
)

export function extractApiErrorMessage(err: unknown, fallback = 'Request failed. Please try again.'): string {
  if (axios.isAxiosError(err)) {
    const data = err.response?.data as ApiResponse | undefined
    if (data?.message) return data.message
    if (err.code === 'ERR_NETWORK') {
      return `Unable to reach the RentMate PHP API at ${ENV.API_BASE_URL}. Ensure the PHP server is running.`
    }
    return err.message || fallback
  }
  if (err instanceof Error) return err.message
  return fallback
}
