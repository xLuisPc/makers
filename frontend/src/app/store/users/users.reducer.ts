import { createReducer, on } from '@ngrx/store'
import { User } from '../../core/models/api.models'
import { authActions } from '../auth/auth.actions'
import { usersActions } from './users.actions'

export interface UsersState {
  items: User[]
  loading: boolean
  error: string | null
}

export const initialUsersState: UsersState = { items: [], loading: false, error: null }

export const usersReducer = createReducer(
  initialUsersState,
  on(usersActions.loadRequested, (state) => ({ ...state, loading: true, error: null })),
  on(usersActions.loadSucceeded, (state, { users }) => ({ ...state, items: users, loading: false })),
  on(usersActions.loadFailed, (state, { error }) => ({ ...state, loading: false, error })),
  on(usersActions.cleared, authActions.logout, () => initialUsersState),
)
