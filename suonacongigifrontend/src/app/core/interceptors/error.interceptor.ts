import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { UiService } from '../services/ui.service';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const ui = inject(UiService);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      // 1. Messaggio generico di base
      let message = 'Si è verificato un errore imprevisto nella comunicazione con il server.';

      // 2. Estrazione del messaggio reale dal backend
      if (typeof error.error === 'string' && error.error.length > 0) {
        // Se il backend manda testo semplice (es. RuntimeException)
        message = error.error;
      } else if (error.error && typeof error.error === 'object' && error.error.message) {
        // Se il backend manda un JSON strutturato
        message = error.error.message;
      } else if (error.message && !error.status) {
        // Errore lato client (es. rete assente)
        message = error.message;
      }

      // Mostriamo il messaggio nell'interfaccia
      ui.showError(message);

      return throwError(() => error);
    })
  );
};
