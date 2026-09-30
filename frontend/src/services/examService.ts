import { api } from './api'
import type { CreateExamInput, ExamRecord } from '../types/exam'
import { DEMO_EMPLOYEES } from '../data/employees'
import { TECHNICIANS } from '../data/technicians'

const buildFallbackExams = (): ExamRecord[] => [
  {
    id: 101,
    examType: 'TOXICOLOGICO_URINA',
    employeeId: 'emp-1',
    employeeName: 'Empregado Demonstração 01',
    companyName: 'Aperam South America',
    technicianName: 'Mara',
    reason: 'Admissional',
    status: 'DRAFT',
    finalResult: 'APTO',
    createdAt: new Date().toISOString(),
    updatedAt: new Date().toISOString(),
    performedAt: new Date().toISOString(),
    details: {
      employeeRegistration: 'DEMO-001',
      employeeCpf: '000.000.000-01',
      employeeBirthDate: '1990-01-15',
      area: 'GGS',
      contact: '11 99999-0001',
      technicianCoren: '1172088',
      collectionDate: '2026-09-30',
      collectionTime: '08:30',
      temperatureCelsius: 36.5,
      medications: 'Nenhum',
      urineResult: 'NEGATIVE',
      observation: 'Sem observações',
      examinerSignatureName: 'Mara',
    },
  },
  {
    id: 102,
    examType: 'ETILOMETRO',
    employeeId: 'emp-2',
    employeeName: 'Empregado Demonstração 02',
    companyName: 'Souza Lima',
    technicianName: 'Rodrigo',
    reason: 'Spot/Parada',
    status: 'FINALIZED',
    finalResult: 'INAPTO',
    createdAt: new Date().toISOString(),
    updatedAt: new Date().toISOString(),
    performedAt: new Date().toISOString(),
    details: {
      employeeRegistration: 'DEMO-002',
      employeeCpf: '000.000.000-02',
      employeeBirthDate: '1992-04-17',
      area: 'GSP',
      contact: '11 88888-0002',
      technicianCoren: '13099610',
      examDateTime: '2026-09-30T09:15',
      deviceNumber: 'ET-190',
      detectedValue: '0.29',
      testNumber: '7',
      occurrences: 'Sem ocorrências',
      examinerSignatureName: 'Rodrigo',
    },
  },
]

const fallbackExams = buildFallbackExams()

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
  try {
    const response = await fetch(`${api.baseUrl}/api/exams`, { headers: { 'Content-Type': 'application/json' } })
    if (!response.ok) {
      throw new Error('Backend indisponível')
    }
    const data = await response.json()
    if (!Array.isArray(data)) {
      return fallbackExams
    }
    return data.map(normalizeExam)
  } catch {
    return fallbackExams
  }
}

export async function getExam(id: number): Promise<ExamRecord> {
  try {
    const response = await fetch(`${api.baseUrl}/api/exams/${id}`)
    if (!response.ok) {
      throw new Error('Exam not found')
    }
    const data = await response.json()
    return normalizeExam(data)
  } catch {
    const current = fallbackExams.find((item) => item.id === id)
    if (current) {
      return current
    }
    throw new Error('Exame não encontrado')
  }
}

export async function createExam(payload: CreateExamInput): Promise<ExamRecord> {
  const endpoint = payload.examType === 'TOXICOLOGICO_URINA' ? '/api/exams/toxicological-urine' : '/api/exams/breathalyzer'
  try {
    const response = await fetch(`${api.baseUrl}${endpoint}`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload),
    })
    if (!response.ok) {
      throw new Error('Falha ao criar exame')
    }
    const data = await response.json()
    return normalizeExam(data)
  } catch {
    const createdId = Date.now()
    const created: ExamRecord = {
      id: createdId,
      examType: payload.examType,
      employeeId: payload.employeeId,
      employeeName: payload.employeeName,
      companyName: payload.companyName,
      technicianName: payload.technicianName,
      reason: payload.reason,
      status: 'DRAFT',
      finalResult: payload.finalResult,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString(),
      performedAt: payload.examType === 'TOXICOLOGICO_URINA' ? new Date(`${payload.collectionDate ?? new Date().toISOString().slice(0, 10)}T${payload.collectionTime ?? '08:00'}`).toISOString() : new Date(payload.examDateTime ?? new Date().toISOString()).toISOString(),
      details: {
        employeeRegistration: payload.employeeRegistration,
        employeeCpf: payload.employeeCpf,
        employeeBirthDate: payload.employeeBirthDate,
        area: payload.area,
        contact: payload.contact,
        technicianCoren: payload.technicianCoren,
        collectionDate: payload.collectionDate,
        collectionTime: payload.collectionTime,
        temperatureCelsius: Number(payload.temperatureCelsius ?? 0),
        medications: payload.medications,
        urineResult: payload.urineResult,
        positiveFor: payload.positiveFor,
        observation: payload.observation,
        examinerSignatureName: payload.examinerSignatureName,
        examDateTime: payload.examDateTime,
        deviceNumber: payload.deviceNumber,
        detectedValue: payload.detectedValue,
        testNumber: payload.testNumber,
        occurrences: payload.occurrences,
      },
    }
    fallbackExams.unshift(created)
    return created
  }
}

export async function finalizeExam(id: number): Promise<ExamRecord> {
  try {
    const response = await fetch(`${api.baseUrl}/api/exams/${id}/finalize`, { method: 'POST' })
    if (!response.ok) {
      throw new Error('Falha ao finalizar')
    }
    const data = await response.json()
    return normalizeExam(data)
  } catch {
    const current = fallbackExams.find((item) => item.id === id)
    if (!current) {
      throw new Error('Exame não encontrado para finalizar')
    }
    const updated = { ...current, status: 'FINALIZED' as const, finalResult: current.finalResult }
    const index = fallbackExams.findIndex((item) => item.id === id)
    fallbackExams[index] = updated
    return updated
  }
}

export async function cancelExam(id: number): Promise<ExamRecord> {
  try {
    const response = await fetch(`${api.baseUrl}/api/exams/${id}/cancel`, { method: 'POST' })
    if (!response.ok) {
      throw new Error('Falha ao cancelar')
    }
    const data = await response.json()
    return normalizeExam(data)
  } catch {
    const current = fallbackExams.find((item) => item.id === id)
    if (!current) {
      throw new Error('Exame não encontrado para cancelar')
    }
    const updated = { ...current, status: 'CANCELLED' as const }
    const index = fallbackExams.findIndex((item) => item.id === id)
    fallbackExams[index] = updated
    return updated
  }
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
