/**
 * pt-BR formatters pinned to the agenda's fixed zone (GMT-3). America/Sao_Paulo has had no
 * daylight saving time since 2019, so it matches the API's `-03:00` offset.
 */
export const TIME_ZONE = 'America/Sao_Paulo';
const DASH = '—';

const dateFmt = new Intl.DateTimeFormat('pt-BR', {
  timeZone: TIME_ZONE,
  day: '2-digit',
  month: '2-digit',
  year: 'numeric',
});
const timeFmt = new Intl.DateTimeFormat('pt-BR', {
  timeZone: TIME_ZONE,
  hour: '2-digit',
  minute: '2-digit',
});
const longDateFmt = new Intl.DateTimeFormat('pt-BR', {
  timeZone: TIME_ZONE,
  weekday: 'long',
  day: 'numeric',
  month: 'long',
  year: 'numeric',
});
const dayHeaderFmt = new Intl.DateTimeFormat('pt-BR', {
  timeZone: TIME_ZONE,
  weekday: 'long',
  day: 'numeric',
  month: 'long',
});
/** en-CA prints YYYY-MM-DD, handy as a sortable day key. */
const dayKeyFmt = new Intl.DateTimeFormat('en-CA', {
  timeZone: TIME_ZONE,
  year: 'numeric',
  month: '2-digit',
  day: '2-digit',
});
const scoreFmt = new Intl.NumberFormat('pt-BR', {
  minimumFractionDigits: 1,
  maximumFractionDigits: 1,
});

function toDate(iso: string): Date | null {
  const d = new Date(iso);
  return Number.isNaN(d.getTime()) ? null : d;
}

const capitalize = (s: string) => s.charAt(0).toUpperCase() + s.slice(1);

/** 07/12/2026 */
export function formatDate(iso: string): string {
  const d = toDate(iso);
  return d ? dateFmt.format(d) : iso;
}

/** 14:30 */
export function formatTime(iso: string): string {
  const d = toDate(iso);
  return d ? timeFmt.format(d) : iso;
}

/** 07/12/2026 às 14:30 */
export function formatDateTime(iso: string): string {
  const d = toDate(iso);
  return d ? `${dateFmt.format(d)} às ${timeFmt.format(d)}` : iso;
}

/** Segunda-feira, 8 de dezembro de 2026 */
export function formatLongDate(iso: string): string {
  const d = toDate(iso);
  return d ? capitalize(longDateFmt.format(d)) : iso;
}

/** Segunda-feira, 8 de dezembro */
export function formatDayHeader(iso: string): string {
  const d = toDate(iso);
  return d ? capitalize(dayHeaderFmt.format(d)) : iso;
}

/** 09:00–10:00 */
export function formatTimeRange(startIso: string, endIso: string): string {
  return `${formatTime(startIso)}–${formatTime(endIso)}`;
}

/** Calendar day in GMT-3 as YYYY-MM-DD. */
export function dayKey(iso: string | Date): string {
  const d = typeof iso === 'string' ? toDate(iso) : iso;
  return d ? dayKeyFmt.format(d) : String(iso);
}

/** Score 0–100 with one decimal: 72,4 */
export function formatScore(n: number | null | undefined): string {
  return n === null || n === undefined || !Number.isFinite(n)
    ? DASH
    : scoreFmt.format(n);
}

export function formatBytes(n: number): string {
  if (n < 1024) return `${n} B`;
  if (n < 1024 * 1024) return `${Math.round(n / 1024)} KB`;
  return `${(n / (1024 * 1024)).toFixed(2).replace('.', ',')} MB`;
}

/** "1 candidatura", "3 candidaturas" */
export function plural(n: number, one: string, many: string): string {
  return `${n.toLocaleString('pt-BR')} ${n === 1 ? one : many}`;
}

/** Clamp a score into the 0–100 range used by every bar. */
export const clampScore = (n: number) => Math.min(100, Math.max(0, n));
