import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { FiltrosBusca, ItemProposicao, ProblemaApi, TipoProposicao } from '../../nucleo/modelos';
import { PortaLegislativa } from '../../nucleo/porta-legislativa';
import { CartaoProposicao } from '../compartilhado/cartao-proposicao.componente';

const TIPOS_PROPOSICAO: readonly { sigla: TipoProposicao; rotulo: string }[] = [
  { sigla: 'PL', rotulo: 'Projeto de Lei (PL)' },
  { sigla: 'PEC', rotulo: 'Proposta de Emenda à Constituição (PEC)' },
];

@Component({
  selector: 'app-busca-proposicoes',
  imports: [ReactiveFormsModule, CartaoProposicao],
  templateUrl: './busca-proposicoes.pagina.html',
  styleUrl: './busca-proposicoes.pagina.scss',
})
export class PaginaBuscaProposicoes implements OnInit {
  private readonly porta = inject(PortaLegislativa);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly tiposProposicao = TIPOS_PROPOSICAO;
  protected readonly formulario = inject(FormBuilder).group({
    tipo: ['' as TipoProposicao | ''],
    numero: [null as number | null],
    ano: [null as number | null],
    palavrasChave: [''],
  });

  protected readonly proposicoes = signal<ItemProposicao[]>([]);
  protected readonly carregando = signal(false);
  protected readonly erro = signal<string | null>(null);
  protected readonly pagina = signal(1);

  ngOnInit(): void {
    this.buscar();
  }

  protected buscar(pagina = 1): void {
    const filtros: FiltrosBusca = { ...this.formulario.getRawValue(), pagina };
    this.carregando.set(true);
    this.erro.set(null);
    this.porta
      .buscarProposicoes(filtros)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (resultado) => {
          this.proposicoes.set(resultado.itens);
          this.pagina.set(resultado.pagina);
          this.carregando.set(false);
        },
        error: (problema: ProblemaApi) => {
          this.erro.set(problema.detalhe ?? 'Não foi possível buscar as proposições.');
          this.carregando.set(false);
        },
      });
  }
}
