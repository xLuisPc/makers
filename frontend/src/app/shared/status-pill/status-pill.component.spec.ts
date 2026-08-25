import { ComponentFixture, TestBed } from '@angular/core/testing'
import { describe, expect, it } from 'vitest'
import { LoanStatus } from '../../core/models/api.models'
import { StatusPillComponent } from './status-pill.component'

describe('StatusPillComponent', () => {
  it.each([
    ['PENDING', 'Pendiente'],
    ['APPROVED', 'Aprobado'],
    ['REJECTED', 'Rechazado'],
  ] as Array<[LoanStatus, string]>)('traduce %s para la interfaz', async (status, label) => {
    await TestBed.configureTestingModule({ imports: [StatusPillComponent] }).compileComponents()
    const fixture: ComponentFixture<StatusPillComponent> = TestBed.createComponent(StatusPillComponent)
    fixture.componentRef.setInput('status', status)
    fixture.detectChanges()

    const pill = fixture.nativeElement.querySelector('.status') as HTMLElement
    expect(pill.textContent?.trim()).toBe(label)
    expect(pill.classList.contains(`status--${status.toLowerCase()}`)).toBe(true)
  })
})
