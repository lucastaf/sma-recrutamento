import type {
  Agendamentos,
  Candidatura,
  Mensagem,
  NovaVaga,
  RespostaInfo,
  UploadResultado,
  Vaga,
} from './types'

/** Erro da API, com a mensagem de { "erro": "..." } devolvida pelo backend. */
export class ApiError extends Error {
  readonly status: number

  constructor(status: number, message: string) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  let response: Response
  try {
    response = await fetch(path, init)
  } catch {
    throw new ApiError(0, 'Não foi possível conectar ao servidor.')
  }
  if (!response.ok) {
    let message = `Erro ${response.status}`
    try {
      const body: unknown = await response.json()
      if (body && typeof body === 'object' && 'erro' in body && typeof body.erro === 'string') {
        message = body.erro
      }
    } catch {
      // resposta sem corpo JSON
    }
    throw new ApiError(response.status, message)
  }
  const text = await response.text()
  return (text ? JSON.parse(text) : undefined) as T
}

function postJson<T>(path: string, body?: unknown): Promise<T> {
  return request<T>(path, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: body === undefined ? undefined : JSON.stringify(body),
  })
}

function query(params: Record<string, number | null | undefined>): string {
  const search = new URLSearchParams()
  for (const [key, value] of Object.entries(params)) {
    if (value !== null && value !== undefined) search.set(key, String(value))
  }
  const text = search.toString()
  return text ? `?${text}` : ''
}

export const api = {
  listarVagas: () => request<Vaga[]>('/api/vagas'),
  criarVaga: (vaga: NovaVaga) => postJson<Vaga>('/api/vagas', vaga),

  enviarCurriculos: (vagaId: number, arquivos: File[]) => {
    const form = new FormData()
    form.append('vagaId', String(vagaId))
    arquivos.forEach((arquivo) => form.append('arquivos', arquivo))
    return request<UploadResultado[]>('/api/curriculos', { method: 'POST', body: form })
  },
  listarCandidaturas: (vagaId?: number | null) =>
    request<Candidatura[]>(`/api/curriculos${query({ vagaId })}`),
  arquivoUrl: (candidaturaId: number) => `/api/curriculos/${candidaturaId}/arquivo`,
  selecionar: (id: number) => postJson<void>(`/api/curriculos/${id}/selecionar`),
  rejeitar: (id: number) => postJson<void>(`/api/curriculos/${id}/rejeitar`),
  novaProposta: (id: number) => postJson<void>(`/api/curriculos/${id}/nova-proposta`),

  listarAgendamentos: () => request<Agendamentos>('/api/agendamentos'),
  reagendar: (entrevistaId: number) => postJson<void>(`/api/entrevistas/${entrevistaId}/reagendar`),
  cancelar: (entrevistaId: number) => postJson<void>(`/api/entrevistas/${entrevistaId}/cancelar`),

  listarComunicacoes: (candidaturaId?: number | null) =>
    request<Mensagem[]>(`/api/comunicacoes${query({ candidaturaId })}`),

  consultarResposta: (token: string) =>
    request<RespostaInfo>(`/api/respostas/${encodeURIComponent(token)}`),
  responder: (token: string, horarioId: number | null) =>
    postJson<void>(`/api/respostas/${encodeURIComponent(token)}`, { horarioId }),
}

export function errorMessage(error: unknown): string {
  return error instanceof Error ? error.message : 'Erro inesperado.'
}
