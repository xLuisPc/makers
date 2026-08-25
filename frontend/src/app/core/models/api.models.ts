export type Role = 'USER' | 'ADMIN'
export type LoanStatus = 'PENDING' | 'APPROVED' | 'REJECTED'

export interface User {
  id: string
  email: string
  fullName: string
  role: Role
  createdAt: string
}

export interface Loan {
  id: string
  userId: string
  amount: number
  termMonths: number
  status: LoanStatus
  createdAt: string
  decidedAt: string | null
  version: number
}

export interface LoginCredentials {
  email: string
  password: string
}

export interface AuthenticationResponse {
  tokenType: 'Bearer'
  accessToken: string
  expiresIn: number
  user: User
}

export interface LoanRequest {
  amount: number
  termMonths: number
}

export interface ApiProblem {
  detail?: string
  status?: number
  violations?: Record<string, string>
}
