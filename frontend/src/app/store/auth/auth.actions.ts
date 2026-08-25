import { createActionGroup, emptyProps, props } from '@ngrx/store'
import { LoginCredentials, User } from '../../core/models/api.models'

export const authActions = createActionGroup({
  source: 'Auth',
  events: {
    'Login Requested': props<{ credentials: LoginCredentials }>(),
    'Login Succeeded': props<{ token: string; expiresIn: number; user: User }>(),
    'Login Failed': props<{ error: string }>(),
    'Error Cleared': emptyProps(),
    'Logout': emptyProps(),
  },
})
