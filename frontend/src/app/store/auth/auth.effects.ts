import { inject, Injectable } from '@angular/core'
import { Router } from '@angular/router'
import { Actions, createEffect, ofType } from '@ngrx/effects'
import { catchError, exhaustMap, map, of, tap } from 'rxjs'
import { ApiService } from '../../core/api/api.service'
import { apiErrorMessage } from '../../core/api/api-error'
import { authActions } from './auth.actions'

@Injectable()
export class AuthEffects {
  private readonly actions$ = inject(Actions)
  private readonly api = inject(ApiService)
  private readonly router = inject(Router)

  readonly login$ = createEffect(() => this.actions$.pipe(
    ofType(authActions.loginRequested),
    exhaustMap(({ credentials }) => this.api.login(credentials).pipe(
      map((response) => authActions.loginSucceeded({
        token: response.accessToken,
        expiresIn: response.expiresIn,
        user: response.user,
      })),
      catchError((error: unknown) => of(authActions.loginFailed({ error: apiErrorMessage(error) }))),
    )),
  ))

  readonly navigateAfterLogin$ = createEffect(() => this.actions$.pipe(
    ofType(authActions.loginSucceeded),
    tap(({ user }) => void this.router.navigateByUrl(user.role === 'ADMIN' ? '/admin' : '/app', { replaceUrl: true })),
  ), { dispatch: false })

  readonly navigateAfterLogout$ = createEffect(() => this.actions$.pipe(
    ofType(authActions.logout),
    tap(() => void this.router.navigateByUrl('/login', { replaceUrl: true })),
  ), { dispatch: false })
}
