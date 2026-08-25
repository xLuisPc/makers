import { ChangeDetectionStrategy, Component, input } from '@angular/core'

@Component({
  selector: 'app-empty-state',
  standalone: true,
  template: `
    <div class="empty-state">
      <span class="empty-state__icon" aria-hidden="true">□</span>
      <h3>{{ title() }}</h3>
      <p>{{ description() }}</p>
    </div>
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class EmptyStateComponent {
  readonly title = input.required<string>()
  readonly description = input.required<string>()
}
