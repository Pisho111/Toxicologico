import { useEffect, useState } from 'react'
import { Download, Eye, Pencil, Plus, Search, X } from 'lucide-react'
import { EmployeeCombobox } from '../EmployeeCombobox'
import type { Employee } from '../../types/employee'
import {
  createComfortSurvey,
  downloadComfortSurveyPdf,
  listComfortSurveys,
  searchComfortEmployees,
  updateComfortSurvey,
} from '../../services/comfortSurveys'
import type {
  AllDayAnswer,
  ComfortAnswer,
  ComfortSurvey,
  ComfortSurveyInput,
  DiscomfortAnswer,
  FitAnswer,
  HearingAnswer,
  ProtectorModel,
} from '../../services/comfortSurveys'

const protectorOptions: Array<{ value: ProtectorModel; label: string; asset: string }> = [
  { value: 'THREE_M_PLUG', label: '3M · Protetor tipo plug', asset: '3M_Plug.png' },
  { value: 'THREE_M_HELMET_MUFF', label: '3M · Abafador acoplado a capacete', asset: '3M_CAP.png' },
  { value: 'MSA_MUFF', label: 'MSA · Protetor tipo abafador', asset: 'MSA_ABAFADOR.png' },
  { value: 'THREE_M_HEADSET', label: '3M · Abafador/headset', asset: '3M_ABAFADOR.png' },
  { value: 'MSA_HEADSET', label: 'MSA · Abafador/headset', asset: 'MSA_CAP.png' },
]

const comfortOptions: Array<{ value: ComfortAnswer; label: string }> = [
  { value: 'COMFORTABLE', label: 'Confortável' },
  { value: 'REGULAR', label: 'Regular' },
  { value: 'UNCOMFORTABLE', label: 'Desconfortável' },
  { value: 'VERY_UNCOMFORTABLE', label: 'Muito desconfortável' },
]
const fitOptions: Array<{ value: FitAnswer; label: string }> = [
  { value: 'FIRM', label: 'Fica firme e no lugar certo' },
  { value: 'LOOSE', label: 'Fica solto ou caindo à toa' },
  { value: 'TOO_TIGHT', label: 'Aperta demais (cabeça ou ouvido)' },
  { value: 'ITCHY_HOT_SWEATY', label: 'Causa coceira, calor ou suor' },
]
const dayOptions: Array<{ value: AllDayAnswer; label: string }> = [
  { value: 'YES', label: 'Sim' }, { value: 'SOMETIMES', label: 'Às vezes' }, { value: 'NO', label: 'Não' },
]
const hearingOptions: Array<{ value: HearingAnswer; label: string }> = [
  { value: 'YES_PERFECTLY', label: 'Sim, perfeitamente' },
  { value: 'SOME_DIFFICULTY', label: 'Mais ou menos (com alguma dificuldade)' },
  { value: 'NEED_TO_REMOVE', label: 'Não, preciso tirar para conseguir ouvir os outros' },
]
const discomfortOptions: Array<{ value: DiscomfortAnswer; label: string }> = [
  { value: 'NONE', label: 'Nenhum' }, { value: 'PRESSURE', label: 'Pressão ou aperto' },
  { value: 'HEAT_OR_SWEAT', label: 'Calor ou suor' }, { value: 'WEIGHT', label: 'Peso' },
  { value: 'SIZE_OR_FIT', label: 'Tamanho ou ajuste' }, { value: 'MOVEMENT', label: 'Atrapalha para movimentar' },
  { value: 'OTHER_PPE', label: 'Atrapalha usar com outros EPIs' }, { value: 'COMMUNICATION', label: 'Comunicação' },
  { value: 'OTHER', label: 'Outro' },
]

interface SurveyForm {
  employee: Employee | null
  input: Omit<ComfortSurveyInput, 'employeeId'>
}

function today(): string {
  const now = new Date()
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`
}

function emptyForm(): SurveyForm {
  return {
    employee: null,
    input: {
      surveyDate: today(), protectorModel: 'THREE_M_PLUG', comfortAnswer: 'COMFORTABLE', fitAnswer: 'FIRM',
      allDayAnswer: 'YES', hearingAnswer: 'YES_PERFECTLY', discomfortAnswer: 'NONE', discomfortOther: null, comments: null,
    },
  }
}

function employeeStub(id: number, fullName: string, registration: string): Employee {
  return { id: String(id), fullName, registration, cpf: '', companyId: '', area: null, phone: '', email: '', birthDate: '', position: '', sector: '', active: true }
}

function enumLabel(value: string | null, options: Array<{ value: string; label: string }>): string {
  return options.find((option) => option.value === value)?.label ?? value ?? '—'
}

export function ComfortSurveysPage() {
  const [items, setItems] = useState<ComfortSurvey[]>([])
  const [totalElements, setTotalElements] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [page, setPage] = useState(0)
  const [filterEmployee, setFilterEmployee] = useState<Employee | null>(null)
  const [fromDate, setFromDate] = useState('')
  const [toDate, setToDate] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [formOpen, setFormOpen] = useState(false)
  const [form, setForm] = useState<SurveyForm>(emptyForm)
  const [editing, setEditing] = useState<ComfortSurvey | null>(null)
  const [viewing, setViewing] = useState<ComfortSurvey | null>(null)
  const [saving, setSaving] = useState(false)

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    setError('')
    void listComfortSurveys({ employeeId: filterEmployee ? Number(filterEmployee.id) : undefined, fromDate, toDate, page })
      .then((result) => {
        if (cancelled) return
        setItems(result.content)
        setTotalElements(result.totalElements)
        setTotalPages(result.totalPages)
      })
      .catch((reason: unknown) => { if (!cancelled) setError(reason instanceof Error ? reason.message : 'Não foi possível carregar as pesquisas.') })
      .finally(() => { if (!cancelled) setLoading(false) })
    return () => { cancelled = true }
  }, [filterEmployee, fromDate, toDate, page])

  function openCreate() {
    setEditing(null)
    setForm(emptyForm())
    setFormOpen(true)
    setError('')
  }

  function openEdit(survey: ComfortSurvey) {
    setEditing(survey)
    setForm({
      employee: employeeStub(survey.employeeId, survey.employeeName, survey.employeeRegistration),
      input: {
        surveyDate: survey.surveyDate,
        protectorModel: survey.protectorModel,
        comfortAnswer: survey.comfortAnswer,
        fitAnswer: survey.fitAnswer,
        allDayAnswer: survey.allDayAnswer,
        hearingAnswer: survey.hearingAnswer,
        discomfortAnswer: survey.discomfortAnswer,
        discomfortOther: survey.discomfortOther,
        comments: survey.comments,
      },
    })
    setFormOpen(true)
    setError('')
  }

  function updateInput<Key extends keyof SurveyForm['input']>(key: Key, value: SurveyForm['input'][Key]) {
    setForm((current) => ({ ...current, input: { ...current.input, [key]: value } }))
  }

  async function submit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!form.employee) {
      setError('Selecione um empregado para continuar.')
      return
    }
    setSaving(true)
    setError('')
    const input: ComfortSurveyInput = { ...form.input, employeeId: Number(form.employee.id) }
    try {
      if (editing) {
        await updateComfortSurvey(editing.id, input)
        setNotice('Pesquisa atualizada.')
      } else {
        await createComfortSurvey(input)
        setNotice('Pesquisa registrada.')
      }
      setFormOpen(false)
      setPage(0)
      const result = await listComfortSurveys({ employeeId: filterEmployee ? Number(filterEmployee.id) : undefined, fromDate, toDate, page: 0 })
      setItems(result.content)
      setTotalElements(result.totalElements)
      setTotalPages(result.totalPages)
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'Não foi possível salvar a pesquisa.')
    } finally {
      setSaving(false)
    }
  }

  async function downloadPdf(survey: ComfortSurvey) {
    setError('')
    try {
      await downloadComfortSurveyPdf(survey.id, survey.employeeName)
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'Não foi possível gerar o PDF.')
    }
  }

  return (
    <section className="page-content comfort-surveys-page">
      <div className="page-heading">
        <div><div className="eyebrow page-eyebrow">FONOAUDIOLOGIA</div><h1>Pesquisa de Conforto</h1><p>Registros de conforto e uso do protetor auditivo durante a jornada.</p></div>
        <button type="button" className="button button-primary" onClick={openCreate}><Plus size={17} /> Nova pesquisa</button>
      </div>

      {error && <div className="error-banner" role="alert">{error}<button className="icon-button" type="button" onClick={() => setError('')} aria-label="Fechar erro"><X size={15} /></button></div>}
      {notice && <div className="admin-notice" role="status">{notice}<button type="button" onClick={() => setNotice('')} aria-label="Fechar aviso"><X size={15} /></button></div>}

      <section className="directory-section comfort-filter-section">
        <div className="comfort-filters">
          <div className="comfort-filter-employee"><EmployeeCombobox selected={filterEmployee} onSelect={(employee) => { setFilterEmployee(employee); setPage(0) }} onClear={() => { setFilterEmployee(null); setPage(0) }} label="Filtrar por empregado" hint="pesquisa no servidor" compact searchEmployees={searchComfortEmployees} /></div>
          <label className="field"><span>Data inicial</span><input type="date" value={fromDate} onChange={(event) => { setFromDate(event.target.value); setPage(0) }} /></label>
          <label className="field"><span>Data final</span><input type="date" value={toDate} onChange={(event) => { setToDate(event.target.value); setPage(0) }} /></label>
          {(filterEmployee || fromDate || toDate) && <button className="button button-secondary" type="button" onClick={() => { setFilterEmployee(null); setFromDate(''); setToDate(''); setPage(0) }}><Search size={15} /> Limpar filtros</button>}
        </div>
      </section>

      <section className="directory-section comfort-list-section">
        <div className="directory-heading"><div><h2>Pesquisas realizadas</h2><p>{totalElements} {totalElements === 1 ? 'registro' : 'registros'}</p></div></div>
        {loading ? <div className="skeleton-row" aria-busy="true"><span className="skeleton" /><span className="skeleton" /><span className="skeleton" /></div> : items.length === 0 ? (
          <div className="comfort-empty"><span><Search size={19} /></span><strong>Nenhuma pesquisa encontrada</strong><p>Crie uma pesquisa ou ajuste os filtros informados.</p><button type="button" className="button button-secondary" onClick={openCreate}><Plus size={16} /> Nova pesquisa</button></div>
        ) : (
          <>
            <div className="table-scroll"><table className="employee-table comfort-survey-table"><thead><tr><th>DATA</th><th>EMPREGADO</th><th>REGISTRO AC</th><th>PROTETOR AUDITIVO</th><th>CONFORTO</th><th>AJUSTE</th><th>USO NA JORNADA</th><th>RESPONSÁVEL</th><th>AÇÕES</th></tr></thead>
              <tbody>{items.map((survey) => <tr key={survey.id}>
                <td>{new Date(`${survey.surveyDate}T12:00:00`).toLocaleDateString('pt-BR')}</td><td><strong>{survey.employeeName}</strong></td><td>{survey.employeeRegistration}</td>
                <td>{enumLabel(survey.protectorModel, protectorOptions)}</td><td>{enumLabel(survey.comfortAnswer, comfortOptions)}</td><td>{enumLabel(survey.fitAnswer, fitOptions)}</td>
                <td>{enumLabel(survey.allDayAnswer, dayOptions)}</td><td>{survey.responsibleName}</td>
                <td><div className="row-actions"><button className="icon-button row-action" type="button" title="Visualizar pesquisa" aria-label={`Visualizar pesquisa de ${survey.employeeName}`} onClick={() => setViewing(survey)}><Eye size={15} /></button><button className="icon-button row-action" type="button" title="Editar pesquisa" aria-label={`Editar pesquisa de ${survey.employeeName}`} onClick={() => openEdit(survey)}><Pencil size={15} /></button><button className="icon-button row-action" type="button" title="Baixar PDF" aria-label={`Baixar PDF da pesquisa de ${survey.employeeName}`} onClick={() => void downloadPdf(survey)}><Download size={15} /></button></div></td>
              </tr>)}</tbody>
            </table></div>
            <div className="pagination-row"><span>Página {page + 1} de {Math.max(totalPages, 1)}</span><div><button type="button" className="button button-secondary" disabled={page === 0} onClick={() => setPage((current) => Math.max(0, current - 1))}>Anterior</button><button type="button" className="button button-secondary" disabled={page + 1 >= totalPages} onClick={() => setPage((current) => current + 1)}>Próxima</button></div></div>
          </>
        )}
      </section>

      {formOpen && <div className="dialog-backdrop comfort-dialog-backdrop" role="presentation" onMouseDown={(event) => { if (event.target === event.currentTarget && !saving) setFormOpen(false) }}><section className="comfort-dialog" role="dialog" aria-modal="true" aria-labelledby="comfort-form-title">
        <header className="comfort-dialog-header"><div><span className="eyebrow">PESQUISA DE CONFORTO DO EPI AUDITIVO</span><h2 id="comfort-form-title">{editing ? 'Editar pesquisa' : 'Nova pesquisa'}</h2></div><button type="button" className="icon-button" aria-label="Fechar" onClick={() => setFormOpen(false)}><X size={17} /></button></header>
        <form onSubmit={(event) => void submit(event)} className="comfort-form">
          <section className="comfort-form-section"><div className="comfort-section-heading"><span>01</span><div><h3>Identificação</h3><p>Dados preservados no registro da pesquisa.</p></div></div>
            <EmployeeCombobox selected={form.employee} onSelect={(employee) => setForm((current) => ({ ...current, employee }))} onClear={() => setForm((current) => ({ ...current, employee: null }))} label="Empregado" hint="nome ou matrícula" compact searchEmployees={searchComfortEmployees} />
            <div className="comfort-identity-fields"><label className="field"><span>Registro AC</span><input value={form.employee?.registration ?? ''} readOnly /></label><label className="field"><span>Data</span><input type="date" required value={form.input.surveyDate} onChange={(event) => updateInput('surveyDate', event.target.value)} /></label></div>
          </section>

          <section className="comfort-form-section"><div className="comfort-section-heading"><span>02</span><div><h3>Modelo do protetor auditivo</h3><p>Selecione uma opção.</p></div></div>
            <div className="protector-choice-grid">{protectorOptions.map((option) => <label className={`protector-choice${form.input.protectorModel === option.value ? ' selected' : ''}`} key={option.value}>
              <input type="radio" name="protectorModel" value={option.value} checked={form.input.protectorModel === option.value} onChange={() => updateInput('protectorModel', option.value)} />
              <span className="protector-choice-image"><img src={`/assets/hearing-protectors/${option.asset}`} alt={option.label} onError={(event) => { event.currentTarget.hidden = true }} /><span>Imagem a fornecer</span></span><strong>{option.label}</strong>
            </label>)}</div>
          </section>

          <section className="comfort-form-section"><div className="comfort-section-heading"><span>03</span><div><h3>Questionário</h3><p>Responda considerando o uso do protetor durante sua jornada de trabalho habitual.</p></div></div>
            <RadioQuestion title="1. O protetor auditivo é confortável de usar?" name="comfortAnswer" value={form.input.comfortAnswer} options={comfortOptions} onChange={(value) => updateInput('comfortAnswer', value as ComfortAnswer)} />
            <RadioQuestion title="2. Como é o ajuste do protetor durante o trabalho?" name="fitAnswer" value={form.input.fitAnswer} options={fitOptions} onChange={(value) => updateInput('fitAnswer', value as FitAnswer)} />
            <RadioQuestion title="3. Você consegue usar o protetor o dia todo sem precisar tirar por incômodo?" name="allDayAnswer" value={form.input.allDayAnswer} options={dayOptions} onChange={(value) => updateInput('allDayAnswer', value as AllDayAnswer)} />
            <RadioQuestion title="4. Você consegue ouvir conversas e avisos importantes usando o protetor?" name="hearingAnswer" value={form.input.hearingAnswer} options={hearingOptions} onChange={(value) => updateInput('hearingAnswer', value as HearingAnswer)} />
            <RadioQuestion title="5. Qual é o seu principal incômodo com este protetor?" name="discomfortAnswer" value={form.input.discomfortAnswer} options={discomfortOptions} onChange={(value) => updateInput('discomfortAnswer', value as DiscomfortAnswer)} />
            {form.input.discomfortAnswer === 'OTHER' && <label className="field field-wide comfort-other-field"><span>Especifique o incômodo</span><input maxLength={255} required value={form.input.discomfortOther ?? ''} onChange={(event) => updateInput('discomfortOther', event.target.value)} /></label>}
          </section>

          <section className="comfort-form-section"><div className="comfort-section-heading"><span>04</span><div><h3>Comentários ou Sugestões</h3><p>Se você sentiu dor, algum incômodo ou tem alguma sugestão de melhoria, escreva abaixo:</p></div></div>
            <label className="field field-wide"><span>Comentários</span><textarea rows={4} maxLength={4000} value={form.input.comments ?? ''} onChange={(event) => updateInput('comments', event.target.value || null)} /></label>
          </section>
          {error && <div className="error-banner" role="alert">{error}</div>}
          <footer className="comfort-form-footer"><button type="button" className="button button-secondary" disabled={saving} onClick={() => setFormOpen(false)}>Cancelar</button><button type="submit" className="button button-primary" disabled={saving}>{saving ? 'Salvando…' : editing ? 'Salvar alterações' : 'Registrar pesquisa'}</button></footer>
        </form>
      </section></div>}

      {viewing && <div className="dialog-backdrop" role="presentation" onMouseDown={(event) => { if (event.target === event.currentTarget) setViewing(null) }}><section className="comfort-view-dialog" role="dialog" aria-modal="true" aria-labelledby="comfort-view-title">
        <header className="comfort-dialog-header"><div><span className="eyebrow">REGISTRO #{viewing.id}</span><h2 id="comfort-view-title">Pesquisa de conforto</h2></div><button type="button" className="icon-button" aria-label="Fechar" onClick={() => setViewing(null)}><X size={17} /></button></header>
        <dl className="comfort-view-grid"><div><dt>Empregado</dt><dd>{viewing.employeeName}</dd></div><div><dt>Registro AC</dt><dd>{viewing.employeeRegistration}</dd></div><div><dt>Data</dt><dd>{new Date(`${viewing.surveyDate}T12:00:00`).toLocaleDateString('pt-BR')}</dd></div><div><dt>Protetor</dt><dd>{enumLabel(viewing.protectorModel, protectorOptions)}</dd></div><div><dt>Conforto</dt><dd>{enumLabel(viewing.comfortAnswer, comfortOptions)}</dd></div><div><dt>Ajuste</dt><dd>{enumLabel(viewing.fitAnswer, fitOptions)}</dd></div><div><dt>Uso durante jornada</dt><dd>{enumLabel(viewing.allDayAnswer, dayOptions)}</dd></div><div><dt>Comunicação</dt><dd>{enumLabel(viewing.hearingAnswer, hearingOptions)}</dd></div><div><dt>Incômodo principal</dt><dd>{enumLabel(viewing.discomfortAnswer, discomfortOptions)}{viewing.discomfortOther ? `: ${viewing.discomfortOther}` : ''}</dd></div><div className="comfort-view-wide"><dt>Comentários ou sugestões</dt><dd>{viewing.comments || '—'}</dd></div><div><dt>Responsável</dt><dd>{viewing.responsibleName}</dd></div><div><dt>Atualizado em</dt><dd>{new Date(viewing.updatedAt).toLocaleString('pt-BR')}</dd></div></dl>
        <footer className="comfort-form-footer"><button type="button" className="button button-secondary" onClick={() => setViewing(null)}>Fechar</button><button type="button" className="button button-primary" onClick={() => void downloadPdf(viewing)}><Download size={15} /> PDF</button></footer>
      </section></div>}
    </section>
  )
}

function RadioQuestion<Value extends string>({ title, name, value, options, onChange }: { title: string; name: string; value: Value; options: Array<{ value: Value; label: string }>; onChange: (value: Value) => void }) {
  return <fieldset className="comfort-question"><legend>{title}</legend><div className="comfort-radio-options">{options.map((option) => <label className="comfort-radio-option" key={option.value}><input type="radio" name={name} value={option.value} checked={value === option.value} onChange={() => onChange(option.value)} required /><span>{option.label}</span></label>)}</div></fieldset>
}