import { useEffect, useMemo, useState } from 'react'
import type { ReactNode } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { ClipboardPlus, Printer, Search, Stethoscope } from 'lucide-react'
import { COMPANIES } from '../../data/companies'
import { listEmployees } from '../../services/employees'
import {
  createAttendance,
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

const companyNames = new Map(COMPANIES.map((company) => [company.id, company.name]))

export function AttendancesPage({ role }: { role: AttendanceRole | null }) {
  const navigate = useNavigate()
  const [rows, setRows] = useState<Attendance[]>([])
  const [employees, setEmployees] = useState<Employee[]>([])
  const [employeeId, setEmployeeId] = useState('')
  const [companyId, setCompanyId] = useState('')
  const [fromDate, setFromDate] = useState('')
  const [toDate, setToDate] = useState('')
  const [status, setStatus] = useState<AttendanceStatus | ''>('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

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
    void listEmployees().then(setEmployees)
    void loadRows()
  }, [])

  const employeeNames = useMemo(() => new Map(employees.map((employee) => [employee.id, employee.fullName])), [employees])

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

      {role === null && <div className="attendance-access-note" role="status">Acesso de enfermagem ou médico é necessário. A autenticação e o RBAC ainda não estão configurados nesta aplicação.</div>}
      {error && <div className="error-banner" role="alert">{error}</div>}

      <section className="directory-section attendance-directory" aria-labelledby="attendance-list-heading">
        <div className="directory-heading">
          <div><h2 id="attendance-list-heading">Registros de atendimento</h2><p>Consulte o histórico sem depender dos dados cadastrais atuais.</p></div>
          <span className="record-count">{rows.length} registros</span>
        </div>
        <form className="attendance-filters" onSubmit={(event) => { event.preventDefault(); void loadRows() }}>
          <label className="field"><span>Empregado</span><select value={employeeId} onChange={(event) => setEmployeeId(event.target.value)}><option value="">Todos</option>{employees.map((employee) => <option key={employee.id} value={employee.id}>{employee.fullName}</option>)}</select></label>
          <label className="field"><span>Empresa</span><select value={companyId} onChange={(event) => setCompanyId(event.target.value)}><option value="">Todas</option>{COMPANIES.map((company) => <option key={company.id} value={company.id}>{company.name}</option>)}</select></label>
          <label className="field"><span>De</span><input type="date" value={fromDate} onChange={(event) => setFromDate(event.target.value)} /></label>
          <label className="field"><span>Até</span><input type="date" value={toDate} onChange={(event) => setToDate(event.target.value)} /></label>
          <label className="field"><span>Status</span><select value={status} onChange={(event) => setStatus(event.target.value as AttendanceStatus | '')}><option value="">Todos</option><option value="OPEN">Em atendimento</option><option value="DISCHARGED">Com alta</option></select></label>
          <button className="button button-secondary" type="submit"><Search size={15} /> Filtrar</button>
        </form>
        {loading ? <div className="empty-state compact"><h3>Carregando atendimentos...</h3></div> : rows.length === 0 ? (
          <div className="empty-state compact"><h3>Nenhum atendimento encontrado</h3><p>Os registros salvos aparecerão aqui.</p></div>
        ) : (
          <div className="table-scroll">
            <table className="employee-table attendance-table">
              <thead><tr><th>DATA / HORA</th><th>EMPREGADO</th><th>REGISTRO</th><th>EMPRESA</th><th>QUEIXA PRINCIPAL</th><th>STATUS</th><th>AÇÕES</th></tr></thead>
              <tbody>{rows.map((row) => <tr key={row.id}>
                <td>{formatDate(row.attendanceDate)}<small>{row.attendanceTime.slice(0, 5)}</small></td>
                <td>{row.employeeName || employeeNames.get(row.employeeId) || '—'}</td>
                <td>{row.employeeRegistration || '—'}</td>
                <td>{row.companyName || companyNames.get(row.companyId ?? '') || '—'}</td>
                <td className="attendance-complaint">{row.chiefComplaint || '—'}</td>
                <td><span className={`status-badge ${row.status === 'DISCHARGED' ? 'status-active' : 'status-draft'}`}><span />{row.status === 'DISCHARGED' ? 'Com alta' : 'Em atendimento'}</span></td>
                <td><div className="row-actions"><button className="button button-secondary small-button" type="button" onClick={() => navigate(`/atendimentos/${row.id}`)}>Abrir</button></div></td>
              </tr>)}</tbody>
            </table>
          </div>
        )}
      </section>
    </section>
  )
}

export function AttendanceFormPage({ role }: { role: AttendanceRole | null }) {
  const navigate = useNavigate()
  const { id } = useParams()
  const isNew = id === undefined || id === 'novo'
  const [employees, setEmployees] = useState<Employee[]>([])
  const [employeeSearch, setEmployeeSearch] = useState('')
  const [draft, setDraft] = useState<AttendanceDraft>(emptyDraft)
  const [record, setRecord] = useState<Attendance | null>(null)
  const [loading, setLoading] = useState(!isNew)
  const [error, setError] = useState('')
  const canNurseEdit = role === 'NURSING' || role === 'ADMIN'
  const canDoctorEdit = role === 'DOCTOR' || role === 'ADMIN'

  useEffect(() => {
    void listEmployees().then(setEmployees)
    if (isNew) return
    void getAttendance(Number(id)).then((loaded) => {
      setRecord(loaded)
      setDraft(draftFromAttendance(loaded))
    }).catch((loadError: unknown) => {
      setError(loadError instanceof Error ? loadError.message : 'Não foi possível abrir este atendimento.')
    }).finally(() => setLoading(false))
  }, [id, isNew])

  const employeeMatches = employees.filter((employee) => [employee.fullName, employee.registration]
    .join(' ').toLocaleLowerCase('pt-BR').includes(employeeSearch.trim().toLocaleLowerCase('pt-BR')))

  function updateField<K extends keyof AttendanceDraft>(key: K, value: AttendanceDraft[K]) {
    setDraft((current) => ({ ...current, [key]: value }))
  }

  function selectEmployee(employee: Employee) {
    const companyName = companyNames.get(employee.companyId) ?? 'Empresa não informada'
    setDraft((current) => ({
      ...current,
      employeeId: employee.id,
      employeeName: employee.fullName,
      employeeRegistration: employee.registration,
      companyId: employee.companyId,
      companyName,
      area: employee.area ?? '',
    }))
    setEmployeeSearch('')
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
            {isNew ? <label className="field field-wide"><span>Pesquisar empregado</span><input disabled={!canNurseEdit} value={employeeSearch} onChange={(event) => setEmployeeSearch(event.target.value)} placeholder="Nome ou registro" />
              {employeeSearch && <span className="attendance-employee-options">{employeeMatches.map((employee) => <button key={employee.id} type="button" onClick={() => selectEmployee(employee)}><strong>{employee.fullName}</strong><small>{employee.registration} · {companyNames.get(employee.companyId) ?? 'Empresa não informada'}</small></button>)}</span>}
            </label> : <div className="field"><span>Nome</span><strong>{draft.employeeName || '—'}</strong></div>}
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
  const [record, setRecord] = useState<Attendance | null>(null)
  const [error, setError] = useState('')

  useEffect(() => {
    if (id) void getAttendance(Number(id)).then(setRecord).catch((loadError: unknown) => {
      setError(loadError instanceof Error ? loadError.message : 'Não foi possível carregar a ficha.')
    })
  }, [id])

  return <section className="print-page-wrap attendance-print-page">
    <div className="print-toolbar"><button type="button" className="button button-secondary" onClick={() => navigate(`/atendimentos/${id}`)}>Voltar</button><button type="button" disabled={!record || role === null} className="button button-primary" onClick={() => window.print()}><Printer size={15} /> Imprimir / PDF</button></div>
    {error ? <div className="attendance-access-note" role="alert">{error}</div> : record && <AttendancePrintDocument attendance={record} />}
  </section>
}

function AttendancePrintDocument({ attendance }: { attendance: Attendance }) {
  return <article className="attendance-print-document">
    <header className="attendance-print-header"><strong>Aperam Inox América do Sul S/A</strong><h1>ATENDIMENTO AMBULATORIAL / EMERGÊNCIA</h1><span>Documento: PD-5216 V.3</span></header>
    <AttendancePrintSection title="IDENTIFICAÇÃO"><div className="attendance-print-grid"><PrintField label="NOME" value={attendance.employeeName} /><PrintField label="REGISTRO" value={attendance.employeeRegistration} /><PrintField label="EMPRESA" value={attendance.companyName} /><PrintField label="SOLICITANTE" value={attendance.requester} /><PrintField label="ÁREA" value={attendance.area} /><PrintField label="PONTO DE EMERGÊNCIA" value={attendance.emergencyPoint} /><PrintField label="DATA" value={formatDate(attendance.attendanceDate)} /><PrintField label="HORA" value={attendance.attendanceTime} /></div></AttendancePrintSection>
    <AttendancePrintSection title="QUEIXA PRINCIPAL"><PrintParagraph value={attendance.chiefComplaint} /></AttendancePrintSection>
    <AttendancePrintSection title="HISTÓRIA PREGRESSA"><PrintParagraph value={attendance.pastMedicalHistory} /></AttendancePrintSection>
    <AttendancePrintSection title="SINAIS VITAIS"><div className="attendance-print-grid vitals"><PrintField label="PA" value={attendance.bloodPressure} /><PrintField label="FC" value={attendance.heartRate} /><PrintField label="FR" value={attendance.respiratoryRate} /><PrintField label="SpO2" value={attendance.oxygenSaturation} /><PrintField label="TAX" value={attendance.temperature} /><PrintField label="ECG" value={attendance.ecg} /></div></AttendancePrintSection>
    <AttendancePrintSection title="OBSERVAÇÕES"><PrintParagraph value={attendance.nursingObservations} /></AttendancePrintSection>
    <AttendancePrintSection title="ATENDIMENTO DE ENFERMAGEM"><div className="attendance-print-grid"><PrintField label="RESPONSÁVEL ENFERMAGEM" value={attendance.nursingResponsible} /><PrintField label="DATA" value={formatDate(attendance.attendanceDate)} /><PrintField label="HORA" value={attendance.attendanceTime} /></div></AttendancePrintSection>
    <AttendancePrintSection title="ANAMNESE CLÍNICA MÉDICA"><PrintParagraph value={attendance.clinicalAnamnesis} /></AttendancePrintSection>
    <AttendancePrintSection title="PRESCRIÇÃO MÉDICA"><PrintParagraph value={attendance.medicalPrescription} /></AttendancePrintSection>
    <AttendancePrintSection title="ALTA MÉDICA"><div className="attendance-print-grid"><PrintField label="ALTA" value={attendance.discharged ? 'SIM' : 'NÃO'} /><PrintField label="CID" value={attendance.cid} /><PrintField label="DATA" value={attendance.dischargeDate ? formatDate(attendance.dischargeDate) : null} /><PrintField label="HORA" value={attendance.dischargeTime} /></div></AttendancePrintSection>
    <footer className="attendance-print-footer">PD-5216 V.3</footer>
  </article>
}

function AttendancePrintSection({ title, children }: { title: string; children: ReactNode }) {
  return <section className="attendance-print-section"><h2>{title}</h2>{children}</section>
}

function PrintField({ label, value }: { label: string; value: string | null | undefined }) {
  return <div><span>{label}</span><strong>{value || '—'}</strong></div>
}

function PrintParagraph({ value }: { value: string | null | undefined }) {
  return <p className="attendance-print-paragraph">{value || ' '}</p>
}

function formatDate(value: string) {
  if (!value) return '—'
  const [year, month, day] = value.slice(0, 10).split('-')
  return `${day}/${month}/${year}`
}

function formatDateTime(value: string) {
  return new Date(value).toLocaleString('pt-BR')
}