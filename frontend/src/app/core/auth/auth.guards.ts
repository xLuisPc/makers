import { inject } from '@angular/core'
import { CanActivateFn, Router } from '@angular/router'
import { Store } from '@ngrx/store'
import { map, take } from 'rxjs'
import { Role } from '../models/api.models'
import { selectCurrentUser } from '../../store/auth/auth.selectors'

export const guestGuard: CanActivateFn = () => {
  const store = inject(Store)
  const router = inject(Router)
  return store.select(selectCurrentUser).pipe(
    take(1),
    map((user) => user ? router.createUrlTree([user.role === 'ADMIN' ? '/admin' : '/app']) : true),
  )
}

export function roleGuard(requiredRole: Role): CanActivateFn {
  return () => {
    const store = inject(Store)
    const router = inject(Router)
    return store.select(selectCurrentUser).pipe(
      take(1),
      map((user) => {
        if (!user) return router.createUrlTree(['/login'])
        if (user.role !== requiredRole) {
          return router.createUrlTree([user.role === 'ADMIN' ? '/admin' : '/app'])
        }
        return true
      }),
    )
  }
}
