import { Component, computed, DestroyRef, inject, input, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize, interval } from 'rxjs';
import { Certeza, ProblemaApi, ResumoProposicao } from '../../nucleo/modelos';
import { PortaLegislativa } from '../../nucleo/porta-legislativa';
import { TextoComTermos } from './texto-com-termos.componente';

const ROTULOS_CERTEZA: Record<Certeza, string> = {
  ALTA: 'certeza alta',
  MEDIA: 'certeza média',
  BAIXA: 'possibilidade',
};

const ETAPAS: readonly { aPartirDe: number; texto: string }[] = [
  { aPartirDe: 0, texto: 'Lendo o texto completo da proposta…' },
  { aPartirDe: 8, texto: 'Identificando o que muda na prática…' },
  { aPartirDe: 20, texto: 'Vendo quem é afetado…' },
  { aPartirDe: 35, texto: 'Traduzindo os termos difíceis…' },
  { aPartirDe: 55, texto: 'Quase pronto, revisando o resumo…' },
];

const PROGRESSO_MAXIMO_ESTIMADO = 95;
const SEGUNDOS_TIPICOS = 30;

@Component({
  selector: 'app-painel-resumo',
  imports: [TextoComTermos],
  templateUrl: './painel-resumo.componente.html',
  styleUrl: './painel-resumo.componente.scss',
})
export class PainelResumo implements OnInit {
  private readonly porta = inject(PortaLegislativa);
  private readonly destroyRef = inject(DestroyRef);

  readonly idProposicao = input.required<number>();

  protected readonly resumo = signal<ResumoProposicao | null>(null);
  protected readonly gerando = signal(false);
  protected readonly erro = signal<string | null>(null);
  protected readonly segundosDecorridos = signal(0);

  protected readonly progresso = computed(() =>
    Math.round(PROGRESSO_MAXIMO_ESTIMADO * (1 - Math.exp(-this.segundosDecorridos() / SEGUNDOS_TIPICOS))),
  );
  protected readonly etapa = computed(
    () => [...ETAPAS].reverse().find((etapa) => this.segundosDecorridos() >= etapa.aPartirDe)!.texto,
  );

  ngOnInit(): void {
    this.porta
      .buscarResumo(this.idProposicao())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({ next: (resumo) => this.resumo.set(resumo), error: () => this.resumo.set(null) });
  }

  protected gerar(): void {
    this.gerando.set(true);
    this.erro.set(null);
    this.segundosDecorridos.set(0);
    const cronometro = interval(1000)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((segundo) => this.segundosDecorridos.set(segundo + 1));
    this.porta
      .resumir(this.idProposicao())
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => {
          cronometro.unsubscribe();
          this.gerando.set(false);
        }),
      )
      .subscribe({
        next: (resumo) => this.resumo.set(resumo),
        error: (problema: ProblemaApi) => this.erro.set(problema.detalhe ?? 'Não foi possível gerar o resumo.'),
      });
  }

  protected rotuloCerteza(certeza: Certeza): string {
    return ROTULOS_CERTEZA[certeza];
  }
}
