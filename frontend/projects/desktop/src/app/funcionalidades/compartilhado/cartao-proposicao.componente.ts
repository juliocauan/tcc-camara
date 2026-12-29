import { DatePipe } from '@angular/common';
import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ItemProposicao } from '../../nucleo/modelos';

@Component({
  selector: 'app-cartao-proposicao',
  imports: [RouterLink, DatePipe],
  template: `
    <a [routerLink]="['/proposicoes', proposicao().id]" class="referencia">{{ proposicao().referencia }}</a>
    @if (proposicao().apresentadaEm) {
      <span class="data">apresentada em {{ proposicao().apresentadaEm | date: 'dd/MM/yyyy' }}</span>
    }
    <ng-content />
    <p>{{ proposicao().ementa }}</p>
  `,
  styleUrl: './cartao-proposicao.componente.scss',
})
export class CartaoProposicao {
  readonly proposicao = input.required<ItemProposicao>();
}
