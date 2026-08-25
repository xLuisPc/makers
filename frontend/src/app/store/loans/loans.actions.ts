import { createActionGroup, emptyProps, props } from '@ngrx/store'
import { Loan, LoanRequest, LoanStatus } from '../../core/models/api.models'

export const loansActions = createActionGroup({
  source: 'Loans',
  events: {
    'Load Requested': emptyProps(),
    'Load Succeeded': props<{ loans: Loan[] }>(),
    'Load Failed': props<{ error: string }>(),
    'Create Requested': props<{ request: LoanRequest }>(),
    'Create Succeeded': props<{ loan: Loan }>(),
    'Create Failed': props<{ error: string }>(),
    'Delete Requested': props<{ id: string }>(),
    'Delete Succeeded': props<{ id: string }>(),
    'Delete Failed': props<{ error: string }>(),
    'Decision Requested': props<{ id: string; status: LoanStatus }>(),
    'Decision Succeeded': props<{ loan: Loan }>(),
    'Decision Failed': props<{ error: string }>(),
    'Cleared': emptyProps(),
  },
})
