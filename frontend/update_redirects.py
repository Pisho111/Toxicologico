# Read the current App.tsx
with open('src/App.tsx', 'r') as f:
    content = f.read()

# Update AuthenticatedApp - change redirect from /exames to /
old_authenticated = '''function AuthenticatedApp() {
  const location = useLocation()
  const { user, loading } = useAuth()
  if (loading) return <main className="auth-screen"><p>Verificando sessão…</p></main>
  if (!user) return <Navigate to="/login" state={{ from: location.pathname }} replace />
  if (user.mustChangePassword && location.pathname !== '/senha-obrigatoria') return <Navigate to="/senha-obrigatoria" replace />
  if (location.pathname.startsWith('/admin/') && user.role !== 'ADMIN') return <Navigate to="/exames" replace />
  return <AppShell />
}'''

new_authenticated = '''function AuthenticatedApp() {
  const location = useLocation()
  const { user, loading } = useAuth()
  if (loading) return <main className="auth-screen"><p>Verificando sessão…</p></main>
  if (!user) return <Navigate to="/login" state={{ from: location.pathname }} replace />
  if (user.mustChangePassword && location.pathname !== '/senha-obrigatoria') return <Navigate to="/senha-obrigatoria" replace />
  if (location.pathname.startsWith('/admin/') && user.role !== 'ADMIN') return <Navigate to="/" replace />
  return <AppShell />
}'''

content = content.replace(old_authenticated, new_authenticated)

# Update LoginRoute - change redirect from /exames to /
old_login_route = '''function LoginRoute() {
  const navigate = useNavigate()
  const { user, loading } = useAuth()
  if (loading) return <main className="auth-screen"><p>Verificando sessão…</p></main>
  if (user) return <Navigate to={user.mustChangePassword ? '/senha-obrigatoria' : '/exames'} replace />
  return <LoginPage onSuccess={(signedInUser) => navigate(signedInUser.mustChangePassword ? '/senha-obrigatoria' : '/exames', { replace: true })} />'''

new_login_route = '''function LoginRoute() {
  const navigate = useNavigate()
  const { user, loading } = useAuth()
  if (loading) return <main className="auth-screen"><p>Verificando sessão…</p></main>
  if (user) return <Navigate to={user.mustChangePassword ? '/senha-obrigatoria' : '/'} replace />
  return <LoginPage onSuccess={(signedInUser) => navigate(signedInUser.mustChangePassword ? '/senha-obrigatoria' : '/', { replace: true })} />'''

content = content.replace(old_login_route, new_login_route)

with open('src/App.tsx', 'w') as f:
    f.write(content)

print("Redirects updated successfully!")