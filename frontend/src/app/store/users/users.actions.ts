import { createActionGroup, emptyProps, props } from '@ngrx/store'
import { User } from '../../core/models/api.models'

export const usersActions = createActionGroup({
  source: 'Users',
  events: {
    'Load Requested': emptyProps(),
    'Load Succeeded': props<{ users: User[] }>(),
    'Load Failed': props<{ error: string }>(),
    'Cleared': emptyProps(),
  },
})
