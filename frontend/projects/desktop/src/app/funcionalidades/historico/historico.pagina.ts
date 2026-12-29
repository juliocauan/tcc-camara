import { DatePipe } from '@angular/common';
import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ConsultaRecente, ProblemaApi } from '../../nucleo/modelos';
import { PortaLegislativa } from '../../nucleo/porta-legislativa';
import { CartaoProposicao } from '../compartilhado/cartao-proposicao.componente';

@Component({
  selector: 'app-historico',
  imports: [DatePipe, CartaoProposicao],
  templateUrl: './historico.pagina.html',
  styleUrl: './historico.pagina.scss',
})
export class PaginaHistorico implements OnInit {
  private readonly porta = inject(PortaLegislativa);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly consultas = signal<ConsultaRecente[] | null>(null);
  protected readonly erro = signal<string | null>(null);

  ngOnInit(): void {
    this.porta
      .listarHistorico()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (consultas) => this.consultas.set(consultas),
        error: (problema: ProblemaApi) => this.erro.set(problema.detalhe ?? 'Não foi possível carregar o histórico.'),
      });
  }

  protected limpar(): void {
    if (!confirm('Apagar todo o histórico de proposições consultadas?')) return;
    this.porta
      .limparHistorico()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => this.consultas.set([]),
        error: (problema: ProblemaApi) => this.erro.set(problema.detalhe ?? 'Não foi possível limpar o histórico.'),
      });
  }
}
