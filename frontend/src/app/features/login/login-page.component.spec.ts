import { ComponentFixture, TestBed } from '@angular/core/testing'
import { provideMockStore } from '@ngrx/store/testing'
import { Store } from '@ngrx/store'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { initialAuthState } from '../../store/auth/auth.reducer'
import { LoginPageComponent } from './login-page.component'

describe('LoginPageComponent', () => {
  let fixture: ComponentFixture<LoginPageComponent>
  let component: LoginPageComponent
  let store: Store

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LoginPageComponent],
      providers: [provideMockStore({ initialState: { auth: initialAuthState } })],
    }).compileComponents()
    fixture = TestBed.createComponent(LoginPageComponent)
    component = fixture.componentInstance
    store = TestBed.inject(Store)
    fixture.detectChanges()
  })

  it('carga de forma explícita las credenciales demo del cliente', () => {
    component.useDemo('usuario@test.com')

    expect(component.loginForm.getRawValue()).toEqual({
      email: 'usuario@test.com',
      password: '123',
    })
  })

  it('valida el email antes de enviar la acción de login', () => {
    const dispatch = vi.spyOn(store, 'dispatch')
    component.loginForm.setValue({ email: 'no-es-email', password: '123' })

    component.submit()

    expect(component.loginForm.controls.email.hasError('email')).toBe(true)
    expect(dispatch).not.toHaveBeenCalled()
  })
})
