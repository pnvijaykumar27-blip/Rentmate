const rawApiBase = (import.meta.env.VITE_API_BASE_URL || 'http://127.0.0.1:8000/api').replace(/\/+$/, '')
const rawBackendBase = (import.meta.env.VITE_BACKEND_URL || rawApiBase.replace(/\/api$/, '')).replace(/\/+$/, '')

export const ENV = {
  API_BASE_URL: rawApiBase,
  BACKEND_URL: rawBackendBase
} as const

/**
 * Resolves relative PHP backend upload paths (e.g. `uploads/properties/demo_chennai_1.jpg`)
 * into full URLs pointing to the shared PHP backend.
 */
export function resolveBackendAssetUrl(path?: string | null): string {
  if (!path) return ''
  const trimmed = path.trim()
  if (!trimmed) return ''
  if (/^https?:\/\//i.test(trimmed) || trimmed.startsWith('data:') || trimmed.startsWith('blob:')) {
    return trimmed
  }
  const cleanPath = trimmed.replace(/^\/+/, '')
  return `${ENV.BACKEND_URL}/${cleanPath}`
}
