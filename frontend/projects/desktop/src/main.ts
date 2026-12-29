import { bootstrapApplication } from '@angular/platform-browser';
import { Aplicativo } from './app/app';
import { configuracaoApp } from './app/app.config';

bootstrapApplication(Aplicativo, configuracaoApp).catch((erro) => console.error(erro));
