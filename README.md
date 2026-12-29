# Legislação ao Alcance

Aplicativo desktop para acompanhar proposições (PL e PEC) da Câmara dos Deputados, com resumos em
linguagem simples gerados pela IA Jurema. Trabalho de Conclusão de Curso.

## Estrutura

- `backend`: API local em Spring Boot, com SQLite
- `frontend`: telas em Angular
- `desktop`: aplicativo Electron, que inicia o backend e exibe as telas
- `scripts`: geração do JRE embutido e medição de memória

## Como rodar

Requer JDK 25, Maven 3.9, Node 20+ e uma chave da API da Jurema, criada em jurema.ai:

```bash
export TCC_CAMARA_JUREMA_CHAVE=jur_live_...
make iniciar
```

Sem a chave, a busca e o detalhe das proposições funcionam, mas não é possível gerar novos resumos.
Ao gerar um resumo, o texto público da proposição é enviado à API da Jurema.

## Instaladores

```bash
make instalador           # Linux: .deb, .rpm e AppImage
make instalador-windows   # Windows: .exe
```

Os arquivos são gerados em `desktop/dist`.

## Configuração

| Variável | Padrão | Uso |
|---|---|---|
| `TCC_CAMARA_JUREMA_CHAVE` | (vazia) | Chave da API da Jurema |
| `TCC_CAMARA_BANCO` | `~/.tcc-camara/tcc-camara.db` | Arquivo do banco de dados |
| `TCC_CAMARA_MODELO` | `jurema-raiz` | Modelo usado nos resumos |
| `TCC_CAMARA_URL_JUREMA` | `https://api.jurema.ai/v1` | Endereço da API da Jurema |
| `TCC_CAMARA_LOG_IA` | `false` | Registra prompts e respostas no log |
