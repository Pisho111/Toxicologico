import { request } from './http'
import type { Company } from '../types/company'

export async function listCompanies(): Promise<Company[]> {
  const data = await request<unknown>('/api/companies')
  if (!Array.isArray(data)) throw new Error('Resposta inválida ao carregar empresas.')
  return (data as Array<{ id: string; name: string; active: boolean; areas: string[] }>).map((company) => ({
    id: company.id,
    name: company.name,
    areas: company.areas ?? [],
    active: company.active,
  }))
}
