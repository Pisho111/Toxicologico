export interface Employee {
  id: string
  fullName: string
  cpf: string
  registration: string
  company: string
  phone: string
  email: string
  birthDate: string
  role: string
  department: string
  active: boolean
}

export type EmployeeInput = Omit<Employee, 'id'>