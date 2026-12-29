import { HttpClient, HttpErrorResponse, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { catchError, Observable, of, throwError } from 'rxjs';
import { CONFIGURACAO_EXECUCAO } from './configuracao-execucao';
import {
  ConsultaRecente,
  DetalhesProposicao,
  FiltrosBusca,
  PaginaProposicoes,
  ProblemaApi,
  ProposicaoAcompanhada,
  ResumoProposicao,
} from './modelos';
import { PortaLegislativa } from './porta-legislativa';

@Injectable()
export class PortaLegislativaHttp extends PortaLegislativa {
  private readonly http = inject(HttpClient);
  private readonly urlApi = `${inject(CONFIGURACAO_EXECUCAO).urlBaseApi}/api`;
  private readonly urlProposicoes = `${this.urlApi}/proposicoes`;

  buscarProposicoes(filtros: FiltrosBusca): Observable<PaginaProposicoes> {
    let parametros = new HttpParams().set('pagina', filtros.pagina ?? 1);
    if (filtros.tipo) parametros = parametros.set('tipo', filtros.tipo);
    if (filtros.numero) parametros = parametros.set('numero', filtros.numero);
    if (filtros.ano) parametros = parametros.set('ano', filtros.ano);
    if (filtros.palavrasChave?.trim()) parametros = parametros.set('palavrasChave', filtros.palavrasChave.trim());
    return this.http
      .get<PaginaProposicoes>(this.urlProposicoes, { params: parametros })
      .pipe(catchError(paraProblema));
  }

  obterProposicao(id: number): Observable<DetalhesProposicao> {
    return this.http.get<DetalhesProposicao>(`${this.urlProposicoes}/${id}`).pipe(catchError(paraProblema));
  }

  buscarResumo(id: number): Observable<ResumoProposicao | null> {
    return this.http.get<ResumoProposicao>(`${this.urlProposicoes}/${id}/resumo`).pipe(
      catchError((erro: HttpErrorResponse) => (erro.status === 404 ? of(null) : paraProblema(erro))),
    );
  }

  resumir(id: number): Observable<ResumoProposicao> {
    return this.http
      .post<ResumoProposicao>(`${this.urlProposicoes}/${id}/resumo`, null)
      .pipe(catchError(paraProblema));
  }

  listarAcompanhadas(): Observable<ProposicaoAcompanhada[]> {
    return this.http
      .get<ProposicaoAcompanhada[]>(`${this.urlProposicoes}/acompanhadas`)
      .pipe(catchError(paraProblema));
  }

  acompanhar(id: number): Observable<void> {
    return this.http.put<void>(`${this.urlProposicoes}/${id}/acompanhamento`, null).pipe(catchError(paraProblema));
  }

  deixarDeAcompanhar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.urlProposicoes}/${id}/acompanhamento`).pipe(catchError(paraProblema));
  }

  listarHistorico(): Observable<ConsultaRecente[]> {
    return this.http.get<ConsultaRecente[]>(`${this.urlProposicoes}/historico`).pipe(catchError(paraProblema));
  }

  limparHistorico(): Observable<void> {
    return this.http.delete<void>(`${this.urlProposicoes}/historico`).pipe(catchError(paraProblema));
  }
}

interface CorpoProblema {
  detail?: string;
}

function paraProblema(erro: HttpErrorResponse): Observable<never> {
  const corpo = erro.error as CorpoProblema | null;
  const problema: ProblemaApi = {
    status: erro.status,
    detalhe:
      corpo?.detail ??
      (erro.status === 0
        ? 'Não foi possível falar com o serviço local do aplicativo.'
        : 'Ocorreu um erro inesperado.'),
  };
  return throwError(() => problema);
}
