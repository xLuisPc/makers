import { ChangeDetectionStrategy, Component, input } from '@angular/core'

@Component({
  selector: 'app-error-notice',
  standalone: true,
  template: `
    @if (error()) {
      <div class="notice notice--error" role="alert">
        <span aria-hidden="true">!</span>
        <span>{{ error() }}</span>
      </div>
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ErrorNoticeComponent {
  readonly error = input<string | null>(null)
}
