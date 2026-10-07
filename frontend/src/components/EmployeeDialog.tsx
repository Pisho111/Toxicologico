import { useEffect, useState, type FormEvent } from 'react'
import { X } from 'lucide-react'
import type { Company } from '../types/company'
import type { Employee, EmployeeInput } from '../types/employee'

interface EmployeeDialogProps {
  employee: Employee | null
  companies: Company[]
  saving?: boolean
  onClose: () => void
  onSave: (input: EmployeeInput) => void
}

const emptyForm: EmployeeInput = {
  fullName: '',
  cpf: '',
  registration: '',
  companyId: '',
  area: null,
  phone: '',
  email: '',
  birthDate: '',
  position: '',
  sector: '',
  active: true,
}

export function EmployeeDialog({ employee, companies, saving = false, onClose, onSave }: EmployeeDialogProps) {
  const [form, setForm] = useState<EmployeeInput>(employee ?? emptyForm)
  const [dirty, setDirty] = useState(false)
  const isEditing = employee !== null
  const selectedCompany = companies.find((company) => company.id === form.companyId)

  function changeCompany(companyId: string) {
    setDirty(true)
    const areas = companies.find((company) => company.id === companyId)?.areas ?? []
    setForm((current) => ({
      ...current,
      companyId,
      area: current.area && areas.includes(current.area) ? current.area : null,
    }))
  }

  useEffect(() => {
    function closeOnEscape(event: KeyboardEvent) {
      if (event.key === 'Escape') requestClose()
    }

    window.addEventListener('keydown', closeOnEscape)
    return () => window.removeEventListener('keydown', closeOnEscape)
  }, [onClose])

  function updateField<Key extends keyof EmployeeInput>(field: Key, value: EmployeeInput[Key]) {
    setDirty(true)
    setForm((current) => ({ ...current, [field]: value }))
  }

  function requestClose() {
    if (dirty && !window.confirm('Existem alterações não salvas. Descartar e fechar?')) return
    onClose()
  }

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setDirty(false)
    onSave(form)
  }

  return (
    <div className="dialog-backdrop" onMouseDown={(event) => event.target === event.currentTarget && requestClose()}>
      <section className="employee-dialog" role="dialog" aria-modal="true" aria-labelledby="dialog-title">
        <header className="dialog-header">
          <div>
            <p className="eyebrow">CADASTRO DE PESSOAS</p>
            <h2 id="dialog-title">{isEditing ? 'Editar empregado' : 'Novo empregado'}</h2>
          </div>
          <button className="icon-button" type="button" onClick={requestClose} aria-label="Fechar formulário">
            <X size={19} />
          </button>
        </header>

        <form onSubmit={submit}>
          <div className="form-section">
            <p className="form-section-title">Vínculo profissional</p>
            <div className="form-grid">
              <label className="field field-wide">
                <span>Empresa <b>*</b></span>
                <select required value={form.companyId} onChange={(event) => changeCompany(event.target.value)}>
                  <option value="">Selecione uma empresa</option>
                  {companies.filter((company) => company.active).map((company) => (
                    <option key={company.id} value={company.id}>{company.name}</option>
                  ))}
                </select>
              </label>
              <label className="field">
                <span>Área</span>
                <select
                  disabled={!selectedCompany || selectedCompany.areas.length === 0}
                  value={form.area ?? ''}
                  onChange={(event) => updateField('area', event.target.value || null)}
                >
                  {!selectedCompany && <option value="">Selecione uma empresa primeiro</option>}
                  {selectedCompany && selectedCompany.areas.length === 0 && <option value="">Sem área definida</option>}
                  {selectedCompany?.areas.map((area) => <option key={area} value={area}>{area}</option>)}
                  {selectedCompany && selectedCompany.areas.length > 0 && <option value="">Sem área definida</option>}
                </select>
                {selectedCompany && selectedCompany.areas.length === 0 && (
                  <small className="field-hint">Não há áreas cadastradas para esta empresa.</small>
                )}
              </label>
              <label className="field">
                <span>Matrícula <b>*</b></span>
                <input required value={form.registration} onChange={(event) => updateField('registration', event.target.value)} placeholder="Ex.: EMP-0001" />
              </label>
              <label className="field">
                <span>Cargo</span>
                <input value={form.position} onChange={(event) => updateField('position', event.target.value)} placeholder="Cargo do empregado" />
              </label>
              <label className="field">
                <span>Setor</span>
                <input value={form.sector} onChange={(event) => updateField('sector', event.target.value)} placeholder="Setor ou departamento" />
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

          <footer className="dialog-footer">
            <button className="button button-secondary" type="button" onClick={requestClose}>Cancelar</button>
            <button className="button button-primary" type="submit" disabled={saving}>{saving ? 'Salvando…' : isEditing ? 'Salvar alterações' : 'Salvar empregado'}</button>
          </footer>
        </form>
      </section>
    </div>
  )
}