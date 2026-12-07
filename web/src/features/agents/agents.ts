import type { CandidateOutcome, CandidateStage } from '@/lib/api-types';

/**
 * The four JADE agents as characters. This is the one place that names them, colors them
 * and says what each one does; every screen that shows an agent reads from here.
 */
export type AgentId = 'lupa' | 'nota' | 'hora' | 'eco';

export interface Agent {
  id: AgentId;
  /** Character name shown in the interface. */
  name: string;
  /** Pipeline step, in the recruiter's words. */
  role: string;
  /** Local name in the JADE container and the Java class behind it. */
  jadeName: string;
  javaClass: string;
  /** CSS color token (see styles.css). */
  color: string;
  summary: string;
  /** "Lupa está {doing}" while the candidacy is with this agent. */
  doing: string;
}

export const AGENTS: readonly Agent[] = [
  {
    id: 'lupa',
    name: 'Lupa',
    role: 'Extração',
    jadeName: 'extraction',
    javaClass: 'ResumeExtractionAgent',
    color: 'var(--agent-lupa)',
    summary: 'Abre o PDF enviado e lê o texto do currículo.',
    doing: 'lendo o PDF',
  },
  {
    id: 'nota',
    name: 'Nota',
    role: 'Análise',
    jadeName: 'analysis',
    javaClass: 'ResumeAnalysisAgent',
    color: 'var(--agent-nota)',
    summary: 'Dá três notas ao currículo e decide se a pessoa avança.',
    doing: 'analisando o currículo',
  },
  {
    id: 'hora',
    name: 'Hora',
    role: 'Agendamento',
    jadeName: 'scheduling',
    javaClass: 'InterviewSchedulingAgent',
    color: 'var(--agent-hora)',
    summary: 'Marca a entrevista no primeiro horário livre.',
    doing: 'procurando um horário',
  },
  {
    id: 'eco',
    name: 'Eco',
    role: 'Comunicação',
    jadeName: 'communication',
    javaClass: 'CandidateCommunicationAgent',
    color: 'var(--agent-eco)',
    summary: 'Avisa o candidato por email e encerra o processo.',
    doing: 'enviando o email',
  },
];

export const AGENT_BY_ID = Object.fromEntries(
  AGENTS.map((agent) => [agent.id, agent]),
) as Record<AgentId, Agent>;

export type AgentState = 'waiting' | 'working' | 'done' | 'failed' | 'skipped';

export interface AgentProgress {
  agent: Agent;
  state: AgentState;
  caption: string;
}

const STAGE_AGENT: Record<Exclude<CandidateStage, 'DONE'>, AgentId> = {
  EXTRACTION: 'lupa',
  ANALYSIS: 'nota',
  SCHEDULING: 'hora',
  COMMUNICATION: 'eco',
};

const ORDER: AgentId[] = ['lupa', 'nota', 'hora', 'eco'];

type Track = Record<AgentId, [AgentState, string]>;

const FINISHED: Record<CandidateOutcome, Track> = {
  PROCESSING: {
    lupa: ['waiting', 'Na fila'],
    nota: ['waiting', 'Na fila'],
    hora: ['waiting', 'Na fila'],
    eco: ['waiting', 'Na fila'],
  },
  EXTRACTION_FAILED: {
    lupa: ['failed', 'PDF sem texto legível'],
    nota: ['skipped', 'Não foi acionada'],
    hora: ['skipped', 'Não foi acionada'],
    eco: ['done', 'Candidato avisado'],
  },
  ANALYSIS_FAILED: {
    lupa: ['done', 'Texto lido'],
    nota: ['failed', 'Erro técnico na análise'],
    hora: ['skipped', 'Não foi acionada'],
    eco: ['done', 'Candidato avisado'],
  },
  NOT_ADVANCED: {
    lupa: ['done', 'Texto lido'],
    nota: ['done', 'Abaixo do mínimo'],
    hora: ['skipped', 'Não foi acionada'],
    eco: ['done', 'Candidato avisado'],
  },
  INTERVIEW_SCHEDULED: {
    lupa: ['done', 'Texto lido'],
    nota: ['done', 'Acima do mínimo'],
    hora: ['done', 'Entrevista marcada'],
    eco: ['done', 'Candidato avisado'],
  },
  INTERVIEW_LIMIT_REACHED: {
    lupa: ['done', 'Texto lido'],
    nota: ['done', 'Acima do mínimo'],
    hora: ['done', 'Agenda da vaga cheia'],
    eco: ['done', 'Candidato avisado'],
  },
};

const DONE_WHILE_RUNNING: Record<AgentId, string> = {
  lupa: 'Texto lido',
  nota: 'Análise pronta',
  hora: 'Horário resolvido',
  eco: 'Avisos enviados',
};

/**
 * What each agent did, or is doing, for one candidacy. While it runs, agents before the current
 * one are done and the ones after are waiting; `approved` tells whether Hora took part.
 */
export function agentProgress(
  stage: CandidateStage,
  outcome: CandidateOutcome,
  approved?: boolean,
): AgentProgress[] {
  if (stage === 'DONE') {
    const track = FINISHED[outcome];
    return ORDER.map((id) => ({
      agent: AGENT_BY_ID[id],
      state: track[id][0],
      caption: track[id][1],
    }));
  }
  const current = ORDER.indexOf(STAGE_AGENT[stage]);
  return ORDER.map((id, index) => {
    const agent = AGENT_BY_ID[id];
    if (index === current) {
      return { agent, state: 'working', caption: capitalize(agent.doing) };
    }
    if (index < current) {
      if (id === 'hora' && approved === false) {
        return { agent, state: 'skipped', caption: 'Não foi acionada' };
      }
      return { agent, state: 'done', caption: DONE_WHILE_RUNNING[id] };
    }
    return { agent, state: 'waiting', caption: 'Na fila' };
  });
}

/** The agent holding the candidacy right now, or undefined once it is concluded. */
export function currentAgent(stage: CandidateStage): Agent | undefined {
  return stage === 'DONE' ? undefined : AGENT_BY_ID[STAGE_AGENT[stage]];
}

function capitalize(text: string) {
  return text.charAt(0).toUpperCase() + text.slice(1);
}
