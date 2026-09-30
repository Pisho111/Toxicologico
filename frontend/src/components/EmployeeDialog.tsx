import { useEffect, useState, type FormEvent } from 'react'
import { X } from 'lucide-react'
import type { Employee, EmployeeInput } from '../types/employee'

interface EmployeeDialogProps {
  employee: Employee | null
  onClose: () => void
  onSave: (input: EmployeeInput) => void
}

const emptyForm: EmployeeInput = {
  fullName: '',
  cpf: '',
  registration: '',
  company: '',
  phone: '',
  email: '',
  birthDate: '',
  role: '',
  department: '',
  active: true,
}

export function EmployeeDialog({ employee, onClose, onSave }: EmployeeDialogProps) {
  const [form, setForm] = useState<EmployeeInput>(employee ?? emptyForm)
  const isEditing = employee !== null

  useEffect(() => {
    function closeOnEscape(event: KeyboardEvent) {
      if (event.key === 'Escape') onClose()
    }

    window.addEventListener('keydown', closeOnEscape)
    return () => window.removeEventListener('keydown', closeOnEscape)
  }, [onClose])

  function updateField<Key extends keyof EmployeeInput>(field: Key, value: EmployeeInput[Key]) {
    setForm((current) => ({ ...current, [field]: value }))
  }

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    onSave(form)
  }

  return (
    <div className="dialog-backdrop" onMouseDown={(event) => event.target === event.currentTarget && onClose()}>
      <section className="employee-dialog" role="dialog" aria-modal="true" aria-labelledby="dialog-title">
        <header className="dialog-header">
          <div>
            <p className="eyebrow">CADASTRO DE PESSOAS</p>
            <h2 id="dialog-title">{isEditing ? 'Editar empregado' : 'Novo empregado'}</h2>
          </div>
          <button className="icon-button" type="button" onClick={onClose} aria-label="Fechar formulário">
            <X size={19} />
          </button>
        </header>

        <form onSubmit={submit}>
          <div className="form-section">
            <p className="form-section-title">Dados pessoais</p>
            <div className="form-grid">
              <label className="field field-wide">
                <span>Nome completo <b>*</b></span>
                <input autoFocus required value={form.fullName} onChange={(event) => updateField('fullName', event.target.value)} placeholder="Nome e sobrenome" />
              </label>
              <label className="field">
                <span>CPF <b>*</b></span>
                <input required value={form.cpf} onChange={(event) => updateField('cpf', event.target.value)} placeholder="000.000.000-00" />
              </label>
              <label className="field">
                <span>Data de nascimento</span>
                <input type="date" value={form.birthDate} onChange={(event) => updateField('birthDate', event.target.value)} />
              </label>
              <label className="field">
                <span>Telefone</span>
                <input type="tel" value={form.phone} onChange={(event) => updateField('phone', event.target.value)} placeholder="(00) 00000-0000" />
              </label>
              <label className="field">
                <span>E-mail</span>
                <input type="email" value={form.email} onChange={(event) => updateField('email', event.target.value)} placeholder="nome@empresa.com.br" />
              </label>
            </div>
          </div>

          <div className="form-section">
            <p className="form-section-title">Vínculo profissional</p>
            <div className="form-grid">
              <label className="field">
                <span>Matrícula <b>*</b></span>
                <input required value={form.registration} onChange={(event) => updateField('registration', event.target.value)} placeholder="Ex.: EMP-0001" />
              </label>
              <label className="field">
                <span>Empresa <b>*</b></span>
                <input required value={form.company} onChange={(event) => updateField('company', event.target.value)} placeholder="Nome da empresa" />
              </label>
              <label className="field">
                <span>Cargo</span>
                <input value={form.role} onChange={(event) => updateField('role', event.target.value)} placeholder="Cargo do empregado" />
              </label>
              <label className="field">
                <span>Setor</span>
                <input value={form.department} onChange={(event) => updateField('department', event.target.value)} placeholder="Setor ou departamento" />
              </label>
              <label className="field field-wide">
                <span>Situação</span>
                <select value={form.active ? 'active' : 'inactive'} onChange={(event) => updateField('active', event.target.value === 'active')}>
                  <option value="active">Ativo</option>
                  <option value="inactive">Inativo</option>
                </select>
              </label>
            </div>
          </div>

          <footer className="dialog-footer">
            <button className="button button-secondary" type="button" onClick={onClose}>Cancelar</button>
            <button className="button button-primary" type="submit">{isEditing ? 'Salvar alterações' : 'Salvar empregado'}</button>
          </footer>
        </form>
      </section>
    </div>
  )
}