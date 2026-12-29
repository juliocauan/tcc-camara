export interface ItemProposicao {
  id: number;
  referencia: string;
  ementa: string;
  apresentadaEm: string | null;
}

export interface PaginaProposicoes {
  itens: ItemProposicao[];
  pagina: number;
}

export interface SituacaoProposicao {
  descricao: string | null;
  siglaOrgao: string | null;
  atualizadaEm: string;
  descricaoTramitacao: string | null;
  despacho: string | null;
}

export interface DetalhesProposicao {
  id: number;
  referencia: string;
  ementa: string;
  palavrasChave: string;
  apresentadaEm: string | null;
  urlInteiroTeor: string | null;
  situacao: SituacaoProposicao | null;
  acompanhada: boolean;
}

export interface ProposicaoAcompanhada {
  proposicao: ItemProposicao;
  acompanhadaDesde: string;
}

export interface ConsultaRecente {
  proposicao: ItemProposicao;
  consultadaEm: string;
}

export type Certeza = 'BAIXA' | 'MEDIA' | 'ALTA';

export interface TermoExplicado {
  id: string;
  termo: string;
  explicacao: string;
}

export interface ResumoProposicao {
  resumoSimples: string;
  oQueMuda: string;
  quemEAfetado: string;
  comoSeraAplicada: string;
  impactos: { area: string; descricao: string; certeza: Certeza }[];
  termosExplicados: TermoExplicado[];
  aviso: string;
}

export type TipoProposicao = 'PL' | 'PEC';

export interface FiltrosBusca {
  tipo?: TipoProposicao | '' | null;
  numero?: number | null;
  ano?: number | null;
  palavrasChave?: string | null;
  pagina?: number;
}

export interface ProblemaApi {
  status: number;
  detalhe?: string;
}
