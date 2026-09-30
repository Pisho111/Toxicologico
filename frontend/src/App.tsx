import { useEffect, useState } from 'react'
import { BrowserRouter, Link, Navigate, NavLink, Route, Routes, useSearchParams } from 'react-router-dom'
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
import { ExamsPage } from './pages/ExamsPage'
import { COMPANIES } from './data/companies'
import { createEmployee, listEmployees, setEmployeeActive, updateEmployee } from './services/employees'
import type { Employee, EmployeeInput } from './types/employee'
import './styles/global.css'

const navigation = [
  { label: 'Início', icon: LayoutGrid, path: '/' },
  { label: 'Empregados', icon: UsersRound, path: '/empregados' },
  { label: 'Exames', icon: ClipboardList, path: '/exames' },
  { label: 'Técnicos', icon: ShieldCheck, disabled: true },
  { label: 'Documentos', icon: FileText, disabled: true },
  { label: 'Configurações', icon: Settings2, disabled: true },
]

const companiesById = new Map(COMPANIES.map((company) => [company.id, company.name]))

function AppShell() {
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
          {navigation.map(({ label, icon: Icon, path, disabled }) => disabled ? (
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
          <div className="support-note"><span className="support-icon"><BriefcaseBusiness size={16} /></span><div><strong>Ambiente de demonstração</strong><small>Dados locais para validação</small></div></div>
          <div className="profile-row">
            <span className="avatar">OP</span>
            <span className="profile-copy"><strong>Operador</strong><small>Administrador</small></span>
            <button className="logout-button" type="button" title="Logout indisponível nesta fase" aria-label="Logout (indisponível)"><LogOut size={17} /></button>
          </div>
        </div>
      </aside>

      <main className="main-area">
        <header className="topbar">
          <div className="breadcrumbs"><span>Gestão</span><ArrowRight size={13} /><strong>Empregados</strong></div>
          <div className="topbar-right"><span className="connection-dot" /> Dados de demonstração <span className="topbar-divider" /><span className="topbar-date">Toxicologico</span></div>
        </header>
        <Routes>
                  <Route path="/empregados" element={<EmployeesPage />} />
                  <Route path="/exames" element={<ExamsPage />} />
                  <Route path="/" element={<Navigate to="/empregados" replace />} />
                  <Route path="*" element={<Navigate to="/empregados" replace />} />
                </Routes>
      </main>
    </div>
  )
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

export default function App() {
  return <BrowserRouter><AppShell /></BrowserRouter>
}