import { useState } from 'react'
import { ArrowLeft, ArrowRight, KeyRound, ShieldCheck } from 'lucide-react'
import { identifyUser } from '../../services/auth'
import { useAuth } from '../../auth/AuthContext'
import type { AuthUser, IdentityCandidate, LoginChallenge } from '../../types/auth'

const roleNames = { ADMIN: 'Administrador', MEDICO: 'Médico', ENFERMEIRO: 'Enfermeiro', FONOAUDIOLOGA: 'Fonoaudióloga' }

export function LoginPage({ onSuccess }: { onSuccess(user: AuthUser): void }) {
  const { signIn } = useAuth()
  const [identifier, setIdentifier] = useState('')
  const [challenge, setChallenge] = useState<LoginChallenge | null>(null)
  const [selected, setSelected] = useState<IdentityCandidate | null>(null)
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function findIdentity(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    setBusy(true)
    try {
      const result = await identifyUser(identifier)
      setChallenge(result)
      if (!result.selectionRequired) setSelected(result.users[0] ?? null)
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'Não foi possível localizar o usuário.')
    } finally {
      setBusy(false)
    }
  }

  async function submitPassword(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!challenge || !selected) return
    setError('')
    setBusy(true)
    try {
      const user = await signIn(challenge.challengeId, selected.id, password)
      onSuccess(user)
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'Não foi possível entrar.')
    } finally {
      setBusy(false)
    }
  }

  function backToIdentity() {
    setPassword('')
    setSelected(challenge?.selectionRequired ? null : challenge?.users[0] ?? null)
    if (!challenge?.selectionRequired) setChallenge(null)
    setError('')
  }

  return (
    <main className="auth-screen">
      <section className="auth-panel" aria-labelledby="login-title">
        <div className="auth-brand"><span className="auth-brand-mark"><ShieldCheck size={21} /></span><span>Toxicologico<small>GESTÃO OCUPACIONAL</small></span></div>
        <div className="auth-heading">
          <span className="eyebrow">ACESSO SEGURO</span>
          <h1 id="login-title">{!challenge ? 'Entrar na operação' : !selected ? 'Confirme sua identidade' : 'Digite sua senha'}</h1>
          <p>{!challenge ? 'Use seu e-mail corporativo ou registro de acesso.' : !selected ? 'Há mais de uma identidade associada a este e-mail.' : 'Acesso individual, registrado em seu nome.'}</p>
        </div>

        {!challenge ? (
          <form className="auth-form" onSubmit={(event) => void findIdentity(event)}>
            <label className="field"><span>E-mail corporativo ou registro</span><input autoComplete="username" autoFocus value={identifier} onChange={(event) => setIdentifier(event.target.value)} required /></label>
            {error && <div className="error-banner" role="alert">{error}</div>}
            <button className="button button-primary auth-submit" disabled={busy}>{busy ? 'Verificando…' : 'Continuar'}<ArrowRight size={17} /></button>
          </form>
        ) : !selected ? (
          <div className="identity-list" role="list">
            {challenge.users.map((candidate) => (
              <button className="identity-option" key={candidate.id} type="button" onClick={() => { setSelected(candidate); setError('') }}>
                <span className="identity-avatar">{candidate.fullName.split(/\s+/).slice(0, 2).map((part) => part[0]).join('').toUpperCase()}</span>
                <span className="identity-copy"><strong>{candidate.fullName}</strong><small>Registro {candidate.accessRegistration} · {roleNames[candidate.role]}</small></span>
                <ArrowRight size={17} />
              </button>
            ))}
            <button className="auth-back" type="button" onClick={backToIdentity}><ArrowLeft size={15} /> Usar outro e-mail ou registro</button>
          </div>
        ) : (
          <form className="auth-form" onSubmit={(event) => void submitPassword(event)}>
            <div className="selected-identity"><span className="identity-avatar">{selected.fullName.split(/\s+/).slice(0, 2).map((part) => part[0]).join('').toUpperCase()}</span><span><strong>{selected.fullName}</strong><small>{selected.accessRegistration} · {roleNames[selected.role]}</small></span></div>
            <label className="field"><span>Senha</span><input type="password" autoComplete="current-password" autoFocus value={password} onChange={(event) => setPassword(event.target.value)} required /></label>
            {error && <div className="error-banner" role="alert">{error}</div>}
            <button className="button button-primary auth-submit" disabled={busy}>{busy ? 'Entrando…' : 'Entrar'}<KeyRound size={16} /></button>
            <button className="auth-back" type="button" onClick={backToIdentity}><ArrowLeft size={15} /> Voltar</button>
          </form>
        )}
        <div className="auth-footer">Acesso individual com registro de atividade.</div>
      </section>
    </main>
  )
}