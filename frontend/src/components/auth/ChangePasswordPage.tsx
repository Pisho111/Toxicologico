import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { KeyRound } from 'lucide-react'
import { useAuth } from '../../auth/AuthContext'
import { changePassword } from '../../services/auth'

export function ChangePasswordPage() {
  const navigate = useNavigate()
  const { user, setUser } = useAuth()
  const [currentPassword, setCurrentPassword] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [confirmation, setConfirmation] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function submit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    if (newPassword !== confirmation) {
      setError('As senhas não correspondem.')
      return
    }
    setBusy(true)
    try {
      setUser(await changePassword(currentPassword, newPassword))
      navigate('/exames', { replace: true })
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'Não foi possível alterar a senha.')
    } finally {
      setBusy(false)
    }
  }

  return (
    <main className="auth-screen">
      <section className="auth-panel" aria-labelledby="password-title">
        <div className="auth-brand"><span className="auth-brand-mark"><KeyRound size={20} /></span><span>Toxicologico<small>GESTÃO OCUPACIONAL</small></span></div>
        <div className="auth-heading"><span className="eyebrow">PRIMEIRO ACESSO</span><h1 id="password-title">Defina sua senha pessoal</h1><p>A senha temporária precisa ser substituída antes de acessar o sistema.</p></div>
        <form className="auth-form" onSubmit={(event) => void submit(event)}>
          <label className="field"><span>Senha temporária atual</span><input type="password" autoComplete="current-password" value={currentPassword} onChange={(event) => setCurrentPassword(event.target.value)} required /></label>
          <label className="field"><span>Nova senha</span><input type="password" autoComplete="new-password" minLength={12} value={newPassword} onChange={(event) => setNewPassword(event.target.value)} required /><small className="field-hint">Use entre 12 e 128 caracteres.</small></label>
          <label className="field"><span>Confirme a nova senha</span><input type="password" autoComplete="new-password" value={confirmation} onChange={(event) => setConfirmation(event.target.value)} required /></label>
          {error && <div className="error-banner" role="alert">{error}</div>}
          <button className="button button-primary auth-submit" disabled={busy || !user}>{busy ? 'Salvando…' : 'Salvar senha'}</button>
        </form>
      </section>
    </main>
  )
}