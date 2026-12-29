'use strict';

const { app, BrowserWindow, dialog, ipcMain, Menu, shell } = require('electron');
const path = require('node:path');
const { encontrarPortaLivre, iniciarBackend, aguardarSaude, pararBackend } = require('./processo-backend');

const medicao = process.env.TCC_MEDIR === '1';
let backend = null;
let codigoSaida = 0;
let configuracaoExecucao = null;

if (!app.requestSingleInstanceLock()) {
  app.quit();
}

ipcMain.on('tcc:configuracao-execucao', (evento) => {
  evento.returnValue = configuracaoExecucao;
});

function entradaRenderer() {
  if (process.env.ELECTRON_START_URL) return { url: process.env.ELECTRON_START_URL };
  const arquivo = app.isPackaged
    ? path.join(process.resourcesPath, 'renderer', 'index.html')
    : path.resolve(__dirname, '..', '..', 'frontend', 'dist', 'desktop', 'browser', 'index.html');
  return { arquivo };
}

function criarAbertura() {
  const abertura = new BrowserWindow({ width: 420, height: 240, frame: false, resizable: false, show: true });
  abertura.loadFile(path.join(__dirname, 'abertura.html'));
  return abertura;
}

function criarJanelaPrincipal() {
  const janela = new BrowserWindow({
    width: 1200,
    height: 820,
    show: false,
    title: 'Legislação ao Alcance',
    webPreferences: {
      preload: path.join(__dirname, 'pre-carregamento.js'),
      contextIsolation: true,
      nodeIntegration: false,
      sandbox: true,
    },
  });

  janela.webContents.setWindowOpenHandler(({ url }) => {
    if (url.startsWith('https://')) shell.openExternal(url);
    return { action: 'deny' };
  });
  janela.webContents.on('will-navigate', (evento, url) => {
    const entrada = entradaRenderer();
    const permitida = entrada.url ? url.startsWith(entrada.url) : url.startsWith('file://');
    if (!permitida) evento.preventDefault();
  });

  const entrada = entradaRenderer();
  if (entrada.url) janela.loadURL(entrada.url);
  else janela.loadFile(entrada.arquivo);
  return janela;
}

async function iniciar() {
  Menu.setApplicationMenu(null);
  const abertura = medicao ? null : criarAbertura();
  const porta = await encontrarPortaLivre();
  configuracaoExecucao = { urlBaseApi: `http://127.0.0.1:${porta}` };
  const pastaLogs = app.getPath('userData');

  const inicio = Date.now();
  backend = iniciarBackend({
    app,
    porta,
    arquivoLog: path.join(pastaLogs, 'backend.log'),
  });
  backend.on('exit', (codigo) => {
    if (!app.isQuitting) {
      dialog.showErrorBox('Legislação ao Alcance', `O serviço local parou (código ${codigo}). O aplicativo será fechado.`);
      app.quit();
    }
  });

  await aguardarSaude(porta);
  console.log(`[tcc] backend pronto em ${Date.now() - inicio} ms na porta ${porta}`);

  const janela = criarJanelaPrincipal();
  janela.once('ready-to-show', () => {
    abertura?.destroy();
    if (!medicao) janela.show();
  });
  if (medicao) executarMedicao(janela);
}

function executarMedicao(janela) {
  janela.webContents.once('did-finish-load', async () => {
    try {
      const referencias = await janela.webContents.executeJavaScript(`
        new Promise((resolve, reject) => {
          const inicio = Date.now();
          const verificar = () => {
            const itens = [...document.querySelectorAll('.resultados li .referencia')].map((a) => a.textContent.trim());
            const erro = document.querySelector('.erro');
            if (itens.length) return resolve(itens);
            if (erro) return reject(new Error(erro.textContent));
            if (Date.now() - inicio > 30000) return reject(new Error('tempo esgotado'));
            setTimeout(verificar, 250);
          };
          verificar();
        })`);
      console.log(`[tcc] medição: ${referencias.length} proposições (${referencias.slice(0, 3).join(', ')})`);
      const painelIa = await janela.webContents.executeJavaScript(`
        new Promise((resolve, reject) => {
          document.querySelector('.resultados li .referencia').click();
          const inicio = Date.now();
          const verificar = () => {
            if (document.querySelector('[data-testid=resumo-simples]')) return resolve('resumo já gerado (cache)');
            if (document.querySelector('.resumo .gerar')) return resolve('botão de gerar resumo');
            if (Date.now() - inicio > 30000) return reject(new Error('painel de IA não apareceu'));
            setTimeout(verificar, 250);
          };
          verificar();
        })`);
      console.log(`[tcc] medição: painel de IA mostra ${painelIa}`);
      await medirResumo(janela);
      codigoSaida = 0;
    } catch (erro) {
      console.error(`[tcc] medição FALHOU: ${erro.message}`);
      codigoSaida = 1;
    }
    app.quit();
  });
}

async function medirResumo(janela) {
  const segundos = await janela.webContents.executeJavaScript(`
    new Promise((resolve, reject) => {
      const botao = document.querySelector('.resumo .gerar');
      if (!botao) return reject(new Error('IA não está pronta'));
      const inicio = performance.now();
      botao.click();
      const verificar = () => {
        if (document.querySelector('[data-testid=resumo-simples]')) return resolve((performance.now() - inicio) / 1000);
        const erro = document.querySelector('.resumo .erro');
        if (erro) return reject(new Error(erro.textContent));
        if (performance.now() - inicio > 300000) return reject(new Error('tempo esgotado'));
        setTimeout(verificar, 250);
      };
      verificar();
    })`);
  console.log(`[tcc] resumo gerado pela interface em ${segundos.toFixed(1)} s`);
  const script = path.resolve(__dirname, '..', '..', 'scripts', 'medir-ram.sh');
  console.log(require('node:child_process').execFileSync(script, { encoding: 'utf8' }));
}

app.whenReady().then(() =>
  iniciar().catch((erro) => {
    console.error(erro);
    if (!medicao) dialog.showErrorBox('Legislação ao Alcance', erro.message);
    codigoSaida = 1;
    app.quit();
  }),
);

app.on('before-quit', () => {
  app.isQuitting = true;
  pararBackend(backend);
});

app.on('window-all-closed', () => app.quit());

app.on('will-quit', (evento) => {
  if (codigoSaida !== 0) {
    evento.preventDefault();
    app.exit(codigoSaida);
  }
});
