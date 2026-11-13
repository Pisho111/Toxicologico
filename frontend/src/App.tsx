import { type FormEvent, type ReactNode, useEffect, useState } from 'react'
import { BrowserRouter, Link, Navigate, NavLink, Route, Routes, useLocation, useSearchParams } from 'react-router-dom'
import {
  ArrowRight,
  BriefcaseBusiness,
  Building2,
  Check,
  ChevronDown,
  CircleCheck,
  ClipboardList,
  FileText,
  LayoutGrid,
  LogOut,
  Pencil,
  Plus,
  Search,
  Settings2,
  ShieldCheck,
  UsersRound,
  UserRoundX,
  X,
} from 'lucide-react'
import { EmployeeDialog } from './components/EmployeeDialog'
import { COMPANIES } from './data/companies'
import { TECHNICIANS } from './data/technicians'
import { createEmployee, listEmployees, setEmployeeActive, updateEmployee } from './services/employees'
import type { Employee, EmployeeInput } from './types/employee'
import './styles/global.css'

const navigation = [
  { label: 'Início', icon: LayoutGrid, path: '/' },
  { label: 'Empregados', icon: UsersRound, path: '/empregados' },
  { label: 'Exames', icon: ClipboardList, path: '/exames' },
  { label: 'Técnicos', icon: ShieldCheck, path: '/tecnicos' },
  { label: 'Documentos', icon: FileText, path: '/documentos' },
  { label: 'Configurações', icon: Settings2, path: '/configuracoes' },
]

const companiesById = new Map(COMPANIES.map((company) => [company.id, company.name]))
const DEMO_ADMIN = { username: 'adm', password: 'adm' }

function AppShell({ onLogout }: { onLogout: () => void }) {
  const { pathname } = useLocation()
  const currentPage = navigation.find((item) => item.path === pathname)?.label ?? 'Início'

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <Link className="brand" to="/empregados" aria-label="Toxicologico, empregados">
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
          {navigation.map(({ label, icon: Icon, path }) => (
            <NavLink className={({ isActive }) => `nav-item${isActive ? ' nav-active' : ''}`} to={path} key={label}>
              <Icon size={18} strokeWidth={1.8} /><span>{label}</span>
              {label === 'Empregados' && <span className="nav-indicator" />}
            </NavLink>
          ))}
        </nav>

        <div className="sidebar-bottom">
          <div className="support-note"><span className="support-icon"><BriefcaseBusiness size={16} /></span><div><strong>Ambiente de demonstração</strong><small>Dados locais para validação</small></div></div>
          <div className="profile-row">
            <span className="avatar">OP</span>
            <span className="profile-copy"><strong>Operador</strong><small>Administrador</small></span>
            <button className="logout-button" type="button" title="Sair" aria-label="Sair" onClick={onLogout}><LogOut size={17} /></button>
          </div>
        </div>
      </aside>

      <main className="main-area">
        <header className="topbar">
          <div className="breadcrumbs"><span>Gestão</span><ArrowRight size={13} /><strong>{currentPage}</strong></div>
          <div className="topbar-right"><span className="connection-dot" /> Dados de demonstração <span className="topbar-divider" /><span className="topbar-date">Toxicologico</span></div>
        </header>
        <Routes>
          <Route path="/empregados" element={<EmployeesPage />} />
          <Route path="/" element={<DashboardPage />} />
          <Route path="/exames" element={<ExamsPage />} />
          <Route path="/tecnicos" element={<TechniciansPage />} />
          <Route path="/documentos" element={<DocumentsPage />} />
          <Route path="/configuracoes" element={<SettingsPage />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </div>
  )
}

function PageHeading({ eyebrow, title, description, action }: { eyebrow: string; title: string; description: string; action?: ReactNode }) {
  return <div className="page-heading"><div><div className="eyebrow page-eyebrow">{eyebrow}</div><h1>{title}</h1><p>{description}</p></div>{action}</div>
}

function DashboardPage() {
  return (
    <section className="page-content">
      <PageHeading eyebrow="VISAO GERAL" title="Inicio" description="Acompanhe a operacao ocupacional em um unico painel." action={<Link className="button button-primary" to="/empregados"><UsersRound size={17} /> Ver empregados</Link>} />
      <div className="metrics-row dashboard-metrics">
        <article className="metric metric-total"><span className="metric-icon"><UsersRound size={18} /></span><div><span>Empregados ativos</span><strong>05</strong></div><span className="metric-note">no quadro</span></article>
        <article className="metric"><span className="metric-icon metric-icon-active"><ClipboardList size={18} /></span><div><span>Exames em dia</span><strong>04</strong></div><span className="metric-note">80% regular</span></article>
        <article className="metric"><span className="metric-icon"><FileText size={18} /></span><div><span>Documentos</span><strong>08</strong></div><span className="metric-note">disponiveis</span></article>
        <div className="metrics-period"><span className="period-dot" /> Atualizado agora</div>
      </div>
      <div className="dashboard-grid">
        <section className="workspace-panel"><div className="panel-heading"><div><h2>Proximas atividades</h2><p>Agenda da operacao para os proximos dias.</p></div><Link to="/exames">Ver exames</Link></div><div className="activity-list"><div><span className="activity-date">14 NOV</span><p><strong>Coleta toxicologica</strong><small>Empregado Demonstracao 01 · 09:00</small></p><span className="status-badge status-active"><span /> Confirmado</span></div><div><span className="activity-date">15 NOV</span><p><strong>Avaliacao espirometrica</strong><small>Empregado Demonstracao 03 · 14:30</small></p><span className="status-badge status-active"><span /> Agendado</span></div><div><span className="activity-date">18 NOV</span><p><strong>Revisao documental</strong><small>Aperam South America · 10:00</small></p><span className="status-badge status-inactive"><span /> Pendente</span></div></div></section>
        <section className="workspace-panel"><div className="panel-heading"><div><h2>Acessos rapidos</h2><p>Continue o trabalho onde precisar.</p></div></div><div className="quick-actions"><Link to="/exames"><ClipboardList size={19} /><span>Registrar exame</span><ArrowRight size={15} /></Link><Link to="/tecnicos"><ShieldCheck size={19} /><span>Consultar tecnicos</span><ArrowRight size={15} /></Link><Link to="/documentos"><FileText size={19} /><span>Ver documentos</span><ArrowRight size={15} /></Link></div></section>
      </div>
    </section>
  )
}

function ExamsPage() {
  const [query, setQuery] = useState('')
  const [notice, setNotice] = useState('')
  const exams = [
    ['Empregado Demonstracao 01', 'Toxicologico', '12/11/2026', 'Em analise', 'status-inactive'],
    ['Empregado Demonstracao 02', 'Espirometria', '10/11/2026', 'Concluido', 'status-active'],
    ['Empregado Demonstracao 03', 'Etilometro', '08/11/2026', 'Concluido', 'status-active'],
    ['Empregado Demonstracao 04', 'Toxicologico', '05/11/2026', 'Agendado', 'status-inactive'],
  ].filter(([employee, type]) => `${employee} ${type}`.toLocaleLowerCase('pt-BR').includes(query.toLocaleLowerCase('pt-BR')))
  return <section className="page-content">
    <PageHeading eyebrow="SAUDE OCUPACIONAL" title="Exames" description="Controle exames, coletas e resultados da operacao." action={<button className="button button-primary" onClick={() => setNotice('Novo exame preparado no modo demonstracao.')}><Plus size={17} /> Novo exame</button>} />
    <section className="directory-section"><div className="directory-heading"><div><h2>Agenda e resultados</h2><p>Todos os registros disponiveis no ambiente local.</p></div><span className="record-count">{exams.length} registros</span></div><div className="table-toolbar"><label className="search-field"><Search size={18} /><input aria-label="Buscar exames" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Buscar por empregado ou tipo" /></label><button className="button button-secondary" onClick={() => setNotice('Filtro de periodo aplicado localmente.')}>Periodo: novembro</button></div><div className="table-scroll"><table className="employee-table demo-table"><thead><tr><th>EMPREGADO</th><th>TIPO DE EXAME</th><th>DATA</th><th>TECNICO</th><th>SITUACAO</th><th>AÇÕES</th></tr></thead><tbody>{exams.map(([employee, type, date, status, statusClass]) => <tr key={`${employee}-${type}`}><td><strong>{employee}</strong></td><td>{type}</td><td>{date}</td><td>Mara</td><td><span className={`status-badge ${statusClass}`}><span />{status}</span></td><td><button className="icon-button row-action" title="Ver exame" onClick={() => setNotice(`Detalhes de ${type} abertos no modo demonstracao.`)}><Search size={15} /></button></td></tr>)}</tbody></table></div></section>{notice && <DemoNotice text={notice} onClose={() => setNotice('')} />}
  </section>
}

function TechniciansPage() {
  const [technicians, setTechnicians] = useState(TECHNICIANS)
  const [notice, setNotice] = useState('')
  function toggle(id: string) { setTechnicians((current) => current.map((technician) => technician.id === id ? { ...technician, active: !technician.active } : technician)); setNotice('Situacao atualizada somente nesta sessao local.') }
  return <section className="page-content">
    <PageHeading eyebrow="EQUIPE TECNICA" title="Tecnicos" description="Visualize os profissionais vinculados a operacao." action={<button className="button button-primary" onClick={() => setNotice('Cadastro de tecnico iniciado no modo demonstracao.')}><Plus size={17} /> Novo tecnico</button>} />
    <div className="metrics-row compact-metrics"><article className="metric metric-total"><span className="metric-icon"><ShieldCheck size={18} /></span><div><span>Profissionais</span><strong>{technicians.length.toString().padStart(2, '0')}</strong></div></article><article className="metric"><span className="metric-icon metric-icon-active"><CircleCheck size={18} /></span><div><span>Ativos</span><strong>{technicians.filter((technician) => technician.active).length.toString().padStart(2, '0')}</strong></div></article></div>
    <section className="directory-section"><div className="directory-heading"><div><h2>Corpo tecnico</h2><p>Profissionais habilitados para os atendimentos.</p></div><span className="record-count">{technicians.length} tecnicos</span></div><div className="table-scroll"><table className="employee-table demo-table"><thead><tr><th>PROFISSIONAL</th><th>REGISTRO COREN</th><th>ESPECIALIDADE</th><th>ULTIMO ATENDIMENTO</th><th>SITUACAO</th><th>AÇÕES</th></tr></thead><tbody>{technicians.map((technician) => <tr key={technician.id}><td><div className="employee-name"><span className="employee-avatar">{technician.name.slice(0, 2).toUpperCase()}</span><strong>{technician.name}</strong></div></td><td>{technician.coren}</td><td>Saude ocupacional</td><td>12/11/2026</td><td><span className={`status-badge ${technician.active ? 'status-active' : 'status-inactive'}`}><span />{technician.active ? 'Ativo' : 'Inativo'}</span></td><td><button className="button button-secondary table-button" onClick={() => toggle(technician.id)}>{technician.active ? 'Inativar' : 'Ativar'}</button></td></tr>)}</tbody></table></div></section>{notice && <DemoNotice text={notice} onClose={() => setNotice('')} />}
  </section>
}

function DocumentsPage() {
  const [notice, setNotice] = useState('')
  const documents = [['PCMSO 2026', 'Aperam South America', 'PDF', '12/11/2026'], ['Relatorio toxicologico - novembro', 'Operacao Brasil', 'PDF', '11/11/2026'], ['Lista de presenca', 'Souza Lima', 'XLSX', '08/11/2026'], ['Termo de consentimento', 'Vanservice', 'PDF', '06/11/2026']]
  return <section className="page-content">
    <PageHeading eyebrow="GESTAO DOCUMENTAL" title="Documentos" description="Organize arquivos e comprovantes da operacao." action={<button className="button button-primary" onClick={() => setNotice('Selecao de arquivo aberta no modo demonstracao.')}><Plus size={17} /> Enviar documento</button>} />
    <section className="directory-section"><div className="directory-heading"><div><h2>Biblioteca de documentos</h2><p>Arquivos associados as empresas e aos atendimentos.</p></div><span className="record-count">{documents.length} arquivos</span></div><div className="table-toolbar"><label className="search-field"><Search size={18} /><input aria-label="Buscar documentos" placeholder="Buscar por nome ou empresa" /></label><button className="button button-secondary" onClick={() => setNotice('Visualizacao alterada para arquivos recentes.')}>Recentes</button></div><div className="document-grid">{documents.map(([name, company, extension, date]) => <article className="document-card" key={name}><span className="document-icon"><FileText size={22} /></span><div><strong>{name}</strong><span>{company}</span><small>{extension} · atualizado em {date}</small></div><button className="icon-button" title="Abrir documento" onClick={() => setNotice(`${name} aberto no modo demonstracao.`)}><ArrowRight size={16} /></button></article>)}</div></section>{notice && <DemoNotice text={notice} onClose={() => setNotice('')} />}
  </section>
}

function SettingsPage() {
  const [notifications, setNotifications] = useState(true)
  const [reminders, setReminders] = useState(true)
  const [notice, setNotice] = useState('')
  return <section className="page-content">
    <PageHeading eyebrow="ADMINISTRACAO" title="Configuracoes" description="Defina as preferencias do ambiente de trabalho." action={<button className="button button-primary" onClick={() => setNotice('Preferencias salvas nesta sessao local.')}><Check size={17} /> Salvar alteracoes</button>} />
    <div className="settings-layout"><section className="workspace-panel settings-panel"><div className="panel-heading"><div><h2>Dados da operacao</h2><p>Informacoes exibidas nos cadastros e relatorios.</p></div></div><div className="form-grid"><label className="field"><span>Nome da operacao</span><input defaultValue="Operacao Brasil" /></label><label className="field"><span>Email de contato</span><input defaultValue="operacao@toxicologico.local" /></label><label className="field field-wide"><span>Fuso horario</span><select defaultValue="America/Sao_Paulo"><option value="America/Sao_Paulo">America/Sao_Paulo (Brasilia)</option></select></label></div></section><section className="workspace-panel settings-panel"><div className="panel-heading"><div><h2>Notificacoes</h2><p>Preferencias de aviso para o administrador.</p></div></div><label className="setting-toggle"><span><strong>Resumo diario</strong><small>Receber um panorama das atividades do dia.</small></span><input type="checkbox" checked={notifications} onChange={(event) => setNotifications(event.target.checked)} /></label><label className="setting-toggle"><span><strong>Lembretes de vencimento</strong><small>Avisar sobre exames e documentos proximos do prazo.</small></span><input type="checkbox" checked={reminders} onChange={(event) => setReminders(event.target.checked)} /></label></section></div>{notice && <DemoNotice text={notice} onClose={() => setNotice('')} />}
  </section>
}

function DemoNotice({ text, onClose }: { text: string; onClose: () => void }) {
  return <div className="toast" role="status"><span className="toast-check"><Check size={15} /></span>{text}<button type="button" onClick={onClose} aria-label="Dispensar notificacao"><X size={15} /></button></div>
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

function LoginPage({ onLogin }: { onLogin: () => void }) {
  const [username, setUsername] = useState('adm')
  const [password, setPassword] = useState('adm')
  const [error, setError] = useState('')

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (username.trim().toLowerCase() !== DEMO_ADMIN.username || password !== DEMO_ADMIN.password) {
      setError('Use as credenciais locais de administrador para entrar.')
      return
    }
    window.sessionStorage.setItem('toxicologico-demo-admin', 'true')
    onLogin()
  }

  return (
    <main className="login-page">
      <section className="login-card" aria-labelledby="login-title">
        <div className="login-brand"><span className="brand-mark"><span /><span /><span /></span><span><strong>Toxicologico</strong><small>GESTAO OCUPACIONAL</small></span></div>
        <div className="login-heading"><div className="eyebrow">ACESSO LOCAL</div><h1 id="login-title">Entrar como administrador</h1><p>Use o acesso de demonstracao para navegar sem banco de dados.</p></div>
        <form onSubmit={submit}>
          <label className="login-field"><span>Usuario</span><input value={username} onChange={(event) => setUsername(event.target.value)} autoComplete="username" required /></label>
          <label className="login-field"><span>Senha</span><input type="password" value={password} onChange={(event) => setPassword(event.target.value)} autoComplete="current-password" required /></label>
          {error && <p className="login-error" role="alert">{error}</p>}
          <button className="button button-primary login-submit" type="submit">Entrar</button>
        </form>
        <p className="login-hint">Credenciais locais: <strong>adm</strong> / <strong>adm</strong></p>
      </section>
    </main>
  )
}

export default function App() {
  const [authenticated, setAuthenticated] = useState(() => window.sessionStorage.getItem('toxicologico-demo-admin') === 'true')

  function logout() {
    window.sessionStorage.removeItem('toxicologico-demo-admin')
    setAuthenticated(false)
  }

  return <BrowserRouter>{authenticated ? <AppShell onLogout={logout} /> : <LoginPage onLogin={() => setAuthenticated(true)} />}</BrowserRouter>
}
