import { inject, Injectable } from '@angular/core'
import { Actions, createEffect, ofType } from '@ngrx/effects'
import { catchError, exhaustMap, map, of } from 'rxjs'
import { ApiService } from '../../core/api/api.service'
import { apiErrorMessage } from '../../core/api/api-error'
import { usersActions } from './users.actions'

@Injectable()
export class UsersEffects {
  private readonly actions$ = inject(Actions)
  private readonly api = inject(ApiService)

  readonly load$ = createEffect(() => this.actions$.pipe(
    ofType(usersActions.loadRequested),
    exhaustMap(() => this.api.listUsers().pipe(
      map((users) => usersActions.loadSucceeded({ users })),
      catchError((error: unknown) => of(usersActions.loadFailed({ error: apiErrorMessage(error) }))),
    )),
  ))
}
