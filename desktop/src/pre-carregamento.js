'use strict';

const { contextBridge, ipcRenderer } = require('electron');

const configuracao = ipcRenderer.sendSync('tcc:configuracao-execucao');

contextBridge.exposeInMainWorld('tccDesktop', {
  urlBaseApi: configuracao.urlBaseApi,
});
