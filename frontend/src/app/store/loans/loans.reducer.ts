import { createReducer, on } from '@ngrx/store'
import { Loan } from '../../core/models/api.models'
import { authActions } from '../auth/auth.actions'
import { loansActions } from './loans.actions'

export interface LoansState {
  items: Loan[]
  loading: boolean
  mutating: boolean
  error: string | null
}

export const initialLoansState: LoansState = {
  items: [],
  loading: false,
  mutating: false,
  error: null,
}

export const loansReducer = createReducer(
  initialLoansState,
  on(loansActions.loadRequested, (state) => ({ ...state, loading: true, error: null })),
  on(loansActions.loadSucceeded, (state, { loans }) => ({ ...state, items: loans, loading: false })),
  on(loansActions.loadFailed, (state, { error }) => ({ ...state, loading: false, error })),
  on(
    loansActions.createRequested,
    loansActions.deleteRequested,
    loansActions.decisionRequested,
    (state) => ({ ...state, mutating: true, error: null }),
  ),
  on(loansActions.createSucceeded, (state, { loan }) => ({
    ...state,
    items: [loan, ...state.items],
    mutating: false,
  })),
  on(loansActions.deleteSucceeded, (state, { id }) => ({
    ...state,
    items: state.items.filter((loan) => loan.id !== id),
    mutating: false,
  })),
  on(loansActions.decisionSucceeded, (state, { loan }) => ({
    ...state,
    items: state.items.map((current) => current.id === loan.id ? loan : current),
    mutating: false,
  })),
  on(
    loansActions.createFailed,
    loansActions.deleteFailed,
    loansActions.decisionFailed,
    (state, { error }) => ({ ...state, mutating: false, error }),
  ),
  on(loansActions.cleared, authActions.logout, () => initialLoansState),
)
