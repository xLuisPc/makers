import { createReducer, on } from '@ngrx/store'
import { User } from '../../core/models/api.models'
import { authActions } from './auth.actions'

export interface AuthState {
  token: string | null
  expiresIn: number | null
  user: User | null
  loading: boolean
  error: string | null
}

export const initialAuthState: AuthState = {
  token: null,
  expiresIn: null,
  user: null,
  loading: false,
  error: null,
}

export const authReducer = createReducer(
  initialAuthState,
  on(authActions.loginRequested, (state) => ({ ...state, loading: true, error: null })),
  on(authActions.loginSucceeded, (state, { token, expiresIn, user }) => ({
    ...state,
    token,
    expiresIn,
    user,
    loading: false,
    error: null,
  })),
  on(authActions.loginFailed, (state, { error }) => ({ ...state, loading: false, error })),
  on(authActions.errorCleared, (state) => ({ ...state, error: null })),
  on(authActions.logout, () => initialAuthState),
)
