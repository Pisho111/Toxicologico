import type { Employee, EmployeeInput } from '../types/employee'

let employees: Employee[] = [
  {
    id: 'emp-1',
    fullName: 'Mariana Costa Ribeiro',
    cpf: '384.129.567-09',
    registration: 'EMP-0248',
    company: 'Metalúrgica Horizonte',
    phone: '(11) 98742-3016',
    email: 'mariana.ribeiro@horizonte.com.br',
    birthDate: '1992-08-14',
    role: 'Operadora de produção',
    department: 'Produção',
    active: true,
  },
  {
    id: 'emp-2',
    fullName: 'Rafael Mendes Oliveira',
    cpf: '052.418.693-71',
    registration: 'EMP-0193',
    company: 'Metalúrgica Horizonte',
    phone: '(11) 99618-7740',
    email: 'rafael.oliveira@horizonte.com.br',
    birthDate: '1987-03-22',
    role: 'Técnico de manutenção',
    department: 'Manutenção',
    active: true,
  },
  {
    id: 'emp-3',
    fullName: 'Camila Ferreira Santos',
    cpf: '918.246.357-34',
    registration: 'EMP-0317',
    company: 'Logística Serra Azul',
    phone: '(21) 98405-2291',
    email: 'camila.santos@serraazul.com.br',
    birthDate: '1995-11-05',
    role: 'Analista de logística',
    department: 'Operações',
    active: false,
  },
  {
    id: 'emp-4',
    fullName: 'Eduardo Lima Barros',
    cpf: '641.539.827-82',
    registration: 'EMP-0281',
    company: 'Logística Serra Azul',
    phone: '(21) 97760-1158',
    email: 'eduardo.barros@serraazul.com.br',
    birthDate: '1989-06-30',
    role: 'Motorista',
    department: 'Transportes',
    active: true,
  },
]

export async function listEmployees(empty = false): Promise<Employee[]> {
  return empty ? [] : employees.map((employee) => ({ ...employee }))
}

export async function createEmployee(input: EmployeeInput): Promise<Employee> {
  const employee = { ...input, id: `emp-${Date.now()}` }
  employees = [employee, ...employees]
  return { ...employee }
}

export async function updateEmployee(id: string, input: EmployeeInput): Promise<Employee> {
  const employee = { ...input, id }
  employees = employees.map((current) => (current.id === id ? employee : current))
  return { ...employee }
}

export async function setEmployeeActive(id: string, active: boolean): Promise<void> {
  employees = employees.map((employee) => (employee.id === id ? { ...employee, active } : employee))
}