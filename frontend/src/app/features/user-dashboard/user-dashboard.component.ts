import { ChangeDetectionStrategy, Component, OnInit, computed, inject } from '@angular/core'
import { takeUntilDestroyed } from '@angular/core/rxjs-interop'
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms'
import { Actions, ofType } from '@ngrx/effects'
import { Store } from '@ngrx/store'
import { loansActions } from '../../store/loans/loans.actions'
import {
  selectLoans,
  selectLoansError,
  selectLoansLoading,
  selectLoansMutating,
} from '../../store/loans/loans.selectors'
import { selectCurrentUser } from '../../store/auth/auth.selectors'
import { AppShellComponent } from '../../shared/app-shell/app-shell.component'
import { EmptyStateComponent } from '../../shared/feedback/empty-state.component'
import { ErrorNoticeComponent } from '../../shared/feedback/error-notice.component'
import { StatusPillComponent } from '../../shared/status-pill/status-pill.component'

@Component({
  selector: 'app-user-dashboard',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    AppShellComponent,
    EmptyStateComponent,
    ErrorNoticeComponent,
    StatusPillComponent,
  ],
  templateUrl: './user-dashboard.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class UserDashboardComponent implements OnInit {
  private readonly store = inject(Store)
  private readonly actions$ = inject(Actions)

  readonly user = this.store.selectSignal(selectCurrentUser)
  readonly loans = this.store.selectSignal(selectLoans)
  readonly loading = this.store.selectSignal(selectLoansLoading)
  readonly mutating = this.store.selectSignal(selectLoansMutating)
  readonly error = this.store.selectSignal(selectLoansError)
  readonly firstName = computed(() => this.user()?.fullName.split(' ')[0] ?? 'Cliente')
  readonly pending = computed(() => this.loans().filter((loan) => loan.status === 'PENDING').length)
  readonly approved = computed(() => this.loans().filter((loan) => loan.status === 'APPROVED'))
  readonly approvedAmount = computed(() => this.approved().reduce((sum, loan) => sum + Number(loan.amount), 0))

  readonly loanForm = new FormGroup({
    amount: new FormControl<number | null>(null, [Validators.required, Validators.min(100), Validators.max(1_000_000)]),
    termMonths: new FormControl(12, {
      nonNullable: true,
      validators: [Validators.required, Validators.min(1), Validators.max(360)],
    }),
  })

  private readonly money = new Intl.NumberFormat('es-CO', {
    style: 'currency',
    currency: 'COP',
    maximumFractionDigits: 0,
  })
  private readonly date = new Intl.DateTimeFormat('es-CO', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
  })

  constructor() {
    this.actions$.pipe(
      ofType(loansActions.createSucceeded),
      takeUntilDestroyed(),
    ).subscribe(() => this.loanForm.reset({ amount: null, termMonths: 12 }))
  }

  ngOnInit(): void {
    this.store.dispatch(loansActions.loadRequested())
  }

  submit(): void {
    this.loanForm.markAllAsTouched()
    if (this.loanForm.invalid) return
    const { amount, termMonths } = this.loanForm.getRawValue()
    if (amount === null) return
    this.store.dispatch(loansActions.createRequested({ request: { amount, termMonths } }))
  }

  remove(id: string): void {
    this.store.dispatch(loansActions.deleteRequested({ id }))
  }

  formatMoney(value: number): string {
    return this.money.format(value)
  }

  formatDate(value: string): string {
    return this.date.format(new Date(value))
  }
}
