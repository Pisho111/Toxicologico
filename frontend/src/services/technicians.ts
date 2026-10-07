import { request } from './http'
import type { Technician } from '../types/technician'

export async function listTechnicians(): Promise<Technician[]> {
  const data = await request<unknown>('/api/technicians')
  if (!Array.isArray(data)) throw new Error('Resposta inválida ao carregar técnicos.')
  return (data as Array<{ id: string; name: string; coren: string; active: boolean }>).map((technician) => ({
    id: technician.id,
    name: technician.name,
    coren: technician.coren,
    active: technician.active,
  }))
}
