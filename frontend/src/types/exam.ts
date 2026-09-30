export type ExamType = 'TOXICOLOGICO_URINA' | 'ETILOMETRO'
export type ExamStatus = 'DRAFT' | 'FINALIZED' | 'CANCELLED'
export type UrineResult = 'NEGATIVE' | 'POSITIVE'
export type ExamReason = 'Admissional' | 'Sorteio' | 'Rotina' | 'Spot/Parada' | 'Atividades especiais' | 'Veículos leves/Carretas'

export interface ExamDetails {
  employeeRegistration?: string
  employeeCpf?: string
  employeeBirthDate?: string
  area?: string | null
  contact?: string
  technicianCoren?: string
  collectionDate?: string
  collectionTime?: string
  temperatureCelsius?: number
  medications?: string
  urineResult?: UrineResult
  positiveFor?: string
  observation?: string
  examinerSignatureName?: string
  examDateTime?: string
  deviceNumber?: string
  detectedValue?: string
  testNumber?: string
  occurrences?: string
}

export interface ExamRecord {
  id: number
  examType: ExamType
  employeeId: string
  employeeName: string
  companyName: string
  technicianName: string
  reason: string
  status: ExamStatus
  finalResult: string
  createdAt: string
  updatedAt: string
  performedAt: string
  details?: ExamDetails
}

export interface CreateExamInput {
  examType: ExamType
  employeeId: string
  employeeName: string
  employeeRegistration: string
  employeeCpf: string
  employeeBirthDate: string
  companyId: string
  companyName: string
  area: string | null
  contact: string
  technicianId: string
  technicianName: string
  technicianCoren: string
  reason: string
  collectionDate?: string
  collectionTime?: string
  temperatureCelsius?: string
  medications?: string
  urineResult?: UrineResult
  positiveFor?: string
  observation?: string
  finalResult: string
  examinerSignatureName?: string
  examDateTime?: string
  deviceNumber?: string
  detectedValue?: string
  testNumber?: string
  occurrences?: string
}
