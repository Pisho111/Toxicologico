import { request } from './http'
import type { Employee, EmployeeInput } from '../types/employee'

export interface EmployeeSearchPage {
  totalElements: number
  totalPages: number
  page: number
  size: number
  totalActive: number
  totalInactive: number
  content: Employee[]
}

interface ApiEmployee {
  id: number
  fullName: string
  cpf: string
  registration: string
  companyId: string
  companyName: string
  area: string | null
  phone: string | null
  email: string | null
  birthDate: string | null
  position: string | null
  sector: string | null
  active: boolean
}

function normalize(item: ApiEmployee): Employee {
  return {
    id: String(item.id),
    fullName: item.fullName,
    cpf: item.cpf,
    registration: item.registration,
    companyId: item.companyId,
    area: item.area,
    phone: item.phone ?? '',
    email: item.email ?? '',
    birthDate: item.birthDate ?? '',
    position: item.position ?? '',
    sector: item.sector ?? '',
    active: item.active,
  }
}

export interface EmployeeQuery {
  query?: string
  active?: boolean
  page?: number
  size?: number
}

export async function searchEmployees(params: EmployeeQuery = {}): Promise<EmployeeSearchPage> {
  const search = new URLSearchParams()
  if (params.query) search.set('query', params.query)
  if (params.active !== undefined) search.set('active', String(params.active))
  search.set('page', String(params.page ?? 0))
  search.set('size', String(params.size ?? 20))
  const data = await request<ApiEmployee[]>(`/api/employees?${search.toString()}`)
  const page = Number((data as unknown as { totalElements?: number }).totalElements ?? 0)
  // A API devolve EmployeePage; tratamos ambos formatos com segurança
  const payload = data as unknown as {
    content?: ApiEmployee[]
    totalElements?: number
    totalPages?: number
    page?: number
    size?: number
    totalActive?: number
    totalInactive?: number
  }
  if (payload.content) {
    return {
      totalElements: payload.totalElements ?? 0,
      totalPages: payload.totalPages ?? 0,
      page: payload.page ?? 0,
      size: payload.size ?? 20,
      totalActive: payload.totalActive ?? 0,
      totalInactive: payload.totalInactive ?? 0,
      content: payload.content.map(normalize),
    }
  }
  const list = Array.isArray(data) ? data : []
  return {
    totalElements: page || list.length,
    totalPages: 1,
    page: 0,
    size: list.length,
    totalActive: list.filter((item) => item.active).length,
    totalInactive: list.filter((item) => !item.active).length,
    content: list.map(normalize),
  }
}

export async function getEmployee(id: string): Promise<Employee> {
  return normalize(await request<ApiEmployee>(`/api/employees/${id}`))
}

export async function createEmployee(input: EmployeeInput): Promise<Employee> {
  return normalize(await request<ApiEmployee>('/api/employees', {
    method: 'POST',
    body: JSON.stringify(input),
  }))
}

export async function updateEmployee(id: string, input: EmployeeInput): Promise<Employee> {
  return normalize(await request<ApiEmployee>(`/api/employees/${id}`, {
    method: 'PUT',
    body: JSON.stringify(input),
  }))
}

export async function setEmployeeActive(id: string, active: boolean): Promise<void> {
  await request(`/api/employees/${id}/${active ? 'activate' : 'deactivate'}`, { method: 'POST' })
}

export async function listEmployees(): Promise<Employee[]> {
  const pageResult = await searchEmployees({ size: 50 })
  return pageResult.content
}
