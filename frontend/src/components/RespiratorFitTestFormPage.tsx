import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { EmployeeCombobox } from './EmployeeCombobox'
import { createExam, finalizeExam } from '../services/examService'
import { useUnsavedChanges } from '../hooks/useUnsavedChanges'
import { listCompanies } from '../services/companies'
import { listTechnicians } from '../services/technicians'
import type { Company } from '../types/company'
import type { Technician } from '../types/technician'
import type { CreateRespiratorFitTestInput } from '../types/exam'
import type { Employee } from '../types/employee'

const sensitiveTestOptions = [
  { value: 'FUMOS_IRRITANTES', label: 'Fumos irritantes' },
  { value: 'SACARINA', label: 'Sacarina' },
  { value: 'BITREX', label: 'Bitrex' },
  { value: 'OUTRO', label: 'Outro(s)' },
] as const

const respiratorTypeOptions = [
  { value: 'UM_QUARTO_DE_FACE', label: '1/4 da face' },
  { value: 'MEIA_FACE', label: 'Meia Face' },
  { value: 'FACE_INTEIRA', label: 'Face Inteira' },
  { value: 'SEM_MANUTENCAO', label: 'Sem manutenção' },
  { value: 'PFF1', label: 'PFF1' },
  { value: 'PFF2', label: 'PFF2' },
  { value: 'PFF3', label: 'PFF3' },
] as const

const respiratorSizeOptions = [
  { value: 'P', label: 'P' },
  { value: 'M', label: 'M' },
  { value: 'G', label: 'G' },
  { value: 'TAMANHO_UNICO', label: 'Tamanho único' },
] as const

const visionCorrectionOptions = [
  { value: 'OCULOS', label: 'Óculos' },
  { value: 'LENTE_DE_CONTATO', label: 'Lente de Contato' },
  { value: 'NA', label: 'N/A' },
] as const

const sealTestOptions = [
  { value: 'SATISFACTORIO', label: 'Satisfatório' },
  { value: 'INSATISFACTORIO', label: 'Insatisfatório' },
] as const

const respiratorAcceptanceOptions = [
  { value: 'APROVADO', label: 'Aprovado' },
  { value: 'REPROVADO', label: 'Reprovado' },
] as const

const reasonOptions = ['Admissional', 'Periódico', 'Mudança de função', 'Retorno ao trabalho', 'Outro']

const DEFAULT_FORM: Omit<CreateRespiratorFitTestInput, 'examType' | 'employeeId' | 'employeeName' | 'employeeRegistration' | 'employeeCpf' | 'employeeBirthDate' | 'companyId' | 'companyName' | 'area' | 'contact' | 'technicianId' | 'technicianName' | 'technicianCoren'> = {
  reason: '',
  testDate: '',
  testDateTime: '',
  employeeR3: null,
  extension: null,
  sectorSignal: null,
  jobFunction: null,
  sensitiveTestType: '',
  sensitiveTestOther: null,
  respiratorEvaluatedWithoutValve: null,
  respiratorModel: '',
  respiratorCa: '',
  respiratorType: '',
  respiratorSize: '',
  filter1Model: null,
  filter1Ca: null,
  filter1IndicatedDate: null,
  filter2Model: null,
  filter2Ca: null,
  filter2IndicatedDate: null,
  pumpCount: null,
  visionCorrection: '',
  positivePressureTest: '',
  negativePressureTest: '',
  fitTestResult: '',
  exercise1NormalBreathing: null,
  exercise2DeepBreathing: null,
  exercise3HeadSideToSide: null,
  exercise4HeadUpDown: null,
  exercise5ReadText: null,
  exercise6WalkInPlace: null,
  exercise7NormalBreathingAgain: null,
  comments: null,
  riskAgents: null,
  usageHoursPerDay: null,
  usageDaysPerWeek: null,
  physicalEffortOver17kg: null,
  respiratorAcceptance: '',
  testOperatorName: null,
  testOperatorRegistration: null,
  employeeSignature: null,
  adaptationApproved: null,
  adaptationDate: null,
  adaptationSignature: null,
  medicalFacialDeformities: null,
  medicalPulmonaryDiseases: null,
  medicalCardiovascularDiseases: null,
  medicalNeurologicalDiseases: null,
  medicalPsychiatricConditions: null,
  medicalOtherConditions: null,
  medicalOtherDescription: null,
  spirometryPerformed: null,
  spirometryDate: null,
  spirometryResult: null,
  spirometryDescription: null,
  medicalEvaluationResult: null,
  medicalRestrictionType: null,
  nextTestDate: null,
  nextSpirometryDate: null,
  medicalEvaluationCity: null,
  medicalEvaluationDate: null,
  medicalSignature: null,
}

export function RespiratorFitTestFormPage() {
  const navigate = useNavigate()
  const [employee, setEmployee] = useState<Employee | null>(null)
  const [technician, setTechnician] = useState('')
  const [form, setForm] = useState(DEFAULT_FORM)
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)
  const [copyMessage, setCopyMessage] = useState('')
  const [dirty, setDirty] = useState(false)
  const [companies, setCompanies] = useState<Company[]>([])
  const [technicians, setTechnicians] = useState<Technician[]>([])
  const [loadError, setLoadError] = useState('')

  useEffect(() => {
    let cancelled = false
    void (async () => {
      try {
        const [loadedCompanies, loadedTechnicians] = await Promise.all([listCompanies(), listTechnicians()])
        if (cancelled) return
        setCompanies(loadedCompanies)
        setTechnicians(loadedTechnicians)
        const first = loadedTechnicians[0]
        if (first) setTechnician(first.id)
      } catch (error) {
        if (!cancelled) setLoadError(error instanceof Error ? error.message : 'Não foi possível carregar dados de apoio.')
      }
    })()
    return () => { cancelled = true }
  }, [])

  function updateField<K extends keyof typeof form>(key: K, value: (typeof form)[K]) {
    setDirty(true)
    setForm((current) => ({ ...current, [key]: value }))
  }

  async function copyNexoResult() {
    try {
      await navigator.clipboard.writeText(buildNexoPreview(form))
      setCopyMessage('Texto copiado para a área de transferência.')
    } catch {
      setCopyMessage('Não foi possível copiar automaticamente. Selecione o texto para copiar.')
    }
  }

  useUnsavedChanges(dirty)

  async function submit(mode: 'draft' | 'finalized') {
    setError('')
    if (!employee) {
      setError('Selecione o empregado antes de continuar.')
      return
    }
    if (!form.respiratorModel.trim() || !form.respiratorCa.trim()) {
      setError('Informe o modelo e o C.A. do respirador.')
      return
    }
    const chosen = technicians.find((tech) => tech.id === technician)
    if (!chosen) {
      setError('Selecione o examinador responsável.')
      return
    }

    const payload: CreateRespiratorFitTestInput = {
      ...form,
      examType: 'RESPIRATOR_FIT_TEST',
      employeeId: employee.id,
      employeeName: employee.fullName,
      employeeRegistration: employee.registration,
      employeeCpf: employee.cpf,
      employeeBirthDate: employee.birthDate || null,
      companyId: employee.companyId,
      companyName: companies.find((company) => company.id === employee.companyId)?.name ?? 'Empresa não informada',
      area: employee.area,
      contact: employee.phone || '',
      technicianId: chosen.id,
      technicianName: chosen.name,
      technicianCoren: chosen.coren,
      sensitiveTestOther: form.sensitiveTestType === 'OUTRO' ? form.sensitiveTestOther : null,
    }

    setSaving(true)
    try {
      const created = await createExam(payload)
      const finalExam = mode === 'finalized' ? await finalizeExam(created.id) : created
      setDirty(false)
      navigate(`/exames/${finalExam.id}`)
    } catch (submitError) {
      setError(submitError instanceof Error ? submitError.message : 'Não foi possível salvar o ensaio.')
    } finally {
      setSaving(false)
    }
  }

  return (
    <section className="page-content exam-form-page">
      <div className="page-heading">
        <div>
          <div className="eyebrow page-eyebrow">EPR</div>
          <h1>Ensaio de Vedação Qualitativo de EPR</h1>
          <p>Formulário operacional completo do ensaio, com avaliação médica e resultado para o Nexo.</p>
        </div>
        <button type="button" className="button button-secondary" onClick={() => navigate('/exames')}>Voltar</button>
      </div>

      {loadError && <div className="error-banner" role="alert">{loadError}</div>}
      {error && <div className="error-banner" role="alert">{error}</div>}

      <div className="exam-form-card">
        <div className="form-section-block">
          <h3>1. Identificação</h3>
          <EmployeeCombobox
            selected={employee}
            onSelect={(next) => {
              setDirty(true)
              setEmployee(next)
              setForm((current) => ({
                ...current,
                sectorSignal: current.sectorSignal?.trim() ? current.sectorSignal : (next.sector || next.area || null),
                jobFunction: current.jobFunction?.trim() ? current.jobFunction : (next.position || null),
              }))
            }}
            onClear={() => { setDirty(true); setEmployee(null) }}
            label="Empregado"
            hint="busca por nome, matrícula ou CPF"
          />
          <div className="form-grid">
            <label className="field"><span>R3 / Matrícula do respirador</span><input value={form.employeeR3 ?? ''} onChange={(e) => updateField('employeeR3', e.target.value || null)} /></label>
            <label className="field"><span>Extensão</span><input value={form.extension ?? ''} onChange={(e) => updateField('extension', e.target.value || null)} /></label>
            <label className="field"><span>Setor / Sinal</span><input value={form.sectorSignal ?? ''} onChange={(e) => updateField('sectorSignal', e.target.value || null)} /></label>
            <label className="field"><span>Função</span><input value={form.jobFunction ?? ''} onChange={(e) => updateField('jobFunction', e.target.value || null)} /></label>
            <label className="field"><span>Data do teste</span><input type="date" value={form.testDate} onChange={(e) => updateField('testDate', e.target.value)} /></label>
            <label className="field"><span>Data e hora</span><input type="datetime-local" value={form.testDateTime} onChange={(e) => updateField('testDateTime', e.target.value)} /></label>
            <label className="field field-full"><span>Motivo</span>
              <select value={form.reason} onChange={(e) => updateField('reason', e.target.value)}>
                <option value="">Selecione</option>
                {reasonOptions.map((reason) => <option key={reason} value={reason}>{reason}</option>)}
              </select>
            </label>
            <label className="field field-full"><span>Examinador responsável</span>
              <select value={technician} onChange={(e) => { setDirty(true); setTechnician(e.target.value) }}>
                {technicians.map((tech) => <option key={tech.id} value={tech.id}>{tech.name} — COREN {tech.coren}</option>)}
              </select>
            </label>
          </div>
        </div>

        <div className="form-section-block">
          <h3>2. Teste sensitivo</h3>
          <div className="form-grid">
            <label className="field"><span>Tipo</span>
              <select value={form.sensitiveTestType} onChange={(e) => updateField('sensitiveTestType', e.target.value as typeof form.sensitiveTestType)}>
                <option value="">Não informado</option>
                {sensitiveTestOptions.map((option) => <option key={option.value} value={option.value}>{option.label}</option>)}
              </select>
            </label>
            {form.sensitiveTestType === 'OUTRO' && (
              <label className="field"><span>Descreva o agente</span><input value={form.sensitiveTestOther ?? ''} onChange={(e) => updateField('sensitiveTestOther', e.target.value || null)} /></label>
            )}
          </div>
        </div>

        <div className="form-section-block">
          <h3>3. Respirador</h3>
          <div className="form-grid">
            <BooleanChoice label="Válvula de exalação" value={form.respiratorEvaluatedWithoutValve} onChange={(value) => updateField('respiratorEvaluatedWithoutValve', value)} yesLabel="Sem válvula" noLabel="Valvulado" />
            <label className="field"><span>Modelo</span><input required value={form.respiratorModel} onChange={(e) => updateField('respiratorModel', e.target.value)} placeholder="Modelo registrado no EPR" /></label>
            <label className="field"><span>C.A.</span><input required value={form.respiratorCa} onChange={(e) => updateField('respiratorCa', e.target.value)} placeholder="C.A. 12345" /></label>
            <label className="field"><span>Tipo</span>
              <select value={form.respiratorType} onChange={(e) => updateField('respiratorType', e.target.value)}>
                <option value="">Não informado</option>
                {respiratorTypeOptions.map((option) => <option key={option.value} value={option.value}>{option.label}</option>)}
              </select>
            </label>
            <label className="field"><span>Tamanho</span>
              <select value={form.respiratorSize} onChange={(e) => updateField('respiratorSize', e.target.value)}>
                <option value="">Não informado</option>
                {respiratorSizeOptions.map((option) => <option key={option.value} value={option.value}>{option.label}</option>)}
              </select>
            </label>
          </div>
          <div className="form-grid">
            <label className="field"><span>Filtro 1 – Modelo</span><input value={form.filter1Model ?? ''} onChange={(e) => updateField('filter1Model', e.target.value || null)} /></label>
            <label className="field"><span>Filtro 1 – C.A.</span><input value={form.filter1Ca ?? ''} onChange={(e) => updateField('filter1Ca', e.target.value || null)} /></label>
            <label className="field"><span>Filtro 1 – Data indicada</span><input type="date" value={form.filter1IndicatedDate ?? ''} onChange={(e) => updateField('filter1IndicatedDate', e.target.value || null)} /></label>
            <label className="field"><span>Filtro 2 – Modelo</span><input value={form.filter2Model ?? ''} onChange={(e) => updateField('filter2Model', e.target.value || null)} /></label>
            <label className="field"><span>Filtro 2 – C.A.</span><input value={form.filter2Ca ?? ''} onChange={(e) => updateField('filter2Ca', e.target.value || null)} /></label>
            <label className="field"><span>Filtro 2 – Data indicada</span><input type="date" value={form.filter2IndicatedDate ?? ''} onChange={(e) => updateField('filter2IndicatedDate', e.target.value || null)} /></label>
          </div>
        </div>

        <div className="form-section-block">
          <h3>4. Execução do ensaio</h3>
          <div className="form-grid">
            <label className="field"><span>Número de bombeadas</span>
              <select value={form.pumpCount ?? ''} onChange={(e) => updateField('pumpCount', e.target.value ? Number(e.target.value) : null)}>
                <option value="">Não informado</option>
                <option value="10">10</option>
                <option value="20">20</option>
                <option value="30">30</option>
              </select>
            </label>
            <label className="field"><span>Correção de visão</span>
              <select value={form.visionCorrection} onChange={(e) => updateField('visionCorrection', e.target.value)}>
                <option value="">Não informado</option>
                {visionCorrectionOptions.map((option) => <option key={option.value} value={option.value}>{option.label}</option>)}
              </select>
            </label>
            <label className="field"><span>Teste de pressão positiva</span>
              <select value={form.positivePressureTest} onChange={(e) => updateField('positivePressureTest', e.target.value)}>
                <option value="">Não informado</option>
                {sealTestOptions.map((option) => <option key={option.value} value={option.value}>{option.label}</option>)}
              </select>
            </label>
            <label className="field"><span>Teste de pressão negativa</span>
              <select value={form.negativePressureTest} onChange={(e) => updateField('negativePressureTest', e.target.value)}>
                <option value="">Não informado</option>
                {sealTestOptions.map((option) => <option key={option.value} value={option.value}>{option.label}</option>)}
              </select>
            </label>
            <label className="field"><span>Resultado do ensaio</span>
              <select value={form.fitTestResult} onChange={(e) => updateField('fitTestResult', e.target.value as typeof form.fitTestResult)}>
                <option value="">Não informado</option>
                {sealTestOptions.map((option) => <option key={option.value} value={option.value}>{option.label}</option>)}
              </select>
            </label>
          </div>

          <p className="field-label" style={{ marginTop: 12 }}>Exercícios realizados</p>
          <div className="form-grid">
            {([
              ['exercise1NormalBreathing', '1. Respiração normal'],
              ['exercise2DeepBreathing', '2. Respiração profunda'],
              ['exercise3HeadSideToSide', '3. Girar a cabeça (lados)'],
              ['exercise4HeadUpDown', '4. Cabeça para cima/baixo'],
              ['exercise5ReadText', '5. Leitura de texto'],
              ['exercise6WalkInPlace', '6. Caminhar no lugar'],
              ['exercise7NormalBreathingAgain', '7. Respiração normal (repetida)'],
            ] as const).map(([key, label]) => (
              <BooleanChoice key={key} label={label} value={form[key]} onChange={(value) => updateField(key, value)} />
            ))}
          </div>
        </div>

        <div className="form-section-block">
          <h3>5. Uso, agentes de risco e comentários</h3>
          <div className="form-grid">
            <label className="field"><span>Horas por dia</span><input type="number" min={0} value={form.usageHoursPerDay ?? ''} onChange={(e) => updateField('usageHoursPerDay', e.target.value ? Number(e.target.value) : null)} /></label>
            <label className="field"><span>Dias por semana</span><input type="number" min={0} max={7} value={form.usageDaysPerWeek ?? ''} onChange={(e) => updateField('usageDaysPerWeek', e.target.value ? Number(e.target.value) : null)} /></label>
            <BooleanChoice label="Esforço físico acima de 17 kg" value={form.physicalEffortOver17kg} onChange={(value) => updateField('physicalEffortOver17kg', value)} />
            <label className="field field-full"><span>Agentes de risco</span><textarea rows={2} value={form.riskAgents ?? ''} onChange={(e) => updateField('riskAgents', e.target.value || null)} /></label>
            <label className="field field-full"><span>Comentários</span><textarea rows={3} value={form.comments ?? ''} onChange={(e) => updateField('comments', e.target.value || null)} /></label>
          </div>
        </div>

        <div className="form-section-block">
          <h3>6. Aceitação, operador e assinatura</h3>
          <div className="form-grid">
            <label className="field"><span>Aceitação do respirador</span>
              <select value={form.respiratorAcceptance} onChange={(e) => updateField('respiratorAcceptance', e.target.value)}>
                <option value="">Não informado</option>
                {respiratorAcceptanceOptions.map((option) => <option key={option.value} value={option.value}>{option.label}</option>)}
              </select>
            </label>
            <label className="field"><span>Nome do operador do teste</span><input value={form.testOperatorName ?? ''} onChange={(e) => updateField('testOperatorName', e.target.value || null)} /></label>
            <label className="field"><span>Matrícula do operador</span><input value={form.testOperatorRegistration ?? ''} onChange={(e) => updateField('testOperatorRegistration', e.target.value || null)} /></label>
            <label className="field"><span>Assinatura do empregado (nome)</span><input value={form.employeeSignature ?? ''} onChange={(e) => updateField('employeeSignature', e.target.value || null)} /></label>
          </div>
          <div className="form-grid">
            <BooleanChoice label="Adaptação após 7 dias" value={form.adaptationApproved} onChange={(value) => updateField('adaptationApproved', value)} yesLabel="Aprovada" noLabel="Reprovada" />
            <label className="field"><span>Data da adaptação</span><input type="date" value={form.adaptationDate ?? ''} onChange={(e) => updateField('adaptationDate', e.target.value || null)} /></label>
            <label className="field"><span>Assinatura da adaptação</span><input value={form.adaptationSignature ?? ''} onChange={(e) => updateField('adaptationSignature', e.target.value || null)} /></label>
          </div>
        </div>

        <div className="form-section-block">
          <h3>7. Avaliação médica</h3>
          <div className="form-grid">
            {([
              ['medicalFacialDeformities', 'Deformidades faciais'],
              ['medicalPulmonaryDiseases', 'Doenças pulmonares'],
              ['medicalCardiovascularDiseases', 'Doenças cardiovasculares'],
              ['medicalNeurologicalDiseases', 'Doenças neurológicas'],
              ['medicalPsychiatricConditions', 'Condições psiquiátricas'],
              ['medicalOtherConditions', 'Outras condições'],
            ] as const).map(([key, label]) => (
              <BooleanChoice key={key} label={label} value={form[key]} onChange={(value) => updateField(key, value)} />
            ))}
            <label className="field field-full"><span>Descrição de outras condições</span><input value={form.medicalOtherDescription ?? ''} onChange={(e) => updateField('medicalOtherDescription', e.target.value || null)} /></label>
            <BooleanChoice label="Espirometria realizada" value={form.spirometryPerformed} onChange={(value) => updateField('spirometryPerformed', value)} />
            <label className="field"><span>Data da espirometria</span><input type="date" value={form.spirometryDate ?? ''} onChange={(e) => updateField('spirometryDate', e.target.value || null)} /></label>
            <label className="field"><span>Resultado da espirometria</span>
              <select value={form.spirometryResult ?? ''} onChange={(e) => updateField('spirometryResult', e.target.value || null)}>
                <option value="">Não aplicável</option>
                <option value="NORMAL">NORMAL</option>
                <option value="ANORMAL">ANORMAL</option>
              </select>
            </label>
            <label className="field field-full"><span>Descrição da espirometria</span><textarea rows={2} value={form.spirometryDescription ?? ''} onChange={(e) => updateField('spirometryDescription', e.target.value || null)} /></label>
            <label className="field"><span>Resultado da avaliação médica</span>
              <select value={form.medicalEvaluationResult ?? ''} onChange={(e) => updateField('medicalEvaluationResult', e.target.value ? Number(e.target.value) : null)}>
                <option value="">Não informado</option>
                <option value="1">Liberado sem restrições ao uso de máscara</option>
                <option value="2">Liberado com restrições a esforços físicos</option>
                <option value="3">Apresenta restrições ao uso da máscara</option>
                <option value="4">Possui contraindicações definitivas para uso da máscara</option>
              </select>
            </label>
            <label className="field"><span>Tipo de restrição</span><input value={form.medicalRestrictionType ?? ''} onChange={(e) => updateField('medicalRestrictionType', e.target.value || null)} /></label>
            <label className="field"><span>Próximo teste</span><input type="date" value={form.nextTestDate ?? ''} onChange={(e) => updateField('nextTestDate', e.target.value || null)} /></label>
            <label className="field"><span>Próxima espirometria</span><input type="date" value={form.nextSpirometryDate ?? ''} onChange={(e) => updateField('nextSpirometryDate', e.target.value || null)} /></label>
            <label className="field"><span>Cidade da avaliação</span><input value={form.medicalEvaluationCity ?? ''} onChange={(e) => updateField('medicalEvaluationCity', e.target.value || null)} /></label>
            <label className="field"><span>Data da avaliação</span><input type="date" value={form.medicalEvaluationDate ?? ''} onChange={(e) => updateField('medicalEvaluationDate', e.target.value || null)} /></label>
            <label className="field field-full"><span>Assinatura / carimbo do médico (nome)</span><input value={form.medicalSignature ?? ''} onChange={(e) => updateField('medicalSignature', e.target.value || null)} /></label>
          </div>
        </div>

        <div className="nexo-preview">
          <span className="field-label">Resultado para colagem no Nexo (gerado automaticamente)</span>
          <pre>{buildNexoPreview(form)}</pre>
          <button type="button" className="button button-secondary" onClick={() => void copyNexoResult()}>Copiar resultado</button>
          {copyMessage && <p className="field-label">{copyMessage}</p>}
        </div>

        <div className="exam-form-actions">
          <button type="button" className="button button-secondary" onClick={() => navigate('/exames')}>Cancelar</button>
          <button type="button" className="button button-primary" disabled={saving} onClick={() => void submit('draft')}>{saving ? 'Salvando…' : 'Salvar rascunho'}</button>
          <button type="button" className="button button-primary" disabled={saving} onClick={() => void submit('finalized')}>{saving ? 'Salvando…' : 'Finalizar ensaio'}</button>
        </div>
      </div>
    </section>
  )
}

function BooleanChoice({ label, value, onChange, yesLabel = 'Sim', noLabel = 'Não' }: {
  label: string
  value: boolean | null
  onChange: (value: boolean | null) => void
  yesLabel?: string
  noLabel?: string
}) {
  return <fieldset className="field"><legend>{label}</legend>
    <label><input type="radio" checked={value === null} onChange={() => onChange(null)} /> Não informado</label>
    <label><input type="radio" checked={value === true} onChange={() => onChange(true)} /> {yesLabel}</label>
    <label><input type="radio" checked={value === false} onChange={() => onChange(false)} /> {noLabel}</label>
  </fieldset>
}

function buildNexoPreview(form: typeof DEFAULT_FORM): string {
  const result = form.fitTestResult === 'SATISFACTORIO'
    ? 'Satisfatório'
    : form.fitTestResult === 'INSATISFACTORIO' ? 'Insatisfatório' : 'Resultado do ensaio: não informado'
  const respirator = form.respiratorEvaluatedWithoutValve === true
    ? 'Respirador avaliado sem válvula'
    : form.respiratorEvaluatedWithoutValve === false ? 'Respirador avaliado com válvula' : 'Não informado'
  const type = respiratorTypeOptions.find((option) => option.value === form.respiratorType)?.label ?? 'Não informado'
  const model = form.respiratorModel.trim() || 'Não informado'
  const ca = form.respiratorCa.trim() || 'Não informado'
  return `${result}\nRespirador: ${respirator}\nTipo / Modelo: ${type} / ${model}\nCA: ${ca}`
}
