import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core'
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms'
import { Store } from '@ngrx/store'
import { authActions } from '../../store/auth/auth.actions'
import { selectAuthError, selectAuthLoading } from '../../store/auth/auth.selectors'
import { BrandComponent } from '../../shared/brand/brand.component'
import { ErrorNoticeComponent } from '../../shared/feedback/error-notice.component'

@Component({
  selector: 'app-login-page',
  standalone: true,
  imports: [ReactiveFormsModule, BrandComponent, ErrorNoticeComponent],
  templateUrl: './login-page.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class LoginPageComponent {
  private readonly store = inject(Store)

  readonly showPassword = signal(false)
  readonly loading = this.store.selectSignal(selectAuthLoading)
  readonly apiError = this.store.selectSignal(selectAuthError)
  readonly loginForm = new FormGroup({
    email: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.email] }),
    password: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
  })

  submit(): void {
    this.loginForm.markAllAsTouched()
    if (this.loginForm.invalid) return
    this.store.dispatch(authActions.loginRequested({ credentials: this.loginForm.getRawValue() }))
  }

  useDemo(email: string): void {
    this.loginForm.setValue({ email, password: '123' })
    this.store.dispatch(authActions.errorCleared())
  }

  togglePassword(): void {
    this.showPassword.update((current) => !current)
  }
}
