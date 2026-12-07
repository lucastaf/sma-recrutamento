import type { z } from 'zod';
import { Problem } from './api-types';

const BASE = '/api';

const NETWORK_DETAIL =
  'Não foi possível falar com a API. Confira se ela está rodando e recarregue a página.';

/** Error from the API, read from an RFC 9457 problem+json body when there is one. */
export class ApiError extends Error {
  /** HTTP status; 0 when the request never reached the API. */
  readonly status: number;
  /** Message in Portuguese, safe to show to the user. */
  readonly detail: string;
  /** Field → message map sent on validation failures (e.g. `requisites[0].weight`). */
  readonly fieldErrors: Record<string, string>;

  constructor(
    status: number,
    detail: string,
    fieldErrors: Record<string, string> = {},
  ) {
    super(detail);
    this.name = 'ApiError';
    this.status = status;
    this.detail = detail;
    this.fieldErrors = fieldErrors;
  }
}

/** Message to show for any error thrown by a query or mutation. */
export function errorMessage(error: unknown, fallback: string): string {
  if (error instanceof ApiError) return error.detail;
  return fallback;
}

function safeJson(text: string): unknown {
  try {
    return JSON.parse(text);
  } catch {
    return undefined;
  }
}

function fallbackDetail(status: number): string {
  if (status === 404) return 'Não encontramos o que você procurou.';
  if (status === 413) return 'O arquivo passa de 2 MB.';
  if (status === 415) return 'O arquivo precisa ser um PDF.';
  if (status === 502 || status === 503 || status === 504)
    return `A API não respondeu (${status}). Confira se ela está rodando e tente de novo.`;
  if (status >= 500)
    return `A API falhou com erro ${status}. Confira se ela está rodando e tente de novo.`;
  return `A API respondeu com erro ${status}.`;
}

function toApiError(status: number, body: unknown): ApiError {
  const problem = Problem.safeParse(body);
  if (problem.success) {
    return new ApiError(
      status,
      problem.data.detail ?? problem.data.title ?? fallbackDetail(status),
      problem.data.errors ?? {},
    );
  }
  return new ApiError(status, fallbackDetail(status));
}

function parseBody<T>(status: number, data: unknown, schema: z.ZodType<T>): T {
  const parsed = schema.safeParse(data);
  if (parsed.success) return parsed.data;
  console.error('Resposta fora do contrato da API', parsed.error.issues, data);
  throw new ApiError(
    status,
    'A API respondeu num formato inesperado. Confira se o frontend e a API estão na mesma versão.',
  );
}

async function request<T>(
  method: string,
  path: string,
  options: { json?: unknown; schema?: z.ZodType<T> } = {},
): Promise<T> {
  let response: Response;
  try {
    response = await fetch(`${BASE}${path}`, {
      method,
      headers: {
        accept: 'application/json, application/problem+json',
        ...(options.json !== undefined
          ? { 'content-type': 'application/json' }
          : {}),
      },
      body:
        options.json !== undefined ? JSON.stringify(options.json) : undefined,
    });
  } catch {
    throw new ApiError(0, NETWORK_DETAIL);
  }
  const text = await response.text();
  const data = text ? safeJson(text) : undefined;
  if (!response.ok) throw toApiError(response.status, data);
  return options.schema
    ? parseBody(response.status, data, options.schema)
    : (data as T);
}

/** Typed client over the Spring Boot API: every response is validated with the schemas in api-types. */
export const api = {
  get: <T>(path: string, schema: z.ZodType<T>) =>
    request('GET', path, { schema }),
  post: <T>(path: string, body: unknown, schema: z.ZodType<T>) =>
    request('POST', path, { json: body, schema }),
  put: <T>(path: string, body: unknown, schema: z.ZodType<T>) =>
    request('PUT', path, { json: body, schema }),
  patch: <T>(path: string, body: unknown, schema: z.ZodType<T>) =>
    request('PATCH', path, { json: body, schema }),
  del: async (path: string): Promise<void> => {
    await request('DELETE', path);
  },
  /** Multipart POST through XHR so the caller can show upload progress (0–1). */
  upload<T>(
    path: string,
    form: FormData,
    schema: z.ZodType<T>,
    onProgress?: (fraction: number) => void,
  ): Promise<T> {
    return new Promise((resolve, reject) => {
      const xhr = new XMLHttpRequest();
      xhr.open('POST', `${BASE}${path}`);
      xhr.setRequestHeader(
        'accept',
        'application/json, application/problem+json',
      );
      xhr.upload.onprogress = (event) => {
        if (event.lengthComputable) onProgress?.(event.loaded / event.total);
      };
      xhr.onerror = () => reject(new ApiError(0, NETWORK_DETAIL));
      xhr.onload = () => {
        const data = xhr.responseText ? safeJson(xhr.responseText) : undefined;
        if (xhr.status >= 200 && xhr.status < 300) {
          try {
            resolve(parseBody(xhr.status, data, schema));
          } catch (error) {
            reject(error);
          }
          return;
        }
        reject(toApiError(xhr.status, data));
      };
      xhr.send(form);
    });
  },
};

/** URL of the original PDF; the browser downloads it straight from the API. */
export const resumeUrl = (candidateId: number) =>
  `${BASE}/candidates/${candidateId}/resume`;
