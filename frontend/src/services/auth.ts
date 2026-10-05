import type { AuthAuditEvent, AuthUser, LoginChallenge, TemporaryPasswordResponse, UserRole, UserStatus, ProfessionalType } from '../types/auth'
import { clearCsrfToken, loadCsrfToken, request } from './http'

export interface UserInput {
  fullName: string
  email: string
  accessRegistration: string
  role: UserRole
  professionalType: ProfessionalType
  professionalRegistration: string
  professionalRegistrationState: string
}

export interface AdminUserInput extends UserInput {
  status: UserStatus
}

export async function identifyUser(identifier: string): Promise<LoginChallenge> {
  return request('/api/auth/identify', { method: 'POST', body: JSON.stringify({ identifier }) })
}

export async function login(challengeId: string, userId: number, password: string): Promise<AuthUser> {
  const result = await request<{ user: AuthUser }>('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify({ challengeId, userId, password }),
  })
  await loadCsrfToken()
  return result.user
}

export function getCurrentUser(): Promise<AuthUser> {
  return request('/api/auth/me')
}

export async function logout(): Promise<void> {
  try {
    await request<void>('/api/auth/logout', { method: 'POST' })
  } finally {
    clearCsrfToken()
  }
}

export async function changePassword(currentPassword: string, newPassword: string): Promise<AuthUser> {
  const user = await request<AuthUser>('/api/auth/password', {
    method: 'POST',
    body: JSON.stringify({ currentPassword, newPassword }),
  })
  await loadCsrfToken()
  return user
}

export function listUsers(): Promise<AuthUser[]> {
  return request('/api/admin/users')
}

export function createUser(input: UserInput): Promise<TemporaryPasswordResponse> {
  return request('/api/admin/users', { method: 'POST', body: JSON.stringify(input) })
}

export function updateUser(id: number, input: AdminUserInput): Promise<AuthUser> {
  return request(`/api/admin/users/${id}`, { method: 'PUT', body: JSON.stringify(input) })
}

export function resetUserPassword(id: number): Promise<TemporaryPasswordResponse> {
  return request(`/api/admin/users/${id}/reset-password`, { method: 'PATCH' })
}

export function listAuditEvents(): Promise<{ content: AuthAuditEvent[] }> {
  return request('/api/admin/audit?page=0&size=100')
}