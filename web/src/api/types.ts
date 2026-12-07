// Tipos da API. Cada um espelha um DTO de api/src/main/java/br/edu/sma/dto (e api/openapi.yaml).
// Datas chegam como texto ISO sem fuso (LocalDateTime): o fuso do sistema é fixo em GMT-3.

export type CandidateStatus = 'EM_ANDAMENTO' | 'CONCLUIDO';

export interface OpeningListItem {
  id: number;
  title: string;
  open: boolean;
  createdAt: string;
}

export interface Requisite {
  id: number;
  text: string;
  weight: number;
}

export interface OpeningDetail extends OpeningListItem {
  description: string;
  maxSchedules: number;
  minScore: number;
  requisites: Requisite[];
}

export interface RequisiteInput {
  text: string;
  weight: number;
}

export interface CreateOpening {
  title: string;
  description: string;
  maxSchedules: number;
  minScore: number;
  open: boolean;
  requisites: RequisiteInput[];
}

export interface CandidateSummary {
  id: number;
  openingId: number;
  name: string;
  email: string;
  status: CandidateStatus;
  appliedAt: string;
}

export interface CandidateListItem {
  id: number;
  name: string;
  email: string;
  status: CandidateStatus;
  appliedAt: string;
  finalScore: number | null;
  scheduleId: number | null;
}

export interface AnalysisResponse {
  textualScore: number;
  llmScore: number;
  embeddingScore: number;
  finalScore: number;
  llmJustification: string | null;
}

export interface ScheduleSummary {
  id: number;
  scheduleTime: string;
  done: boolean;
}

export interface CandidateDetail {
  id: number;
  openingId: number;
  openingTitle: string;
  name: string;
  email: string;
  status: CandidateStatus;
  appliedAt: string;
  curriculumText: string | null;
  analysis: AnalysisResponse | null;
  schedule: ScheduleSummary | null;
}

export interface ScheduleItem {
  id: number;
  scheduleTime: string;
  done: boolean;
  candidateId: number;
  candidateName: string;
  openingId: number;
  openingTitle: string;
}
