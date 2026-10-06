import { useEffect, useMemo, useState } from 'react'
import {
  BrowserRouter,
  Link,
  Navigate,
  NavLink,
  Route,
  Routes,
  useLocation,
  useNavigate,
  useParams,
  useSearchParams,
} from 'react-router-dom'
import {
  ArrowRight,
  BriefcaseBusiness,
  Building2,
  Check,
  ChevronDown,
  CircleCheck,
  ClipboardList,
  Download,
  FileText,
  LayoutGrid,
  LogOut,
  Pencil,
  Plus,
  Search,
  Settings2,
  ShieldCheck,
  Stethoscope,
  UsersRound,
  UserRound,
  UserRoundX,
  X,
} from 'lucide-react'
import { EmployeeDialog } from './components/EmployeeDialog'
import { AdminUsersPage } from './components/auth/AdminUsersPage'
import { ChangePasswordPage } from './components/auth/ChangePasswordPage'
import { LoginPage } from './components/auth/LoginPage'
import { AttendanceFormPage, AttendancePrintPage, AttendancesPage } from './components/attendances/AttendancesPage'
import { AuthProvider, useAuth } from './auth/AuthContext'
import { COMPANIES } from './data/companies'
import { DEMO_EMPLOYEES } from './data/employees'
import { TECHNICIANS } from './data/technicians'
import { createEmployee, listEmployees, setEmployeeActive, updateEmployee } from './services/employees'
import { cancelExam, createExam, downloadExamPdf, finalizeExam, getExam, listExams } from './services/examService'
import type { Employee, EmployeeInput } from './types/employee'
import type { CreateExamInput, ExamRecord, ExamType, UrineResult } from './types/exam'
import type { AttendanceRole } from './types/attendance'
import type { AuthUser } from './types/auth'
import './styles/global.css'

const navigation = [
  { label: 'Início', icon: LayoutGrid, path: '/' },
  { label: 'Empregados', icon: UsersRound, path: '/empregados' },
  { label: 'Atendimentos', icon: Stethoscope, path: '/atendimentos' },
  { label: 'Exames', icon: ClipboardList, path: '/exames' },
  { label: 'Técnicos', icon: ShieldCheck, disabled: true },
  { label: 'Documentos', icon: FileText, disabled: true },
  { label: 'Configurações', icon: Settings2, disabled: true },
]
const roleLabels = { ADMIN: 'Administrador', MEDICO: 'Médico', ENFERMEIRO: 'Enfermeiro' }

const companiesById = new Map(COMPANIES.map((company) => [company.id, company.name]))
const examTypeOptions: Array<{ value: ExamType; label: string }> = [
  { value: 'TOXICOLOGICO_URINA', label: 'Teste Toxicológico (Urina)' },
  { value: 'ETILOMETRO', label: 'Teste Etilômetro (Bafômetro)' },
]
const reasonOptions = ['Admissional', 'Sorteio', 'Rotina', 'Spot/Parada', 'Atividades especiais', 'Veículos leves/Carretas']

function AppShell() {
  const location = useLocation()
  const { user, signOut } = useAuth()
  const attendanceRole: AttendanceRole = user!.role === 'ADMIN' ? 'ADMIN' : user!.role === 'MEDICO' ? 'DOCTOR' : 'NURSING'
  const menuItems = user!.role === 'ADMIN'
    ? [...navigation, { label: 'Usuários', icon: ShieldCheck, path: '/admin/users' }, { label: 'Auditoria', icon: FileText, path: '/admin/audit' }, { label: 'Perfil', icon: UserRound, path: '/perfil' }]
    : [...navigation, { label: 'Perfil', icon: UserRound, path: '/perfil' }]
  const crumb = location.pathname.startsWith('/atendimentos')
    ? 'Atendimentos'
    : location.pathname.startsWith('/exames')
      ? 'Exames'
      : location.pathname.startsWith('/empregados')
        ? 'Empregados'
        : 'Início'

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <Link className="brand" to="/exames" aria-label="Toxicologico, exames">
          <span className="brand-mark"><span /><span /><span /></span>
          <span className="brand-wordmark">Toxicologico<small>GESTÃO OCUPACIONAL</small></span>
        </Link>

        <div className="workspace-switcher">
          <span className="workspace-icon"><Building2 size={17} /></span>
          <span className="workspace-copy"><strong>Operação Brasil</strong><small>Ambiente de trabalho</small></span>
          <ChevronDown size={15} className="workspace-chevron" />
        </div>

        <div className="nav-caption">MENU PRINCIPAL</div>
        <nav className="main-nav" aria-label="Navegação principal">
          {menuItems.map(({ label, icon: Icon, path, disabled }) => disabled ? (
            <div className="nav-item nav-disabled" key={label} title="Disponível em uma próxima fase" aria-disabled="true">
              <Icon size={18} strokeWidth={1.8} /><span>{label}</span><span className="nav-soon">Em breve</span>
            </div>
          ) : (
            <NavLink className={({ isActive }) => `nav-item${isActive && path !== '/' ? ' nav-active' : ''}`} to={path!} key={label}>
              <Icon size={18} strokeWidth={1.8} /><span>{label}</span>
              {label === 'Empregados' && <span className="nav-indicator" />}
            </NavLink>
          ))}
        </nav>

        <div className="sidebar-bottom">
          <div className="support-note"><span className="support-icon"><BriefcaseBusiness size={16} /></span><div><strong>Sessão protegida</strong><small>Atividade autenticada</small></div></div>
          <div className="profile-row">
            <span className="avatar">{user!.fullName.split(/\s+/).slice(0, 2).map((part) => part[0]).join('').toUpperCase()}</span>
            <span className="profile-copy"><strong>{user!.fullName}</strong><small>{roleLabels[user!.role]}</small></span>
            <button className="logout-button" type="button" title="Sair" aria-label="Sair" onClick={() => void signOut()}><LogOut size={17} /></button>
          </div>
        </div>
      </aside>

      <main className="main-area">
        <header className="topbar">
          <div className="breadcrumbs"><span>Gestão</span><ArrowRight size={13} /><strong>{crumb}</strong></div>
          <div className="topbar-right"><span className="connection-dot" /> Sessão ativa <span className="topbar-divider" /><span className="topbar-date">{user!.accessRegistration}</span></div>
        </header>
        <Routes>
          <Route path="/admin/users" element={<AdminUsersPage />} />
          <Route path="/admin/audit" element={<AdminUsersPage initialTab="audit" />} />
          <Route path="/perfil" element={<ProfilePage user={user!} />} />
          <Route path="/empregados" element={<EmployeesPage />} />
          <Route path="/atendimentos" element={<AttendancesPage role={attendanceRole} />} />
          <Route path="/atendimentos/novo" element={<AttendanceFormPage role={attendanceRole} />} />
          <Route path="/atendimentos/:id/imprimir" element={<AttendancePrintPage role={attendanceRole} />} />
          <Route path="/atendimentos/:id" element={<AttendanceFormPage role={attendanceRole} />} />
          <Route path="/exames" element={<ExamsPage />} />
          <Route path="/exames/novo" element={<ExamFormPage />} />
          <Route path="/exames/:id" element={<ExamDetailPage />} />
          <Route path="/exames/:id/imprimir" element={<ExamPdfPage />} />
          <Route path="/" element={<Navigate to="/exames" replace />} />
          <Route path="*" element={<Navigate to="/exames" replace />} />
        </Routes>
      </main>
    </div>
  )
}

function ProfilePage({ user }: { user: AuthUser }) {
  const navigate = useNavigate()
  return <section className="page-content"><div className="page-heading"><div><div className="eyebrow page-eyebrow">IDENTIDADE</div><h1>Perfil</h1><p>Dados da sua identidade e acesso individual.</p></div><button className="button button-secondary" type="button" onClick={() => navigate('/senha-obrigatoria')}>Alterar senha</button></div><section className="detail-summary profile-summary"><div><span>Nome</span><strong>{user.fullName}</strong></div><div><span>E-mail</span><strong>{user.email}</strong></div><div><span>Registro de acesso</span><strong>{user.accessRegistration}</strong></div><div><span>Perfil</span><strong>{roleLabels[user.role]}</strong></div><div><span>Tipo profissional</span><strong>{user.professionalType}</strong></div><div><span>Registro profissional</span><strong>{user.professionalRegistration ?? '—'}</strong></div></section></section>
}

function AuthenticatedApp() {
  const location = useLocation()
  const { user, loading } = useAuth()
  if (loading) return <main className="auth-screen"><p>Verificando sessão…</p></main>
  if (!user) return <Navigate to="/login" state={{ from: location.pathname }} replace />
  if (user.mustChangePassword && location.pathname !== '/senha-obrigatoria') return <Navigate to="/senha-obrigatoria" replace />
  if (location.pathname.startsWith('/admin/') && user.role !== 'ADMIN') return <Navigate to="/exames" replace />
  return <AppShell />
}

function LoginRoute() {
  const navigate = useNavigate()
  const { user, loading } = useAuth()
  if (loading) return <main className="auth-screen"><p>Verificando sessão…</p></main>
  if (user) return <Navigate to={user.mustChangePassword ? '/senha-obrigatoria' : '/exames'} replace />
  return <LoginPage onSuccess={(signedInUser) => navigate(signedInUser.mustChangePassword ? '/senha-obrigatoria' : '/exames', { replace: true })} />
}

function ChangePasswordRoute() {
  const { user, loading } = useAuth()
  if (loading) return <main className="auth-screen"><p>Verificando sessão…</p></main>
  if (!user) return <Navigate to="/login" replace />
  return <ChangePasswordPage />
}

function EmployeesPage() {
  const [searchParams] = useSearchParams()
  const emptyMode = searchParams.get('empty') === '1'
  const [employees, setEmployees] = useState<Employee[]>([])
  const [query, setQuery] = useState('')
  const [editing, setEditing] = useState<Employee | null>(null)
  const [dialogOpen, setDialogOpen] = useState(false)
  const [notice, setNotice] = useState('')

  useEffect(() => {
    void listEmployees(emptyMode).then(setEmployees)
  }, [emptyMode])

  useEffect(() => {
    if (!notice) return
    const timeout = window.setTimeout(() => setNotice(''), 3200)
    return () => window.clearTimeout(timeout)
  }, [notice])

  const normalizedQuery = query.trim().toLocaleLowerCase('pt-BR')
  const digitsQuery = normalizedQuery.replace(/\D/g, '')
  const filteredEmployees = employees.filter((employee) => {
    if (!normalizedQuery) return true
    const matchesText = [employee.fullName, employee.registration, employee.cpf]
      .some((value) => value.toLocaleLowerCase('pt-BR').includes(normalizedQuery))
    return matchesText || (digitsQuery.length > 0 && employee.cpf.replace(/\D/g, '').includes(digitsQuery))
  })

  const activeCount = employees.filter((employee) => employee.active).length
  const inactiveCount = employees.length - activeCount

  function openNewEmployee() {
    setEditing(null)
    setDialogOpen(true)
  }

  function openEditEmployee(employee: Employee) {
    setEditing(employee)
    setDialogOpen(true)
  }

  async function saveEmployee(input: EmployeeInput) {
    if (editing) {
      const updated = await updateEmployee(editing.id, input)
      setEmployees((current) => current.map((employee) => employee.id === updated.id ? updated : employee))
      setNotice('Alterações do empregado salvas.')
    } else {
      const created = await createEmployee(input)
      setEmployees((current) => [created, ...current])
      setNotice('Empregado cadastrado com sucesso.')
    }
    setDialogOpen(false)
    setEditing(null)
  }

  async function toggleEmployee(employee: Employee) {
    await setEmployeeActive(employee.id, !employee.active)
    setEmployees((current) => current.map((currentEmployee) => currentEmployee.id === employee.id
      ? { ...currentEmployee, active: !employee.active }
      : currentEmployee))
    setNotice(employee.active ? 'Empregado inativado.' : 'Empregado ativado.')
  }

  return (
    <section className="page-content">
      <div className="page-heading">
        <div>
          <div className="eyebrow page-eyebrow">PESSOAS &amp; VÍNCULOS</div>
          <h1>Empregados</h1>
          <p>Organize os cadastros e acompanhe os vínculos da sua operação.</p>
        </div>
        <button className="button button-primary new-employee-button" type="button" onClick={openNewEmployee}>
          <Plus size={18} strokeWidth={2.4} /> Novo empregado
        </button>
      </div>

      <div className="metrics-row" aria-label="Resumo de empregados">
        <article className="metric metric-total"><span className="metric-icon"><UsersRound size={18} /></span><div><span>Total de empregados</span><strong>{employees.length.toString().padStart(2, '0')}</strong></div><span className="metric-note">cadastros</span></article>
        <article className="metric"><span className="metric-icon metric-icon-active"><CircleCheck size={18} /></span><div><span>Ativos</span><strong>{activeCount.toString().padStart(2, '0')}</strong></div><span className="metric-note">no quadro</span></article>
        <article className="metric"><span className="metric-icon metric-icon-inactive"><UserRoundX size={18} /></span><div><span>Inativos</span><strong>{inactiveCount.toString().padStart(2, '0')}</strong></div><span className="metric-note">desligados</span></article>
        <div className="metrics-period"><span className="period-dot" /> Atualizado agora</div>
      </div>

      <section className="directory-section" aria-labelledby="directory-title">
        <div className="directory-heading">
          <div><h2 id="directory-title">Diretório de empregados</h2><p>Consulte e mantenha os dados cadastrais atualizados.</p></div>
          <span className="record-count">{employees.length} {employees.length === 1 ? 'registro' : 'registros'}</span>
        </div>

        <div className="table-toolbar">
          <label className="search-field">
            <Search size={18} />
            <input aria-label="Pesquisar empregados" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Buscar por nome, matrícula ou CPF" />
            {query && <button type="button" onClick={() => setQuery('')} aria-label="Limpar pesquisa"><X size={15} /></button>}
          </label>
        </div>

        {employees.length === 0 ? (
          <div className="empty-state">
            <div className="empty-illustration"><span className="empty-ring"><UsersRound size={26} /></span><span className="empty-plus"><Plus size={13} /></span></div>
            <h3>Nenhum empregado cadastrado</h3>
            <p>Comece adicionando a primeira pessoa ao quadro da sua empresa.</p>
            <button className="button button-primary" type="button" onClick={openNewEmployee}><Plus size={17} /> Cadastrar primeiro empregado</button>
          </div>
        ) : filteredEmployees.length === 0 ? (
          <div className="no-results"><Search size={21} /><strong>Nenhum resultado encontrado</strong><span>Revise o nome, a matrícula ou o CPF pesquisado.</span><button type="button" onClick={() => setQuery('')}>Limpar pesquisa</button></div>
        ) : (
          <div className="table-scroll">
            <table className="employee-table">
              <thead><tr><th>EMPREGADO</th><th>MATRÍCULA</th><th>EMPRESA</th><th>ÁREA</th><th>CPF</th><th>TELEFONE</th><th>SITUAÇÃO</th><th><span className="sr-only">Ações</span></th></tr></thead>
              <tbody>{filteredEmployees.map((employee) => (
                <tr key={employee.id}>
                  <td><div className="employee-name"><span className={`employee-avatar employee-avatar-${employee.id.slice(-1)}`}>{employee.fullName.split(' ').map((part) => part[0]).slice(0, 2).join('')}</span><div><strong>{employee.fullName}</strong><span>{employee.position || 'Cargo não informado'}</span></div></div></td>
                  <td><span className="registration-code">{employee.registration}</span></td>
                  <td><span className="company-name">{companiesById.get(employee.companyId) ?? 'Empresa não encontrada'}</span></td>
                  <td className="muted-cell">{employee.area ?? 'Sem área definida'}</td>
                  <td className="muted-cell">{employee.cpf}</td>
                  <td className="muted-cell">{employee.phone || '—'}</td>
                  <td><span className={`status-badge ${employee.active ? 'status-active' : 'status-inactive'}`}><span />{employee.active ? 'Ativo' : 'Inativo'}</span></td>
                  <td><div className="row-actions">
                    <button className="icon-button row-action" type="button" onClick={() => openEditEmployee(employee)} title="Editar empregado" aria-label={`Editar ${employee.fullName}`}><Pencil size={16} /></button>
                    <button className={`icon-button row-action ${employee.active ? 'deactivate-action' : 'activate-action'}`} type="button" onClick={() => void toggleEmployee(employee)} title={employee.active ? 'Inativar empregado' : 'Ativar empregado'} aria-label={employee.active ? `Inativar ${employee.fullName}` : `Ativar ${employee.fullName}`}>{employee.active ? <UserRoundX size={16} /> : <Check size={17} />}</button>
                  </div></td>
                </tr>
              ))}</tbody>
            </table>
            <div className="table-footer"><span>Exibindo <strong>{filteredEmployees.length}</strong> de <strong>{employees.length}</strong> empregados</span><span className="table-footer-note"><span className="footer-sparkle">✳</span> Cadastro local de demonstração</span></div>
          </div>
        )}
      </section>

      {notice && <div className="toast" role="status"><span className="toast-check"><Check size={15} /></span>{notice}<button type="button" onClick={() => setNotice('')} aria-label="Dispensar notificação"><X size={15} /></button></div>}
      {dialogOpen && <EmployeeDialog employee={editing} onClose={() => setDialogOpen(false)} onSave={(input) => void saveEmployee(input)} />}
    </section>
  )
}

function ExamsPage() {
  const navigate = useNavigate()
  const [exams, setExams] = useState<ExamRecord[]>([])
  const [filter, setFilter] = useState<'ALL' | ExamType>('ALL')
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    void (async () => {
      const rows = await listExams()
      setExams(rows)
      setLoading(false)
    })()
  }, [])

  const filteredExams = useMemo(() => {
    if (filter === 'ALL') return exams
    return exams.filter((exam) => exam.examType === filter)
  }, [exams, filter])

  async function handleFinalize(id: number) {
    const updated = await finalizeExam(id)
    setExams((current) => current.map((exam) => exam.id === updated.id ? updated : exam))
  }

  async function handleCancel(id: number) {
    const updated = await cancelExam(id)
    setExams((current) => current.map((exam) => exam.id === updated.id ? updated : exam))
  }

  return (
    <section className="page-content exam-page">
      <div className="page-heading">
        <div>
          <div className="eyebrow page-eyebrow">DOCUMENTOS &amp; TESTES</div>
          <h1>Exames</h1>
          <p>Gerencie a rotina de exames toxicológicos e de etilômetro da operação.</p>
        </div>
        <button className="button button-primary new-employee-button" type="button" onClick={() => navigate('/exames/novo')}>
          <Plus size={18} strokeWidth={2.4} /> Novo exame
        </button>
      </div>

      <div className="exam-toolbar">
        <div className="segmented-control" aria-label="Filtros do módulo de exames">
          {['ALL', 'TOXICOLOGICO_URINA', 'ETILOMETRO'].map((option) => (
            <button
              key={option}
              type="button"
              className={filter === option ? 'active' : ''}
              onClick={() => setFilter(option as 'ALL' | ExamType)}
            >
              {option === 'ALL' ? 'Todos' : option === 'TOXICOLOGICO_URINA' ? 'Toxicológico' : 'Etilômetro'}
            </button>
          ))}
        </div>
      </div>

      <section className="directory-section">
        <div className="directory-heading">
          <div><h2>Lista de exames</h2><p>Registros do módulo e estado operacional atual.</p></div>
          <span className="record-count">{filteredExams.length} registros</span>
        </div>

        {loading ? (
          <div className="empty-state compact"><h3>Carregando exames...</h3></div>
        ) : filteredExams.length === 0 ? (
          <div className="empty-state compact"><h3>Nenhum exame encontrado</h3><p>Cadastre o primeiro teste para iniciar a rotina.</p></div>
        ) : (
          <div className="table-scroll">
            <table className="employee-table exam-table">
              <thead>
                <tr>
                  <th>DATA</th>
                  <th>TIPO</th>
                  <th>EMPREGADO</th>
                  <th>EMPRESA</th>
                  <th>TÉCNICO</th>
                  <th>MOTIVO</th>
                  <th>RESULTADO</th>
                  <th>STATUS</th>
                  <th>AÇÕES</th>
                </tr>
              </thead>
              <tbody>
                {filteredExams.map((exam) => (
                  <tr key={exam.id}>
                    <td>{new Date(exam.performedAt || exam.createdAt).toLocaleDateString('pt-BR')}</td>
                    <td>{exam.examType === 'TOXICOLOGICO_URINA' ? 'Toxicológico' : 'Etilômetro'}</td>
                    <td>{exam.employeeName}</td>
                    <td>{exam.companyName}</td>
                    <td>{exam.technicianName}</td>
                    <td>{exam.reason}</td>
                    <td>{exam.finalResult}</td>
                    <td><span className={`status-badge ${exam.status === 'FINALIZED' ? 'status-active' : exam.status === 'CANCELLED' ? 'status-inactive' : 'status-draft'}`}><span />{exam.status}</span></td>
                    <td>
                      <div className="row-actions exam-actions">
                        <button type="button" className="button button-secondary small-button" onClick={() => navigate(`/exames/${exam.id}`)}>Visualizar</button>
                        {exam.status === 'DRAFT' && <button type="button" className="button button-secondary small-button" onClick={() => navigate('/exames/novo')}>Editar</button>}
                        {exam.status === 'DRAFT' && <button type="button" className="button button-primary small-button" onClick={() => void handleFinalize(exam.id)}>Finalizar</button>}
                        {exam.status !== 'FINALIZED' && <button type="button" className="button button-secondary small-button" onClick={() => void handleCancel(exam.id)}>Cancelar</button>}
                        <button type="button" className="button button-secondary small-button" onClick={() => navigate(`/exames/${exam.id}/imprimir`)}>PDF</button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </section>
  )
}

function ExamFormPage() {
  const navigate = useNavigate()
  const [error, setError] = useState('')
  const [search, setSearch] = useState('')
  const [examType, setExamType] = useState<ExamType>('TOXICOLOGICO_URINA')
  const [selectedEmployee, setSelectedEmployee] = useState<(typeof DEMO_EMPLOYEES)[number] | null>(null)
  const [form, setForm] = useState({
    employeeId: '',
    employeeName: '',
    employeeRegistration: '',
    employeeCpf: '',
    employeeBirthDate: '',
    companyId: '',
    companyName: '',
    area: '',
    contact: '',
    technicianId: TECHNICIANS[0]?.id ?? '',
    technicianName: TECHNICIANS[0]?.name ?? '',
    technicianCoren: TECHNICIANS[0]?.coren ?? '',
    reason: 'Admissional',
    collectionDate: new Date().toISOString().slice(0, 10),
    collectionTime: '08:00',
    temperatureCelsius: '36.5',
    medications: '',
    urineResult: 'NEGATIVE' as UrineResult,
    positiveFor: '',
    observation: '',
    finalResult: 'APTO',
    examDateTime: new Date().toISOString().slice(0, 16),
    deviceNumber: '',
    detectedValue: '',
    testNumber: '',
    occurrences: '',
    examinerSignatureName: '',
  })

  const employeeSearchResults = useMemo(() => {
    const query = search.trim().toLowerCase()
    if (!query) return DEMO_EMPLOYEES.slice(0, 5)
    return DEMO_EMPLOYEES.filter((employee) => [employee.fullName, employee.registration, employee.cpf]
      .join(' ')
      .toLowerCase()
      .includes(query))
  }, [search])

  function updateField(key: string, value: string) {
    setForm((current) => ({ ...current, [key]: value }))
  }

  function handleEmployeeSelect(employee: (typeof DEMO_EMPLOYEES)[number]) {
    setSelectedEmployee(employee)
    setSearch('')
    setForm((current) => ({
      ...current,
      employeeId: employee.id,
      employeeName: employee.fullName,
      employeeRegistration: employee.registration,
      employeeCpf: employee.cpf,
      employeeBirthDate: employee.birthDate,
      companyId: employee.companyId,
      companyName: companiesById.get(employee.companyId) ?? 'Empresa não informada',
      area: employee.area ?? '',
      contact: employee.phone || '',
    }))
  }

  function handleTechnicianSelect(technicianId: string) {
    const technician = TECHNICIANS.find((item) => item.id === technicianId) ?? null
    setForm((current) => ({
      ...current,
      technicianId: technician?.id ?? '',
      technicianName: technician?.name ?? '',
      technicianCoren: technician?.coren ?? '',
    }))
  }

  async function submitExam(mode: 'draft' | 'finalized') {
    if (!selectedEmployee) {
      setError('Selecione o empregado antes de continuar.')
      return
    }

    if (!form.technicianId) {
      setError('Selecione o examinador antes de continuar.')
      return
    }

    if (examType === 'TOXICOLOGICO_URINA') {
      if (!form.collectionDate || !form.collectionTime || !form.temperatureCelsius || !form.urineResult) {
        setError('Preencha os campos obrigatórios do exame toxicológico.')
        return
      }
      if (form.urineResult === 'POSITIVE' && !form.positiveFor?.trim()) {
        setError('Quando o resultado da urina for positivo, informe o campo “Positivo, para”.')
        return
      }
    }

    if (examType === 'ETILOMETRO') {
      if (!form.examDateTime || !form.deviceNumber || !form.detectedValue || !form.testNumber || !form.finalResult) {
        setError('Preencha data, etilômetro, valor, teste e resultado final.')
        return
      }
    }

    const payload: CreateExamInput = {
      examType,
      employeeId: form.employeeId,
      employeeName: form.employeeName,
      employeeRegistration: form.employeeRegistration,
      employeeCpf: form.employeeCpf,
      employeeBirthDate: form.employeeBirthDate,
      companyId: form.companyId,
      companyName: form.companyName,
      area: form.area || null,
      contact: form.contact,
      technicianId: form.technicianId,
      technicianName: form.technicianName,
      technicianCoren: form.technicianCoren,
      reason: form.reason,
      collectionDate: form.collectionDate,
      collectionTime: form.collectionTime,
      temperatureCelsius: form.temperatureCelsius,
      medications: form.medications,
      urineResult: form.urineResult,
      positiveFor: form.positiveFor,
      observation: form.observation,
      finalResult: form.finalResult,
      examinerSignatureName: form.examinerSignatureName,
      examDateTime: form.examDateTime,
      deviceNumber: form.deviceNumber,
      detectedValue: form.detectedValue,
      testNumber: form.testNumber,
      occurrences: form.occurrences,
    }

    try {
      const created = await createExam(payload)
      const finalExam = mode === 'finalized' ? await finalizeExam(created.id) : created
      navigate(`/exames/${finalExam.id}`)
    } catch (submitError) {
      setError(submitError instanceof Error ? submitError.message : 'Não foi possível salvar o exame.')
    }
  }

  const selectedCompany = companiesById.get(form.companyId) ?? '—'

  return (
    <section className="page-content exam-form-page">
      <div className="page-heading">
        <div>
          <div className="eyebrow page-eyebrow">CADASTRO</div>
          <h1>Novo exame</h1>
          <p>Preencha a ficha e gere o documento pronto para impressão.</p>
        </div>
        <button type="button" className="button button-secondary" onClick={() => navigate('/exames')}>Voltar</button>
      </div>

      <div className="exam-form-card">
        <div className="form-section-block">
          <label className="field field-full">
            <span>Tipo de exame</span>
            <select value={examType} onChange={(event) => setExamType(event.target.value as ExamType)}>
              {examTypeOptions.map((option) => (
                <option value={option.value} key={option.value}>{option.label}</option>
              ))}
            </select>
          </label>
        </div>

        <div className="form-section-block">
          <h3>Seleção do empregado/terceiro</h3>
          <label className="field field-full">
            <span>Digite nome, matrícula ou CPF</span>
            <input value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Digite nome, matrícula ou CPF" />
          </label>
          {search && (
            <div className="autocomplete-list">
              {employeeSearchResults.map((employee) => (
                <button key={employee.id} type="button" className="option-item" onClick={() => handleEmployeeSelect(employee)}>
                  <strong>{employee.fullName}</strong>
                  <small>{employee.registration} · {employee.cpf}</small>
                </button>
              ))}
            </div>
          )}

          {selectedEmployee && (
            <div className="selected-summary">
              <div><span>Nome</span><strong>{form.employeeName}</strong></div>
              <div><span>Empresa</span><strong>{selectedCompany}</strong></div>
              <div><span>Área</span><strong>{form.area || '—'}</strong></div>
              <div><span>Registro AC</span><strong>{form.employeeRegistration}</strong></div>
              <div><span>Contato</span><strong>{form.contact || '—'}</strong></div>
              <div><span>DN</span><strong>{form.employeeBirthDate || '—'}</strong></div>
            </div>
          )}
        </div>

        <div className="form-section-block">
          <h3>Examinador</h3>
          <label className="field field-full">
            <span>Nome do examinador</span>
            <select value={form.technicianId} onChange={(event) => handleTechnicianSelect(event.target.value)}>
              {TECHNICIANS.map((technician) => (
                <option value={technician.id} key={technician.id}>{technician.name}</option>
              ))}
            </select>
          </label>
          <div className="read-only-row">
            <span>COREN</span>
            <strong>{form.technicianCoren || '—'}</strong>
          </div>
        </div>

        <div className="form-section-block">
          <h3>Motivo do teste</h3>
          <label className="field field-full">
            <span>Motivo</span>
            <select value={form.reason} onChange={(event) => updateField('reason', event.target.value)}>
              {reasonOptions.map((reason) => <option value={reason} key={reason}>{reason}</option>)}
            </select>
          </label>
        </div>

        {examType === 'TOXICOLOGICO_URINA' ? (
          <div className="form-section-block">
            <h3>Coleta da urina</h3>
            <div className="form-grid">
              <label className="field">
                <span>Data da coleta</span>
                <input type="date" value={form.collectionDate} onChange={(event) => updateField('collectionDate', event.target.value)} />
              </label>
              <label className="field">
                <span>Hora da coleta</span>
                <input type="time" value={form.collectionTime} onChange={(event) => updateField('collectionTime', event.target.value)} />
              </label>
              <label className="field">
                <span>Temperatura (°C)</span>
                <input type="number" step="0.1" value={form.temperatureCelsius} onChange={(event) => updateField('temperatureCelsius', event.target.value)} />
              </label>
              <label className="field">
                <span>Medicamentos</span>
                <input value={form.medications} onChange={(event) => updateField('medications', event.target.value)} placeholder="Medicamentos que faz uso" />
              </label>
              <label className="field">
                <span>Resultado</span>
                <select value={form.urineResult} onChange={(event) => updateField('urineResult', event.target.value)}>
                  <option value="NEGATIVE">Negativo</option>
                  <option value="POSITIVE">Positivo</option>
                </select>
              </label>
              <label className="field">
                <span>Resultado final</span>
                <select value={form.finalResult} onChange={(event) => updateField('finalResult', event.target.value)}>
                  <option value="APTO">APTO</option>
                  <option value="INAPTO">INAPTO</option>
                </select>
              </label>
              {form.urineResult === 'POSITIVE' && (
                <label className="field field-full">
                  <span>Positivo, para:</span>
                  <input value={form.positiveFor} onChange={(event) => updateField('positiveFor', event.target.value)} placeholder="Descreva a substância" />
                </label>
              )}
              <label className="field field-full">
                <span>Observação</span>
                <textarea value={form.observation} onChange={(event) => updateField('observation', event.target.value)} rows={4} />
              </label>
            </div>
          </div>
        ) : (
          <div className="form-section-block">
            <h3>Dados do etilômetro</h3>
            <div className="form-grid">
              <label className="field">
                <span>Data e hora da realização</span>
                <input type="datetime-local" value={form.examDateTime} onChange={(event) => updateField('examDateTime', event.target.value)} />
              </label>
              <label className="field">
                <span>Nº do etilômetro</span>
                <input value={form.deviceNumber} onChange={(event) => updateField('deviceNumber', event.target.value)} />
              </label>
              <label className="field">
                <span>Valor detectado (mg/L)</span>
                <input value={form.detectedValue} onChange={(event) => updateField('detectedValue', event.target.value)} />
              </label>
              <label className="field">
                <span>Nº do teste</span>
                <input value={form.testNumber} onChange={(event) => updateField('testNumber', event.target.value)} />
              </label>
              <label className="field field-full">
                <span>Ocorrências</span>
                <textarea value={form.occurrences} onChange={(event) => updateField('occurrences', event.target.value)} rows={4} />
              </label>
              <label className="field field-full">
                <span>Resultado final</span>
                <select value={form.finalResult} onChange={(event) => updateField('finalResult', event.target.value)}>
                  <option value="APTO">APTO</option>
                  <option value="INAPTO">INAPTO</option>
                </select>
              </label>
            </div>
          </div>
        )}

        {error && <div className="error-banner">{error}</div>}

        <div className="exam-form-actions">
          <button type="button" className="button button-secondary" onClick={() => navigate('/exames')}>Cancelar</button>
          <button type="button" className="button button-primary" onClick={() => void submitExam('draft')}>Salvar rascunho</button>
          <button type="button" className="button button-primary" onClick={() => void submitExam('finalized')}>Finalizar exame</button>
        </div>
      </div>
    </section>
  )
}

function ExamDetailPage() {
  const navigate = useNavigate()
  const { id } = useParams()
  const [exam, setExam] = useState<ExamRecord | null>(null)

  useEffect(() => {
    void (async () => {
      if (!id) return
      const nextExam = await getExam(Number(id))
      setExam(nextExam)
    })()
  }, [id])

  if (!exam) {
    return <section className="page-content"><div className="empty-state compact"><h3>Carregando exame...</h3></div></section>
  }

  return (
    <section className="page-content exam-detail-page">
      <div className="page-heading">
        <div>
          <div className="eyebrow page-eyebrow">VISUALIZAÇÃO</div>
          <h1>Exame {exam.id}</h1>
          <p>{exam.examType === 'TOXICOLOGICO_URINA' ? 'Teste Toxicológico (Urina)' : 'Teste Etilômetro (Bafômetro)'}</p>
        </div>
        <div className="action-cluster">
          <button type="button" className="button button-secondary" onClick={() => navigate('/exames')}>Voltar</button>
          <button type="button" className="button button-primary" onClick={() => navigate(`/exames/${exam.id}/imprimir`)}>PDF</button>
        </div>
      </div>

      <div className="detail-summary">
        <div><span>Empregado</span><strong>{exam.employeeName}</strong></div>
        <div><span>Empresa</span><strong>{exam.companyName}</strong></div>
        <div><span>Examinador</span><strong>{exam.technicianName}</strong></div>
        <div><span>Motivo</span><strong>{exam.reason}</strong></div>
        <div><span>Resultado</span><strong>{exam.finalResult}</strong></div>
        <div><span>Status</span><strong>{exam.status}</strong></div>
      </div>

      <div className="detail-box">
        <h3>Dados do exame</h3>
        <div className="form-grid compact-grid">
          <div className="field"><span>Nome</span><strong>{exam.employeeName}</strong></div>
          <div className="field"><span>Empresa</span><strong>{exam.companyName}</strong></div>
          <div className="field"><span>Técnico</span><strong>{exam.technicianName}</strong></div>
          <div className="field"><span>Motivo</span><strong>{exam.reason}</strong></div>
          <div className="field"><span>Resultado final</span><strong>{exam.finalResult}</strong></div>
          <div className="field"><span>Status</span><strong>{exam.status}</strong></div>
        </div>
      </div>

      {exam.status === 'DRAFT' && (
        <div className="exam-form-actions detail-actions">
          <button type="button" className="button button-primary" onClick={() => void finalizeExam(exam.id).then(() => getExam(exam.id)).then(setExam)}>Finalizar</button>
          <button type="button" className="button button-secondary" onClick={() => void cancelExam(exam.id).then(() => getExam(exam.id)).then(setExam)}>Cancelar</button>
        </div>
      )}
    </section>
  )
}

function ExamPdfPage() {
  const { id } = useParams()
  const [error, setError] = useState('')
  const [downloading, setDownloading] = useState(false)
  const navigate = useNavigate()

  return (
    <section className="page-content">
      <div className="page-heading">
        <div>
          <div className="eyebrow page-eyebrow">DOCUMENTO</div>
          <h1>Exame {id}</h1>
          <p>Arquivo PDF gerado pelo servidor.</p>
        </div>
        <div className="action-cluster">
          <button type="button" className="button button-secondary" onClick={() => navigate(`/exames/${id}`)}>Voltar</button>
          <button
            type="button"
            className="button button-primary"
            disabled={!id || downloading}
            onClick={() => {
              if (!id) return
              setDownloading(true)
              setError('')
              void downloadExamPdf(Number(id))
                .catch((cause: unknown) => setError(cause instanceof Error ? cause.message : 'Não foi possível baixar o PDF.'))
                .finally(() => setDownloading(false))
            }}
          >
            <Download size={16} />
            {downloading ? 'Baixando...' : 'Baixar PDF'}
          </button>
        </div>
      </div>
      {error && <div className="form-error" role="alert">{error}</div>}
    </section>
  )
}

export default function App() {
  return <BrowserRouter><AuthProvider><Routes><Route path="/login" element={<LoginRoute />} /><Route path="/senha-obrigatoria" element={<ChangePasswordRoute />} /><Route path="/*" element={<AuthenticatedApp />} /></Routes></AuthProvider></BrowserRouter>
}
