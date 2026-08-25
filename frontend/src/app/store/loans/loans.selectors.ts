import { createFeatureSelector, createSelector } from '@ngrx/store'
import { LoansState } from './loans.reducer'

export const selectLoansState = createFeatureSelector<LoansState>('loans')
export const selectLoans = createSelector(selectLoansState, (state) => state.items)
export const selectLoansLoading = createSelector(selectLoansState, (state) => state.loading)
export const selectLoansMutating = createSelector(selectLoansState, (state) => state.mutating)
export const selectLoansError = createSelector(selectLoansState, (state) => state.error)
