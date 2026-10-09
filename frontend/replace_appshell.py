# Read the current App.tsx
with open('src/App.tsx', 'r') as f:
    content = f.read()

# The old AppShell function (from line 200 to approximately 278)
old_appshell = '''function AppShell() {
  const location = useLocation()
  const { user, signOut } = useAuth()
  const attendanceRole: AttendanceRole = user!.role === 'ADMIN' ? 'ADMIN' : user!.role === 'MEDICO' ? 'DOCTOR' : 'NURSING'
  const isFono = user!.role === 'FONOAUDIOLOGA'
  const menuItems = user!.role === 'ADMIN'
    ? [...navigation, { label: 'Usuários', icon: ShieldCheck, path: '/admin/users' }, { label: 'Auditoria', icon: FileText, path: '/admin/audit' }, { label: 'Perfil', icon: UserRound, path: '/perfil' }]
    : isFono
      ? [{ label: 'Fonoaudiologia', icon: UsersRound, path: '/fonoaudiologia' }, { label: 'Perfil', icon: UserRound, path: '/perfil' }]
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
          {menuItems.map(({ label, icon: Icon, path }) => (
          <NavLink className={({ isActive }) => `nav-item${isActive && path !== '/' ? ' nav-active' : ''}`} to={path!} key={label}>
            <Icon size={18} strokeWidth={1.8} /><span>{label}</span>
            {label === 'Empregados' && <span className="nav-indicator" />}
          </NavLink>
        ))}
        </nav>

        <div className="sidebar-bottom">
          <div className="support-note"><span className="support-icon"><BriefcaseBusiness size={16} /></span><div><strong>Sessão protegida</strong><small>Atividade autenticada</small></div></div>
          <div className="profile-row">
            <span className="avatar">{user!.fullName.split(/\\s+/).slice(0, 2).map((part) => part[0]).join('').toUpperCase()}</span>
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
          <Route path="/fonoaudiologia" element={<ComfortSurveysPage />} />
          <Route path="/exames/novo" element={<ExamFormPage />} />
          <Route path="/exames/novo/epr" element={<RespiratorFitTestFormPage />} />
          <Route path="/exames/:id" element={<ExamDetailPage />} />
          <Route path="/exames/:id/imprimir" element={<ExamPdfPage />} />
          <Route path="/" element={<HomePage />} />
          <Route path="*" element={<Navigate to="/exames" replace />} />
        </Routes>
      </main>
    </div>
  )
}'''

new_appshell = '''function AppShell() {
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
    <div className="app-shell" style={{ '--sidebar-width': `${sidebarWidth}px` }}>
      <aside className="sidebar" style={{ width: sidebarWidth }}>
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
            <span className="avatar">{user!.fullName.split(/\\s+/).slice(0, 2).map((part) => part[0]).join('').toUpperCase()}</span>
            {!collapsed && <span className="profile-copy"><strong>{user!.fullName}</strong><small>{roleLabels[user!.role]}</small></span>}
            <button className="logout-button" type="button" title="Sair" aria-label="Sair" onClick={() => void signOut()}><LogOut size={17} /></button>
          </div>
        </div>
      </aside>

      <main className="main-area" style={{ marginLeft: sidebarWidth }}>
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
}'''

content = content.replace(old_appshell, new_appshell)

with open('src/App.tsx', 'w') as f:
    f.write(content)

print("AppShell replaced successfully!")