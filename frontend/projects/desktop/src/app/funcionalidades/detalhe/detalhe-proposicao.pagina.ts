import { DatePipe, Location } from '@angular/common';
import { Component, DestroyRef, inject, input, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DetalhesProposicao, ProblemaApi } from '../../nucleo/modelos';
import { NomeOrgaoPipe } from '../../nucleo/nome-orgao.pipe';
import { PortaLegislativa } from '../../nucleo/porta-legislativa';
import { PainelResumo } from './painel-resumo.componente';

@Component({
  selector: 'app-detalhe-proposicao',
  imports: [DatePipe, NomeOrgaoPipe, PainelResumo],
  templateUrl: './detalhe-proposicao.pagina.html',
  styleUrl: './detalhe-proposicao.pagina.scss',
})
export class PaginaDetalheProposicao implements OnInit {
  private readonly porta = inject(PortaLegislativa);
  private readonly destroyRef = inject(DestroyRef);
  private readonly location = inject(Location);

  readonly id = input.required<string>();

  protected readonly proposicao = signal<DetalhesProposicao | null>(null);
  protected readonly erro = signal<string | null>(null);
  protected readonly acompanhada = signal(false);
  protected readonly alterandoAcompanhamento = signal(false);
  protected readonly erroAcompanhamento = signal<string | null>(null);

  ngOnInit(): void {
    this.porta
      .obterProposicao(Number(this.id()))
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (proposicao) => {
          this.proposicao.set(proposicao);
          this.acompanhada.set(proposicao.acompanhada);
        },
        error: (problema: ProblemaApi) => this.erro.set(problema.detalhe ?? 'Não foi possível abrir a proposição.'),
      });
  }

  protected voltar(): void {
    this.location.back();
  }

  protected alternarAcompanhamento(id: number): void {
    const acompanhar = !this.acompanhada();
    this.alterandoAcompanhamento.set(true);
    this.erroAcompanhamento.set(null);
    (acompanhar ? this.porta.acompanhar(id) : this.porta.deixarDeAcompanhar(id))
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.acompanhada.set(acompanhar);
          this.alterandoAcompanhamento.set(false);
        },
        error: (problema: ProblemaApi) => {
          this.alterandoAcompanhamento.set(false);
          this.erroAcompanhamento.set(problema.detalhe ?? 'Não foi possível alterar o acompanhamento.');
        },
      });
  }
}
