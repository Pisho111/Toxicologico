import { useEffect, useState } from 'react'
import { X, Check, Download, Eye, ClipboardList, ShieldCheck, FileText, AlertTriangle } from 'lucide-react'
import type {
  ExaminationDetail,
  ExaminationType,
  ExaminationMotive,
  ExaminationResult,
  ExaminationStatus,
  ToxicologicalExamData,
  ToxicologicalConsent,
  BreathalyzerExamData,
  BreathalyzerConsent,
  RespiratorFitTestData,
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
import {
  getToxicologicalExamData,
  getToxicologicalConsent,
  getBreathalyzerExamData,
  getBreathalyzerConsent,
  getRespiratorFitTestData,
  downloadToxicologicalExamPdf,
  downloadToxicologicalConsentPdf,
  downloadBreathalyzerExamPdf,
  downloadBreathalyzerConsentPdf,
  downloadRespiratorFitTestPdf,
} from '../services/examinations'

interface ExamDetailDialogProps {
  exam: ExaminationDetail
  onClose: () => void
}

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

const STATUS_LABELS: Record<ExaminationStatus, string> = {
  DRAFT: 'Rascunho',
  FINALIZED: 'Finalizado',
  CANCELLED: 'Cancelado',
}

const STATUS_CLASSES: Record<ExaminationStatus, string> = {
  DRAFT: 'status-draft',
  FINALIZED: 'status-finalized',
  CANCELLED: 'status-cancelled',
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

export function ExamDetailDialog({ exam, onClose }: ExamDetailDialogProps) {
  const [toxicologicalData, setToxicologicalData] = useState<ToxicologicalExamData | null>(null)
  const [toxicologicalConsent, setToxicologicalConsent] = useState<ToxicologicalConsent | null>(null)
  const [breathalyzerData, setBreathalyzerData] = useState<BreathalyzerExamData | null>(null)
  const [breathalyzerConsent, setBreathalyzerConsent] = useState<BreathalyzerConsent | null>(null)
  const [respiratorData, setRespiratorData] = useState<RespiratorFitTestData | null>(null)
  const [loading, setLoading] = useState(true)
  const [activeTab, setActiveTab] = useState<'general' | 'specific' | 'consent' | 'snapshots'>('general')
  const [notice, setNotice] = useState('')

  useEffect(() => {
    async function loadData() {
      setLoading(true)
      try {
        if (exam.type === 'TOXICOLOGICAL_URINE') {
          const [data, consent] = await Promise.all([
            getToxicologicalExamData(exam.id),
            getToxicologicalConsent(exam.id).catch(() => null),
          ])
          setToxicologicalData(data)
          setToxicologicalConsent(consent)
        } else if (exam.type === 'BREATHALYZER') {
          const [data, consent] = await Promise.all([
            getBreathalyzerExamData(exam.id),
            getBreathalyzerConsent(exam.id).catch(() => null),
          ])
          setBreathalyzerData(data)
          setBreathalyzerConsent(consent)
        } else {
          const data = await getRespiratorFitTestData(exam.id)
          setRespiratorData(data)
        }
      } catch (error) {
        console.error('Erro ao carregar dados do exame:', error)
        setNotice('Erro ao carregar detalhes do exame')
      } finally {
        setLoading(false)
      }
    }
    loadData()
  }, [exam.id])

  async function handlePdfDownload(type: 'exam' | 'consent') {
    try {
      let blob: Blob
      if (exam.type === 'TOXICOLOGICAL_URINE') {
        blob = type === 'exam'
          ? await downloadToxicologicalExamPdf(exam.id)
          : await downloadToxicologicalConsentPdf(exam.id)
      } else if (exam.type === 'BREATHALYZER') {
        blob = type === 'exam'
          ? await downloadBreathalyzerExamPdf(exam.id)
          : await downloadBreathalyzerConsentPdf(exam.id)
      } else {
        blob = await downloadRespiratorFitTestPdf(exam.id)
      }

      const url = window.URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = `${type === 'exam' ? 'exame' : 'termo-anuencia'}-${exam.id}.pdf`
      document.body.appendChild(a)
      a.click()
      window.URL.revokeObjectURL(url)
      document.body.removeChild(a)
      setNotice('PDF baixado com sucesso')
    } catch (error) {
      console.error('Erro ao baixar PDF:', error)
      setNotice('Erro ao gerar PDF')
    }
  }

  function formatDate(dateStr: string | null | undefined): string {
    if (!dateStr) return '—'
    try {
      return new Date(dateStr + 'T00:00:00').toLocaleDateString('pt-BR')
    } catch {
      return dateStr
    }
  }

  function formatDateTime(dateStr: string | null | undefined): string {
    if (!dateStr) return '—'
    try {
      return new Date(dateStr).toLocaleString('pt-BR')
    } catch {
      return dateStr
    }
  }

  function renderField(label: string, value: string | number | boolean | null | undefined) {
    if (value === null || value === undefined || value === '') return null
    return (
      <div className="detail-field">
        <span className="detail-label">{label}</span>
        <span className="detail-value">{typeof value === 'boolean' ? (value ? 'Sim' : 'Não') : String(value)}</span>
      </div>
    )
  }

  function renderSection(title: string, children: React.ReactNode) {
    return (
      <div className="detail-section">
        <h3>{title}</h3>
        <div className="detail-grid">{children}</div>
      </div>
    )
  }

  if (loading) {
    return (
      <div className="dialog-backdrop" onMouseDown={e => e.target === e.currentTarget && onClose()}>
        <section className="employee-dialog" role="dialog" aria-modal="true" aria-labelledby="dialog-title">
          <header className="dialog-header">
            <div>
              <p className="eyebrow">DETALHES DO EXAME</p>
              <h2 id="dialog-title">Carregando...</h2>
            </div>
          </header>
          <div className="loading-state">Carregando detalhes do exame...</div>
        </section>
      </div>
    )
  }

  const data = toxicologicalData || breathalyzerData || respiratorData
  const consent = toxicologicalConsent || breathalyzerConsent

  return (
    <div className="dialog-backdrop" onMouseDown={e => e.target === e.currentTarget && onClose()}>
      <section className="employee-dialog detail-dialog" role="dialog" aria-modal="true" aria-labelledby="dialog-title" style={{ maxWidth: '900px', maxHeight: '90vh', overflow: 'auto' }}>
        <header className="dialog-header">
          <div>
            <p className="eyebrow">EXAME OCUPACIONAL</p>
            <h2 id="dialog-title">{EXAM_TYPE_LABELS[exam.type]}</h2>
          </div>
          <button className="icon-button" type="button" onClick={onClose} aria-label="Fechar detalhes"><X size={19} /></button>
        </header>

        <div className="dialog-content">
          {/* Tabs */}
          <div className="detail-tabs">
            <button className={`detail-tab ${activeTab === 'general' ? 'active' : ''}`} onClick={() => setActiveTab('general')}>
              <ClipboardList size={16} /> Geral
            </button>
            <button className={`detail-tab ${activeTab === 'specific' ? 'active' : ''}`} onClick={() => setActiveTab('specific')}>
              <FileText size={16} /> Dados Específicos
            </button>
            {consent && (
              <button className={`detail-tab ${activeTab === 'consent' ? 'active' : ''}`} onClick={() => setActiveTab('consent')}>
                <ShieldCheck size={16} /> Termo de Anuência
              </button>
            )}
            <button className={`detail-tab ${activeTab === 'snapshots' ? 'active' : ''}`} onClick={() => setActiveTab('snapshots')}>
              <Eye size={16} /> Snapshots
            </button>
          </div>

          {/* General Tab */}
          {activeTab === 'general' && (
            <div className="tab-content">
              <div className="exam-header-info">
                <div className="exam-status">
                  <span className={`status-badge ${STATUS_CLASSES[exam.status]}`}>{STATUS_LABELS[exam.status]}</span>
                  <span className={`result-badge ${exam.result.toLowerCase()}`}>{RESULT_LABELS[exam.result]}</span>
                </div>
                <div className="exam-type-badge-large">{EXAM_TYPE_LABELS[exam.type]}</div>
              </div>

              {renderSection('Informações Básicas', (
                <>
                  {renderField('ID do Exame', exam.id)}
                  {renderField('Empregado', exam.employeeName)}
                  {renderField('Empresa', exam.companyName)}
                  {renderField('Técnico Responsável', exam.technicianName)}
                  {renderField('Tipo de Exame', EXAM_TYPE_LABELS[exam.type])}
                  {renderField('Motivo', MOTIVE_LABELS[exam.motive])}
                  {renderField('Data do Exame', formatDate(exam.examinationDate))}
                  {renderField('Hora do Exame', exam.examinationTime)}
                  {renderField('Resultado Final', RESULT_LABELS[exam.result])}
                  {renderField('Status', STATUS_LABELS[exam.status])}
                  {renderField('Observações', exam.observations)}
                </>
              ))}

              {renderSection('Auditoria', (
                <>
                  {renderField('Criado em', formatDateTime(exam.createdAt))}
                  {renderField('Atualizado em', formatDateTime(exam.updatedAt))}
                  {renderField('Finalizado em', formatDateTime(exam.finalizedAt))}
                  {renderField('Finalizado por', exam.finalizedBy)}
                </>
              ))}
            </div>
          )}

          {/* Specific Data Tab */}
          {activeTab === 'specific' && data && (
            <div className="tab-content">
              {exam.type === 'TOXICOLOGICAL_URINE' && toxicologicalData && (
                <>
                  {renderSection('Dados do Examinador', (
                    <>
                      {renderField('Nome do examinador', toxicologicalData.collectorName)}
                      {renderField('Registro COREN', toxicologicalData.collectorCoren)}
                    </>
                  ))}
                  {renderSection('Dados da Coleta', (
                    <>
                      {renderField('Data da coleta', formatDate(toxicologicalData.collectionDate))}
                      {renderField('Hora da coleta', toxicologicalData.collectionTime)}
                      {renderField('Temperatura da urina (°C)', toxicologicalData.urineTemperature)}
                      {renderField('Medicamentos que faz uso', toxicologicalData.medications)}
                    </>
                  ))}
                  {renderSection('Resultados', (
                    <>
                      {renderField('Resultado do teste de urina', TOXICOLOGICAL_TEST_RESULT_LABELS[toxicologicalData.testResult as keyof typeof TOXICOLOGICAL_TEST_RESULT_LABELS])}
                      {toxicologicalData.testResult === 'POSITIVO' && renderField('Positivo para (substâncias)', toxicologicalData.positiveSubstances)}
                      {renderField('Resultado final', RESULT_LABELS[toxicologicalData.finalResult])}
                    </>
                  ))}
                  {renderSection('Assinatura', (
                    <>
                      {renderField('Assinatura do examinador', toxicologicalData.examinerSignature)}
                      {renderField('Data da assinatura', formatDate(toxicologicalData.signatureDate))}
                    </>
                  ))}
                </>
              )}

              {exam.type === 'BREATHALYZER' && breathalyzerData && (
                <>
                  {renderSection('Dados do Examinador', (
                    <>
                      {renderField('Nome do examinador', breathalyzerData.examinerName)}
                      {renderField('Registro COREN', breathalyzerData.examinerCoren)}
                    </>
                  ))}
                  {renderSection('Dados do Exame', (
                    <>
                      {renderField('Data da realização', formatDate(breathalyzerData.testDate))}
                      {renderField('Hora da realização', breathalyzerData.testTime)}
                      {renderField('Nº do etilômetro', breathalyzerData.deviceNumber)}
                      {renderField('Valor detectado', `${breathalyzerData.detectedValue} mg/l`)}
                      {renderField('Nº do teste', breathalyzerData.testNumber)}
                      {renderField('Ocorrências', breathalyzerData.occurrences)}
                    </>
                  ))}
                  {renderSection('Resultado', (
                    <>
                      {renderField('Resultado final', RESULT_LABELS[breathalyzerData.finalResult])}
                    </>
                  ))}
                  {renderSection('Assinatura', (
                    <>
                      {renderField('Assinatura do examinador', breathalyzerData.examinerSignature)}
                      {renderField('Data da assinatura', formatDate(breathalyzerData.signatureDate))}
                    </>
                  ))}
                </>
              )}

              {exam.type === 'RESPIRATOR_FIT_TEST' && respiratorData && (
                <>
                  {renderSection('Identificação', (
                    <>
                      {renderField('Nome', respiratorData.employeeName)}
                      {renderField('R3', respiratorData.employeeR3)}
                      {renderField('Data', formatDate(respiratorData.testDate))}
                      {renderField('Ramal', respiratorData.extension)}
                      {renderField('Sinal/Setor', respiratorData.sectorSignal)}
                      {renderField('Função', respiratorData.function)}
                    </>
                  ))}
                  {renderSection('Tipo de Teste Sensitivo', (
                    <>
                      {renderField('Tipo', SENSITIVE_TEST_TYPE_LABELS[respiratorData.sensitiveTestType])}
                      {respiratorData.sensitiveTestType === 'OUTRO' && renderField('Outro(s) - Descrição', respiratorData.sensitiveTestOtherDescription)}
                    </>
                  ))}
                  {renderSection('Respirador', (
                    <>
                      {renderField('Avaliado / Sem válvula de exalação', respiratorData.respiratorEvaluatedWithoutValve)}
                      {renderField('Modelo', respiratorData.respiratorModel)}
                      {renderField('C.A.', respiratorData.respiratorCa)}
                    </>
                  ))}
                  {renderSection('Tipo e Tamanho', (
                    <>
                      {renderField('Tipo', RESPIRATOR_TYPE_LABELS[respiratorData.respiratorType])}
                      {renderField('Tamanho', RESPIRATOR_SIZE_LABELS[respiratorData.respiratorSize])}
                    </>
                  ))}
                  {renderSection('Filtros Utilizados', (
                    <>
                      {renderField('Filtro 1 - Modelo', respiratorData.filter1Model)}
                      {renderField('Filtro 1 - C.A.', respiratorData.filter1Ca)}
                      {renderField('Filtro 1 - Data indicada', formatDate(respiratorData.filter1IndicatedDate))}
                      {renderField('Filtro 2 - Modelo', respiratorData.filter2Model)}
                      {renderField('Filtro 2 - C.A.', respiratorData.filter2Ca)}
                      {renderField('Filtro 2 - Data indicada', formatDate(respiratorData.filter2IndicatedDate))}
                    </>
                  ))}
                  {renderSection('Número de Bombeadas', (
                    <>
                      {renderField('Bombeadas', respiratorData.pumpCount)}
                    </>
                  ))}
                  {renderSection('Correção de Visão', (
                    <>
                      {renderField('Correção', VISION_CORRECTION_LABELS[respiratorData.visionCorrection])}
                    </>
                  ))}
                  {renderSection('Teste Qualitativo de Vedação', (
                    <>
                      {renderField('Teste de pressão positiva', SEAL_TEST_RESULT_LABELS[respiratorData.positivePressureTest])}
                      {renderField('Teste de pressão negativa', SEAL_TEST_RESULT_LABELS[respiratorData.negativePressureTest])}
                    </>
                  ))}
                  {renderSection('Resultado do Teste', (
                    <>
                      {renderField('Resultado', RESPIRATOR_TEST_RESULT_LABELS[respiratorData.testResult])}
                    </>
                  ))}
                  {renderSection('Exercícios do Ensaio', (
                    <>
                      {renderField('1. Respirar normalmente', respiratorData.exercise1NormalBreathing)}
                      {renderField('2. Respirar profundamente', respiratorData.exercise2DeepBreathing)}
                      {renderField('3. Mover a cabeça de um lado para outro', respiratorData.exercise3HeadSideToSide)}
                      {renderField('4. Mover a cabeça para cima e para baixo', respiratorData.exercise4HeadUpDown)}
                      {renderField('5. Ler um texto', respiratorData.exercise5ReadText)}
                      {renderField('6. Circular lentamente no mesmo lugar', respiratorData.exercise6WalkInPlace)}
                      {renderField('7. Respirar normalmente', respiratorData.exercise7NormalBreathingAgain)}
                    </>
                  ))}
                  {renderSection('Comentários e Agentes de Risco', (
                    <>
                      {renderField('Comentários', respiratorData.comments)}
                      {renderField('Agentes de risco', respiratorData.riskAgents)}
                    </>
                  ))}
                  {renderSection('Uso do Respirador', (
                    <>
                      {renderField('Horas por dia', respiratorData.usageHoursPerDay)}
                      {renderField('Dias por semana', respiratorData.usageDaysPerWeek)}
                    </>
                  ))}
                  {renderSection('Esforço Físico', (
                    <>
                      {renderField('Levantamento > 17 kg', respiratorData.physicalEffortOver17kg)}
                    </>
                  ))}
                  {renderSection('Aceitação do Respirador', (
                    <>
                      {renderField('Resultado', RESPIRATOR_ACCEPTANCE_LABELS[respiratorData.respiratorAcceptance])}
                      {renderField('Nome do operador do ensaio', respiratorData.testOperatorName)}
                      {renderField('Matrícula', respiratorData.testOperatorRegistration)}
                      {renderField('Assinatura do empregado', respiratorData.employeeSignature)}
                    </>
                  ))}
                  {respiratorData.adaptationApproved !== null && renderSection('Adaptação Após 7 Dias', (
                    <>
                      {renderField('Resultado', respiratorData.adaptationApproved ? 'Aprovado' : 'Reprovado')}
                      {renderField('Data', formatDate(respiratorData.adaptationDate))}
                      {renderField('Assinatura', respiratorData.adaptationSignature)}
                    </>
                  ))}
                  {renderSection('Avaliação Médica — Condições de Saúde', (
                    <>
                      {renderField('Deformidades faciais', respiratorData.medicalFacialDeformities)}
                      {renderField('Doenças pulmonares', respiratorData.medicalPulmonaryDiseases)}
                      {renderField('Doenças cardiovasculares', respiratorData.medicalCardiovascularDiseases)}
                      {renderField('Doenças neurológicas', respiratorData.medicalNeurologicalDiseases)}
                      {renderField('Alterações psiquiátricas', respiratorData.medicalPsychiatricConditions)}
                      {renderField('Outro(s)', respiratorData.medicalOtherConditions)}
                      {respiratorData.medicalOtherConditions && renderField('Descrição do outro(s)', respiratorData.medicalOtherDescription)}
                    </>
                  ))}
                  {renderSection('Espirometria', (
                    <>
                      {renderField('Realizou espirometria?', respiratorData.spirometryPerformed)}
                      {respiratorData.spirometryPerformed && (
                        <>
                          {renderField('Data', formatDate(respiratorData.spirometryDate))}
                          {renderField('Resultado', respiratorData.spirometryResult ? SPIROMETRY_RESULT_LABELS[respiratorData.spirometryResult] : '—')}
                          {renderField('Descrição', respiratorData.spirometryDescription)}
                        </>
                      )}
                    </>
                  ))}
                  {renderSection('Resultado da Avaliação Médica', (
                    <>
                      {renderField('Resultado', MEDICAL_EVALUATION_RESULT_LABELS[respiratorData.medicalEvaluationResult])}
                      {respiratorData.medicalEvaluationResult === 3 && renderField('Tipo de restrição', respiratorData.medicalRestrictionType)}
                      {renderField('Data do próximo teste', formatDate(respiratorData.nextTestDate))}
                      {renderField('Data da próxima espirometria', formatDate(respiratorData.nextSpirometryDate))}
                      {renderField('Cidade', respiratorData.medicalEvaluationCity)}
                      {renderField('Data da avaliação', formatDate(respiratorData.medicalEvaluationDate))}
                      {renderField('Assinatura/carimbo do médico', respiratorData.medicalSignature)}
                    </>
                  ))}
                </>
              )}
            </div>
          )}

          {/* Consent Tab */}
          {activeTab === 'consent' && consent && (
            <div className="tab-content">
              {renderSection('Identificação do Colaborador/Terceiro', (
                <>
                  {renderField('Nome completo', consent.employeeFullName)}
                  {renderField('Data de nascimento', formatDate(consent.employeeBirthDate))}
                  {renderField('Empresa', consent.employeeCompany)}
                  {renderField('Registro AC', consent.employeeRegistration)}
                  {renderField('Contato', consent.employeeContact)}
                </>
              ))}
              {renderSection('Texto do Termo', (
                <>
                  <div className="consent-text">{consent.consentText}</div>
                </>
              ))}
              {renderSection('Assinatura', (
                <>
                  {renderField('Assinatura do colaborador', consent.employeeSignature)}
                  {renderField('Data da assinatura', formatDate(consent.signatureDate))}
                </>
              ))}
            </div>
          )}

          {/* Snapshots Tab */}
          {activeTab === 'snapshots' && (
            <div className="tab-content">
              {exam.employeeSnapshot && renderSection('Snapshot do Empregado (no momento do exame)', (
                <>
                  {renderField('Nome completo', exam.employeeSnapshot.fullName)}
                  {renderField('CPF', exam.employeeSnapshot.cpf)}
                  {renderField('Matrícula', exam.employeeSnapshot.registration)}
                  {renderField('Empresa', exam.employeeSnapshot.companyName)}
                  {renderField('Área', exam.employeeSnapshot.area)}
                  {renderField('Setor', exam.employeeSnapshot.sector)}
                  {renderField('Função', exam.employeeSnapshot.position)}
                  {renderField('Data de nascimento', formatDate(exam.employeeSnapshot.birthDate))}
                  {renderField('Telefone', exam.employeeSnapshot.phone)}
                  {renderField('E-mail', exam.employeeSnapshot.email)}
                </>
              ))}
              {exam.technicianSnapshot && renderSection('Snapshot do Técnico (no momento do exame)', (
                <>
                  {renderField('Nome', exam.technicianSnapshot.name)}
                  {renderField('COREN', exam.technicianSnapshot.coren)}
                </>
              ))}
              {exam.companySnapshot && renderSection('Snapshot da Empresa (no momento do exame)', (
                <>
                  {renderField('Nome', exam.companySnapshot.name)}
                </>
              ))}
            </div>
          )}

          {/* Actions */}
          <div className="dialog-footer detail-actions">
            {exam.type !== 'RESPIRATOR_FIT_TEST' && (
              <>
                <button className="button button-secondary" type="button" onClick={() => handlePdfDownload('consent')}>
                  <FileText size={16} /> PDF Termo de Anuência
                </button>
                <button className="button button-primary" type="button" onClick={() => handlePdfDownload('exam')}>
                  <Download size={16} /> PDF do Exame
                </button>
              </>
            )}
            {exam.type === 'RESPIRATOR_FIT_TEST' && (
              <button className="button button-primary" type="button" onClick={() => handlePdfDownload('exam')}>
                <Download size={16} /> PDF do Ensaio Completo
              </button>
            )}
            <button className="button button-secondary" type="button" onClick={onClose}>Fechar</button>
          </div>

          {notice && <div className="toast" role="status"><span className="toast-check"><Check size={15} /></span>{notice}<button type="button" onClick={() => setNotice('')} aria-label="Dispensar notificação"><X size={15} /></button></div>}
        </div>
      </section>
    </div>
  )
}