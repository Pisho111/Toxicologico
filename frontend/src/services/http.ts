import { api } from './api'

let csrfToken: string | null = null

export class ApiError extends Error {
  constructor(message: string, readonly status: number) {
    super(message)
    this.name = 'ApiError'
  }
}

export async function loadCsrfToken(): Promise<string> {
  const response = await fetch(`${api.baseUrl}/api/auth/csrf`, { credentials: 'include' })
  if (!response.ok) throw new ApiError('Não foi possível iniciar uma sessão segura.', response.status)
  const data = await response.json() as { token: string }
  csrfToken = data.token
  return data.token
}

export function clearCsrfToken() {
  csrfToken = null
}

export async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const method = (init.method ?? 'GET').toUpperCase()
  const headers = new Headers(init.headers)
  if (init.body && !headers.has('Content-Type')) headers.set('Content-Type', 'application/json')

  if (!['GET', 'HEAD', 'OPTIONS', 'TRACE'].includes(method)) {
    if (!csrfToken) await loadCsrfToken()
    headers.set('X-XSRF-TOKEN', csrfToken!)
  }

  const response = await fetch(`${api.baseUrl}${path}`, {
    ...init,
    method,
    headers,
    credentials: 'include',
  })

  if (response.status === 401 && !['/api/auth/identify', '/api/auth/login', '/api/auth/me'].includes(path)) {
    window.dispatchEvent(new Event('auth:expired'))
  }
  if (!response.ok) {
    let message = `A solicitação falhou (${response.status}).`
    try {
      const payload = await response.json() as { message?: string }
      if (payload.message) message = payload.message
    } catch {
      const detail = await response.text()
      if (detail) message = detail
    }
    throw new ApiError(message, response.status)
  }
  if (response.status === 204) return undefined as T
  return response.json() as Promise<T>
}