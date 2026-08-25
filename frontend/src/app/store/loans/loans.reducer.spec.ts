import { describe, expect, it } from 'vitest'
import { Loan } from '../../core/models/api.models'
import { authActions } from '../auth/auth.actions'
import { loansActions } from './loans.actions'
import { initialLoansState, loansReducer } from './loans.reducer'

const pending: Loan = {
  id: 'loan-1',
  userId: 'user-1',
  amount: 1000,
  termMonths: 12,
  status: 'PENDING',
  createdAt: '2026-08-24T12:00:00Z',
  decidedAt: null,
  version: 0,
}

describe('loansReducer', () => {
  it('reemplaza el préstamo con la respuesta autoritativa de una decisión', () => {
    const state = { ...initialLoansState, items: [pending], mutating: true }
    const approved: Loan = { ...pending, status: 'APPROVED', decidedAt: '2026-08-24T12:01:00Z', version: 1 }

    const result = loansReducer(state, loansActions.decisionSucceeded({ loan: approved }))

    expect(result.items).toEqual([approved])
    expect(result.mutating).toBe(false)
  })

  it('limpia datos remotos al cerrar sesión', () => {
    const state = { ...initialLoansState, items: [pending] }

    expect(loansReducer(state, authActions.logout())).toEqual(initialLoansState)
  })
})
