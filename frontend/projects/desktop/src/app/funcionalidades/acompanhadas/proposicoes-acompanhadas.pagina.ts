import { DatePipe } from '@angular/common';
import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ProblemaApi, ProposicaoAcompanhada } from '../../nucleo/modelos';
import { PortaLegislativa } from '../../nucleo/porta-legislativa';
import { CartaoProposicao } from '../compartilhado/cartao-proposicao.componente';

@Component({
  selector: 'app-proposicoes-acompanhadas',
  imports: [DatePipe, CartaoProposicao],
  templateUrl: './proposicoes-acompanhadas.pagina.html',
})
export class PaginaProposicoesAcompanhadas implements OnInit {
  private readonly porta = inject(PortaLegislativa);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly acompanhadas = signal<ProposicaoAcompanhada[] | null>(null);
  protected readonly erro = signal<string | null>(null);

  ngOnInit(): void {
    this.porta
      .listarAcompanhadas()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (acompanhadas) => this.acompanhadas.set(acompanhadas),
        error: (problema: ProblemaApi) =>
          this.erro.set(problema.detalhe ?? 'Não foi possível carregar as proposições acompanhadas.'),
      });
  }

  protected deixarDeAcompanhar(id: number): void {
    this.porta
      .deixarDeAcompanhar(id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => this.acompanhadas.update((lista) => lista?.filter((item) => item.proposicao.id !== id) ?? null),
        error: (problema: ProblemaApi) => this.erro.set(problema.detalhe ?? 'Não foi possível deixar de acompanhar.'),
      });
  }
}
