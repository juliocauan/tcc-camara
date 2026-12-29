import { Routes } from '@angular/router';

export const rotas: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'proposicoes' },
  {
    path: 'proposicoes',
    title: 'Buscar proposições',
    loadComponent: () =>
      import('./funcionalidades/busca/busca-proposicoes.pagina').then((m) => m.PaginaBuscaProposicoes),
  },
  {
    path: 'proposicoes/:id',
    title: 'Proposição',
    loadComponent: () =>
      import('./funcionalidades/detalhe/detalhe-proposicao.pagina').then((m) => m.PaginaDetalheProposicao),
  },
  {
    path: 'acompanhadas',
    title: 'Proposições acompanhadas',
    loadComponent: () =>
      import('./funcionalidades/acompanhadas/proposicoes-acompanhadas.pagina').then(
        (m) => m.PaginaProposicoesAcompanhadas,
      ),
  },
  {
    path: 'historico',
    title: 'Histórico',
    loadComponent: () => import('./funcionalidades/historico/historico.pagina').then((m) => m.PaginaHistorico),
  },
  { path: '**', redirectTo: 'proposicoes' },
];
