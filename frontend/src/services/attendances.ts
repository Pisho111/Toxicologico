import { api } from './api'
import type {
  Attendance,
  AttendanceStatus,
  CreateAttendanceInput,
  MedicalAttendancePatch,
  NursingAttendancePatch,
} from '../types/attendance'

interface AttendanceFilters {
  employeeId?: string
  companyId?: string
  fromDate?: string
  toDate?: string
  status?: AttendanceStatus | ''
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`${api.baseUrl}${path}`, {
    ...init,
    headers: { 'Content-Type': 'application/json', ...init?.headers },
  })
  if (!response.ok) {
    if (response.status === 401 || response.status === 403) {
      throw new Error('Acesso não autorizado. Entre com um perfil de enfermagem ou médico habilitado.')
    }
    const detail = await response.text()
    throw new Error(detail || `Não foi possível concluir a operação (${response.status}).`)
  }
  return response.json() as Promise<T>
}

export function listAttendances(filters: AttendanceFilters = {}): Promise<Attendance[]> {
  const query = new URLSearchParams()
  Object.entries(filters).forEach(([key, value]) => {
    if (value) query.set(key, value)
  })
  const suffix = query.size ? `/filter?${query.toString()}` : ''
  return request(`/api/attendances${suffix}`)
}

export function getAttendance(id: number): Promise<Attendance> {
  return request(`/api/attendances/${id}`)
}

export function createAttendance(input: CreateAttendanceInput): Promise<Attendance> {
  return request('/api/attendances', { method: 'POST', body: JSON.stringify(input) })
}

export function updateNursingAttendance(id: number, input: NursingAttendancePatch): Promise<Attendance> {
  return request(`/api/attendances/${id}/nursing`, { method: 'PATCH', body: JSON.stringify(input) })
}

export function updateMedicalAttendance(id: number, input: MedicalAttendancePatch): Promise<Attendance> {
  return request(`/api/attendances/${id}/medical`, { method: 'PATCH', body: JSON.stringify(input) })
}