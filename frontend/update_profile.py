# Read the current App.tsx
with open('src/App.tsx', 'r') as f:
    content = f.read()

# Update ProfilePage with better visual organization
old_profile = '''function ProfilePage({ user }: { user: AuthUser }) {
  const navigate = useNavigate()
  return <section className="page-content"><div className="page-heading"><div><div className="eyebrow page-eyebrow">IDENTIDADE</div><h1>Perfil</h1><p>Dados da sua identidade e acesso individual.</p></div><button className="button button-secondary" type="button" onClick={() => navigate('/senha-obrigatoria')}>Alterar senha</button></div><section className="detail-summary profile-summary"><div><span>Nome</span><strong>{user.fullName}</strong></div><div><span>E-mail</span><strong>{user.email}</strong></div><div><span>Registro de acesso</span><strong>{user.accessRegistration}</strong></div><div><span>Perfil</span><strong>{roleLabels[user.role]}</strong></div><div><span>Tipo profissional</span><strong>{user.professionalType}</strong></div><div><span>Registro profissional</span><strong>{user.professionalRegistration ?? '—'}</strong></div></section></section>'''

new_profile = '''function ProfilePage({ user }: { user: AuthUser }) {
  const navigate = useNavigate()
  return (
    <section className="page-content profile-page">
      <div className="page-heading">
        <div>
          <div className="eyebrow page-eyebrow">IDENTIDADE</div>
          <h1>Perfil</h1>
          <p>Dados da sua identidade e acesso individual.</p>
        </div>
        <button className="button button-secondary" type="button" onClick={() => navigate('/senha-obrigatoria')}>
          Alterar senha
        </button>
      </div>

      <section className="profile-sections">
        <article className="profile-card">
          <header className="profile-card-header">
            <div className="profile-avatar">{user.fullName.split(/\\s+/).slice(0, 2).map((part) => part[0]).join('').toUpperCase()}</div>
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
            {user.professionalRegistration && <div><dt>Registro profissional</dt><dd>{user.professionalRegistration}{user.professionalRegistrationState && ` / ${user.professionalRegistrationState}`}</dd></div>}
            {!user.professionalRegistration && <div><dt>Registro profissional</dt><dd className="profile-empty">—</dd></div>}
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
}'''

content = content.replace(old_profile, new_profile)

with open('src/App.tsx', 'w') as f:
    f.write(content)

print("ProfilePage updated successfully!")