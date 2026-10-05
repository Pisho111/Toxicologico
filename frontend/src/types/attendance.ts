export type AttendanceStatus = 'OPEN' | 'DISCHARGED'
export type AttendanceRole = 'ADMIN' | 'NURSING' | 'DOCTOR'

export interface Attendance {
  id: number
  employeeId: string
  employeeName: string
  employeeRegistration: string | null
  companyId: string | null
  companyName: string
  requester: string | null
  area: string | null
  emergencyPoint: string | null
  chiefComplaint: string | null
  pastMedicalHistory: string | null
  nursingResponsible: string | null
  attendanceDate: string
  attendanceTime: string
  bloodPressure: string | null
  heartRate: string | null
  respiratoryRate: string | null
  oxygenSaturation: string | null
  temperature: string | null
  ecg: string | null
  nursingObservations: string | null
  clinicalAnamnesis: string | null
  medicalPrescription: string | null
  discharged: boolean
  cid: string | null
  dischargeDate: string | null
  dischargeTime: string | null
  status: AttendanceStatus
  createdAt: string
  updatedAt: string
  createdBy: string
  updatedBy: string
}

export type CreateAttendanceInput = Pick<Attendance,
  | 'employeeId'
  | 'employeeName'
  | 'employeeRegistration'
  | 'companyId'
  | 'companyName'
  | 'requester'
  | 'area'
  | 'emergencyPoint'
  | 'chiefComplaint'
  | 'pastMedicalHistory'
  | 'nursingResponsible'
  | 'attendanceDate'
  | 'attendanceTime'
  | 'bloodPressure'
  | 'heartRate'
  | 'respiratoryRate'
  | 'oxygenSaturation'
  | 'temperature'
  | 'ecg'
  | 'nursingObservations'
>

export type NursingAttendancePatch = Omit<CreateAttendanceInput,
  'employeeId' | 'employeeName' | 'employeeRegistration' | 'companyId' | 'companyName'
>

export type MedicalAttendancePatch = Pick<Attendance,
  'clinicalAnamnesis' | 'medicalPrescription' | 'discharged' | 'cid' | 'dischargeDate' | 'dischargeTime'
>