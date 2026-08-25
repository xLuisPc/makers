import { HttpClient } from '@angular/common/http'
import { Inject, Injectable, InjectionToken } from '@angular/core'
import {
  AuthenticationResponse,
  Loan,
  LoanRequest,
  LoanStatus,
  LoginCredentials,
  User,
} from '../models/api.models'

export const API_URL = new InjectionToken<string>('API_URL')

@Injectable({ providedIn: 'root' })
export class ApiService {
  constructor(
    private readonly http: HttpClient,
    @Inject(API_URL) private readonly apiUrl: string,
  ) {}

  login(credentials: LoginCredentials) {
    return this.http.post<AuthenticationResponse>(`${this.apiUrl}/auth/login`, credentials)
  }

  listLoans() {
    return this.http.get<Loan[]>(`${this.apiUrl}/loans`)
  }

  getLoan(id: string) {
    return this.http.get<Loan>(`${this.apiUrl}/loans/${id}`)
  }

  createLoan(request: LoanRequest) {
    return this.http.post<Loan>(`${this.apiUrl}/loans`, request)
  }

  updateLoan(id: string, request: LoanRequest) {
    return this.http.put<Loan>(`${this.apiUrl}/loans/${id}`, request)
  }

  deleteLoan(id: string) {
    return this.http.delete<void>(`${this.apiUrl}/loans/${id}`)
  }

  decideLoan(id: string, status: LoanStatus) {
    return this.http.patch<Loan>(`${this.apiUrl}/loans/${id}/status`, { status })
  }

  listUsers() {
    return this.http.get<User[]>(`${this.apiUrl}/users`)
  }
}
