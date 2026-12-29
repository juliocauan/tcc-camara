import { InjectionToken } from '@angular/core';

export interface ConfiguracaoExecucao {
  urlBaseApi: string;
}

declare global {
  interface Window {
    tccDesktop?: ConfiguracaoExecucao;
  }
}

export function lerConfiguracaoExecucao(): ConfiguracaoExecucao {
  const ponte = typeof window !== 'undefined' ? window.tccDesktop : undefined;
  return { urlBaseApi: ponte?.urlBaseApi ?? 'http://localhost:8080' };
}

export const CONFIGURACAO_EXECUCAO = new InjectionToken<ConfiguracaoExecucao>('CONFIGURACAO_EXECUCAO', {
  providedIn: 'root',
  factory: lerConfiguracaoExecucao,
});
