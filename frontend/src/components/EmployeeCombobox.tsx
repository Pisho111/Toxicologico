import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { Loader2, Search, UserRound, X } from 'lucide-react'
import { searchEmployees } from '../services/employees'
import type { Employee } from '../types/employee'

const MIN_QUERY_LENGTH = 3
const DEBOUNCE_MS = 350
const PAGE_SIZE = 20

interface EmployeeComboboxProps {
  selected: Employee | null
  onSelect: (employee: Employee) => void
  onClear: () => void
  label?: string
  hint?: string
  placeholder?: string
  compact?: boolean
  searchEmployees?: (query: string) => Promise<{ content: Employee[]; totalElements: number }>
}

type FetchState =
  | { kind: 'idle' }
  | { kind: 'short-query' }
  | { kind: 'loading' }
  | { kind: 'loaded'; items: Employee[]; total: number }
  | { kind: 'error'; message: string }

export function EmployeeCombobox({ selected, onSelect, onClear, label = 'Empregado', hint, placeholder, compact = false, searchEmployees: searchRequest }: EmployeeComboboxProps) {
  const [query, setQuery] = useState('')
  const [open, setOpen] = useState(false)
  const [state, setState] = useState<FetchState>({ kind: 'idle' })
  const requestIdRef = useRef(0)
  const containerRef = useRef<HTMLDivElement | null>(null)

  const normalized = useMemo(() => query.trim(), [query])

  const fetchResults = useCallback(async (search: string) => {
    const requestId = ++requestIdRef.current
    if (search.length < MIN_QUERY_LENGTH) {
      setState({ kind: 'short-query' })
      return
    }
    setState({ kind: 'loading' })
    try {
      const page = searchRequest
        ? await searchRequest(search)
        : await searchEmployees({ query: search, size: PAGE_SIZE })
      if (requestIdRef.current !== requestId) return
      setState({ kind: 'loaded', items: page.content, total: page.totalElements })
    } catch (error) {
      if (requestIdRef.current !== requestId) return
      setState({ kind: 'error', message: error instanceof Error ? error.message : 'Falha ao buscar empregados.' })
    }
  }, [])

  useEffect(() => {
    if (!open) return
    const handle = window.setTimeout(() => void fetchResults(normalized), DEBOUNCE_MS)
    return () => window.clearTimeout(handle)
  }, [normalized, open, fetchResults])

  useEffect(() => {
    if (!open) return
    function onPointerDown(event: MouseEvent) {
      if (containerRef.current && !containerRef.current.contains(event.target as Node)) setOpen(false)
    }
    function onEscape(event: KeyboardEvent) {
      if (event.key === 'Escape') setOpen(false)
    }
    document.addEventListener('mousedown', onPointerDown)
    document.addEventListener('keydown', onEscape)
    return () => {
      document.removeEventListener('mousedown', onPointerDown)
      document.removeEventListener('keydown', onEscape)
    }
  }, [open])

  function pick(employee: Employee) {
    onSelect(employee)
    setQuery('')
    setOpen(false)
    setState({ kind: 'idle' })
  }

  return (
    <div className="combobox" ref={containerRef}>
      <span className="field-label">{label}{hint ? <small className="field-hint-inline">{hint}</small> : null}</span>
      {selected ? (
        <div className="combobox-selected">
          <span className="combobox-selected-avatar">{initials(selected.fullName)}</span>
          <span className="combobox-selected-copy">
            <strong>{selected.fullName}</strong>
            <small>{compact ? selected.registration : `${selected.registration} · ${selected.cpf}${selected.area ? ` · ${selected.area}` : ''}`}</small>
          </span>
          <button type="button" className="icon-button" onClick={() => { onClear(); setQuery(''); setState({ kind: 'idle' }) }} aria-label="Trocar empregado" title="Trocar empregado">
            <X size={16} />
          </button>
        </div>
      ) : (
        <>
          <div className="combobox-input-row">
            <Search size={16} />
            <input
              value={query}
              onChange={(event) => { setQuery(event.target.value); setOpen(true) }}
              onFocus={() => setOpen(true)}
              placeholder={placeholder ?? `Digite nome, matrícula ou CPF (mín. ${MIN_QUERY_LENGTH} caracteres)`}
              aria-label={label}
              role="combobox"
              aria-expanded={open}
              aria-autocomplete="list"
            />
            {query && (
              <button type="button" className="icon-button" onClick={() => { setQuery(''); setState({ kind: 'idle' }) }} aria-label="Limpar pesquisa">
                <X size={15} />
              </button>
            )}
          </div>
          {open && (
            <div className="combobox-panel" role="listbox" aria-label="Resultados da busca de empregados">
              {state.kind === 'short-query' && (
                <p className="combobox-hint">Digite pelo menos {MIN_QUERY_LENGTH} caracteres para buscar.</p>
              )}
              {state.kind === 'loading' && (
                <p className="combobox-hint"><Loader2 size={15} className="spin" /> Buscando empregados…</p>
              )}
              {state.kind === 'error' && (
                <p className="combobox-hint combobox-hint-error" role="alert">{state.message}</p>
              )}
              {state.kind === 'loaded' && state.items.length === 0 && (
                <p className="combobox-hint">Nenhum empregado encontrado para “{query.trim()}”.</p>
              )}
              {state.kind === 'loaded' && state.items.length > 0 && (
                <>
                  <p className="combobox-count">{state.total} {state.total === 1 ? 'empregado encontrado' : 'empregados encontrados'}</p>
                  {state.items.map((employee) => (
                    <button key={employee.id} type="button" className="combobox-option" role="option" aria-selected={false} onClick={() => pick(employee)}>
                      <span className="combobox-option-avatar"><UserRound size={15} /></span>
                      <span className="combobox-option-copy">
                        <strong>{employee.fullName}</strong>
                        <small>{compact ? employee.registration : `${employee.registration} · ${employee.cpf}${employee.area ? ` · ${employee.area}` : ''}`}</small>
                      </span>
                    </button>
                  ))}
                </>
              )}
            </div>
          )}
        </>
      )}
    </div>
  )
}

function initials(fullName: string): string {
  return fullName.split(/\s+/).filter(Boolean).slice(0, 2).map((part) => part[0] ?? '').join('').toUpperCase()
}
