import { useEffect, useState } from 'react'
import {
  Check,
  ChevronDown,
  CircleCheck,
  ClipboardList,
  Download,
  Eye,
  Plus,
  Search,
  Trash2,
  X,
} from 'lucide-react'
import type {
  ExaminationListItem,
  ExaminationDetail,
  ExaminationType,
  ExaminationMotive,
  ExaminationResult,
  ExaminationStatus,
} from '../types/examination'
import {
  listExaminations,
  getExamination,
  deleteExamination,
  downloadToxicologicalExamPdf,
  downloadToxicologicalConsentPdf,
  downloadBreathalyzerExamPdf,
  downloadBreathalyzerConsentPdf,
  downloadRespiratorFitTestPdf,
} from '../services/examinations'
import { listEmployees } from '../services/employees'
import { TECHNICIANS } from '../data/technicians'
import { COMPANIES } from '../data/companies'
import { ExamFormDialog } from './ExamFormDialog'
import { ExamDetailDialog } from './ExamDetailDialog'
import type { Employee } from '../types/employee'

const EXAM_TYPE_LABELS: Record<ExaminationType, string> = {
  TOXICOLOGICAL_URINE: 'Toxicologia (Urina)',
  BREATHALYZER: 'Etilômetro (Bafômetro)',
  RESPIRATOR_FIT_TEST: 'Ensaio Vedação EPR',
}

const MOTIVE_LABELS: Record<ExaminationMotive, string> = {
  ADMISSIONAL: 'Admissional',
  SORTEIO: 'Sorteio',
  ROTINA: 'Rotina',
  SPOT_PARADA: 'Spot/Parada',
  ATIVIDADES_ESPECIAIS: 'Atividades Especiais',
  VEICULOS_LEVES_CARRETAS: 'Veículos Leves/Carretas',
}

const RESULT_LABELS: Record<ExaminationResult, string> = {
  APTO: 'Apto',
  INAPTO: 'Inapto',
}

const STATUS_LABELS: Record<ExaminationStatus, string> = {
  DRAFT: 'Rascunho',
  FINALIZED: 'Finalizado',
  CANCELLED: 'Cancelado',
}

const STATUS_CLASSES: Record<ExaminationStatus, string> = {
  DRAFT: 'status-draft',
  FINALIZED: 'status-finalized',
  CANCELLED: 'status-cancelled',
}

export function ExamsPage() {
  const [examinations, setExaminations] = useState<ExaminationListItem[]>([])
  const [totalElements, setTotalElements] = useState(0)
  const [query, setQuery] = useState('')
  const [page, setPage] = useState(0)
  const [size] = useState(20)
  const [filters, setFilters] = useState({
    employeeId: '',
    companyId: '',
    technicianId: '',
    type: '' as ExaminationType | '',
    status: '' as ExaminationStatus | '',
    motive: '' as ExaminationMotive | '',
    result: '' as ExaminationResult | '',
    startDate: '',
    endDate: '',
  })
  const [employees, setEmployees] = useState<Employee[]>([])
  const [selectedExam, setSelectedExam] = useState<ExaminationDetail | null>(null)
  const [detailOpen, setDetailOpen] = useState(false)
  const [formOpen, setFormOpen] = useState(false)
  const [editingExam, setEditingExam] = useState<ExaminationDetail | null>(null)
  const [notice, setNotice] = useState('')

  useEffect(() => {
    void loadEmployees()
  }, [])

  useEffect(() => {
    void loadExaminations()
  }, [page, filters])

  useEffect(() => {
    if (!notice) return
    const timeout = window.setTimeout(() => setNotice(''), 3200)
    return () => window.clearTimeout(timeout)
  }, [notice])

  async function loadEmployees() {
    try {
      const data = await listEmployees()
      setEmployees(data)
    } catch (error) {
      console.error('Erro ao carregar empregados:', error)
    }
  }

  async function loadExaminations() {
    const apiFilters = {
      employeeId: filters.employeeId || undefined,
      companyId: filters.companyId || undefined,
      technicianId: filters.technicianId || undefined,
      type: filters.type || undefined,
      status: filters.status || undefined,
      motive: filters.motive || undefined,
      result: filters.result || undefined,
      startDate: filters.startDate || undefined,
      endDate: filters.endDate || undefined,
      page,
      size,
    }
    try {
      const data = await listExaminations(apiFilters)
      setExaminations(data.content)
      setTotalElements(data.totalElements)
    } catch (error) {
      console.error('Erro ao carregar exames:', error)
      setNotice('Erro ao carregar exames')
    }
  }

  function handleSearch() {
    setPage(0)
  }

  function clearFilters() {
    setFilters({
      employeeId: '',
      companyId: '',
      technicianId: '',
      type: '',
      status: '',
      motive: '',
      result: '',
      startDate: '',
      endDate: '',
    })
    setPage(0)
  }

  function openNewExam() {
    setEditingExam(null)
    setFormOpen(true)
  }

  async function openExamDetail(exam: ExaminationListItem) {
    try {
      const detail = await getExamination(exam.id)
      setSelectedExam(detail)
      setDetailOpen(true)
    } catch (error) {
      console.error('Erro ao carregar detalhes do exame:', error)
      setNotice('Erro ao carregar detalhes do exame')
    }
  }

  function openEditExam(exam: ExaminationListItem) {
    getExamination(exam.id).then(detail => {
      setEditingExam(detail)
      setFormOpen(true)
    }).catch(() => setNotice('Erro ao carregar exame para edição'))
  }

  async function handleDeleteExam(id: string) {
    if (!window.confirm('Tem certeza que deseja excluir este exame?')) return
    try {
      await deleteExamination(id)
      setNotice('Exame excluído com sucesso')
      void loadExaminations()
    } catch (error) {
      console.error('Erro ao excluir exame:', error)
      setNotice('Erro ao excluir exame')
    }
  }

  async function handlePdfDownload(exam: ExaminationListItem, type: 'exam' | 'consent') {
    try {
      let blob: Blob
      if (exam.type === 'TOXICOLOGICAL_URINE') {
        blob = type === 'exam' 
          ? await downloadToxicologicalExamPdf(exam.id)
          : await downloadToxicologicalConsentPdf(exam.id)
      } else if (exam.type === 'BREATHALYZER') {
        blob = type === 'exam'
          ? await downloadBreathalyzerExamPdf(exam.id)
          : await downloadBreathalyzerConsentPdf(exam.id)
      } else {
        blob = await downloadRespiratorFitTestPdf(exam.id)
      }
      
      const url = window.URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = `${type === 'exam' ? 'exame' : 'termo-anuencia'}-${exam.id}.pdf`
      document.body.appendChild(a)
      a.click()
      window.URL.revokeObjectURL(url)
      document.body.removeChild(a)
      setNotice('PDF baixado com sucesso')
    } catch (error) {
      console.error('Erro ao baixar PDF:', error)
      setNotice('Erro ao gerar PDF')
    }
  }

  const filteredExams = examinations.filter((exam) => {
    if (!query) return true
    const q = query.toLowerCase()
    return (
      exam.employeeName.toLowerCase().includes(q) ||
      exam.companyName.toLowerCase().includes(q) ||
      exam.technicianName.toLowerCase().includes(q) ||
      EXAM_TYPE_LABELS[exam.type].toLowerCase().includes(q) ||
      MOTIVE_LABELS[exam.motive].toLowerCase().includes(q) ||
      RESULT_LABELS[exam.result].toLowerCase().includes(q)
    )
  })

  const totalPages = Math.ceil(totalElements / size)

  return (
    <section className="page-content">
      <div className="page-heading">
        <div>
          <div className="eyebrow page-eyebrow">EXAMES OCUPACIONAIS</div>
          <h1>Exames</h1>
          <p>Gerencie os exames ocupacionais da sua operação.</p>
        </div>
        <button className="button button-primary new-employee-button" type="button" onClick={openNewExam}>
          <Plus size={18} strokeWidth={2.4} /> Novo Exame
        </button>
      </div>

      <div className="metrics-row" aria-label="Resumo de exames">
        <article className="metric metric-total">
          <span className="metric-icon"><ClipboardList size={18} /></span>
          <div><span>Total de exames</span><strong>{totalElements.toString().padStart(2, '0')}</strong></div>
          <span className="metric-note">registros</span>
        </article>
        <article className="metric">
          <span className="metric-icon metric-icon-active"><CircleCheck size={18} /></span>
          <div><span>Finalizados</span><strong>{examinations.filter(e => e.status === 'FINALIZED').length.toString().padStart(2, '0')}</strong></div>
          <span className="metric-note">concluídos</span>
        </article>
        <article className="metric">
          <span className="metric-icon metric-icon-inactive"><ClipboardList size={18} /></span>
          <div><span>Rascunhos</span><strong>{examinations.filter(e => e.status === 'DRAFT').length.toString().padStart(2, '0')}</strong></div>
          <span className="metric-note">pendentes</span>
        </article>
        <div className="metrics-period"><span className="period-dot" /> Atualizado agora</div>
      </div>

      <section className="directory-section" aria-labelledby="directory-title">
        <div className="directory-heading">
          <div><h2 id="directory-title">Lista de Exames</h2><p>Consulte, edite e gere documentos dos exames realizados.</p></div>
          <span className="record-count">{filteredExams.length} {filteredExams.length === 1 ? 'registro' : 'registros'}</span>
        </div>

        <div className="filters-panel">
          <div className="filters-row">
            <label className="field">
              <span>Empregado</span>
              <select value={filters.employeeId} onChange={e => setFilters(f => ({ ...f, employeeId: e.target.value }))}>
                <option value="">Todos</option>
                {employees.map(emp => <option key={emp.id} value={emp.id}>{emp.fullName}</option>)}
              </select>
            </label>
            <label className="field">
              <span>Empresa</span>
              <select value={filters.companyId} onChange={e => setFilters(f => ({ ...f, companyId: e.target.value }))}>
                <option value="">Todas</option>
                {COMPANIES.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
              </select>
            </label>
            <label className="field">
              <span>Técnico</span>
              <select value={filters.technicianId} onChange={e => setFilters(f => ({ ...f, technicianId: e.target.value }))}>
                <option value="">Todos</option>
                {TECHNICIANS.map(t => <option key={t.id} value={t.id}>{t.name} ({t.coren})</option>)}
              </select>
            </label>
            <label className="field">
              <span>Tipo</span>
              <select value={filters.type} onChange={e => setFilters(f => ({ ...f, type: e.target.value as ExaminationType }))}>
                <option value="">Todos</option>
                <option value="TOXICOLOGICAL_URINE">Toxicologia (Urina)</option>
                <option value="BREATHALYZER">Etilômetro (Bafômetro)</option>
                <option value="RESPIRATOR_FIT_TEST">Ensaio Vedação EPR</option>
              </select>
            </label>
          </div>
          <div className="filters-row">
            <label className="field">
              <span>Status</span>
              <select value={filters.status} onChange={e => setFilters(f => ({ ...f, status: e.target.value as ExaminationStatus }))}>
                <option value="">Todos</option>
                <option value="DRAFT">Rascunho</option>
                <option value="FINALIZED">Finalizado</option>
                <option value="CANCELLED">Cancelado</option>
              </select>
            </label>
            <label className="field">
              <span>Motivo</span>
              <select value={filters.motive} onChange={e => setFilters(f => ({ ...f, motive: e.target.value as ExaminationMotive }))}>
                <option value="">Todos</option>
                <option value="ADMISSIONAL">Admissional</option>
                <option value="SORTEIO">Sorteio</option>
                <option value="ROTINA">Rotina</option>
                <option value="SPOT_PARADA">Spot/Parada</option>
                <option value="ATIVIDADES_ESPECIAIS">Atividades Especiais</option>
                <option value="VEICULOS_LEVES_CARRETAS">Veículos Leves/Carretas</option>
              </select>
            </label>
            <label className="field">
              <span>Resultado</span>
              <select value={filters.result} onChange={e => setFilters(f => ({ ...f, result: e.target.value as ExaminationResult }))}>
                <option value="">Todos</option>
                <option value="APTO">Apto</option>
                <option value="INAPTO">Inapto</option>
              </select>
            </label>
            <label className="field">
              <span>Data Início</span>
              <input type="date" value={filters.startDate} onChange={e => setFilters(f => ({ ...f, startDate: e.target.value }))} />
            </label>
          </div>
          <div className="filters-row">
            <label className="field">
              <span>Data Fim</span>
              <input type="date" value={filters.endDate} onChange={e => setFilters(f => ({ ...f, endDate: e.target.value }))} />
            </label>
            <div className="filter-actions">
              <button className="button button-secondary" type="button" onClick={handleSearch}>
                <Search size={16} /> Filtrar
              </button>
              <button className="button button-secondary" type="button" onClick={clearFilters}>
                <X size={16} /> Limpar
              </button>
            </div>
          </div>
        </div>

        <div className="table-toolbar">
          <label className="search-field">
            <Search size={18} />
            <input
              aria-label="Pesquisar exames"
              value={query}
              onChange={e => setQuery(e.target.value)}
              placeholder="Buscar por empregado, empresa, técnico, tipo, motivo..."
            />
            {query && <button type="button" onClick={() => setQuery('')} aria-label="Limpar pesquisa"><X size={15} /></button>}
          </label>
        </div>

        {filteredExams.length === 0 ? (
          <div className="empty-state">
            <div className="empty-illustration"><span className="empty-ring"><ClipboardList size={26} /></span><span className="empty-plus"><Plus size={13} /></span></div>
            <h3>Nenhum exame encontrado</h3>
            <p>{examinations.length === 0 ? 'Comece adicionando o primeiro exame.' : 'Revise os filtros ou a pesquisa.'}</p>
            <button className="button button-primary" type="button" onClick={openNewExam}><Plus size={17} /> Cadastrar primeiro exame</button>
          </div>
        ) : (
          <div className="table-scroll">
            <table className="employee-table">
              <thead>
                <tr>
                  <th>EMPREGADO</th>
                  <th>EMPRESA</th>
                  <th>TIPO</th>
                  <th>DATA</th>
                  <th>TÉCNICO</th>
                  <th>MOTIVO</th>
                  <th>RESULTADO</th>
                  <th>STATUS</th>
                  <th><span className="sr-only">Ações</span></th>
                </tr>
              </thead>
              <tbody>
                {filteredExams.map((exam) => (
                  <tr key={exam.id}>
                    <td>
                      <div className="employee-name">
                        <span className={`employee-avatar employee-avatar-${exam.employeeId.slice(-1)}`}>
                          {exam.employeeName.split(' ').map(p => p[0]).slice(0, 2).join('')}
                        </span>
                        <div>
                          <strong>{exam.employeeName}</strong>
                          <span>{exam.examinationDate} às {exam.examinationTime}</span>
                        </div>
                      </div>
                    </td>
                    <td><span className="company-name">{exam.companyName}</span></td>
                    <td><span className="exam-type-badge">{EXAM_TYPE_LABELS[exam.type]}</span></td>
                    <td className="muted-cell">{exam.examinationDate}</td>
                    <td className="muted-cell">{exam.technicianName}</td>
                    <td className="muted-cell">{MOTIVE_LABELS[exam.motive]}</td>
                    <td><span className={`result-badge ${exam.result.toLowerCase()}`}>{RESULT_LABELS[exam.result]}</span></td>
                    <td><span className={`status-badge ${STATUS_CLASSES[exam.status]}`}>{STATUS_LABELS[exam.status]}</span></td>
                    <td>
                      <div className="row-actions">
                        <button className="icon-button row-action" type="button" onClick={() => openExamDetail(exam)} title="Visualizar" aria-label={`Visualizar ${exam.employeeName}`}><Eye size={16} /></button>
                        <button className="icon-button row-action" type="button" onClick={() => openEditExam(exam)} title="Editar" aria-label={`Editar ${exam.employeeName}`}><ClipboardList size={16} /></button>
                        <button className="icon-button row-action" type="button" onClick={() => handlePdfDownload(exam, 'exam')} title="PDF do Exame" aria-label={`PDF do exame ${exam.employeeName}`}><Download size={16} /></button>
                        {exam.type !== 'RESPIRATOR_FIT_TEST' && (
                          <button className="icon-button row-action" type="button" onClick={() => handlePdfDownload(exam, 'consent')} title="PDF do Termo de Anuência" aria-label={`Termo de anuência ${exam.employeeName}`}><Download size={16} /></button>
                        )}
                        <button className="icon-button row-action delete-action" type="button" onClick={() => handleDeleteExam(exam.id)} title="Excluir" aria-label={`Excluir ${exam.employeeName}`}><Trash2 size={16} /></button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
            <div className="table-footer">
              <span>Exibindo <strong>{filteredExams.length}</strong> de <strong>{totalElements}</strong> exames</span>
              <div className="pagination">
                <button className="icon-button" onClick={() => setPage(p => Math.max(0, p - 1))} disabled={page === 0}><ChevronDown size={16} /></button>
                <span>Página {page + 1} de {totalPages || 1}</span>
                <button className="icon-button" onClick={() => setPage(p => Math.min(totalPages - 1, p + 1))} disabled={page >= totalPages - 1}><ChevronDown size={16} /></button>
              </div>
            </div>
          </div>
        )}
      </section>

      {notice && <div className="toast" role="status"><span className="toast-check"><Check size={15} /></span>{notice}<button type="button" onClick={() => setNotice('')} aria-label="Dispensar notificação"><X size={15} /></button></div>}
      
      {detailOpen && selectedExam && (
        <ExamDetailDialog exam={selectedExam} onClose={() => setDetailOpen(false)} />
      )}
      
      {formOpen && (
        <ExamFormDialog
          exam={editingExam}
          employees={employees}
          onClose={() => { setFormOpen(false); setEditingExam(null); }}
          onSave={() => { setFormOpen(false); setEditingExam(null); void loadExaminations(); }}
        />
      )}
    </section>
  )
}