import type { FieldValues, Path, UseFormSetError } from 'react-hook-form';
import { ApiError } from './api-client';

/** Spring-style field paths (`requisites[0].weight`) to react-hook-form paths (`requisites.0.weight`). */
export const toFormPath = (apiField: string) =>
  apiField.replace(/\[(\d+)\]/g, '.$1');

/**
 * Puts the API's `errors` map on the matching form fields. Returns the messages whose field
 * the form does not have, so the caller can show them elsewhere.
 */
export function applyFieldErrors<T extends FieldValues>(
  error: unknown,
  setError: UseFormSetError<T>,
  rootFields: readonly string[],
): string[] {
  if (!(error instanceof ApiError)) return [];
  const leftovers: string[] = [];
  for (const [field, message] of Object.entries(error.fieldErrors)) {
    const path = toFormPath(field);
    const root = path.split('.')[0] ?? '';
    if (rootFields.includes(root)) {
      setError(path as Path<T>, { type: 'server', message });
    } else {
      leftovers.push(message);
    }
  }
  return leftovers;
}
