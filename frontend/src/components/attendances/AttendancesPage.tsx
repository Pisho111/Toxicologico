import { useEffect, useMemo, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { ClipboardPlus, Printer, Search, Stethoscope, X } from 'lucide-react'
import { listCompanies } from '../../services/companies'
import { EmployeeCombobox } from '../EmployeeCombobox'
import { useUnsavedChanges } from '../../hooks/useUnsavedChanges'
import { searchEmployees } from '../../services/employees'
import type { Company } from '../../types/company'
import {
  createAttendance,
  downloadAttendancePdf,
  getAttendance,
  listAttendances,
  updateMedicalAttendance,
  updateNursingAttendance,
} from '../../services/attendances'
import type { Employee } from '../../types/employee'
import type {
  Attendance,
  AttendanceRole,
  AttendanceStatus,
  CreateAttendanceInput,
  MedicalAttendancePatch,
  NursingAttendancePatch,
} from '../../types/attendance'

interface AttendanceDraft {
  employeeId: string
  employeeName: string
  employeeRegistration: string
  companyId: string
  companyName: string
  requester: string
  area: string
  emergencyPoint: string
  chiefComplaint: string
  pastMedicalHistory: string
  nursingResponsible: string
  attendanceDate: string
  attendanceTime: string
  bloodPressure: string
  heartRate: string
  respiratoryRate: string
  oxygenSaturation: string
  temperature: string
  ecg: string
  nursingObservations: string
  clinicalAnamnesis: string
  medicalPrescription: string
  discharged: boolean
  cid: string
  dischargeDate: string
  dischargeTime: string
}

const dateToday = () => {
  const now = new Date()
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`
}

function emptyDraft(): AttendanceDraft {
  return {
    employeeId: '', employeeName: '', employeeRegistration: '', companyId: '', companyName: '',
    requester: '', area: '', emergencyPoint: '', chiefComplaint: '', pastMedicalHistory: '',
    nursingResponsible: '', attendanceDate: dateToday(), attendanceTime: new Date().toTimeString().slice(0, 5),
    bloodPressure: '', heartRate: '', respiratoryRate: '', oxygenSaturation: '', temperature: '', ecg: '',
    nursingObservations: '', clinicalAnamnesis: '', medicalPrescription: '', discharged: false,
    cid: '', dischargeDate: dateToday(), dischargeTime: new Date().toTimeString().slice(0, 5),
  }
}

function draftFromAttendance(attendance: Attendance): AttendanceDraft {
  return {
    employeeId: attendance.employeeId,
    employeeName: attendance.employeeName,
    employeeRegistration: attendance.employeeRegistration ?? '',
    companyId: attendance.companyId ?? '',
    companyName: attendance.companyName,
    requester: attendance.requester ?? '',
    area: attendance.area ?? '',
    emergencyPoint: attendance.emergencyPoint ?? '',
    chiefComplaint: attendance.chiefComplaint ?? '',
    pastMedicalHistory: attendance.pastMedicalHistory ?? '',
    nursingResponsible: attendance.nursingResponsible ?? '',
    attendanceDate: attendance.attendanceDate,
    attendanceTime: attendance.attendanceTime,
    bloodPressure: attendance.bloodPressure ?? '',
    heartRate: attendance.heartRate ?? '',
    respiratoryRate: attendance.respiratoryRate ?? '',
    oxygenSaturation: attendance.oxygenSaturation ?? '',
    temperature: attendance.temperature ?? '',
    ecg: attendance.ecg ?? '',
    nursingObservations: attendance.nursingObservations ?? '',
    clinicalAnamnesis: attendance.clinicalAnamnesis ?? '',
    medicalPrescription: attendance.medicalPrescription ?? '',
    discharged: attendance.discharged,
    cid: attendance.cid ?? '',
    dischargeDate: attendance.dischargeDate ?? dateToday(),
    dischargeTime: attendance.dischargeTime ?? new Date().toTimeString().slice(0, 5),
  }
}

const companyNames = new Map<string, string>()

function useCompanies() {
  const [companies, setCompanies] = useState<Company[]>([])
  useEffect(() => {
    void listCompanies().then((loaded) => {
      loaded.forEach((company) => companyNames.set(company.id, company.name))
      setCompanies(loaded)
    }).catch(() => setCompanies([]))
  }, [])
  return companies
}

export function AttendancesPage({ role }: { role: AttendanceRole | null }) {
  const companies = useCompanies()
  const navigate = useNavigate()
  const [rows, setRows] = useState<Attendance[]>([])
  const [employeeQuery, setEmployeeQuery] = useState('')
  const [employeeOptions, setEmployeeOptions] = useState<Employee[]>([])
  const [employeeId, setEmployeeId] = useState('')
  const [companyId, setCompanyId] = useState('')
  const [fromDate, setFromDate] = useState('')
  const [toDate, setToDate] = useState('')
  const [status, setStatus] = useState<AttendanceStatus | ''>('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [page, setPage] = useState(0)

  const PAGE_SIZE = 15

  async function loadRows() {
    setLoading(true)
    setError('')
    try {
      setRows(await listAttendances({ employeeId, companyId, fromDate, toDate, status }))
    } catch (loadError) {
      setError(loadError instanceof Error ? loadError.message : 'Não foi possível carregar os atendimentos.')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    void loadRows()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  // Filtro de empregado: busca server-side com debounce (3+ caracteres)
  useEffect(() => {
    const query = employeeQuery.trim()
    if (query.length < 3) {
      setEmployeeOptions([])
      return
    }
    const handle = window.setTimeout(() => {
      void searchEmployees({ query, size: 20 }).then((result) => setEmployeeOptions(result.content)).catch(() => setEmployeeOptions([]))
    }, 350)
    return () => window.clearTimeout(handle)
  }, [employeeQuery])

  useEffect(() => { setPage(0) }, [rows])

  const totalPages = Math.max(1, Math.ceil(rows.length / PAGE_SIZE))
  const pageRows = rows.slice(page * PAGE_SIZE, (page + 1) * PAGE_SIZE)

  const employeeNames = useMemo(() => new Map(employeeOptions.map((employee) => [employee.id, employee.fullName])), [employeeOptions])

  return (
    <section className="page-content attendance-page">
      <div className="page-heading">
        <div>
          <div className="eyebrow page-eyebrow">SAÚDE OCUPACIONAL</div>
          <h1>Atendimentos</h1>
          <p>Registros ambulatoriais e de emergência em uma ficha compartilhada.</p>
        </div>
        <button className="button button-primary" type="button" disabled={role !== 'NURSING' && role !== 'ADMIN'} onClick={() => navigate('/atendimentos/novo')}>
          <ClipboardPlus size={17} /> Novo atendimento
        </button>
      </div>

      {role === null && <div className="attendance-access-note" role="status">Acesso de enfermagem ou médico é necessário para editar. Os registros ficam disponíveis para consulta.</div>}
      {error && <div className="error-banner" role="alert">{error}<button type="button" onClick={() => setError('')} aria-label="Dispensar erro"><X size={15} /></button></div>}

      <section className="directory-section attendance-directory" aria-labelledby="attendance-list-heading">
        <div className="directory-heading">
          <div><h2 id="attendance-list-heading">Registros de atendimento</h2><p>Consulte o histórico sem depender dos dados cadastrais atuais.</p></div>
          <span className="record-count">{rows.length} {rows.length === 1 ? 'registro' : 'registros'}</span>
        </div>
        <form className="attendance-filters" onSubmit={(event) => { event.preventDefault(); void loadRows() }}>
          <label className="field"><span>Empregado</span>
            <select value={employeeId} onChange={(event) => setEmployeeId(event.target.value)}>
              <option value="">Todos</option>
              {employeeQuery.trim().length < 3 && <option value="" disabled>Digite ao lado para buscar…</option>}
              {employeeOptions.map((employee) => <option key={employee.id} value={employee.id}>{employee.fullName} · {employee.registration}</option>)}
            </select>
          </label>
          <label className="field"><span>Buscar empregado</span>
            <input value={employeeQuery} onChange={(event) => setEmployeeQuery(event.target.value)} placeholder="Nome, matrícula ou CPF (mín. 3 caracteres)" aria-label="Buscar empregado para o filtro" />
          </label>
          <label className="field"><span>Empresa</span><select value={companyId} onChange={(event) => setCompanyId(event.target.value)}><option value="">Todas</option>{companies.map((company) => <option key={company.id} value={company.id}>{company.name}</option>)}</select></label>
          <label className="field"><span>De</span><input type="date" value={fromDate} onChange={(event) => setFromDate(event.target.value)} /></label>
          <label className="field"><span>Até</span><input type="date" value={toDate} onChange={(event) => setToDate(event.target.value)} /></label>
          <label className="field"><span>Status</span><select value={status} onChange={(event) => setStatus(event.target.value as AttendanceStatus | '')}><option value="">Todos</option><option value="OPEN">Em atendimento</option><option value="DISCHARGED">Com alta</option></select></label>
          <button className="button button-secondary" type="submit"><Search size={15} /> Filtrar</button>
        </form>

        {loading ? (
          <div className="skeleton-row" aria-busy="true">
            {Array.from({ length: 6 }).map((_, index) => <span key={index} className="skeleton" style={{ width: `${84 - index * 6}%` }} />)}
          </div>
        ) : pageRows.length === 0 ? (
          <div className="empty-state compact"><h3>Nenhum atendimento encontrado</h3><p>Revise os filtros aplicados ou registre um novo atendimento.</p></div>
        ) : (
          <div className="table-scroll">
            <table className="employee-table attendance-table">
              <thead><tr><th>DATA / HORA</th><th>EMPREGADO</th><th>REGISTRO</th><th>EMPRESA</th><th>QUEIXA PRINCIPAL</th><th>STATUS</th><th>AÇÕES</th></tr></thead>
              <tbody>{pageRows.map((row) => <tr key={row.id}>
                <td>{formatDate(row.attendanceDate)}<small>{row.attendanceTime.slice(0, 5)}</small></td>
                <td>{row.employeeName || employeeNames.get(row.employeeId) || '—'}</td>
                <td>{row.employeeRegistration || '—'}</td>
                <td>{row.companyName || companyNames.get(row.companyId ?? '') || '—'}</td>
                <td className="attendance-complaint">{row.chiefComplaint || '—'}</td>
                <td><span className={`status-badge ${row.status === 'DISCHARGED' ? 'status-active' : 'status-draft'}`}><span />{row.status === 'DISCHARGED' ? 'Com alta' : 'Em atendimento'}</span></td>
                <td><div className="row-actions"><button className="button button-secondary small-button" type="button" onClick={() => navigate(`/atendimentos/${row.id}`)}>Abrir</button></div></td>
              </tr>)}</tbody>
            </table>
            <div className="pagination">
              <span className="pagination-info">Exibindo <strong>{pageRows.length}</strong> de <strong>{rows.length}</strong> atendimentos</span>
              <button type="button" disabled={page === 0} onClick={() => setPage((n) => n - 1)} aria-label="Página anterior">‹</button>
              <span className="pagination-ellipsis">Página {page + 1} de {totalPages}</span>
              <button type="button" disabled={page + 1 >= totalPages} onClick={() => setPage((n) => n + 1)} aria-label="Próxima página">›</button>
            </div>
          </div>
        )}
      </section>
    </section>
  )
}

export function AttendanceFormPage({ role }: { role: AttendanceRole | null }) {
  const navigate = useNavigate()
  const { id } = useParams()
  useCompanies()
  const isNew = id === undefined || id === 'novo'
  const [selectedEmployee, setSelectedEmployee] = useState<Employee | null>(null)
  const [draft, setDraft] = useState<AttendanceDraft>(emptyDraft)
  const [record, setRecord] = useState<Attendance | null>(null)
  const [loading, setLoading] = useState(!isNew)
  const [error, setError] = useState('')
  const [dirty, setDirty] = useState(false)
  const canNurseEdit = role === 'NURSING' || role === 'ADMIN'
  const canDoctorEdit = role === 'DOCTOR' || role === 'ADMIN'

  useUnsavedChanges(dirty)

  useEffect(() => {
    if (isNew) return
    void getAttendance(Number(id)).then((loaded) => {
      setRecord(loaded)
      setDraft(draftFromAttendance(loaded))
    }).catch((loadError: unknown) => {
      setError(loadError instanceof Error ? loadError.message : 'Não foi possível abrir este atendimento.')
    }).finally(() => setLoading(false))
  }, [id, isNew])

  function updateField<K extends keyof AttendanceDraft>(key: K, value: AttendanceDraft[K]) {
    setDirty(true)
    setDraft((current) => ({ ...current, [key]: value }))
  }

  function selectEmployee(employee: Employee) {
    setSelectedEmployee(employee)
    setDraft((current) => ({
      ...current,
      employeeId: employee.id,
      employeeName: employee.fullName,
      employeeRegistration: employee.registration,
      companyId: employee.companyId,
      companyName: companyNames.get(employee.companyId) || 'Empresa não informada',
      area: employee.area ?? '',
    }))
    setDirty(true)
  }

  function clearEmployee() {
    setSelectedEmployee(null)
    setDraft((current) => ({ ...current, employeeId: '', employeeName: '', employeeRegistration: '', companyId: '', companyName: '', area: '' }))
    setDirty(true)
  }

  async function saveNursing() {
    setError('')
    if (!draft.attendanceDate || !draft.attendanceTime) {
      setError('Data e hora do atendimento são obrigatórias.')
      return
    }
    if (isNew && (!draft.employeeId || !draft.companyName)) {
      setError('Selecione um empregado cadastrado antes de salvar.')
      return
    }
    const nursingFields: NursingAttendancePatch = {
      requester: draft.requester || null,
      area: draft.area || null,
      emergencyPoint: draft.emergencyPoint || null,
      chiefComplaint: draft.chiefComplaint || null,
      pastMedicalHistory: draft.pastMedicalHistory || null,
      nursingResponsible: draft.nursingResponsible || null,
      attendanceDate: draft.attendanceDate,
      attendanceTime: draft.attendanceTime,
      bloodPressure: draft.bloodPressure || null,
      heartRate: draft.heartRate || null,
      respiratoryRate: draft.respiratoryRate || null,
      oxygenSaturation: draft.oxygenSaturation || null,
      temperature: draft.temperature || null,
      ecg: draft.ecg || null,
      nursingObservations: draft.nursingObservations || null,
    }
    try {
      let saved: Attendance
      if (isNew) {
        const input: CreateAttendanceInput = {
          ...nursingFields,
          employeeId: draft.employeeId,
          employeeName: draft.employeeName,
          employeeRegistration: draft.employeeRegistration || null,
          companyId: draft.companyId || null,
          companyName: draft.companyName,
        }
        saved = await createAttendance(input)
      } else {
        saved = await updateNursingAttendance(Number(id), nursingFields)
      }
      setDirty(false)
      navigate(`/atendimentos/${saved.id}`)
    } catch (saveError) {
      setError(saveError instanceof Error ? saveError.message : 'Não foi possível salvar os dados de enfermagem.')
    }
  }

  async function saveMedical() {
    setError('')
    if (draft.discharged && (!draft.cid.trim() || !draft.dischargeDate || !draft.dischargeTime)) {
      setError('Informe CID, data e hora para registrar a alta médica.')
      return
    }
    const patch: MedicalAttendancePatch = {
      clinicalAnamnesis: draft.clinicalAnamnesis || null,
      medicalPrescription: draft.medicalPrescription || null,
      discharged: draft.discharged,
      cid: draft.discharged ? draft.cid.trim() : null,
      dischargeDate: draft.discharged ? draft.dischargeDate : null,
      dischargeTime: draft.discharged ? draft.dischargeTime : null,
    }
    try {
      const saved = await updateMedicalAttendance(Number(id), patch)
      setRecord(saved)
      setDraft(draftFromAttendance(saved))
      setDirty(false)
    } catch (saveError) {
      setError(saveError instanceof Error ? saveError.message : 'Não foi possível salvar os dados médicos.')
    }
  }

  if (loading) return <section className="page-content"><div className="empty-state compact"><h3>Carregando atendimento...</h3></div></section>

  return (
    <section className="page-content attendance-form-page">
      <div className="page-heading">
        <div><div className="eyebrow page-eyebrow">FICHA PD-5216 V.3</div><h1>{isNew ? 'Novo atendimento' : `Atendimento ${id}`}</h1><p>{record?.status === 'DISCHARGED' ? 'Alta médica registrada' : 'Atendimento ambulatorial / emergência'}</p></div>
        <div className="action-cluster">
          <button type="button" className="button button-secondary" onClick={() => navigate('/atendimentos')}>Voltar</button>
          {!isNew && <button type="button" className="button button-secondary" onClick={() => navigate(`/atendimentos/${id}/imprimir`)}><Printer size={15} /> Imprimir</button>}
        </div>
      </div>

      {(role === null || error) && <div className={error ? 'error-banner' : 'attendance-access-note'} role={error ? 'alert' : 'status'}>{error || 'Os campos clínicos exigem autenticação com perfil autorizado. Os dados ficam somente para leitura até a integração do RBAC.'}</div>}

      <div className="attendance-form">
        <section className="attendance-section">
          <div className="attendance-section-heading"><span>01</span><div><h2>Identificação</h2><p>Dados capturados no momento do atendimento.</p></div></div>
          <div className="form-grid">
            {isNew ? (
              <div className="field-wide">
                <EmployeeCombobox
                  selected={selectedEmployee}
                  onSelect={selectEmployee}
                  onClear={clearEmployee}
                  label="Pesquisar empregado"
                  hint="busca no servidor por nome, matrícula ou CPF"
                />
              </div>
            ) : <div className="field"><span>Nome</span><strong>{draft.employeeName || '—'}</strong></div>}
            <div className="field"><span>Registro</span><strong>{draft.employeeRegistration || '—'}</strong></div>
            <div className="field"><span>Empresa</span><strong>{draft.companyName || '—'}</strong></div>
            <label className="field"><span>Solicitante</span><input disabled={!canNurseEdit} value={draft.requester} onChange={(event) => updateField('requester', event.target.value)} /></label>
            <label className="field"><span>Área</span><input disabled={!canNurseEdit} value={draft.area} onChange={(event) => updateField('area', event.target.value)} /></label>
            <label className="field"><span>Ponto de emergência</span><input disabled={!canNurseEdit} value={draft.emergencyPoint} onChange={(event) => updateField('emergencyPoint', event.target.value)} /></label>
            <label className="field"><span>Data</span><input type="date" required disabled={!canNurseEdit} value={draft.attendanceDate} onChange={(event) => updateField('attendanceDate', event.target.value)} /></label>
            <label className="field"><span>Hora</span><input type="time" required disabled={!canNurseEdit} value={draft.attendanceTime} onChange={(event) => updateField('attendanceTime', event.target.value)} /></label>
          </div>
        </section>

        <AttendanceTextSection number="02" title="Queixa principal" disabled={!canNurseEdit} value={draft.chiefComplaint} onChange={(value) => updateField('chiefComplaint', value)} />
        <AttendanceTextSection number="03" title="História pregressa" disabled={!canNurseEdit} value={draft.pastMedicalHistory} onChange={(value) => updateField('pastMedicalHistory', value)} />

        <section className="attendance-section">
          <div className="attendance-section-heading"><span>04</span><div><h2>Sinais vitais</h2><p>Registre os valores observados em campos independentes.</p></div></div>
          <div className="form-grid attendance-vitals-grid">
            <AttendanceInput label="PA" value={draft.bloodPressure} disabled={!canNurseEdit} onChange={(value) => updateField('bloodPressure', value)} placeholder="120/80" />
            <AttendanceInput label="FC" value={draft.heartRate} disabled={!canNurseEdit} onChange={(value) => updateField('heartRate', value)} placeholder="bpm" />
            <AttendanceInput label="FR" value={draft.respiratoryRate} disabled={!canNurseEdit} onChange={(value) => updateField('respiratoryRate', value)} placeholder="irpm" />
            <AttendanceInput label="SpO2" value={draft.oxygenSaturation} disabled={!canNurseEdit} onChange={(value) => updateField('oxygenSaturation', value)} placeholder="%" />
            <AttendanceInput label="TAX" value={draft.temperature} disabled={!canNurseEdit} onChange={(value) => updateField('temperature', value)} placeholder="°C" />
            <AttendanceInput label="ECG" value={draft.ecg} disabled={!canNurseEdit} onChange={(value) => updateField('ecg', value)} />
            <label className="field field-wide"><span>Observações</span><textarea rows={4} disabled={!canNurseEdit} value={draft.nursingObservations} onChange={(event) => updateField('nursingObservations', event.target.value)} /></label>
          </div>
          <div className="form-grid attendance-nurse-meta">
            <label className="field"><span>Responsável enfermagem</span><input disabled={!canNurseEdit || !isNew && Boolean(record?.nursingResponsible)} value={draft.nursingResponsible} onChange={(event) => updateField('nursingResponsible', event.target.value)} /></label>
            <div className="field"><span>Registro original</span><strong>{record?.nursingResponsible || (isNew ? 'Definido ao salvar' : 'Não informado')}</strong></div>
          </div>
          {canNurseEdit && <div className="attendance-section-actions"><button className="button button-primary" type="button" onClick={() => void saveNursing()}>{isNew ? 'Salvar atendimento' : 'Salvar enfermagem'}</button></div>}
        </section>

        <AttendanceTextSection number="06" title="Anamnese clínica médica" icon disabled={!canDoctorEdit} value={draft.clinicalAnamnesis} onChange={(value) => updateField('clinicalAnamnesis', value)} />
        <AttendanceTextSection number="07" title="Prescrição médica" icon disabled={!canDoctorEdit} value={draft.medicalPrescription} onChange={(value) => updateField('medicalPrescription', value)} />

        <section className="attendance-section">
          <div className="attendance-section-heading"><span>08</span><div><h2>Alta médica</h2><p>O CID e o horário são exigidos quando a alta é registrada.</p></div></div>
          <div className="form-grid">
            <label className="attendance-discharge-toggle"><input type="checkbox" disabled={!canDoctorEdit} checked={draft.discharged} onChange={(event) => updateField('discharged', event.target.checked)} /><span>Registrar alta médica</span></label>
            <label className="field"><span>CID</span><input disabled={!canDoctorEdit || !draft.discharged} value={draft.cid} onChange={(event) => updateField('cid', event.target.value)} /></label>
            <label className="field"><span>Data da alta</span><input type="date" disabled={!canDoctorEdit || !draft.discharged} value={draft.dischargeDate} onChange={(event) => updateField('dischargeDate', event.target.value)} /></label>
            <label className="field"><span>Hora da alta</span><input type="time" disabled={!canDoctorEdit || !draft.discharged} value={draft.dischargeTime} onChange={(event) => updateField('dischargeTime', event.target.value)} /></label>
          </div>
          {canDoctorEdit && !isNew && <div className="attendance-section-actions"><button className="button button-primary" type="button" onClick={() => void saveMedical()}>Salvar dados médicos</button></div>}
        </section>

        {record && <div className="attendance-audit-line">Criado por {record.createdBy} em {formatDateTime(record.createdAt)} · Atualizado por {record.updatedBy} em {formatDateTime(record.updatedAt)}</div>}
      </div>
    </section>
  )
}

function AttendanceTextSection({ number, title, value, disabled, onChange, icon = false }: {
  number: string
  title: string
  value: string
  disabled: boolean
  onChange: (value: string) => void
  icon?: boolean
}) {
  return <section className="attendance-section">
    <div className="attendance-section-heading"><span>{number}</span><div><h2>{icon && <Stethoscope size={17} />}{title}</h2></div></div>
    <label className="field field-wide"><span className="sr-only">{title}</span><textarea rows={5} disabled={disabled} value={value} onChange={(event) => onChange(event.target.value)} /></label>
  </section>
}

function AttendanceInput({ label, value, disabled, onChange, placeholder }: {
  label: string
  value: string
  disabled: boolean
  onChange: (value: string) => void
  placeholder?: string
}) {
  return <label className="field"><span>{label}</span><input disabled={disabled} value={value} placeholder={placeholder} onChange={(event) => onChange(event.target.value)} /></label>
}

export function AttendancePrintPage({ role }: { role: AttendanceRole | null }) {
  const { id } = useParams()
  const navigate = useNavigate()
  const [downloading, setDownloading] = useState(false)
  const [error, setError] = useState('')

  function download() {
    if (!id) return
    setDownloading(true)
    setError('')
    void downloadAttendancePdf(Number(id))
      .catch((cause: unknown) => setError(cause instanceof Error ? cause.message : 'Não foi possível baixar o PDF.'))
      .finally(() => setDownloading(false))
  }

  return <section className="print-page-wrap attendance-print-page">
    <div className="page-heading">
      <div>
        <div className="eyebrow page-eyebrow">DOCUMENTO</div>
        <h1>Atendimento {id}</h1>
        <p>Ficha PD-5216 V.3 gerada pelo servidor, pronta para impressão A4.</p>
      </div>
      <div className="action-cluster">
        <button type="button" className="button button-secondary" onClick={() => navigate(`/atendimentos/${id}`)}>Voltar</button>
        <button type="button" disabled={!id || downloading || role === null} className="button button-primary" onClick={download}>
          <Printer size={15} /> {downloading ? 'Gerando PDF…' : 'Baixar PDF'}
        </button>
      </div>
    </div>
    {error && <div className="error-banner" role="alert">{error}</div>}
  </section>
}
function formatDate(value: string) {
  if (!value) return '—'
  const [year, month, day] = value.slice(0, 10).split('-')
  return `${day}/${month}/${year}`
}

function formatDateTime(value: string) {
  return new Date(value).toLocaleString('pt-BR')
}