'use strict';

const { spawn } = require('node:child_process');
const fs = require('node:fs');
const http = require('node:http');
const net = require('node:net');
const path = require('node:path');

function encontrarPortaLivre() {
  return new Promise((resolve, reject) => {
    const servidor = net.createServer();
    servidor.unref();
    servidor.on('error', reject);
    servidor.listen(0, '127.0.0.1', () => {
      const { port } = servidor.address();
      servidor.close(() => resolve(port));
    });
  });
}

function resolverCaminhosBackend(app) {
  if (app.isPackaged) {
    const executavel = process.platform === 'win32' ? 'java.exe' : 'java';
    return {
      java: path.join(process.resourcesPath, 'jre', 'bin', executavel),
      jar: path.join(process.resourcesPath, 'backend', 'tcc-camara-backend.jar'),
    };
  }
  const javaHome = process.env.JAVA_HOME;
  return {
    java: javaHome ? path.join(javaHome, 'bin', 'java') : 'java',
    jar: path.resolve(__dirname, '..', '..', 'backend', 'target', 'tcc-camara-backend.jar'),
  };
}

function iniciarBackend({ app, porta, arquivoLog }) {
  const { java, jar } = resolverCaminhosBackend(app);
  if (!fs.existsSync(jar)) {
    throw new Error(`JAR do backend não encontrado em ${jar}. Rode "mvn package" em backend/.`);
  }
  const argumentos = [
    '-Xms64m',
    '-Xmx256m',
    '-XX:+UseSerialGC',
    '-XX:TieredStopAtLevel=1',
    '-Xss512k',
    '-jar',
    jar,
    `--server.port=${porta}`,
  ];
  const log = fs.createWriteStream(arquivoLog, { flags: 'a' });
  const filho = spawn(java, argumentos, {
    env: process.env,
    stdio: ['ignore', 'pipe', 'pipe'],
    windowsHide: true,
  });
  filho.stdout.pipe(log);
  filho.stderr.pipe(log);
  return filho;
}

function aguardarSaude(porta, { tempoLimiteMs = 60_000, intervaloMs = 300 } = {}) {
  const prazo = Date.now() + tempoLimiteMs;
  return new Promise((resolve, reject) => {
    const tentar = () => {
      const requisicao = http.get({ host: '127.0.0.1', port: porta, path: '/actuator/health', timeout: 1_000 }, (resposta) => {
        resposta.resume();
        if (resposta.statusCode === 200) return resolve();
        repetir();
      });
      requisicao.on('error', repetir);
      requisicao.on('timeout', () => requisicao.destroy());
    };
    const repetir = () => {
      if (Date.now() > prazo) return reject(new Error('O serviço local não respondeu a tempo.'));
      setTimeout(tentar, intervaloMs);
    };
    tentar();
  });
}

function pararBackend(filho) {
  if (!filho || filho.exitCode !== null) return;
  if (process.platform === 'win32') {
    spawn('taskkill', ['/pid', String(filho.pid), '/t', '/f']);
  } else {
    filho.kill('SIGTERM');
  }
}

module.exports = { encontrarPortaLivre, iniciarBackend, aguardarSaude, pararBackend };
