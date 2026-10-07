import { request } from './http'

export interface DashboardStats {
  totalExams: number
  draftExams: number
  finalizedExams: number
  cancelledExams: number
  toxicologicalExams: number
  breathalyzerExams: number
  openAttendances: number
  dischargedAttendances: number
  activeEmployees: number
  inactiveEmployees: number
}

export function getDashboardStats(): Promise<DashboardStats> {
  return request('/api/dashboard/stats')
}
