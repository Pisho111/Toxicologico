import { DEMO_EMPLOYEES } from '../data/employees'
import type { Employee, EmployeeInput } from '../types/employee'

let employees: Employee[] = DEMO_EMPLOYEES.map((employee) => ({ ...employee }))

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