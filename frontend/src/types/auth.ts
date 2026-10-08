export type UserRole = 'ADMIN' | 'MEDICO' | 'ENFERMEIRO' | 'FONOAUDIOLOGA'
export type ProfessionalType = 'ADMIN' | 'MEDICO' | 'ENFERMEIRO' | 'FONOAUDIOLOGA' | 'TECNICO_ENFERMAGEM' | 'OUTRO'
export type UserStatus = 'ACTIVE' | 'INACTIVE'

export interface AuthUser {
  id: number
  fullName: string
  email: string
  accessRegistration: string
  role: UserRole
  professionalType: ProfessionalType
  professionalRegistration: string | null
  professionalRegistrationState: string | null
  status: UserStatus
  mustChangePassword: boolean
  failedLoginAttempts: number
  lockedUntil: string | null
  lastLoginAt: string | null
  createdAt: string
  updatedAt: string
  createdBy: string
}

export interface IdentityCandidate {
  id: number
  fullName: string
  accessRegistration: string
  role: UserRole
}

export interface LoginChallenge {
  challengeId: string
  selectionRequired: boolean
  users: IdentityCandidate[]
}

export interface TemporaryPasswordResponse {
  user: AuthUser
  temporaryPassword: string
}

export interface AuthAuditEvent {
  id: number
  eventType: string
  actorUserId: number | null
  actorName: string
  targetUserId: number | null
  targetName: string | null
  occurredAt: string
}