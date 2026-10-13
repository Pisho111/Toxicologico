import type { CreateExamInput, CreateRespiratorFitTestInput, ExamRecord } from '../types/exam'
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

export async function createExam(payload: CreateExamInput | CreateRespiratorFitTestInput): Promise<ExamRecord> {
  const endpoint = payload.examType === 'TOXICOLOGICO_URINA'
    ? '/api/exams/toxicological-urine'
    : payload.examType === 'RESPIRATOR_FIT_TEST'
      ? '/api/exams/respirator-fit-test'
      : '/api/exams/breathalyzer'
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

export function prepareExamPdfWindow(): Window | null {
  const popup = window.open('', '_blank')
  if (!popup) return null

  popup.document.title = 'Preparando documento'
  popup.document.body.innerHTML = '<p>Preparando o PDF oficial do exame...</p>'
  return popup
}

export async function openExamPdfForPrint(id: number, popup: Window | null = null): Promise<boolean> {
  const blob = await requestBlob(`/api/exams/${id}/pdf`)
  const objectUrl = URL.createObjectURL(blob)
  const target = popup ?? window.open('', '_blank')

  if (!target) {
    URL.revokeObjectURL(objectUrl)
    return false
  }

  target.location.href = objectUrl
  target.focus()
  window.setTimeout(() => URL.revokeObjectURL(objectUrl), 300000)
  return true
}
