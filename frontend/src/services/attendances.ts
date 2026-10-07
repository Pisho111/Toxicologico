import { request as apiRequest, requestBlob } from './http'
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

export function listAttendances(filters: AttendanceFilters = {}): Promise<Attendance[]> {
  const query = new URLSearchParams()
  Object.entries(filters).forEach(([key, value]) => {
    if (value) query.set(key, value)
  })
  const suffix = query.size ? `/filter?${query.toString()}` : ''
  return apiRequest(`/api/attendances${suffix}`)
}

export function getAttendance(id: number): Promise<Attendance> {
  return apiRequest(`/api/attendances/${id}`)
}

export function createAttendance(input: CreateAttendanceInput): Promise<Attendance> {
  return apiRequest('/api/attendances', { method: 'POST', body: JSON.stringify(input) })
}

export function updateNursingAttendance(id: number, input: NursingAttendancePatch): Promise<Attendance> {
  return apiRequest(`/api/attendances/${id}/nursing`, { method: 'PATCH', body: JSON.stringify(input) })
}

export function updateMedicalAttendance(id: number, input: MedicalAttendancePatch): Promise<Attendance> {
  return apiRequest(`/api/attendances/${id}/medical`, { method: 'PATCH', body: JSON.stringify(input) })
}

export async function downloadAttendancePdf(id: number): Promise<void> {
  const blob = await requestBlob(`/api/attendances/${id}/pdf`)
  const objectUrl = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = objectUrl
  link.download = `atendimento-${id}.pdf`
  document.body.appendChild(link)
  link.click()
  link.remove()
  window.setTimeout(() => URL.revokeObjectURL(objectUrl), 1000)
}
