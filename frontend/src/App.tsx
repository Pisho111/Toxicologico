import { useEffect, useMemo, useState } from 'react'
import {
  Link,
  Navigate,
  NavLink,
  Route,
  Routes,
  useLocation,
  useNavigate,
  useParams,
  useSearchParams,
  createBrowserRouter,
  RouterProvider,
} from 'react-router-dom'
import {
  ArrowRight,
  Check,
  ChevronLeft,
  CircleCheck,
  ClipboardList,
  Download,
  FileText,
  LayoutGrid,
  LogOut,
  Pencil,
  Plus,
  Printer,
  Search,
  ShieldCheck,
  Stethoscope,
  UsersRound,
  UserRound,
  UserRoundX,
  X,
} from 'lucide-react'
import { EmployeeDialog } from './components/EmployeeDialog'
import { EmployeeCombobox } from './components/EmployeeCombobox'
import { AdminUsersPage } from './components/auth/AdminUsersPage'
import { ChangePasswordPage } from './components/auth/ChangePasswordPage'
import { LoginPage } from './components/auth/LoginPage'
import { AttendanceFormPage, AttendancePrintPage, AttendancesPage } from './components/attendances/AttendancesPage'
import { RespiratorFitTestFormPage } from './components/RespiratorFitTestFormPage'
import { ComfortSurveysPage } from './components/comfort/ComfortSurveysPage'
import { useUnsavedChanges } from './hooks/useUnsavedChanges'
import { AuthProvider, useAuth } from './auth/AuthContext'
import { listCompanies } from './services/companies'
import { getDashboardStats } from './services/dashboard'
import { listTechnicians } from './services/technicians'
import { createEmployee, setEmployeeActive, updateEmployee } from './services/employees'
import type { Company } from './types/company'
import type { Technician } from './types/technician'
import { cancelExam, createExam, downloadExamPdf, finalizeExam, getExam, listExams, openExamPdfForPrint, prepareExamPdfWindow } from './services/examService'
import type { Employee, EmployeeInput } from './types/employee'
import type { CreateExamInput, ExamRecord, ExamType, UrineResult } from './types/exam'
import type { AttendanceRole } from './types/attendance'
import type { AuthUser } from './types/auth'
import './styles/global.css'
import './styles/comfort-surveys.css'
import './styles/sidebar-profile.css'

const navigation = [
  { label: 'Início', icon: LayoutGrid, path: '/' },
  { label: 'Empregados', icon: UsersRound, path: '/empregados' },
  { label: 'Atendimentos', icon: Stethoscope, path: '/atendimentos' },
  { label: 'Exames', icon: ClipboardList, path: '/exames' },
]
const roleLabels = { ADMIN: 'Administrador', MEDICO: 'Médico', ENFERMEIRO: 'Enfermeiro', FONOAUDIOLOGA: 'Fonoaudióloga' }

function useSidebarCollapsed() {
  const [collapsed, setCollapsed] = useState(() => {
    const saved = localStorage.getItem('sidebar-collapsed')
    return saved ? JSON.parse(saved) : false
  })

  useEffect(() => {
    localStorage.setItem('sidebar-collapsed', JSON.stringify(collapsed))
  }, [collapsed])

  return { collapsed, setCollapsed, toggle: () => setCollapsed((c: boolean) => !c) }
}

function usePermissions() {
  const { user } = useAuth()
  const role = user?.role
  return {
    canManagePeople: role === 'ADMIN' || role === 'ENFERMEIRO',
    canViewPeople: role === 'ADMIN' || role === 'MEDICO' || role === 'ENFERMEIRO',
    canViewComfortSurvey: role === 'ADMIN' || role === 'FONOAUDIOLOGA',
  }
}

let companiesById = new Map<string, string>()

function useReferenceData() {
  const [companies, setCompanies] = useState<Company[]>([])
  const [technicians, setTechnicians] = useState<Technician[]>([])
  const [loadError, setLoadError] = useState('')

  useEffect(() => {
    let cancelled = false
    void (async () => {
      try {
        const [loadedCompanies, loadedTechnicians] = await Promise.all([listCompanies(), listTechnicians()])
        if (cancelled) return
        companiesById = new Map(loadedCompanies.map((company) => [company.id, company.name]))
        setCompanies(loadedCompanies)
        setTechnicians(loadedTechnicians)
      } catch (error) {
        if (!cancelled) setLoadError(error instanceof Error ? error.message : 'Não foi possível carregar dados de apoio.')
      }
    })()
    return () => { cancelled = true }
  }, [])

  return { companies, technicians, loadError }
}
const examTypeOptions: Array<{ value: ExamType | 'RESPIRATOR_FIT_TEST'; label: string; href?: string }> = [
  { value: 'TOXICOLOGICO_URINA', label: 'Teste Toxicológico (Urina)' },
  { value: 'ETILOMETRO', label: 'Teste Etilômetro (Bafômetro)' },
  { value: 'RESPIRATOR_FIT_TEST', label: 'Ensaio de Vedação Qualitativo de EPR', href: '/exames/novo/epr' },
]
const reasonOptions = ['Admissional', 'Sorteio', 'Rotina', 'Spot/Parada', 'Atividades especiais', 'Veículos leves/Carretas']

function HomePage() {
  const [stats, setStats] = useState<Awaited<ReturnType<typeof getDashboardStats>> | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let cancelled = false
    void (async () => {
      try {
        const loaded = await getDashboardStats()
        if (!cancelled) setStats(loaded)
      } catch (loadError) {
        if (!cancelled) setError(loadError instanceof Error ? loadError.message : 'Não foi possível carregar o painel.')
      } finally {
        if (!cancelled) setLoading(false)
      }
    })()
    return () => { cancelled = true }
  }, [])

  const cards = [
    { label: 'Exames registrados', value: stats?.totalExams ?? 0, note: `${stats?.finalizedExams ?? 0} finalizados`, icon: ClipboardList, to: '/exames' },
    { label: 'Rascunhos abertos', value: stats?.draftExams ?? 0, note: 'aguardando finalização', icon: FileText, to: '/exames' },
    { label: 'Atendimentos em aberto', value: stats?.openAttendances ?? 0, note: `${stats?.dischargedAttendances ?? 0} com alta`, icon: Stethoscope, to: '/atendimentos' },
    { label: 'Empregados ativos', value: stats?.activeEmployees ?? 0, note: `${stats?.inactiveEmployees ?? 0} inativos`, icon: UsersRound, to: '/empregados' },
  ]

  return (
    <section className="page-content">
      <div className="page-heading">
        <div>
          <div className="eyebrow page-eyebrow">PAINEL OPERACIONAL</div>
          <h1>Início</h1>
          <p>Visão geral da rotina de gestão ocupacional.</p>
        </div>
      </div>

      {error && <div className="error-banner" role="alert">{error}</div>}

      {loading ? (
        <div className="skeleton-row" aria-busy="true">
          {Array.from({ length: 4 }).map((_, index) => <span key={index} className="skeleton" style={{ width: `${70 - index * 6}%` }} />)}
        </div>
      ) : (
        <>
          <div className="metrics-row" aria-label="Indicadores operacionais">
            {cards.map((card) => (
              <Link className="metric metric-clickable" to={card.to} key={card.label}>
                <span className="metric-icon"><card.icon size={18} /></span>
                <div><span>{card.label}</span><strong>{String(card.value).padStart(2, '0')}</strong></div>
                <span className="metric-note">{card.note}</span>
              </Link>
            ))}
          </div>

          {stats && stats.cancelledExams > 0 && (
            <p className="home-note"><CircleCheck size={15} /> {stats.cancelledExams} {stats.cancelledExams === 1 ? 'exame cancelado' : 'exames cancelados'} no histórico.</p>
          )}

          <section className="directory-section">
            <div className="directory-heading">
              <div><h2>Atalhos da rotina</h2><p>Ações mais usadas na operação diária.</p></div>
            </div>
            <div className="home-actions">
              <Link className="home-action" to="/exames/novo"><ClipboardList size={18} /><div><strong>Registrar exame</strong><small>Toxicológico ou etilômetro</small></div><ArrowRight size={16} /></Link>
              <Link className="home-action" to="/atendimentos/novo"><Stethoscope size={18} /><div><strong>Novo atendimento</strong><small>Ambulatorial ou emergência</small></div><ArrowRight size={16} /></Link>
              <Link className="home-action" to="/empregados"><UsersRound size={18} /><div><strong>Consultar empregados</strong><small>Busca por nome, matrícula ou CPF</small></div><ArrowRight size={16} /></Link>
            </div>
          </section>
        </>
      )}
    </section>
  )
}

function AppShell() {
  const location = useLocation()
  const { user, signOut } = useAuth()
  const attendanceRole: AttendanceRole = user!.role === 'ADMIN' ? 'ADMIN' : user!.role === 'MEDICO' ? 'DOCTOR' : 'NURSING'
  const isFono = user!.role === 'FONOAUDIOLOGA'
  const { canViewComfortSurvey } = usePermissions()
  const { collapsed, toggle } = useSidebarCollapsed()
  const sidebarWidth = collapsed ? 72 : 252

  const menuItems = user!.role === 'ADMIN'
    ? [
        ...navigation,
        { label: 'Fonoaudiologia', icon: UsersRound, path: '/fonoaudiologia' },
        { label: 'Usuários', icon: ShieldCheck, path: '/admin/users' },
        { label: 'Auditoria', icon: FileText, path: '/admin/audit' },
        { label: 'Perfil', icon: UserRound, path: '/perfil' },
      ]
    : isFono
      ? [{ label: 'Fonoaudiologia', icon: UsersRound, path: '/fonoaudiologia' }, { label: 'Perfil', icon: UserRound, path: '/perfil' }]
      : canViewComfortSurvey
        ? [...navigation, { label: 'Fonoaudiologia', icon: UsersRound, path: '/fonoaudiologia' }, { label: 'Perfil', icon: UserRound, path: '/perfil' }]
        : [...navigation, { label: 'Perfil', icon: UserRound, path: '/perfil' }]

  const crumb = location.pathname.startsWith('/atendimentos')
    ? 'Atendimentos'
    : location.pathname.startsWith('/exames')
      ? 'Exames'
      : location.pathname.startsWith('/empregados')
        ? 'Empregados'
        : location.pathname.startsWith('/fonoaudiologia')
          ? 'Fonoaudiologia'
          : 'Início'

  return (
    <div className="app-shell" data-sidebar-width={sidebarWidth}>
      <aside className={`sidebar${collapsed ? ' collapsed' : ''}`} style={{ width: sidebarWidth } as React.CSSProperties}>
        <Link className="brand" to="/" aria-label="Posto Médico">
          <span className="brand-mark"><span /><span /><span /></span>
          <span className="brand-wordmark">Posto Médico<small>GESTÃO OCUPACIONAL</small></span>
        </Link>

        <button
          className="sidebar-toggle"
          type="button"
          aria-label={collapsed ? 'Expandir menu' : 'Recolher menu'}
          onClick={toggle}
          title={collapsed ? 'Expandir menu' : 'Recolher menu'}
        >
          <ChevronLeft size={18} style={{ transform: collapsed ? 'rotate(180deg)' : 'rotate(0deg)' }} />
        </button>

        {!collapsed && <div className="nav-caption">MENU PRINCIPAL</div>}
        <nav className="main-nav" aria-label="Navegação principal">
          {menuItems.map(({ label, icon: Icon, path }) => (
            <NavLink
              className={({ isActive }) => `nav-item${isActive && path !== '/' ? ' nav-active' : ''}`}
              to={path!}
              key={label}
            >
              <Icon size={18} strokeWidth={1.8} />
              {!collapsed && <span>{label}</span>}
              {label === 'Empregados' && !collapsed && <span className="nav-indicator" />}
            </NavLink>
          ))}
        </nav>

        <div className="sidebar-bottom">
          <div className="profile-row">
            <span className="avatar">{user!.fullName.split(/\s+/).slice(0, 2).map((part) => part[0]).join('').toUpperCase()}</span>
            {!collapsed && <span className="profile-copy"><strong>{user!.fullName}</strong><small>{roleLabels[user!.role]}</small></span>}
            <button className="logout-button" type="button" title="Sair" aria-label="Sair" onClick={() => void signOut()}><LogOut size={17} /></button>
          </div>
        </div>
      </aside>

      <main className="main-area" style={{ marginLeft: sidebarWidth } as React.CSSProperties}>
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
          <Route path="/fonoaudiologia" element={<ComfortSurveysPage />} />
          <Route path="/exames/novo" element={<ExamFormPage />} />
          <Route path="/exames/novo/epr" element={<RespiratorFitTestFormPage />} />
          <Route path="/exames/:id" element={<ExamDetailPage />} />
          <Route path="/exames/:id/imprimir" element={<ExamPdfPage />} />
          <Route path="/" element={<HomePage />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </div>
  )
}

function ProfilePage({ user }: { user: AuthUser }) {
  const navigate = useNavigate()
  return (
    <section className="page-content profile-page">
      <div className="page-heading">
        <div>
          <div className="eyebrow page-eyebrow">IDENTIDADE</div>
          <h1>Perfil</h1>
          <p>Dados da sua identidade e acesso individual.</p>
        </div>
      </div>

      <section className="profile-sections">
        <article className="profile-card">
          <header className="profile-card-header">
            <div className="profile-avatar">{user.fullName.split(/\s+/).slice(0, 2).map((part) => part[0]).join('').toUpperCase()}</div>
            <div>
              <h2>{user.fullName}</h2>
              <p className="profile-role">{roleLabels[user.role]}</p>
            </div>
          </header>
          <dl className="profile-fields">
            <div><dt>E-mail</dt><dd>{user.email}</dd></div>
            <div><dt>Registro de acesso</dt><dd>{user.accessRegistration}</dd></div>
          </dl>
        </article>

        <article className="profile-card">
          <h3 className="profile-card-title">Informações profissionais</h3>
          <dl className="profile-fields">
            <div><dt>Tipo profissional</dt><dd>{user.professionalType}</dd></div>
            {user.professionalRegistration && (
              <div><dt>Registro profissional</dt><dd>{user.professionalRegistration}{user.professionalRegistrationState && ` / ${user.professionalRegistrationState}`}</dd></div>
            )}
          </dl>
        </article>

        <article className="profile-card profile-security">
          <h3 className="profile-card-title">Segurança da conta</h3>
          <p className="profile-security-hint">Altere sua senha periodicamente para manter sua conta segura.</p>
          <button className="button button-secondary" type="button" onClick={() => navigate('/senha-obrigatoria')}>
            Alterar senha
          </button>
        </article>
      </section>
    </section>
  )
}

function AuthenticatedApp() {
  const location = useLocation()
  const { user, loading } = useAuth()
  if (loading) return <main className="auth-screen"><p>Verificando sessão…</p></main>
  if (!user) return <Navigate to="/login" state={{ from: location.pathname }} replace />
  if (user.mustChangePassword && location.pathname !== '/senha-obrigatoria') return <Navigate to="/senha-obrigatoria" replace />
  if (location.pathname.startsWith('/admin/') && user.role !== 'ADMIN') return <Navigate to="/" replace />
  return <AppShell />
}

function LoginRoute() {
  const navigate = useNavigate()
  const { user, loading } = useAuth()
  if (loading) return <main className="auth-screen"><p>Verificando sessão…</p></main>
  if (user) return <Navigate to={user.mustChangePassword ? '/senha-obrigatoria' : '/'} replace />
  return <LoginPage onSuccess={(signedInUser) => navigate(signedInUser.mustChangePassword ? '/senha-obrigatoria' : '/', { replace: true })} />
}

function ChangePasswordRoute() {
  const { user, loading } = useAuth()
  if (loading) return <main className="auth-screen"><p>Verificando sessão…</p></main>
  if (!user) return <Navigate to="/login" replace />
  return <ChangePasswordPage />
}

function EmployeesPage() {
  const { canManagePeople } = usePermissions()
  const [searchParams] = useSearchParams()
  const emptyMode = searchParams.get('empty') === '1'
  const { companies } = useReferenceData()
  const [pageData, setPageData] = useState<{ content: Employee[]; totalElements: number; totalPages: number; totalActive: number; totalInactive: number } | null>(null)
  const [query, setQuery] = useState('')
  const [activeFilter, setActiveFilter] = useState<'' | 'active' | 'inactive'>('')
  const [pageNumber, setPageNumber] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [editing, setEditing] = useState<Employee | null>(null)
  const [dialogOpen, setDialogOpen] = useState(false)
  const [notice, setNotice] = useState('')
  const [saving, setSaving] = useState(false)

  useEffect(() => {
    if (!notice) return
    const timeout = window.setTimeout(() => setNotice(''), 3200)
    return () => window.clearTimeout(timeout)
  }, [notice])

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    setError('')
    const handle = window.setTimeout(() => {
      void (async () => {
        try {
          const result = await searchEmployeesPage(emptyMode, query, activeFilter, pageNumber)
          if (cancelled) return
          setPageData(result)
        } catch (loadError) {
          if (!cancelled) setError(loadError instanceof Error ? loadError.message : 'Não foi possível carregar os empregados.')
        } finally {
          if (!cancelled) setLoading(false)
        }
      })()
    }, 300)
    return () => { cancelled = true; window.clearTimeout(handle) }
  }, [emptyMode, query, activeFilter, pageNumber])

  async function saveEmployee(input: EmployeeInput) {
    setSaving(true)
    try {
      if (editing) {
        await updateEmployee(editing.id, input)
        setNotice('Alterações do empregado salvas.')
      } else {
        await createEmployee(input)
        setNotice('Empregado cadastrado com sucesso.')
      }
      setDialogOpen(false)
      setEditing(null)
      const result = await searchEmployeesPage(emptyMode, query, activeFilter, pageNumber)
      setPageData(result)
    } catch (saveError) {
      setError(saveError instanceof Error ? saveError.message : 'Não foi possível salvar o empregado.')
    } finally {
      setSaving(false)
    }
  }

  async function toggleEmployee(employee: Employee) {
    try {
      await setEmployeeActive(employee.id, !employee.active)
      setNotice(employee.active ? 'Empregado inativado.' : 'Empregado ativado.')
      const result = await searchEmployeesPage(emptyMode, query, activeFilter, pageNumber)
      setPageData(result)
    } catch (toggleError) {
      setError(toggleError instanceof Error ? toggleError.message : 'Não foi possível alterar a situação do empregado.')
    }
  }

  const employees = pageData?.content ?? []
  const companiesList = companies

  return (
    <section className="page-content">
      <div className="page-heading">
        <div>
          <div className="eyebrow page-eyebrow">PESSOAS & VÍNCULOS</div>
          <h1>Empregados</h1>
          <p>Organize os cadastros e acompanhe os vínculos da sua operação.</p>
        </div>
        {canManagePeople && (
          <button className="button button-primary new-employee-button" type="button" onClick={() => { setEditing(null); setDialogOpen(true) }}>
            <Plus size={18} strokeWidth={2.4} /> Novo empregado
          </button>
        )}
      </div>

      <div className="metrics-row" aria-label="Resumo de empregados">
        <article className="metric metric-total"><span className="metric-icon"><UsersRound size={18} /></span><div><span>Total de empregados</span><strong>{String(pageData ? (pageData.totalActive + pageData.totalInactive) : 0).padStart(2, '0')}</strong></div><span className="metric-note">cadastros</span></article>
        <article className="metric"><span className="metric-icon metric-icon-active"><CircleCheck size={18} /></span><div><span>Ativos</span><strong>{String(pageData?.totalActive ?? 0).padStart(2, '0')}</strong></div><span className="metric-note">no quadro</span></article>
        <article className="metric"><span className="metric-icon metric-icon-inactive"><UserRoundX size={18} /></span><div><span>Inativos</span><strong>{String(pageData?.totalInactive ?? 0).padStart(2, '0')}</strong></div><span className="metric-note">desligados</span></article>
      </div>

      <section className="directory-section" aria-labelledby="directory-title">
        <div className="directory-heading">
          <div><h2 id="directory-title">Diretório de empregados</h2><p>Busque por nome, matrícula ou CPF. A consulta é feita no servidor.</p></div>
          <span className="record-count">{pageData ? pageData.totalElements : 0} {pageData?.totalElements === 1 ? 'registro' : 'registros'}</span>
        </div>

        <div className="table-toolbar">
          <label className="search-field">
            <Search size={18} />
            <input aria-label="Pesquisar empregados" value={query} onChange={(event) => { setQuery(event.target.value); setPageNumber(0) }} placeholder="Buscar por nome, matrícula ou CPF" />
            {query && <button type="button" onClick={() => { setQuery(''); setPageNumber(0) }} aria-label="Limpar pesquisa"><X size={15} /></button>}
          </label>
          <div className="segmented-control" aria-label="Filtro de situação">
            {(['', 'active', 'inactive'] as const).map((option) => (
              <button key={option} type="button" className={activeFilter === option ? 'active' : ''} onClick={() => { setActiveFilter(option); setPageNumber(0) }}>
                {option === '' ? 'Todos' : option === 'active' ? 'Ativos' : 'Inativos'}
              </button>
            ))}
          </div>
        </div>

        {error && <div className="error-banner" role="alert">{error}<button type="button" onClick={() => setError('')} aria-label="Dispensar erro"><X size={15} /></button></div>}

        {loading ? (
          <div className="skeleton-row" aria-busy="true">
            {Array.from({ length: 6 }).map((_, index) => <span key={index} className="skeleton" style={{ width: `${88 - index * 7}%` }} />)}
          </div>
        ) : employees.length === 0 ? (
          <div className="empty-state">
            <div className="empty-illustration"><span className="empty-ring"><UsersRound size={26} /></span><span className="empty-plus"><Plus size={13} /></span></div>
            <h3>{query ? 'Nenhum resultado encontrado' : 'Nenhum empregado cadastrado'}</h3>
            <p>{query ? 'Revise o nome, a matrícula ou o CPF pesquisado.' : 'Comece adicionando a primeira pessoa ao quadro da sua empresa.'}</p>
            {!query && canManagePeople && <button className="button button-primary" type="button" onClick={() => { setEditing(null); setDialogOpen(true) }}><Plus size={17} /> Cadastrar primeiro empregado</button>}
          </div>
        ) : (
          <div className="table-scroll">
            <table className="employee-table">
              <thead><tr><th>EMPREGADO</th><th>MATRÍCULA</th><th>EMPRESA</th><th>ÁREA</th><th>CPF</th><th>TELEFONE</th><th>SITUAÇÃO</th><th><span className="sr-only">Ações</span></th></tr></thead>
              <tbody>{employees.map((employee) => (
                <tr key={employee.id}>
                  <td><div className="employee-name"><span className={`employee-avatar employee-avatar-${employee.id.slice(-1)}`}>{employee.fullName.split(' ').map((part) => part[0]).slice(0, 2).join('')}</span><div><strong>{employee.fullName}</strong><span>{employee.position || 'Cargo não informado'}</span></div></div></td>
                  <td><span className="registration-code">{employee.registration}</span></td>
                  <td><span className="company-name">{companiesById.get(employee.companyId) ?? 'Empresa não encontrada'}</span></td>
                  <td className="muted-cell">{employee.area ?? 'Sem área definida'}</td>
                  <td className="muted-cell">{employee.cpf}</td>
                  <td className="muted-cell">{employee.phone || '—'}</td>
                  <td><span className={`status-badge ${employee.active ? 'status-active' : 'status-inactive'}`}><span />{employee.active ? 'Ativo' : 'Inativo'}</span></td>
                  <td>{canManagePeople && <div className="row-actions">
                    <button className="icon-button row-action" type="button" onClick={() => { setEditing(employee); setDialogOpen(true) }} title="Editar empregado" aria-label={`Editar ${employee.fullName}`}><Pencil size={16} /></button>
                    <button className={`icon-button row-action ${employee.active ? 'deactivate-action' : 'activate-action'}`} type="button" onClick={() => void toggleEmployee(employee)} title={employee.active ? 'Inativar empregado' : 'Ativar empregado'} aria-label={employee.active ? `Inativar ${employee.fullName}` : `Ativar ${employee.fullName}`}>{employee.active ? <UserRoundX size={16} /> : <Check size={17} />}</button>
                  </div>}</td>
                </tr>
              ))}</tbody>
            </table>
            <div className="pagination">
              <span className="pagination-info">Exibindo <strong>{employees.length}</strong> de <strong>{pageData?.totalElements ?? 0}</strong></span>
              <button type="button" disabled={pageNumber === 0} onClick={() => setPageNumber((n) => n - 1)} aria-label="Página anterior">‹</button>
              <span className="pagination-ellipsis">Página {pageNumber + 1} de {Math.max(pageData?.totalPages ?? 1, 1)}</span>
              <button type="button" disabled={pageNumber + 1 >= (pageData?.totalPages ?? 1)} onClick={() => setPageNumber((n) => n + 1)} aria-label="Próxima página">›</button>
            </div>
          </div>
        )}
      </section>

      {notice && <div className="toast" role="status"><span className="toast-check"><Check size={15} /></span>{notice}<button type="button" onClick={() => setNotice('')} aria-label="Dispensar notificação"><X size={15} /></button></div>}
      {dialogOpen && <EmployeeDialog employee={editing} companies={companiesList} saving={saving} onClose={() => { setDialogOpen(false); setEditing(null) }} onSave={(input) => void saveEmployee(input)} />}
    </section>
  )
}

async function searchEmployeesPage(emptyMode: boolean, query: string, activeFilter: string, pageNumber: number) {
  if (emptyMode) return { content: [] as Employee[], totalElements: 0, totalPages: 1, totalActive: 0, totalInactive: 0 }
  const { searchEmployees } = await import('./services/employees')
  return searchEmployees({
    query: query.trim() || undefined,
    active: activeFilter === '' ? undefined : activeFilter === 'active',
    page: pageNumber,
    size: 20,
  })
}

function ExamsPage() {
  const navigate = useNavigate()
  const [exams, setExams] = useState<ExamRecord[]>([])
  const [filter, setFilter] = useState<'ALL' | ExamType>('ALL')
  const [statusFilter, setStatusFilter] = useState<'ALL' | 'DRAFT' | 'FINALIZED' | 'CANCELLED'>('ALL')
  const [query, setQuery] = useState('')
  const [page, setPage] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [finalizingId, setFinalizingId] = useState<number | null>(null)

  const PAGE_SIZE = 15

  useEffect(() => {
    if (!notice) return
    const timeout = window.setTimeout(() => setNotice(''), 3200)
    return () => window.clearTimeout(timeout)
  }, [notice])

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    setError('')
    void (async () => {
      try {
        const rows = await listExams()
        if (!cancelled) setExams(rows)
      } catch (loadError) {
        if (!cancelled) setError(loadError instanceof Error ? loadError.message : 'Não foi possível carregar os exames.')
      } finally {
        if (!cancelled) setLoading(false)
      }
    })()
    return () => { cancelled = true }
  }, [])

  const filteredExams = useMemo(() => {
    const q = query.trim().toLowerCase()
    return exams.filter((exam) => {
      if (filter !== 'ALL' && exam.examType !== filter) return false
      if (statusFilter !== 'ALL' && exam.status !== statusFilter) return false
      if (!q) return true
      return [exam.employeeName, exam.companyName, exam.technicianName, exam.reason]
        .some((value) => value.toLowerCase().includes(q))
    })
  }, [exams, filter, statusFilter, query])

  useEffect(() => { setPage(0) }, [filter, statusFilter, query])

  const totalPages = Math.max(1, Math.ceil(filteredExams.length / PAGE_SIZE))
  const pageExams = filteredExams.slice(page * PAGE_SIZE, (page + 1) * PAGE_SIZE)

  async function handleFinalize(id: number) {
    const popup = prepareExamPdfWindow()
    try {
      setFinalizingId(id)
      setNotice('Finalizando exame e preparando documento...')
      const updated = await finalizeExam(id)
      setExams((current) => current.map((exam) => exam.id === updated.id ? updated : exam))
      const opened = await openExamPdfForPrint(updated.id, popup)
      setNotice(opened
        ? 'Exame finalizado. Documento gerado e salvo com sucesso.'
        : 'Exame finalizado. Documento gerado e salvo com sucesso. Use PDF para visualizar e imprimir.')
    } catch (actionError) {
      popup?.close()
      setError(actionError instanceof Error ? actionError.message : 'Não foi possível finalizar o exame.')
    } finally {
      setFinalizingId(null)
    }
  }

  async function handleCancel(id: number) {
    try {
      const updated = await cancelExam(id)
      setExams((current) => current.map((exam) => exam.id === updated.id ? updated : exam))
      setNotice('Exame cancelado.')
    } catch (actionError) {
      setError(actionError instanceof Error ? actionError.message : 'Não foi possível cancelar o exame.')
    }
  }

  const statusBadge = (status: string) =>
    status === 'FINALIZED' ? 'status-active' : status === 'CANCELLED' ? 'status-inactive' : 'status-draft'

  return (
    <section className="page-content exam-page">
      <div className="page-heading">
        <div>
          <div className="eyebrow page-eyebrow">DOCUMENTOS & TESTES</div>
          <h1>Exames</h1>
          <p>Gerencie a rotina de exames toxicológicos, etilômetro e ensaio de vedação de EPR.</p>
        </div>
        <button className="button button-primary new-employee-button" type="button" onClick={() => navigate('/exames/novo')}>
          <Plus size={18} strokeWidth={2.4} /> Novo exame
        </button>
      </div>

      <div className="exam-toolbar">
        <div className="segmented-control" aria-label="Filtros do módulo de exames">
          {(['ALL', 'TOXICOLOGICO_URINA', 'ETILOMETRO', 'RESPIRATOR_FIT_TEST'] as const).map((option) => (
            <button
              key={option}
              type="button"
              className={filter === option ? 'active' : ''}
              onClick={() => setFilter(option)}
            >
              {option === 'ALL' ? 'Todos' : option === 'TOXICOLOGICO_URINA' ? 'Toxicológico' : option === 'ETILOMETRO' ? 'Etilômetro' : 'EPR'}
            </button>
          ))}
        </div>
        <div className="segmented-control" aria-label="Filtro de situação">
          {(['ALL', 'DRAFT', 'FINALIZED', 'CANCELLED'] as const).map((option) => (
            <button key={option} type="button" className={statusFilter === option ? 'active' : ''} onClick={() => setStatusFilter(option)}>
              {option === 'ALL' ? 'Situação: todas' : option === 'DRAFT' ? 'Rascunhos' : option === 'FINALIZED' ? 'Finalizados' : 'Cancelados'}
            </button>
          ))}
        </div>
        <label className="search-field" style={{ maxWidth: 320 }}>
          <Search size={18} />
          <input aria-label="Pesquisar exames" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Empregado, empresa, técnico ou motivo" />
          {query && <button type="button" onClick={() => setQuery('')} aria-label="Limpar pesquisa"><X size={15} /></button>}
        </label>
      </div>

      {error && <div className="error-banner" role="alert">{error}<button type="button" onClick={() => setError('')} aria-label="Dispensar erro"><X size={15} /></button></div>}

      <section className="directory-section">
        <div className="directory-heading">
          <div><h2>Lista de exames</h2><p>Registros do módulo e estado operacional atual.</p></div>
          <span className="record-count">{filteredExams.length} {filteredExams.length === 1 ? 'registro' : 'registros'}</span>
        </div>

        {loading ? (
          <div className="skeleton-row" aria-busy="true">
            {Array.from({ length: 6 }).map((_, index) => <span key={index} className="skeleton" style={{ width: `${86 - index * 6}%` }} />)}
          </div>
        ) : pageExams.length === 0 ? (
          <div className="empty-state compact">
            <h3>{query || filter !== 'ALL' || statusFilter !== 'ALL' ? 'Nenhum exame encontrado' : 'Nenhum exame registrado'}</h3>
            <p>{query || filter !== 'ALL' || statusFilter !== 'ALL' ? 'Revise os filtros aplicados.' : 'Cadastre o primeiro teste para iniciar a rotina.'}</p>
          </div>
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
                {pageExams.map((exam) => (
                  <tr key={exam.id}>
                    <td>{new Date(exam.performedAt || exam.createdAt).toLocaleDateString('pt-BR')}</td>
                    <td>{exam.examType === 'TOXICOLOGICO_URINA' ? 'Toxicológico' : exam.examType === 'RESPIRATOR_FIT_TEST' ? 'Ensaio de Vedação EPR' : 'Etilômetro'}</td>
                    <td>{exam.employeeName}</td>
                    <td>{exam.companyName}</td>
                    <td>{exam.technicianName}</td>
                    <td>{exam.reason}</td>
                    <td>{exam.finalResult}</td>
                    <td><span className={`status-badge ${statusBadge(exam.status)}`}><span />{exam.status === 'FINALIZED' ? 'Finalizado' : exam.status === 'CANCELLED' ? 'Cancelado' : 'Rascunho'}</span></td>
                    <td>
                      <div className="row-actions exam-actions">
                        <button type="button" className="button button-secondary small-button" onClick={() => navigate(`/exames/${exam.id}`)}>Visualizar</button>
                        {exam.status === 'DRAFT' && <button type="button" className="button button-primary small-button" disabled={finalizingId === exam.id} onClick={() => void handleFinalize(exam.id)}>{finalizingId === exam.id ? 'Finalizando...' : 'Finalizar'}</button>}
                        {exam.status !== 'FINALIZED' && <button type="button" className="button button-secondary small-button" onClick={() => void handleCancel(exam.id)}>Cancelar</button>}
                        {exam.status === 'FINALIZED' && <button type="button" className="button button-secondary small-button" onClick={() => navigate(`/exames/${exam.id}/imprimir`)}>PDF</button>}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
            <div className="pagination">
              <span className="pagination-info">Exibindo <strong>{pageExams.length}</strong> de <strong>{filteredExams.length}</strong> exames</span>
              <button type="button" disabled={page === 0} onClick={() => setPage((n) => n - 1)} aria-label="Página anterior">‹</button>
              <span className="pagination-ellipsis">Página {page + 1} de {totalPages}</span>
              <button type="button" disabled={page + 1 >= totalPages} onClick={() => setPage((n) => n + 1)} aria-label="Próxima página">›</button>
            </div>
          </div>
        )}
      </section>

      {notice && <div className="toast" role="status"><span className="toast-check"><Check size={15} /></span>{notice}<button type="button" onClick={() => setNotice('')} aria-label="Dispensar notificação"><X size={15} /></button></div>}
    </section>
  )
}

function ExamFormPage() {
  const navigate = useNavigate()
  const { technicians } = useReferenceData()
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)
  const [examType, setExamType] = useState<ExamType>('TOXICOLOGICO_URINA')
  const [selectedEmployee, setSelectedEmployee] = useState<Employee | null>(null)
  const [dirty, setDirty] = useState(false)
  const [form, setForm] = useState(() => ({
    technicianId: '',
    technicianName: '',
    technicianCoren: '',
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
  }))

  useEffect(() => {
    const first = technicians[0]
    if (first && !form.technicianId) {
      setForm((current) => ({ ...current, technicianId: first.id, technicianName: first.name, technicianCoren: first.coren }))
    }
  }, [technicians, form.technicianId])

  function updateField(key: string, value: string) {
    setDirty(true)
    setForm((current) => ({ ...current, [key]: value }))
  }

  function handleTechnicianSelect(technicianId: string) {
    setDirty(true)
    const technician = technicians.find((item) => item.id === technicianId) ?? null
    setForm((current) => ({
      ...current,
      technicianId: technician?.id ?? '',
      technicianName: technician?.name ?? '',
      technicianCoren: technician?.coren ?? '',
    }))
  }

  useUnsavedChanges(dirty)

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
      employeeId: selectedEmployee.id,
      employeeName: selectedEmployee.fullName,
      employeeRegistration: selectedEmployee.registration,
      employeeCpf: selectedEmployee.cpf,
      employeeBirthDate: selectedEmployee.birthDate,
      companyId: selectedEmployee.companyId,
      companyName: companiesById.get(selectedEmployee.companyId) ?? 'Empresa não informada',
      area: selectedEmployee.area,
      contact: selectedEmployee.phone || '',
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

    const popup = mode === 'finalized' ? prepareExamPdfWindow() : null
    try {
      setSaving(true)
      const created = await createExam(payload)
      const finalExam = mode === 'finalized' ? await finalizeExam(created.id) : created
      setDirty(false)
      if (mode === 'finalized') await openExamPdfForPrint(finalExam.id, popup)
      navigate(`/exames/${finalExam.id}`)
    } catch (submitError) {
      popup?.close()
      setError(submitError instanceof Error ? submitError.message : 'Não foi possível salvar o exame.')
    } finally {
      setSaving(false)
    }
  }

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
          <EmployeeCombobox
            selected={selectedEmployee}
            onSelect={(employee) => { setDirty(true); setSelectedEmployee(employee) }}
            onClear={() => { setDirty(true); setSelectedEmployee(null) }}
            label="Empregado"
            hint="busca no servidor por nome, matrícula ou CPF"
          />
          {selectedEmployee && (
            <div className="selected-summary">
              <div><span>Empresa</span><strong>{companiesById.get(selectedEmployee.companyId) ?? '—'}</strong></div>
              <div><span>Área</span><strong>{selectedEmployee.area || '—'}</strong></div>
              <div><span>Contato</span><strong>{selectedEmployee.phone || '—'}</strong></div>
              <div><span>DN</span><strong>{selectedEmployee.birthDate || '—'}</strong></div>
            </div>
          )}
        </div>

        <div className="form-section-block">
          <h3>Examinador</h3>
          <label className="field field-full">
            <span>Nome do examinador</span>
            <select value={form.technicianId} onChange={(event) => handleTechnicianSelect(event.target.value)}>
              {technicians.length === 0 && <option value="">Carregando…</option>}
              {technicians.map((technician) => (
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
              <label className="field"><span>Data da coleta</span><input type="date" value={form.collectionDate} onChange={(event) => updateField('collectionDate', event.target.value)} /></label>
              <label className="field"><span>Hora da coleta</span><input type="time" value={form.collectionTime} onChange={(event) => updateField('collectionTime', event.target.value)} /></label>
              <label className="field"><span>Temperatura (°C)</span><input type="number" step="0.1" value={form.temperatureCelsius} onChange={(event) => updateField('temperatureCelsius', event.target.value)} /></label>
              <label className="field"><span>Medicamentos</span><input value={form.medications} onChange={(event) => updateField('medications', event.target.value)} placeholder="Medicamentos que faz uso" /></label>
              <label className="field"><span>Resultado</span><select value={form.urineResult} onChange={(event) => updateField('urineResult', event.target.value)}><option value="NEGATIVE">Negativo</option><option value="POSITIVE">Positivo</option></select></label>
              <label className="field"><span>Resultado final</span><select value={form.finalResult} onChange={(event) => updateField('finalResult', event.target.value)}><option value="APTO">APTO</option><option value="INAPTO">INAPTO</option></select></label>
              {form.urineResult === 'POSITIVE' && (
                <label className="field field-full"><span>Positivo, para:</span><input value={form.positiveFor} onChange={(event) => updateField('positiveFor', event.target.value)} placeholder="Descreva a substância" /></label>
              )}
              <label className="field field-full"><span>Observação</span><textarea value={form.observation} onChange={(event) => updateField('observation', event.target.value)} rows={4} /></label>
              <label className="field field-full"><span>Assinatura do examinador (nome)</span><input value={form.examinerSignatureName} onChange={(event) => updateField('examinerSignatureName', event.target.value)} placeholder="Nome de quem aplicou o teste" /></label>
            </div>
          </div>
        ) : (
          <div className="form-section-block">
            <h3>Dados do etilômetro</h3>
            <div className="form-grid">
              <label className="field"><span>Data e hora da realização</span><input type="datetime-local" value={form.examDateTime} onChange={(event) => updateField('examDateTime', event.target.value)} /></label>
              <label className="field"><span>Nº do etilômetro</span><input value={form.deviceNumber} onChange={(event) => updateField('deviceNumber', event.target.value)} /></label>
              <label className="field"><span>Valor detectado (mg/L)</span><input value={form.detectedValue} onChange={(event) => updateField('detectedValue', event.target.value)} /></label>
              <label className="field"><span>Nº do teste</span><input value={form.testNumber} onChange={(event) => updateField('testNumber', event.target.value)} /></label>
              <label className="field field-full"><span>Ocorrências</span><textarea value={form.occurrences} onChange={(event) => updateField('occurrences', event.target.value)} rows={4} /></label>
              <label className="field"><span>Resultado final</span><select value={form.finalResult} onChange={(event) => updateField('finalResult', event.target.value)}><option value="APTO">APTO</option><option value="INAPTO">INAPTO</option></select></label>
              <label className="field"><span>Assinatura do examinador (nome)</span><input value={form.examinerSignatureName} onChange={(event) => updateField('examinerSignatureName', event.target.value)} placeholder="Nome de quem aplicou o teste" /></label>
            </div>
          </div>
        )}

        {error && <div className="error-banner" role="alert">{error}</div>}

        <div className="exam-form-actions">
          <button type="button" className="button button-secondary" disabled={saving} onClick={() => navigate('/exames')}>Cancelar</button>
          <button type="button" className="button button-primary" disabled={saving} onClick={() => void submitExam('draft')}>{saving ? 'Salvando...' : 'Salvar rascunho'}</button>
          <button type="button" className="button button-primary" disabled={saving} onClick={() => void submitExam('finalized')}>{saving ? 'Finalizando...' : 'Finalizar exame'}</button>
        </div>
      </div>
    </section>
  )
}

function ExamDetailPage() {
  const navigate = useNavigate()
  const { id } = useParams()
  const [exam, setExam] = useState<ExamRecord | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [finalizing, setFinalizing] = useState(false)

  useEffect(() => {
    let cancelled = false
    void (async () => {
      if (!id) return
      try {
        const nextExam = await getExam(Number(id))
        if (!cancelled) setExam(nextExam)
      } catch (loadError) {
        if (!cancelled) setError(loadError instanceof Error ? loadError.message : 'Não foi possível carregar o exame.')
      } finally {
        if (!cancelled) setLoading(false)
      }
    })()
    return () => { cancelled = true }
  }, [id])

  useEffect(() => {
    if (!notice) return
    const timeout = window.setTimeout(() => setNotice(''), 3200)
    return () => window.clearTimeout(timeout)
  }, [notice])

  if (loading) {
    return <section className="page-content"><div className="skeleton-row" aria-busy="true">{Array.from({ length: 4 }).map((_, index) => <span key={index} className="skeleton" style={{ width: `${80 - index * 8}%` }} />)}</div></section>
  }

  if (error || !exam) {
    return <section className="page-content">
      <div className="empty-state compact"><h3>Exame não encontrado</h3><p>{error || 'Verifique o identificador informado.'}</p><button className="button button-secondary" type="button" onClick={() => navigate('/exames')}>Voltar para exames</button></div>
    </section>
  }

  const nexoResult = (exam.details as { nexoResult?: string } | undefined)?.nexoResult
  const isFitTest = exam.examType === 'RESPIRATOR_FIT_TEST'

  async function copyNexo() {
    if (!nexoResult) return
    try {
      await navigator.clipboard.writeText(nexoResult)
      setNotice('Resultado para o Nexo copiado.')
    } catch {
      setError('Não foi possível copiar. Selecione o texto manualmente.')
    }
  }

  async function finalizeThis() {
    const popup = prepareExamPdfWindow()
    try {
      setFinalizing(true)
      setNotice('Finalizando exame e preparando documento...')
      const updated = await finalizeExam(exam!.id)
      setExam(updated)
      const opened = await openExamPdfForPrint(updated.id, popup)
      setNotice(opened
        ? 'Exame finalizado. Documento gerado e salvo com sucesso.'
        : 'Exame finalizado. Documento gerado e salvo com sucesso. Use PDF para visualizar e imprimir.')
    } catch (actionError) {
      popup?.close()
      setError(actionError instanceof Error ? actionError.message : 'Não foi possível finalizar.')
    } finally {
      setFinalizing(false)
    }
  }

  async function cancelThis() {
    try {
      const updated = await cancelExam(exam!.id)
      setExam(updated)
      setNotice('Exame cancelado.')
    } catch (actionError) {
      setError(actionError instanceof Error ? actionError.message : 'Não foi possível cancelar.')
    }
  }

  return (
    <section className="page-content exam-detail-page">
      <div className="page-heading">
        <div>
          <div className="eyebrow page-eyebrow">VISUALIZAÇÃO</div>
          <h1>Exame {exam.id}</h1>
          <p>{exam.examType === 'TOXICOLOGICO_URINA' ? 'Teste Toxicológico (Urina)' : isFitTest ? 'Ensaio de Vedação Qualitativo de EPR' : 'Teste Etilômetro (Bafômetro)'}</p>
        </div>
        <div className="action-cluster">
          <button type="button" className="button button-secondary" onClick={() => navigate('/exames')}>Voltar</button>
          {exam.status === 'FINALIZED' && <button type="button" className="button button-primary" onClick={() => navigate(`/exames/${exam.id}/imprimir`)}>PDF</button>}
        </div>
      </div>

      {error && <div className="error-banner" role="alert">{error}<button type="button" onClick={() => setError('')} aria-label="Dispensar erro"><X size={15} /></button></div>}

      <div className="detail-summary">
        <div><span>Empregado</span><strong>{exam.employeeName}</strong></div>
        <div><span>Empresa</span><strong>{exam.companyName}</strong></div>
        <div><span>Examinador</span><strong>{exam.technicianName}</strong></div>
        <div><span>Motivo</span><strong>{exam.reason}</strong></div>
        <div><span>Resultado</span><strong>{exam.finalResult}</strong></div>
        <div><span>Status</span><strong>{exam.status === 'FINALIZED' ? 'Finalizado' : exam.status === 'CANCELLED' ? 'Cancelado' : 'Rascunho'}</strong></div>
      </div>

      {isFitTest && nexoResult && (
        <div className="nexo-detail">
          <div className="nexo-detail-head">
            <strong>Resultado para colagem no Nexo</strong>
            <button type="button" className="button button-secondary small-button" onClick={() => void copyNexo()}>Copiar</button>
          </div>
          <pre>{nexoResult}</pre>
        </div>
      )}

      {exam.status === 'DRAFT' && (
        <div className="exam-form-actions detail-actions">
          <button type="button" className="button button-primary" disabled={finalizing} onClick={() => void finalizeThis()}>{finalizing ? 'Finalizando...' : 'Finalizar'}</button>
          <button type="button" className="button button-secondary" onClick={() => void cancelThis()}>Cancelar</button>
        </div>
      )}

      {notice && <div className="toast" role="status"><span className="toast-check"><Check size={15} /></span>{notice}<button type="button" onClick={() => setNotice('')} aria-label="Dispensar notificação"><X size={15} /></button></div>}
    </section>
  )
}

function ExamPdfPage() {
  const { id } = useParams()
  const [error, setError] = useState('')
  const [downloading, setDownloading] = useState(false)
  const [opening, setOpening] = useState(false)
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
          <button
            type="button"
            className="button button-primary"
            disabled={!id || opening}
            onClick={() => {
              if (!id) return
              setOpening(true)
              setError('')
              const popup = prepareExamPdfWindow()
              void openExamPdfForPrint(Number(id), popup)
                .then((opened) => { if (!opened) setError('O navegador bloqueou a nova aba. Permita pop-ups e tente novamente.') })
                .catch((cause: unknown) => { popup?.close(); setError(cause instanceof Error ? cause.message : 'Não foi possível abrir o PDF.') })
                .finally(() => setOpening(false))
            }}
          >
            <Printer size={16} />
            {opening ? 'Abrindo...' : 'Imprimir PDF'}
          </button>
        </div>
      </div>
      {error && <div className="form-error" role="alert">{error}</div>}
    </section>
  )
}

const router = createBrowserRouter([
  { path: '/login', element: <LoginRoute /> },
  { path: '/senha-obrigatoria', element: <ChangePasswordRoute /> },
  { path: '/*', element: <AuthenticatedApp /> },
])

export default function App() {
  return <AuthProvider><RouterProvider router={router} /></AuthProvider>
}
