import { useEffect, useState } from 'react'
import { Check, KeyRound, Pencil, Plus, Shield, UserRoundX, X } from 'lucide-react'
import { createUser, listAuditEvents, listUsers, resetUserPassword, updateUser } from '../../services/auth'
import type { AdminUserInput, UserInput } from '../../services/auth'
import type { AuthAuditEvent, AuthUser, ProfessionalType, UserRole } from '../../types/auth'

type AdminTab = 'users' | 'audit'

const roleLabels: Record<UserRole, string> = { ADMIN: 'Administrador', MEDICO: 'Médico', ENFERMEIRO: 'Enfermeiro', FONOAUDIOLOGA: 'Fonoaudióloga' }
const professionalTypes: Array<{ value: ProfessionalType; label: string }> = [
  { value: 'ADMIN', label: 'Administrador' },
  { value: 'MEDICO', label: 'Médico' },
  { value: 'ENFERMEIRO', label: 'Enfermeiro' },
  { value: 'FONOAUDIOLOGA', label: 'Fonoaudióloga' },
  { value: 'TECNICO_ENFERMAGEM', label: 'Técnico de enfermagem' },
  { value: 'OUTRO', label: 'Outro' },
]

const emptyForm = (): UserInput => ({
  fullName: '', email: '', accessRegistration: '', role: 'MEDICO', professionalType: 'MEDICO',
  professionalRegistration: '', professionalRegistrationState: '',
})

export function AdminUsersPage({ initialTab = 'users' }: { initialTab?: AdminTab }) {
  const [tab, setTab] = useState<AdminTab>(initialTab)
  const [users, setUsers] = useState<AuthUser[]>([])
  const [events, setEvents] = useState<AuthAuditEvent[]>([])
  const [form, setForm] = useState<UserInput>(emptyForm)
  const [editing, setEditing] = useState<AuthUser | null>(null)
  const [formOpen, setFormOpen] = useState(false)
  const [temporaryPassword, setTemporaryPassword] = useState('')
  const [notice, setNotice] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function loadUsers() {
    setUsers(await listUsers())
  }

  async function loadEvents() {
    const page = await listAuditEvents()
    setEvents(page.content)
  }

  useEffect(() => {
    void loadUsers().catch((reason: unknown) => setError(reason instanceof Error ? reason.message : 'Falha ao carregar usuários.'))
  }, [])

  function openCreate() {
    setEditing(null)
    setForm(emptyForm())
    setFormOpen(true)
    setError('')
    setTemporaryPassword('')
  }

  function openEdit(user: AuthUser) {
    setEditing(user)
    setForm({
      fullName: user.fullName,
      email: user.email,
      accessRegistration: user.accessRegistration,
      role: user.role,
      professionalType: user.professionalType,
      professionalRegistration: user.professionalRegistration ?? '',
      professionalRegistrationState: user.professionalRegistrationState ?? '',
    })
    setFormOpen(true)
    setError('')
    setTemporaryPassword('')
  }

  async function submitUser(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setBusy(true)
    setError('')
    try {
      if (editing) {
        const input: AdminUserInput = { ...form, status: editing.status }
        await updateUser(editing.id, input)
        setNotice('Usuário atualizado.')
        setTemporaryPassword('')
      } else {
        const response = await createUser(form)
        setTemporaryPassword(response.temporaryPassword)
        setNotice('Usuário criado. A senha temporária é exibida somente nesta tela.')
      }
      setFormOpen(false)
      await loadUsers()
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'Não foi possível salvar o usuário.')
    } finally {
      setBusy(false)
    }
  }

  async function toggleStatus(user: AuthUser) {
    setError('')
    try {
      const input: AdminUserInput = {
        fullName: user.fullName,
        email: user.email,
        accessRegistration: user.accessRegistration,
        role: user.role,
        professionalType: user.professionalType,
        professionalRegistration: user.professionalRegistration ?? '',
        professionalRegistrationState: user.professionalRegistrationState ?? '',
        status: user.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE',
      }
      await updateUser(user.id, input)
      setNotice(input.status === 'ACTIVE' ? 'Usuário ativado.' : 'Usuário inativado.')
      await loadUsers()
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'Não foi possível alterar o usuário.')
    }
  }

  async function resetPassword(user: AuthUser) {
    setError('')
    setTemporaryPassword('')
    try {
      const response = await resetUserPassword(user.id)
      setTemporaryPassword(response.temporaryPassword)
      setNotice(`Senha temporária redefinida para ${user.fullName}.`)
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'Não foi possível redefinir a senha.')
    }
  }

  async function showAudit() {
    setTab('audit')
    setError('')
    try {
      await loadEvents()
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'Não foi possível carregar a auditoria.')
    }
  }

  function updateField<Key extends keyof UserInput>(key: Key, value: UserInput[Key]) {
    setForm((current) => ({ ...current, [key]: value }))
  }

  return (
    <section className="page-content admin-users-page">
      <div className="page-heading">
        <div><div className="eyebrow page-eyebrow">ACESSO &amp; GOVERNANÇA</div><h1>Usuários</h1><p>Identidades individuais, perfis e registros de acesso.</p></div>
        {tab === 'users' && <button className="button button-primary" type="button" onClick={openCreate}><Plus size={17} /> Novo usuário</button>}
      </div>

      <div className="admin-tabs" role="tablist" aria-label="Administração">
        <button role="tab" aria-selected={tab === 'users'} className={tab === 'users' ? 'active' : ''} onClick={() => setTab('users')} type="button"><Shield size={15} /> Usuários</button>
        <button role="tab" aria-selected={tab === 'audit'} className={tab === 'audit' ? 'active' : ''} onClick={() => void showAudit()} type="button">Auditoria</button>
      </div>

      {error && <div className="error-banner" role="alert">{error}</div>}
      {notice && <div className="admin-notice" role="status">{notice}<button type="button" onClick={() => setNotice('')} aria-label="Fechar aviso"><X size={15} /></button></div>}
      {temporaryPassword && <div className="temporary-password" role="status"><div><strong>Senha temporária</strong><span>Compartilhe-a com o profissional por canal seguro. Ela não poderá ser consultada novamente.</span></div><code>{temporaryPassword}</code><button type="button" className="icon-button" title="Fechar" onClick={() => setTemporaryPassword('')}><X size={16} /></button></div>}

      {tab === 'users' ? (
        <section className="directory-section admin-table-section">
          <div className="directory-heading"><div><h2>Contas do sistema</h2><p>O e-mail pode ser compartilhado; o registro identifica cada pessoa.</p></div><span className="record-count">{users.length} usuários</span></div>
          <div className="table-scroll"><table className="employee-table admin-user-table"><thead><tr><th>NOME</th><th>REGISTRO</th><th>E-MAIL</th><th>PERFIL</th><th>TIPO PROFISSIONAL</th><th>STATUS</th><th>AÇÕES</th></tr></thead><tbody>
            {users.map((user) => <tr key={user.id}>
              <td><strong>{user.fullName}</strong>{user.mustChangePassword && <small className="must-change-label">Troca de senha pendente</small>}</td>
              <td><span className="registration-code">{user.accessRegistration}</span></td>
              <td>{user.email}</td>
              <td>{roleLabels[user.role]}</td>
              <td>{professionalTypes.find((type) => type.value === user.professionalType)?.label ?? user.professionalType}</td>
              <td><span className={`status-badge ${user.status === 'ACTIVE' ? 'status-active' : 'status-inactive'}`}><span />{user.status === 'ACTIVE' ? 'Ativo' : 'Inativo'}</span></td>
              <td><div className="row-actions"><button className="icon-button row-action" type="button" title="Editar usuário" aria-label={`Editar ${user.fullName}`} onClick={() => openEdit(user)}><Pencil size={15} /></button><button className="icon-button row-action" type="button" title="Redefinir senha" aria-label={`Redefinir senha de ${user.fullName}`} onClick={() => void resetPassword(user)}><KeyRound size={15} /></button><button className="icon-button row-action" type="button" title={user.status === 'ACTIVE' ? 'Inativar usuário' : 'Ativar usuário'} aria-label={user.status === 'ACTIVE' ? `Inativar ${user.fullName}` : `Ativar ${user.fullName}`} onClick={() => void toggleStatus(user)}>{user.status === 'ACTIVE' ? <UserRoundX size={15} /> : <Check size={15} />}</button></div></td>
            </tr>)}
          </tbody></table></div>
        </section>
      ) : (
        <section className="directory-section admin-table-section">
          <div className="directory-heading"><div><h2>Eventos de autenticação e administração</h2><p>Senha e token nunca são armazenados neste histórico.</p></div><span className="record-count">Últimos {events.length}</span></div>
          <div className="table-scroll"><table className="employee-table admin-audit-table"><thead><tr><th>EVENTO</th><th>ATOR</th><th>USUÁRIO</th><th>DATA</th></tr></thead><tbody>
            {events.map((event) => <tr key={event.id}><td><span className="audit-event-code">{event.eventType}</span></td><td>{event.actorName}</td><td>{event.targetName ?? '—'}</td><td>{new Date(event.occurredAt).toLocaleString('pt-BR')}</td></tr>)}
          </tbody></table></div>
        </section>
      )}

      {formOpen && <div className="dialog-backdrop" role="presentation" onMouseDown={(event) => { if (event.target === event.currentTarget) setFormOpen(false) }}><section className="employee-dialog admin-user-dialog" role="dialog" aria-modal="true" aria-labelledby="admin-user-form-title">
        <header className="dialog-header"><div><span className="eyebrow">IDENTIDADE INDIVIDUAL</span><h2 id="admin-user-form-title">{editing ? 'Editar usuário' : 'Novo usuário'}</h2></div><button type="button" className="icon-button" aria-label="Fechar" onClick={() => setFormOpen(false)}><X size={17} /></button></header>
        <form onSubmit={(event) => void submitUser(event)}><div className="form-section"><div className="form-grid">
          <label className="field field-wide"><span>Nome completo</span><input maxLength={255} value={form.fullName} onChange={(event) => updateField('fullName', event.target.value)} required /></label>
          <label className="field field-wide"><span>E-mail corporativo</span><input type="email" maxLength={320} value={form.email} onChange={(event) => updateField('email', event.target.value)} required /></label>
          <label className="field"><span>Registro de acesso</span><input maxLength={40} value={form.accessRegistration} onChange={(event) => updateField('accessRegistration', event.target.value.toUpperCase())} required /></label>
          <label className="field"><span>Perfil de acesso</span><select value={form.role} onChange={(event) => updateField('role', event.target.value as UserRole)}><option value="ADMIN">Administrador</option><option value="MEDICO">Médico</option><option value="ENFERMEIRO">Enfermeiro</option><option value="FONOAUDIOLOGA">Fonoaudióloga</option></select></label>
          <label className="field field-wide"><span>Tipo profissional</span><select value={form.professionalType} onChange={(event) => updateField('professionalType', event.target.value as ProfessionalType)}>{professionalTypes.map((type) => <option value={type.value} key={type.value}>{type.label}</option>)}</select></label>
          <label className="field"><span>Registro profissional</span><input maxLength={64} value={form.professionalRegistration} onChange={(event) => updateField('professionalRegistration', event.target.value)} /></label>
          <label className="field"><span>UF do registro</span><input maxLength={2} value={form.professionalRegistrationState} onChange={(event) => updateField('professionalRegistrationState', event.target.value.toUpperCase())} /></label>
        </div>{error && <div className="error-banner" role="alert">{error}</div>}<footer className="dialog-footer"><button className="button button-secondary" type="button" onClick={() => setFormOpen(false)}>Cancelar</button><button className="button button-primary" type="submit" disabled={busy}>{busy ? 'Salvando…' : editing ? 'Salvar alterações' : 'Criar usuário'}</button></footer></div></form>
      </section></div>}
    </section>
  )
}