export interface Employee {
  id: string
  fullName: string
  cpf: string
  registration: string
  companyId: string
  area: string | null
  phone: string
  email: string
  birthDate: string
  position: string
  sector: string
  active: boolean
}

export type EmployeeInput = Omit<Employee, 'id'>