import { registerLocaleData } from '@angular/common';
import { provideHttpClient } from '@angular/common/http';
import localePt from '@angular/common/locales/pt';
import { ApplicationConfig, LOCALE_ID, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter, withComponentInputBinding, withHashLocation } from '@angular/router';

import { rotas } from './app.routes';
import { PortaLegislativa } from './nucleo/porta-legislativa';
import { PortaLegislativaHttp } from './nucleo/porta-legislativa-http';

registerLocaleData(localePt);

export const configuracaoApp: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(rotas, withHashLocation(), withComponentInputBinding()),
    provideHttpClient(),
    { provide: PortaLegislativa, useClass: PortaLegislativaHttp },
    { provide: LOCALE_ID, useValue: 'pt-BR' },
  ],
};
