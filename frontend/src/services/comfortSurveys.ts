import type { Employee } from '../types/employee'
import { request, requestBlob } from './http'

export type ProtectorModel = 'THREE_M_PLUG' | 'THREE_M_HELMET_MUFF' | 'MSA_MUFF' | 'THREE_M_HEADSET' | 'MSA_HEADSET'
export type ComfortAnswer = 'COMFORTABLE' | 'REGULAR' | 'UNCOMFORTABLE' | 'VERY_UNCOMFORTABLE'
export type FitAnswer = 'FIRM' | 'LOOSE' | 'TOO_TIGHT' | 'ITCHY_HOT_SWEATY'
export type AllDayAnswer = 'YES' | 'SOMETIMES' | 'NO'
export type HearingAnswer = 'YES_PERFECTLY' | 'SOME_DIFFICULTY' | 'NEED_TO_REMOVE'
export type DiscomfortAnswer = 'NONE' | 'PRESSURE' | 'HEAT_OR_SWEAT' | 'WEIGHT' | 'SIZE_OR_FIT' | 'MOVEMENT' | 'OTHER_PPE' | 'COMMUNICATION' | 'OTHER'

export interface ComfortSurvey {
  id: number
  employeeId: number
  employeeName: string
  employeeRegistration: string
  surveyDate: string
  protectorModel: ProtectorModel
  comfortAnswer: ComfortAnswer
  fitAnswer: FitAnswer
  allDayAnswer: AllDayAnswer
  hearingAnswer: HearingAnswer
  discomfortAnswer: DiscomfortAnswer
  discomfortOther: string | null
  comments: string | null
  responsibleName: string
  createdAt: string
  updatedAt: string
}

export interface ComfortSurveyInput {
  employeeId: number
  surveyDate: string
  protectorModel: ProtectorModel
  comfortAnswer: ComfortAnswer
  fitAnswer: FitAnswer
  allDayAnswer: AllDayAnswer
  hearingAnswer: HearingAnswer
  discomfortAnswer: DiscomfortAnswer
  discomfortOther: string | null
  comments: string | null
}

export interface ComfortSurveyPage {
  content: ComfortSurvey[]
  totalElements: number
  totalPages: number
  number: number
  size: number
}

export async function searchComfortEmployees(query: string): Promise<{ content: Employee[]; totalElements: number }> {
  const params = new URLSearchParams({ query, page: '0', size: '20' })
  const result = await request<{ content: Array<{ id: number; fullName: string; registration: string }>; totalElements: number }>(
    `/api/comfort-surveys/employees?${params}`,
  )
  return {
    totalElements: result.totalElements,
    content: result.content.map((employee) => ({
      id: String(employee.id), fullName: employee.fullName, registration: employee.registration,
      cpf: '', companyId: '', area: null, phone: '', email: '', birthDate: '', position: '', sector: '', active: true,
    })),
  }
}

export function listComfortSurveys(filters: { employeeId?: number; fromDate?: string; toDate?: string; page?: number }): Promise<ComfortSurveyPage> {
  const params = new URLSearchParams({ page: String(filters.page ?? 0), size: '20', sort: 'surveyDate,desc' })
  if (filters.employeeId) params.set('employeeId', String(filters.employeeId))
  if (filters.fromDate) params.set('fromDate', filters.fromDate)
  if (filters.toDate) params.set('toDate', filters.toDate)
  return request(`/api/comfort-surveys?${params}`)
}

export function createComfortSurvey(input: ComfortSurveyInput): Promise<ComfortSurvey> {
  return request('/api/comfort-surveys', { method: 'POST', body: JSON.stringify(input) })
}

export function updateComfortSurvey(id: number, input: ComfortSurveyInput): Promise<ComfortSurvey> {
  return request(`/api/comfort-surveys/${id}`, { method: 'PUT', body: JSON.stringify(input) })
}

export async function downloadComfortSurveyPdf(id: number, employeeName: string): Promise<void> {
  const blob = await requestBlob(`/api/comfort-surveys/${id}/pdf`)
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `pesquisa-conforto-${employeeName.normalize('NFD').replace(/[\u0300-\u036f]/g, '').replace(/[^a-zA-Z0-9]+/g, '-').toLowerCase()}.pdf`
  link.click()
  URL.revokeObjectURL(url)
}