import type { Recomendacao, StatusCandidatura, StatusProposta, TipoMensagem } from '../api/types'

export const STATUS_CANDIDATURA: Record<StatusCandidatura, { label: string; tone: Tone }> = {
  RECEBIDO: { label: 'Recebido', tone: 'neutral' },
  EM_ANALISE: { label: 'Em análise', tone: 'info' },
  ANALISADO: { label: 'Analisado', tone: 'info' },
  ERRO_ANALISE: { label: 'Erro na análise', tone: 'danger' },
  SELECIONADO: { label: 'Selecionado', tone: 'accent' },
  AGUARDANDO_CANDIDATO: { label: 'Aguardando candidato', tone: 'warning' },
  ENTREVISTA_AGENDADA: { label: 'Entrevista agendada', tone: 'success' },
  REJEITADO: { label: 'Rejeitado', tone: 'muted' },
}

export const STATUS_PROPOSTA: Record<StatusProposta, { label: string; tone: Tone }> = {
  PENDENTE: { label: 'Aguardando resposta', tone: 'warning' },
  RESPONDIDA: { label: 'Respondida', tone: 'info' },
  CONCLUIDA: { label: 'Concluída', tone: 'success' },
  EXPIRADA: { label: 'Expirada', tone: 'danger' },
  CANCELADA: { label: 'Cancelada', tone: 'muted' },
}

export const RECOMENDACAO: Record<Recomendacao, { label: string; tone: Tone }> = {
  ALTA: { label: 'Alta', tone: 'success' },
  MEDIA: { label: 'Média', tone: 'warning' },
  BAIXA: { label: 'Baixa', tone: 'danger' },
}

export const TIPO_MENSAGEM: Record<TipoMensagem, string> = {
  RECEBIMENTO: 'Recebimento',
  CONVITE: 'Convite',
  CONFIRMACAO: 'Confirmação',
  LEMBRETE: 'Lembrete',
  REAGENDAMENTO: 'Reagendamento',
  CANCELAMENTO: 'Cancelamento',
  REJEICAO: 'Rejeição',
  RESPOSTA_CANDIDATO: 'Resposta do candidato',
}

export type Tone = 'neutral' | 'info' | 'accent' | 'success' | 'warning' | 'danger' | 'muted'
