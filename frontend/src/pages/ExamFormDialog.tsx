import { useEffect, useState, type FormEvent } from 'react'
import { X, Check, ChevronDown, ClipboardList, ShieldCheck, UsersRound, Building2, UserRoundX, Calendar, Clock, Thermometer, Pill, Wind, AlertTriangle, FileText, Download } from 'lucide-react'
import type {
  ExaminationDetail,
  ExaminationType,
  ExaminationMotive,
  ExaminationResult,
  ToxicologicalExamCreate,
  BreathalyzerExamCreate,
  RespiratorFitTestCreate,
  SensitiveTestType,
  RespiratorType,
  RespiratorSize,
  VisionCorrection,
  SealTestResult,
  RespiratorTestResult,
  RespiratorAcceptance,
  SpirometryResult,
  MedicalEvaluationResult,
} from '../types/examination'
import { Employee } from '../types/employee'
import { TECHNICIANS } from '../data/technicians'
import { COMPANIES } from '../data/companies'
import { createToxicologicalExam, updateToxicologicalExam, createBreathalyzerExam, updateBreathalyzerExam, createRespiratorFitTest, updateRespiratorFitTest } from '../services/examinations'

interface ExamFormDialogProps {
  exam: ExaminationDetail | null
  employees: Employee[]
  onClose: () => void
  onSave: () => void
}

const companiesById = new Map(COMPANIES.map((c) => [c.id, c.name]))
const techniciansById = new Map(TECHNICIANS.map((t) => [t.id, t.name]))

const EXAM_TYPE_LABELS: Record<ExaminationType, string> = {
  TOXICOLOGICAL_URINE: 'Teste Toxicológico (Urina)',
  BREATHALYZER: 'Teste Etilômetro (Bafômetro)',
  RESPIRATOR_FIT_TEST: 'Ensaio de Vedação Qualitativo de EPR',
}

const MOTIVE_LABELS: Record<ExaminationMotive, string> = {
  ADMISSIONAL: 'Admissional',
  SORTEIO: 'Sorteio',
  ROTINA: 'Rotina',
  SPOT_PARADA: 'Spot/Parada',
  ATIVIDADES_ESPECIAIS: 'Atividades Especiais',
  VEICULOS_LEVES_CARRETAS: 'Veículos Leves/Carretas',
}

const RESULT_LABELS: Record<ExaminationResult, string> = {
  APTO: 'Apto',
  INAPTO: 'Inapto',
}

const TOXICOLOGICAL_TEST_RESULT_LABELS = {
  NEGATIVO: 'Negativo',
  POSITIVO: 'Positivo',
}

const SENSITIVE_TEST_TYPE_LABELS: Record<SensitiveTestType, string> = {
  FUMOS_IRRITANTES: 'Fumos irritantes',
  SACARINA: 'Sacarina',
  BITREX: 'Bitrex',
  OUTRO: 'Outro(s)',
}

const RESPIRATOR_TYPE_LABELS: Record<RespiratorType, string> = {
  QUARTER_FACE: '1/4 da face',
  HALF_FACE: 'Meia Face',
  FULL_FACE: 'Face Inteira',
  NO_MAINTENANCE: 'Sem manutenção',
  PFF1: 'PFF1',
  PFF2: 'PFF2',
  PFF3: 'PFF3',
}

const RESPIRATOR_SIZE_LABELS: Record<RespiratorSize, string> = {
  P: 'P',
  M: 'M',
  G: 'G',
  UNICO: 'Tamanho único',
}

const VISION_CORRECTION_LABELS: Record<VisionCorrection, string> = {
  OCULOS: 'Óculos',
  LENTE_CONTATO: 'Lente de contato',
  NA: 'N/A',
}

const SEAL_TEST_RESULT_LABELS: Record<SealTestResult, string> = {
  SATISFACTORIO: 'Satisfatório',
  DEFICIENTE: 'Deficiente',
  NA: 'N/A',
}

const RESPIRATOR_TEST_RESULT_LABELS: Record<RespiratorTestResult, string> = {
  SATISFACTORIO: 'Satisfatório',
  DEFICIENTE: 'Deficiente',
}

const RESPIRATOR_ACCEPTANCE_LABELS: Record<RespiratorAcceptance, string> = {
  APROVADO: 'Aprovado',
  REPROVADO: 'Reprovado',
}

const SPIROMETRY_RESULT_LABELS: Record<SpirometryResult, string> = {
  NORMAL: 'Normal',
  ANORMAL: 'Anormal',
}

const MEDICAL_EVALUATION_RESULT_LABELS: Record<MedicalEvaluationResult, string> = {
  1: 'Empregado está liberado sem restrições ao uso de máscara.',
  2: 'Empregado está liberado para o uso da máscara com restrições à realização de esforços físicos.',
  3: 'O empregado apresenta no momento restrições ao uso da máscara.',
  4: 'O empregado possui contraindicações definitivas para o uso da máscara.',
}

export function ExamFormDialog({ exam, employees, onClose, onSave }: ExamFormDialogProps) {
  const isEditing = exam !== null
  const [activeTab, setActiveTab] = useState<ExaminationType>('TOXICOLOGICAL_URINE')
  const [notice, setNotice] = useState('')
  const [submitting, setSubmitting] = useState(false)

  // Common fields
  const [employeeId, setEmployeeId] = useState('')
  const [companyId, setCompanyId] = useState('')
  const [technicianId, setTechnicianId] = useState('')
  const [motive, setMotive] = useState<ExaminationMotive>('ADMISSIONAL')
  const [examinationDate, setExaminationDate] = useState(new Date().toISOString().split('T')[0])
  const [examinationTime, setExaminationTime] = useState(new Date().toTimeString().slice(0, 5))
  const [result, setResult] = useState<ExaminationResult>('APTO')
  const [observations, setObservations] = useState('')

  // Toxicological fields
  const [collectorName, setCollectorName] = useState('')
  const [collectorCoren, setCollectorCoren] = useState('')
  const [collectionDate, setCollectionDate] = useState(new Date().toISOString().split('T')[0])
  const [collectionTime, setCollectionTime] = useState(new Date().toTimeString().slice(0, 5))
  const [urineTemperature, setUrineTemperature] = useState('')
  const [medications, setMedications] = useState('')
  const [testResult, setTestResult] = useState<'NEGATIVO' | 'POSITIVO'>('NEGATIVO')
  const [positiveSubstances, setPositiveSubstances] = useState('')
  const [examinerSignature, setExaminerSignature] = useState('')
  const [signatureDate, setSignatureDate] = useState(new Date().toISOString().split('T')[0])
  
  // Consent fields
  const [consentText, setConsentText] = useState('')
  const [employeeFullName, setEmployeeFullName] = useState('')
  const [employeeBirthDate, setEmployeeBirthDate] = useState('')
  const [employeeCompany, setEmployeeCompany] = useState('')
  const [employeeRegistration, setEmployeeRegistration] = useState('')
  const [employeeContact, setEmployeeContact] = useState('')
  const [employeeSignature, setEmployeeSignature] = useState('')

  // Breathalyzer fields
  const [examinerName, setExaminerName] = useState('')
  const [examinerCoren, setExaminerCoren] = useState('')
  const [testDate, setTestDate] = useState(new Date().toISOString().split('T')[0])
  const [testTime, setTestTime] = useState(new Date().toTimeString().slice(0, 5))
  const [deviceNumber, setDeviceNumber] = useState('')
  const [detectedValue, setDetectedValue] = useState('')
  const [testNumber, setTestNumber] = useState(1)
  const [occurrences, setOccurrences] = useState('')
  const [breathalyzerExaminerSignature, setBreathalyzerExaminerSignature] = useState('')
  const [breathalyzerSignatureDate, setBreathalyzerSignatureDate] = useState(new Date().toISOString().split('T')[0])
  const [breathalyzerConsentText, setBreathalyzerConsentText] = useState('')
  const [breathalyzerEmployeeFullName, setBreathalyzerEmployeeFullName] = useState('')
  const [breathalyzerEmployeeBirthDate, setBreathalyzerEmployeeBirthDate] = useState('')
  const [breathalyzerEmployeeCompany, setBreathalyzerEmployeeCompany] = useState('')
  const [breathalyzerEmployeeRegistration, setBreathalyzerEmployeeRegistration] = useState('')
  const [breathalyzerEmployeeContact, setBreathalyzerEmployeeContact] = useState('')
  const [breathalyzerEmployeeSignature, setBreathalyzerEmployeeSignature] = useState('')

  // Respirator Fit Test fields
  const [eprEmployeeName, setEprEmployeeName] = useState('')
  const [employeeR3, setEmployeeR3] = useState('')
  const [eprTestDate, setEprTestDate] = useState(new Date().toISOString().split('T')[0])
  const [extension, setExtension] = useState('')
  const [sectorSignal, setSectorSignal] = useState('')
  const [eprFunction, setEprFunction] = useState('')
  const [sensitiveTestType, setSensitiveTestType] = useState<SensitiveTestType>('FUMOS_IRRITANTES')
  const [sensitiveTestOtherDescription, setSensitiveTestOtherDescription] = useState('')
  const [respiratorEvaluatedWithoutValve, setRespiratorEvaluatedWithoutValve] = useState(true)
  const [respiratorModel, setRespiratorModel] = useState('')
  const [respiratorCa, setRespiratorCa] = useState('')
  const [respiratorType, setRespiratorType] = useState<RespiratorType>('HALF_FACE')
  const [respiratorSize, setRespiratorSize] = useState<RespiratorSize>('M')
  const [filter1Model, setFilter1Model] = useState('')
  const [filter1Ca, setFilter1Ca] = useState('')
  const [filter1IndicatedDate, setFilter1IndicatedDate] = useState('')
  const [filter2Model, setFilter2Model] = useState('')
  const [filter2Ca, setFilter2Ca] = useState('')
  const [filter2IndicatedDate, setFilter2IndicatedDate] = useState('')
  const [pumpCount, setPumpCount] = useState(10)
  const [visionCorrection, setVisionCorrection] = useState<VisionCorrection>('NA')
  const [positivePressureTest, setPositivePressureTest] = useState<SealTestResult>('SATISFACTORIO')
  const [negativePressureTest, setNegativePressureTest] = useState<SealTestResult>('SATISFACTORIO')
  const [eprTestResult, setEprTestResult] = useState<RespiratorTestResult>('SATISFACTORIO')
  const [exercise1, setExercise1] = useState(false)
  const [exercise2, setExercise2] = useState(false)
  const [exercise3, setExercise3] = useState(false)
  const [exercise4, setExercise4] = useState(false)
  const [exercise5, setExercise5] = useState(false)
  const [exercise6, setExercise6] = useState(false)
  const [exercise7, setExercise7] = useState(false)
  const [eprComments, setEprComments] = useState('')
  const [riskAgents, setRiskAgents] = useState('')
  const [usageHoursPerDay, setUsageHoursPerDay] = useState('')
  const [usageDaysPerWeek, setUsageDaysPerWeek] = useState('')
  const [physicalEffortOver17kg, setPhysicalEffortOver17kg] = useState(false)
  const [respiratorAcceptance, setRespiratorAcceptance] = useState<RespiratorAcceptance>('APROVADO')
  const [testOperatorName, setTestOperatorName] = useState('')
  const [testOperatorRegistration, setTestOperatorRegistration] = useState('')
  const [eprEmployeeSignature, setEprEmployeeSignature] = useState('')
  const [adaptationApproved, setAdaptationApproved] = useState<boolean | null>(null)
  const [adaptationDate, setAdaptationDate] = useState('')
  const [adaptationSignature, setAdaptationSignature] = useState('')
  const [medicalFacialDeformities, setMedicalFacialDeformities] = useState(false)
  const [medicalPulmonaryDiseases, setMedicalPulmonaryDiseases] = useState(false)
  const [medicalCardiovascularDiseases, setMedicalCardiovascularDiseases] = useState(false)
  const [medicalNeurologicalDiseases, setMedicalNeurologicalDiseases] = useState(false)
  const [medicalPsychiatricConditions, setMedicalPsychiatricConditions] = useState(false)
  const [medicalOtherConditions, setMedicalOtherConditions] = useState(false)
  const [medicalOtherDescription, setMedicalOtherDescription] = useState('')
  const [spirometryPerformed, setSpirometryPerformed] = useState(false)
  const [spirometryDate, setSpirometryDate] = useState('')
  const [spirometryResult, setSpirometryResult] = useState<SpirometryResult | null>(null)
  const [spirometryDescription, setSpirometryDescription] = useState('')
  const [medicalEvaluationResult, setMedicalEvaluationResult] = useState<MedicalEvaluationResult>(1)
  const [medicalRestrictionType, setMedicalRestrictionType] = useState('')
  const [nextTestDate, setNextTestDate] = useState('')
  const [nextSpirometryDate, setNextSpirometryDate] = useState('')
  const [medicalEvaluationCity, setMedicalEvaluationCity] = useState('')
  const [medicalEvaluationDate, setMedicalEvaluationDate] = useState(new Date().toISOString().split('T')[0])
  const [medicalSignature, setMedicalSignature] = useState('')

  useEffect(() => {
    if (exam) {
      setEmployeeId(exam.employeeId)
      setCompanyId(exam.companyId)
      setTechnicianId(exam.technicianId)
      setMotive(exam.motive)
      setExaminationDate(exam.examinationDate)
      setExaminationTime(exam.examinationTime)
      setResult(exam.result)
      setObservations(exam.observations)
      setActiveTab(exam.type)

      // Load specific exam data if available
      // This would be populated from the detail DTO
    } else {
      // Set defaults
      const today = new Date().toISOString().split('T')[0]
      setCollectionDate(today)
      setTestDate(today)
      setEprTestDate(today)
      setSignatureDate(today)
      setBreathalyzerSignatureDate(today)
      setMedicalEvaluationDate(today)
    }
  }, [exam])

  useEffect(() => {
    const selectedEmployee = employees.find(e => e.id === employeeId)
    if (selectedEmployee) {
      setCompanyId(selectedEmployee.companyId)
      setEmployeeFullName(selectedEmployee.fullName)
      setEmployeeRegistration(selectedEmployee.registration)
      setEmployeeCompany(companiesById.get(selectedEmployee.companyId) || '')
      setBreathalyzerEmployeeFullName(selectedEmployee.fullName)
      setBreathalyzerEmployeeRegistration(selectedEmployee.registration)
      setBreathalyzerEmployeeCompany(companiesById.get(selectedEmployee.companyId) || '')
      setEprEmployeeName(selectedEmployee.fullName)
    }
  }, [employeeId])

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    setSubmitting(true)
    try {
      if (activeTab === 'TOXICOLOGICAL_URINE') {
        const data: ToxicologicalExamCreate = {
          employeeId,
          companyId,
          technicianId,
          motive,
          collectionDate,
          collectionTime,
          collectorName,
          collectorCoren,
          urineTemperature,
          medications,
          testResult,
          positiveSubstances: testResult === 'POSITIVO' ? positiveSubstances : '',
          finalResult: result,
          examinerSignature,
          signatureDate,
          consentText: consentText || undefined,
          employeeFullName: employeeFullName || undefined,
          employeeBirthDate: employeeBirthDate || undefined,
          employeeCompany: employeeCompany || undefined,
          employeeRegistration: employeeRegistration || undefined,
          employeeContact: employeeContact || undefined,
          employeeSignature: employeeSignature || undefined,
        }
        if (isEditing && exam) {
          await updateToxicologicalExam(exam.id, data)
        } else {
          await createToxicologicalExam(data)
        }
      } else if (activeTab === 'BREATHALYZER') {
        const data: BreathalyzerExamCreate = {
          employeeId,
          companyId,
          technicianId,
          motive,
          testDate,
          testTime,
          examinerName,
          examinerCoren,
          deviceNumber,
          detectedValue,
          testNumber,
          occurrences,
          finalResult: result,
          examinerSignature: breathalyzerExaminerSignature,
          signatureDate: breathalyzerSignatureDate,
          consentText: breathalyzerConsentText || undefined,
          employeeFullName: breathalyzerEmployeeFullName || undefined,
          employeeBirthDate: breathalyzerEmployeeBirthDate || undefined,
          employeeCompany: breathalyzerEmployeeCompany || undefined,
          employeeRegistration: breathalyzerEmployeeRegistration || undefined,
          employeeContact: breathalyzerEmployeeContact || undefined,
          employeeSignature: breathalyzerEmployeeSignature || undefined,
        }
        if (isEditing && exam) {
          await updateBreathalyzerExam(exam.id, data)
        } else {
          await createBreathalyzerExam(data)
        }
      } else {
        const data: RespiratorFitTestCreate = {
          employeeId,
          companyId,
          technicianId,
          motive,
          testDate: eprTestDate,
          employeeName: eprEmployeeName,
          employeeR3,
          extension,
          sectorSignal,
          function: eprFunction,
          sensitiveTestType,
          sensitiveTestOtherDescription,
          respiratorEvaluatedWithoutValve,
          respiratorModel,
          respiratorCa,
          respiratorType,
          respiratorSize,
          filter1Model,
          filter1Ca,
          filter1IndicatedDate,
          filter2Model,
          filter2Ca,
          filter2IndicatedDate,
          pumpCount,
          visionCorrection,
          positivePressureTest,
          negativePressureTest,
          testResult: eprTestResult,
          exercise1NormalBreathing: exercise1,
          exercise2DeepBreathing: exercise2,
          exercise3HeadSideToSide: exercise3,
          exercise4HeadUpDown: exercise4,
          exercise5ReadText: exercise5,
          exercise6WalkInPlace: exercise6,
          exercise7NormalBreathingAgain: exercise7,
          comments: eprComments,
          riskAgents,
          usageHoursPerDay: usageHoursPerDay ? parseInt(usageHoursPerDay) : null,
          usageDaysPerWeek: usageDaysPerWeek ? parseInt(usageDaysPerWeek) : null,
          physicalEffortOver17kg,
          respiratorAcceptance,
          testOperatorName,
          testOperatorRegistration,
          employeeSignature: eprEmployeeSignature,
          adaptationApproved,
          adaptationDate: adaptationDate || undefined,
          adaptationSignature,
          medicalFacialDeformities,
          medicalPulmonaryDiseases,
          medicalCardiovascularDiseases,
          medicalNeurologicalDiseases,
          medicalPsychiatricConditions,
          medicalOtherConditions,
          medicalOtherDescription,
          spirometryPerformed,
          spirometryDate: spirometryDate || undefined,
          spirometryResult,
          spirometryDescription,
          medicalEvaluationResult,
          medicalRestrictionType,
          nextTestDate: nextTestDate || undefined,
          nextSpirometryDate: nextSpirometryDate || undefined,
          medicalEvaluationCity,
          medicalEvaluationDate,
          medicalSignature,
        }
        if (isEditing && exam) {
          await updateRespiratorFitTest(exam.id, data)
        } else {
          await createRespiratorFitTest(data)
        }
      }
      setNotice('Exame salvo com sucesso!')
      setTimeout(() => {
        onSave()
      }, 1000)
    } catch (error) {
      console.error('Erro ao salvar exame:', error)
      setNotice('Erro ao salvar exame')
    } finally {
      setSubmitting(false)
    }
  }

  const selectedEmployee = employees.find(e => e.id === employeeId)
  const selectedCompany = COMPANIES.find(c => c.id === companyId)
  const selectedTechnician = TECHNICIANS.find(t => t.id === technicianId)

  return (
    <div className="dialog-backdrop" onMouseDown={e => e.target === e.currentTarget && onClose()}>
      <section className="employee-dialog" role="dialog" aria-modal="true" aria-labelledby="dialog-title" style={{ maxWidth: '900px', maxHeight: '90vh', overflow: 'auto' }}>
        <header className="dialog-header">
          <div>
            <p className="eyebrow">CADASTRO DE EXAMES OCUPACIONAIS</p>
            <h2 id="dialog-title">{isEditing ? 'Editar Exame' : 'Novo Exame'}</h2>
          </div>
          <button className="icon-button" type="button" onClick={onClose} aria-label="Fechar formulário"><X size={19} /></button>
        </header>

        <form onSubmit={handleSubmit}>
          {/* Exam Type Tabs */}
          <div className="exam-type-tabs">
            {(['TOXICOLOGICAL_URINE', 'BREATHALYZER', 'RESPIRATOR_FIT_TEST'] as ExaminationType[]).map(type => (
              <button
                key={type}
                type="button"
                className={`exam-type-tab ${activeTab === type ? 'active' : ''}`}
                onClick={() => setActiveTab(type)}
              >
                {EXAM_TYPE_LABELS[type]}
              </button>
            ))}
          </div>

          {/* Common Fields */}
          <div className="form-section">
            <p className="form-section-title">Dados Gerais do Exame</p>
            <div className="form-grid">
              <label className="field field-wide">
                <span>Empregado <b>*</b></span>
                <select required value={employeeId} onChange={e => setEmployeeId(e.target.value)}>
                  <option value="">Selecione um empregado</option>
                  {employees.map(emp => (
                    <option key={emp.id} value={emp.id}>{emp.fullName} ({emp.registration})</option>
                  ))}
                </select>
              </label>
              <label className="field">
                <span>Empresa</span>
                <input value={selectedCompany?.name || ''} readOnly />
              </label>
              <label className="field">
                <span>Técnico/Examinador <b>*</b></span>
                <select required value={technicianId} onChange={e => setTechnicianId(e.target.value)}>
                  <option value="">Selecione um técnico</option>
                  {TECHNICIANS.filter(t => t.active).map(t => (
                    <option key={t.id} value={t.id}>{t.name} - COREN {t.coren}</option>
                  ))}
                </select>
              </label>
              <label className="field">
                <span>Motivo <b>*</b></span>
                <select required value={motive} onChange={e => setMotive(e.target.value as ExaminationMotive)}>
                  {Object.entries(MOTIVE_LABELS).map(([value, label]) => (
                    <option key={value} value={value}>{label}</option>
                  ))}
                </select>
              </label>
              <label className="field">
                <span>Data do Exame <b>*</b></span>
                <input type="date" required value={examinationDate} onChange={e => setExaminationDate(e.target.value)} />
              </label>
              <label className="field">
                <span>Hora do Exame <b>*</b></span>
                <input type="time" required value={examinationTime} onChange={e => setExaminationTime(e.target.value)} />
              </label>
              <label className="field">
                <span>Resultado Final <b>*</b></span>
                <select required value={result} onChange={e => setResult(e.target.value as ExaminationResult)}>
                  <option value="APTO">Apto</option>
                  <option value="INAPTO">Inapto</option>
                </select>
              </label>
              <label className="field field-wide">
                <span>Observações</span>
                <textarea value={observations} onChange={e => setObservations(e.target.value)} rows={2} placeholder="Observações gerais do exame" />
              </label>
            </div>
          </div>

          {/* TOXICOLOGICAL FORM */}
          {activeTab === 'TOXICOLOGICAL_URINE' && (
            <>
              <div className="form-section">
                <p className="form-section-title">Dados do Examinador</p>
                <div className="form-grid">
                  <label className="field field-wide">
                    <span>Nome do examinador <b>*</b></span>
                    <input required value={collectorName} onChange={e => setCollectorName(e.target.value)} placeholder="Nome completo do examinador" />
                  </label>
                  <label className="field">
                    <span>Registro COREN <b>*</b></span>
                    <input required value={collectorCoren} onChange={e => setCollectorCoren(e.target.value)} placeholder="COREN" />
                  </label>
                  <label className="field">
                    <span>Data da coleta <b>*</b></span>
                    <input type="date" required value={collectionDate} onChange={e => setCollectionDate(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Hora da coleta <b>*</b></span>
                    <input type="time" required value={collectionTime} onChange={e => setCollectionTime(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Temperatura da urina (°C)</span>
                    <input type="number" step="0.1" min="30" max="42" value={urineTemperature} onChange={e => setUrineTemperature(e.target.value)} placeholder="Ex: 36.5" />
                  </label>
                  <label className="field field-wide">
                    <span>Medicamentos que faz uso</span>
                    <input value={medications} onChange={e => setMedications(e.target.value)} placeholder="Liste os medicamentos, se houver" />
                  </label>
                </div>
              </div>

              <div className="form-section">
                <p className="form-section-title">Resultado do Teste</p>
                <div className="form-grid">
                  <label className="field">
                    <span>Resultado do teste de urina <b>*</b></span>
                    <select required value={testResult} onChange={e => setTestResult(e.target.value as 'NEGATIVO' | 'POSITIVO')}>
                      <option value="NEGATIVO">Negativo</option>
                      <option value="POSITIVO">Positivo</option>
                    </select>
                  </label>
                  {testResult === 'POSITIVO' && (
                    <label className="field field-wide">
                      <span>Positivo para (substâncias) <b>*</b></span>
                      <input required value={positiveSubstances} onChange={e => setPositiveSubstances(e.target.value)} placeholder="Substâncias detectadas" />
                    </label>
                  )}
                  <label className="field">
                    <span>Assinatura do examinador</span>
                    <input value={examinerSignature} onChange={e => setExaminerSignature(e.target.value)} placeholder="Assinatura (texto ou base64)" />
                  </label>
                  <label className="field">
                    <span>Data da assinatura</span>
                    <input type="date" value={signatureDate} onChange={e => setSignatureDate(e.target.value)} />
                  </label>
                </div>
              </div>

              <div className="form-section">
                <p className="form-section-title">Termo de Anuência (Opcional)</p>
                <div className="form-grid">
                  <label className="field field-wide">
                    <span>Texto do termo de anuência</span>
                    <textarea value={consentText} onChange={e => setConsentText(e.target.value)} rows={3} placeholder="Texto institucional de autorização para coleta de urina..." />
                  </label>
                  <label className="field">
                    <span>Nome completo do colaborador</span>
                    <input value={employeeFullName} onChange={e => setEmployeeFullName(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Data de nascimento</span>
                    <input type="date" value={employeeBirthDate} onChange={e => setEmployeeBirthDate(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Empresa</span>
                    <input value={employeeCompany} onChange={e => setEmployeeCompany(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Registro AC</span>
                    <input value={employeeRegistration} onChange={e => setEmployeeRegistration(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Contato</span>
                    <input value={employeeContact} onChange={e => setEmployeeContact(e.target.value)} placeholder="Telefone ou e-mail" />
                  </label>
                  <label className="field">
                    <span>Assinatura do colaborador</span>
                    <input value={employeeSignature} onChange={e => setEmployeeSignature(e.target.value)} placeholder="Assinatura (texto ou base64)" />
                  </label>
                </div>
              </div>
            </>
          )}

          {/* BREATHALYZER FORM */}
          {activeTab === 'BREATHALYZER' && (
            <>
              <div className="form-section">
                <p className="form-section-title">Dados do Examinador</p>
                <div className="form-grid">
                  <label className="field field-wide">
                    <span>Nome do examinador <b>*</b></span>
                    <input required value={examinerName} onChange={e => setExaminerName(e.target.value)} placeholder="Nome completo do examinador" />
                  </label>
                  <label className="field">
                    <span>Registro COREN <b>*</b></span>
                    <input required value={examinerCoren} onChange={e => setExaminerCoren(e.target.value)} placeholder="COREN" />
                  </label>
                  <label className="field">
                    <span>Data da realização <b>*</b></span>
                    <input type="date" required value={testDate} onChange={e => setTestDate(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Hora da realização <b>*</b></span>
                    <input type="time" required value={testTime} onChange={e => setTestTime(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Nº do etilômetro <b>*</b></span>
                    <input required value={deviceNumber} onChange={e => setDeviceNumber(e.target.value)} placeholder="Número do equipamento" />
                  </label>
                  <label className="field">
                    <span>Valor detectado (mg/l) <b>*</b></span>
                    <input type="number" step="0.001" min="0" required value={detectedValue} onChange={e => setDetectedValue(e.target.value)} placeholder="Ex: 0.000" />
                  </label>
                  <label className="field">
                    <span>Nº do teste <b>*</b></span>
                    <input type="number" min="1" required value={testNumber} onChange={e => setTestNumber(parseInt(e.target.value) || 1)} />
                  </label>
                  <label className="field field-wide">
                    <span>Ocorrências</span>
                    <input value={occurrences} onChange={e => setOccurrences(e.target.value)} placeholder="Ocorrências durante o teste, se houver" />
                  </label>
                </div>
              </div>

              <div className="form-section">
                <p className="form-section-title">Resultado e Assinatura</p>
                <div className="form-grid">
                  <label className="field">
                    <span>Assinatura do examinador</span>
                    <input value={breathalyzerExaminerSignature} onChange={e => setBreathalyzerExaminerSignature(e.target.value)} placeholder="Assinatura (texto ou base64)" />
                  </label>
                  <label className="field">
                    <span>Data da assinatura</span>
                    <input type="date" value={breathalyzerSignatureDate} onChange={e => setBreathalyzerSignatureDate(e.target.value)} />
                  </label>
                </div>
              </div>

              <div className="form-section">
                <p className="form-section-title">Termo de Anuência (Opcional)</p>
                <div className="form-grid">
                  <label className="field field-wide">
                    <span>Texto do termo de anuência</span>
                    <textarea value={breathalyzerConsentText} onChange={e => setBreathalyzerConsentText(e.target.value)} rows={3} placeholder="Texto institucional de autorização para realização do teste de etilômetro..." />
                  </label>
                  <label className="field">
                    <span>Nome completo do colaborador</span>
                    <input value={breathalyzerEmployeeFullName} onChange={e => setBreathalyzerEmployeeFullName(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Data de nascimento</span>
                    <input type="date" value={breathalyzerEmployeeBirthDate} onChange={e => setBreathalyzerEmployeeBirthDate(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Empresa</span>
                    <input value={breathalyzerEmployeeCompany} onChange={e => setBreathalyzerEmployeeCompany(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Registro AC</span>
                    <input value={breathalyzerEmployeeRegistration} onChange={e => setBreathalyzerEmployeeRegistration(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Contato</span>
                    <input value={breathalyzerEmployeeContact} onChange={e => setBreathalyzerEmployeeContact(e.target.value)} placeholder="Telefone ou e-mail" />
                  </label>
                  <label className="field">
                    <span>Assinatura do colaborador</span>
                    <input value={breathalyzerEmployeeSignature} onChange={e => setBreathalyzerEmployeeSignature(e.target.value)} placeholder="Assinatura (texto ou base64)" />
                  </label>
                </div>
              </div>
            </>
          )}

          {/* RESPIRATOR FIT TEST FORM */}
          {activeTab === 'RESPIRATOR_FIT_TEST' && (
            <>
              <div className="form-section">
                <p className="form-section-title">Identificação</p>
                <div className="form-grid">
                  <label className="field field-wide">
                    <span>Nome <b>*</b></span>
                    <input required value={eprEmployeeName} onChange={e => setEprEmployeeName(e.target.value)} placeholder="Nome completo" />
                  </label>
                  <label className="field">
                    <span>R3</span>
                    <input value={employeeR3} onChange={e => setEmployeeR3(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Data <b>*</b></span>
                    <input type="date" required value={eprTestDate} onChange={e => setEprTestDate(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Ramal</span>
                    <input value={extension} onChange={e => setExtension(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Sinal/Setor</span>
                    <input value={sectorSignal} onChange={e => setSectorSignal(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Função</span>
                    <input value={eprFunction} onChange={e => setEprFunction(e.target.value)} />
                  </label>
                </div>
              </div>

              <div className="warning-box">
                <AlertTriangle size={16} /> <strong>Observação:</strong> Não realizar o ensaio se o usuário estiver com pelos faciais (barba/cavanhaque).
              </div>

              <div className="form-section">
                <p className="form-section-title">Tipo de Teste Sensitivo</p>
                <div className="form-grid">
                  <label className="field">
                    <span>Tipo <b>*</b></span>
                    <select required value={sensitiveTestType} onChange={e => setSensitiveTestType(e.target.value as SensitiveTestType)}>
                      {Object.entries(SENSITIVE_TEST_TYPE_LABELS).map(([value, label]) => (
                        <option key={value} value={value}>{label}</option>
                      ))}
                    </select>
                  </label>
                  {sensitiveTestType === 'OUTRO' && (
                    <label className="field field-wide">
                      <span>Outro(s) - Descrição <b>*</b></span>
                      <input required value={sensitiveTestOtherDescription} onChange={e => setSensitiveTestOtherDescription(e.target.value)} placeholder="Descreva o outro tipo de teste" />
                    </label>
                  )}
                </div>
              </div>

              <div className="form-section">
                <p className="form-section-title">Respirador</p>
                <div className="form-grid">
                  <label className="field">
                    <span>Avaliado / Sem válvula de exalação <b>*</b></span>
                    <select required value={String(respiratorEvaluatedWithoutValve)} onChange={e => setRespiratorEvaluatedWithoutValve(e.target.value === 'true')}>
                      <option value="true">Sim</option>
                      <option value="false">Não</option>
                    </select>
                  </label>
                  <label className="field">
                    <span>Modelo <b>*</b></span>
                    <input required value={respiratorModel} onChange={e => setRespiratorModel(e.target.value)} placeholder="Modelo do respirador" />
                  </label>
                  <label className="field">
                    <span>C.A. <b>*</b></span>
                    <input required value={respiratorCa} onChange={e => setRespiratorCa(e.target.value)} placeholder="Certificado de Aprovação" />
                  </label>
                </div>
              </div>

              <div className="form-section">
                <p className="form-section-title">Tipo e Tamanho</p>
                <div className="form-grid">
                  <label className="field">
                    <span>Tipo <b>*</b></span>
                    <select required value={respiratorType} onChange={e => setRespiratorType(e.target.value as RespiratorType)}>
                      {Object.entries(RESPIRATOR_TYPE_LABELS).map(([value, label]) => (
                        <option key={value} value={value}>{label}</option>
                      ))}
                    </select>
                  </label>
                  <label className="field">
                    <span>Tamanho <b>*</b></span>
                    <select required value={respiratorSize} onChange={e => setRespiratorSize(e.target.value as RespiratorSize)}>
                      {Object.entries(RESPIRATOR_SIZE_LABELS).map(([value, label]) => (
                        <option key={value} value={value}>{label}</option>
                      ))}
                    </select>
                  </label>
                </div>
              </div>

              <div className="form-section">
                <p className="form-section-title">Filtros Utilizados</p>
                <div className="form-grid">
                  <label className="field">
                    <span>Filtro 1 - Modelo</span>
                    <input value={filter1Model} onChange={e => setFilter1Model(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Filtro 1 - C.A.</span>
                    <input value={filter1Ca} onChange={e => setFilter1Ca(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Filtro 1 - Data indicada</span>
                    <input type="date" value={filter1IndicatedDate} onChange={e => setFilter1IndicatedDate(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Filtro 2 - Modelo</span>
                    <input value={filter2Model} onChange={e => setFilter2Model(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Filtro 2 - C.A.</span>
                    <input value={filter2Ca} onChange={e => setFilter2Ca(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Filtro 2 - Data indicada</span>
                    <input type="date" value={filter2IndicatedDate} onChange={e => setFilter2IndicatedDate(e.target.value)} />
                  </label>
                </div>
              </div>

              <div className="form-section">
                <p className="form-section-title">Número de Bombeadas</p>
                <div className="form-grid">
                  <label className="field">
                    <span>Bombeadas <b>*</b></span>
                    <select required value={String(pumpCount)} onChange={e => setPumpCount(parseInt(e.target.value))}>
                      <option value="10">10</option>
                      <option value="20">20</option>
                      <option value="30">30</option>
                    </select>
                  </label>
                </div>
              </div>

              <div className="form-section">
                <p className="form-section-title">Correção de Visão</p>
                <div className="form-grid">
                  <label className="field">
                    <span>Correção <b>*</b></span>
                    <select required value={visionCorrection} onChange={e => setVisionCorrection(e.target.value as VisionCorrection)}>
                      {Object.entries(VISION_CORRECTION_LABELS).map(([value, label]) => (
                        <option key={value} value={value}>{label}</option>
                      ))}
                    </select>
                  </label>
                </div>
              </div>

              <div className="form-section">
                <p className="form-section-title">Teste Qualitativo de Vedação da Máscara</p>
                <div className="form-grid">
                  <label className="field">
                    <span>Teste de pressão positiva <b>*</b></span>
                    <select required value={positivePressureTest} onChange={e => setPositivePressureTest(e.target.value as SealTestResult)}>
                      {Object.entries(SEAL_TEST_RESULT_LABELS).map(([value, label]) => (
                        <option key={value} value={value}>{label}</option>
                      ))}
                    </select>
                  </label>
                  <label className="field">
                    <span>Teste de pressão negativa <b>*</b></span>
                    <select required value={negativePressureTest} onChange={e => setNegativePressureTest(e.target.value as SealTestResult)}>
                      {Object.entries(SEAL_TEST_RESULT_LABELS).map(([value, label]) => (
                        <option key={value} value={value}>{label}</option>
                      ))}
                    </select>
                  </label>
                </div>
              </div>

              <div className="form-section">
                <p className="form-section-title">Resultado do Teste</p>
                <div className="form-grid">
                  <label className="field">
                    <span>Resultado <b>*</b></span>
                    <select required value={eprTestResult} onChange={e => setEprTestResult(e.target.value as RespiratorTestResult)}>
                      {Object.entries(RESPIRATOR_TEST_RESULT_LABELS).map(([value, label]) => (
                        <option key={value} value={value}>{label}</option>
                      ))}
                    </select>
                  </label>
                </div>
              </div>

              <div className="form-section">
                <p className="form-section-title">Exercícios do Ensaio</p>
                <div className="exercises-grid">
                  <label className="exercise-item"><input type="checkbox" checked={exercise1} onChange={e => setExercise1(e.target.checked)} /> 1. Respirar normalmente</label>
                  <label className="exercise-item"><input type="checkbox" checked={exercise2} onChange={e => setExercise2(e.target.checked)} /> 2. Respirar profundamente</label>
                  <label className="exercise-item"><input type="checkbox" checked={exercise3} onChange={e => setExercise3(e.target.checked)} /> 3. Mover a cabeça de um lado para outro</label>
                  <label className="exercise-item"><input type="checkbox" checked={exercise4} onChange={e => setExercise4(e.target.checked)} /> 4. Mover a cabeça para cima e para baixo</label>
                  <label className="exercise-item"><input type="checkbox" checked={exercise5} onChange={e => setExercise5(e.target.checked)} /> 5. Ler um texto</label>
                  <label className="exercise-item"><input type="checkbox" checked={exercise6} onChange={e => setExercise6(e.target.checked)} /> 6. Circular lentamente no mesmo lugar</label>
                  <label className="exercise-item"><input type="checkbox" checked={exercise7} onChange={e => setExercise7(e.target.checked)} /> 7. Respirar normalmente</label>
                </div>
              </div>

              <div className="form-section">
                <p className="form-section-title">Comentários e Agentes de Risco</p>
                <div className="form-grid">
                  <label className="field field-wide">
                    <span>Comentários</span>
                    <textarea value={eprComments} onChange={e => setEprComments(e.target.value)} rows={2} />
                  </label>
                  <label className="field field-wide">
                    <span>Agentes de risco que o empregado mencionou estar exposto</span>
                    <textarea value={riskAgents} onChange={e => setRiskAgents(e.target.value)} rows={2} />
                  </label>
                </div>
              </div>

              <div className="form-section">
                <p className="form-section-title">Uso do Respirador</p>
                <div className="form-grid">
                  <label className="field">
                    <span>Horas por dia</span>
                    <input type="number" min="0" max="24" value={usageHoursPerDay} onChange={e => setUsageHoursPerDay(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Dias por semana</span>
                    <input type="number" min="0" max="7" value={usageDaysPerWeek} onChange={e => setUsageDaysPerWeek(e.target.value)} />
                  </label>
                </div>
              </div>

              <div className="form-section">
                <p className="form-section-title">Esforço Físico</p>
                <div className="form-grid">
                  <label className="field field-wide">
                    <span>O empregado realizará esforços físicos de levantamento de pesos maiores que 17 kg durante o uso da máscara?</span>
                    <select value={String(physicalEffortOver17kg)} onChange={e => setPhysicalEffortOver17kg(e.target.value === 'true')}>
                      <option value="false">Não</option>
                      <option value="true">Sim</option>
                    </select>
                  </label>
                </div>
              </div>

              <div className="form-section">
                <p className="form-section-title">Aceitação do Respirador pelo Empregado</p>
                <div className="form-grid">
                  <label className="field">
                    <span>Resultado <b>*</b></span>
                    <select required value={respiratorAcceptance} onChange={e => setRespiratorAcceptance(e.target.value as RespiratorAcceptance)}>
                      {Object.entries(RESPIRATOR_ACCEPTANCE_LABELS).map(([value, label]) => (
                        <option key={value} value={value}>{label}</option>
                      ))}
                    </select>
                  </label>
                  <label className="field">
                    <span>Nome do operador do ensaio</span>
                    <input value={testOperatorName} onChange={e => setTestOperatorName(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Matrícula</span>
                    <input value={testOperatorRegistration} onChange={e => setTestOperatorRegistration(e.target.value)} />
                  </label>
                  <label className="field field-wide">
                    <span>Assinatura do empregado</span>
                    <input value={eprEmployeeSignature} onChange={e => setEprEmployeeSignature(e.target.value)} placeholder="Assinatura (texto ou base64)" />
                  </label>
                </div>
              </div>

              <div className="form-section">
                <p className="form-section-title">Adaptação Após 7 Dias (Opcional - Etapa Posterior)</p>
                <div className="form-grid">
                  <label className="field">
                    <span>Resultado</span>
                    <select value={adaptationApproved === null ? '' : String(adaptationApproved)} onChange={e => setAdaptationApproved(e.target.value === '' ? null : e.target.value === 'true')}>
                      <option value="">Não preenchido</option>
                      <option value="true">Aprovado</option>
                      <option value="false">Reprovado</option>
                    </select>
                  </label>
                  <label className="field">
                    <span>Data</span>
                    <input type="date" value={adaptationDate} onChange={e => setAdaptationDate(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Assinatura</span>
                    <input value={adaptationSignature} onChange={e => setAdaptationSignature(e.target.value)} placeholder="Assinatura (texto ou base64)" />
                  </label>
                </div>
              </div>

              <div className="form-section">
                <p className="form-section-title">Avaliação Médica — Uso de Respiradores</p>
                <div className="form-grid">
                  <label className="field">
                    <span>Deformidades faciais</span>
                    <select value={String(medicalFacialDeformities)} onChange={e => setMedicalFacialDeformities(e.target.value === 'true')}>
                      <option value="false">Não</option>
                      <option value="true">Sim</option>
                    </select>
                  </label>
                  <label className="field">
                    <span>Doenças pulmonares</span>
                    <select value={String(medicalPulmonaryDiseases)} onChange={e => setMedicalPulmonaryDiseases(e.target.value === 'true')}>
                      <option value="false">Não</option>
                      <option value="true">Sim</option>
                    </select>
                  </label>
                  <label className="field">
                    <span>Doenças cardiovasculares</span>
                    <select value={String(medicalCardiovascularDiseases)} onChange={e => setMedicalCardiovascularDiseases(e.target.value === 'true')}>
                      <option value="false">Não</option>
                      <option value="true">Sim</option>
                    </select>
                  </label>
                  <label className="field">
                    <span>Doenças neurológicas</span>
                    <select value={String(medicalNeurologicalDiseases)} onChange={e => setMedicalNeurologicalDiseases(e.target.value === 'true')}>
                      <option value="false">Não</option>
                      <option value="true">Sim</option>
                    </select>
                  </label>
                  <label className="field">
                    <span>Alterações psiquiátricas</span>
                    <select value={String(medicalPsychiatricConditions)} onChange={e => setMedicalPsychiatricConditions(e.target.value === 'true')}>
                      <option value="false">Não</option>
                      <option value="true">Sim</option>
                    </select>
                  </label>
                  <label className="field">
                    <span>Outro(s)</span>
                    <select value={String(medicalOtherConditions)} onChange={e => setMedicalOtherConditions(e.target.value === 'true')}>
                      <option value="false">Não</option>
                      <option value="true">Sim</option>
                    </select>
                  </label>
                  {medicalOtherConditions && (
                    <label className="field field-wide">
                      <span>Descrição do outro(s)</span>
                      <input value={medicalOtherDescription} onChange={e => setMedicalOtherDescription(e.target.value)} />
                    </label>
                  )}
                </div>
              </div>

              <div className="form-section">
                <p className="form-section-title">Espirometria</p>
                <div className="form-grid">
                  <label className="field">
                    <span>Realizou espirometria?</span>
                    <select value={String(spirometryPerformed)} onChange={e => setSpirometryPerformed(e.target.value === 'true')}>
                      <option value="false">Não</option>
                      <option value="true">Sim</option>
                    </select>
                  </label>
                  {spirometryPerformed && (
                    <>
                      <label className="field">
                        <span>Data</span>
                        <input type="date" value={spirometryDate} onChange={e => setSpirometryDate(e.target.value)} />
                      </label>
                      <label className="field">
                        <span>Resultado</span>
                        <select value={spirometryResult || ''} onChange={e => setSpirometryResult(e.target.value as SpirometryResult | null)}>
                          <option value="">Selecione</option>
                          {Object.entries(SPIROMETRY_RESULT_LABELS).map(([value, label]) => (
                            <option key={value} value={value}>{label}</option>
                          ))}
                        </select>
                      </label>
                      <label className="field field-wide">
                        <span>Descrição</span>
                        <input value={spirometryDescription} onChange={e => setSpirometryDescription(e.target.value)} />
                      </label>
                    </>
                  )}
                </div>
              </div>

              <div className="form-section">
                <p className="form-section-title">Resultado da Avaliação Médica</p>
                <div className="form-grid">
                  <label className="field field-wide">
                    <span>Resultado <b>*</b></span>
                    <select required value={String(medicalEvaluationResult)} onChange={e => setMedicalEvaluationResult(parseInt(e.target.value) as MedicalEvaluationResult)}>
                      {Object.entries(MEDICAL_EVALUATION_RESULT_LABELS).map(([value, label]) => (
                        <option key={value} value={value}>{label}</option>
                      ))}
                    </select>
                  </label>
                  {medicalEvaluationResult === 3 && (
                    <label className="field field-wide">
                      <span>Tipo de restrição <b>*</b></span>
                      <input required value={medicalRestrictionType} onChange={e => setMedicalRestrictionType(e.target.value)} placeholder="Descreva o tipo de restrição" />
                    </label>
                  )}
                  <label className="field">
                    <span>Data do próximo teste</span>
                    <input type="date" value={nextTestDate} onChange={e => setNextTestDate(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Data da próxima espirometria</span>
                    <input type="date" value={nextSpirometryDate} onChange={e => setNextSpirometryDate(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Cidade</span>
                    <input value={medicalEvaluationCity} onChange={e => setMedicalEvaluationCity(e.target.value)} />
                  </label>
                  <label className="field">
                    <span>Data <b>*</b></span>
                    <input type="date" required value={medicalEvaluationDate} onChange={e => setMedicalEvaluationDate(e.target.value)} />
                  </label>
                  <label className="field field-wide">
                    <span>Assinatura/carimbo do médico</span>
                    <input value={medicalSignature} onChange={e => setMedicalSignature(e.target.value)} placeholder="Assinatura/carimbo (texto ou base64)" />
                  </label>
                </div>
              </div>
            </>
          )}

          <footer className="dialog-footer">
            <button className="button button-secondary" type="button" onClick={onClose} disabled={submitting}>Cancelar</button>
            <button className="button button-primary" type="submit" disabled={submitting}>
              {submitting ? 'Salvando...' : (isEditing ? 'Salvar alterações' : 'Salvar exame')}
            </button>
          </footer>
        </form>
      </section>
    </div>
  )
}