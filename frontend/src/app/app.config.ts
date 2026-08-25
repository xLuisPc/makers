import { ApplicationConfig } from '@angular/core'
import { provideHttpClient, withInterceptors } from '@angular/common/http'
import { provideRouter } from '@angular/router'
import { provideEffects } from '@ngrx/effects'
import { provideStore } from '@ngrx/store'
import { environment } from '../environments/environment'
import { API_URL } from './core/api/api.service'
import { authInterceptor } from './core/auth/auth.interceptor'
import { AuthEffects } from './store/auth/auth.effects'
import { authReducer } from './store/auth/auth.reducer'
import { LoansEffects } from './store/loans/loans.effects'
import { loansReducer } from './store/loans/loans.reducer'
import { UsersEffects } from './store/users/users.effects'
import { usersReducer } from './store/users/users.reducer'
import { appRoutes } from './app.routes'

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(appRoutes),
    provideHttpClient(withInterceptors([authInterceptor])),
    provideStore({ auth: authReducer, loans: loansReducer, users: usersReducer }),
    provideEffects(AuthEffects, LoansEffects, UsersEffects),
    { provide: API_URL, useValue: environment.apiUrl },
  ],
}
