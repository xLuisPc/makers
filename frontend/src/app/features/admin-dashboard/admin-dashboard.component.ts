import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core'
import { Store } from '@ngrx/store'
import { LoanStatus, User } from '../../core/models/api.models'
import { loansActions } from '../../store/loans/loans.actions'
import {
  selectLoans,
  selectLoansError,
  selectLoansLoading,
  selectLoansMutating,
} from '../../store/loans/loans.selectors'
import { usersActions } from '../../store/users/users.actions'
import { selectUsers, selectUsersError, selectUsersLoading } from '../../store/users/users.selectors'
import { AppShellComponent } from '../../shared/app-shell/app-shell.component'
import { EmptyStateComponent } from '../../shared/feedback/empty-state.component'
import { ErrorNoticeComponent } from '../../shared/feedback/error-notice.component'
import { StatusPillComponent } from '../../shared/status-pill/status-pill.component'

type StatusFilter = 'ALL' | LoanStatus

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [AppShellComponent, EmptyStateComponent, ErrorNoticeComponent, StatusPillComponent],
  templateUrl: './admin-dashboard.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AdminDashboardComponent implements OnInit {
  private readonly store = inject(Store)

  readonly loans = this.store.selectSignal(selectLoans)
  readonly users = this.store.selectSignal(selectUsers)
  readonly loansLoading = this.store.selectSignal(selectLoansLoading)
  readonly usersLoading = this.store.selectSignal(selectUsersLoading)
  readonly mutating = this.store.selectSignal(selectLoansMutating)
  readonly loansError = this.store.selectSignal(selectLoansError)
  readonly usersError = this.store.selectSignal(selectUsersError)
  readonly filter = signal<StatusFilter>('ALL')
  readonly search = signal('')

  readonly loading = computed(() => this.loansLoading() || this.usersLoading())
  readonly error = computed(() => this.loansError() ?? this.usersError())
  readonly usersById = computed(() => new Map(this.users().map((user) => [user.id, user])))
  readonly pending = computed(() => this.loans().filter((loan) => loan.status === 'PENDING').length)
  readonly approvedAmount = computed(() => this.loans()
    .filter((loan) => loan.status === 'APPROVED')
    .reduce((sum, loan) => sum + Number(loan.amount), 0))
  readonly clients = computed(() => this.users().filter((user) => user.role === 'USER').length)
  readonly filteredLoans = computed(() => {
    const term = this.search().toLowerCase().trim()
    return this.loans().filter((loan) => {
      const user = this.usersById().get(loan.userId)
      const matchesStatus = this.filter() === 'ALL' || loan.status === this.filter()
      const matchesSearch = !term
        || user?.email.toLowerCase().includes(term)
        || user?.fullName.toLowerCase().includes(term)
      return matchesStatus && Boolean(matchesSearch)
    })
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

  ngOnInit(): void {
    this.store.dispatch(loansActions.loadRequested())
    this.store.dispatch(usersActions.loadRequested())
  }

  decide(id: string, status: LoanStatus): void {
    this.store.dispatch(loansActions.decisionRequested({ id, status }))
  }

  setSearch(event: Event): void {
    this.search.set((event.target as HTMLInputElement).value)
  }

  setFilter(event: Event): void {
    this.filter.set((event.target as HTMLSelectElement).value as StatusFilter)
  }

  userFor(id: string): User | undefined {
    return this.usersById().get(id)
  }

  formatMoney(value: number): string {
    return this.money.format(value)
  }

  formatDate(value: string): string {
    return this.date.format(new Date(value))
  }
}
