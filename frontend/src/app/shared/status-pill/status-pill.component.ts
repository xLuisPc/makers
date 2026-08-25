import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core'
import { LoanStatus } from '../../core/models/api.models'

const LABELS: Record<LoanStatus, string> = {
  PENDING: 'Pendiente',
  APPROVED: 'Aprobado',
  REJECTED: 'Rechazado',
}

@Component({
  selector: 'app-status-pill',
  standalone: true,
  template: '<span class="status" [class]="cssClass()">{{ label() }}</span>',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class StatusPillComponent {
  readonly status = input.required<LoanStatus>()
  readonly label = computed(() => LABELS[this.status()])
  readonly cssClass = computed(() => `status status--${this.status().toLowerCase()}`)
}
