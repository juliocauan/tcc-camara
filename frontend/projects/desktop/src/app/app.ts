import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <header class="cabecalho">
      <a routerLink="/proposicoes" class="marca">Legislação ao Alcance</a>
      <span class="slogan">Acompanhe o que a Câmara dos Deputados vota, em linguagem simples</span>
      <nav class="navegacao" aria-label="Seções">
        <a routerLink="/proposicoes" routerLinkActive="ativa" [routerLinkActiveOptions]="{ exact: true }">Buscar</a>
        <a routerLink="/acompanhadas" routerLinkActive="ativa">Acompanhadas</a>
        <a routerLink="/historico" routerLinkActive="ativa">Histórico</a>
      </nav>
    </header>
    <main class="conteudo">
      <router-outlet />
    </main>
  `,
  styleUrl: './app.scss',
})
export class Aplicativo {}
