// Tipos da API. Cada um espelha um record Java em src/main/java/br/edu/sma/web/dto.
// Datas chegam como texto ISO-8601 (UTC).

export type StatusCandidatura =
  | 'RECEBIDO'
  | 'EM_ANALISE'
  | 'ANALISADO'
  | 'ERRO_ANALISE'
  | 'SELECIONADO'
  | 'AGUARDANDO_CANDIDATO'
  | 'ENTREVISTA_AGENDADA'
  | 'REJEITADO'

export type Recomendacao = 'ALTA' | 'MEDIA' | 'BAIXA'

/** VagaDto */
export interface Vaga {
  id: number
  titulo: string
  descricao: string
  requisitos: string[]
  criadoEm: string
}

/** NovaVagaRequest */
export interface NovaVaga {
  titulo: string
  descricao: string
  requisitos: string
}

/** AnaliseDto */
export interface Analise {
  nota: number
  recomendacao: Recomendacao
  resumo: string
  requisitosAtendidos: string[]
  requisitosFaltantes: string[]
  pontosFortes: string[]
  pontosAtencao: string[]
  /** "claude" ou "palavras-chave" */
  analisador: string
  modelo: string | null
  criadoEm: string
}

/** CandidaturaDto */
export interface Candidatura {
  id: number
  vagaId: number
  vagaTitulo: string
  arquivoNome: string
  nome: string | null
  email: string | null
  telefone: string | null
  status: StatusCandidatura
  criadoEm: string
  atualizadoEm: string
  analise: Analise | null
}

/** UploadResultadoDto */
export interface UploadResultado {
  arquivo: string
  sucesso: boolean
  candidaturaId: number | null
  erro: string | null
}

/** HorarioDto */
export interface Horario {
  id: number
  entrevistador: string
  inicio: string
  fim: string
  recusado: boolean
}

export type StatusProposta = 'PENDENTE' | 'RESPONDIDA' | 'CONCLUIDA' | 'EXPIRADA' | 'CANCELADA'

/** PropostaDto */
export interface Proposta {
  id: number
  candidaturaId: number
  candidato: string
  vagaTitulo: string
  status: StatusProposta
  expiraEm: string
  criadoEm: string
  respondidaEm: string | null
  horarioEscolhidoId: number | null
  horarios: Horario[]
}

export type StatusEntrevista = 'CONFIRMADA' | 'CANCELADA'

/** EntrevistaDto */
export interface Entrevista {
  id: number
  candidaturaId: number
  candidato: string
  vagaTitulo: string
  entrevistador: string
  inicio: string
  fim: string
  status: StatusEntrevista
  lembreteEnviado: boolean
}

/** AgendamentosDto */
export interface Agendamentos {
  entrevistas: Entrevista[]
  propostas: Proposta[]
}

export type TipoMensagem =
  | 'RECEBIMENTO'
  | 'CONVITE'
  | 'CONFIRMACAO'
  | 'LEMBRETE'
  | 'REAGENDAMENTO'
  | 'CANCELAMENTO'
  | 'REJEICAO'
  | 'RESPOSTA_CANDIDATO'

/** MensagemDto */
export interface Mensagem {
  id: number
  candidaturaId: number
  candidato: string
  direcao: 'ENVIADA' | 'RECEBIDA'
  tipo: TipoMensagem
  para: string | null
  assunto: string
  corpo: string
  status: 'ENVIADO' | 'FALHOU' | 'RECEBIDO'
  erro: string | null
  criadoEm: string
}

/** RespostaInfoDto */
export interface RespostaInfo {
  candidato: string | null
  vagaTitulo: string
  expiraEm: string
  horarios: Horario[]
}
