import type {
  CandidateDetail,
  CandidateListItem,
  CandidateSummary,
  CreateOpening,
  OpeningDetail,
  OpeningListItem,
  Requisite,
  RequisiteInput,
  ScheduleItem,
} from './types';

const BASE_URL: string =
  import.meta.env.VITE_API_URL ?? 'http://localhost:8080';

/** Erro da API; a mensagem vem do campo `detail` do ProblemDetail devolvido pelo backend. */
export class ApiError extends Error {
  readonly status: number;

  constructor(status: number, message: string) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
  }
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  let response: Response;
  try {
    response = await fetch(`${BASE_URL}${path}`, init);
  } catch {
    throw new ApiError(0, 'Não foi possível conectar à API.');
  }
  if (!response.ok) {
    let message = `Erro ${response.status}`;
    try {
      const body: unknown = await response.json();
      if (
        body &&
        typeof body === 'object' &&
        'detail' in body &&
        typeof body.detail === 'string' &&
        body.detail
      ) {
        message = body.detail;
      }
    } catch {
      // resposta sem corpo JSON
    }
    throw new ApiError(response.status, message);
  }
  const text = await response.text();
  return (text ? JSON.parse(text) : undefined) as T;
}

function json(method: string, body: unknown): RequestInit {
  return {
    method,
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  };
}

export const api = {
  listOpenings: () => request<OpeningListItem[]>('/openings'),
  getOpening: (id: number) => request<OpeningDetail>(`/openings/${id}`),
  createOpening: (opening: CreateOpening) =>
    request<OpeningDetail>('/openings', json('POST', opening)),
  setOpeningOpen: (id: number, open: boolean) =>
    request<OpeningDetail>('/openings', json('PATCH', { id, open })),
  deleteOpening: (id: number) =>
    request<void>(`/openings/${id}`, { method: 'DELETE' }),
  addRequisite: (openingId: number, requisite: RequisiteInput) =>
    request<Requisite>(
      `/openings/${openingId}/requisites`,
      json('POST', requisite),
    ),
  deleteRequisite: (openingId: number, requisiteId: number) =>
    request<void>(`/openings/${openingId}/requisites/${requisiteId}`, {
      method: 'DELETE',
    }),

  listCandidates: (openingId: number) =>
    request<CandidateListItem[]>(`/openings/${openingId}/candidates`),
  applyToOpening: (
    openingId: number,
    data: { name: string; email: string; file: File },
  ) => {
    const form = new FormData();
    form.append('name', data.name);
    form.append('email', data.email);
    form.append('file', data.file);
    return request<CandidateSummary>(`/openings/${openingId}/candidates`, {
      method: 'POST',
      body: form,
    });
  },
  getCandidate: (id: number) => request<CandidateDetail>(`/candidates/${id}`),
  curriculumUrl: (id: number) => `${BASE_URL}/candidates/${id}/curriculum`,

  listSchedules: () => request<ScheduleItem[]>('/schedules'),
  setScheduleDone: (id: number, done: boolean) =>
    request<ScheduleItem>(`/schedules/${id}`, json('PATCH', { done })),
};

export function errorMessage(error: unknown): string {
  return error instanceof Error ? error.message : 'Erro inesperado.';
}
