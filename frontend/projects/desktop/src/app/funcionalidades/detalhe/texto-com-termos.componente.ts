import { Component, computed, input } from '@angular/core';
import { TermoExplicado } from '../../nucleo/modelos';

const MARCACAO_TERMO = /<termo id="([^"]+)">([\s\S]*?)<\/termo>/g;

let proximaInstancia = 0;

interface Trecho {
  texto: string;
  termo?: TermoExplicado;
}

function separarTrechos(texto: string, termos: readonly TermoExplicado[]): Trecho[] {
  const termosPorId = new Map(termos.map((termo) => [termo.id, termo]));
  const trechos: Trecho[] = [];
  let inicio = 0;
  for (const marcacao of texto.matchAll(MARCACAO_TERMO)) {
    if (marcacao.index > inicio) trechos.push({ texto: texto.slice(inicio, marcacao.index) });
    trechos.push({ texto: marcacao[2], termo: termosPorId.get(marcacao[1]) });
    inicio = marcacao.index + marcacao[0].length;
  }
  if (inicio < texto.length) trechos.push({ texto: texto.slice(inicio) });
  return trechos;
}

@Component({
  selector: 'app-texto-com-termos',
  template: `
    @for (trecho of trechos(); track $index) {
      @if (trecho.termo; as termo) {
        <span class="termo" tabindex="0" [attr.aria-describedby]="prefixoId + '-' + $index"
          >{{ trecho.texto }}<span class="explicacao" role="tooltip" [id]="prefixoId + '-' + $index"
            ><strong>{{ termo.termo }}</strong> {{ termo.explicacao }}</span
          ></span
        >
      } @else {
        <ng-container>{{ trecho.texto }}</ng-container>
      }
    }
  `,
  styleUrl: './texto-com-termos.componente.scss',
})
export class TextoComTermos {
  readonly texto = input.required<string>();
  readonly termos = input.required<readonly TermoExplicado[]>();

  protected readonly prefixoId = `termo-${proximaInstancia++}`;
  protected readonly trechos = computed(() => separarTrechos(this.texto(), this.termos()));
}
