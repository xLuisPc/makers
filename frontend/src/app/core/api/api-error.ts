import { HttpErrorResponse } from '@angular/common/http'
import { ApiProblem } from '../models/api.models'

export function apiErrorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    const problem = error.error as ApiProblem | null
    return problem?.detail ?? 'No fue posible completar la operación'
  }
  return error instanceof Error ? error.message : 'Ocurrió un error inesperado'
}
