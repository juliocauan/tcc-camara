import { Pipe, PipeTransform } from '@angular/core';

const NOMES_ORGAOS: Readonly<Record<string, string>> = {
  PLEN: 'Plenário',
  MESA: 'Mesa Diretora da Câmara dos Deputados',
  CCP: 'Coordenação de Comissões Permanentes',
  CMO: 'Comissão Mista de Planos, Orçamentos Públicos e Fiscalização',
  CAPADR: 'Comissão de Agricultura, Pecuária, Abastecimento e Desenvolvimento Rural',
  CASP: 'Comissão de Administração e Serviço Público',
  CCJC: 'Comissão de Constituição e Justiça e de Cidadania',
  CCOM: 'Comissão de Comunicação',
  CCTI: 'Comissão de Ciência, Tecnologia e Inovação',
  CCULT: 'Comissão de Cultura',
  CDC: 'Comissão de Defesa do Consumidor',
  CDE: 'Comissão de Desenvolvimento Econômico',
  CDHMIR: 'Comissão de Direitos Humanos, Minorias e Igualdade Racial',
  CDU: 'Comissão de Desenvolvimento Urbano',
  CE: 'Comissão de Educação',
  CESPO: 'Comissão do Esporte',
  CFFC: 'Comissão de Fiscalização Financeira e Controle',
  CFT: 'Comissão de Finanças e Tributação',
  CICS: 'Comissão de Indústria, Comércio e Serviços',
  CIDOSO: 'Comissão de Defesa dos Direitos da Pessoa Idosa',
  CINDRE: 'Comissão de Integração Nacional e Desenvolvimento Regional',
  CLP: 'Comissão de Legislação Participativa',
  CMADS: 'Comissão de Meio Ambiente e Desenvolvimento Sustentável',
  CME: 'Comissão de Minas e Energia',
  CMULHER: 'Comissão de Defesa dos Direitos da Mulher',
  CPASF: 'Comissão de Previdência, Assistência Social, Infância, Adolescência e Família',
  CPD: 'Comissão de Defesa dos Direitos das Pessoas com Deficiência',
  CREDN: 'Comissão de Relações Exteriores e de Defesa Nacional',
  CSAUDE: 'Comissão de Saúde',
  CSPCCO: 'Comissão de Segurança Pública e Combate ao Crime Organizado',
  CTRAB: 'Comissão de Trabalho',
  CTUR: 'Comissão de Turismo',
  CVT: 'Comissão de Viação e Transportes',
};

@Pipe({ name: 'nomeOrgao' })
export class NomeOrgaoPipe implements PipeTransform {
  transform(sigla: string | null | undefined): string {
    if (!sigla) {
      return '—';
    }
    const nome = NOMES_ORGAOS[sigla.trim().toUpperCase()];
    return nome ? `${nome} (${sigla})` : sigla;
  }
}
