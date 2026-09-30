export type ExaminationType = 'TOXICOLOGICAL_URINE' | 'BREATHALYZER' | 'RESPIRATOR_FIT_TEST';

export type ExaminationMotive = 
  | 'ADMISSIONAL' 
  | 'SORTEIO' 
  | 'ROTINA' 
  | 'SPOT_PARADA' 
  | 'ATIVIDADES_ESPECIAIS' 
  | 'VEICULOS_LEVES_CARRETAS';

export type ExaminationResult = 'APTO' | 'INAPTO';

export type ExaminationStatus = 'DRAFT' | 'FINALIZED' | 'CANCELLED';

export interface ExaminationListItem {
  id: string;
  employeeId: string;
  employeeName: string;
  companyId: string;
  companyName: string;
  technicianId: string;
  technicianName: string;
  type: ExaminationType;
  motive: ExaminationMotive;
  examinationDate: string;
  examinationTime: string;
  result: ExaminationResult;
  status: ExaminationStatus;
  observations: string;
}

export interface ExaminationDetail {
  id: string;
  employeeId: string;
  employeeName: string;
  companyId: string;
  companyName: string;
  technicianId: string;
  technicianName: string;
  type: ExaminationType;
  motive: ExaminationMotive;
  examinationDate: string;
  examinationTime: string;
  result: ExaminationResult;
  status: ExaminationStatus;
  observations: string;
  createdAt: string;
  updatedAt: string;
  finalizedAt: string | null;
  finalizedBy: string | null;
  employeeSnapshot: EmployeeSnapshot;
  technicianSnapshot: TechnicianSnapshot;
  companySnapshot: CompanySnapshot;
}

export interface EmployeeSnapshot {
  fullName: string;
  cpf: string;
  registration: string;
  companyName: string;
  area: string;
  sector: string;
  position: string;
  birthDate: string | null;
  phone: string;
  email: string;
}

export interface TechnicianSnapshot {
  name: string;
  coren: string;
}

export interface CompanySnapshot {
  name: string;
}

// Toxicological Exam
export type ToxicologicalTestResult = 'NEGATIVO' | 'POSITIVO';

export interface ToxicologicalExamData {
  id: string;
  collectorName: string;
  collectorCoren: string;
  collectionDate: string;
  collectionTime: string;
  urineTemperature: string | null;
  medications: string;
  testResult: ToxicologicalTestResult;
  positiveSubstances: string;
  finalResult: ExaminationResult;
  examinerSignature: string;
  signatureDate: string | null;
}

export interface ToxicologicalExamCreate {
  employeeId: string;
  companyId: string;
  technicianId: string;
  motive: ExaminationMotive;
  collectionDate: string;
  collectionTime: string;
  collectorName: string;
  collectorCoren: string;
  urineTemperature: string;
  medications: string;
  testResult: ToxicologicalTestResult;
  positiveSubstances: string;
  finalResult: ExaminationResult;
  examinerSignature: string;
  signatureDate: string;
  consentText?: string;
  employeeFullName?: string;
  employeeBirthDate?: string;
  employeeCompany?: string;
  employeeRegistration?: string;
  employeeContact?: string;
  employeeSignature?: string;
}

export interface ToxicologicalConsent {
  id: string;
  employeeFullName: string;
  employeeBirthDate: string | null;
  employeeCompany: string;
  employeeRegistration: string;
  employeeContact: string;
  consentText: string;
  employeeSignature: string;
  signatureDate: string | null;
}

// Breathalyzer Exam
export interface BreathalyzerExamData {
  id: string;
  examinerName: string;
  examinerCoren: string;
  testDate: string;
  testTime: string;
  deviceNumber: string;
  detectedValue: string;
  testNumber: number;
  occurrences: string;
  finalResult: ExaminationResult;
  examinerSignature: string;
  signatureDate: string | null;
}

export interface BreathalyzerExamCreate {
  employeeId: string;
  companyId: string;
  technicianId: string;
  motive: ExaminationMotive;
  testDate: string;
  testTime: string;
  examinerName: string;
  examinerCoren: string;
  deviceNumber: string;
  detectedValue: string;
  testNumber: number;
  occurrences: string;
  finalResult: ExaminationResult;
  examinerSignature: string;
  signatureDate: string;
  consentText?: string;
  employeeFullName?: string;
  employeeBirthDate?: string;
  employeeCompany?: string;
  employeeRegistration?: string;
  employeeContact?: string;
  employeeSignature?: string;
}

export interface BreathalyzerConsent {
  id: string;
  employeeFullName: string;
  employeeBirthDate: string | null;
  employeeCompany: string;
  employeeRegistration: string;
  employeeContact: string;
  consentText: string;
  employeeSignature: string;
  signatureDate: string | null;
}

// Respirator Fit Test
export type SensitiveTestType = 'FUMOS_IRRITANTES' | 'SACARINA' | 'BITREX' | 'OUTRO';
export type RespiratorType = 'QUARTER_FACE' | 'HALF_FACE' | 'FULL_FACE' | 'NO_MAINTENANCE' | 'PFF1' | 'PFF2' | 'PFF3';
export type RespiratorSize = 'P' | 'M' | 'G' | 'UNICO';
export type VisionCorrection = 'OCULOS' | 'LENTE_CONTATO' | 'NA';
export type SealTestResult = 'SATISFACTORIO' | 'DEFICIENTE' | 'NA';
export type RespiratorTestResult = 'SATISFACTORIO' | 'DEFICIENTE';
export type RespiratorAcceptance = 'APROVADO' | 'REPROVADO';
export type SpirometryResult = 'NORMAL' | 'ANORMAL';
export type MedicalEvaluationResult = 1 | 2 | 3 | 4;

export interface RespiratorFitTestData {
  id: string;
  // Identificação
  employeeName: string;
  employeeR3: string;
  testDate: string;
  extension: string;
  sectorSignal: string;
  function: string;
  // Tipo de teste sensitivo
  sensitiveTestType: SensitiveTestType;
  sensitiveTestOtherDescription: string;
  // Respirador
  respiratorEvaluatedWithoutValve: boolean;
  respiratorModel: string;
  respiratorCa: string;
  // Tipo de respirador
  respiratorType: RespiratorType;
  // Tamanho
  respiratorSize: RespiratorSize;
  // Filtro 1
  filter1Model: string;
  filter1Ca: string;
  filter1IndicatedDate: string | null;
  // Filtro 2
  filter2Model: string;
  filter2Ca: string;
  filter2IndicatedDate: string | null;
  // Número de bombeadas
  pumpCount: number;
  // Correção de visão
  visionCorrection: VisionCorrection;
  // Teste qualitativo de vedação
  positivePressureTest: SealTestResult;
  negativePressureTest: SealTestResult;
  // Resultado do teste
  testResult: RespiratorTestResult;
  // Exercícios
  exercise1NormalBreathing: boolean;
  exercise2DeepBreathing: boolean;
  exercise3HeadSideToSide: boolean;
  exercise4HeadUpDown: boolean;
  exercise5ReadText: boolean;
  exercise6WalkInPlace: boolean;
  exercise7NormalBreathingAgain: boolean;
  // Comentários e agentes de risco
  comments: string;
  riskAgents: string;
  // Uso do respirador
  usageHoursPerDay: number | null;
  usageDaysPerWeek: number | null;
  // Esforço físico
  physicalEffortOver17kg: boolean;
  // Aceitação do respirador pelo empregado
  respiratorAcceptance: RespiratorAcceptance;
  testOperatorName: string;
  testOperatorRegistration: string;
  employeeSignature: string;
  // Adaptação após 7 dias
  adaptationApproved: boolean | null;
  adaptationDate: string | null;
  adaptationSignature: string;
  // Avaliação médica
  medicalFacialDeformities: boolean;
  medicalPulmonaryDiseases: boolean;
  medicalCardiovascularDiseases: boolean;
  medicalNeurologicalDiseases: boolean;
  medicalPsychiatricConditions: boolean;
  medicalOtherConditions: boolean;
  medicalOtherDescription: string;
  // Espirometria
  spirometryPerformed: boolean;
  spirometryDate: string | null;
  spirometryResult: SpirometryResult | null;
  spirometryDescription: string;
  // Resultado da avaliação médica
  medicalEvaluationResult: MedicalEvaluationResult;
  medicalRestrictionType: string;
  nextTestDate: string | null;
  nextSpirometryDate: string | null;
  medicalEvaluationCity: string;
  medicalEvaluationDate: string;
  medicalSignature: string;
}

export interface RespiratorFitTestCreate {
  employeeId: string;
  companyId: string;
  technicianId: string;
  motive: ExaminationMotive;
  testDate: string;
  employeeName: string;
  employeeR3: string;
  extension: string;
  sectorSignal: string;
  function: string;
  sensitiveTestType: SensitiveTestType;
  sensitiveTestOtherDescription: string;
  respiratorEvaluatedWithoutValve: boolean;
  respiratorModel: string;
  respiratorCa: string;
  respiratorType: RespiratorType;
  respiratorSize: RespiratorSize;
  filter1Model: string;
  filter1Ca: string;
  filter1IndicatedDate: string;
  filter2Model: string;
  filter2Ca: string;
  filter2IndicatedDate: string;
  pumpCount: number;
  visionCorrection: VisionCorrection;
  positivePressureTest: SealTestResult;
  negativePressureTest: SealTestResult;
  testResult: RespiratorTestResult;
  exercise1NormalBreathing: boolean;
  exercise2DeepBreathing: boolean;
  exercise3HeadSideToSide: boolean;
  exercise4HeadUpDown: boolean;
  exercise5ReadText: boolean;
  exercise6WalkInPlace: boolean;
  exercise7NormalBreathingAgain: boolean;
  comments: string;
  riskAgents: string;
  usageHoursPerDay: number | null;
  usageDaysPerWeek: number | null;
  physicalEffortOver17kg: boolean;
  respiratorAcceptance: RespiratorAcceptance;
  testOperatorName: string;
  testOperatorRegistration: string;
  employeeSignature: string;
  adaptationApproved: boolean | null;
  adaptationDate: string | null;
  adaptationSignature: string;
  medicalFacialDeformities: boolean;
  medicalPulmonaryDiseases: boolean;
  medicalCardiovascularDiseases: boolean;
  medicalNeurologicalDiseases: boolean;
  medicalPsychiatricConditions: boolean;
  medicalOtherConditions: boolean;
  medicalOtherDescription: string;
  spirometryPerformed: boolean;
  spirometryDate: string | null;
  spirometryResult: SpirometryResult | null;
  spirometryDescription: string;
  medicalEvaluationResult: MedicalEvaluationResult;
  medicalRestrictionType: string;
  nextTestDate: string | null;
  nextSpirometryDate: string | null;
  medicalEvaluationCity: string;
  medicalEvaluationDate: string;
  medicalSignature: string;
}

export interface RespiratorFitTestAdaptation {
  adaptationApproved: boolean;
  adaptationDate: string;
  adaptationSignature: string;
}

export interface RespiratorFitTestMedicalEvaluation {
  medicalFacialDeformities: boolean;
  medicalPulmonaryDiseases: boolean;
  medicalCardiovascularDiseases: boolean;
  medicalNeurologicalDiseases: boolean;
  medicalPsychiatricConditions: boolean;
  medicalOtherConditions: boolean;
  medicalOtherDescription: string;
  spirometryPerformed: boolean;
  spirometryDate: string | null;
  spirometryResult: SpirometryResult | null;
  spirometryDescription: string;
  medicalEvaluationResult: MedicalEvaluationResult;
  medicalRestrictionType: string;
  nextTestDate: string | null;
  nextSpirometryDate: string | null;
  medicalEvaluationCity: string;
  medicalEvaluationDate: string;
  medicalSignature: string;
}