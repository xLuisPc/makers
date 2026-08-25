import { inject, Injectable } from '@angular/core'
import { Actions, createEffect, ofType } from '@ngrx/effects'
import { catchError, exhaustMap, map, mergeMap, of } from 'rxjs'
import { ApiService } from '../../core/api/api.service'
import { apiErrorMessage } from '../../core/api/api-error'
import { loansActions } from './loans.actions'

@Injectable()
export class LoansEffects {
  private readonly actions$ = inject(Actions)
  private readonly api = inject(ApiService)

  readonly load$ = createEffect(() => this.actions$.pipe(
    ofType(loansActions.loadRequested),
    exhaustMap(() => this.api.listLoans().pipe(
      map((loans) => loansActions.loadSucceeded({ loans })),
      catchError((error: unknown) => of(loansActions.loadFailed({ error: apiErrorMessage(error) }))),
    )),
  ))

  readonly create$ = createEffect(() => this.actions$.pipe(
    ofType(loansActions.createRequested),
    exhaustMap(({ request }) => this.api.createLoan(request).pipe(
      map((loan) => loansActions.createSucceeded({ loan })),
      catchError((error: unknown) => of(loansActions.createFailed({ error: apiErrorMessage(error) }))),
    )),
  ))

  readonly delete$ = createEffect(() => this.actions$.pipe(
    ofType(loansActions.deleteRequested),
    mergeMap(({ id }) => this.api.deleteLoan(id).pipe(
      map(() => loansActions.deleteSucceeded({ id })),
      catchError((error: unknown) => of(loansActions.deleteFailed({ error: apiErrorMessage(error) }))),
    )),
  ))

  readonly decide$ = createEffect(() => this.actions$.pipe(
    ofType(loansActions.decisionRequested),
    exhaustMap(({ id, status }) => this.api.decideLoan(id, status).pipe(
      map((loan) => loansActions.decisionSucceeded({ loan })),
      catchError((error: unknown) => of(loansActions.decisionFailed({ error: apiErrorMessage(error) }))),
    )),
  ))
}
