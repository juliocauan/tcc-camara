import { Observable } from 'rxjs';
import {
  ConsultaRecente,
  DetalhesProposicao,
  FiltrosBusca,
  PaginaProposicoes,
  ProposicaoAcompanhada,
  ResumoProposicao,
} from './modelos';

export abstract class PortaLegislativa {
  abstract buscarProposicoes(filtros: FiltrosBusca): Observable<PaginaProposicoes>;

  abstract obterProposicao(id: number): Observable<DetalhesProposicao>;

  abstract buscarResumo(id: number): Observable<ResumoProposicao | null>;

  abstract resumir(id: number): Observable<ResumoProposicao>;

  abstract listarAcompanhadas(): Observable<ProposicaoAcompanhada[]>;

  abstract acompanhar(id: number): Observable<void>;

  abstract deixarDeAcompanhar(id: number): Observable<void>;

  abstract listarHistorico(): Observable<ConsultaRecente[]>;

  abstract limparHistorico(): Observable<void>;
}
