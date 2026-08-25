import { ChangeDetectionStrategy, Component, inject, input } from '@angular/core'
import { Store } from '@ngrx/store'
import { authActions } from '../../store/auth/auth.actions'
import { selectCurrentUser } from '../../store/auth/auth.selectors'
import { BrandComponent } from '../brand/brand.component'

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [BrandComponent],
  templateUrl: './app-shell.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AppShellComponent {
  private readonly store = inject(Store)

  readonly eyebrow = input.required<string>()
  readonly title = input.required<string>()
  readonly subtitle = input.required<string>()
  readonly user = this.store.selectSignal(selectCurrentUser)

  logout(): void {
    this.store.dispatch(authActions.logout())
  }
}
