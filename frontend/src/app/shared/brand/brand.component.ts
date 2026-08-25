import { ChangeDetectionStrategy, Component, input } from '@angular/core'

@Component({
  selector: 'app-brand',
  standalone: true,
  template: `
    <div class="brand" [class.brand--inverse]="inverse()" aria-label="Makers Crédito">
      <span class="brand__mark" aria-hidden="true">M</span>
      <span>Makers <strong>Crédito</strong></span>
    </div>
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BrandComponent {
  readonly inverse = input(false)
}
