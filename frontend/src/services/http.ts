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

async function readResponseBody(response: Response): Promise<{ text: string, json: unknown | null }> {
  const text = await response.text()
  if (!text) return { text: '', json: null }

  try {
    return { text, json: JSON.parse(text) }
  } catch {
    return { text, json: null }
  }
}

export async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const method = (init.method ?? 'GET').toUpperCase()
  const headers = new Headers(init.headers)
  if (init.body && !headers.has('Content-Type')) headers.set('Content-Type', 'application/json')

  if (!['GET', 'HEAD', 'OPTIONS', 'TRACE'].includes(method)) {
    if (!csrfToken) await loadCsrfToken()
    headers.set('X-CSRF-TOKEN', csrfToken!)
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
  const body = await readResponseBody(response)
  const payload = body.json as { message?: string; error?: string } | null

  const message =
    payload?.message ??
    payload?.error ??
    body.text ??
    `A solicitação falhou (${response.status}).`

  throw new ApiError(message, response.status)
}

  if (response.status === 204) return undefined as T

  const body = await readResponseBody(response)
  if (body.json == null) return undefined as T
  return body.json as T
}

export async function requestBlob(path: string): Promise<Blob> {
  const response = await fetch(`${api.baseUrl}${path}`, { credentials: 'include' })

  if (response.status === 401 && !['/api/auth/identify', '/api/auth/login', '/api/auth/me'].includes(path)) {
    window.dispatchEvent(new Event('auth:expired'))
  }

  if (!response.ok) {
    const body = await readResponseBody(response)
    const payload = body.json as { message?: string; error?: string } | null
    throw new ApiError(
      payload?.message ?? payload?.error ?? body.text ?? `A solicitação falhou (${response.status}).`,
      response.status,
    )
  }

  if (!response.headers.get('Content-Type')?.toLowerCase().startsWith('application/pdf')) {
    throw new ApiError('O servidor não retornou um documento PDF.', response.status)
  }

  const blob = await response.blob()
  if (blob.size === 0) throw new ApiError('O documento PDF retornado está vazio.', response.status)
  return blob
}
