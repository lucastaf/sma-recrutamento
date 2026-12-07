// A API devolve LocalDateTime em GMT-3 (ex.: 2026-12-08T09:00:00). Formata o texto sem converter de fuso.
const ISO = /^(\d{4})-(\d{2})-(\d{2})T(\d{2}):(\d{2})/;

export function formatDateTime(value: string | null | undefined): string {
  const match = value ? ISO.exec(value) : null;
  if (!match) return '—';
  const [, year, month, day, hour, minute] = match;
  return `${day}/${month}/${year} ${hour}:${minute}`;
}

export function formatScore(value: number | null | undefined): string {
  return value === null || value === undefined ? '—' : value.toFixed(2);
}
