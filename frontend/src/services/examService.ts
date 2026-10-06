import type { CreateExamInput, ExamRecord } from '../types/exam'
import { DEMO_EMPLOYEES } from '../data/employees'
import { TECHNICIANS } from '../data/technicians'
import { request, requestBlob } from './http'

function normalizeExam(item: any): ExamRecord {
  return {
    id: Number(item.id),
    examType: item.examType ?? 'TOXICOLOGICO_URINA',
    employeeId: item.employeeId ?? '',
    employeeName: item.employeeName ?? '—',
    companyName: item.companyName ?? '—',
    technicianName: item.technicianName ?? '—',
    reason: item.reason ?? '—',
    status: item.status ?? 'DRAFT',
    finalResult: item.finalResult ?? 'APTO',
    createdAt: item.createdAt ?? new Date().toISOString(),
    updatedAt: item.updatedAt ?? new Date().toISOString(),
    performedAt: item.performedAt ?? new Date().toISOString(),
    details: item.details ?? {},
  }
}

export async function listExams(): Promise<ExamRecord[]> {
  const data = await request<unknown>('/api/exams')
  if (!Array.isArray(data)) throw new Error('Resposta inválida ao carregar exames.')
  return data.map(normalizeExam)
}

export async function getExam(id: number): Promise<ExamRecord> {
  return normalizeExam(await request(`/api/exams/${id}`))
}

export async function createExam(payload: CreateExamInput): Promise<ExamRecord> {
  const endpoint = payload.examType === 'TOXICOLOGICO_URINA' ? '/api/exams/toxicological-urine' : '/api/exams/breathalyzer'
  return normalizeExam(await request(endpoint, { method: 'POST', body: JSON.stringify(payload) }))
}

export async function finalizeExam(id: number): Promise<ExamRecord> {
  return normalizeExam(await request(`/api/exams/${id}/finalize`, { method: 'POST' }))
}

export async function cancelExam(id: number): Promise<ExamRecord> {
  return normalizeExam(await request(`/api/exams/${id}/cancel`, { method: 'POST' }))
}

export async function downloadExamPdf(id: number): Promise<void> {
  const blob = await requestBlob(`/api/exams/${id}/pdf`)
  const objectUrl = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = objectUrl
  link.download = `exame-${id}.pdf`
  document.body.appendChild(link)
  link.click()
  link.remove()
  window.setTimeout(() => URL.revokeObjectURL(objectUrl), 1000)
}

export function getEmployeeSearchOptions() {
  return DEMO_EMPLOYEES.map((employee) => ({
    id: employee.id,
    fullName: employee.fullName,
    registration: employee.registration,
    cpf: employee.cpf,
    companyId: employee.companyId,
    companyName: employee.companyId,
    area: employee.area,
    phone: employee.phone,
    birthDate: employee.birthDate,
  }))
}

export function getTechnicianOptions() {
  return TECHNICIANS.map((technician) => ({
    id: technician.id,
    name: technician.name,
    coren: technician.coren,
  }))
}
