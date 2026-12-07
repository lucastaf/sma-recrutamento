import type {
  CandidateOutcome,
  CandidateStatus,
  NotificationType,
} from './api-types';

export const CANDIDATE_STATUS_LABELS: Record<CandidateStatus, string> = {
  EM_ANDAMENTO: 'Em andamento',
  CONCLUIDO: 'Concluído',
};

export const OUTCOME_LABELS: Record<CandidateOutcome, string> = {
  PROCESSING: 'Em processamento',
  EXTRACTION_FAILED: 'Falha na leitura do PDF',
  ANALYSIS_FAILED: 'Falha na análise',
  NOT_ADVANCED: 'Não avançou',
  INTERVIEW_SCHEDULED: 'Entrevista marcada',
  INTERVIEW_LIMIT_REACHED: 'Limite de entrevistas atingido',
};

/** Plain-language explanation of each outcome, shown on the candidate page. */
export const OUTCOME_EXPLANATIONS: Record<CandidateOutcome, string> = {
  PROCESSING:
    'Os agentes ainda estão lendo e avaliando o currículo. A página não se atualiza sozinha: recarregue para ver o resultado.',
  EXTRACTION_FAILED:
    'Não deu para extrair texto do PDF. Ele pode estar protegido por senha, corrompido ou conter só imagens. Sem texto, não houve análise nem entrevista.',
  ANALYSIS_FAILED:
    'Um erro técnico interrompeu os modelos de análise. O currículo foi lido, mas os scores não foram calculados e nenhuma entrevista foi marcada.',
  NOT_ADVANCED:
    'O score final ficou igual ou abaixo do mínimo da vaga. Para avançar, ele precisa ser maior que o mínimo, então não houve entrevista.',
  INTERVIEW_SCHEDULED:
    'O score final passou do mínimo da vaga e a entrevista foi marcada no primeiro horário livre depois do envio.',
  INTERVIEW_LIMIT_REACHED:
    'O score final passou do mínimo, mas a vaga já tinha usado todas as entrevistas permitidas. Nenhum horário foi reservado.',
};

export const NOTIFICATION_TYPE_LABELS: Record<NotificationType, string> = {
  EXTRACTION_FAILED: 'Falha na leitura',
  ANALYSIS_FAILED: 'Falha na análise',
  NOT_ADVANCED: 'Não avançou',
  INVITED: 'Convite',
  INTERVIEW_SCHEDULED: 'Entrevista marcada',
  INTERVIEW_LIMIT_REACHED: 'Limite atingido',
};
