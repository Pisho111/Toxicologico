export type ExamType = 'TOXICOLOGICO_URINA' | 'ETILOMETRO' | 'RESPIRATOR_FIT_TEST'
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

export type FitTestResult = '' | 'SATISFACTORIO' | 'INSATISFACTORIO'
export type SensitiveTestType = '' | 'FUMOS_IRRITANTES' | 'SACARINA' | 'BITREX' | 'OUTRO'
export type RespiratorTypeOption = 'PELICA_DUPLA' | 'SEMIFILTRANTE' | 'PURIFICADOR_AR_NAO_ELETRICO' | 'AR_MANDADO'
export type RespiratorSizeOption = 'P' | 'M' | 'G' | 'GG'
export type RespiratorAcceptanceOption = 'APROVADO' | 'REPROVADO'
export type VisionCorrectionOption = 'OCULOS' | 'LENTE_DE_CONTATO' | 'NA'
export type SealTestOption = 'SATISFACTORIO' | 'INSATISFACTORIO'

export interface RespiratorFitTestDetails {
  employeeR3?: string
  extension?: string
  sectorSignal?: string
  jobFunction?: string
  sensitiveTestType?: SensitiveTestType
  sensitiveTestOther?: string
  respiratorEvaluatedWithoutValve?: boolean
  respiratorModel?: string
  respiratorCa?: string
  respiratorType?: string
  respiratorSize?: string
  filter1Model?: string
  filter1Ca?: string
  filter1IndicatedDate?: string
  filter2Model?: string
  filter2Ca?: string
  filter2IndicatedDate?: string
  pumpCount?: number
  visionCorrection?: string
  positivePressureTest?: string
  negativePressureTest?: string
  fitTestResult?: FitTestResult
  exercise1NormalBreathing?: boolean
  exercise2DeepBreathing?: boolean
  exercise3HeadSideToSide?: boolean
  exercise4HeadUpDown?: boolean
  exercise5ReadText?: boolean
  exercise6WalkInPlace?: boolean
  exercise7NormalBreathingAgain?: boolean
  comments?: string
  riskAgents?: string
  usageHoursPerDay?: number
  usageDaysPerWeek?: number
  physicalEffortOver17kg?: boolean
  respiratorAcceptance?: string
  testOperatorName?: string
  testOperatorRegistration?: string
  employeeSignature?: string
  adaptationApproved?: boolean | null
  adaptationDate?: string | null
  adaptationSignature?: string
  medicalFacialDeformities?: boolean
  medicalPulmonaryDiseases?: boolean
  medicalCardiovascularDiseases?: boolean
  medicalNeurologicalDiseases?: boolean
  medicalPsychiatricConditions?: boolean
  medicalOtherConditions?: boolean
  medicalOtherDescription?: string
  spirometryPerformed?: boolean
  spirometryDate?: string | null
  spirometryResult?: string | null
  spirometryDescription?: string
  medicalEvaluationResult?: number
  medicalRestrictionType?: string
  nextTestDate?: string | null
  nextSpirometryDate?: string | null
  medicalEvaluationCity?: string
  medicalEvaluationDate?: string | null
  medicalSignature?: string
  nexoResult?: string
}

export interface CreateRespiratorFitTestInput {
  examType: 'RESPIRATOR_FIT_TEST'
  employeeId: string
  employeeName: string
  employeeRegistration: string
  employeeCpf: string
  employeeBirthDate: string | null
  companyId: string
  companyName: string
  area: string | null
  contact: string
  technicianId: string
  technicianName: string
  technicianCoren: string
  reason: string
  testDate: string
  testDateTime: string
  employeeR3: string | null
  extension: string | null
  sectorSignal: string | null
  jobFunction: string | null
  sensitiveTestType: SensitiveTestType
  sensitiveTestOther: string | null
  respiratorEvaluatedWithoutValve: boolean | null
  respiratorModel: string
  respiratorCa: string
  respiratorType: string
  respiratorSize: string
  filter1Model: string | null
  filter1Ca: string | null
  filter1IndicatedDate: string | null
  filter2Model: string | null
  filter2Ca: string | null
  filter2IndicatedDate: string | null
  pumpCount: number | null
  visionCorrection: string
  positivePressureTest: string
  negativePressureTest: string
  fitTestResult: FitTestResult
  exercise1NormalBreathing: boolean | null
  exercise2DeepBreathing: boolean | null
  exercise3HeadSideToSide: boolean | null
  exercise4HeadUpDown: boolean | null
  exercise5ReadText: boolean | null
  exercise6WalkInPlace: boolean | null
  exercise7NormalBreathingAgain: boolean | null
  comments: string | null
  riskAgents: string | null
  usageHoursPerDay: number | null
  usageDaysPerWeek: number | null
  physicalEffortOver17kg: boolean | null
  respiratorAcceptance: string
  testOperatorName: string | null
  testOperatorRegistration: string | null
  employeeSignature: string | null
  adaptationApproved: boolean | null
  adaptationDate: string | null
  adaptationSignature: string | null
  medicalFacialDeformities: boolean | null
  medicalPulmonaryDiseases: boolean | null
  medicalCardiovascularDiseases: boolean | null
  medicalNeurologicalDiseases: boolean | null
  medicalPsychiatricConditions: boolean | null
  medicalOtherConditions: boolean | null
  medicalOtherDescription: string | null
  spirometryPerformed: boolean | null
  spirometryDate: string | null
  spirometryResult: string | null
  spirometryDescription: string | null
  medicalEvaluationResult: number | null
  medicalRestrictionType: string | null
  nextTestDate: string | null
  nextSpirometryDate: string | null
  medicalEvaluationCity: string | null
  medicalEvaluationDate: string | null
  medicalSignature: string | null
}

