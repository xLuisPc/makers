import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http'
import { inject } from '@angular/core'
import { Store } from '@ngrx/store'
import { catchError, switchMap, take, throwError } from 'rxjs'
import { authActions } from '../../store/auth/auth.actions'
import { selectToken } from '../../store/auth/auth.selectors'

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const store = inject(Store)

  return store.select(selectToken).pipe(
    take(1),
    switchMap((token) => {
      const authenticatedRequest = token
        ? request.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
        : request

      return next(authenticatedRequest).pipe(
        catchError((error: unknown) => {
          if (token && error instanceof HttpErrorResponse && error.status === 401) {
            store.dispatch(authActions.logout())
          }
          return throwError(() => error)
        }),
      )
    }),
  )
}
